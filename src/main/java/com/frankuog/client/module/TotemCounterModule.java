package com.frankuog.client.module;

import com.frankuog.client.gui.HudEditorScreen;
import com.frankuog.client.setting.BooleanSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** Shows how many Totems of Undying you are carrying (inventory + offhand). Turns red when you have none. */
public class TotemCounterModule extends ScaledHudModule {
    private final BooleanSetting hideWhenZero = add(new BooleanSetting("Hide When Zero", false));
    private final BooleanSetting showText = add(new BooleanSetting("Show Text Label", true));

    public TotemCounterModule() { super("Totem Counter", "Shows how many totems you have."); }

    @Override public int defaultX(int sw, int sh) { return sw / 2 + 100; }
    @Override public int defaultY(int sw, int sh) { return sh - 76; }
    @Override public Item icon() { return Items.TOTEM_OF_UNDYING; }

    private int count(MinecraftClient mc) {
        if (mc.player == null) return 0;
        int n = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack s = mc.player.getInventory().getStack(i);
            if (s.isOf(Items.TOTEM_OF_UNDYING)) n += s.getCount();
        }
        ItemStack off = mc.player.getOffHandStack();
        if (off.isOf(Items.TOTEM_OF_UNDYING)) n += off.getCount();
        return n;
    }

    private boolean show(MinecraftClient mc) {
        return !(hideWhenZero.get() && count(mc) == 0) || mc.currentScreen instanceof HudEditorScreen;
    }

    @Override protected int contentW(MinecraftClient mc) {
        if (!show(mc)) return 0;
        return 20 + mc.textRenderer.getWidth((showText.get() ? "Totems: " : "x") + Math.max(count(mc), 0)) + 2;
    }
    @Override protected int contentH(MinecraftClient mc) { return show(mc) ? 18 : 0; }

    @Override
    protected void drawContent(DrawContext ctx, MinecraftClient mc) {
        int n = count(mc);
        int color = n == 0 ? 0xFFFF5555 : (n == 1 ? 0xFFFFA500 : 0xFFFFFFFF);
        ctx.drawItem(new ItemStack(Items.TOTEM_OF_UNDYING), 0, 1);
        ctx.drawTextWithShadow(mc.textRenderer, (showText.get() ? "Totems: " : "x") + n, 20, 5, color);
    }
}
