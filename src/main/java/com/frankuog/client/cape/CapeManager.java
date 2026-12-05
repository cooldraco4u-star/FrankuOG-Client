package com.frankuog.client.cape;

import net.minecraft.util.AssetInfo;
import net.minecraft.util.Identifier;
import java.util.HashMap;
import java.util.Map;

/** The capes that ship with FrankuOG Client, and which one you picked ("" = none). */
public final class CapeManager {
    private CapeManager() {}

    public static final String[][] CAPES = {
            {"flame", "Flame"}, {"ocean", "Ocean"}, {"neon", "Neon"}, {"galaxy", "Galaxy"},
            {"gold", "Gold"}, {"emerald", "Emerald"}, {"sunset", "Sunset"}, {"ice", "Ice"},
            {"shadow", "Shadow"}, {"lava", "Lava"}, {"rainbow", "Rainbow"}, {"franku", "FrankuOG"}
    };

    public static String selected = "";
    private static final Map<String, AssetInfo.TextureAssetInfo> ASSETS = new HashMap<>();

    public static Identifier texture(String id) {
        return Identifier.of("frankuog", "textures/cape/" + id + ".png");
    }

    public static boolean exists(String id) {
        for (String[] c : CAPES) if (c[0].equals(id)) return true;
        return false;
    }

    /** The game-side texture asset for a cape (used for both the cape and the elytra). */
    public static AssetInfo.TextureAssetInfo asset(String id) {
        if (!exists(id)) return null;
        return ASSETS.computeIfAbsent(id, k -> new AssetInfo.TextureAssetInfo(
                Identifier.of("frankuog", "cape/" + k), texture(k)));
    }
}
