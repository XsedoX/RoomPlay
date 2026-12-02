package com.xsedox.roomplay_backend.infrastructure.authentication;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.xsedox.roomplay_backend.domain.rooms.password_hashes.PasswordHash;
import com.xsedox.roomplay_backend.domain.shared.contracts.PasswordHasher;

/**
 * PasswordHasherConcrete
 */
@Service
public final class PasswordHasherConcrete implements PasswordHasher {
  private final PasswordEncoder passwordEncoder;

  public PasswordHasherConcrete(PasswordEncoder passwordEncoder) {
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public String hash(String password) {
    return passwordEncoder.encode(password);
  }

  @Override
  public boolean verify(String password, PasswordHash hashedPassword) {
    return passwordEncoder.matches(password, hashedPassword.value());
  }

}
