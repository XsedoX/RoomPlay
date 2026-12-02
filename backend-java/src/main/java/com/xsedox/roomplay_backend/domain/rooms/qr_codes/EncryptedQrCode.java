package com.xsedox.roomplay_backend.domain.rooms.qr_codes;

import java.util.Objects;

import com.xsedox.roomplay_backend.domain.shared.DomainError;
import com.xsedox.roomplay_backend.domain.shared.contracts.Encrypter;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;

/**
 * EncryptedQrCode
 */
@Embeddable
public record EncryptedQrCode(@NotNull String value) {
  public EncryptedQrCode {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException(EncryptedQrCodeErrors.QR_CODE_STRING_BLANK_OR_NULL.message());
    }
  }

  public static CustomResult<EncryptedQrCode, DomainError> create(Encrypter tokenEncrypter) {
    if (Objects.isNull(tokenEncrypter)) {
      return CustomResult.failure(EncryptedQrCodeErrors.TOKEN_ENCRYPTER_NULL);
    }
    String randomString = tokenEncrypter.generateRandomString();
    return CustomResult.success(new EncryptedQrCode(tokenEncrypter.encrypt(randomString)));
  }
}
