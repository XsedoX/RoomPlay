package com.xsedox.roomplay_backend.application.user.login_register_user;

import java.time.Instant;

import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * CredentialsDto
 */
public final record CredentialsDto(
    @NotBlank @Max(255) String externalId,
    @NotBlank @Max(255) String accessToken,
    @Nullable @Max(255) String refreshToken,
    @NotNull MusicProvider musicProvider,
    @NotNull Instant accessTokenExpiresAtUtc,
    @NotNull Instant accessTokenIssuedAtUtc) {
}
