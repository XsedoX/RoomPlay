package com.xsedox.roomplay_backend.testdata.defaults;

import java.time.Instant;

import com.xsedox.roomplay_backend.domain.users.devices.device_states.DeviceState;
import com.xsedox.roomplay_backend.domain.users.devices.device_types.DeviceType;

public final class DeviceDefaults {
  public static final DeviceType DEVICE_TYPE = DeviceType.MOBILE;
  public static final Instant LAST_LOGGED_IN_UTC = Instant.parse("2024-01-01T00:00:00Z");
  public static final String FRIENDLY_NAME = "Test Device";
  public static final boolean IS_HOST = true;
  public static final DeviceState DEVICE_STATE = DeviceState.ONLINE;

  private DeviceDefaults() {
  }
}
