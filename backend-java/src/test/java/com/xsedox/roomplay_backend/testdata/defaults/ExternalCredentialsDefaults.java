package com.xsedox.roomplay_backend.testdata.defaults;

import java.time.Instant;

import com.xsedox.roomplay_backend.domain.shared.value_objects.access_tokens.AccessToken;
import com.xsedox.roomplay_backend.domain.shared.value_objects.encypted_strings.EncryptedString;
import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;

public final class ExternalCredentialsDefaults {
  public static final Instant ACCESS_TOKEN_ISSUED_AT = Instant.parse("2023-01-01T00:00:00Z");
  public static final Instant ACCESS_TOKEN_EXPIRES_AT = ACCESS_TOKEN_ISSUED_AT.plusSeconds(3600);
  public static final String EXTERNAL_ID = "test-external-id";
  public static final EncryptedString ENCRYPTED_REFRESH_TOKEN = new EncryptedString("test-encrypted-refresh-token");
  public static final MusicProvider MUSIC_PROVIDER = MusicProvider.YOUTUBE;
  public static final AccessToken ACCESS_TOKEN = AccessToken.create(ENCRYPTED_REFRESH_TOKEN, ACCESS_TOKEN_EXPIRES_AT)
      .orElseThrowOnError((_) -> new IllegalStateException("Failed to create access token for test data"));

  private ExternalCredentialsDefaults() {
  }
}
