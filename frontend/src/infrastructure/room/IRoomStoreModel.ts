import type { TUserRole } from '@/infrastructure/user/TUserRole.ts';
import type { IGuid } from '@/shared/guid/Guid';
import type { TMusicProvider } from '@/shared/TMusicProvider';

export default interface IRoomStoreModel {
  id: IGuid;
  name: string;
  boostData: IBoostData | null;
  qrCode: string;
  userRole: TUserRole;
  musicProvider: TMusicProvider;
}
export interface IBoostData {
  boostUsedAtUtc: Date;
  boostCooldownSeconds: number;
}
