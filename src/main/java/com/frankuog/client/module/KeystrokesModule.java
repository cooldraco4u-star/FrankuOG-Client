package com.frankuog.client.module;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import com.frankuog.client.setting.BooleanSetting;
import com.frankuog.client.setting.ColorSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class KeystrokesModule extends Module {
    private static final int SIZE = 18, GAP = 2;
    private final ColorSetting pressed = add(new ColorSetting("Pressed Color", 0xFFFFA500));
    private final BooleanSetting showSpace = add(new BooleanSetting("Show Spacebar", true));

    public KeystrokesModule() { super("Keystrokes", "Shows WASD key presses on screen."); }

    @Override public boolean hasHud() { return true; }
    @Override public int defaultX(int sw, int sh) { return 6; }
    @Override public int defaultY(int sw, int sh) { return sh - 80; }
    @Override public int getHudWidth(MinecraftClient mc) { return 3 * SIZE + 2 * GAP; }
    @Override public int getHudHeight(MinecraftClient mc) { return 2 * SIZE + GAP + (showSpace.get() ? 12 : 0); }

    @Override
    public void renderHud(DrawContext ctx, MinecraftClient mc, int x, int y) {
        box(ctx, mc, "W", mc.options.forwardKey.isPressed(), x + SIZE + GAP, y);
        box(ctx, mc, "A", mc.options.leftKey.isPressed(), x, y + SIZE + GAP);
        box(ctx, mc, "S", mc.options.backKey.isPressed(), x + SIZE + GAP, y + SIZE + GAP);
        box(ctx, mc, "D", mc.options.rightKey.isPressed(), x + 2 * (SIZE + GAP), y + SIZE + GAP);
        if (showSpace.get()) {
            int sy = y + 2 * SIZE + GAP + 2;
            boolean down = mc.options.jumpKey.isPressed();
            ctx.fill(x, sy, x + getHudWidth(mc), sy + 10, down ? fillColor() : 0x90000000);
            ctx.fill(x + 14, sy + 4, x + getHudWidth(mc) - 14, sy + 6, 0xFFFFFFFF);
        }
    }

    private int fillColor() { return (pressed.get() & 0x00FFFFFF) | 0xC0000000; }

    private void box(DrawContext ctx, MinecraftClient mc, String label, boolean down, int x, int y) {
        ctx.fill(x, y, x + SIZE, y + SIZE, down ? fillColor() : 0x90000000);
        int tw = mc.textRenderer.getWidth(label);
        ctx.drawTextWithShadow(mc.textRenderer, label, x + (SIZE - tw) / 2, y + 5, 0xFFFFFFFF);
    }

    @Override public Item icon() { return Items.STONE_BUTTON; }
}
