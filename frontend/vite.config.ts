import { fileURLToPath, URL } from 'node:url';
import fs from 'node:fs';
import path from 'node:path';

import { defineConfig, loadEnv, ResolvedConfig } from 'vite';
import vue from '@vitejs/plugin-vue';
import vueJsx from '@vitejs/plugin-vue-jsx';
import vueDevTools from 'vite-plugin-vue-devtools';
import { getCspConfig } from './src/config/csp_config.ts';
import { securityHeaders } from './src/config/security_headers_config.ts';
import { createAppConfig } from './src/config/env.ts';

function cloudflareHeadersPlugin(getCsp: () => string) {
  let resolvedConfig: ResolvedConfig;
  return {
    name: 'generate-cloudflare-headers',
    apply: 'build',
    configResolved(config: ResolvedConfig) {
      resolvedConfig = config;
    },
    closeBundle() {
      const finalHeaders = { ...securityHeaders };
      const computedCsp = getCsp().trim();
      if (computedCsp.length > 0) {
        finalHeaders['Content-Security-Policy'] = computedCsp;
      }
      const headerLines = Object.entries(finalHeaders).map(([name, value]) => {
        const line = `  ${name}: ${value}`;
        // Fail fast if a massive hash list ever breaches Cloudflare's _headers line cap
        if (line.length > 2000) {
          throw new Error(
            `Cloudflare _headers line for "${name}" is ${line.length} chars (max 2000).`,
          );
        }
        return line;
      });

      const fileContent = [
        '/*',
        ...headerLines,
        '',
        '/assets/*',
        '  Cache-Control: public, max-age=31536000, immutable',
        '',
      ].join('\n');

      const outDir = path.resolve(resolvedConfig.root, resolvedConfig.build.outDir);
      fs.writeFileSync(path.join(outDir, '_headers'), fileContent, 'utf8');
    },
  };
}
// https://vite.dev/config/
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), 'VITE_');
  const isDev = mode === 'development';
  const cspAdapter = getCspConfig(isDev);
  return {
    test: {
      globals: true,
      environment: 'jsdom',
      server: {
        deps: {
          inline: ['vuetify'],
        },
      },
    },
    plugins: [
      vue(),
      vueJsx(),
      vueDevTools(),
      cspAdapter.plugin,
      cloudflareHeadersPlugin(cspAdapter.getCsp),
    ],
    resolve: {
      alias: {
        '@': fileURLToPath(new URL('./src', import.meta.url)),
      },
    },
    server: {
      proxy: {
        '/api/v1': {
          target: 'http://localhost:7654',
        },
      },
      headers: securityHeaders,
      host: createAppConfig(env.VITE_APP_ORIGIN, env.VITE_APP_PORT).origin,
      port: createAppConfig(env.VITE_APP_ORIGIN, env.VITE_APP_PORT).clientPort,
    },
  };
});
