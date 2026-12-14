package com.xsedox.roomplay_backend.application.room.get_room;

import java.net.URI;
import java.time.Instant;

import com.xsedox.roomplay_backend.domain.rooms.enqueued_songs.EnqueuedSongId;
import com.xsedox.roomplay_backend.domain.rooms.enqueued_songs.enqueued_song_states.EnqueuedSongState;
import com.xsedox.roomplay_backend.domain.rooms.enqueued_songs.vote_statuses.VoteStatus;

/**
 * RoomListSongDto
 */
public record RoomListSongDto(
    String title,
    String author,
    String addedBy,
    Long votes,
    URI albumCoverUrl,
    EnqueuedSongId id,
    EnqueuedSongState state,
    VoteStatus voteStatus,
    Instant addedAtUtc) {
}
