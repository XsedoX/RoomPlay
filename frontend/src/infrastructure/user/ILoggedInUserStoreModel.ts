import type { TMusicProvider } from '@/shared/TMusicProvider';

export interface ILoggedInUserStoreModel {
  name: string;
  surname: string;
  musicProvider: TMusicProvider;
}
