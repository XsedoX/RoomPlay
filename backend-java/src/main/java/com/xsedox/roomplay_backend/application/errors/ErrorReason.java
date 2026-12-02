package com.xsedox.roomplay_backend.application.errors;

/**
 * ErrorReason
 */
public enum ErrorReason {
  FORBIDDEN("Forbidden"),
  UNKNOWN("Unknown error"),
  NOT_FOUND("Not found"),
  BAD_REQUEST("Bad request");

  private final String reason;

  public String getReason() {
    return reason;
  }

  ErrorReason(String reason) {
    this.reason = reason;
  }

  public static ErrorReason fromString(String reason) {
    for (ErrorReason errorReason : ErrorReason.values()) {
      if (errorReason.getReason().equals(reason)) {
        return errorReason;
      }
    }
    return UNKNOWN;
  }

}
