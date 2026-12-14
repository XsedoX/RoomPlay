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
import com.xsedox.roomplay_backend.domain.rooms.enqueued_songs.votes_metadata.VoteMetadata;
import com.xsedox.roomplay_backend.domain.rooms.rooms_members_metadata.RoomsMembersMetadata;
import com.xsedox.roomplay_backend.domain.rooms.user_roles.UserRole;
import com.xsedox.roomplay_backend.domain.shared.contracts.StringEncrypter;
import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;
import com.xsedox.roomplay_backend.domain.users.UserId;
import com.xsedox.roomplay_backend.test_helpers.JpaIntegrationTest;
import com.xsedox.roomplay_backend.testdata.builders.ExternalCredentialsTestDataBuilder;
import com.xsedox.roomplay_backend.testdata.builders.RoomTestDataBuilder;
import com.xsedox.roomplay_backend.testdata.builders.RoomTestDataBuilder.EnqueuedSongTestDataBuilder;
import com.xsedox.roomplay_backend.testdata.builders.SongDataTestDataBuilder;
import com.xsedox.roomplay_backend.testdata.builders.UserTestDataBuilder;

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
    var user = UserTestDataBuilder.user().build();
    var room = RoomTestDataBuilder.room().withHostId(user.getId()).build();
    var externalCredentials = ExternalCredentialsTestDataBuilder.externalCredentials().withUserId(user.getId()).build();
    Mockito.when(encrypter.decrypt(room.getEncryptedQrCode()))
        .thenReturn(room.getEncryptedQrCode().value());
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
    assertEquals(room.getEncryptedQrCode().value(), actual.qrCode());
    assertNull(actual.boostData());
    assertNull(actual.playingSong());
    assertEquals(UserRole.HOST, actual.userRole());
    assertEquals(externalCredentials.getMusicProvider(), actual.musicProvider());
    Mockito.verify(encrypter).decrypt(room.getEncryptedQrCode());
  }

  @Test
  void findRoomInfoHeaderByUserId_returnsMemberViewWithSongsVotesAndPlayingSong() {
    var host = UserTestDataBuilder
        .user()
        .build();
    var member = UserTestDataBuilder.user().build();
    var addedAt = Instant.parse("2026-01-01T10:00:00Z");
    var startedAt = addedAt.plusSeconds(60);
    var boostUsedAt = addedAt.plusSeconds(120);
    var playing = EnqueuedSongTestDataBuilder.enqueuedSong()
        .withSongData(SongDataTestDataBuilder.songData().withTitle("Playing").build())
        .withAddedBy(host.getId()).withAddedAt(addedAt).withState(EnqueuedSongState.PLAYING)
        .withStartedAt(startedAt).withVotes(Set.of(
            VoteMetadata.create(host.getId(), VoteStatus.DOWNVOTED).getData(),
            VoteMetadata.create(member.getId(), VoteStatus.UPVOTED).getData()))
        .build();
    var queued = EnqueuedSongTestDataBuilder.enqueuedSong()
        .withSongData(SongDataTestDataBuilder.songData().withTitle("Queued").build())
        .withAddedBy(member.getId()).withAddedAt(addedAt.plusSeconds(30)).withState(EnqueuedSongState.ENQUEUED)
        .withStartedAt(null).withVotes(Set.of(VoteMetadata.create(host.getId(), VoteStatus.UPVOTED).getData())).build();
    var room = RoomTestDataBuilder.room().withHostId(host.getId())
        .withAdditionalMembers(
            Set.of(RoomsMembersMetadata.create(member.getId(), UserRole.MEMBER, boostUsedAt).getData()))
        .withEnqueuedSongs(Set.of(playing, queued)).withBoostCooldownSeconds((short) 90).build();
    var externalCredentials = ExternalCredentialsTestDataBuilder.externalCredentials().withUserId(host.getId())
        .withMusicProvider(MusicProvider.YOUTUBE).build();
    Mockito.when(encrypter.decrypt(room.getEncryptedQrCode())).thenReturn("decrypted-qr");
    persistFlushClear(host);
    persistFlushClear(member);
    persistFlushClear(externalCredentials);
    persistFlushClear(room);

    var actual = roomRepository.findRoomInfoHeaderByUserId(member.getId()).orElseThrow();

    assertEquals(room.getName(), actual.name());
    assertEquals("decrypted-qr", actual.qrCode());
    assertEquals(UserRole.MEMBER, actual.userRole());
    assertEquals(MusicProvider.YOUTUBE, actual.musicProvider());
    assertEquals(new BoostDataDto(boostUsedAt, (short) 90), actual.boostData());
    assertEquals(new PlayingSongDto("Playing", "Test Artist", startedAt, 180), actual.playingSong());
    assertEquals(List.of(
        new RoomListSongDto("Playing", "Test Artist", "Test User", 0L,
            playing.getSongData().albumCoverUrl(), playing.getId(), EnqueuedSongState.PLAYING,
            VoteStatus.UPVOTED, addedAt),
        new RoomListSongDto("Queued", "Test Artist", "Test User", 1L,
            queued.getSongData().albumCoverUrl(), queued.getId(), EnqueuedSongState.ENQUEUED,
            VoteStatus.NOT_VOTED, addedAt.plusSeconds(30))),
        actual.songs());
    assertEquals(room.getId(), roomRepository.findIdByUserId(member.getId()).orElseThrow());
  }

  @Test
  void findRoomInfoHeaderByUserId_returnsEmptyForNonMemberOrMissingHostCredentials() {
    var host = UserTestDataBuilder.user().build();
    var room = RoomTestDataBuilder.room().withHostId(host.getId()).build();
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
    var host = UserTestDataBuilder.user().build();
    var song = EnqueuedSongTestDataBuilder.enqueuedSong()
        .withSongData(SongDataTestDataBuilder.songData().withTitle("Saved song").build())
        .withAddedBy(host.getId()).withAddedAt(Instant.parse("2026-01-01T10:00:00Z"))
        .withState(EnqueuedSongState.ENQUEUED).withStartedAt(null).withVotes(Set.of()).build();
    var room = RoomTestDataBuilder.room().withHostId(host.getId()).withEnqueuedSongs(Set.of(song)).build();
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
