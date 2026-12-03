package com.frankuog.client.module;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

/** See in the dark using a client-side night vision effect. */
public class FullbrightModule extends Module {
    public FullbrightModule() { super("Fullbright", "See clearly in the dark."); }

    @Override
    public void onTick(MinecraftClient mc) {
        StatusEffectInstance cur = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
        if (cur == null || cur.getDuration() < 300) {
            mc.player.addStatusEffect(new StatusEffectInstance(
                    StatusEffects.NIGHT_VISION, 1000, 0, false, false, false));
        }
    }

    @Override
    public void onDisable(MinecraftClient mc) {
        if (mc.player != null) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
    }

    @Override public Item icon() { return Items.GLOWSTONE; }
    @Override public Category category() { return Category.VISUAL; }
}
