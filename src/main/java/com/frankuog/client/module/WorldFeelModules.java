package com.frankuog.client.module;

import com.frankuog.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

/** Time changer, smooth camera, menu blur strength and dropped-item physics switch. */
public final class WorldFeelModules {
    private WorldFeelModules() {}

    /** Client-side time of day (only you see it; the server time is unchanged). */
    public static class Time extends Module {
        private final NumberSetting time = add(new NumberSetting("Time of Day", 6000, 0, 24000, 250));
        public Time() { super("Time", "Changes the time of day on your screen only."); }
        @Override public Item icon() { return Items.CLOCK; }
        @Override public Category category() { return Category.VISUAL; }
        @Override public void onTick(MinecraftClient mc) {
            if (mc.world == null) return;
            long cur = mc.world.getTimeOfDay();
            long target = cur - Math.floorMod(cur, 24000L) + (long) time.get();
            mc.world.setTime(cur, target, false);
        }
    }

    /** Uses the game's own cinematic (smooth) camera. */
    public static class SmoothCamera extends Module {
        public SmoothCamera() { super("Smooth Camera", "Smooths camera movement while turning."); }
        @Override public Item icon() { return Items.CAMPFIRE; }
        @Override public Category category() { return Category.VISUAL; }
        @Override public void onTick(MinecraftClient mc) { mc.options.smoothCameraEnabled = true; }
        @Override public void onDisable(MinecraftClient mc) { mc.options.smoothCameraEnabled = false; }
    }

    /** Controls the blur behind menus and the inventory (the game's menu blur setting). */
    public static class PostProcessing extends Module {
        private final NumberSetting blur = add(new NumberSetting("Menu Blur", 5, 0, 10, 1));
        private Integer saved;
        public PostProcessing() { super("PostProcessing", "Blur behind menus and the inventory."); }
        @Override public Item icon() { return Items.GLASS; }
        @Override public Category category() { return Category.VISUAL; }
        @Override public void onTick(MinecraftClient mc) {
            if (saved == null) saved = mc.options.getMenuBackgroundBlurriness().getValue();
            if (mc.options.getMenuBackgroundBlurriness().getValue() != blur.intValue()) {
                mc.options.getMenuBackgroundBlurriness().setValue(blur.intValue());
            }
        }
        @Override public void onDisable(MinecraftClient mc) {
            if (saved != null) { mc.options.getMenuBackgroundBlurriness().setValue(saved); saved = null; }
        }
    }

    /** Dropped items lie flat on the ground instead of spinning (the work is done by a mixin). */
    public static class DroppedItemPhysics extends Module {
        private static DroppedItemPhysics instance;
        public DroppedItemPhysics() { super("Dropped Item Physics", "Dropped items lie flat on the ground."); instance = this; }
        public static boolean active() { return instance != null && instance.isEnabled(); }
        @Override public Item icon() { return Items.DROPPER; }
        @Override public Category category() { return Category.VISUAL; }
    }
}
