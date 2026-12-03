package com.frankuog.client.module;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import com.frankuog.client.setting.BooleanSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class ArmorHudModule extends Module {
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
    private final BooleanSetting durability = add(new BooleanSetting("Show Durability", true));

    public ArmorHudModule() { super("Armor HUD", "Shows your armor and durability."); }

    @Override public boolean hasHud() { return true; }
    @Override public int defaultX(int sw, int sh) { return sw - 22; }
    @Override public int defaultY(int sw, int sh) { return sh / 2 - 36; }
    @Override public int getHudWidth(MinecraftClient mc) { return 18; }
    @Override public int getHudHeight(MinecraftClient mc) { return 72; }

    @Override
    public void renderHud(DrawContext ctx, MinecraftClient mc, int x, int y) {
        if (mc.player == null) return;
        int cy = y;
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = mc.player.getEquippedStack(slot);
            if (!stack.isEmpty()) {
                ctx.drawItem(stack, x, cy);
                if (durability.get()) ctx.drawStackOverlay(mc.textRenderer, stack, x, cy);
            }
            cy += 18;
        }
    }

    @Override public Item icon() { return Items.IRON_CHESTPLATE; }
}
