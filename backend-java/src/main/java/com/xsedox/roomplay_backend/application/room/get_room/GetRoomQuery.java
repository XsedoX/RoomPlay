package com.xsedox.roomplay_backend.application.room.get_room;

import com.xsedox.roomplay_backend.application.contracts.messaging.Query;
import com.xsedox.roomplay_backend.domain.users.UserId;

/**
 * GetRoomQuery
 */
public final record GetRoomQuery(UserId userId) implements Query<GetRoomQueryResponse> {
}
