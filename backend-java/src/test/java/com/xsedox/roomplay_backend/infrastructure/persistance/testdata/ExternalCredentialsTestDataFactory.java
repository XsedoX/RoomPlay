package com.xsedox.roomplay_backend.infrastructure.persistance.testdata;

import java.time.Instant;

import com.xsedox.roomplay_backend.domain.external_credentials.ExternalCredentials;
import com.xsedox.roomplay_backend.domain.external_credentials.refresh_tokens.EncryptedRefreshToken;
import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;
import com.xsedox.roomplay_backend.domain.shared.value_objects.tokens.Token;
import com.xsedox.roomplay_backend.domain.shared.value_objects.tokens.encrypted_tokens.EncryptedToken;
import com.xsedox.roomplay_backend.domain.users.UserId;

/**
 * ExternalCredentialsTestDataFactory
 */
public final class ExternalCredentialsTestDataFactory {
  private ExternalCredentialsTestDataFactory() {
  }

  public static ExternalCredentials createExternalCredentials() {
    return createExternalCredentials(UserId.create());
  }

  public static Token createToken() {
    var issuedAt = Instant.now();
    return new Token(new EncryptedToken("test-encrypted-access-token"), issuedAt.plusSeconds(3600));
  }

  public static EncryptedRefreshToken createEncryptedRefreshToken() {
    return new EncryptedRefreshToken("test-encrypted-refresh-token");
  }

  public static ExternalCredentials createExternalCredentials(UserId userId) {
    var issuedAt = Instant.now();
    return ExternalCredentials.create(
        userId,
        "test-external-id-" + userId.value(),
        createToken(),
        createEncryptedRefreshToken(),
        MusicProvider.SPOTIFY,
        issuedAt)
        .orElseThrowOnError(error -> new IllegalStateException(error.message()));
  }
}
