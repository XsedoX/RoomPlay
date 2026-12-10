package com.xsedox.roomplay_backend.testdata.builders;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import org.springframework.test.util.ReflectionTestUtils;

import com.xsedox.roomplay_backend.domain.users.User;
import com.xsedox.roomplay_backend.domain.users.UserId;
import com.xsedox.roomplay_backend.domain.users.devices.Device;
import com.xsedox.roomplay_backend.domain.users.devices.device_states.DeviceState;
import com.xsedox.roomplay_backend.domain.users.devices.device_types.DeviceType;
import com.xsedox.roomplay_backend.domain.users.full_names.FullName;
import com.xsedox.roomplay_backend.testdata.defaults.DeviceDefaults;
import com.xsedox.roomplay_backend.testdata.defaults.UserDefaults;

public final class UserTestDataBuilder {
  private FullName defaultFullName = UserDefaults.FULL_NAME;
  private UserId defaultUserId;
  private Set<Device> defaultDevices;

  private UserTestDataBuilder() {
  }

  public static UserTestDataBuilder user() {
    return new UserTestDataBuilder();
  }

  public UserTestDataBuilder withFullName(FullName fullName) {
    defaultFullName = fullName;
    return this;
  }

  public UserTestDataBuilder withDevices(Set<Device> devices) {
    defaultDevices = devices == null ? null : Set.copyOf(devices);
    return this;
  }

  public UserTestDataBuilder withId(UserId userId) {
    defaultUserId = userId;
    return this;
  }

  public User build() {
    var user = User.register(defaultFullName,
        DeviceDefaults.DEVICE_TYPE,
        DeviceDefaults.LAST_LOGGED_IN_UTC)
        .orElseThrowOnError(error -> new IllegalStateException(error.message()));
    if (defaultDevices == null) {
      DeviceTestDataBuilder.applyState(user.getDevices().iterator().next(), DeviceDefaults.FRIENDLY_NAME,
          DeviceDefaults.IS_HOST, DeviceDefaults.DEVICE_STATE);
    } else {
      ReflectionTestUtils.setField(user, "devices", new HashSet<>(defaultDevices));
    }
    if (defaultUserId != null) {
      ReflectionTestUtils.setField(user, "id", defaultUserId);
    }
    return user;
  }

  public static final class DeviceTestDataBuilder {
    private DeviceType defaultDeviceType = DeviceDefaults.DEVICE_TYPE;
    private Instant defaultLastLoggedInUtc = DeviceDefaults.LAST_LOGGED_IN_UTC;
    private String defaultFriendlyName = DeviceDefaults.FRIENDLY_NAME;
    private boolean defaultIsHost = DeviceDefaults.IS_HOST;
    private DeviceState defaultDeviceState = DeviceDefaults.DEVICE_STATE;

    private DeviceTestDataBuilder() {
    }

    public static DeviceTestDataBuilder device() {
      return new DeviceTestDataBuilder();
    }

    public DeviceTestDataBuilder withDeviceType(DeviceType deviceType) {
      defaultDeviceType = deviceType;
      return this;
    }

    public DeviceTestDataBuilder withLastLoggedInUtc(Instant lastLoggedInUtc) {
      defaultLastLoggedInUtc = lastLoggedInUtc;
      return this;
    }

    public DeviceTestDataBuilder withFriendlyName(String friendlyName) {
      defaultFriendlyName = friendlyName;
      return this;
    }

    public DeviceTestDataBuilder withIsHost(boolean isHost) {
      defaultIsHost = isHost;
      return this;
    }

    public DeviceTestDataBuilder withDeviceState(DeviceState deviceState) {
      defaultDeviceState = deviceState;
      return this;
    }

    public Device build() {
      var device = Device.create(defaultDeviceType, defaultLastLoggedInUtc)
          .orElseThrowOnError(error -> new IllegalStateException(error.message()));
      applyState(device, defaultFriendlyName, defaultIsHost, defaultDeviceState);
      return device;
    }

    private static void applyState(Device device, String friendlyName, boolean isHost, DeviceState deviceState) {
      // The domain does not yet expose operations for these device properties.
      if (friendlyName != null) {
        ReflectionTestUtils.setField(device, "friendlyName", friendlyName);
      }
      ReflectionTestUtils.setField(device, "isHost", isHost);
      ReflectionTestUtils.setField(device, "deviceState", deviceState);
    }
  }
}
