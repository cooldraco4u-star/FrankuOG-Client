package com.frankuog.client.module;

import com.frankuog.client.setting.BooleanSetting;
import com.frankuog.client.setting.ColorSetting;
import com.frankuog.client.util.Draw;
import com.frankuog.client.util.WorldToScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Highlights the entity under your crosshair. */
public class TargetEspModule extends Module {
    private final ColorSetting color = add(new ColorSetting("Color", 0xFFFF5555));
    private final BooleanSetting showHealth = add(new BooleanSetting("Show Name & Health", true));

    public TargetEspModule() { super("TargetESP", "Highlights the entity you are aiming at."); }
    @Override public Item icon() { return Items.SPECTRAL_ARROW; }
    @Override public Category category() { return Category.VISUAL; }

    @Override
    public void onOverlay(DrawContext ctx, MinecraftClient mc, float tp) {
        HitResult hit = mc.crosshairTarget;
        if (!(hit instanceof EntityHitResult ehr)) return;
        Entity e = ehr.getEntity();
        WorldToScreen w = WorldToScreen.create(mc, ctx, tp);
        if (w == null || e == w.camEntity) return;

        Vec3d lerp = e.getLerpedPos(tp);
        Vec3d cur = new Vec3d(e.getX(), e.getY(), e.getZ());
        Box box = e.getBoundingBox().offset(lerp.subtract(cur));
        float[] r = w.projectBox(box);
        if (r == null) return;
        Draw.outline(ctx, (int) r[0], (int) r[1], (int) r[2], (int) r[3], color.get());
        if (showHealth.get()) {
            String t = e.getName().getString();
            if (e instanceof LivingEntity le) t += String.format("  %.1f/%.1f", le.getHealth(), le.getMaxHealth());
            Draw.label(ctx, mc, t, (int) ((r[0] + r[2]) / 2), (int) r[1] - 12, color.get());
        }
    }
}
