package com.frankuog.client.module;

import com.frankuog.client.gui.HudEditorScreen;
import com.frankuog.client.setting.BooleanSetting;
import com.frankuog.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** Shows your elytra's durability (worn or in your inventory) and how many firework rockets you have. */
public class ElytraIndicatorModule extends ScaledHudModule {
    private final BooleanSetting rockets = add(new BooleanSetting("Show Rockets", true));
    private final BooleanSetting wornOnly = add(new BooleanSetting("Only When Worn", false));
    private final NumberSetting warnBelow = add(new NumberSetting("Warn Below %", 20, 5, 50, 5));

    public ElytraIndicatorModule() { super("Elytra Indicator", "Elytra durability and firework count."); }

    @Override public int defaultX(int sw, int sh) { return sw / 2 + 100; }
    @Override public int defaultY(int sw, int sh) { return sh - 52; }
    @Override public Item icon() { return Items.ELYTRA; }

    private ItemStack elytra(MinecraftClient mc) {
        if (mc.player == null) return ItemStack.EMPTY;
        ItemStack worn = mc.player.getEquippedStack(EquipmentSlot.CHEST);
        if (worn.isOf(Items.ELYTRA)) return worn;
        if (wornOnly.get()) return ItemStack.EMPTY;
        for (int i = 0; i < 36; i++) {
            ItemStack s = mc.player.getInventory().getStack(i);
            if (s.isOf(Items.ELYTRA)) return s;
        }
        return ItemStack.EMPTY;
    }

    private int rocketCount(MinecraftClient mc) {
        int n = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack s = mc.player.getInventory().getStack(i);
            if (s.isOf(Items.FIREWORK_ROCKET)) n += s.getCount();
        }
        ItemStack off = mc.player.getOffHandStack();
        if (off.isOf(Items.FIREWORK_ROCKET)) n += off.getCount();
        return n;
    }

    private boolean show(MinecraftClient mc) {
        return !elytra(mc).isEmpty() || mc.currentScreen instanceof HudEditorScreen;
    }

    @Override protected int contentW(MinecraftClient mc) { return show(mc) ? 96 : 0; }
    @Override protected int contentH(MinecraftClient mc) { return show(mc) ? (rockets.get() ? 28 : 20) : 0; }

    @Override
    protected void drawContent(DrawContext ctx, MinecraftClient mc) {
        ItemStack e = elytra(mc);
        ctx.drawItem(e.isEmpty() ? new ItemStack(Items.ELYTRA) : e, 0, 1);
        int pct = 100;
        if (!e.isEmpty() && e.getMaxDamage() > 0) pct = Math.max(0, 100 - e.getDamage() * 100 / e.getMaxDamage());
        boolean low = pct <= warnBelow.intValue();
        boolean flash = low && (System.currentTimeMillis() / 400) % 2 == 0;
        int color = low ? (flash ? 0xFFFF2222 : 0xFFFF8888) : (pct > 50 ? 0xFF55FF55 : 0xFFFFFF55);

        boolean worn = mc.player != null && mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA);
        ctx.drawTextWithShadow(mc.textRenderer, "Elytra " + pct + "%", 20, 1, color);
        ctx.drawTextWithShadow(mc.textRenderer, worn ? "Worn" : "In inventory", 20, 11, 0xFFAAAAAA);
        ctx.fill(20, 21 - 1, 20 + 72, 21 + 1, 0xFF333333);
        ctx.fill(20, 21 - 1, 20 + (int) (72 * pct / 100.0), 21 + 1, color);

        if (rockets.get() && mc.player != null) {
            ctx.drawItem(new ItemStack(Items.FIREWORK_ROCKET), 0, 17);
            ctx.drawTextWithShadow(mc.textRenderer, "x" + rocketCount(mc), 20, 22, 0xFFFFFFFF);
        }
    }
}
