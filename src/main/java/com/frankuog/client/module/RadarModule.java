package com.frankuog.client.module;

import com.frankuog.client.setting.BooleanSetting;
import com.frankuog.client.setting.ColorSetting;
import com.frankuog.client.setting.NumberSetting;
import com.frankuog.client.util.Draw;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

/** Round radar: you are in the middle. Arrows point the way each entity is facing. */
public class RadarModule extends ScaledHudModule {
    private final NumberSetting radius = add(new NumberSetting("Radius", 50, 20, 150, 5));
    private final NumberSetting arrowSize = add(new NumberSetting("Arrow Size", 6, 3, 14, 1));
    private final NumberSetting range = add(new NumberSetting("Range", 64, 16, 128, 4));
    private final BooleanSetting rotate = add(new BooleanSetting("Rotate With View", true));
    private final BooleanSetting rings = add(new BooleanSetting("Distance Rings", true));
    private final BooleanSetting showPlayers = add(new BooleanSetting("Show Players", true));
    private final BooleanSetting showHostile = add(new BooleanSetting("Show Hostile Mobs", false));
    private final BooleanSetting showPassive = add(new BooleanSetting("Show Animals", false));
    private final BooleanSetting names = add(new BooleanSetting("Show Names", false));
    private final ColorSetting playerColor = add(new ColorSetting("Player Color", 0xFFFF5555));
    private final ColorSetting hostileColor = add(new ColorSetting("Hostile Color", 0xFFFFA500));
    private final ColorSetting passiveColor = add(new ColorSetting("Animal Color", 0xFF55FF55));

    public RadarModule() { super("Radar", "Round radar of nearby players and mobs."); }

    @Override public int defaultX(int sw, int sh) { return sw - 120; }
    @Override public int defaultY(int sw, int sh) { return 4; }
    @Override public Item icon() { return Items.RECOVERY_COMPASS; }
    @Override protected int contentW(MinecraftClient mc) { return radius.intValue() * 2 + 1; }
    @Override protected int contentH(MinecraftClient mc) { return radius.intValue() * 2 + 1; }

    private static void ring(DrawContext ctx, int cx, int cy, int r, int color) {
        int steps = Math.max(40, r * 4);
        for (int i = 0; i < steps; i++) {
            double a = i * Math.PI * 2 / steps;
            int x = (int) Math.round(cx + Math.cos(a) * r), y = (int) Math.round(cy + Math.sin(a) * r);
            ctx.fill(x, y, x + 1, y + 1, color);
        }
    }

    @Override
    protected void drawContent(DrawContext ctx, MinecraftClient mc) {
        int r = radius.intValue(), c = r;
        // round background
        for (int dy = -r; dy <= r; dy++) {
            int dx = (int) Math.sqrt((double) r * r - (double) dy * dy);
            ctx.fill(c - dx, c + dy, c + dx + 1, c + dy + 1, 0xA0101018);
        }
        ring(ctx, c, c, r, 0xFFE8890C);
        if (rings.get()) { ring(ctx, c, c, r / 2, 0x55FFFFFF); }
        ctx.fill(c, 2, c + 1, 2 * r - 1, 0x33FFFFFF);
        ctx.fill(2, c, 2 * r - 1, c + 1, 0x33FFFFFF);
        ctx.fill(c - 1, c - 1, c + 2, c + 2, 0xFF55FF55);   // you

        if (mc.player == null || mc.world == null) return;
        double yaw = Math.toRadians(mc.player.getYaw());
        boolean rot = rotate.get();

        // north marker
        double nx = 0, ny = -1;
        if (rot) { nx = Math.sin(yaw); ny = Math.cos(yaw); }
        ctx.drawTextWithShadow(mc.textRenderer, "N", (int) (c + nx * (r - 8)) - 2, (int) (c + ny * (r - 8)) - 4, 0xFFFFA500);

        int s = arrowSize.intValue();
        for (Entity e : mc.world.getEntities()) {
            if (e == mc.player || !(e instanceof LivingEntity) || !e.isAlive()) continue;
            int color;
            if (e instanceof PlayerEntity) { if (!showPlayers.get()) continue; color = playerColor.get(); }
            else if (e instanceof HostileEntity) { if (!showHostile.get()) continue; color = hostileColor.get(); }
            else if (e instanceof PassiveEntity) { if (!showPassive.get()) continue; color = passiveColor.get(); }
            else continue;

            double dx = e.getX() - mc.player.getX(), dz = e.getZ() - mc.player.getZ();
            double px, py;
            if (rot) {
                double fwd = dx * -Math.sin(yaw) + dz * Math.cos(yaw);
                double side = dx * -Math.cos(yaw) + dz * -Math.sin(yaw);
                px = side; py = -fwd;
            } else { px = dx; py = dz; }
            px = px / range.get() * r; py = py / range.get() * r;
            double dist = Math.hypot(px, py);
            if (dist > r - s) continue;

            // facing direction of the entity, in radar space
            double ey = Math.toRadians(e.getYaw());
            double fx = -Math.sin(ey), fz = Math.cos(ey), ax, ay;
            if (rot) {
                ax = fx * -Math.cos(yaw) + fz * -Math.sin(yaw);
                ay = -(fx * -Math.sin(yaw) + fz * Math.cos(yaw));
            } else { ax = fx; ay = fz; }
            double len = Math.hypot(ax, ay);
            if (len < 1e-6) { ax = 0; ay = -1; len = 1; }
            ax /= len; ay /= len;
            double qx = -ay, qy = ax;               // perpendicular
            double cx = c + px, cy = c + py;
            float[][] tri = {
                    {(float) (cx + ax * s), (float) (cy + ay * s)},
                    {(float) (cx - ax * s * 0.6 + qx * s * 0.6), (float) (cy - ay * s * 0.6 + qy * s * 0.6)},
                    {(float) (cx - ax * s * 0.2), (float) (cy - ay * s * 0.2)},
                    {(float) (cx - ax * s * 0.6 - qx * s * 0.6), (float) (cy - ay * s * 0.6 - qy * s * 0.6)}
            };
            Draw.fillQuad(ctx, tri, 0xFF000000 | (color & 0xFFFFFF));
            if (names.get() && e instanceof PlayerEntity) {
                String n = e.getName().getString();
                ctx.drawTextWithShadow(mc.textRenderer, n, (int) cx - mc.textRenderer.getWidth(n) / 2, (int) cy + s + 1, color);
            }
        }
    }
}
