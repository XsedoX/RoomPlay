import type { Plugin } from 'vite';
import csp from 'vite-plugin-csp-guard';

export function getCspConfig(isDev: boolean): { plugin: Plugin; getCsp: () => string } {
  let computedCsp = '';
  const plugin = csp({
    dev: {
      run: true,
      outlierSupport: ['vue'],
    },
    policy: {
      'default-src': ["'self'"],
      'script-src': isDev ? ["'self'", "'unsafe-inline'"] : ["'self'"],
      'style-src': ["'self'", 'https://fonts.googleapis.com'],
      'style-src-elem': ["'self'", "'unsafe-inline'", 'https://fonts.googleapis.com'],
      'img-src': ["'self'", 'data:', 'https://i.ytimg.com', 'https://yt3.ggpht.com'],
      'font-src': ["'self'", 'https://fonts.gstatic.com'],
      'connect-src': ["'self'", 'http://localhost:7654', 'ws://localhost:7654'],
      'base-uri': ["'self'"],
      'form-action': ["'self'"],
      'frame-ancestors': ["'none'"],
      ...(isDev ? {} : { 'upgrade-insecure-requests': [] }),
    },
    transformPolicy(cspString, meta) {
      if (meta.command === 'build') {
        computedCsp = cspString;
        return null;
      }
      return undefined;
    },
    build: {
      sri: true,
    },
  });
  return {
    plugin,
    getCsp: () => computedCsp,
  };
}
