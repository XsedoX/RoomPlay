package com.xsedox.roomplay_backend.testdata.defaults;

import java.time.Instant;
import java.util.Set;

import com.xsedox.roomplay_backend.domain.rooms.enqueued_songs.votes_metadata.VoteMetadata;
import com.xsedox.roomplay_backend.domain.rooms.enqueued_songs.enqueued_song_states.EnqueuedSongState;

public final class EnqueuedSongDefaults {
  public static final Instant ADDED_AT = RoomDefaults.CREATED_AT.plusSeconds(1000);
  public static final EnqueuedSongState STATE = EnqueuedSongState.ENQUEUED;
  public static final Instant STARTED_AT = null;
  public static final Set<VoteMetadata> VOTES = Set.of();

  private EnqueuedSongDefaults() {
  }
}
