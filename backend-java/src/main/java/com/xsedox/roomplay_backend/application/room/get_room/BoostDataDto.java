package com.xsedox.roomplay_backend.application.room.get_room;

import java.time.Instant;

/**
 * BoostDataDto
 */
public record BoostDataDto(
    Instant boostUsedAtUtc,
    Short boostCooldownSeconds) {
}
