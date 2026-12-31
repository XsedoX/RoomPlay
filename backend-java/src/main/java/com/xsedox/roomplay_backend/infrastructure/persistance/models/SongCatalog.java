package com.xsedox.roomplay_backend.infrastructure.persistance.models;

import java.net.URI;
import java.time.Instant;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;

import jakarta.annotation.Nullable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

/**
 * SongCatalog
 */
@Entity
@Table(name = "song_catalog")
public class SongCatalog {

  @Id
  private String externalId;
  @NotNull
  private String title;
  @NotNull
  private String author;
  @NotNull
  private int durationSeconds;
  @NotNull
  @JdbcTypeCode(SqlTypes.VARCHAR)
  private URI albumCoverUrl;
  @NotNull
  @Column(columnDefinition = "music_provider")
  @JdbcTypeCode(SqlTypes.NAMED_ENUM)
  private MusicProvider musicProvider;
  @Nullable
  private String isrc;
  @NotNull
  private Instant updatedAt;

  public SongCatalog(String externalId, @NotNull String title, @NotNull String author, int durationSeconds,
      @NotNull URI albumCoverUrl, @NotNull MusicProvider musicProvider, String isrc, @NotNull Instant updatedAt) {
    this.externalId = externalId;
    this.title = title;
    this.author = author;
    this.durationSeconds = durationSeconds;
    this.albumCoverUrl = albumCoverUrl;
    this.musicProvider = musicProvider;
    this.isrc = isrc;
    this.updatedAt = updatedAt;
  }

  public String getExternalId() {
    return externalId;
  }

  public String getTitle() {
    return title;
  }

  public String getAuthor() {
    return author;
  }

  public int getDurationSeconds() {
    return durationSeconds;
  }

  public URI getAlbumCoverUrl() {
    return albumCoverUrl;
  }

  public MusicProvider getMusicProvider() {
    return musicProvider;
  }

  public String getIsrc() {
    return isrc;
  }

}
