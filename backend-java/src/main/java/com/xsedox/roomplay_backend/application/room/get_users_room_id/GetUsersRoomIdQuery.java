package com.xsedox.roomplay_backend.application.room.get_users_room_id;

import com.xsedox.roomplay_backend.application.contracts.messaging.Query;
import com.xsedox.roomplay_backend.domain.rooms.RoomId;
import com.xsedox.roomplay_backend.domain.users.UserId;

/**
 * GetUserMembershipQuery
 */
public final record GetUsersRoomIdQuery(UserId userId) implements Query<RoomId> {
}
