package com.frankuog.client.module;

import net.minecraft.client.MinecraftClient;

public class ToggleSprintModule extends Module {
    public ToggleSprintModule() { super("Toggle Sprint", "Sprint automatically while moving forward."); }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player.input.playerInput.forward() && !mc.player.isSneaking()
                && !mc.player.horizontalCollision) {
            mc.player.setSprinting(true);
        }
    }
}
