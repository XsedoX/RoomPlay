package com.xsedox.roomplay_backend.infrastructure.music_providers.youtube;

import java.net.URI;
import java.time.Duration;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.services.youtube.YouTube;
import com.google.api.services.youtube.model.SearchListResponse;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.UserCredentials;
import com.xsedox.roomplay_backend.application.contracts.Cache;
import com.xsedox.roomplay_backend.application.contracts.Clock;
import com.xsedox.roomplay_backend.application.contracts.MusicDataProviderService;
import com.xsedox.roomplay_backend.application.dtos.MusicDataProviderServiceSearchSongsDto;
import com.xsedox.roomplay_backend.application.dtos.MusicDataProviderServiceSearchSongsDataDto;
import com.xsedox.roomplay_backend.application.dtos.PageMetaDto;
import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.application.external_credentials.issue_new_access_token.IssueNewAccessTokenCommand;
import com.xsedox.roomplay_backend.application.external_credentials.issue_new_refresh_token.IssueNewRefreshTokenCommand;
import com.xsedox.roomplay_backend.domain.shared.contracts.StringEncrypter;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;
import com.xsedox.roomplay_backend.domain.shared.value_objects.encypted_strings.EncryptedString;
import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;
import com.xsedox.roomplay_backend.domain.users.UserId;
import com.xsedox.roomplay_backend.infrastructure.config.GoogleOauthProperties;
import com.xsedox.roomplay_backend.infrastructure.messaging.RequestDispatcher;

/**
 * YoutubeMusicProviderImpl
 */
@Service(MusicProvider.Names.YOUTUBE)
public final class YoutubeMusicDataProviderImpl implements MusicDataProviderService {
  private static final ZoneId YOUTUBE_QUOTA_ZONE = ZoneId.of("America/Los_Angeles");
  private static final long YOUTUBE_SEARCH_LIMIT = 95;
  private static final String MUSIC_CATEGORY_ID = "10";

  private final Cache<Set<MusicDataProviderServiceSearchSongsDto>> cache;
  private final Clock clock;
  private final HttpTransport httpTransport;
  private final JsonFactory jsonFactory;
  private final StringEncrypter stringEncrypter;
  private final GoogleOauthProperties applicationProperties;
  private final RequestDispatcher requestDispatcher;

  public YoutubeMusicDataProviderImpl(Cache<Set<MusicDataProviderServiceSearchSongsDto>> cache, Clock clock,
      HttpTransport httpTransport, JsonFactory jsonFactory, StringEncrypter stringEncrypter,
      GoogleOauthProperties applicationProperties, RequestDispatcher requestDispatcher) {
    this.cache = cache;
    this.clock = clock;
    this.httpTransport = httpTransport;
    this.jsonFactory = jsonFactory;
    this.stringEncrypter = stringEncrypter;
    this.applicationProperties = applicationProperties;
    this.requestDispatcher = requestDispatcher;
  }

  @Override
  public CustomResult<MusicDataProviderServiceSearchSongsDto, ApplicationError> searchSongs(
      UserId userId,
      com.xsedox.roomplay_backend.domain.shared.value_objects.access_tokens.AccessToken accessToken,
      EncryptedString refreshToken,
      String query,
      String nextPageToken,
      int pageSize) {

    String quotaKey = "yt:quota:search:" + clock.getCurrentTimeInZone(YOUTUBE_QUOTA_ZONE);
    long usedToday = cache.incrementAndExpire(quotaKey, Duration.ofHours(26));
    if (usedToday > YOUTUBE_SEARCH_LIMIT) {
      return CustomResult.success(new MusicDataProviderServiceSearchSongsDto(null, Set.of()));
    }
    var youtubeClientResult = buildYoutubeClient(accessToken, refreshToken, userId);
    if (youtubeClientResult.isFailure()) {
      return CustomResult.failure(youtubeClientResult.getError());
    }
    var youtubeClient = youtubeClientResult.getData();
    SearchListResponse searchResponse;
    try {
      searchResponse = youtubeClient
          .search()
          .list(List.of("snippet"))
          .setQ(query)
          .setType(List.of("video"))
          .setVideoCategoryId(MUSIC_CATEGORY_ID)
          .setMaxResults((long) pageSize)
          .setPageToken(nextPageToken)
          .execute();
    } catch (Exception e) {
      return CustomResult.failure(YoutubeMusicDataProviderErrors.YOUTUBE_API_ERROR);
    }
    if (searchResponse == null) {
      var songs = new MusicDataProviderServiceSearchSongsDto(null, Set.of());
      return CustomResult.success(songs);
    }
    var songsSet = searchResponse.getItems().stream()
        .filter(item -> item.getId() != null && item.getId().getVideoId() != null)
        .filter(item -> {
          try {
            URI.create(item.getSnippet().getThumbnails().getDefault().getUrl());
            return true; // valid URI
          } catch (IllegalArgumentException e) {
            return false; // invalid URI, skip this item
          }
        })
        .map(item -> {
          return new MusicDataProviderServiceSearchSongsDataDto(
              item.getId().getVideoId(),
              item.getSnippet().getTitle(),
              item.getSnippet().getChannelTitle(),
              URI.create(item.getSnippet().getThumbnails().getDefault().getUrl()),
              MusicProvider.YOUTUBE,
              null);
        })
        .collect(Collectors.toSet());
    String newNextPageToken = searchResponse.getNextPageToken();
    String newPreviousPageToken = searchResponse.getPrevPageToken();

    PageMetaDto pageMetaDto = new PageMetaDto(newNextPageToken, newPreviousPageToken, pageSize,
        newNextPageToken != null, newPreviousPageToken != null);
    return CustomResult.success(new MusicDataProviderServiceSearchSongsDto(pageMetaDto, songsSet));

  }

  private CustomResult<YouTube, ApplicationError> buildYoutubeClient(
      com.xsedox.roomplay_backend.domain.shared.value_objects.access_tokens.AccessToken accessToken,
      EncryptedString refreshToken,
      UserId userId) {
    var unencryptedAccessToken = stringEncrypter.decrypt(accessToken.value());
    var unencryptedRefreshToken = stringEncrypter.decrypt(refreshToken);
    AccessToken googleAccessToken = new AccessToken(unencryptedAccessToken, Date.from(accessToken.expiresAtUtc()));
    UserCredentials credentials = UserCredentials
        .newBuilder()
        .setClientId(applicationProperties.clientId())
        .setClientSecret(applicationProperties.clientSecret())
        .setAccessToken(googleAccessToken)
        .setRefreshToken(unencryptedRefreshToken)
        .build();

    AtomicReference<ApplicationError> refreshErrorReference = new AtomicReference<>(null);
    credentials.addChangeListener(updatedCredentials -> {
      AccessToken updatedAccessToken = updatedCredentials.getAccessToken();
      var updateAccessTokenCommand = new IssueNewAccessTokenCommand(userId,
          updatedAccessToken.getTokenValue(),
          updatedAccessToken.getExpirationTime().toInstant(),
          clock.getCurrentTime());
      var updateAccessTokenResult = requestDispatcher.dispatch(updateAccessTokenCommand);
      if (updateAccessTokenResult.isFailure()) {
        refreshErrorReference.set(updateAccessTokenResult.getError());
        return;
      }

      var newRefreshToken = ((UserCredentials) updatedCredentials).getRefreshToken();
      if (newRefreshToken != null && !newRefreshToken.isEmpty()) {
        var refreshTokenCommand = new IssueNewRefreshTokenCommand(
            userId, newRefreshToken);
        var refreshTokenResult = requestDispatcher.dispatch(refreshTokenCommand);
        if (refreshTokenResult.isFailure()) {
          refreshErrorReference.set(refreshTokenResult.getError());
          return;
        }
      }
    });
    ApplicationError refreshError = refreshErrorReference.get();
    if (refreshError != null) {
      return CustomResult.failure(refreshError);
    }
    var client = new YouTube.Builder(
        httpTransport,
        jsonFactory,
        new HttpCredentialsAdapter(credentials))
        .setApplicationName("RoomPlay 2")
        .build();
    return CustomResult.success(client);
  }

}
