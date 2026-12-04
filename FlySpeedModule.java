package com.frankuog.client.module;

import com.frankuog.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

/** Changes creative/spectator flying speed. Only applies while the game already lets you fly. */
public class FlySpeedModule extends Module {
    private static final float DEFAULT = 0.05f;
    private final NumberSetting speed = add(new NumberSetting("Fly Speed", 2.0, 1.0, 20.0, 0.5));

    public FlySpeedModule() { super("Fly Speed", "Faster creative flying."); }
    @Override public Item icon() { return Items.ELYTRA; }
    @Override public Category category() { return Category.MOVEMENT; }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player.getAbilities().allowFlying) {
            mc.player.getAbilities().setFlySpeed((float) (DEFAULT * speed.get()));
        }
    }

    @Override
    public void onDisable(MinecraftClient mc) {
        if (mc.player != null) mc.player.getAbilities().setFlySpeed(DEFAULT);
    }
}
