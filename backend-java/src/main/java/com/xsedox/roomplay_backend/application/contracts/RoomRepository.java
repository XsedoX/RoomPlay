package com.xsedox.roomplay_backend.application.contracts;

import java.util.Optional;

import com.xsedox.roomplay_backend.application.contracts.base.AbstractRepository;
import com.xsedox.roomplay_backend.application.room.get_room.GetRoomQueryResponse;
import com.xsedox.roomplay_backend.domain.rooms.Room;
import com.xsedox.roomplay_backend.domain.rooms.RoomId;
import com.xsedox.roomplay_backend.domain.users.UserId;

/**
 * RoomRepository
 */
public interface RoomRepository extends AbstractRepository<Room, RoomId> {
  Optional<GetRoomQueryResponse> findRoomInfoHeaderByUserId(UserId userId);

  Optional<RoomId> findIdByUserId(UserId userId);

  Boolean doesUserHaveRoom(UserId userId);

  Optional<Room> findByUserId(UserId userId);
}
