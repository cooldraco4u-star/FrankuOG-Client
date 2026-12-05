package com.frankuog.client.module;

import com.frankuog.client.setting.ModeSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class ArmorHudModule extends Module {
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
    private final ModeSetting display = add(new ModeSetting("Durability Display", "Bar", "Bar", "Percentage"));

    public ArmorHudModule() { super("Armor HUD", "Shows your armor and durability."); }

    @Override public boolean hasHud() { return true; }
    @Override public int defaultX(int sw, int sh) { return sw - 22; }
    @Override public int defaultY(int sw, int sh) { return sh / 2 - 36; }
    @Override public int getHudWidth(MinecraftClient mc) { return display.is("Percentage") ? 52 : 18; }
    @Override public int getHudHeight(MinecraftClient mc) { return 72; }
    @Override public Item icon() { return Items.IRON_CHESTPLATE; }

    @Override
    public void renderHud(DrawContext ctx, MinecraftClient mc, int x, int y) {
        if (mc.player == null) return;
        int cy = y;
        boolean pct = display.is("Percentage");
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = mc.player.getEquippedStack(slot);
            if (!stack.isEmpty()) {
                ctx.drawItem(stack, x, cy);
                if (!pct) {
                    ctx.drawStackOverlay(mc.textRenderer, stack, x, cy);
                } else if (stack.isDamageable() && stack.getMaxDamage() > 0) {
                    int p = Math.max(0, 100 - stack.getDamage() * 100 / stack.getMaxDamage());
                    int color = p > 50 ? 0xFF55FF55 : (p > 25 ? 0xFFFFFF55 : 0xFFFF5555);
                    ctx.drawTextWithShadow(mc.textRenderer, p + "%", x + 20, cy + 5, color);
                }
            }
            cy += 18;
        }
    }
}
