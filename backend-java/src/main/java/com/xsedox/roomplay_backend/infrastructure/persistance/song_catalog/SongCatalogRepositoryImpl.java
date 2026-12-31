package com.xsedox.roomplay_backend.infrastructure.persistance.song_catalog;

import java.net.URI;
import java.sql.Array;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;
import com.xsedox.roomplay_backend.infrastructure.contracts.SongCatalogRepository;
import com.xsedox.roomplay_backend.infrastructure.persistance.models.SongCatalog;

/**
 * SongCatalogRepositoryImpl
 */
@Repository
public class SongCatalogRepositoryImpl implements SongCatalogRepository {
  private static final int UPSERT_CHUNK_SIZE = 500;
  private static final double WORD_SIMILARITY_THRESHOLD = 0.45;

  private static final String SEARCH_SQL = """
      SELECT external_id, title, author, duration_seconds, album_cover_url, music_provider, isrc, updated_at
      FROM song_catalog
      WHERE search_text ILIKE '%' || lower(?) || '%'
         OR lower(?) <% search_text
      ORDER BY word_similarity(lower(?), search_text) DESC,
               updated_at DESC
      LIMIT ?
      """;

  private static final String BATCH_UPSERT_SQL = """
      INSERT INTO song_catalog (external_id, title, author, duration_seconds, album_cover_url, music_provider, isrc, updated_at)
      SELECT u.external_id, u.title, u.author, u.duration_seconds, u.album_cover_url, u.music_provider, u.isrc, now()
      FROM UNNEST(?::text[], ?::varchar[], ?::varchar[], ?::varchar[], ?::int[], ?::text[], ?::music_provider[], ?::varchar[])
           AS u(external_id, title, author, duration_seconds, album_cover_url, music_provider, isrc)
      ON CONFLICT (external_id) DO UPDATE SET
          title         = EXCLUDED.title,
          author        = EXCLUDED.author,
          duration_seconds = EXCLUDED.duration_seconds,
          album_cover_url  = EXCLUDED.album_cover_url,
          music_provider   = EXCLUDED.music_provider,
          isrc          = EXCLUDED.isrc,
          updated_at    = now()
      """;

  private final JdbcTemplate jdbc;

  public SongCatalogRepositoryImpl(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  @Override
  @Transactional(readOnly = true)
  public Set<SongCatalog> searchLocal(String rawQuery, int limit) {
    if (rawQuery == null || rawQuery.isBlank()) {
      return Set.of();
    }
    String query = rawQuery.trim();
    // Scoped to this transaction only — safe with HikariCP and keeps the GIN index
    // active
    jdbc.execute("SET LOCAL pg_trgm.word_similarity_threshold = " + WORD_SIMILARITY_THRESHOLD);

    return jdbc.query(
        SEARCH_SQL,
        (rs, rowNum) -> new SongCatalog(
            rs.getString("external_id"),
            rs.getString("title"),
            rs.getString("author"),
            rs.getInt("duration_seconds"),
            rs.getObject("album_cover_url", URI.class),
            rs.getObject("music_provider", MusicProvider.class),
            rs.getString("isrc"),
            rs.getObject("updated_at", Instant.class)),
        query, query, query, limit).stream().collect(Collectors.toSet());
  }

  @Override
  @Transactional
  public void upsertAll(Set<SongCatalog> songs) {
    if (songs == null || songs.isEmpty()) {
      return;
    }

    Map<String, SongCatalog> uniqueSongs = songs.stream()
        .collect(Collectors.toMap(SongCatalog::getExternalId, song -> song, (existing, replacement) -> existing));
    List<SongCatalog> deduplicatedSongs = new ArrayList<>(uniqueSongs.values());

    // Chunk into batches of 500 (e.g., 1,200 playlist songs = only 3 DB
    // round-trips)
    for (int start = 0; start < deduplicatedSongs.size(); start += UPSERT_CHUNK_SIZE) {
      List<SongCatalog> chunk = deduplicatedSongs.subList(
          start, Math.min(start + UPSERT_CHUNK_SIZE, deduplicatedSongs.size()));
      upsertChunk(chunk);
    }
  }

  private void upsertChunk(List<SongCatalog> chunk) {
    String[] externalIds = new String[chunk.size()];
    String[] titles = new String[chunk.size()];
    String[] authors = new String[chunk.size()];
    Integer[] durations = new Integer[chunk.size()];
    String[] albumCoverUrls = new String[chunk.size()];
    MusicProvider[] musicProviders = new MusicProvider[chunk.size()];
    String[] isrcs = new String[chunk.size()];

    for (int i = 0; i < chunk.size(); i++) {
      SongCatalog s = chunk.get(i);
      externalIds[i] = s.getExternalId();
      titles[i] = s.getTitle();
      authors[i] = s.getAuthor();
      durations[i] = s.getDurationSeconds();
      albumCoverUrls[i] = s.getAlbumCoverUrl().toString();
      musicProviders[i] = s.getMusicProvider();
      isrcs[i] = s.getIsrc();
    }

    jdbc.execute((Connection con) -> {
      try (PreparedStatement ps = con.prepareStatement(BATCH_UPSERT_SQL)) {
        Array idArr = con.createArrayOf("varchar", externalIds);
        Array titleArr = con.createArrayOf("text", titles);
        Array authorArr = con.createArrayOf("text", authors);
        Array durationArr = con.createArrayOf("int", durations);
        Array albumCoverUrlArr = con.createArrayOf("text", albumCoverUrls);
        Array musicProviderArr = con.createArrayOf("music_provider", musicProviders);
        Array isrcArr = con.createArrayOf("text", isrcs);

        ps.setArray(1, idArr);
        ps.setArray(2, titleArr);
        ps.setArray(3, authorArr);
        ps.setArray(4, durationArr);
        ps.setArray(5, albumCoverUrlArr);
        ps.setArray(6, musicProviderArr);
        ps.setArray(7, isrcArr);

        return ps.executeUpdate(); // Execute the batch update
      }

    });
  }

}
