package com.xsedox.roomplay_backend.infrastructure.persistance.rooms;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.xsedox.roomplay_backend.application.contracts.RoomRepository;
import com.xsedox.roomplay_backend.application.room.get_room.BoostDataDto;
import com.xsedox.roomplay_backend.application.room.get_room.GetRoomQueryResponse;
import com.xsedox.roomplay_backend.application.room.get_room.PlayingSongDto;
import com.xsedox.roomplay_backend.application.room.get_room.RoomListSongDto;
import com.xsedox.roomplay_backend.domain.rooms.Room;
import com.xsedox.roomplay_backend.domain.rooms.RoomId;
import com.xsedox.roomplay_backend.domain.shared.contracts.StringEncrypter;
import com.xsedox.roomplay_backend.domain.shared.value_objects.encypted_strings.EncryptedString;
import com.xsedox.roomplay_backend.domain.users.UserId;

/**
 * RoomRepositoryImpl
 */
@Repository
public class RoomRepositoryImpl implements RoomRepository {
  private final RoomJpaRepository roomJpaRepository;
  private final StringEncrypter encrypter;

  public RoomRepositoryImpl(RoomJpaRepository roomJpaRepository, StringEncrypter encrypter) {
    this.roomJpaRepository = roomJpaRepository;
    this.encrypter = encrypter;
    super();
  }

  @Override
  @Transactional
  public Room save(Room entity) {
    return roomJpaRepository.save(entity);
  }

  @Override
  @Transactional
  public void delete(Room entity) {
    roomJpaRepository.delete(entity);
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<Room> findById(RoomId id) {
    return roomJpaRepository.findById(id);
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<GetRoomQueryResponse> findRoomInfoHeaderByUserId(UserId userId) {
    var roomInfoHeaderOptional = roomJpaRepository.findRoomInfoHeaderByUserId(userId);
    if (roomInfoHeaderOptional.isEmpty()) {
      return Optional.empty();
    }
    var roomInfoHeader = roomInfoHeaderOptional.get();
    var roomIdOptional = roomJpaRepository.findRoomIdByUserId(userId);
    if (roomIdOptional.isEmpty()) {
      return Optional.empty();
    }
    var roomId = roomIdOptional.get();
    var musicProviderOptional = roomJpaRepository.findRoomMusicProviderById(roomId);
    if (musicProviderOptional.isEmpty()) {
      return Optional.empty();
    }
    List<RoomListSongDto> songs = roomJpaRepository.findRoomListSongDtoByUserId(userId);
    EncryptedString encryptedQrCode = roomInfoHeader.encryptedQrCode();
    BoostDataDto boostData = null;
    if (roomInfoHeader.boostCooldownSeconds() != null && roomInfoHeader.boostUsedAtUtc() != null) {
      boostData = new BoostDataDto(
          roomInfoHeader.boostUsedAtUtc(),
          roomInfoHeader.boostCooldownSeconds());
    }

    var playingSongOptional = roomJpaRepository.findPlayingSongDtoById(roomId);
    PlayingSongDto playingSong = null;
    if (playingSongOptional.isPresent()) {
      playingSong = playingSongOptional.get();
    }
    return Optional.of(new GetRoomQueryResponse(
        roomInfoHeader.name(),
        roomInfoHeader.roomId(),
        boostData,
        songs,
        encrypter.decrypt(encryptedQrCode),
        playingSong,
        roomInfoHeader.userRole(),
        musicProviderOptional.get()));
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<RoomId> findIdByUserId(UserId userId) {
    return roomJpaRepository.findRoomIdByUserId(userId);
  }

  @Override
  @Transactional(readOnly = true)
  public boolean doesUserHaveRoom(UserId userId) {
    return roomJpaRepository.existsByMembers_UserId(userId);
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<Room> findByUserId(UserId userId) {
    return roomJpaRepository.findByMembers_UserId(userId);
  }

}
