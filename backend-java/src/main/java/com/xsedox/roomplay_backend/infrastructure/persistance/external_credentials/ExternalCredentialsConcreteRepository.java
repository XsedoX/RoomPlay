package com.xsedox.roomplay_backend.infrastructure.persistance.external_credentials;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.xsedox.roomplay_backend.application.contracts.ExternalCredentialsRepository;
import com.xsedox.roomplay_backend.domain.external_credentials.ExternalCredentials;
import com.xsedox.roomplay_backend.domain.shared.value_objects.access_tokens.AccessToken;
import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;
import com.xsedox.roomplay_backend.domain.users.UserId;

/**
 * ExternalCredentialsConcreteRepository
 */
@Repository
public class ExternalCredentialsConcreteRepository implements ExternalCredentialsRepository {
  private final ExternalCredentialsJpaRepository externalCredentialsJpaRepository;

  public ExternalCredentialsConcreteRepository(ExternalCredentialsJpaRepository externalCredentialsJpaRepository) {
    this.externalCredentialsJpaRepository = externalCredentialsJpaRepository;
  }

  @Override
  public Optional<ExternalCredentials> findById(UserId id) {
    return externalCredentialsJpaRepository.findById(id);
  }

  @Override
  public Optional<ExternalCredentials> findByExternalId(String id) {
    return externalCredentialsJpaRepository.findByExternalId(id);
  }

  @Override
  public ExternalCredentials save(ExternalCredentials entity) {
    return externalCredentialsJpaRepository.save(entity);
  }

  @Override
  public void delete(ExternalCredentials entity) {
    externalCredentialsJpaRepository.delete(entity);
  }

  @Override
  public Optional<MusicProvider> findMusicProviderByUserId(UserId userId) {
    return externalCredentialsJpaRepository.getMusicProviderByUserId(userId);
  }

  @Override
  public Optional<AccessToken> findAccessTokenByUserId(UserId userId) {
    return externalCredentialsJpaRepository.getAccessTokenByUserId(userId);
  }

  @Override
  public Optional<ExternalCredentials> findByUserId(UserId userId) {
    return externalCredentialsJpaRepository.findByUserId(userId);
  }

}
