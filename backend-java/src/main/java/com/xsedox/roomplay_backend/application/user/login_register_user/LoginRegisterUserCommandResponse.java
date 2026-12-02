package com.xsedox.roomplay_backend.application.user.login_register_user;

import com.xsedox.roomplay_backend.domain.users.UserId;
import com.xsedox.roomplay_backend.domain.users.devices.DeviceId;

/**
 * LoginRegisterUserResponse
 */
public final record LoginRegisterUserCommandResponse(UserId userId, DeviceId deviceId) {
}
