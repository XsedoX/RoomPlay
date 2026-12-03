package com.xsedox.roomplay_backend.domain.shared.value_objects.access_tokens;

import java.time.Instant;
import java.util.Objects;

import com.xsedox.roomplay_backend.domain.shared.DomainError;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;
import com.xsedox.roomplay_backend.domain.shared.value_objects.encypted_strings.EncryptedString;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;

@Embeddable
public record AccessToken(@NotNull EncryptedString value, @NotNull Instant expiresAtUtc) {
  public AccessToken {
    Objects.requireNonNull(expiresAtUtc, "Token expiration time cannot be null");
    Objects.requireNonNull(value, "Token value must be provided");
  }

  public static CustomResult<AccessToken, DomainError> create(EncryptedString encryptedToken,
      Instant expiresAtUtc) {
    if (expiresAtUtc == null) {
      return CustomResult.failure(AccessTokenErrors.TOKEN_EXPIRATION_TIME_CANNOT_BE_NULL);
    }
    return CustomResult.success(new AccessToken(encryptedToken, expiresAtUtc));
  }
}
