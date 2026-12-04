import api_client from '@/infrastructure/utils/api_client.ts';
import type { IRepositoryResponse } from '../utils/IRepositoryResponse';
import type { IApiSuccessResponse } from '../utils/IApiResponse';

const URLS = {
  logout: '/logout',
  loginGoogle: `${import.meta.env['VITE_API_BASE_URL']}/oauth2/authorization/google`,
};

export const AuthenticationRepository = {
  logout: async (): Promise<IRepositoryResponse> => {
    return await api_client
      .post<IApiSuccessResponse>(URLS.logout)
      .then(() => ({
        isSuccess: true,
        data: undefined,
      }))
      .catch(() => {
        return {
          isSuccess: false,
        };
      });
  },
  loginWithGoogle: (): void => {
    globalThis.location.assign(URLS.loginGoogle);
  },
};
