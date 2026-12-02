export default {
  async fetch(request, env) {
    const url = new URL(request.url);

    if (url.pathname === "/PeloBreak.apk") {
      const asset = await env.ASSETS.fetch(new Request(new URL("/PeloBreak.apk", url), request));
      const headers = new Headers(asset.headers);
      headers.set("Content-Disposition", 'attachment; filename="PeloBreak.apk"');
      headers.set("Content-Type", "application/vnd.android.package-archive");
      // The APK is replaced in place on each build; never let an edge copy go stale.
      headers.set("Cache-Control", "no-store");
      return new Response(asset.body, { status: asset.status, headers });
    }

    return env.ASSETS.fetch(request);
  },
};
