package com.xsedox.roomplay_backend.application.room.get_room;

import org.springframework.stereotype.Component;

import com.xsedox.roomplay_backend.application.contracts.RoomRepository;
import com.xsedox.roomplay_backend.application.contracts.messaging.QueryHandler;
import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;

/**
 * GetRoomQueryHandler
 */
@Component
public final class GetRoomQueryHandler implements QueryHandler<GetRoomQuery, GetRoomQueryResponse> {
  private final RoomRepository roomRepository;

  public GetRoomQueryHandler(RoomRepository roomRepository) {
    this.roomRepository = roomRepository;
    super();
  }

  @Override
  public CustomResult<GetRoomQueryResponse, ApplicationError> handle(GetRoomQuery query) {
    var roomResponse = roomRepository.findRoomInfoHeaderByUserId(query.userId());
    if (roomResponse.isEmpty()) {
      return CustomResult.failure(GetRoomQueryErrors.ROOM_NOT_FOUND);
    }
    return CustomResult.success(roomResponse.get());
  }
}
