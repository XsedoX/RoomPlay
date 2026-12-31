package com.xsedox.roomplay_backend.application.contracts;

import java.time.Duration;
import java.util.Optional;

import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;

/**
 * RedisStore
 */
public interface Cache<TValue> {
  Optional<TValue> get(String key);

  CustomResult<Void, ApplicationError> set(String key, TValue value, Duration ttl);

  long incrementAndExpire(String key, Duration ttl);

}
