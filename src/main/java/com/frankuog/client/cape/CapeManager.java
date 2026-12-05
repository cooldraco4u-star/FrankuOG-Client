package com.frankuog.client.cape;

import net.minecraft.util.Identifier;

/** The capes that ship with FrankuOG Client, and which one you picked ("" = none). */
public final class CapeManager {
    private CapeManager() {}

    public static final String[][] CAPES = {
            {"flame", "Flame"}, {"ocean", "Ocean"}, {"neon", "Neon"}, {"galaxy", "Galaxy"},
            {"gold", "Gold"}, {"emerald", "Emerald"}, {"sunset", "Sunset"}, {"ice", "Ice"},
            {"shadow", "Shadow"}, {"lava", "Lava"}, {"rainbow", "Rainbow"}, {"franku", "FrankuOG"}
    };

    public static String selected = "";

    public static Identifier texture(String id) {
        return Identifier.of("frankuog", "textures/cape/" + id + ".png");
    }

    public static boolean exists(String id) {
        for (String[] c : CAPES) if (c[0].equals(id)) return true;
        return false;
    }
}
