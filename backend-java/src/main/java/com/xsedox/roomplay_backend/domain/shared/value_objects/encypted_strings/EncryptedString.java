package com.xsedox.roomplay_backend.domain.shared.value_objects.encypted_strings;

import com.xsedox.roomplay_backend.domain.shared.DomainError;
import com.xsedox.roomplay_backend.domain.shared.contracts.StringEncrypter;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;

import jakarta.persistence.Embeddable;

/**
 * EncryptedString
 */
@Embeddable
public final record EncryptedString(String value) {
  public EncryptedString {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("EncryptedString cannot be null or blank");
    }
  }

  public static CustomResult<EncryptedString, DomainError> create(String value, StringEncrypter stringEncrypter) {
    if (value == null || value.isBlank()) {
      return CustomResult.failure(DomainError.mustBeProvided("EncryptedString", "value"));
    }
    var encryptedString = stringEncrypter.encrypt(value);
    return CustomResult.success(encryptedString);
  }
}
