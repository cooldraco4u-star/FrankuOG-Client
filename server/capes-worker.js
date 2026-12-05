// FrankuOG Client cape server (Cloudflare Worker + KV namespace bound as CAPES)
const CAPES = ["", "flame", "ocean", "neon", "galaxy", "gold", "emerald", "sunset", "ice", "shadow", "lava", "rainbow", "franku"];
const UUID = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;
const cors = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Methods": "GET,PUT,OPTIONS",
  "Access-Control-Allow-Headers": "Content-Type",
};
const json = (obj, status = 200) =>
  new Response(JSON.stringify(obj), { status, headers: { "Content-Type": "application/json", ...cors } });

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (request.method === "OPTIONS") return new Response(null, { headers: cors });

    // PUT /cape   {uuid, cape, secret}  -> remember this player's cape
    if (url.pathname === "/cape" && request.method === "PUT") {
      let body;
      try { body = await request.json(); } catch { return json({ error: "bad json" }, 400); }
      const { uuid, cape, secret } = body || {};
      if (!UUID.test(uuid || "") || !CAPES.includes(cape ?? "") || typeof secret !== "string" || secret.length < 16 || secret.length > 128) {
        return json({ error: "bad request" }, 400);
      }
      const key = "u:" + uuid.toLowerCase();
      const old = await env.CAPES.get(key, "json");
      if (old && old.secret !== secret) return json({ error: "forbidden" }, 403);   // someone else already owns this id
      await env.CAPES.put(key, JSON.stringify({ cape, secret }));
      return json({ ok: true });
    }

    // GET /capes?uuids=a,b,c  -> { uuid: cape } for players that have one
    if (url.pathname === "/capes" && request.method === "GET") {
      const ids = (url.searchParams.get("uuids") || "").split(",").map(s => s.trim()).filter(s => UUID.test(s)).slice(0, 40);
      const out = {};
      await Promise.all(ids.map(async id => {
        const v = await env.CAPES.get("u:" + id.toLowerCase(), "json");
        if (v && v.cape) out[id] = v.cape;
      }));
      return json(out);
    }

    return new Response("FrankuOG cape server is running.", { headers: cors });
  },
};
