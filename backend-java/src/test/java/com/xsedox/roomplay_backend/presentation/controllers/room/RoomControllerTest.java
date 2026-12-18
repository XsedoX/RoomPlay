package com.xsedox.roomplay_backend.presentation.controllers.room;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.xsedox.roomplay_backend.domain.rooms.Room;
import com.xsedox.roomplay_backend.domain.rooms.RoomId;
import com.xsedox.roomplay_backend.domain.rooms.enqueued_songs.EnqueuedSong;
import com.xsedox.roomplay_backend.domain.rooms.enqueued_songs.enqueued_song_states.EnqueuedSongState;
import com.xsedox.roomplay_backend.domain.rooms.enqueued_songs.vote_statuses.VoteStatus;
import com.xsedox.roomplay_backend.domain.rooms.rooms_members_metadata.RoomsMembersMetadata;
import com.xsedox.roomplay_backend.domain.rooms.user_roles.UserRole;
import com.xsedox.roomplay_backend.domain.shared.contracts.StringEncrypter;
import com.xsedox.roomplay_backend.domain.shared.contracts.StringHasher;
import com.xsedox.roomplay_backend.domain.shared.value_objects.encypted_strings.EncryptedString;
import com.xsedox.roomplay_backend.domain.shared.value_objects.hashed_strings.HashedString;
import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;
import com.xsedox.roomplay_backend.domain.users.UserId;
import com.xsedox.roomplay_backend.presentation.controllers.room.dtos.CreateRoomDto;
import com.xsedox.roomplay_backend.presentation.controllers.room.dtos.JoinRoomPasswordDto;
import com.xsedox.roomplay_backend.presentation.responses.SuccessApiResponse;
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
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/**
 * RoomControllerTest
 */
@AppIntegrationTest
public class RoomControllerTest {
  static final String USER_ID = "00000000-0000-0000-0000-000000000001";
  static final String JOINING_USER_ID = "00000000-0000-0000-0000-000000000002";
  MockMvc mockMvc;
  EntityManager entityManager;
  private ObjectMapper objectMapper;

  @MockitoBean
  StringEncrypter encrypter;

  @MockitoBean
  StringHasher passwordHasher;

  @Autowired
  public RoomControllerTest(MockMvc mockMvc, EntityManager entityManager,
      ObjectMapper objectMapper) {
    this.mockMvc = mockMvc;
    this.objectMapper = objectMapper;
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
        .andExpect(jsonPath("$.data.roomId").value(room.getId().value().toString()))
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

  @Test
  @Transactional
  @WithCustomRoomPlayPrincipal(oidcSubject = ExternalCredentialsDefaults.EXTERNAL_ID, userId = USER_ID)
  void createRoom() throws Exception {
    var user = UserTestDataBuilder.user().withId(UserId.fromString(USER_ID)).build();
    var externalCredentials = ExternalCredentialsTestDataBuilder
        .externalCredentials()
        .withUserId(user.getId()).build();
    persistFlushClear(user);
    persistFlushClear(externalCredentials);
    var assertPassword = "tempPassword111";
    var assertHashedPasswrod = new HashedString("$" + assertPassword);
    var roomCreateDto = new CreateRoomDto(
        RoomDefaults.ROOM_NAME,
        assertPassword,
        assertPassword);
    var assertQrCode = "tempQrCode";
    var assertEnqcryptedQrCode = new EncryptedString(assertQrCode);

    Mockito.when(encrypter.generateRandomString())
        .thenReturn(assertQrCode);
    Mockito.when(encrypter.encrypt(assertQrCode))
        .thenReturn(assertEnqcryptedQrCode);

    Mockito.when(passwordHasher.hash(assertPassword))
        .thenReturn(assertHashedPasswrod);

    var response = mockMvc.perform(post("/rooms/create")
        .with(SecurityMockMvcRequestPostProcessors.csrf())
        .contentType("application/json")
        .content(objectMapper.writeValueAsString(roomCreateDto)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.data").exists())
        .andExpect(jsonPath("$.data").value(Matchers.notNullValue()))
        .andReturn().getResponse().getContentAsString();

    var responseDto = objectMapper.readValue(response, new TypeReference<SuccessApiResponse<RoomId>>() {
    });
    assertNotNull(responseDto.data());
    var room = entityManager.find(Room.class, responseDto.data());
    assertNotNull(room);
    assertEquals(RoomDefaults.ROOM_NAME, room.getName());
    assertEquals(1, room.getMembersIds().size());
    assertTrue(room.getMembersIds().contains(user.getId()));
    assertEquals(user.getId(), room.getHostId());
  }

  @Test
  @Transactional
  @WithCustomRoomPlayPrincipal(oidcSubject = ExternalCredentialsDefaults.EXTERNAL_ID, userId = JOINING_USER_ID)
  void joinRoomPassword() throws Exception {
    var host = UserTestDataBuilder.user().withId(UserId.fromString(USER_ID)).build();
    var joiningUser = UserTestDataBuilder.user().withId(UserId.fromString(JOINING_USER_ID)).build();
    var externalCredentials = ExternalCredentialsTestDataBuilder
        .externalCredentials()
        .withUserId(joiningUser.getId()).build();
    var room = RoomTestDataBuilder.room().withHostId(host.getId()).build();
    persistFlushClear(host);
    persistFlushClear(joiningUser);
    persistFlushClear(externalCredentials);
    persistFlushClear(room);

    var password = "correctPassword123";
    Mockito.when(passwordHasher.verify(password, room.getPasswordHash())).thenReturn(true);
    var joinRoomPasswordDto = new JoinRoomPasswordDto(room.getId(), password);

    mockMvc.perform(put("/rooms/join-password")
        .with(SecurityMockMvcRequestPostProcessors.csrf())
        .contentType("application/json")
        .content(objectMapper.writeValueAsString(joinRoomPasswordDto)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data").value(Matchers.nullValue()));

    var roomFromDb = entityManager.find(Room.class, room.getId());
    assertNotNull(roomFromDb);
    assertTrue(
        roomFromDb.getMembersIds().contains(joiningUser.getId()),
        "members=" + roomFromDb.getMembersIds() + ", expected=" + joiningUser.getId());
  }

  @Test
  @Transactional
  @WithCustomRoomPlayPrincipal(oidcSubject = ExternalCredentialsDefaults.EXTERNAL_ID, userId = JOINING_USER_ID)
  void leaveRoom() throws Exception {
    var host = UserTestDataBuilder.user().withId(UserId.fromString(USER_ID)).build();
    var leavingUser = UserTestDataBuilder.user().withId(UserId.fromString(JOINING_USER_ID)).build();
    var externalCredentials = ExternalCredentialsTestDataBuilder
        .externalCredentials()
        .withUserId(leavingUser.getId()).build();
    var leavingUserMetadata = new RoomsMembersMetadata(leavingUser.getId(), UserRole.MEMBER, null);
    var room = RoomTestDataBuilder
        .room()
        .withHostId(host.getId())
        .withAdditionalMembers(Set.of(leavingUserMetadata)).build();
    persistFlushClear(host);
    persistFlushClear(leavingUser);
    persistFlushClear(externalCredentials);
    persistFlushClear(room);

    mockMvc.perform(put("/rooms/leave")
        .with(SecurityMockMvcRequestPostProcessors.csrf()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data").value(Matchers.nullValue()));

    var roomFromDb = entityManager.find(Room.class, room.getId());
    assertNotNull(roomFromDb);
    assertFalse(
        roomFromDb.getMembersIds().contains(leavingUser.getId()),
        "members=" + roomFromDb.getMembersIds() + ", expected=" + leavingUser.getId());
  }

  private <E> void persistFlushClear(E entity) {
    entityManager.persist(entity);
    entityManager.flush();
    entityManager.clear();
  }
}
