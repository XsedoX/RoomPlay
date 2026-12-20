import type { IRepositoryResponse } from '../utils/IRepositoryResponse';
import type { IApiSuccessResponse } from '../utils/IApiResponse';
import api_client from '../utils/api_client';
import { getAppConfig } from '@/config/env';

const URLS = {
  logout: '/logout',
  loginGoogle: `${getAppConfig().apiBaseUrl}/oauth2/authorization/google`,
};

export const AuthenticationRepository = {
  logout: async (): Promise<IRepositoryResponse> => {
    try {
      await api_client.post<IApiSuccessResponse>(URLS.logout);
      return {
        isSuccess: true,
        data: undefined,
      };
    } catch {
      return {
        isSuccess: false,
      };
    }
  },
  loginWithGoogle: (): void => {
    globalThis.location.assign(URLS.loginGoogle);
  },
};
