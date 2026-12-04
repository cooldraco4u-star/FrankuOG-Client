package com.frankuog.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** Shows the 27 main inventory slots on screen. */
public class InventoryPreviewModule extends ScaledHudModule {
    public InventoryPreviewModule() { super("Inventory Preview", "Shows your inventory on the HUD."); }

    @Override public int defaultX(int sw, int sh) { return sw - 180; }
    @Override public int defaultY(int sw, int sh) { return sh / 2 - 30; }
    @Override public Item icon() { return Items.CHEST; }
    @Override protected int contentW(MinecraftClient mc) { return 9 * 18; }
    @Override protected int contentH(MinecraftClient mc) { return 3 * 18; }

    @Override
    protected void drawContent(DrawContext ctx, MinecraftClient mc) {
        if (mc.player == null) return;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                ItemStack st = mc.player.getInventory().getStack(9 + r * 9 + c);
                if (st.isEmpty()) continue;
                ctx.drawItem(st, c * 18 + 1, r * 18 + 1);
                ctx.drawStackOverlay(mc.textRenderer, st, c * 18 + 1, r * 18 + 1);
            }
        }
    }
}
