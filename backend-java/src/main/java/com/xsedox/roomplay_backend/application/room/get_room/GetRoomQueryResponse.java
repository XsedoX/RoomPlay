package com.xsedox.roomplay_backend.application.room.get_room;

import java.util.List;

import com.xsedox.roomplay_backend.domain.rooms.RoomId;
import com.xsedox.roomplay_backend.domain.rooms.user_roles.UserRole;
import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;

import jakarta.annotation.Nullable;

/**
 * GetRoomQueryResponse
 */
public record GetRoomQueryResponse(
    String name,
    RoomId roomId,
    @Nullable BoostDataDto boostData,
    List<RoomListSongDto> songs,
    String qrCode,
    @Nullable PlayingSongDto playingSong,
    UserRole userRole,
    MusicProvider musicProvider) {
}
