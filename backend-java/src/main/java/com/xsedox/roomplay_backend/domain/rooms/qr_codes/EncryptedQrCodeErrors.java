package com.xsedox.roomplay_backend.domain.rooms.qr_codes;

import com.xsedox.roomplay_backend.domain.shared.DomainError;

/**
 * EncryptedQrCodeErrors
 */
public final class EncryptedQrCodeErrors {
  private EncryptedQrCodeErrors() {
  }

  public static final DomainError TOKEN_ENCRYPTER_NULL = new DomainError(
      "EncryptedQrCodeErrors.TOKEN_ENCRYPTER_NULL", "The token encrypter must be provided");
  public static DomainError QR_CODE_STRING_BLANK_OR_NULL = new DomainError(
      "EncryptedQrCodeErrors.QR_CODE_STRING_BLANK_OR_NULL", "The QR code must be provided");
}
