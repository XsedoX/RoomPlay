package com.xsedox.roomplay_backend.application.room.get_users_room_id;

import org.springframework.stereotype.Component;

import com.xsedox.roomplay_backend.application.contracts.RoomRepository;
import com.xsedox.roomplay_backend.application.contracts.UserRepository;
import com.xsedox.roomplay_backend.application.contracts.messaging.QueryHandler;
import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.domain.rooms.RoomId;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;

/**
 * GetUserRoomMembershipQueryHandler
 */
@Component
public final class GetUsersRoomIdQueryHandler implements QueryHandler<GetUsersRoomIdQuery, RoomId> {
  private final RoomRepository roomRepository;
  private final UserRepository userRepository;

  public GetUsersRoomIdQueryHandler(RoomRepository roomRepository, UserRepository userRepository) {
    this.roomRepository = roomRepository;
    this.userRepository = userRepository;
  }

  @Override
  public CustomResult<RoomId, ApplicationError> handle(GetUsersRoomIdQuery query) {
    if (!userRepository.findUserRoleById(query.userId()).isInRoom()) {
      return CustomResult.failure(GetUsersRoomIdHandlerErrors.USER_NOT_IN_ROOM);
    }
    var RoomIdOptional = roomRepository.findIdByUserId(query.userId());
    if (RoomIdOptional.isEmpty()) {
      throw new IllegalStateException("User is in room but room id not found");
    }
    return CustomResult.success(RoomIdOptional.get());
  }
}
