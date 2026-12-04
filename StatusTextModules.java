package com.frankuog.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import java.util.List;

/** Saturation, shield status, and item-use progress bar. */
public final class StatusTextModules {
    private StatusTextModules() {}

    public static class Saturation extends TextHudModule {
        public Saturation() { super("Saturation Overlay", "Shows your current food saturation."); }
        @Override public int defaultY(int sw, int sh) { return 146; }
        @Override public Item icon() { return Items.COOKED_BEEF; }
        @Override protected List<String> lines(MinecraftClient mc) {
            if (mc.player == null) return List.of();
            return List.of(String.format("Saturation: %.1f", mc.player.getHungerManager().getSaturationLevel()));
        }
    }

    public static class ShieldStatus extends TextHudModule {
        public ShieldStatus() { super("Shield Status", "Shows whether you are blocking with a shield."); }
        @Override public int defaultY(int sw, int sh) { return 158; }
        @Override public Item icon() { return Items.SHIELD; }
        @Override protected List<String> lines(MinecraftClient mc) {
            if (mc.player == null) return List.of();
            boolean has = mc.player.getMainHandStack().isOf(Items.SHIELD) || mc.player.getOffHandStack().isOf(Items.SHIELD);
            if (!has) return List.of();
            return List.of(mc.player.isBlocking() ? "Shield: Blocking" : "Shield: Ready");
        }
    }

    public static class ActionBar extends ScaledHudModule {
        public ActionBar() { super("Action Bar", "Shows item-use progress (bow, food, etc.)."); }
        @Override public int defaultX(int sw, int sh) { return sw / 2 - 40; }
        @Override public int defaultY(int sw, int sh) { return sh - 70; }
        @Override public Item icon() { return Items.BOW; }

        private float progress(MinecraftClient mc) {
            if (mc.player == null || !mc.player.isUsingItem()) return -1f;
            int max = mc.player.getActiveItem().getMaxUseTime(mc.player);
            if (max <= 0) return -1f;
            return Math.min(1f, mc.player.getItemUseTime() / (float) max);
        }
        @Override protected int contentW(MinecraftClient mc) {
            return (progress(mc) >= 0 || mc.currentScreen instanceof com.frankuog.client.gui.HudEditorScreen) ? 74 : 0;
        }
        @Override protected int contentH(MinecraftClient mc) { return contentW(mc) > 0 ? 6 : 0; }
        @Override protected void drawContent(DrawContext ctx, MinecraftClient mc) {
            float p = progress(mc);
            if (p < 0) p = 0.5f;
            ctx.fill(0, 0, 74, 6, 0xFF202020);
            ctx.fill(1, 1, 1 + (int) (72 * p), 5, 0xFFFFA500);
        }
    }
}
