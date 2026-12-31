package com.xsedox.roomplay_backend.infrastructure.persistance.song_catalog;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.xsedox.roomplay_backend.infrastructure.persistance.models.SongCatalog;

/**
 * SongCatalogJpaRepository
 */
public interface SongCatalogJpaRepository extends JpaRepository<SongCatalog, String> {
  @Query(value = """
      SELECT s.*
      FROM song_catalog s
      WHERE s.search_text ILIKE '%' || lower(:query) || '%'
         OR lower(:query) <% s.search_text
      ORDER BY word_similarity(lower(:query), s.search_text) DESC,
               s.updated_at DESC
      LIMIT :limit
      """, nativeQuery = true)
  List<SongCatalog> searchFuzzy(@Param("query") String query, @Param("limit") int limit);

  @Modifying
  @Query(value = """
      INSERT INTO song_catalog (external_id, title, author, duration_seconds, album_cover_url, isrc, music_provider, updated_at)
      VALUES (:externalId, :title, :author, :durationSeconds, :albumCoverUrl, :isrc, :musicProvider, now())
      ON CONFLICT (externalId) DO UPDATE SET
          title         = EXCLUDED.title,
          author = EXCLUDED.author,
          duration_seconds = EXCLUDED.duration_seconds,
          album_cover_url = EXCLUDED.album_cover_url,
          music_provider = EXCLUDED.music_provider,
          isrc = EXCLUDED.isrc,
          updated_at    = now()
      """, nativeQuery = true)
  void upsert(
      @Param("videoId") String externalId,
      @Param("title") String title,
      @Param("author") String author,
      @Param("durationSeconds") int durationSeconds,
      @Param("albumCoverUrl") String albumCoverUrl,
      @Param("isrc") String isrc,
      @Param("musicProvider") String musicProvider);
}
