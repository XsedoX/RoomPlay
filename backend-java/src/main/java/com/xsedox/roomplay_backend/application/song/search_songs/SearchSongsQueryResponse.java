package com.xsedox.roomplay_backend.application.song.search_songs;

import java.util.List;

import com.xsedox.roomplay_backend.application.dtos.PageMetaDto;

/**
 * SearchSongsQueryResponse
 */
public final record SearchSongsQueryResponse(
    PageMetaDto pageMetaDto,
    List<SearchSongsQuerySongDataDto> songsDataDtos

) {
}
