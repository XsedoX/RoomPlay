package com.xsedox.roomplay_backend.application.song.search_songs;

import java.net.URI;

public final record SearchSongsQuerySongDataDto(
    String songId,
    String title,
    String author,
    URI albumCoverUrl) {
}
