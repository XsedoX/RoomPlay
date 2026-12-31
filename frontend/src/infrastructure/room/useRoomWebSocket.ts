import { onScopeDispose, ref } from 'vue';
import { Client } from '@stomp/stompjs';
import type { IApiJsonPatchResponse, IApiProblemDetailsResponse } from '../utils/IApiResponse';
import type { IPatchEnqueuedSong } from './responses/IPatchEnqueuedSong';
import type { ISongListRoomStoreModel } from './ISongListRoomStoreModel';
import type { TSongState } from './TSongState';
import type { TVoteStatus } from './TVoteStatus';
import { useRoomStore } from '@/stores/room_store';
import { useNotificationStore } from '@/stores/notification_store';
import type { IEnqueueSongRequest } from './requests/IEnqueueSongRequest';
import { TSnackbarColor } from '../utils/TSnackbarColor';
import { UserRepository } from '../user/user_repository';
import { getAppConfig } from '@/config/env';

const HEARTBEAT_INTERVAL_MS = 25_000; // 25 seconds

export function useRoomWebSocket() {
  const isConnected = ref(false);
  const roomStore = useRoomStore();
  const notificationStore = useNotificationStore();
  const client = new Client({
    heartbeatIncoming: HEARTBEAT_INTERVAL_MS,
    heartbeatOutgoing: HEARTBEAT_INTERVAL_MS,
    brokerURL: getAppConfig().wsBrokerUrl + '/rooms/ws',
    // // Logs raw STOMP frames (CONNECT, ERROR, etc.) to the browser console
    // debug: (msg) => console.log('[STOMP]', msg),
    //
    // // Fires when Spring rejects CONNECT or SUBSCRIBE with a STOMP ERROR frame
    // onStompError: (frame) => {
    //   console.error('STOMP Broker Error:', frame.headers['message']);
    //   console.error('Details:', frame.body);
    // },
    beforeConnect: async () => {
      const token = await UserRepository.getUserCsrfToken();
      if (!token.isSuccess) {
        notificationStore.showSnackbar('Failed to get CSRF token', TSnackbarColor.ERROR);
        return;
      }
      client.connectHeaders = {
        [token.data.headerName]: token.data.token,
      };
    },
  });
  function connect() {
    client.onConnect = () => {
      isConnected.value = true;

      client.subscribe(`/topic/rooms/${roomStore.room?.id}/enqueue-song-patch`, (frame) => {
        const response = JSON.parse(frame.body) as IApiJsonPatchResponse<IPatchEnqueuedSong>;
        response.data.forEach((operation) => {
          const song: ISongListRoomStoreModel = {
            addedBy: operation.value.addedBy!,
            votes: operation.value.votes!,
            albumCoverUrl: operation.value.albumCoverUrl!,
            title: operation.value.title!,
            author: operation.value.author!,
            id: operation.value.id!,
            state: operation.value.state as TSongState,
            voteStatus: operation.value.voteStatus as TVoteStatus,
          };
          roomStore.enqueueSong(song);
        });
      });
      client.subscribe('/user/queue/errors', (frame) => {
        const response = JSON.parse(frame.body) as IApiProblemDetailsResponse;
        notificationStore.showSnackbar(response.title, TSnackbarColor.ERROR);
      });
    };
    client.onWebSocketClose = () => {
      isConnected.value = false;
    };
    client.activate();
  }
  const enqueueSong = (request: IEnqueueSongRequest) =>
    client.publish({
      destination: `/app/rooms/${roomStore.room?.id}/enqueue-song`,
      body: JSON.stringify(request),
    });
  onScopeDispose(() => {
    client.deactivate();
  });
  return { enqueueSong, connect, isConnected };
}
