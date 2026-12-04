package com.frankuog.client.module;

import com.frankuog.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

/** Top-down radar of nearby players that are already loaded around you. You are at the center, up = forward. */
public class RadarModule extends ScaledHudModule {
    private final NumberSetting radius = add(new NumberSetting("Radius", 50, 20, 150, 5));
    private final NumberSetting dotSize = add(new NumberSetting("Arrow Size", 4, 2, 10, 1));
    private final NumberSetting range = add(new NumberSetting("Range", 64, 16, 128, 4));

    public RadarModule() { super("Radar", "Shows nearby players around you."); }

    @Override public int defaultX(int sw, int sh) { return sw - 120; }
    @Override public int defaultY(int sw, int sh) { return 4; }
    @Override public Item icon() { return Items.RECOVERY_COMPASS; }
    @Override protected int contentW(MinecraftClient mc) { return radius.intValue() * 2; }
    @Override protected int contentH(MinecraftClient mc) { return radius.intValue() * 2; }

    @Override
    protected void drawContent(DrawContext ctx, MinecraftClient mc) {
        int r = radius.intValue();
        // ring
        for (int i = 0; i < 90; i++) {
            double a = i * Math.PI * 2 / 90;
            int x = (int) (r + Math.cos(a) * (r - 1)), y = (int) (r + Math.sin(a) * (r - 1));
            ctx.fill(x, y, x + 1, y + 1, 0xFF555555);
        }
        ctx.fill(r - 1, r - 1, r + 2, r + 2, 0xFF55FF55);   // you
        if (mc.player == null || mc.world == null) return;

        double yaw = Math.toRadians(mc.player.getYaw());
        double fx = -Math.sin(yaw), fz = Math.cos(yaw);
        double rx = -Math.cos(yaw), rz = -Math.sin(yaw);
        int ds = dotSize.intValue();
        for (AbstractClientPlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player) continue;
            double dx = p.getX() - mc.player.getX(), dz = p.getZ() - mc.player.getZ();
            double fwd = dx * fx + dz * fz, side = dx * rx + dz * rz;
            double px = side / range.get() * r, py = -fwd / range.get() * r;
            if (Math.hypot(px, py) > r - ds) continue;
            int x = (int) (r + px), y = (int) (r + py);
            ctx.fill(x - ds / 2, y - ds / 2, x + ds / 2 + 1, y + ds / 2 + 1, 0xFFFF5555);
        }
    }
}
