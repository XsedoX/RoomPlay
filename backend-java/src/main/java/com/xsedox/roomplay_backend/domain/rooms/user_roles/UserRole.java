package com.xsedox.roomplay_backend.domain.rooms.user_roles;

import com.xsedox.roomplay_backend.domain.shared.DomainError;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;

public enum UserRole {
  HOST("host"),
  INITIATED("initiated"),
  MEMBER("member");

  private final String value;

  public String getValue() {
    return value;
  }

  UserRole(String value) {
    this.value = value;
  }

  public static CustomResult<UserRole, DomainError> fromValue(String raw) {
    for (UserRole ur : values()) {
      if (ur.value.equals(raw))
        return CustomResult.success(ur);
    }
    return CustomResult.failure(UserRoleErrors.INVALID_USER_ROLE);
  }

  public boolean isHost() {
    return this == HOST;
  }

  public boolean isInitiated() {
    return this == INITIATED;
  }

  public boolean isMember() {
    return this == MEMBER;
  }

  public boolean canCreateOrJoinRoom() {
    return this == INITIATED;
  }

  public boolean isInRoom() {
    return this == MEMBER || this == HOST;
  }
}
