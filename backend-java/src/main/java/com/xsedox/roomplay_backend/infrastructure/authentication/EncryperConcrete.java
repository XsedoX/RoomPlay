package com.xsedox.roomplay_backend.infrastructure.authentication;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.security.crypto.codec.Hex;
import org.springframework.security.crypto.encrypt.AesGcmBytesEncryptor;
import org.springframework.security.crypto.keygen.KeyGenerators;
import org.springframework.stereotype.Service;

import com.xsedox.roomplay_backend.domain.shared.contracts.StringEncrypter;
import com.xsedox.roomplay_backend.domain.shared.value_objects.encypted_strings.EncryptedString;
import com.xsedox.roomplay_backend.infrastructure.config.ApplicationProperties;

/**
 * TokenEncryperConcrete
 */
@Service
public final class EncryperConcrete implements StringEncrypter {
  private final AesGcmBytesEncryptor textEncryptor;

  public EncryperConcrete(ApplicationProperties securityProperties) {
    this.textEncryptor = AesGcmBytesEncryptor.withPassword(securityProperties.encryptionPassword(),
        securityProperties.encryptionKey()).build();
  }

  @Override
  public EncryptedString encrypt(String token) {
    byte[] encryptedBytes = textEncryptor.encrypt(token.getBytes(StandardCharsets.UTF_8));
    var string = new String(Hex.encode(encryptedBytes));
    return new EncryptedString(string);
  }

  @Override
  public String decrypt(EncryptedString token) {
    byte[] encryptedBytes = Hex.decode(token.value());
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
