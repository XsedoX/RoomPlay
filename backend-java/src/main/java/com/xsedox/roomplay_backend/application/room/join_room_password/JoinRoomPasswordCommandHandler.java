package com.xsedox.roomplay_backend.application.room.join_room_password;

import org.springframework.stereotype.Component;

import com.xsedox.roomplay_backend.application.contracts.RoomRepository;
import com.xsedox.roomplay_backend.application.contracts.UserRepository;
import com.xsedox.roomplay_backend.application.contracts.messaging.CommandHandler;
import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.domain.shared.contracts.PasswordHasher;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;

/**
 * JoinRoomCommandHandler
 */
@Component
public final class JoinRoomPasswordCommandHandler implements CommandHandler<JoinRoomPasswordCommand, Void> {
  private final RoomRepository roomRepository;
  private final PasswordHasher passwordHasher;
  private final UserRepository userRepository;

  public JoinRoomPasswordCommandHandler(RoomRepository roomRepository,
      PasswordHasher passwordHasher, UserRepository userRepository) {
    this.roomRepository = roomRepository;
    this.passwordHasher = passwordHasher;
    this.userRepository = userRepository;

  }

  @Override
  public CustomResult<Void, ApplicationError> handle(JoinRoomPasswordCommand request) {
    if (!userRepository.findUserRoleById(request.userId()).canCreateOrJoinRoom()) {
      return CustomResult.failure(ApplicationError.userNotAllowedError("JoinRoomPasswordCommandHandler"));
    }

    var roomResult = roomRepository.findById(request.roomId());
    if (roomResult.isEmpty()) {
      return CustomResult.failure(JoinRoomPasswordErrors.roomNotFound(request.roomId()));
    }
    var room = roomResult.get();

    var joinResult = room.joinRoomPassword(request.userId(), request.password(), passwordHasher);
    if (joinResult.isFailure()) {
      return CustomResult
          .failure(ApplicationError.fromDomainError("JoinRoomPasswordCommandHandler", joinResult.getError()));
    }

    roomRepository.save(room);
    return CustomResult.successNoData();
  }

}
