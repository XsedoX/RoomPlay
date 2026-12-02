package com.xsedox.roomplay_backend.application.room.create_room;

import org.springframework.stereotype.Component;

import com.xsedox.roomplay_backend.application.contracts.Clock;
import com.xsedox.roomplay_backend.application.contracts.RoomRepository;
import com.xsedox.roomplay_backend.application.contracts.UserRepository;
import com.xsedox.roomplay_backend.application.contracts.messaging.CommandHandler;
import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.domain.rooms.Room;
import com.xsedox.roomplay_backend.domain.rooms.RoomId;
import com.xsedox.roomplay_backend.domain.rooms.password_hashes.PasswordHash;
import com.xsedox.roomplay_backend.domain.rooms.qr_codes.EncryptedQrCode;
import com.xsedox.roomplay_backend.domain.shared.DomainError;
import com.xsedox.roomplay_backend.domain.shared.contracts.Encrypter;
import com.xsedox.roomplay_backend.domain.shared.contracts.PasswordHasher;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;

/**
 * CreateRoomCommandHandler
 */
@Component

public final class CreateRoomCommandHandler implements CommandHandler<CreateRoomCommand, RoomId> {
  private final RoomRepository roomRepository;
  private final UserRepository userRepository;
  private final PasswordHasher passwordHasher;
  private final Encrypter encrypter;
  private final Clock clock;

  public CreateRoomCommandHandler(RoomRepository roomRepository, Encrypter encrypter, PasswordHasher passwordHasher,
      Clock clock, UserRepository userRepository) {
    this.roomRepository = roomRepository;
    this.userRepository = userRepository;
    this.passwordHasher = passwordHasher;
    this.encrypter = encrypter;
    this.clock = clock;
  }

  @Override
  public CustomResult<RoomId, ApplicationError> handle(CreateRoomCommand request) {
    if (request.roomPassword() != request.repeatedRoomPassword()) {
      return CustomResult.failure(CreateRoomCommandHandlerErrors.PASSWORDS_DO_NOT_MATCH);
    }
    if (!userRepository.findUserRoleById(request.userId()).canCreateOrJoinRoom()) {
      return CustomResult.failure(ApplicationError.userNotAllowedError("CreateRoomCommandHandler"));
    }

    CustomResult<EncryptedQrCode, DomainError> encryptedQrCodeResult = EncryptedQrCode.create(this.encrypter);
    if (encryptedQrCodeResult.isFailure()) {
      return CustomResult.failure(
          ApplicationError.fromDomainError("CreateRoomCommandHandler", encryptedQrCodeResult.getError()));
    }
    var encryptedQrCode = encryptedQrCodeResult.getData();

    var passwordHashResult = PasswordHash.create(request.roomPassword(), passwordHasher);
    if (passwordHashResult.isFailure()) {
      return CustomResult.failure(
          ApplicationError.fromDomainError("CreateRoomCommandHandler", passwordHashResult.getError()));
    }
    var passwordHash = passwordHashResult.getData();

    var roomResult = Room.create(
        request.roomName(),
        passwordHash,
        encryptedQrCode,
        request.userId(),
        clock.getCurrentTime());

    if (roomResult.isFailure()) {
      return CustomResult.failure(
          ApplicationError.fromDomainError("CreateRoomCommandHandler", roomResult.getError()));
    }
    var room = roomResult.getData();

    Room savedRoom = roomRepository.save(room);

    return CustomResult.success(savedRoom.getId());
  }
}
