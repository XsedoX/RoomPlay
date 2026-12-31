package com.xsedox.roomplay_backend.infrastructure;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

/**
 * ValkeyLock
 */
public final class ValkeyLock {
  // Atomic "delete only if I still own this lock" script
  private static final DefaultRedisScript<Long> UNLOCK_SCRIPT = new DefaultRedisScript<>(
      """
          if redis.call('get', KEYS[1]) == ARGV[1] then
              return redis.call('del', KEYS[1])
          else
              return 0
          end
          """,
      Long.class);

  private final StringRedisTemplate valkey;

  public ValkeyLock(StringRedisTemplate valkey) {
    this.valkey = valkey;
  }

  /**
   * Atomically tries to acquire the lock. Returns the owner token if acquired,
   * empty otherwise.
   */
  public Optional<String> tryAcquire(String lockKey, Duration ttl) {
    String token = UUID.randomUUID().toString();
    Boolean acquired = valkey.opsForValue().setIfAbsent(lockKey, token, ttl);
    return Boolean.TRUE.equals(acquired) ? Optional.of(token) : Optional.empty();
  }

  /**
   * Releases the lock only if our token still matches (safe even if our TTL
   * expired).
   */
  public void release(String lockKey, String token) {
    valkey.execute(UNLOCK_SCRIPT, List.of(lockKey), token);
  }
}
