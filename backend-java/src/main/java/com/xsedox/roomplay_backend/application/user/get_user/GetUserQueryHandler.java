package com.xsedox.roomplay_backend.application.user.get_user;

import org.springframework.stereotype.Component;

import com.xsedox.roomplay_backend.application.contracts.ExternalCredentialsRepository;
import com.xsedox.roomplay_backend.application.contracts.UserRepository;
import com.xsedox.roomplay_backend.application.contracts.messaging.QueryHandler;
import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;

/**
 * GetUserQueryHandler
 */
@Component
public final class GetUserQueryHandler implements QueryHandler<GetUserQuery, GetUserQueryResponse> {
  private final UserRepository userRepository;
  private final ExternalCredentialsRepository externalCredentialsRepository;

  public GetUserQueryHandler(UserRepository userRepository,
      ExternalCredentialsRepository externalCredentialsRepository) {
    this.userRepository = userRepository;
    this.externalCredentialsRepository = externalCredentialsRepository;
  }

  @Override
  public CustomResult<GetUserQueryResponse, ApplicationError> handle(GetUserQuery query) {
    var userOptional = userRepository.findById(query.userId());
    if (userOptional.isEmpty()) {
      return CustomResult.failure(GetUserQueryErrors.USER_NOT_FOUND);
    }
    var user = userOptional.get();

    var musicProviderOptional = externalCredentialsRepository.findMusicProviderByUserId(user.getId());
    if (musicProviderOptional.isEmpty()) {
      return CustomResult.failure(GetUserQueryErrors.MUSIC_PROVIDER_NOT_FOUND);
    }
    var musicProvider = musicProviderOptional.get();

    return CustomResult.success(new GetUserQueryResponse(
        user.getFullName().name(),
        user.getFullName().surname(),
        musicProvider));
  }
}
