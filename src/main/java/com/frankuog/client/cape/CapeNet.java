package com.frankuog.client.cape;

import com.frankuog.client.Config;
import com.frankuog.client.FrankuOGClient;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tells a small cape server which cape you picked, and asks it which cape the players around you picked,
 * so every FrankuOG Client user sees everyone else's cape. Does nothing until a server address is set.
 */
public final class CapeNet {
    private CapeNet() {}

    /** Put your Cloudflare Worker address here (or in the config file) once it is deployed. */
    public static final String DEFAULT_SERVER = "";
    public static String serverOverride = "";
    public static String secret = (UUID.randomUUID().toString() + UUID.randomUUID()).replace("-", "");
    public static boolean secretLoaded;

    private static final Map<UUID, String> REMOTE = new ConcurrentHashMap<>();
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private static String lastPublished;
    private static long lastPublishAt, lastFetchAt;
    private static Object lastWorld;
    private static boolean savedAfterPublish;

    public static String server() {
        String s = serverOverride == null || serverOverride.isBlank() ? DEFAULT_SERVER : serverOverride;
        s = s.trim();
        while (s.endsWith("/")) s = s.substring(0, s.length() - 1);
        return s;
    }

    /** Which cape id to draw on this player ("" = leave their normal cape alone). */
    public static String capeFor(UUID id, MinecraftClient mc) {
        if (mc.player != null && id.equals(mc.player.getUuid())) return CapeManager.selected;
        return REMOTE.getOrDefault(id, "");
    }

    public static void tick(MinecraftClient mc) {
        String base = server();
        if (base.isEmpty() || mc.player == null || mc.world == null) return;
        long now = System.currentTimeMillis();

        if (mc.world != lastWorld) {
            lastWorld = mc.world;
            lastFetchAt = 0;
            lastPublished = null;
            REMOTE.clear();
        }

        if (!CapeManager.selected.equals(lastPublished) || now - lastPublishAt > 300_000) {
            lastPublished = CapeManager.selected;
            lastPublishAt = now;
            JsonObject body = new JsonObject();
            body.addProperty("uuid", mc.player.getUuid().toString());
            body.addProperty("cape", CapeManager.selected);
            body.addProperty("secret", secret);
            try {
                HttpRequest req = HttpRequest.newBuilder(URI.create(base + "/cape"))
                        .timeout(Duration.ofSeconds(6)).header("Content-Type", "application/json")
                        .PUT(HttpRequest.BodyPublishers.ofString(body.toString())).build();
                HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenAccept(r -> {
                    if (r.statusCode() == 403) FrankuOGClient.LOGGER.warn("Cape server refused our key (name already claimed?)");
                    else if (r.statusCode() / 100 == 2 && !savedAfterPublish) {
                        savedAfterPublish = true;
                        mc.execute(() -> Config.save(FrankuOGClient.MODULES));   // keep the key we registered
                    }
                }).exceptionally(e -> null);
            } catch (Exception ignored) { }
        }

        if (now - lastFetchAt > 45_000) {
            lastFetchAt = now;
            List<String> ids = new ArrayList<>();
            for (AbstractClientPlayerEntity p : mc.world.getPlayers()) {
                if (p == mc.player || ids.size() >= 40) continue;
                ids.add(p.getUuid().toString());
            }
            if (ids.isEmpty()) return;
            try {
                HttpRequest req = HttpRequest.newBuilder(URI.create(base + "/capes?uuids=" + String.join(",", ids)))
                        .timeout(Duration.ofSeconds(6)).GET().build();
                HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenAccept(r -> {
                    if (r.statusCode() / 100 != 2) return;
                    try {
                        JsonObject o = JsonParser.parseString(r.body()).getAsJsonObject();
                        for (String id : ids) {
                            String c = o.has(id) ? o.get(id).getAsString() : "";
                            UUID u = UUID.fromString(id);
                            if (CapeManager.exists(c)) REMOTE.put(u, c); else REMOTE.remove(u);
                        }
                    } catch (Exception ignored) { }
                }).exceptionally(e -> null);
            } catch (Exception ignored) { }
        }
    }
}
