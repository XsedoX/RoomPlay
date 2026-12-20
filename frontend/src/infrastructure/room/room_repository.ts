import api_client from '@/infrastructure/utils/api_client.ts';
import type IJoinRoomPasswordRequest from './requests/IJoinRoomPasswordRequest';
import type { IRepositoryResponse } from '../utils/IRepositoryResponse';
import { HttpCodes } from '../utils/status_codes';
import { useNotificationStore } from '@/stores/notification_store';
import { TSnackbarColor } from '../utils/TSnackbarColor';
import type { IApiSuccessResponse } from '../utils/IApiResponse';
import type ICreateRoomRequest from './requests/ICreateRoomRequest';
import type { IGetRoomResponse } from './responses/IGetRoomResponse';
import { ApiError } from '../utils/ApiError';

const URLS = {
  createRoom: '/rooms/create',
  getRoom: '/rooms/mine',
  leaveRoom: '/rooms/leave',
  getUserRoomMembership: '/rooms/am-i-in-room',
  joinRoom: '/rooms/join-password',
  upgradeToWebSocket: '/rooms/ws',
};

export const RoomRepository = {
  createRoom: async (roomData: ICreateRoomRequest): Promise<IRepositoryResponse> => {
    return await api_client
      .post<IApiSuccessResponse>(URLS.createRoom, roomData)
      .then(() => {
        return {
          isSuccess: true,
          data: undefined,
        };
      })
      .catch((error: ApiError) => {
        if (error.problemDetails === undefined) {
          return {
            isSuccess: false,
          };
        }
        switch (error.problemDetails.status) {
          case HttpCodes.unprocessableEntity:
            return { isSuccess: false, validationErrors: error.problemDetails.validationErrors };
          default:
            return { isSuccess: false };
        }
      });
  },
  getRoom: async (): Promise<IRepositoryResponse<IGetRoomResponse>> => {
    return await api_client
      .get<IApiSuccessResponse<IGetRoomResponse>>(URLS.getRoom, { silent: true })
      .then((response) => {
        return {
          isSuccess: true,
          data: response.data.data,
        };
      })
      .catch((error: ApiError) => {
        const notificationStore = useNotificationStore();
        if (error.problemDetails === undefined) {
          notificationStore.showSnackbar(
            'Sorry, something went wrong. Please try again later.',
            TSnackbarColor.ERROR,
          );
          return {
            isSuccess: false,
          };
        }
        switch (error.problemDetails.status) {
          case HttpCodes.notFound:
            notificationStore.showSnackbar(
              'The room you were a member of has either expired or you got kicked or banned from it.',
              TSnackbarColor.INFO,
            );
            return {
              isSuccess: false,
            };
          default:
            notificationStore.showSnackbar(error.problemDetails.title, TSnackbarColor.ERROR);
            return {
              isSuccess: false,
            };
        }
      });
  },
  getUserRoomMembership: async (): Promise<IRepositoryResponse<boolean>> => {
    return await api_client
      .get<IApiSuccessResponse<boolean>>(URLS.getUserRoomMembership)
      .then((response) => {
        return {
          isSuccess: true,
          data: response.data.data,
        };
      })
      .catch(() => {
        return {
          isSuccess: false,
        };
      });
  },
  leaveRoom: async (): Promise<IRepositoryResponse> => {
    return await api_client
      .post<IApiSuccessResponse>(URLS.leaveRoom)
      .then(() => ({
        isSuccess: true,
        data: undefined,
      }))
      .catch((_) => ({
        isSuccess: false,
      }));
  },
  joinRoomPassword: async (roomData: IJoinRoomPasswordRequest): Promise<IRepositoryResponse> => {
    return await api_client
      .put<IApiSuccessResponse>(URLS.joinRoom, roomData)
      .then((response) => ({
        isSuccess: true,
        data: response.data.data,
      }))
      .catch(() => {
        return {
          isSuccess: false,
        };
      });
  },
};
