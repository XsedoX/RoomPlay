package com.xsedox.roomplay_backend.domain.shared.value_objects.access_tokens;

import java.time.Instant;
import java.util.Objects;

import com.xsedox.roomplay_backend.domain.shared.DomainError;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;
import com.xsedox.roomplay_backend.domain.shared.value_objects.encypted_strings.EncryptedString;

import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;

@Embeddable
@Access(AccessType.FIELD)
public class AccessToken {
  @NotNull
  private EncryptedString value;

  @NotNull
  private Instant expiresAtUtc;

  protected AccessToken() {
    // Required by JPA.
  }

  private AccessToken(EncryptedString value, Instant expiresAtUtc) {
    this.value = Objects.requireNonNull(value, AccessTokenErrors.TOKEN_VALUE_CANNOT_BE_NULL_OR_BLANK.message());
    this.expiresAtUtc = Objects.requireNonNull(expiresAtUtc,
        AccessTokenErrors.TOKEN_EXPIRATION_TIME_CANNOT_BE_NULL.message());
  }

  public static CustomResult<AccessToken, DomainError> create(
      EncryptedString encryptedToken, Instant expiresAtUtc) {
    if (expiresAtUtc == null) {
      return CustomResult.failure(AccessTokenErrors.TOKEN_EXPIRATION_TIME_CANNOT_BE_NULL);
    }
    if (encryptedToken == null || encryptedToken.value().isBlank()) {
      return CustomResult.failure(AccessTokenErrors.TOKEN_VALUE_CANNOT_BE_NULL_OR_BLANK);
    }
    return CustomResult.success(new AccessToken(encryptedToken, expiresAtUtc));
  }

  public EncryptedString value() {
    return value;
  }

  public Instant expiresAtUtc() {
    return expiresAtUtc;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other)
      return true;
    if (other == null || getClass() != other.getClass())
      return false;
    AccessToken that = (AccessToken) other;
    return Objects.equals(value, that.value)
        && Objects.equals(expiresAtUtc, that.expiresAtUtc);
  }

  @Override
  public int hashCode() {
    return Objects.hash(value, expiresAtUtc);
  }
}
