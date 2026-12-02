package com.xsedox.roomplay_backend.domain.shared.value_objects.tokens.encrypted_tokens;

import java.util.Objects;

import com.xsedox.roomplay_backend.domain.shared.DomainError;
import com.xsedox.roomplay_backend.domain.shared.contracts.Encrypter;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;

import jakarta.persistence.Embeddable;

/**
 * EncryptedToken
 */
@Embeddable
public record EncryptedToken(String value) {
  public EncryptedToken {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException(EncryptedTokenErrors.TOKEN_STRING_BLANK_OR_NULL.message());
    }
  }

  public static CustomResult<EncryptedToken, DomainError> create(String value, Encrypter tokenEncrypter) {
    if (value == null || value.isBlank()) {
      return CustomResult.failure(EncryptedTokenErrors.TOKEN_STRING_BLANK_OR_NULL);
    }
    if (Objects.isNull(tokenEncrypter)) {
      return CustomResult.failure(EncryptedTokenErrors.TOKEN_ENCRYPTER_NULL);
    }
    return CustomResult.success(new EncryptedToken(tokenEncrypter.encrypt(value)));
  }
}
