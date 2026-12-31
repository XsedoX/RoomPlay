package com.xsedox.roomplay_backend.application.song.search_songs;

import com.xsedox.roomplay_backend.application.contracts.messaging.Query;
import com.xsedox.roomplay_backend.domain.users.UserId;

/**
 * SearchSongsQuery
 */
public final record SearchSongsQuery(
    UserId userId,
    String query,
    String nextPageToken,
    int pageSize) implements Query<SearchSongsQueryResponse> {
}
