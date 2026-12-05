package com.frankuog.client.module;

import com.frankuog.client.setting.BooleanSetting;
import com.frankuog.client.setting.ColorSetting;
import com.frankuog.client.setting.NumberSetting;
import com.frankuog.client.util.Draw;
import com.frankuog.client.util.WorldToScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;

/** Draws a box that fits tightly around players you can actually see (nothing is shown through walls). */
public class PlayerHighlightModule extends Module {
    private final ColorSetting color = add(new ColorSetting("Color", 0xFFFFA500));
    private final NumberSetting maxDistance = add(new NumberSetting("Max Distance", 64, 8, 128, 4));
    private final BooleanSetting corners = add(new BooleanSetting("Corner Style", true));
    private final BooleanSetting filled = add(new BooleanSetting("Filled", false));
    private final BooleanSetting showName = add(new BooleanSetting("Show Name", false));

    public PlayerHighlightModule() { super("Player Highlight", "Highlights visible players."); }
    @Override public Item icon() { return Items.GLOWSTONE_DUST; }
    @Override public Category category() { return Category.VISUAL; }

    @Override
    public void onOverlay(DrawContext ctx, MinecraftClient mc, float tp) {
        if (mc.world == null) return;
        WorldToScreen w = WorldToScreen.create(mc, ctx, tp);
        if (w == null) return;
        for (AbstractClientPlayerEntity p : mc.world.getPlayers()) {
            if (p == w.camEntity) continue;
            Vec3d feetPos = p.getLerpedPos(tp);
            if (w.camPos.distanceTo(feetPos) > maxDistance.get()) continue;
            double h = p.getHeight();
            if (!(w.visible(mc, feetPos.add(0, h * 0.9, 0)) || w.visible(mc, feetPos.add(0, h * 0.4, 0)))) continue;

            float[] feet = w.project(feetPos);
            float[] head = w.project(feetPos.add(0, h + 0.1, 0));
            if (feet == null || head == null) continue;
            float boxH = feet[1] - head[1];
            if (boxH < 3) continue;
            float boxW = boxH * 0.45f;
            float cx = (feet[0] + head[0]) / 2f;
            int x1 = (int) (cx - boxW / 2), x2 = (int) (cx + boxW / 2), y1 = (int) head[1], y2 = (int) feet[1];
            int c = color.get();

            if (filled.get()) ctx.fill(x1, y1, x2, y2, (c & 0x00FFFFFF) | 0x30000000);
            if (corners.get()) {
                int len = Math.max(3, Math.min(x2 - x1, y2 - y1) / 4);
                ctx.fill(x1, y1, x1 + len, y1 + 1, c); ctx.fill(x1, y1, x1 + 1, y1 + len, c);
                ctx.fill(x2 - len, y1, x2, y1 + 1, c); ctx.fill(x2 - 1, y1, x2, y1 + len, c);
                ctx.fill(x1, y2 - 1, x1 + len, y2, c); ctx.fill(x1, y2 - len, x1 + 1, y2, c);
                ctx.fill(x2 - len, y2 - 1, x2, y2, c); ctx.fill(x2 - 1, y2 - len, x2, y2, c);
            } else {
                Draw.outline(ctx, x1, y1, x2, y2, c);
            }
            if (showName.get()) Draw.label(ctx, mc, p.getName().getString(), (int) cx, y1 - 12, c);
        }
    }
}
