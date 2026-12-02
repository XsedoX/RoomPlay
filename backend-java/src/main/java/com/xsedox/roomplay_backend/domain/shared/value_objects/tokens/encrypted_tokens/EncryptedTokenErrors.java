package com.xsedox.roomplay_backend.domain.shared.value_objects.tokens.encrypted_tokens;

import com.xsedox.roomplay_backend.domain.shared.DomainError;

/**
 * EncryptedTokenErrors
 */
public final class EncryptedTokenErrors {
  private EncryptedTokenErrors() {
  }

  public static DomainError TOKEN_STRING_BLANK_OR_NULL = new DomainError(
      "EncryptedTokenErrors.TOKEN_STRING_BLANK_OR_NULL",
      "Token string must be provided");
  public static DomainError TOKEN_ENCRYPTER_NULL = new DomainError(
      "EncryptedTokenErrors.TOKEN_ENCRYPTER_NULL",
      "Token encrypter must be provided");

}
