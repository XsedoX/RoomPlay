package com.xsedox.roomplay_backend.application.user.login_register_user;

import com.xsedox.roomplay_backend.domain.users.devices.DeviceId;
import com.xsedox.roomplay_backend.domain.users.devices.device_types.DeviceType;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;

/**
 * DeviceDto
 */
public final record DeviceDto(@Nullable DeviceId deviceId, @NotNull DeviceType deviceType) {
}
