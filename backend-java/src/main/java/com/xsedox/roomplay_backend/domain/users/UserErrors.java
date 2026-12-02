package com.xsedox.roomplay_backend.domain.users;

import com.xsedox.roomplay_backend.domain.shared.DomainError;

/**
 * UserErrors
 */
public final class UserErrors {
  private UserErrors() {
  }

  public static final DomainError ALREADY_IN_ROOM = new DomainError("UserErrors.ALREADY_IN_ROOM",
      "User is already in a room");

  public static DomainError DEVICE_NOT_FOUND = new DomainError("UserErrors.DEVICE_NOT_FOUND",
      "Device with the given ID not found");

}
