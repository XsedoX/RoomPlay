package com.xsedox.roomplay_backend.domain.rooms;

import java.time.Instant;
import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.jspecify.annotations.Nullable;

import com.xsedox.roomplay_backend.domain.rooms.default_playlists.DefaultPlaylist;
import com.xsedox.roomplay_backend.domain.rooms.enqueued_songs.EnqueuedSong;
import com.xsedox.roomplay_backend.domain.rooms.rooms_members_metadata.RoomsMembersMetadata;
import com.xsedox.roomplay_backend.domain.rooms.scheduled_songs.ScheduledSong;
import com.xsedox.roomplay_backend.domain.rooms.user_roles.UserRole;
import com.xsedox.roomplay_backend.domain.shared.AbstractAggregateRoot;
import com.xsedox.roomplay_backend.domain.shared.DomainError;
import com.xsedox.roomplay_backend.domain.shared.contracts.StringHasher;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;
import com.xsedox.roomplay_backend.domain.shared.value_objects.encypted_strings.EncryptedString;
import com.xsedox.roomplay_backend.domain.shared.value_objects.hashed_strings.HashedString;
import com.xsedox.roomplay_backend.domain.users.UserId;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

/**
 * Room
 */
@Entity
@Table(name = "rooms")
public class Room extends AbstractAggregateRoot<RoomId> {
  public static final int MAX_ROOM_NAME_LENGTH = 30;
  public static final int MIN_ROOM_NAME_LENGTH = 5;
  public static final int MAX_ROOM_PASSWORD_LENGTH = 30;
  public static final int MIN_ROOM_PASSWORD_LENGTH = 10;

  protected Room() {
  }

  @NotNull
  @Column(length = 30)
  private String name;
  @Embedded
  @AttributeOverride(name = "value", column = @Column(name = "password_hash"))
  private HashedString passwordHash;
  @Embedded
  @AttributeOverride(name = "value", column = @Column(name = "encrypted_qr_code"))
  private EncryptedString encryptedQrCode;
  @Nullable
  private Short boostCooldownSeconds;
  @NotNull
  private Instant createdAtUtc;
  private int lifespanSeconds;
  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
  @JoinColumn(name = "room_id", nullable = false)
  @NotNull
  private Set<EnqueuedSong> enqueuedSongs = new HashSet<>();
  @NotNull
  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "rooms_members", joinColumns = @JoinColumn(name = "room_id"))
  @AttributeOverrides({
      @AttributeOverride(name = "userId.value", column = @Column(name = "user_id")),
      @AttributeOverride(name = "userRole", column = @Column(name = "user_role")),
      @AttributeOverride(name = "boostUsedAtUtc", column = @Column(name = "boost_used_at_utc"))
  })
  private Set<RoomsMembersMetadata> members = new HashSet<>();
  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "banned_users", joinColumns = @JoinColumn(name = "room_id"))
  @AttributeOverride(name = "value", column = @Column(name = "user_id"))
  @NotNull
  private Set<UserId> bannedUsers = new HashSet<>();
  @Nullable
  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "songData.externalId", column = @Column(name = "scheduled_song_external_id")),
      @AttributeOverride(name = "songData.title", column = @Column(name = "scheduled_song_title")),
      @AttributeOverride(name = "songData.author", column = @Column(name = "scheduled_song_author")),
      @AttributeOverride(name = "songData.durationSeconds", column = @Column(name = "scheduled_song_duration_seconds")),
      @AttributeOverride(name = "songData.albumCoverUrl", column = @Column(name = "scheduled_song_album_cover_url")),
      @AttributeOverride(name = "songData.musicProvider", column = @Column(name = "scheduled_song_music_provider")),
      @AttributeOverride(name = "songData.isrc", column = @Column(name = "scheduled_song_isrc")),
      @AttributeOverride(name = "scheduledAtUtc", column = @Column(name = "scheduled_song_scheduled_at_utc"))
  })
  private ScheduledSong scheduledSong;
  @Nullable
  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "externalId", column = @Column(name = "default_playlist_external_id")),
      @AttributeOverride(name = "songsAmount", column = @Column(name = "default_playlist_songs_amount")),
      @AttributeOverride(name = "title", column = @Column(name = "default_playlist_title"))
  })
  private DefaultPlaylist defaultPlaylist;

  private static final int DEFAULT_LIFESPAN_SECONDS = 60 * 60 * 24; // NOTE: Default lifespan is 24 hours;

  public String getName() {
    return name;
  }

  public HashedString getPasswordHash() {
    return passwordHash;
  }

  public EncryptedString getEncryptedQrCode() {
    return encryptedQrCode;
  }

  public Optional<Short> getBoostCooldownSeconds() {
    return Optional.ofNullable(boostCooldownSeconds);
  }

  public Instant getCreatedAtUtc() {
    return createdAtUtc;
  }

  public int getLifespanSeconds() {
    return lifespanSeconds;
  }

  public Set<EnqueuedSong> getEnqueuedSongs() {
    return Collections.unmodifiableSet(enqueuedSongs);
  }

  public Set<RoomsMembersMetadata> getMembers() {
    return Collections.unmodifiableSet(members);
  }

  public CustomResult<Void, DomainError> leaveRoom(UserId userId) {
    if (!isUserMember(userId)) {
      return CustomResult.failure(RoomErrors.USER_NOT_MEMBER);
    }
    if (isUserHost(userId)) {
      return CustomResult.failure(RoomErrors.HOST_CANNOT_LEAVE);
    }
    members.removeIf(member -> member.userId().equals(userId));
    return CustomResult.successNoData();
  }

  public UserId getHostId() {
    return members.stream()
        .filter(member -> member.userRole().equals(UserRole.HOST))
        .findFirst()
        .map(RoomsMembersMetadata::userId)
        .orElseThrow(() -> new IllegalStateException("Room has no host"));
  }

  public Set<UserId> getMembersIds() {
    return Collections.unmodifiableSet(members.stream().map(RoomsMembersMetadata::userId).collect(Collectors.toSet()));
  }

  public Set<UserId> getBannedUsers() {
    return Collections.unmodifiableSet(bannedUsers);
  }

  public Optional<ScheduledSong> getScheduledSong() {
    return Optional.ofNullable(scheduledSong);
  }

  public Optional<DefaultPlaylist> getDefaultPlaylist() {
    return Optional.ofNullable(defaultPlaylist);
  }

  public boolean isUserBanned(UserId userId) {
    return bannedUsers.contains(userId);
  }

  public boolean isUserMember(UserId userId) {
    return members.stream().anyMatch(member -> member.userId().equals(userId));
  }

  public boolean isUserHost(UserId userId) {
    return members.stream()
        .anyMatch(member -> member.userId().equals(userId) && member.userRole().equals(UserRole.HOST));
  }

  public CustomResult<Void, DomainError> joinRoomPassword(UserId joinerId, String passwordValue,
      StringHasher hasher) {
    if (isUserBanned(joinerId)) {
      return CustomResult.failure(RoomErrors.USER_BANNED);
    }
    if (isUserMember(joinerId)) {
      return CustomResult.failure(RoomErrors.USER_ALREADY_MEMBER);
    }
    if (!hasher.verify(passwordValue, this.passwordHash)) {
      return CustomResult.failure(RoomErrors.INCORRECT_PASSWORD);
    }

    var RoomsMembersMetadataResult = RoomsMembersMetadata.create(joinerId, UserRole.MEMBER, null);
    if (RoomsMembersMetadataResult.isFailure()) {
      return CustomResult.failure(RoomsMembersMetadataResult.getError());
    }
    members.add(RoomsMembersMetadata.create(joinerId, UserRole.MEMBER, null).getData());

    return CustomResult.successNoData();
  }

  private Room(RoomId id, String name, HashedString passwordHash, EncryptedString encryptedQrCode,
      @Nullable Short boostCooldownSeconds, Instant createdAtUtc, int lifespanSeconds,
      Set<EnqueuedSong> enqueuedSongs, Set<RoomsMembersMetadata> members, Set<UserId> bannedUsers,
      @Nullable ScheduledSong scheduledSong, @Nullable DefaultPlaylist defaultPlaylist) {
    super(id);
    this.name = name;
    this.passwordHash = passwordHash;
    this.encryptedQrCode = encryptedQrCode;
    this.boostCooldownSeconds = boostCooldownSeconds;
    this.createdAtUtc = createdAtUtc;
    this.lifespanSeconds = lifespanSeconds;
    this.enqueuedSongs = enqueuedSongs;
    this.members = members;
    this.bannedUsers = bannedUsers;
    this.scheduledSong = scheduledSong;
    this.defaultPlaylist = defaultPlaylist;
  }

  public static CustomResult<Room, DomainError> create(String name, HashedString passwordHash,
      EncryptedString encryptedQrCode,
      UserId hostId, Instant currentTimeUtc) {
    if (name == null || name.trim().length() < MIN_ROOM_NAME_LENGTH) {
      return CustomResult.failure(RoomErrors.ROOM_NAME_TOO_SHORT);
    } else if (name.trim().length() > MAX_ROOM_NAME_LENGTH) {
      return CustomResult.failure(RoomErrors.ROOM_NAME_TOO_LONG);
    }

    var hostMetadataResult = RoomsMembersMetadata.create(hostId, UserRole.HOST, null);
    if (hostMetadataResult.isFailure()) {
      return CustomResult.failure(hostMetadataResult.getError());
    }

    Room result = new Room(RoomId.create(),
        name.trim(),
        passwordHash,
        encryptedQrCode,
        null,
        currentTimeUtc,
        Room.DEFAULT_LIFESPAN_SECONDS, new HashSet<>(),
        new HashSet<>(Set.of(hostMetadataResult.getData())),
        new HashSet<>(),
        null,
        null);

    return CustomResult.success(result);
  }
}
