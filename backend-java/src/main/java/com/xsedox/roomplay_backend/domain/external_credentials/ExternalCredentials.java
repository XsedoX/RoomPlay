package com.xsedox.roomplay_backend.domain.external_credentials;

import java.time.Instant;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.xsedox.roomplay_backend.domain.shared.AbstractAggregateRoot;
import com.xsedox.roomplay_backend.domain.shared.DomainError;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;
import com.xsedox.roomplay_backend.domain.shared.value_objects.access_tokens.AccessToken;
import com.xsedox.roomplay_backend.domain.shared.value_objects.encypted_strings.EncryptedString;
import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;
import com.xsedox.roomplay_backend.domain.users.UserId;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "external_credentials")
@AttributeOverride(name = "id.value", column = @Column(name = "user_id"))
public class ExternalCredentials extends AbstractAggregateRoot<UserId> {
  @NotNull
  @Column(unique = true)
  private String externalId;
  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "value.value", column = @Column(name = "access_token")),
      @AttributeOverride(name = "expiresAtUtc", column = @Column(name = "access_token_expires_at_utc"))
  })
  private AccessToken accessToken;
  @NotNull
  @Embedded
  @AttributeOverride(name = "value", column = @Column(name = "refresh_token"))
  private EncryptedString refreshToken;
  @NotNull
  @JdbcTypeCode(SqlTypes.NAMED_ENUM)
  @Column(columnDefinition = "music_provider")
  private MusicProvider musicProvider;
  @NotNull
  private Instant accessTokenIssuedAtUtc;

  protected ExternalCredentials() {
  }

  private ExternalCredentials(UserId id, String externalId, AccessToken accessToken, EncryptedString refreshToken,
      MusicProvider musicProvider, Instant accessTokenIssuedAtUtc) {
    super(id);
    this.externalId = externalId;
    this.accessToken = accessToken;
    this.refreshToken = refreshToken;
    this.musicProvider = musicProvider;
    this.accessTokenIssuedAtUtc = accessTokenIssuedAtUtc;
  }

  public static CustomResult<ExternalCredentials, DomainError> create(UserId id, String externalId,
      AccessToken accessToken,
      EncryptedString refreshToken,
      MusicProvider musicProvider,
      Instant accessTokenIssuedAtUtc) {
    if (externalId == null || externalId.isBlank()) {
      return CustomResult.failure(ExternalCredentialsErrors.EXTERNAL_ID_CANNOT_BE_NULL_OR_BLANK);
    }
    if (accessToken == null) {
      return CustomResult.failure(ExternalCredentialsErrors.ACCESS_TOKEN_CANNOT_BE_NULL);
    }
    if (refreshToken == null) {
      return CustomResult.failure(ExternalCredentialsErrors.REFRESH_TOKEN_CANNOT_BE_NULL);
    }
    if (musicProvider == null) {
      return CustomResult.failure(ExternalCredentialsErrors.MUSIC_PROVIDER_CANNOT_BE_NULL);
    }
    if (accessTokenIssuedAtUtc == null) {
      return CustomResult.failure(ExternalCredentialsErrors.ACCESS_TOKEN_ISSUED_AT_UTC_CANNOT_BE_NULL);
    }

    return CustomResult.success(new ExternalCredentials(id, externalId, accessToken, refreshToken, musicProvider,
        accessTokenIssuedAtUtc));
  }

  public void issueNewAccessToken(AccessToken newAccessToken, Instant newAccessTokenIssuedAtUtc) {
    this.accessToken = newAccessToken;
    this.accessTokenIssuedAtUtc = newAccessTokenIssuedAtUtc;
  }

  public void issueNewRefreshToken(EncryptedString newRefreshToken) {
    this.refreshToken = newRefreshToken;
  }

  public String getExternalId() {
    return externalId;
  }

  public EncryptedString getRefreshToken() {
    return refreshToken;
  }

  public MusicProvider getMusicProvider() {
    return musicProvider;
  }

  public Instant getAccessTokenIssuedAtUtc() {
    return accessTokenIssuedAtUtc;
  }

  public AccessToken getAccessToken() {
    return accessToken;
  }
}
