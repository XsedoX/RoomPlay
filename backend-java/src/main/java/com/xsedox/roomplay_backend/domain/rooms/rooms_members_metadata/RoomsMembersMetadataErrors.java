package com.xsedox.roomplay_backend.domain.rooms.rooms_members_metadata;

import com.xsedox.roomplay_backend.domain.shared.DomainError;

/**
 * RoomsMetadataErrors
 */
public final class RoomsMembersMetadataErrors {
  private RoomsMembersMetadataErrors() {
  }

  public static DomainError USER_ID_MUST_BE_PROVIDED = new DomainError(
      "RoomsMembersMetadataErrors.USER_ID_MUST_BE_PROVIDED",
      "UserId must be provided.");

  public static DomainError USER_ROLE_MUST_BE_PROVIDED = new DomainError(
      "RoomsMembersMetadataErrors.USER_ROLE_MUST_BE_PROVIDED",
      "UserRole must be provided.");

}
