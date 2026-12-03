package com.xsedox.roomplay_backend.domain.shared.value_objects.hashed_strings;

import com.xsedox.roomplay_backend.domain.shared.DomainError;

/**
 * HashedStringsErrors
 */
public final class HashedStringErrors {
  private HashedStringErrors() {
  }

  public static DomainError STRING_HASH_INVALID_FORMAT = new DomainError(
      "HashedStringsErrors.STRING_HASH_INVALID_FORMAT", "String hash must be a valid encoded");
}
