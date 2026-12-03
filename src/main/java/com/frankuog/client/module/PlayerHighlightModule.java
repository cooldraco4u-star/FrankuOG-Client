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
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Draws a box around players you can actually see (nothing is shown through walls). */
public class PlayerHighlightModule extends Module {
    private final ColorSetting color = add(new ColorSetting("Color", 0xFFFFA500));
    private final NumberSetting maxDistance = add(new NumberSetting("Max Distance", 64, 8, 128, 4));
    private final BooleanSetting filled = add(new BooleanSetting("Filled", false));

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
            Vec3d lerp = p.getLerpedPos(tp);
            if (w.camPos.distanceTo(lerp) > maxDistance.get()) continue;
            Vec3d cur = new Vec3d(p.getX(), p.getY(), p.getZ());
            Box box = p.getBoundingBox().offset(lerp.subtract(cur));
            boolean vis = w.visible(mc, lerp.add(0, p.getHeight() * 0.9, 0))
                    || w.visible(mc, lerp.add(0, p.getHeight() * 0.4, 0));
            if (!vis) continue;
            float[] r = w.projectBox(box);
            if (r == null) continue;
            int c = color.get();
            if (filled.get()) ctx.fill((int) r[0], (int) r[1], (int) r[2], (int) r[3], (c & 0x00FFFFFF) | 0x30000000);
            Draw.outline(ctx, (int) r[0], (int) r[1], (int) r[2], (int) r[3], c);
        }
    }
}
