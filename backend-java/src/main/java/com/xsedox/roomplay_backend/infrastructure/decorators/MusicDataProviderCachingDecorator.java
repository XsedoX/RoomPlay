package com.xsedox.roomplay_backend.infrastructure.decorators;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.xsedox.roomplay_backend.application.QueryNormalizer;
import com.xsedox.roomplay_backend.application.contracts.Cache;
import com.xsedox.roomplay_backend.application.contracts.ExternalCredentialsRepository;
import com.xsedox.roomplay_backend.application.contracts.MusicDataProviderService;
import com.xsedox.roomplay_backend.application.dtos.MusicDataProviderServiceSearchSongsDataDto;
import com.xsedox.roomplay_backend.application.dtos.MusicDataProviderServiceSearchSongsDto;
import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.application.errors.ErrorReason;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;
import com.xsedox.roomplay_backend.domain.shared.value_objects.access_tokens.AccessToken;
import com.xsedox.roomplay_backend.domain.shared.value_objects.encypted_strings.EncryptedString;
import com.xsedox.roomplay_backend.domain.users.UserId;
import com.xsedox.roomplay_backend.infrastructure.ValkeyLock;
import com.xsedox.roomplay_backend.infrastructure.contracts.SongCatalogRepository;
import com.xsedox.roomplay_backend.infrastructure.music_providers.youtube.YoutubeMusicDataProviderImpl;
import com.xsedox.roomplay_backend.infrastructure.persistance.models.SongCatalog;

/**
 * MusicDataProviderCachingDecorator
 */
@Service
public final class MusicDataProviderCachingDecorator implements MusicDataProviderService {
  private static final Duration LOCK_TTL = Duration.ofSeconds(10);
  private static final int MAX_WAIT_ATTEMPTS = 30;
  private static final long WAIT_INTERVAL_MS = 75L;
  private final Cache<Set<MusicDataProviderServiceSearchSongsDataDto>> cache;
  private final ValkeyLock lock;
  private final Map<String, MusicDataProviderService> musicDataProviders;
  private final ExternalCredentialsRepository externalCredentialsRepository;
  private final SongCatalogRepository localCatalog;

  public MusicDataProviderCachingDecorator(ValkeyLock lock,
      Cache<Set<MusicDataProviderServiceSearchSongsDataDto>> cache,
      Map<String, MusicDataProviderService> musicProviders,
      ExternalCredentialsRepository externalCredentialsRepository, SongCatalogRepository localCatalog) {
    this.lock = lock;
    this.cache = cache;
    this.musicDataProviders = musicProviders;
    this.externalCredentialsRepository = externalCredentialsRepository;
    this.localCatalog = localCatalog;
  }

  @Override
  public CustomResult<MusicDataProviderServiceSearchSongsDto, ApplicationError> searchSongs(
      UserId userId,
      AccessToken accessToken,
      EncryptedString refreshToken,
      String query,
      String nextPageToken,
      int pageSize) {
    var musicProviderOptional = externalCredentialsRepository.findMusicProviderByUserId(userId);
    if (musicProviderOptional.isEmpty()) {
      return CustomResult.failure(
          new ApplicationError("MusicDataProviderCachingDecorator.searchSongs",
              "Could not get users music provider.", ErrorReason.UNKNOWN));
    }
    var musicProvider = musicProviderOptional.get();
    var musicProviderService = musicDataProviders.get(musicProvider);
    String canonical = QueryNormalizer.canonicalize(query);
    if (canonical.isEmpty()) {
      return CustomResult.success(new MusicDataProviderServiceSearchSongsDto(null, Set.of()));
    }
    String lockKey = "yt:lock:search:" + canonical;
    String cacheKey = "yt:search:v1:" + canonical;
    Optional<String> lockToken = lock.tryAcquire(lockKey, LOCK_TTL);

    // Case 1: Someone else is already calling YouTube for this exact query -> wait
    // for their cache write
    if (lockToken.isEmpty()) {
      var cachedSongs = waitForCachedResult(cacheKey);
      return CustomResult.success(new MusicDataProviderServiceSearchSongsDto(null, cachedSongs));
    }
    // Case 2: We won the lock -> call YouTube, save to Postgres & Redis, release
    // lock
    try {
      // Double-check: another instance may have finished right before we acquired the
      // lock
      var alreadyCached = cache.get(cacheKey);
      if (alreadyCached.isPresent()) {
        return CustomResult.success(new MusicDataProviderServiceSearchSongsDto(null, alreadyCached.get()));
      }

      var songsFromYoutube = musicProviderService.searchSongs(
          userId,
          accessToken,
          refreshToken,
          query,
          nextPageToken,
          pageSize);

      if (!songsFromYoutube.getData().songs().isEmpty()) {
        var songsCatalog = songsFromYoutube.getData().songs().stream()
            .map(song -> new SongCatalog(
                song.songId(),
                song.title(),
                song.author(),
                song.albumCoverUrl()))
            .toList();
        localCatalog.upsertAll(remoteSongs);
        redis.set(cacheKey, json.writeValueAsString(remoteSongs), SEARCH_CACHE_TTL);
      } else {
        redis.set(cacheKey, "[]", EMPTY_RESULT_TTL);
      }
      return remoteSongs;
    } finally {
      redisLock.release(lockKey, lockToken.get());
    }
  }

  private Set<MusicDataProviderServiceSearchSongsDataDto> waitForCachedResult(String cacheKey) {
    for (int i = 0; i < MAX_WAIT_ATTEMPTS; i++) {
      try {
        Thread.sleep(WAIT_INTERVAL_MS);
      } catch (InterruptedException ex) {
        Thread.currentThread().interrupt();
        return Set.of();
      }

      Optional<Set<MusicDataProviderServiceSearchSongsDataDto>> cachedJson = cache.get(cacheKey);
      if (cachedJson.isPresent()) {
        return cachedJson.get();
      }
    }
    // Winner timed out or failed
    return Set.of();
  }
}
