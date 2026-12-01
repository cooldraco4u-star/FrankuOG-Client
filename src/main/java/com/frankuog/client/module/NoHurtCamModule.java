package com.frankuog.client.module;

import net.minecraft.client.MinecraftClient;

/** Removes the camera shake/tilt when you take damage. */
public class NoHurtCamModule extends Module {
    public NoHurtCamModule() { super("No Hurt Cam", "Removes the camera shake when you get hurt."); }

    @Override
    public void onTick(MinecraftClient mc) {
        // The shake is driven by the player's client-side hurt timer; keep it at zero.
        mc.player.hurtTime = 0;
    }
}
