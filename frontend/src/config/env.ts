// frontend/src/config/env.ts
export interface AppConfig {
  readonly origin: string;
  readonly apiUrl: string;
  readonly wsBrokerUrl: string;
  readonly clientPort: number;
  readonly apiBasePath: string;
}

export function createAppConfig(
  rawOrigin: string | undefined,
  rawPort: string | undefined,
  rawApiUrl: string | undefined,
): AppConfig {
  const apiBasePath = '/api/v1';
  if (!rawOrigin) {
    throw new Error('Missing VITE_APP_ORIGIN! Check .env.development or CI env vars.');
  }
  if (!rawPort) throw new Error('Missing VITE_APP_PORT! ...');
  if (!rawApiUrl) throw new Error('Missing VITE_API_BASE_URL! ...');

  const httpOrigin = new URL(rawOrigin);
  if (httpOrigin.protocol !== 'http:' && httpOrigin.protocol !== 'https:') {
    throw new Error(`VITE_APP_ORIGIN must be http:// or https:// (got ${httpOrigin.protocol})`);
  }
  const apiUrl = new URL(apiBasePath, rawApiUrl);
  if (apiUrl.protocol !== 'http:' && apiUrl.protocol !== 'https:') {
    throw new Error(`VITE_API_URL must be http:// or https:// (got ${apiUrl.protocol})`);
  }

  const wsUrl = new URL(apiUrl);
  wsUrl.protocol = httpOrigin.protocol === 'https:' ? 'wss:' : 'ws:';

  const clientPort = Number.parseInt(rawPort, 10);
  if (!Number.isInteger(clientPort))
    throw new Error(`VITE_APP_PORT must be an integer (got ${rawPort})`);
  return {
    origin: httpOrigin.origin,
    apiUrl: apiUrl.toString(),
    wsBrokerUrl: wsUrl.toString(),
    clientPort: clientPort,
    apiBasePath: apiBasePath,
  };
}

let cachedConfig: AppConfig | null = null;

export function getAppConfig(): AppConfig {
  if (!cachedConfig) {
    const raw = {
      origin:
        import.meta.env?.VITE_APP_ORIGIN ??
        (globalThis as { process?: { env?: Record<string, string | undefined> } }).process?.env?.[
          'VITE_APP_ORIGIN'
        ],
      port:
        import.meta.env?.VITE_APP_PORT ??
        (globalThis as { process?: { env?: Record<string, string | undefined> } }).process?.env?.[
          'VITE_APP_PORT'
        ],
      apiUrl:
        import.meta.env?.VITE_API_URL ??
        (globalThis as { process?: { env?: Record<string, string | undefined> } }).process?.env?.[
          'VITE_API_URL'
        ],
    };
    cachedConfig = createAppConfig(raw.origin, raw.port, raw.apiUrl);
  }
  return cachedConfig;
}

// Optional: only for resetting cached state in tests if needed
export function resetAppConfigCache(): void {
  cachedConfig = null;
}
