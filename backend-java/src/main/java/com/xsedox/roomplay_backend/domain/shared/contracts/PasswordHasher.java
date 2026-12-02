package com.xsedox.roomplay_backend.domain.shared.contracts;

import com.xsedox.roomplay_backend.domain.rooms.password_hashes.PasswordHash;

/**
 * PasswordHasher
 */
public interface PasswordHasher {
  String hash(String password);

  boolean verify(String password, PasswordHash hashedPassword);
}
