package com.xsedox.roomplay_backend.infrastructure.persistance.external_credentials;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.xsedox.roomplay_backend.domain.external_credentials.ExternalCredentials;
import com.xsedox.roomplay_backend.domain.users.UserId;

/**
 * ConcreteExternalCredentialsRepository
 */
public interface ExternalCredentialsJpaRepository
    extends JpaRepository<ExternalCredentials, UserId> {

  Optional<ExternalCredentials> findByExternalId(String externalId);
}
