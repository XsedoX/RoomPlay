package com.xsedox.roomplay_backend.application.errors;

import com.xsedox.roomplay_backend.domain.shared.DomainError;

/**
 * ApplicationError
 */
public record ApplicationError(String code, String message, ErrorReason reason) {
  public static ApplicationError UNKNOWN_ERROR = new ApplicationError("UNKNOWN_ERROR", "An unknown error occurred.",
      ErrorReason.UNKNOWN);

  public static ApplicationError fromDomainError(String code, DomainError domainError) {
    return new ApplicationError(code, domainError.message(), ErrorReason.BAD_REQUEST);
  }

  public static ApplicationError userNotFoundError(String code) {
    return new ApplicationError(code, "User not found.", ErrorReason.NOT_FOUND);
  }

  public static ApplicationError userNotAllowedError(String code) {
    return new ApplicationError(code, "User is not allowed to perform this action.", ErrorReason.FORBIDDEN);
  }
}
