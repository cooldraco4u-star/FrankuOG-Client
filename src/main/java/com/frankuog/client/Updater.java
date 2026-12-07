package com.frankuog.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Duration;

/**
 * Checks the project's GitHub releases for a newer version and can download it into the mods folder.
 * The old jar is removed when the game closes, so after an update you only have to restart.
 */
public final class Updater {
    private Updater() {}

    public static final String OWNER = "cooldraco4u-star";
    public static final String REPO = "FrankuOG-Client";

    public enum State { IDLE, CHECKING, UP_TO_DATE, NO_RELEASE, AVAILABLE, DOWNLOADING, READY, ERROR }

    public static volatile State state = State.IDLE;
    public static volatile String latest = "";
    public static volatile String notes = "";
    public static volatile String error = "";
    public static volatile int progress;
    private static volatile String downloadUrl = "";
    private static volatile String assetName = "";

    public static String current() {
        return FabricLoader.getInstance().getModContainer(FrankuOGClient.ID)
                .map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("dev");
    }

    public static boolean updateAvailable() {
        return state == State.AVAILABLE || state == State.DOWNLOADING || state == State.READY;
    }

    private static HttpClient http() {
        return HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(8)).build();
    }

    // ---------- version compare ----------
    private static int[] parse(String v) {
        String s = v.trim().replaceFirst("^[vV]", "");
        int cut = 0;
        while (cut < s.length() && (Character.isDigit(s.charAt(cut)) || s.charAt(cut) == '.')) cut++;
        String[] parts = s.substring(0, cut).split("\\.");
        int[] out = new int[Math.max(3, parts.length)];
        for (int i = 0; i < parts.length; i++) {
            try { out[i] = Integer.parseInt(parts[i]); } catch (NumberFormatException ignored) { }
        }
        return out;
    }

    private static boolean newer(String a, String b) {
        int[] x = parse(a), y = parse(b);
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int p = i < x.length ? x[i] : 0, q = i < y.length ? y[i] : 0;
            if (p != q) return p > q;
        }
        return false;
    }

    // ---------- check ----------
    public static void check() {
        if (state == State.CHECKING || state == State.DOWNLOADING) return;
        state = State.CHECKING;
        error = "";
        HttpRequest req = HttpRequest.newBuilder(URI.create("https://api.github.com/repos/" + OWNER + "/" + REPO + "/releases/latest"))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "FrankuOG-Client").GET().build();
        http().sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenAccept(r -> {
            try {
                if (r.statusCode() == 404) { state = State.NO_RELEASE; return; }
                if (r.statusCode() / 100 != 2) { fail("GitHub answered " + r.statusCode()); return; }
                JsonObject o = JsonParser.parseString(r.body()).getAsJsonObject();
                String tag = o.get("tag_name").getAsString();
                String body = o.has("body") && !o.get("body").isJsonNull() ? o.get("body").getAsString() : "";
                String url = "", name = "";
                JsonArray assets = o.has("assets") ? o.getAsJsonArray("assets") : new JsonArray();
                for (JsonElement e : assets) {
                    JsonObject a = e.getAsJsonObject();
                    String n = a.get("name").getAsString();
                    if (n.endsWith(".jar") && !n.endsWith("-sources.jar") && !n.endsWith("-dev.jar")) {
                        url = a.get("browser_download_url").getAsString();
                        name = n;
                        break;
                    }
                }
                latest = tag.replaceFirst("^[vV]", "");
                notes = body;
                downloadUrl = url;
                assetName = name;
                state = (!url.isEmpty() && newer(tag, current())) ? State.AVAILABLE : State.UP_TO_DATE;
            } catch (Exception e) {
                fail("Could not read the update info");
            }
        }).exceptionally(e -> { fail("No internet connection"); return null; });
    }

    private static void fail(String msg) { error = msg; state = State.ERROR; }

    // ---------- download ----------
    public static void download() {
        if (state != State.AVAILABLE && state != State.ERROR) return;
        if (downloadUrl.isEmpty()) return;
        state = State.DOWNLOADING;
        progress = 0;
        error = "";
        Thread t = new Thread(() -> {
            try {
                Path mods = FabricLoader.getInstance().getGameDir().resolve("mods");
                Files.createDirectories(mods);
                Path part = mods.resolve(assetName + ".part");
                Path dest = mods.resolve(assetName);
                HttpRequest req = HttpRequest.newBuilder(URI.create(downloadUrl)).timeout(Duration.ofMinutes(5))
                        .header("User-Agent", "FrankuOG-Client").GET().build();
                HttpResponse<InputStream> r = http().send(req, HttpResponse.BodyHandlers.ofInputStream());
                if (r.statusCode() / 100 != 2) { fail("Download failed (" + r.statusCode() + ")"); return; }
                long total = r.headers().firstValueAsLong("Content-Length").orElse(-1);
                try (InputStream in = r.body();
                     OutputStream out = Files.newOutputStream(part, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                    byte[] buf = new byte[16384];
                    long done = 0;
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        out.write(buf, 0, n);
                        done += n;
                        if (total > 0) progress = (int) (done * 100 / total);
                    }
                }
                Files.move(part, dest, StandardCopyOption.REPLACE_EXISTING);
                Path old = ownJar();
                if (old != null && !old.toAbsolutePath().equals(dest.toAbsolutePath())) removeOnExit(old);
                progress = 100;
                state = State.READY;
            } catch (Exception e) {
                FrankuOGClient.LOGGER.warn("Update download failed", e);
                fail("Download failed");
            }
        }, "FrankuOG-Updater");
        t.setDaemon(true);
        t.start();
    }

    /** The jar this mod is running from, or null when running from a dev folder. */
    private static Path ownJar() {
        return FabricLoader.getInstance().getModContainer(FrankuOGClient.ID)
                .flatMap(c -> c.getOrigin().getPaths().stream().findFirst())
                .filter(p -> p.toString().endsWith(".jar")).orElse(null);
    }

    /** Deletes the old jar after the game has closed (a running jar cannot be deleted on Windows). */
    private static void removeOnExit(Path old) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                String p = old.toAbsolutePath().toString();
                if (System.getProperty("os.name", "").toLowerCase().contains("win")) {
                    new ProcessBuilder("cmd", "/c", "ping 127.0.0.1 -n 4 > nul & del /f /q \"" + p + "\"").start();
                } else {
                    new ProcessBuilder("sh", "-c", "sleep 3; rm -f '" + p + "'").start();
                }
            } catch (Exception ignored) { }
        }));
    }
}
