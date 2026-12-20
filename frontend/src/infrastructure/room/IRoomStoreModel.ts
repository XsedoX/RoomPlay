import type { TUserRole } from '@/infrastructure/user/TUserRole.ts';
import type { IGuid } from '@/shared/guid/Guid';

export default interface IRoomStoreModel {
  id: IGuid;
  name: string;
  boostData: IBoostData | null;
  qrCode: string;
  userRole: TUserRole;
}
export interface IBoostData {
  boostUsedAtUtc: Date;
  boostCooldownSeconds: number;
}
