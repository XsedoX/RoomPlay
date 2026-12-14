package com.xsedox.roomplay_backend.testdata.defaults;

import java.util.UUID;

import com.xsedox.roomplay_backend.domain.users.UserId;
import com.xsedox.roomplay_backend.domain.users.full_names.FullName;

public final class UserDefaults {
  public static final UserId USER_ID = new UserId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
  public static final FullName FULL_NAME = new FullName("Test", "User");

  private UserDefaults() {
  }
}
