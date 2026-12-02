package com.xsedox.roomplay_backend.presentation.controllers.room.dtos;

import com.xsedox.roomplay_backend.domain.rooms.Room;
import com.xsedox.roomplay_backend.presentation.validation.annotations.RoomPassword;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * CreateRoomDto
 */
public record CreateRoomDto(
    @NotBlank @Size(min = Room.MIN_ROOM_NAME_LENGTH, max = Room.MIN_ROOM_NAME_LENGTH) String roomName,
    @RoomPassword String roomPassword,
    @RoomPassword String repeatedRoomPassword) {
}
