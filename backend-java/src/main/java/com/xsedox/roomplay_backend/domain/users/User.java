package com.xsedox.roomplay_backend.domain.users;

import java.time.Instant;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import com.xsedox.roomplay_backend.domain.shared.AbstractAggregateRoot;
import com.xsedox.roomplay_backend.domain.shared.DomainError;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;
import com.xsedox.roomplay_backend.domain.shared.result.Failure;
import com.xsedox.roomplay_backend.domain.shared.result.Success;
import com.xsedox.roomplay_backend.domain.users.devices.Device;
import com.xsedox.roomplay_backend.domain.users.devices.DeviceId;
import com.xsedox.roomplay_backend.domain.users.devices.device_types.DeviceType;
import com.xsedox.roomplay_backend.domain.users.full_names.FullName;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "users")
public class User extends AbstractAggregateRoot<UserId> {
  @Embedded
  private FullName fullName;
  @NotNull
  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
  @JoinColumn(name = "user_id", nullable = false)
  private Set<Device> devices = new HashSet<>();

  public FullName getFullName() {
    return fullName;
  }

  public Set<Device> getDevices() {
    return Collections.unmodifiableSet(devices);
  }

  protected User() {
  }

  private User(UserId id, FullName fullName, Set<Device> devices) {
    super(id);
    this.fullName = fullName;
    this.devices = devices;
  }

  public void changeFullName(FullName newFullName) {
    this.fullName = newFullName;
  }

  public boolean checkDeviceOwnership(DeviceId deviceId) {
    return this.devices.stream().anyMatch(device -> device.getId().equals(deviceId));
  }

  public void refreshDeviceState(DeviceId deviceId, Instant lastLoggedInUtc) {
    Optional<Device> deviceOptional = getDeviceById(deviceId);
    if (deviceOptional.isPresent()) {
      Device device = deviceOptional.get();
      device.refreshDeviceState(lastLoggedInUtc);
    }
  }

  private Optional<Device> getDeviceById(DeviceId deviceId) {
    return this.devices.stream()
        .filter(device -> device.getId().equals(deviceId))
        .findFirst();
  }

  public Device getMostRecentDevice() {
    return this.devices.stream().max(Comparator.comparing(Device::getLastLoggedInUtc))
        .orElseThrow(() -> new IllegalStateException("No devices found for the user"));
  }

  public DeviceId loginWithNewDevice(DeviceType deviceType, Instant currentTime) {
    CustomResult<Device, DomainError> deviceResult = Device.create(deviceType, currentTime);
    Device device;
    switch (deviceResult) {
      case

          Success(var createdDevice):
        device = createdDevice;
        break;
      case

          Failure(var error):
        throw new IllegalStateException("Failed to create a new device: " + error);
      default:
        throw new IllegalStateException("Unexpected value: " + deviceResult);
    }

    this.devices.add(device);
    return device.getId();

  }

  public static CustomResult<User, DomainError> register(FullName fullName, DeviceType deviceType,
      Instant deviceLastLoggedInUtc) {
    CustomResult<Device, DomainError> deviceResult = Device.create(deviceType, deviceLastLoggedInUtc);
    Device device;
    switch (deviceResult) {
      case Success(var createdDevice):
        device = createdDevice;
        break;
      case Failure(var error):
        return CustomResult.failure(error);
      default:
        throw new IllegalStateException("Unexpected value: " + deviceResult);
    }

    User user = new User(UserId.create(),
        fullName,
        new HashSet<>(Set.of(device)));
    return CustomResult.success(user);
  }
}
