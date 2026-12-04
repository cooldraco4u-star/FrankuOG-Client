package com.frankuog.client.module;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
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

    @Override public Item icon() { return Items.LEATHER_BOOTS; }
    @Override public Category category() { return Category.MOVEMENT; }
}
