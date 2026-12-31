package com.xsedox.roomplay_backend.testdata.builders;

import java.time.Instant;

import com.xsedox.roomplay_backend.domain.external_credentials.ExternalCredentials;
import com.xsedox.roomplay_backend.domain.shared.value_objects.access_tokens.AccessToken;
import com.xsedox.roomplay_backend.domain.shared.value_objects.encypted_strings.EncryptedString;
import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;
import com.xsedox.roomplay_backend.domain.users.UserId;
import com.xsedox.roomplay_backend.testdata.defaults.ExternalCredentialsDefaults;
import com.xsedox.roomplay_backend.testdata.defaults.UserDefaults;

/**
 * ExternalCredentialsTestDataFactory
 */
public final class ExternalCredentialsTestDataBuilder {
  private Instant defaultAccessTokenIssuedAt = ExternalCredentialsDefaults.ACCESS_TOKEN_ISSUED_AT;
  private String defaultExternalId = ExternalCredentialsDefaults.EXTERNAL_ID;
  private EncryptedString defaultEncryptedRefreshToken = ExternalCredentialsDefaults.ENCRYPTED_REFRESH_TOKEN;
  private MusicProvider defaultMusicProvider = ExternalCredentialsDefaults.MUSIC_PROVIDER;
  private AccessToken defaultAccessToken = ExternalCredentialsDefaults.ACCESS_TOKEN;
  private UserId defaultUserId = UserDefaults.USER_ID;

  private ExternalCredentialsTestDataBuilder() {
  }

  public static ExternalCredentialsTestDataBuilder externalCredentials() {
    return new ExternalCredentialsTestDataBuilder();
  }

  public ExternalCredentialsTestDataBuilder withUserId(UserId userId) {
    defaultUserId = userId;
    return this;
  }

  public ExternalCredentialsTestDataBuilder withExternalId(String externalId) {
    defaultExternalId = externalId;
    return this;
  }

  public ExternalCredentialsTestDataBuilder withAccessToken(AccessToken accessToken) {
    defaultAccessToken = accessToken;
    return this;
  }

  public ExternalCredentialsTestDataBuilder withEncryptedRefreshToken(EncryptedString encryptedRefreshToken) {
    defaultEncryptedRefreshToken = encryptedRefreshToken;
    return this;
  }

  public ExternalCredentialsTestDataBuilder withMusicProvider(MusicProvider musicProvider) {
    defaultMusicProvider = musicProvider;
    return this;
  }

  public ExternalCredentialsTestDataBuilder withAccessTokenIssuedAt(Instant issuedAt) {
    defaultAccessTokenIssuedAt = issuedAt;
    return this;
  }

  public static AccessToken createToken() {
    var issuedAt = Instant.now();
    return AccessToken.create(new EncryptedString("test-encrypted-access-token"), issuedAt.plusSeconds(3600))
        .orElseThrowOnError((_) -> new IllegalStateException("Failed to create AccessToken"));
  }

  public static EncryptedString createEncryptedRefreshToken() {
    return new EncryptedString("test-encrypted-refresh-token");
  }

  public ExternalCredentials build() {
    return ExternalCredentials
        .create(defaultUserId, defaultExternalId, defaultAccessToken, defaultEncryptedRefreshToken,
            defaultMusicProvider, defaultAccessTokenIssuedAt)
        .orElseThrowOnError((_) -> new IllegalStateException("Failed to create ExternalCredentials"));
  }

}
