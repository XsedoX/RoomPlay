package com.xsedox.roomplay_backend.infrastructure.authentication;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.xsedox.roomplay_backend.domain.shared.contracts.StringHasher;
import com.xsedox.roomplay_backend.domain.shared.value_objects.hashed_strings.HashedString;

/**
 * PasswordHasherConcrete
 */
@Service
public final class PasswordHasherConcrete implements StringHasher {
  private final PasswordEncoder passwordEncoder;

  public PasswordHasherConcrete(PasswordEncoder passwordEncoder) {
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public HashedString hash(String password) {
    return new HashedString(passwordEncoder.encode(password));
  }

  @Override
  public boolean verify(String password, HashedString hashedPassword) {
    return passwordEncoder.matches(password, hashedPassword.value());
  }

}
