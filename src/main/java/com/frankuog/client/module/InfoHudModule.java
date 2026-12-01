package com.frankuog.client.module;

import com.frankuog.client.setting.BooleanSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import java.util.ArrayList;
import java.util.List;

public class InfoHudModule extends TextHudModule {
    private final BooleanSetting showFps = add(new BooleanSetting("Show FPS", true));
    private final BooleanSetting showCoords = add(new BooleanSetting("Show Coordinates", true));
    private final BooleanSetting showPing = add(new BooleanSetting("Show Ping", true));
    private final BooleanSetting showFacing = add(new BooleanSetting("Show Facing", true));

    public InfoHudModule() { super("Info HUD", "Shows FPS, coordinates, ping and facing."); }

    @Override public int defaultY(int sw, int sh) { return 26; }

    @Override
    protected List<String> lines(MinecraftClient mc) {
        List<String> out = new ArrayList<>();
        if (mc.player == null) return out;
        if (showFps.get()) out.add("FPS: " + mc.getCurrentFps());
        if (showCoords.get()) out.add(String.format("XYZ: %.1f %.1f %.1f",
                mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        if (showPing.get() && mc.getNetworkHandler() != null) {
            PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (e != null) out.add("Ping: " + e.getLatency() + " ms");
        }
        if (showFacing.get()) out.add("Facing: " + mc.player.getHorizontalFacing().asString());
        return out;
    }
}
