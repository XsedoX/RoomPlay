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
  }

  public static CustomResult<HashedString, DomainError> create(String value, StringHasher stringHasher) {
    if (value == null || value.isBlank()) {
      return CustomResult.failure(DomainError.mustBeProvided("HashedString", "value"));
    }
    var hashedString = stringHasher.hash(value);
    return CustomResult.success(hashedString);
  }

}
