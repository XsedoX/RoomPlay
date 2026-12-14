package com.xsedox.roomplay_backend.testdata.defaults;

import java.time.Instant;

import com.xsedox.roomplay_backend.domain.rooms.user_roles.UserRole;

public final class RoomsMembersMetadataDefaults {
  public static final UserRole ROLE = UserRole.MEMBER;
  public static final Instant BOOST_USED_AT = null;

  private RoomsMembersMetadataDefaults() {
  }
}
