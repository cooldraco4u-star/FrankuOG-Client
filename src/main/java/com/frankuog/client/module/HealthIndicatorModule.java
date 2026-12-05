package com.frankuog.client.module;

import com.frankuog.client.setting.BooleanSetting;
import com.frankuog.client.setting.ModeSetting;
import com.frankuog.client.setting.NumberSetting;
import com.frankuog.client.util.WorldToScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;

/** Health above players and mobs: only the one you aim at, or everything nearby that you can see. */
public class HealthIndicatorModule extends Module {
    private final ModeSetting mode = add(new ModeSetting("Show For", "Crosshair Target", "Crosshair Target", "Nearby Entities"));
    private final BooleanSetting players = add(new BooleanSetting("Players", true));
    private final BooleanSetting mobs = add(new BooleanSetting("Mobs & Animals", true));
    private final BooleanSetting showMax = add(new BooleanSetting("Show Max Health", false));
    private final BooleanSetting hearts = add(new BooleanSetting("Heart Icon", true));
    private final BooleanSetting hideWalls = add(new BooleanSetting("Hide Behind Walls", true));
    private final NumberSetting maxDistance = add(new NumberSetting("Max Distance", 24, 4, 64, 2));

    private static final Identifier HEART = Identifier.ofVanilla("hud/heart/full");

    public HealthIndicatorModule() { super("Health Indicator", "Shows health above players and mobs."); }
    @Override public Item icon() { return Items.GOLDEN_APPLE; }
    @Override public Category category() { return Category.VISUAL; }

    @Override
    public void onOverlay(DrawContext ctx, MinecraftClient mc, float tp) {
        if (mc.world == null) return;
        WorldToScreen w = WorldToScreen.create(mc, ctx, tp);
        if (w == null) return;

        if (mode.is("Crosshair Target")) {
            if (mc.crosshairTarget instanceof EntityHitResult ehr && ehr.getType() == HitResult.Type.ENTITY) {
                draw(ctx, mc, w, ehr.getEntity(), tp);
            }
        } else {
            for (Entity e : mc.world.getEntities()) draw(ctx, mc, w, e, tp);
        }
    }

    private void draw(DrawContext ctx, MinecraftClient mc, WorldToScreen w, Entity e, float tp) {
        if (!(e instanceof LivingEntity le) || e == w.camEntity || !e.isAlive()) return;
        boolean isPlayer = e instanceof PlayerEntity;
        if (isPlayer ? !players.get() : !mobs.get()) return;

        Vec3d base = e.getLerpedPos(tp);
        if (w.camPos.distanceTo(base) > maxDistance.get()) return;
        double h = e.getHeight();
        if (hideWalls.get() && !(w.visible(mc, base.add(0, h * 0.9, 0)) || w.visible(mc, base.add(0, h * 0.4, 0)))) return;

        float[] s = w.project(base.add(0, h + 0.3, 0));
        if (s == null) return;

        float hp = le.getHealth(), max = le.getMaxHealth();
        float abs = le.getAbsorptionAmount();
        double ratio = max <= 0 ? 0 : hp / max;
        int color = ratio > 0.66 ? 0xFF55FF55 : (ratio > 0.33 ? 0xFFFFFF55 : 0xFFFF5555);

        String t = String.format("%.1f", hp) + (showMax.get() ? String.format("/%.0f", max) : "")
                + (abs > 0 ? String.format(" +%.0f", abs) : "");
        int tw = mc.textRenderer.getWidth(t);
        int iw = hearts.get() ? 11 : 0;
        int total = iw + tw;
        int x = (int) s[0] - total / 2, y = (int) s[1] - 10;

        ctx.fill(x - 3, y - 2, x + total + 3, y + 10, 0x90000000);
        if (hearts.get()) ctx.drawGuiTexture(RenderPipelines.GUI_TEXTURED, HEART, x, y, 9, 9);
        ctx.drawTextWithShadow(mc.textRenderer, t, x + iw, y + 1, color);
    }
}
