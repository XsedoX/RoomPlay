import type { TMusicProvider } from '@/shared/TMusicProvider';

export default interface IGetUserResponse {
  name: string;
  surname: string;
  musicProvider: TMusicProvider;
}
