package com.frankuog.client.module;

import com.frankuog.client.setting.ColorSetting;
import com.frankuog.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

public final class ScreenModules {
    private ScreenModules() {}

    /** Color tint over the whole screen. */
    public static class Ambience extends Module {
        private final ColorSetting color = add(new ColorSetting("Color", 0xFFFFA500));
        private final NumberSetting strength = add(new NumberSetting("Strength", 15, 0, 60, 1));
        public Ambience() { super("Ambience", "Accent color tint over the screen."); }
        @Override public Item icon() { return Items.LANTERN; }
        @Override public Category category() { return Category.VISUAL; }
        @Override public void onOverlay(DrawContext ctx, MinecraftClient mc, float tp) {
            int a = (int) (strength.get() * 2.0);
            if (a <= 0) return;
            ctx.fill(0, 0, ctx.getScaledWindowWidth(), ctx.getScaledWindowHeight(), (a << 24) | (color.get() & 0x00FFFFFF));
        }
    }

    /** Haze band across the middle of the screen (screen overlay, not real distance fog). */
    public static class Fog extends Module {
        private final ColorSetting color = add(new ColorSetting("Color", 0xFFFFFFFF));
        private final NumberSetting strength = add(new NumberSetting("Strength", 20, 0, 80, 1));
        public Fog() { super("Fog", "Colored haze overlay (screen based)."); }
        @Override public Item icon() { return Items.COBWEB; }
        @Override public Category category() { return Category.VISUAL; }
        @Override public void onOverlay(DrawContext ctx, MinecraftClient mc, float tp) {
            int a = (int) (strength.get() * 2.0);
            if (a <= 0) return;
            int sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();
            int rgb = color.get() & 0x00FFFFFF;
            ctx.fillGradient(0, sh / 4, sw, sh / 2, rgb, (a << 24) | rgb);
            ctx.fillGradient(0, sh / 2, sw, sh * 3 / 4, (a << 24) | rgb, rgb);
        }
    }

    /** Scales the hotbar and crosshair. Applied by wrappers registered in FrankuOGClient. */
    public static class GuiScale extends Module {
        private final NumberSetting hotbar = add(new NumberSetting("Hotbar Scale", 1.0, 0.5, 2.0, 0.05));
        private final NumberSetting crosshair = add(new NumberSetting("Crosshair Scale", 1.0, 0.5, 3.0, 0.05));
        public GuiScale() { super("GUI Scale", "Adjusts hotbar and crosshair size."); }
        @Override public Item icon() { return Items.SPYGLASS; }
        @Override public Category category() { return Category.VISUAL; }
        public float hotbarScale() { return (float) hotbar.get(); }
        public float crosshairScale() { return (float) crosshair.get(); }
    }

    /** Scale and move the sidebar scoreboard. */
    public static class ScoreboardTweak extends Module {
        private final NumberSetting scale = add(new NumberSetting("Scale", 1.0, 0.5, 2.0, 0.05));
        private final NumberSetting offsetY = add(new NumberSetting("Vertical Offset", 0, -150, 150, 5));
        public ScoreboardTweak() { super("Scoreboard", "Scale and move the sidebar scoreboard."); }
        @Override public Item icon() { return Items.OAK_HANGING_SIGN; }
        @Override public Category category() { return Category.VISUAL; }
        public float scaleValue() { return (float) scale.get(); }
        public float offset() { return (float) offsetY.get(); }
    }
}
