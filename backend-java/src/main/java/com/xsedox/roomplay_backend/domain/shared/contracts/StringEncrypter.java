package com.xsedox.roomplay_backend.domain.shared.contracts;

import com.xsedox.roomplay_backend.domain.shared.value_objects.encypted_strings.EncryptedString;

/**
 * TokenEncrypter
 */
public interface StringEncrypter {
  public EncryptedString encrypt(String token);

  public String decrypt(EncryptedString token);

  public String generateRandomString();
}
