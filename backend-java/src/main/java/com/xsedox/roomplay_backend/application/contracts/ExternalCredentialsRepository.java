package com.xsedox.roomplay_backend.application.contracts;

import java.util.Optional;

import com.xsedox.roomplay_backend.application.contracts.base.AbstractRepository;
import com.xsedox.roomplay_backend.domain.external_credentials.ExternalCredentials;
import com.xsedox.roomplay_backend.domain.shared.value_objects.access_tokens.AccessToken;
import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;
import com.xsedox.roomplay_backend.domain.users.UserId;

/**
 * JpaExternalCredentialsRepository
 */
public interface ExternalCredentialsRepository extends AbstractRepository<ExternalCredentials, UserId> {

  Optional<ExternalCredentials> findByExternalId(String externalId);

  Optional<MusicProvider> findMusicProviderByUserId(UserId userId);

  Optional<AccessToken> findAccessTokenByUserId(UserId userId);

  Optional<ExternalCredentials> findByUserId(UserId userId);
}
