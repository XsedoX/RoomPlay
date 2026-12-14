package com.xsedox.roomplay_backend.application.contracts.base;

import java.util.Optional;

/**
 * BaseRepository
 */
public abstract interface AbstractRepository<TEntity, TId> {
  TEntity save(TEntity entity);

  void delete(TEntity entity);

  Optional<TEntity> findById(TId id);

}
