package com.xsedox.roomplay_backend.infrastructure.authentication;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.security.crypto.codec.Hex;
import org.springframework.security.crypto.encrypt.AesGcmBytesEncryptor;
import org.springframework.security.crypto.keygen.KeyGenerators;
import org.springframework.stereotype.Service;

import com.xsedox.roomplay_backend.domain.shared.contracts.Encrypter;
import com.xsedox.roomplay_backend.infrastructure.config.SecurityProperties;

/**
 * TokenEncryperConcrete
 */
@Service
public final class EncryperConcrete implements Encrypter {
  private final AesGcmBytesEncryptor textEncryptor;

  public EncryperConcrete(SecurityProperties securityProperties) {
    this.textEncryptor = AesGcmBytesEncryptor.withPassword(securityProperties.encryptionPassword(),
        securityProperties.encryptionKey()).build();
  }

  @Override
  public String encrypt(String token) {
    byte[] encryptedBytes = textEncryptor.encrypt(token.getBytes(StandardCharsets.UTF_8));
    return new String(Hex.encode(encryptedBytes));
  }

  @Override
  public String decrypt(String token) {
    byte[] encryptedBytes = Hex.decode(token);
    byte[] decryptedBytes = textEncryptor.decrypt(encryptedBytes);
    return new String(decryptedBytes, StandardCharsets.UTF_8);
  }

  @Override
  public String generateRandomString() {
    return Base64.getUrlEncoder()
        .withoutPadding()
        .encodeToString(KeyGenerators.secureRandom(24).generateKey());
  }
}
