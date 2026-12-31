package com.xsedox.roomplay_backend.application.song.search_songs;

import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.application.errors.ErrorReason;

/**
 * SearchSongsErrors
 */
public final class SearchSongsErrors {
  private SearchSongsErrors() {
  }

  public static ApplicationError EXTERNAL_CREDENTIALS_NOT_FOUND = new ApplicationError(
      "SearchSongsErrors.EXTERNAL_CREDENTIALS_NOT_FOUND",
      "Access token not found for the user.",
      ErrorReason.NOT_FOUND);

}
