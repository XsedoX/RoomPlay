package com.xsedox.roomplay_backend.application.user.get_user;

import org.springframework.stereotype.Component;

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

  public GetUserQueryHandler(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public CustomResult<GetUserQueryResponse, ApplicationError> handle(GetUserQuery query) {
    var userOptional = userRepository.findById(query.userId());
    if (userOptional.isEmpty()) {
      return CustomResult.failure(GetUserQueryErrors.USER_NOT_FOUND);
    }
    var user = userOptional.get();

    return CustomResult.success(new GetUserQueryResponse(
        user.getFullName().name(),
        user.getFullName().surname()));
  }
}
