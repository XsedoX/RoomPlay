package com.xsedox.roomplay_backend.application.dtos;

import java.util.Set;

/**
 * MusicDataProviderServiceDto
 */
public record MusicDataProviderServiceSearchSongsDto(
    PageMetaDto pageMeta,
    Set<MusicDataProviderServiceSearchSongsDataDto> songs) {
}
