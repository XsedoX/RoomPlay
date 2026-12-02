package com.xsedox.roomplay_backend.domain.external_credentials.refresh_tokens;

import com.xsedox.roomplay_backend.domain.shared.DomainError;
import com.xsedox.roomplay_backend.domain.shared.contracts.Encrypter;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;

import jakarta.persistence.Embeddable;

/**
 * EncryptedRefreshToken
 */
@Embeddable
public record EncryptedRefreshToken(String value) {
  public EncryptedRefreshToken {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException(EncryptedRefreshTokenErrors.REFRESH_TOKEN_STRING_BLANK_OR_NULL.message());
    }
  }

  public static CustomResult<EncryptedRefreshToken, DomainError> create(String value, Encrypter tokenEncrypter) {
    if (value == null || value.isBlank()) {
      return CustomResult.failure(EncryptedRefreshTokenErrors.REFRESH_TOKEN_STRING_BLANK_OR_NULL);
    }
    if (tokenEncrypter == null) {
      return CustomResult.failure(EncryptedRefreshTokenErrors.TOKEN_ENCRYPTER_CANNOT_BE_NULL);
    }
    return CustomResult.success(new EncryptedRefreshToken(tokenEncrypter.encrypt(value)));
  }
}
