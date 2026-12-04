package com.frankuog.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

/** Small graph of your horizontal speed over the last few seconds. */
public class SpeedGraphModule extends ScaledHudModule {
    private static final int N = 60;
    private final float[] history = new float[N];
    private double lastX, lastZ;
    private boolean hasLast;

    public SpeedGraphModule() { super("Speed Graph", "Graph of your horizontal speed."); }

    @Override public int defaultX(int sw, int sh) { return 4; }
    @Override public int defaultY(int sw, int sh) { return 160; }
    @Override public Item icon() { return Items.REDSTONE; }
    @Override protected int contentW(MinecraftClient mc) { return N * 2; }
    @Override protected int contentH(MinecraftClient mc) { return 34; }

    @Override
    public void onTick(MinecraftClient mc) {
        double x = mc.player.getX(), z = mc.player.getZ();
        float v = hasLast ? (float) (Math.sqrt((x - lastX) * (x - lastX) + (z - lastZ) * (z - lastZ)) * 20.0) : 0f;
        lastX = x; lastZ = z; hasLast = true;
        System.arraycopy(history, 1, history, 0, N - 1);
        history[N - 1] = v;
    }

    @Override
    protected void drawContent(DrawContext ctx, MinecraftClient mc) {
        float max = 10f;
        for (float h : history) max = Math.max(max, h);
        for (int i = 0; i < N; i++) {
            int h = (int) (24 * history[i] / max);
            ctx.fill(i * 2, 24 - h, i * 2 + 2, 24, 0xFFFFA500);
        }
        ctx.drawTextWithShadow(mc.textRenderer, String.format("%.1f b/s", history[N - 1]), 0, 25, 0xFFFFFFFF);
    }
}
