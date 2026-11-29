export default {
  async fetch(request, env) {
    const url = new URL(request.url);

    if (url.pathname === "/Freewheel.apk") {
      const asset = await env.ASSETS.fetch(new Request(new URL("/Freewheel.apk", url), request));
      const headers = new Headers(asset.headers);
      headers.set("Content-Disposition", 'attachment; filename="Freewheel.apk"');
      headers.set("Content-Type", "application/vnd.android.package-archive");
      headers.set("Cache-Control", "public, max-age=300");
      return new Response(asset.body, { status: asset.status, headers });
    }

    return env.ASSETS.fetch(request);
  },
};
