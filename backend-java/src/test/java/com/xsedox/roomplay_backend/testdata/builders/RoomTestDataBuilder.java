package com.xsedox.roomplay_backend.testdata.builders;

import java.time.Instant;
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
import com.xsedox.roomplay_backend.domain.shared.value_objects.songs_data.SongData;
import com.xsedox.roomplay_backend.domain.users.UserId;

import com.xsedox.roomplay_backend.testdata.defaults.EnqueuedSongDefaults;
import com.xsedox.roomplay_backend.testdata.defaults.RoomDefaults;
import com.xsedox.roomplay_backend.testdata.defaults.RoomsMembersMetadataDefaults;
import com.xsedox.roomplay_backend.testdata.defaults.UserDefaults;
import com.xsedox.roomplay_backend.testdata.defaults.VoteMetadataDefaults;

public final class RoomTestDataBuilder {
  private String defaultRoomName = RoomDefaults.ROOM_NAME;
  private HashedString defaultPasswordHash = RoomDefaults.PASSWORD_HASH;
  private EncryptedString defaultEncryptedQrCode = RoomDefaults.ENCRYPTED_QR_CODE;
  private Instant defaultCreatedAt = RoomDefaults.CREATED_AT;
  private Set<RoomsMembersMetadata> defaultAdditionalMembers = RoomDefaults.ADDITIONAL_MEMBERS;
  private Set<EnqueuedSong> defaultEnqueuedSongs = RoomDefaults.ENQUEUED_SONGS;
  private Short defaultBoostCooldownSeconds = RoomDefaults.BOOST_COOLDOWN_SECONDS;

  private UserId hostId = UserDefaults.USER_ID;

  private RoomTestDataBuilder() {
  }

  public static RoomTestDataBuilder room() {
    return new RoomTestDataBuilder();
  }

  public RoomTestDataBuilder withRoomName(String roomName) {
    defaultRoomName = roomName;
    return this;
  }

  public RoomTestDataBuilder withPasswordHash(HashedString passwordHash) {
    defaultPasswordHash = passwordHash;
    return this;
  }

  public RoomTestDataBuilder withEncryptedQrCode(EncryptedString encryptedQrCode) {
    defaultEncryptedQrCode = encryptedQrCode;
    return this;
  }

  public RoomTestDataBuilder withHostId(UserId hostId) {
    this.hostId = hostId;
    return this;
  }

  public RoomTestDataBuilder withCreatedAt(Instant createdAt) {
    defaultCreatedAt = createdAt;
    return this;
  }

  public RoomTestDataBuilder withAdditionalMembers(Set<RoomsMembersMetadata> members) {
    defaultAdditionalMembers = Set.copyOf(members);
    return this;
  }

  public RoomTestDataBuilder withEnqueuedSongs(Set<EnqueuedSong> songs) {
    defaultEnqueuedSongs = Set.copyOf(songs);
    return this;
  }

  public RoomTestDataBuilder withBoostCooldownSeconds(Short boostCooldownSeconds) {
    defaultBoostCooldownSeconds = boostCooldownSeconds;
    return this;
  }

  public Room build() {
    return buildRoom(defaultRoomName, defaultPasswordHash, defaultEncryptedQrCode, hostId, defaultCreatedAt,
        defaultAdditionalMembers, defaultEnqueuedSongs, defaultBoostCooldownSeconds);
  }

  private static Room buildRoom(String roomName, HashedString passwordHash, EncryptedString encryptedQrCode,
      UserId hostId, Instant createdAt, Set<RoomsMembersMetadata> additionalMembers,
      Set<EnqueuedSong> enqueuedSongs, Short boostCooldownSeconds) {
    var room = Room.create(roomName, passwordHash, encryptedQrCode, hostId, createdAt)
        .orElseThrowOnError(error -> new IllegalStateException(error.message()));
    var members = new HashSet<>(additionalMembers);
    members.add(new RoomsMembersMetadata(hostId, UserRole.HOST, null));
    // Populate aggregate state not yet supported by domain operations.
    ReflectionTestUtils.setField(room, "members", members);
    ReflectionTestUtils.setField(room, "enqueuedSongs", new HashSet<>(enqueuedSongs));
    ReflectionTestUtils.setField(room, "boostCooldownSeconds", boostCooldownSeconds);
    return room;
  }

  public static final class EnqueuedSongTestDataBuilder {
    private Instant defaultAddedAt = EnqueuedSongDefaults.ADDED_AT;
    private EnqueuedSongState defaultState = EnqueuedSongDefaults.STATE;
    private Instant defaultStartedAt = EnqueuedSongDefaults.STARTED_AT;
    private Set<VoteMetadata> defaultVotes = EnqueuedSongDefaults.VOTES;

    private SongData songData = SongDataTestDataBuilder.songData().build();
    private UserId addedBy = UserDefaults.USER_ID;

    private EnqueuedSongTestDataBuilder() {
    }

    public static EnqueuedSongTestDataBuilder enqueuedSong() {
      return new EnqueuedSongTestDataBuilder();
    }

    public EnqueuedSongTestDataBuilder withSongData(SongData songData) {
      this.songData = songData;
      return this;
    }

    public EnqueuedSongTestDataBuilder withAddedBy(UserId addedBy) {
      this.addedBy = addedBy;
      return this;
    }

    public EnqueuedSongTestDataBuilder withAddedAt(Instant addedAt) {
      defaultAddedAt = addedAt;
      return this;
    }

    public EnqueuedSongTestDataBuilder withState(EnqueuedSongState state) {
      defaultState = state;
      return this;
    }

    public EnqueuedSongTestDataBuilder withStartedAt(Instant startedAt) {
      defaultStartedAt = startedAt;
      return this;
    }

    public EnqueuedSongTestDataBuilder withVotes(Set<VoteMetadata> votes) {
      defaultVotes = Set.copyOf(votes);
      return this;
    }

    public EnqueuedSong build() {
      return buildSong(songData, addedBy, defaultAddedAt, defaultState, defaultStartedAt, defaultVotes);
    }

    private static EnqueuedSong buildSong(SongData songData, UserId addedBy, Instant addedAt,
        EnqueuedSongState state, Instant startedAt, Set<VoteMetadata> votes) {
      var song = EnqueuedSong.create(songData, addedBy, addedAt)
          .orElseThrowOnError(error -> new IllegalStateException(error.message()));
      // The domain does not yet expose operations for changing song state or votes.
      ReflectionTestUtils.setField(song, "songState", state);
      ReflectionTestUtils.setField(song, "startedAtUtc", startedAt);
      ReflectionTestUtils.setField(song, "votes", new HashSet<>(votes));
      return song;
    }
  }

  public static final class VoteMetadataTestDataBuilder {
    private VoteStatus defaultStatus = VoteMetadataDefaults.STATUS;

    private UserId userId = UserDefaults.USER_ID;

    private VoteMetadataTestDataBuilder() {
    }

    public static VoteMetadataTestDataBuilder vote() {
      return new VoteMetadataTestDataBuilder();
    }

    public VoteMetadataTestDataBuilder withUserId(UserId userId) {
      this.userId = userId;
      return this;
    }

    public VoteMetadataTestDataBuilder withStatus(VoteStatus status) {
      defaultStatus = status;
      return this;
    }

    public VoteMetadata build() {
      return VoteMetadata.create(userId, defaultStatus)
          .orElseThrowOnError(error -> new IllegalStateException(error.message()));
    }
  }

  public static final class MemberTestDataBuilder {
    private UserRole defaultRole = RoomsMembersMetadataDefaults.ROLE;
    private Instant defaultBoostUsedAt = RoomsMembersMetadataDefaults.BOOST_USED_AT;

    private UserId userId = UserDefaults.USER_ID;

    private MemberTestDataBuilder() {
    }

    public static MemberTestDataBuilder member() {
      return new MemberTestDataBuilder();
    }

    public MemberTestDataBuilder withUserId(UserId userId) {
      this.userId = userId;
      return this;
    }

    public MemberTestDataBuilder withRole(UserRole role) {
      defaultRole = role;
      return this;
    }

    public MemberTestDataBuilder withBoostUsedAt(Instant boostUsedAt) {
      defaultBoostUsedAt = boostUsedAt;
      return this;
    }

    public RoomsMembersMetadata build() {
      return RoomsMembersMetadata.create(userId, defaultRole, defaultBoostUsedAt)
          .orElseThrowOnError(error -> new IllegalStateException(error.message()));
    }
  }
}
