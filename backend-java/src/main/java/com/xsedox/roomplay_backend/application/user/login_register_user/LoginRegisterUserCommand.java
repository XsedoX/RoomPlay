package com.xsedox.roomplay_backend.application.user.login_register_user;

import com.xsedox.roomplay_backend.application.contracts.messaging.Command;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * LoginRegisterUserCommand
 */
public final record LoginRegisterUserCommand(
    @NotBlank @Max(255) String name,
    @NotBlank @Max(255) String surname,
    @NotNull DeviceDto deviceDto,
    @NotNull CredentialsDto credentialsDto)
    implements Command<LoginRegisterUserCommandResponse> {
}
