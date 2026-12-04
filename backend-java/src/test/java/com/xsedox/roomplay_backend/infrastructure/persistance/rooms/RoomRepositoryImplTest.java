package com.xsedox.roomplay_backend.infrastructure.persistance.rooms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.xsedox.roomplay_backend.application.contracts.RoomRepository;
import com.xsedox.roomplay_backend.domain.shared.contracts.StringEncrypter;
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
  }

  private <E> void persistFlushClear(E entity) {
    entityManager.persist(entity);
    entityManager.flush();
    entityManager.clear();
  }
}
