package com.xsedox.roomplay_backend.application.room.is_user_in_room;

import org.springframework.stereotype.Component;

import com.xsedox.roomplay_backend.application.contracts.RoomRepository;
import com.xsedox.roomplay_backend.application.contracts.messaging.QueryHandler;
import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;

/**
 * IsUserInRoomCommandHandler
 */
@Component
public final class IsUserInRoomQueryHandler implements QueryHandler<IsUserInRoomQuery, Boolean> {
  private final RoomRepository roomRepository;

  public IsUserInRoomQueryHandler(RoomRepository roomRepository) {
    this.roomRepository = roomRepository;
  }

  @Override
  public CustomResult<Boolean, ApplicationError> handle(IsUserInRoomQuery query) {
    var doesUserHaveRoom = roomRepository.doesUserHaveRoom(query.userId());
    return CustomResult.success(doesUserHaveRoom);
  }

}
