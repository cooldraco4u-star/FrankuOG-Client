package com.frankuog.client.cape;

import com.frankuog.client.FrankuOGClient;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

/** Capes you draw yourself. Each one is a 64x32 PNG in  .minecraft/config/frankuog-capes/ . */
public final class CustomCapes {
    private CustomCapes() {}

    private static final Map<String, Identifier> TEX = new LinkedHashMap<>();
    private static boolean loaded;

    public static Path dir() {
        return FabricLoader.getInstance().getConfigDir().resolve("frankuog-capes");
    }

    public static boolean isCustom(String id) { return id != null && id.startsWith("custom_"); }

    public static String displayName(String id) { return isCustom(id) ? id.substring(7) : id; }

    public static String idFor(String name) {
        String s = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", "_");
        if (s.isEmpty()) s = "cape";
        if (s.length() > 20) s = s.substring(0, 20);
        return "custom_" + s;
    }

    public static boolean fileExists(String id) {
        return isCustom(id) && Files.exists(dir().resolve(id + ".png"));
    }

    /** Loads every saved cape into the game (call from the render thread). */
    public static void ensureLoaded() {
        if (loaded) return;
        loaded = true;
        try {
            Files.createDirectories(dir());
            try (Stream<Path> files = Files.list(dir())) {
                for (Path p : (Iterable<Path>) files::iterator) {
                    String n = p.getFileName().toString();
                    if (!n.endsWith(".png")) continue;
                    String id = n.substring(0, n.length() - 4);
                    if (!isCustom(id)) continue;
                    try (InputStream in = Files.newInputStream(p)) {
                        register(id, NativeImage.read(in));
                    } catch (Exception e) {
                        FrankuOGClient.LOGGER.warn("Could not load cape {}", n, e);
                    }
                }
            }
        } catch (IOException e) {
            FrankuOGClient.LOGGER.warn("Could not read custom capes", e);
        }
    }

    public static List<String> ids() {
        ensureLoaded();
        return new ArrayList<>(TEX.keySet());
    }

    public static Identifier texture(String id) {
        ensureLoaded();
        return TEX.get(id);
    }

    private static void register(String id, NativeImage img) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Identifier ident = Identifier.of("frankuog", "dynamic/capes/" + id);
        if (TEX.containsKey(id)) mc.getTextureManager().destroyTexture(ident);
        NativeImageBackedTexture tex = new NativeImageBackedTexture(() -> "frankuog cape " + id, img);
        mc.getTextureManager().registerTexture(ident, tex);
        TEX.put(id, ident);
    }

    /** Writes the PNG and makes the cape available in the game. */
    public static void save(String id, NativeImage img) throws IOException {
        ensureLoaded();
        Files.createDirectories(dir());
        img.writeTo(dir().resolve(id + ".png"));
        register(id, img);
    }

    public static void delete(String id) {
        try { Files.deleteIfExists(dir().resolve(id + ".png")); } catch (IOException ignored) { }
        Identifier ident = TEX.remove(id);
        if (ident != null) MinecraftClient.getInstance().getTextureManager().destroyTexture(ident);
        if (id.equals(CapeManager.selected)) CapeManager.selected = "";
    }

    /** The 10x16 back panel of a saved cape as ARGB values (for the editor), or null. */
    public static int[] readPanel(String id) {
        try (InputStream in = Files.newInputStream(dir().resolve(id + ".png")); NativeImage img = NativeImage.read(in)) {
            int[] out = new int[10 * 16];
            for (int y = 0; y < 16; y++) for (int x = 0; x < 10; x++) out[y * 10 + x] = img.getColorArgb(1 + x, 1 + y);
            return out;
        } catch (Exception e) {
            return null;
        }
    }
}
