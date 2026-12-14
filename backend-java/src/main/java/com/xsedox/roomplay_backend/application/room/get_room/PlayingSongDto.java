package com.xsedox.roomplay_backend.application.room.get_room;

import java.time.Instant;

/**
 * PlayingSongDto
 */
public record PlayingSongDto(
    String title,
    String author,
    Instant startedAtUtc,
    int durationSeconds) {
}
