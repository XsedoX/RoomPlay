package com.xsedox.roomplay_backend.domain.shared.value_objects.hashed_strings;

import com.xsedox.roomplay_backend.domain.shared.DomainError;
import com.xsedox.roomplay_backend.domain.shared.contracts.StringHasher;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;

import jakarta.persistence.Embeddable;

/**
 * HashedString
 */
@Embeddable
public final record HashedString(String value) {
  public HashedString {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("HashedString cannot be null or blank");
    }
    if (!value.startsWith("$")) {
      throw new IllegalArgumentException(HashedStringErrors.STRING_HASH_INVALID_FORMAT.message());
    }
  }

  public static CustomResult<HashedString, DomainError> create(String value, StringHasher stringHasher) {
    if (value == null || value.isBlank()) {
      return CustomResult.failure(DomainError.mustBeProvided("HashedString", "value"));
    }
    if (!value.startsWith("$")) {
      return CustomResult.failure(HashedStringErrors.STRING_HASH_INVALID_FORMAT);
    }
    var hashedString = stringHasher.hash(value);
    return CustomResult.success(hashedString);
  }

}
