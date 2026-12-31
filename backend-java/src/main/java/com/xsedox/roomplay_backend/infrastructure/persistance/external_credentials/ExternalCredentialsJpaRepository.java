package com.xsedox.roomplay_backend.infrastructure.persistance.external_credentials;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.xsedox.roomplay_backend.domain.external_credentials.ExternalCredentials;
import com.xsedox.roomplay_backend.domain.shared.value_objects.access_tokens.AccessToken;
import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;
import com.xsedox.roomplay_backend.domain.users.UserId;

/**
 * ConcreteExternalCredentialsRepository
 */
public interface ExternalCredentialsJpaRepository
    extends JpaRepository<ExternalCredentials, UserId> {

  Optional<ExternalCredentials> findByExternalId(String externalId);

  @Query("SELECT e.musicProvider FROM ExternalCredentials e WHERE e.id = :userId")
  Optional<MusicProvider> getMusicProviderByUserId(@Param("userId") UserId userId);

  @Query("SELECT e.accessToken FROM ExternalCredentials e WHERE e.id = :userId")
  Optional<AccessToken> getAccessTokenByUserId(@Param("userId") UserId userId);

  Optional<ExternalCredentials> findByUserId(UserId userId);
}
