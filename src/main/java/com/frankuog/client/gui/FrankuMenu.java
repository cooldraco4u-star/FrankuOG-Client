package com.frankuog.client.gui;

import com.frankuog.client.Config;
import com.frankuog.client.FrankuOGClient;
import com.frankuog.client.cape.CapeManager;
import com.frankuog.client.module.MenuModule;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import java.util.List;

/**
 * Pause menu skin: dark panels with a single orange accent. All the normal pause-menu buttons stay
 * (they are the real ones, just painted over), plus a Modules button, your player and a cape picker.
 */
public final class FrankuMenu {
    private FrankuMenu() {}

    private static final int ORANGE = 0xFFE8890C;
    private static final int BORDER = 0xFF2C303C;
    private static final int MUTED = 0xFF8A8FA0;
    private static final int TEXT = 0xFFEAEAEA;
    private static final int RED = 0xFFE04848;

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof GameMenuScreen)) return;
            MenuModule menu = FrankuOGClient.MODULES.get(MenuModule.class);
            List<ClickableWidget> buttons = Screens.getButtons(screen);

            int bottom = 0;
            for (ClickableWidget b : buttons) bottom = Math.max(bottom, b.getY() + b.getHeight());

            if (menu.isEnabled()) {
                buttons.add(ButtonWidget.builder(Text.literal("Modules"),
                        b -> client.setScreen(new ClickGuiScreen(screen)))
                        .dimensions(w / 2 - 102, Math.min(bottom + 4, h - 24), 204, 20).build());
                buttons.add(ButtonWidget.builder(Text.literal("Vanilla Menu"), b -> {
                    menu.toggle();
                    Config.save(FrankuOGClient.MODULES);
                    client.setScreen(screen);
                }).dimensions(w - 124, h - 28, 116, 20).build());
                addCapeButtons(buttons);
                ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> drawFranku(s, ctx, mx, my));
            } else {
                buttons.add(ButtonWidget.builder(Text.literal("FrankuOG Menu"), b -> {
                    menu.toggle();
                    Config.save(FrankuOGClient.MODULES);
                    client.setScreen(screen);
                }).dimensions(w - 124, h - 28, 116, 20).build());
            }
        });
    }

    // ---------- helpers ----------
    private static void drawScaled(DrawContext ctx, Text text, int x, int y, float scale) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(x, y);
        ctx.getMatrices().scale(scale, scale);
        ctx.drawTextWithShadow(mc.textRenderer, text, 0, 0, 0xFFFFFFFF);
        ctx.getMatrices().popMatrix();
    }

    private static int mix(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    private static void frame(DrawContext ctx, int x1, int y1, int x2, int y2, int color) {
        ctx.fill(x1, y1, x2, y1 + 1, color);
        ctx.fill(x1, y2 - 1, x2, y2, color);
        ctx.fill(x1, y1, x1 + 1, y2, color);
        ctx.fill(x2 - 1, y1, x2, y2, color);
    }

    // ---------- player preview + capes ----------
    private static final int PREV_X1 = 12, PREV_Y1 = 84, PREV_X2 = 140, PREV_Y2 = 240;
    private static final int CAPE_X = 12, CAPE_Y = 266, CAPE_W = 20, CAPE_H = 32, CAPE_COLS = 7;

    private static int capeX(int i) { return CAPE_X + (i % CAPE_COLS) * (CAPE_W + 4); }
    private static int capeY(int i) { return CAPE_Y + (i / CAPE_COLS) * (CAPE_H + 4); }

    private static void addCapeButtons(List<ClickableWidget> buttons) {
        for (int i = 0; i <= CapeManager.CAPES.length; i++) {
            final String id = i == 0 ? "" : CapeManager.CAPES[i - 1][0];
            buttons.add(ButtonWidget.builder(Text.empty(), b -> {
                CapeManager.selected = id;
                Config.save(FrankuOGClient.MODULES);
            }).dimensions(capeX(i), capeY(i), CAPE_W, CAPE_H).build());
        }
    }

    private static void drawPreviewAndCapes(DrawContext ctx, MinecraftClient mc, int mx, int my) {
        // player preview (your real in-game player, so your skin shows even on cracked accounts)
        ctx.fill(PREV_X1 - 1, PREV_Y1 - 1, PREV_X2 + 1, PREV_Y2 + 1, BORDER);
        ctx.fillGradient(PREV_X1, PREV_Y1, PREV_X2, PREV_Y2, 0xFF1A1D26, 0xFF0D0F15);
        ctx.fill(PREV_X1, PREV_Y1, PREV_X2, PREV_Y1 + 1, ORANGE);
        if (mc.player != null) {
            InventoryScreen.drawEntity(ctx, PREV_X1, PREV_Y1, PREV_X2, PREV_Y2, 62, 0.0625f,
                    (float) mx, (float) my, mc.player);
        }

        // capes
        ctx.fill(CAPE_X, CAPE_Y - 13, CAPE_X + 2, CAPE_Y - 4, ORANGE);
        ctx.drawTextWithShadow(mc.textRenderer, "CAPES", CAPE_X + 6, CAPE_Y - 13, TEXT);
        String name = CapeManager.selected.isEmpty() ? "None" : CapeManager.selected;
        for (String[] c : CapeManager.CAPES) if (c[0].equals(CapeManager.selected)) name = c[1];
        ctx.drawTextWithShadow(mc.textRenderer, name, CAPE_X + 50, CAPE_Y - 13, MUTED);

        for (int i = 0; i <= CapeManager.CAPES.length; i++) {
            String id = i == 0 ? "" : CapeManager.CAPES[i - 1][0];
            int x = capeX(i), y = capeY(i);
            boolean sel = CapeManager.selected.equals(id);
            boolean hover = mx >= x && mx < x + CAPE_W && my >= y && my < y + CAPE_H;
            ctx.fill(x - 2, y - 2, x + CAPE_W + 2, y + CAPE_H + 2, sel ? ORANGE : (hover ? 0xFF6A6F80 : BORDER));
            if (i == 0) {
                ctx.fill(x, y, x + CAPE_W, y + CAPE_H, 0xFF14161D);
                ctx.drawTextWithShadow(mc.textRenderer, "x", x + 7, y + 12, MUTED);
            } else {
                ctx.drawTexture(RenderPipelines.GUI_TEXTURED, CapeManager.texture(id), x, y, 1f, 1f,
                        CAPE_W, CAPE_H, 10, 16, 64, 32);
            }
        }
    }

    // ---------- drawing ----------
    private static void drawFranku(Screen screen, DrawContext ctx, int mx, int my) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int w = screen.width, h = screen.height;

        // dark wash + slim top banner (also hides the vanilla title)
        ctx.fillGradient(0, 0, w, h, 0xA00A0C12, 0xD005060A);
        ctx.fill(0, 0, w, 66, 0xF00C0E14);
        ctx.fill(0, 66, w, 67, ORANGE);

        // small logo + name, top left
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, FrankuOGClient.LOGO, 12, 13, 0f, 0f, 38, 38, 64, 64, 64, 64);
        MutableText title = Text.empty()
                .append(Text.literal("Franku").setStyle(Style.EMPTY.withBold(true).withColor(0xFFFFFF)))
                .append(Text.literal("OG").setStyle(Style.EMPTY.withBold(true).withColor(0xE8890C)));
        drawScaled(ctx, title, 58, 14, 2.2f);
        ctx.drawTextWithShadow(mc.textRenderer, "C L I E N T", 60, 41, MUTED);

        // restyle every button
        String back = Text.translatable("menu.returnToGame").getString();
        String disconnect = Text.translatable("menu.disconnect").getString();
        String saveQuit = Text.translatable("menu.returnToMenu").getString();
        List<ClickableWidget> buttons = Screens.getButtons(screen);
        for (ClickableWidget b : buttons) {
            String label = b.getMessage().getString();
            if (label.isEmpty()) continue;
            int x1 = b.getX(), y1 = b.getY(), x2 = x1 + b.getWidth(), y2 = y1 + b.getHeight();
            boolean hover = b.active && mx >= x1 && mx < x2 && my >= y1 && my < y2;
            boolean primary = label.equals(back);
            boolean danger = label.equals(disconnect) || label.equals(saveQuit);
            int accent = danger ? RED : ORANGE;

            if (primary) {
                ctx.fill(x1 - 1, y1 - 1, x2 + 1, y2 + 1, hover ? 0xFFFFFFFF : 0xFF7A4306);
                ctx.fillGradient(x1, y1, x2, y2, hover ? mix(0xFFF5A32B, 0xFFFFFFFF, 0.2f) : 0xFFF29A1F, 0xFFD97A0C);
            } else {
                ctx.fill(x1 - 1, y1 - 1, x2 + 1, y2 + 1, hover ? accent : BORDER);
                ctx.fillGradient(x1, y1, x2, y2,
                        b.active ? (hover ? 0xFF262A38 : 0xFF1B1E28) : 0xFF16171C,
                        b.active ? (hover ? 0xFF1B1E29 : 0xFF13151C) : 0xFF101115);
                ctx.fill(x1, y1, x1 + 2, y2, b.active ? accent : 0xFF3A3A40);
            }
            int color = !b.active ? 0xFF6E7080 : (primary ? 0xFFFFFFFF : (hover ? 0xFFFFFFFF : TEXT));
            int tw = mc.textRenderer.getWidth(label);
            ctx.drawTextWithShadow(mc.textRenderer, label, x1 + (x2 - x1 - tw) / 2, y1 + (y2 - y1 - 8) / 2, color);
        }

        drawPreviewAndCapes(ctx, mc, mx, my);
    }
}
