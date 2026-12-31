package com.xsedox.roomplay_backend.presentation.controllers.room.dtos;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * SearchSongsDto
 */
public final record SearchSongsDto(
    @Size(min = 2, max = 50) @NotBlank String query,
    @Nullable @Size(max = 50) String nextPageToken,
    @Max(50) @Min(1) int pageSize) {
}
