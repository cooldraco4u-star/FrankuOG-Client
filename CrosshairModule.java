package com.frankuog.client.module;

import com.frankuog.client.gui.CrosshairScreen;
import com.frankuog.client.setting.ColorSetting;
import com.frankuog.client.setting.NumberSetting;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

/** Draw your own crosshair pixel by pixel. Replaces the vanilla crosshair while on. */
public class CrosshairModule extends Module {
    public static final int N = 15;
    /** 0 = empty, otherwise (palette index + 1). */
    public final int[] cells = new int[N * N];
    private final NumberSetting scale = add(new NumberSetting("Scale", 1, 1, 6, 1));
    private final NumberSetting opacity = add(new NumberSetting("Opacity %", 100, 10, 100, 5));

    public CrosshairModule() {
        super("Crosshair", "Draw your own crosshair.");
        preset("Plus");
    }

    @Override public Item icon() { return Items.TARGET; }
    @Override public Category category() { return Category.VISUAL; }
    @Override public boolean hasEditor() { return true; }
    @Override public void openEditor(MinecraftClient mc, Screen parent) { mc.setScreen(new CrosshairScreen(parent, this)); }

    public int scaleValue() { return scale.intValue(); }
    public int alpha() { return (int) (opacity.get() * 2.55); }

    public void preset(String name) {
        java.util.Arrays.fill(cells, 0);
        int c = 7;
        switch (name) {
            case "Plus" -> {
                for (int i = 3; i <= 5; i++) { set(c, i); set(c, N - 1 - i); set(i, c); set(N - 1 - i, c); }
            }
            case "Dot" -> { set(c, c); set(c - 1, c); set(c + 1, c); set(c, c - 1); set(c, c + 1); }
            case "X" -> { for (int i = 2; i <= 5; i++) { set(c - i, c - i); set(c + i, c + i); set(c - i, c + i); set(c + i, c - i); } }
            case "Circle" -> {
                for (int i = 0; i < 48; i++) {
                    double a = i * Math.PI * 2 / 48;
                    set((int) Math.round(c + Math.cos(a) * 5), (int) Math.round(c + Math.sin(a) * 5));
                }
            }
            default -> { }
        }
    }

    private void set(int x, int y) {
        if (x >= 0 && y >= 0 && x < N && y < N) cells[y * N + x] = 1;   // white
    }

    /** Draws the crosshair centered on (cx, cy). */
    public void draw(DrawContext ctx, int cx, int cy, int s, int alpha) {
        int x0 = cx - (N * s) / 2, y0 = cy - (N * s) / 2;
        for (int y = 0; y < N; y++) {
            for (int x = 0; x < N; x++) {
                int v = cells[y * N + x];
                if (v <= 0) continue;
                int rgb = ColorSetting.PALETTE[(v - 1) % ColorSetting.PALETTE.length] & 0x00FFFFFF;
                ctx.fill(x0 + x * s, y0 + y * s, x0 + (x + 1) * s, y0 + (y + 1) * s, (alpha << 24) | rgb);
            }
        }
    }

    @Override
    public void onOverlay(DrawContext ctx, MinecraftClient mc, float tp) {
        if (mc.currentScreen != null) return;
        draw(ctx, ctx.getScaledWindowWidth() / 2, ctx.getScaledWindowHeight() / 2, scale.intValue(), alpha());
    }

    @Override
    public void writeExtra(JsonObject o) {
        JsonArray arr = new JsonArray();
        for (int v : cells) arr.add(v);
        o.add("cells", arr);
    }

    @Override
    public void readExtra(JsonObject o) {
        if (!o.has("cells")) return;
        JsonArray arr = o.getAsJsonArray("cells");
        int i = 0;
        for (JsonElement e : arr) { if (i < cells.length) cells[i++] = e.getAsInt(); }
    }
}
