package com.xsedox.roomplay_backend.domain.external_credentials.refresh_tokens;

import com.xsedox.roomplay_backend.domain.shared.DomainError;

/**
 * EncryptedRefreshTokenErrors
 */
public final class EncryptedRefreshTokenErrors {
  private EncryptedRefreshTokenErrors() {
  }

  public static final DomainError TOKEN_ENCRYPTER_CANNOT_BE_NULL = new DomainError(
      "EncryptedRefreshTokenErrors.TOKEN_ENCRYPTER_CANNOT_BE_NULL",
      "TokenEncrypter must be provided.");
  public static DomainError REFRESH_TOKEN_STRING_BLANK_OR_NULL = new DomainError(
      "EncryptedRefreshTokenErrors.REFRESH_TOKEN_STRING_BLANK_OR_NULL",
      "EncryptedRefreshToken value must be provided.");
}
