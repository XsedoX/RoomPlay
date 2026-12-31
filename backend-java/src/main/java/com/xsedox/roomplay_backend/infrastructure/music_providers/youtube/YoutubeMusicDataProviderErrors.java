package com.xsedox.roomplay_backend.infrastructure.music_providers.youtube;

import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.application.errors.ErrorReason;

/**
 * YoutubeMusicDataProviderErrors
 */
public final class YoutubeMusicDataProviderErrors {
  public static final ApplicationError YOUTUBE_SEARCH_QUOTA_EXCEEDED = new ApplicationError(
      "YoutubeMusicDataProviderErrors.YOUTUBE_SEARCH_QUOTA_EXCEEDED", "Youtube quota reached.",
      ErrorReason.BAD_REQUEST);

  public static final ApplicationError YOUTUBE_API_ERROR = new ApplicationError(
      "YoutubeMusicDataProviderErrors.YOUTUBE_API_ERROR", "Youtube API error.", ErrorReason.UNKNOWN);

  private YoutubeMusicDataProviderErrors() {
  }

}
