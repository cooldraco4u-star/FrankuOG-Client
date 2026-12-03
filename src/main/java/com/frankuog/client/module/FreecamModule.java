package com.frankuog.client.module;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.lang.reflect.Method;

/**
 * Freecam. This controls the real Freecam mod (by hashalite and Matt Sturgeon, MIT license),
 * which is bundled inside FrankuOG Client, so it behaves exactly like that mod:
 * your player stays where it is while the camera flies around.
 */
public class FreecamModule extends Module {
    private static Method toggleMethod, enabledMethod;
    private static boolean resolved;

    public FreecamModule() {
        super("Freecam", "Your player stays put while the camera flies around.", GLFW.GLFW_KEY_F6);
    }

    private static boolean available() {
        if (!FabricLoader.getInstance().isModLoaded("freecam")) return false;
        if (!resolved) {
            resolved = true;
            try {
                Class<?> c = Class.forName("net.xolt.freecam.Freecam");
                toggleMethod = c.getMethod("toggle");
                enabledMethod = c.getMethod("isEnabled");
            } catch (Throwable t) {
                toggleMethod = null;
                enabledMethod = null;
            }
        }
        return toggleMethod != null && enabledMethod != null;
    }

    @Override
    public boolean isEnabled() {
        if (!available()) return false;
        try {
            return (boolean) enabledMethod.invoke(null);
        } catch (Throwable t) {
            return false;
        }
    }

    @Override public void setEnabledRaw(boolean e) { /* state lives in the Freecam mod */ }
    @Override public boolean isPersistent() { return false; }

    @Override
    public void toggle() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        if (!available()) {
            mc.player.sendMessage(Text.literal("Freecam is not available (the bundled Freecam mod did not load)."), true);
            return;
        }
        try {
            toggleMethod.invoke(null);
        } catch (Throwable t) {
            mc.player.sendMessage(Text.literal("Freecam failed to toggle."), true);
        }
    }

    /** Kept for the disconnect hook; the Freecam mod handles its own cleanup. */
    public void reset() {}

    @Override public Item icon() { return Items.ENDER_EYE; }
    @Override public Category category() { return Category.MOVEMENT; }
}
