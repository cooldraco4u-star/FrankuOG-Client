package com.frankuog.client.cape;

import net.minecraft.client.MinecraftClient;
import java.util.UUID;

/** Which cape to draw on a player. Cape selection is local: only you see the cape you picked. */
public final class CapeNet {
    private CapeNet() {}

    /** Cape id for this player ("" = leave their normal cape alone). */
    public static String capeFor(UUID id, MinecraftClient mc) {
        if (mc.player != null && id.equals(mc.player.getUuid())) return CapeManager.selected;
        return "";
    }
}
