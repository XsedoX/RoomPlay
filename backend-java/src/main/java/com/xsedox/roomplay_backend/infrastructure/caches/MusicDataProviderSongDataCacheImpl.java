package com.xsedox.roomplay_backend.infrastructure.caches;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xsedox.roomplay_backend.application.contracts.Cache;
import com.xsedox.roomplay_backend.application.dtos.MusicDataProviderServiceSearchSongsDataDto;
import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.application.errors.ErrorReason;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;

/**
 * MusicDataProviderSongDataCacheImpl
 */
@Service
public final class MusicDataProviderSongDataCacheImpl implements Cache<MusicDataProviderServiceSearchSongsDataDto> {
  private final StringRedisTemplate redisTemplate;
  private final ObjectMapper objectMapper = new ObjectMapper();

  public MusicDataProviderSongDataCacheImpl(StringRedisTemplate redisTemplate) {
    this.redisTemplate = redisTemplate;
  }

  // Atomically increments the counter and sets TTL on first write (self-heals if
  // TTL is ever missing)
  private static final DefaultRedisScript<Long> INCR_WITH_TTL_SCRIPT = new DefaultRedisScript<>(
      """
          local current = redis.call('incr', KEYS[1])
          if current == 1 or redis.call('pttl', KEYS[1]) == -1 then
              redis.call('pexpire', KEYS[1], ARGV[1])
          end
          return current
          """,
      Long.class);

  @Override
  public Optional<MusicDataProviderServiceSearchSongsDataDto> get(String key) {
    var jsonString = redisTemplate.opsForValue().get(key);
    if (jsonString == null) {
      return Optional.empty();
    }
    try {
      var dto = objectMapper.readValue(jsonString, MusicDataProviderServiceSearchSongsDataDto.class);
      return Optional.of(dto);
    } catch (Exception e) {
      return Optional.empty();
    }
  }

  @Override
  public CustomResult<Void, ApplicationError> set(String key, MusicDataProviderServiceSearchSongsDataDto value,
      Duration ttl) {
    try {
      var jsonString = objectMapper.writeValueAsString(value);
      redisTemplate.opsForValue().set(key, jsonString, ttl);
      return CustomResult.successNoData();
    } catch (Exception e) {
      return CustomResult.failure(new ApplicationError("MusicDataProviderSongDataCacheImpl.set",
          "Could not save music record to cache`", ErrorReason.UNKNOWN));
    }
  }

  @Override
  public long incrementAndExpire(String key, Duration ttl) {
    Long count = redisTemplate.execute(
        INCR_WITH_TTL_SCRIPT,
        List.of(key),
        String.valueOf(ttl.toMillis()));
    return count != null ? count : 0L;
  }

}
