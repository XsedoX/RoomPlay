package com.xsedox.roomplay_backend.presentation.controllers.room.dtos;

import com.xsedox.roomplay_backend.domain.rooms.RoomId;
import com.xsedox.roomplay_backend.presentation.validation.annotations.RoomPassword;

import jakarta.validation.constraints.NotNull;

/**
 * JoinRoomDto
 */
public record JoinRoomPasswordDto(
    @NotNull RoomId roomId,
    @RoomPassword String roomPassword) {
}
