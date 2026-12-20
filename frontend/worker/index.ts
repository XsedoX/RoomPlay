export interface Env {
  BACKEND_ORIGIN: string;
}

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    const incomingUrl = new URL(request.url);
    const targetUrl = new URL(incomingUrl.pathname + incomingUrl.search, env.BACKEND_ORIGIN);

    // Forward HTTP call or 101 WebSocket upgrade straight to Cloud Run
    const upstreamRequest = new Request(targetUrl.toString(), {
      method: request.method,
      headers: request.headers,
      body: request.body,
      redirect: 'manual', // Return OIDC 302 redirects & Set-Cookie straight to browser
    });

    const response = await fetch(upstreamRequest);

    // Keep post-login redirects on *.workers.dev instead of leaking *.a.run.app
    const location = response.headers.get('Location');
    if (location && location.startsWith(env.BACKEND_ORIGIN)) {
      const headers = new Headers(response.headers);
      headers.set('Location', location.replace(env.BACKEND_ORIGIN, incomingUrl.origin));
      return new Response(response.body, {
        status: response.status,
        statusText: response.statusText,
        headers,
      });
    }

    return response;
  },
};
