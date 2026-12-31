package com.xsedox.roomplay_backend.application.dtos;

import java.net.URI;

import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;

import jakarta.annotation.Nullable;

public record MusicDataProviderServiceSearchSongsDataDto(
    String songId,
    String title,
    String author,
    URI albumCoverUrl,
    MusicProvider musicProvider,
    @Nullable String isrc) {
}
