package com.xsedox.roomplay_backend.domain.shared.contracts;

/**
 * TokenEncrypter
 */
public interface Encrypter {
  public String encrypt(String token);

  public String decrypt(String token);

  public String generateRandomString();
}
