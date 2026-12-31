package com.xsedox.roomplay_backend.infrastructure.contracts;

import java.util.Set;

import com.xsedox.roomplay_backend.infrastructure.persistance.models.SongCatalog;

/**
 * SongCatalogRepository
 */
public interface SongCatalogRepository {
  /**
   * Fuzzy/full-text search over songs already seen from past searches or user
   * playlists.
   */
  Set<SongCatalog> searchLocal(String rawQuery, int limit);

  /** Upsert by externalId so the catalog grows automatically. */
  void upsertAll(Set<SongCatalog> songs);

}
