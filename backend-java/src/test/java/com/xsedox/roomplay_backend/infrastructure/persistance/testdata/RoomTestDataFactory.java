package com.xsedox.roomplay_backend.infrastructure.persistance.testdata;

import java.time.Instant;
import java.net.URI;
import java.util.HashSet;
import java.util.Set;

import org.springframework.test.util.ReflectionTestUtils;

import com.xsedox.roomplay_backend.domain.rooms.Room;
import com.xsedox.roomplay_backend.domain.rooms.enqueued_songs.EnqueuedSong;
import com.xsedox.roomplay_backend.domain.rooms.enqueued_songs.enqueued_song_states.EnqueuedSongState;
import com.xsedox.roomplay_backend.domain.rooms.enqueued_songs.vote_statuses.VoteStatus;
import com.xsedox.roomplay_backend.domain.rooms.enqueued_songs.votes_metadata.VoteMetadata;
import com.xsedox.roomplay_backend.domain.rooms.rooms_members_metadata.RoomsMembersMetadata;
import com.xsedox.roomplay_backend.domain.rooms.user_roles.UserRole;
import com.xsedox.roomplay_backend.domain.shared.value_objects.encypted_strings.EncryptedString;
import com.xsedox.roomplay_backend.domain.shared.value_objects.hashed_strings.HashedString;
import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;
import com.xsedox.roomplay_backend.domain.shared.value_objects.songs_data.SongData;
import com.xsedox.roomplay_backend.domain.users.UserId;

/**
 * RoomTestDataFactory
 */
public final class RoomTestDataFactory {
  private RoomTestDataFactory() {
  }

  public static HashedString createPasswordHash() {
    return new HashedString("$test-password-hash");
  }

  public static EncryptedString createEncryptedQrCode() {
    return new EncryptedString("test-encrypted-qr-code");
  }

  public static Room createRoom(UserId hostId) {
    return Room.create(
        "Test Room",
        createPasswordHash(),
        createEncryptedQrCode(),
        hostId,
        Instant.now())
        .orElseThrowOnError(error -> new IllegalStateException(error.message()));
  }

  public static SongData createSongData(String title) {
    return SongData.create(
        "external-" + title, title, "Test Artist", 180,
        URI.create("https://example.com/cover.jpg"), MusicProvider.SPOTIFY, null)
        .orElseThrowOnError(error -> new IllegalStateException(error.message()));
  }

  public static EnqueuedSong createEnqueuedSong(UserId addedBy, String title, Instant addedAt,
      EnqueuedSongState state, Instant startedAt, Set<VoteMetadata> votes) {
    var song = EnqueuedSong.create(createSongData(title), addedBy, addedAt)
        .orElseThrowOnError(error -> new IllegalStateException(error.message()));
    // The domain does not yet expose operations for changing song state or votes.
    ReflectionTestUtils.setField(song, "songState", state);
    ReflectionTestUtils.setField(song, "startedAtUtc", startedAt);
    ReflectionTestUtils.setField(song, "votes", new HashSet<>(votes));
    return song;
  }

  public static VoteMetadata createVote(UserId userId, VoteStatus status) {
    return VoteMetadata.create(userId, status)
        .orElseThrowOnError(error -> new IllegalStateException(error.message()));
  }

  public static RoomsMembersMetadata createMember(UserId userId, UserRole role, Instant boostUsedAt) {
    return RoomsMembersMetadata.create(userId, role, boostUsedAt)
        .orElseThrowOnError(error -> new IllegalStateException(error.message()));
  }

  public static Room createRoom(UserId hostId, Set<RoomsMembersMetadata> additionalMembers,
      Set<EnqueuedSong> songs, Short boostCooldownSeconds) {
    var room = createRoom(hostId);
    var members = new HashSet<>(additionalMembers);
    members.add(createMember(hostId, UserRole.HOST, null));
    // Populate aggregate state not yet supported by domain operations.
    ReflectionTestUtils.setField(room, "members", members);
    ReflectionTestUtils.setField(room, "enqueuedSongs", new HashSet<>(songs));
    ReflectionTestUtils.setField(room, "boostCooldownSeconds", boostCooldownSeconds);
    return room;
  }
}
