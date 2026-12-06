package com.frankuog.client.cape;

import net.minecraft.util.AssetInfo;
import net.minecraft.util.Identifier;
import java.util.HashMap;
import java.util.Map;

/** The capes that ship with FrankuOG Client plus your own, and which one you picked ("" = none). */
public final class CapeManager {
    private CapeManager() {}

    public static final String[][] CAPES = {
            {"flame", "Flame"}, {"ocean", "Ocean"}, {"neon", "Neon"}, {"galaxy", "Galaxy"},
            {"gold", "Gold"}, {"emerald", "Emerald"}, {"sunset", "Sunset"}, {"ice", "Ice"},
            {"shadow", "Shadow"}, {"lava", "Lava"}, {"rainbow", "Rainbow"}, {"franku", "FrankuOG"}
    };

    public static String selected = "";
    private static final Map<String, AssetInfo.TextureAssetInfo> ASSETS = new HashMap<>();

    public static boolean builtIn(String id) {
        for (String[] c : CAPES) if (c[0].equals(id)) return true;
        return false;
    }

    public static boolean exists(String id) {
        return builtIn(id) || CustomCapes.fileExists(id);
    }

    public static String name(String id) {
        for (String[] c : CAPES) if (c[0].equals(id)) return c[1];
        return CustomCapes.displayName(id);
    }

    /** Texture used for previews in menus (null for a custom cape that is not loaded). */
    public static Identifier texture(String id) {
        if (CustomCapes.isCustom(id)) return CustomCapes.texture(id);
        return Identifier.of("frankuog", "textures/cape/" + id + ".png");
    }

    /** The game-side texture asset for a cape (used for both the cape and the elytra). */
    public static AssetInfo.TextureAssetInfo asset(String id) {
        if (!exists(id)) return null;
        Identifier tex = texture(id);
        if (tex == null) return null;
        return ASSETS.computeIfAbsent(id, k -> new AssetInfo.TextureAssetInfo(Identifier.of("frankuog", "cape/" + k), tex));
    }
}
