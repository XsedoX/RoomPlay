import { defineStore } from 'pinia';
import { computed, ref } from 'vue';
import type IRoomStoreModel from '@/infrastructure/room/IRoomStoreModel.ts';
import { TUserRole } from '@/infrastructure/user/TUserRole.ts';
import type { ISongListRoomStoreModel } from '@/infrastructure/room/ISongListRoomStoreModel.ts';
import type { TSongState } from '@/infrastructure/room/TSongState.ts';
import { useRouter } from 'vue-router';
import type IPlayingSongModel from '@/infrastructure/room/IPlayingSongModel.ts';
import { TVoteStatus } from '@/infrastructure/room/TVoteStatus.ts';
import 'pinia-plugin-persistedstate';
import { RoomRepository } from '@/infrastructure/room/room_repository';
import { Guid, type IGuid } from '@/shared/guid/Guid';
import type ICreateRoomRequest from '@/infrastructure/room/requests/ICreateRoomRequest';
import type IJoinRoomPasswordRequest from '@/infrastructure/room/requests/IJoinRoomPasswordRequest';

export const useRoomStore = defineStore(
  'room',
  () => {
    const room = ref<IRoomStoreModel | null>(null);
    const songs = ref<ISongListRoomStoreModel[] | null>(null);
    const playingSong = ref<IPlayingSongModel | null>(null);
    const router = useRouter();

    function resetRoomStore() {
      room.value = null;
      songs.value = null;
      playingSong.value = null;
    }

    async function createRoom(roomData: ICreateRoomRequest) {
      const response = await RoomRepository.createRoom(roomData);
      if (response.isSuccess) {
        await router.replace({ name: 'RoomPage' });
        return null;
      }
      if (response.validationErrors) {
        return response.validationErrors;
      }
      return null;
    }

    const isBoostAvailable = computed(() => {
      if (!room.value?.boostData) return false;
      const now = new Date();
      const elapsedSeconds = (now.getTime() - room.value.boostData.boostUsedAtUtc.getTime()) / 1000;
      return elapsedSeconds > room.value.boostData.boostCooldownSeconds;
    });
    function upVoteSong(songId: IGuid) {
      const song = songs.value?.find(
        (song) =>
          song.id.toString() === songId.toString() && song.voteStatus === TVoteStatus.notVoted,
      );
      if (song) {
        song.votes += 1;
        song.voteStatus = TVoteStatus.upvoted;
      }
    }
    function downVoteSong(songId: IGuid) {
      const song = songs.value?.find(
        (song) =>
          song.id.toString() === songId.toString() && song.voteStatus === TVoteStatus.notVoted,
      );
      if (song) {
        song.votes -= 1;
        song.voteStatus = TVoteStatus.downvoted;
      }
    }
    function setRoom(roomData: IRoomStoreModel) {
      room.value = roomData;
    }
    function setSongs(songsData: ISongListRoomStoreModel[]) {
      songs.value = songsData;
    }
    function setPlayingSong(playingSongData: IPlayingSongModel | null) {
      playingSong.value = playingSongData;
    }
    function setRoomAndSongsAndPlayingSong(
      roomData: IRoomStoreModel,
      songsData: ISongListRoomStoreModel[],
      playingSongData: IPlayingSongModel | null,
    ) {
      setRoom(roomData);
      setSongs(songsData);
      setPlayingSong(playingSongData);
    }
    async function getRoom() {
      let isError = false;

      const response = await RoomRepository.getRoom();
      if (response.isSuccess) {
        room.value = {
          id: new Guid(response.data.roomId),
          name: response.data.name,
          qrCode: response.data.qrCode,
          userRole: response.data.userRole as TUserRole,
          boostData: response.data.boostData,
          musicProvider: response.data.musicProvider,
        };
        songs.value = response.data.songs.map((song) => ({
          ...song,
          state: song.state as TSongState,
          voteStatus: song.voteStatus as TVoteStatus,
          id: new Guid(song.id),
        }));
        playingSong.value = response.data.playingSong;
        setRoomAndSongsAndPlayingSong(room.value, songs.value, playingSong.value);
        return isError;
      }
      isError = true;
      resetRoomStore();
      return isError;
    }
    async function getUserRoomMembership() {
      const response = await RoomRepository.getUserRoomMembership();
      if (!response.isSuccess) {
        resetRoomStore();
        return false;
      }
      return response.data;
    }
    async function leaveRoom() {
      await RoomRepository.leaveRoom();
      resetRoomStore();
    }
    async function deleteRoom() {
      //await RoomRepository.deleteRoom();
      resetRoomStore();
    }
    async function joinRoomPassword(roomData: IJoinRoomPasswordRequest) {
      const response = await RoomRepository.joinRoomPassword(roomData);
      if (response.isSuccess) {
        await router.replace({ name: 'RoomPage' });
        return null;
      }
      if (response.validationErrors) {
        return response.validationErrors;
      }
      return null;
    }
    async function enqueueSong(song: ISongListRoomStoreModel) {
      songs.value?.push(song);
    }

    const isHost = computed(() => room.value?.userRole === TUserRole.host);

    return {
      enqueueSong,
      room,
      createRoom,
      isHost,
      getRoom,
      songs,
      playingSong,
      upVoteSong,
      downVoteSong,
      getUserRoomMembership,
      leaveRoom,
      isBoostAvailable,
      joinRoomPassword,
      deleteRoom,
    };
  },
  {
    persist: {
      key: 'roomplay-room',
    },
  },
);
