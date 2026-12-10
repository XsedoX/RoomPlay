package com.xsedox.roomplay_backend.presentation.controllers.room;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Collections;
import java.util.HashSet;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.xsedox.roomplay_backend.domain.rooms.enqueued_songs.EnqueuedSong;
import com.xsedox.roomplay_backend.domain.rooms.enqueued_songs.enqueued_song_states.EnqueuedSongState;
import com.xsedox.roomplay_backend.domain.rooms.enqueued_songs.vote_statuses.VoteStatus;
import com.xsedox.roomplay_backend.domain.rooms.user_roles.UserRole;
import com.xsedox.roomplay_backend.domain.shared.contracts.StringEncrypter;
import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;
import com.xsedox.roomplay_backend.domain.users.UserId;
import com.xsedox.roomplay_backend.test_helpers.AppIntegrationTest;
import com.xsedox.roomplay_backend.test_helpers.WithCustomRoomPlayPrincipal;
import com.xsedox.roomplay_backend.testdata.builders.ExternalCredentialsTestDataBuilder;
import com.xsedox.roomplay_backend.testdata.builders.RoomTestDataBuilder;
import com.xsedox.roomplay_backend.testdata.builders.UserTestDataBuilder;
import com.xsedox.roomplay_backend.testdata.defaults.EnqueuedSongDefaults;
import com.xsedox.roomplay_backend.testdata.defaults.ExternalCredentialsDefaults;
import com.xsedox.roomplay_backend.testdata.defaults.RoomDefaults;
import com.xsedox.roomplay_backend.testdata.defaults.SongDataDefaults;
import com.xsedox.roomplay_backend.testdata.defaults.UserDefaults;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

/**
 * RoomControllerTest
 */
@AppIntegrationTest
@AutoConfigureMockMvc
public class RoomControllerTest {
  static final String USER_ID = "00000000-0000-0000-0000-000000000001";
  MockMvc mockMvc;
  EntityManager entityManager;

  @MockitoBean
  StringEncrypter encrypter;

  @Autowired
  public RoomControllerTest(MockMvc mockMvc, EntityManager entityManager) {
    this.mockMvc = mockMvc;
    this.entityManager = entityManager;
  }

  @Test
  @Transactional
  @WithCustomRoomPlayPrincipal(oidcSubject = ExternalCredentialsDefaults.EXTERNAL_ID, userId = USER_ID)
  void getCurrentUserRoom_withoutSongs_returnsRoomInfoHeader() throws Exception {
    var user = UserTestDataBuilder.user().withId(UserId.fromString(USER_ID)).build();
    var room = RoomTestDataBuilder.room().build();
    var externalCredentials = ExternalCredentialsTestDataBuilder
        .externalCredentials()
        .withUserId(user.getId()).build();
    persistFlushClear(user);
    persistFlushClear(externalCredentials);
    persistFlushClear(room);

    Mockito.when(encrypter.decrypt(room.getEncryptedQrCode()))
        .thenReturn(room.getEncryptedQrCode().value());
    mockMvc.perform(get("/rooms/mine"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.name").value(RoomDefaults.ROOM_NAME))
        .andExpect(jsonPath("$.data.boostData").value(Matchers.nullValue()))
        .andExpect(jsonPath("$.data.songs", Matchers.hasSize(0)))
        .andExpect(jsonPath("$.data.qrCode").value(RoomDefaults.ENCRYPTED_QR_CODE.value()))
        .andExpect(jsonPath("$.data.playingSong").value(Matchers.nullValue()))
        .andExpect(jsonPath("$.data.userRole").value(UserRole.HOST.toString()))
        .andExpect(jsonPath("$.data.musicProvider").value(MusicProvider.YOUTUBE.toString()));
  }

  @Test
  @Transactional
  @WithCustomRoomPlayPrincipal(oidcSubject = ExternalCredentialsDefaults.EXTERNAL_ID, userId = USER_ID)
  void getCurrentUserRoom_withSong_withoutPlayingSong_returnsRoomInfoHeader() throws Exception {
    EnqueuedSong enqueuedSong = RoomTestDataBuilder.EnqueuedSongTestDataBuilder.enqueuedSong().build();
    var enqueuedSongs = new HashSet<>(Collections.singleton(enqueuedSong));
    var user = UserTestDataBuilder.user().withId(UserId.fromString(USER_ID)).build();
    var room = RoomTestDataBuilder.room()
        .withEnqueuedSongs(enqueuedSongs).build();
    var externalCredentials = ExternalCredentialsTestDataBuilder
        .externalCredentials()
        .withUserId(user.getId()).build();
    persistFlushClear(user);
    persistFlushClear(externalCredentials);
    persistFlushClear(room);

    Mockito.when(encrypter.decrypt(room.getEncryptedQrCode()))
        .thenReturn(room.getEncryptedQrCode().value());
    mockMvc.perform(get("/rooms/mine"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.name").value(RoomDefaults.ROOM_NAME))
        .andExpect(jsonPath("$.data.boostData").value(Matchers.nullValue()))
        .andExpect(jsonPath("$.data.songs", Matchers.hasSize(1)))
        .andExpect(jsonPath("$.data.songs[0].title").value(SongDataDefaults.TITLE))
        .andExpect(jsonPath("$.data.songs[0].author").value(SongDataDefaults.AUTHOR))
        .andExpect(jsonPath("$.data.songs[0].addedBy").value(UserDefaults.FULL_NAME.toString()))
        .andExpect(jsonPath("$.data.songs[0].votes").value(0))
        .andExpect(jsonPath("$.data.songs[0].albumCoverUrl").value(SongDataDefaults.ALBUM_COVER_URL.toString()))
        .andExpect(jsonPath("$.data.songs[0].id").value(enqueuedSong.getId().toString()))
        .andExpect(jsonPath("$.data.songs[0].state").value(EnqueuedSongState.ENQUEUED.toString()))
        .andExpect(jsonPath("$.data.songs[0].voteStatus").value(VoteStatus.NOT_VOTED.toString()))
        .andExpect(jsonPath("$.data.songs[0].addedAtUtc").value(EnqueuedSongDefaults.ADDED_AT.toString()))
        .andExpect(jsonPath("$.data.qrCode").value(RoomDefaults.ENCRYPTED_QR_CODE.value()))
        .andExpect(jsonPath("$.data.playingSong").value(Matchers.nullValue()))
        .andExpect(jsonPath("$.data.userRole").value(UserRole.HOST.toString()))
        .andExpect(jsonPath("$.data.musicProvider").value(MusicProvider.YOUTUBE.toString()));
  }

  private <E> void persistFlushClear(E entity) {
    entityManager.persist(entity);
    entityManager.flush();
    entityManager.clear();
  }
}
