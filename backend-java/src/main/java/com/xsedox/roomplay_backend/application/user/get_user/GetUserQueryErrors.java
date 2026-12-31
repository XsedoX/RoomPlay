package com.xsedox.roomplay_backend.application.user.get_user;

import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.application.errors.ErrorReason;

/**
 * GetUserQueryErrors
 */
public final class GetUserQueryErrors {

  private GetUserQueryErrors() {
  }

  public static final ApplicationError USER_NOT_FOUND = ApplicationError
      .userNotFoundError("GetUserQueryErrors.USER_NOT_FOUND");
  public static final ApplicationError MUSIC_PROVIDER_NOT_FOUND = new ApplicationError(
      "GetUserQueryErrors.MUSIC_PROVIDER_NOT_FOUND",
      "Music provider not found for the user.",
      ErrorReason.NOT_FOUND);
}
