package com.xsedox.roomplay_backend.application.dtos;

/**
 * PageMetaDto
 */
public record PageMetaDto(String nextPageToken, String previousPageToken, int pageSize, boolean hasNextPage,
    boolean hasPreviousPage) {
}
