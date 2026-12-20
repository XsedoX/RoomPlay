package com.xsedox.roomplay_backend.infrastructure.persistance.rooms;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.xsedox.roomplay_backend.application.room.get_room.PlayingSongDto;
import com.xsedox.roomplay_backend.application.room.get_room.RoomListSongDto;
import com.xsedox.roomplay_backend.domain.rooms.Room;
import com.xsedox.roomplay_backend.domain.rooms.RoomId;
import com.xsedox.roomplay_backend.domain.rooms.enqueued_songs.enqueued_song_states.EnqueuedSongState;
import com.xsedox.roomplay_backend.domain.rooms.enqueued_songs.vote_statuses.VoteStatus;
import com.xsedox.roomplay_backend.domain.rooms.user_roles.UserRole;
import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;
import com.xsedox.roomplay_backend.domain.users.UserId;
import com.xsedox.roomplay_backend.infrastructure.persistance.rooms.daos.RoomInfoHeaderDao;

/**
 * RoomJpaRepository
 */
public interface RoomJpaRepository extends JpaRepository<Room, RoomId> {
  @Query("""
      select new com.xsedox.roomplay_backend.infrastructure.persistance.rooms.daos.RoomInfoHeaderDao(
          r.name,
          r.id,
          r.encryptedQrCode,
          r.boostCooldownSeconds,
          u.userRole,
          u.boostUsedAtUtc)
      from Room r
      join r.members u
      where u.userId = :userId
        """)
  Optional<RoomInfoHeaderDao> findRoomInfoHeaderByUserId(@Param("userId") UserId userId);

  @Query("""
      select ec.musicProvider
      from Room r
      join r.members host
      join ExternalCredentials ec on ec.id = host.userId
      where r.id = :roomId
         and host.userRole = :role
              """)
  Optional<MusicProvider> findRoomMusicProviderByRole(
      @Param("roomId") RoomId roomId,
      @Param("role") UserRole role);

  default Optional<MusicProvider> findRoomMusicProviderById(RoomId roomId) {
    return findRoomMusicProviderByRole(roomId, UserRole.HOST);
  }

  @Query("""
              select new com.xsedox.roomplay_backend.application.room.get_room.RoomListSongDto(
              es.songData.title,
              es.songData.author,
              coalesce(
                 concat(addedBy.fullName.name, ' ', addedBy.fullName.surname), 'Unknown'),
      (select coalesce(sum(case
                  when v2.voteStatus = :upvoted then 1
                  when v2.voteStatus = :downvoted then -1
                  else 0 end), 0)
       from EnqueuedSong es2
       join es2.votes v2
       where es2.id = es.id),
              es.songData.albumCoverUrl,
              es.id,
              es.songState,
              coalesce(currentUserVote.voteStatus, :notVoted),
              es.addedAtUtc
            )
              from Room r
              inner join r.members currentUser on currentUser.userId = :userId
              join r.enqueuedSongs es
              left join es.votes currentUserVote on currentUserVote.votedBy = currentUser.userId
              left join User addedBy on addedBy.id = es.addedByUserId
              order by es.addedAtUtc asc
                  """)
  List<RoomListSongDto> findRoomListSongDtoByUserId(
      @Param("userId") UserId userId,
      @Param("upvoted") VoteStatus upvoted,
      @Param("downvoted") VoteStatus downvoted,
      @Param("notVoted") VoteStatus notVoted);

  default List<RoomListSongDto> findRoomListSongDtoByUserId(UserId userId) {
    return findRoomListSongDtoByUserId(
        userId, VoteStatus.UPVOTED, VoteStatus.DOWNVOTED, VoteStatus.NOT_VOTED);
  }

  @Query("""
      select r.id
      from Room r
      join r.members u
      where u.userId = :userId
        """)
  Optional<RoomId> findRoomIdByUserId(@Param("userId") UserId userId);

  @Query("""
      select new com.xsedox.roomplay_backend.application.room.get_room.PlayingSongDto(
          es.songData.title,
          es.songData.author,
          es.startedAtUtc,
          es.songData.durationSeconds)
      from Room r
      join r.enqueuedSongs es
      where es.songState = :state
        and r.id = :roomId
      """)
  Optional<PlayingSongDto> findSongDtoByIdAndState(
      @Param("roomId") RoomId roomId,
      @Param("state") EnqueuedSongState state);

  default Optional<PlayingSongDto> findPlayingSongDtoById(RoomId roomId) {
    return findSongDtoByIdAndState(roomId, EnqueuedSongState.PLAYING);
  }

  boolean existsByMembers_UserId(UserId userId);

  Optional<Room> findByMembers_UserId(UserId userId);

}
