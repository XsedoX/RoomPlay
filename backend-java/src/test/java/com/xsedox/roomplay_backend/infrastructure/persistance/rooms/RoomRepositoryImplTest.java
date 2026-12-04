package com.xsedox.roomplay_backend.infrastructure.persistance.rooms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.xsedox.roomplay_backend.application.contracts.RoomRepository;
import com.xsedox.roomplay_backend.application.room.get_room.BoostDataDto;
import com.xsedox.roomplay_backend.application.room.get_room.PlayingSongDto;
import com.xsedox.roomplay_backend.application.room.get_room.RoomListSongDto;
import com.xsedox.roomplay_backend.domain.rooms.RoomId;
import com.xsedox.roomplay_backend.domain.rooms.enqueued_songs.enqueued_song_states.EnqueuedSongState;
import com.xsedox.roomplay_backend.domain.rooms.enqueued_songs.vote_statuses.VoteStatus;
import com.xsedox.roomplay_backend.domain.rooms.user_roles.UserRole;
import com.xsedox.roomplay_backend.domain.shared.contracts.StringEncrypter;
import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;
import com.xsedox.roomplay_backend.domain.users.UserId;
import com.xsedox.roomplay_backend.infrastructure.persistance.testdata.ExternalCredentialsTestDataFactory;
import com.xsedox.roomplay_backend.infrastructure.persistance.testdata.RoomTestDataFactory;
import com.xsedox.roomplay_backend.infrastructure.persistance.testdata.UserTestDataFactory;
import com.xsedox.roomplay_backend.test_helpers.JpaIntegrationTest;

/**
 * RoomRepositoryImplTest
 */
@JpaIntegrationTest
@Import(RoomRepositoryImpl.class)
public class RoomRepositoryImplTest {
  RoomRepository roomRepository;
  TestEntityManager entityManager;
  @MockitoBean
  StringEncrypter encrypter;

  @Autowired
  public RoomRepositoryImplTest(RoomRepository roomRepository, TestEntityManager entityManager) {
    this.roomRepository = roomRepository;
    this.entityManager = entityManager;
  }

  @Test
  void findRoomInfoHeaderByUserId_returnsEmptySongs_whenRoomHasNoSongs() {
    // Arrange
    var user = UserTestDataFactory.createUser();
    var room = RoomTestDataFactory.createRoom(user.getId());
    var externalCredentials = ExternalCredentialsTestDataFactory.createExternalCredentials(user.getId());
    Mockito.when(encrypter.decrypt(room.getEncryptedQrCode()))
        .thenReturn(RoomTestDataFactory.createEncryptedQrCode().value());
    persistFlushClear(user);
    persistFlushClear(externalCredentials);
    persistFlushClear(room);
    // Act
    var result = roomRepository.findRoomInfoHeaderByUserId(user.getId());
    // Assert
    assertTrue(result.isPresent());
    var actual = result.get();
    assertEquals(room.getName(), actual.name());
    assertTrue(actual.songs().isEmpty());
    assertEquals(RoomTestDataFactory.createEncryptedQrCode().value(), actual.qrCode());
    assertNull(actual.boostData());
    assertNull(actual.playingSong());
    assertEquals(UserRole.HOST, actual.userRole());
    assertEquals(MusicProvider.SPOTIFY, actual.musicProvider());
    Mockito.verify(encrypter).decrypt(room.getEncryptedQrCode());
  }

  @Test
  void findRoomInfoHeaderByUserId_returnsMemberViewWithSongsVotesAndPlayingSong() {
    var host = UserTestDataFactory.createUser();
    var member = UserTestDataFactory.createUser();
    var otherHost = UserTestDataFactory.createUser();
    var addedAt = Instant.parse("2026-01-01T10:00:00Z");
    var startedAt = addedAt.plusSeconds(60);
    var boostUsedAt = addedAt.plusSeconds(120);
    var playing = RoomTestDataFactory.createEnqueuedSong(host.getId(), "Playing", addedAt,
        EnqueuedSongState.PLAYING, startedAt, Set.of(
            RoomTestDataFactory.createVote(host.getId(), VoteStatus.DOWNVOTED),
            RoomTestDataFactory.createVote(member.getId(), VoteStatus.UPVOTED)));
    var queued = RoomTestDataFactory.createEnqueuedSong(member.getId(), "Queued", addedAt.plusSeconds(30),
        EnqueuedSongState.ENQUEUED, null, Set.of(
            RoomTestDataFactory.createVote(host.getId(), VoteStatus.UPVOTED)));
    var room = RoomTestDataFactory.createRoom(host.getId(),
        Set.of(RoomTestDataFactory.createMember(member.getId(), UserRole.MEMBER, boostUsedAt)),
        Set.of(playing, queued), (short) 90);
    var otherSong = RoomTestDataFactory.createEnqueuedSong(otherHost.getId(), "Other room", addedAt,
        EnqueuedSongState.ENQUEUED, null, Set.of());
    var otherRoom = RoomTestDataFactory.createRoom(otherHost.getId(), Set.of(), Set.of(otherSong), null);
    Mockito.when(encrypter.decrypt(room.getEncryptedQrCode())).thenReturn("decrypted-qr");
    persistFlushClear(host);
    persistFlushClear(member);
    persistFlushClear(otherHost);
    persistFlushClear(ExternalCredentialsTestDataFactory.createExternalCredentials(host.getId()));
    persistFlushClear(room);
    persistFlushClear(otherRoom);

    var actual = roomRepository.findRoomInfoHeaderByUserId(member.getId()).orElseThrow();

    assertEquals(room.getName(), actual.name());
    assertEquals("decrypted-qr", actual.qrCode());
    assertEquals(UserRole.MEMBER, actual.userRole());
    assertEquals(MusicProvider.SPOTIFY, actual.musicProvider());
    assertEquals(new BoostDataDto(boostUsedAt, (short) 90), actual.boostData());
    assertEquals(new PlayingSongDto("Playing", "Test Artist", startedAt, 180), actual.playingSong());
    assertEquals(List.of(
        new RoomListSongDto("Queued", "Test Artist", "Test User", 1L,
            queued.getSongData().albumCoverUrl(), queued.getId(), EnqueuedSongState.ENQUEUED,
            VoteStatus.NOT_VOTED, addedAt.plusSeconds(30)),
        new RoomListSongDto("Playing", "Test Artist", "Test User", 0L,
            playing.getSongData().albumCoverUrl(), playing.getId(), EnqueuedSongState.PLAYING,
            VoteStatus.UPVOTED, addedAt)), actual.songs());
    assertEquals(room.getId(), roomRepository.findIdByUserId(member.getId()).orElseThrow());
  }

  @Test
  void findRoomInfoHeaderByUserId_returnsEmptyForNonMemberOrMissingHostCredentials() {
    var host = UserTestDataFactory.createUser();
    var room = RoomTestDataFactory.createRoom(host.getId());
    persistFlushClear(host);
    persistFlushClear(room);

    assertTrue(roomRepository.findRoomInfoHeaderByUserId(UserId.create()).isEmpty());
    assertTrue(roomRepository.findRoomInfoHeaderByUserId(host.getId()).isEmpty());
    assertTrue(roomRepository.findIdByUserId(UserId.create()).isEmpty());
    assertEquals(room.getId(), roomRepository.findIdByUserId(host.getId()).orElseThrow());
    Mockito.verifyNoInteractions(encrypter);
  }

  @Test
  void saveFindAndDelete_persistRoomAggregate() {
    var host = UserTestDataFactory.createUser();
    var song = RoomTestDataFactory.createEnqueuedSong(host.getId(), "Saved song",
        Instant.parse("2026-01-01T10:00:00Z"), EnqueuedSongState.ENQUEUED, null, Set.of());
    var room = RoomTestDataFactory.createRoom(host.getId(), Set.of(), Set.of(song), null);
    persistFlushClear(host);

    roomRepository.save(room);
    entityManager.flush();
    entityManager.clear();

    var loaded = roomRepository.findById(room.getId()).orElseThrow();
    assertEquals(room.getName(), loaded.getName());
    assertEquals(room.getPasswordHash(), loaded.getPasswordHash());
    assertEquals(room.getEncryptedQrCode(), loaded.getEncryptedQrCode());
    assertEquals(Set.of(host.getId()), loaded.getMembersIds());
    assertEquals(1, loaded.getEnqueuedSongs().size());
    var loadedSong = loaded.getEnqueuedSongs().iterator().next();
    assertEquals(song.getId(), loadedSong.getId());
    assertEquals(song.getSongData(), loadedSong.getSongData());
    assertTrue(roomRepository.findById(RoomId.create()).isEmpty());

    roomRepository.delete(loaded);
    entityManager.flush();
    entityManager.clear();

    assertFalse(roomRepository.findById(room.getId()).isPresent());
    assertTrue(roomRepository.findIdByUserId(host.getId()).isEmpty());
  }

  private <E> void persistFlushClear(E entity) {
    entityManager.persist(entity);
    entityManager.flush();
    entityManager.clear();
  }
}
