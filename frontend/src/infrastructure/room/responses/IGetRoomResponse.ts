import type { TMusicProvider } from '@/shared/TMusicProvider';
import type { TSongState } from '../TSongState';
import type { TVoteStatus } from '../TVoteStatus';
import type { TUserRole } from '@/infrastructure/user/TUserRole';
import { Guid } from '@/shared/guid/Guid';

export interface IGetRoomResponse {
  roomId: Guid;
  name: string;
  boostData: IGetRoomBoostData | null;
  songs: IGetRoomSongListResponse[];
  qrCode: string;
  playingSong: IGetRoomPlayingSongResponse | null;
  userRole: TUserRole;
  musicProvider: TMusicProvider;
}
export interface IGetRoomSongListResponse {
  title: string;
  author: string;
  addedBy: string;
  votes: number;
  albumCoverUrl: string;
  id: string;
  state: TSongState;
  voteStatus: TVoteStatus;
}
export interface IGetRoomPlayingSongResponse {
  title: string;
  author: string;
  startedAtUtc: Date;
  lengthSeconds: number;
}
export interface IGetRoomBoostData {
  boostUsedAtUtc: Date;
  boostCooldownSeconds: number;
}
