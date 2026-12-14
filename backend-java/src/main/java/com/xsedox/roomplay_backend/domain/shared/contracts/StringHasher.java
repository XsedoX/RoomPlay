package com.xsedox.roomplay_backend.domain.shared.contracts;

import com.xsedox.roomplay_backend.domain.shared.value_objects.hashed_strings.HashedString;

/**
 * PasswordHasher
 */
public interface StringHasher {
  HashedString hash(String value);

  boolean verify(String thisValue, HashedString toThisValue);
}
