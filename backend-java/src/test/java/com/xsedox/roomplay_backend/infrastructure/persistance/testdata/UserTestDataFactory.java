package com.xsedox.roomplay_backend.infrastructure.persistance.testdata;

import java.time.Instant;

import com.xsedox.roomplay_backend.domain.users.User;
import com.xsedox.roomplay_backend.domain.users.devices.device_types.DeviceType;
import com.xsedox.roomplay_backend.domain.users.full_names.FullName;

/**
 * TestDataFactory
 */
public final class UserTestDataFactory {
  private UserTestDataFactory() {
  }

  public static User createUser() {
    return User.register(
        new FullName("Test", "User"),
        DeviceType.DESKTOP,
        Instant.now())
        .orElseThrowOnError(error -> new IllegalStateException(error.message()));
  }
}
