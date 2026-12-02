package com.xsedox.roomplay_backend.application.user.get_user;

import com.xsedox.roomplay_backend.application.errors.ApplicationError;

/**
 * GetUserQueryErrors
 */
public final class GetUserQueryErrors {
  private GetUserQueryErrors() {
  }

  public static ApplicationError USER_NOT_FOUND = ApplicationError
      .userNotFoundError("GetUserQueryErrors.USER_NOT_FOUND");
}
