package com.xsedox.roomplay_backend.application.room.leave_room;

import org.springframework.stereotype.Component;

import com.xsedox.roomplay_backend.application.contracts.RoomRepository;
import com.xsedox.roomplay_backend.application.contracts.messaging.CommandHandler;
import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;

/**
 * LeaveRoomCommandHandler
 */
@Component
public final class LeaveRoomCommandHandler implements CommandHandler<LeaveRoomCommand, Void> {
  private final RoomRepository roomRepository;

  public LeaveRoomCommandHandler(RoomRepository roomRepository) {
    this.roomRepository = roomRepository;
  }

  @Override
  public CustomResult<Void, ApplicationError> handle(LeaveRoomCommand request) {
    var roomResult = roomRepository.findByUserId(request.userId());
    if (roomResult.isEmpty()) {
      return CustomResult.successNoData();
    }
    var room = roomResult.get();

    var result = room.leaveRoom(request.userId());
    if (result.isFailure()) {
      return CustomResult.failure(
          ApplicationError.fromDomainError("LeaveRoomCommandHandler", result.getError()));
    }

    roomRepository.save(room);
    return CustomResult.successNoData();
  }
}
