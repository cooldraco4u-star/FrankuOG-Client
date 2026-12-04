package com.frankuog.client;

import com.frankuog.client.module.Module;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWScrollCallback;

/** Chains onto the game's scroll callback so modules can use the mouse wheel. */
public final class ScrollHook {
    private static boolean installed;
    private ScrollHook() {}

    public static void install(MinecraftClient mc) {
        if (installed) return;
        long handle = mc.getWindow().getHandle();
        if (handle == 0L) return;
        installed = true;
        final GLFWScrollCallback[] prev = new GLFWScrollCallback[1];
        prev[0] = GLFW.glfwSetScrollCallback(handle, (window, xOffset, yOffset) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player != null) {
                for (Module m : FrankuOGClient.MODULES.all()) {
                    if (m.isEnabled() && m.onScroll(client, yOffset)) return;
                }
            }
            if (prev[0] != null) prev[0].invoke(window, xOffset, yOffset);
        });
    }
}
