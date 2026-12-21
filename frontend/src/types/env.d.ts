/// <reference types="vite/client" />
interface ImportMetaEnv {
  readonly VITE_APP_ORIGIN?: string;
  readonly VITE_APP_PORT?: string;
  readonly VITE_API_URL?: string;
  readonly VITE_API_BASE_PATH?: string;
}
interface ImportMeta {
  readonly env: ImportMetaEnv;
}
