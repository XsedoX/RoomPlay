// frontend/src/config/env.ts
export interface AppConfig {
  readonly origin: string;
  readonly apiBaseUrl: string;
  readonly wsBrokerUrl: string;
  readonly clientPort: number;
}

export function createAppConfig(
  rawOrigin: string | undefined,
  rawPort: string | undefined,
): AppConfig {
  if (!rawOrigin) {
    throw new Error('Missing VITE_APP_ORIGIN! Check .env.development or CI env vars.');
  }
  if (!rawPort) throw new Error('Missing VITE_APP_PORT! ...');

  const httpOrigin = new URL(rawOrigin);
  if (httpOrigin.protocol !== 'http:' && httpOrigin.protocol !== 'https:') {
    throw new Error(`VITE_APP_ORIGIN must be http:// or https:// (got ${httpOrigin.protocol})`);
  }

  const wsUrl = new URL('/api/v1/rooms/ws', httpOrigin);
  wsUrl.protocol = httpOrigin.protocol === 'https:' ? 'wss:' : 'ws:';

  const clientPort = Number.parseInt(rawPort, 10);
  if (!Number.isInteger(clientPort))
    throw new Error(`VITE_APP_PORT must be an integer (got ${rawPort})`);
  return {
    origin: httpOrigin.origin,
    apiBaseUrl: new URL('/api/v1', httpOrigin).toString(),
    wsBrokerUrl: wsUrl.toString(),
    clientPort: clientPort,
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
    };
    cachedConfig = createAppConfig(raw.origin, raw.port);
  }
  return cachedConfig;
}

// Optional: only for resetting cached state in tests if needed
export function resetAppConfigCache(): void {
  cachedConfig = null;
}
