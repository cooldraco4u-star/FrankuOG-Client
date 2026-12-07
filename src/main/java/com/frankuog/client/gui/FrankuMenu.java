package com.frankuog.client.gui;

import com.frankuog.client.Config;
import com.frankuog.client.FrankuOGClient;
import com.frankuog.client.Updater;
import com.frankuog.client.cape.CapeManager;
import com.frankuog.client.cape.CustomCapes;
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
import net.minecraft.util.Identifier;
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

            if (Updater.updateAvailable()) {
                buttons.add(ButtonWidget.builder(Text.literal("Update available: v" + Updater.latest),
                        b -> client.setScreen(new UpdateScreen(screen)))
                        .dimensions(w - 204, menu.isEnabled() ? 22 : h - 54, 192, 20).build());
            }
            if (menu.isEnabled()) {
                buttons.add(ButtonWidget.builder(Text.literal("Modules"),
                        b -> client.setScreen(new ClickGuiScreen(screen)))
                        .dimensions(w / 2 - 102, Math.min(bottom + 4, h - 24), 204, 20).build());
                buttons.add(ButtonWidget.builder(Text.literal("Vanilla Menu"), b -> {
                    menu.toggle();
                    Config.save(FrankuOGClient.MODULES);
                    client.setScreen(screen);
                }).dimensions(w - 124, h - 28, 116, 20).build());
                addCapeButtons(buttons, client, screen);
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

    // ---------- player preview + cape button ----------
    private static final int PREV_X1 = 12, PREV_Y1 = 84, PREV_X2 = 140, PREV_Y2 = 240;
    private static final int CAPE_BTN_X = 12, CAPE_BTN_Y = 250, CAPE_BTN_W = 128, CAPE_BTN_H = 30;

    private static void addCapeButtons(List<ClickableWidget> buttons, MinecraftClient client, Screen screen) {
        buttons.add(ButtonWidget.builder(Text.empty(), b -> client.setScreen(new CapeScreen(screen)))
                .dimensions(CAPE_BTN_X, CAPE_BTN_Y, CAPE_BTN_W, CAPE_BTN_H).build());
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

        // cape button
        int x1 = CAPE_BTN_X, y1 = CAPE_BTN_Y, x2 = x1 + CAPE_BTN_W, y2 = y1 + CAPE_BTN_H;
        boolean hover = mx >= x1 && mx < x2 && my >= y1 && my < y2;
        ctx.fill(x1 - 1, y1 - 1, x2 + 1, y2 + 1, hover ? ORANGE : BORDER);
        ctx.fillGradient(x1, y1, x2, y2, hover ? 0xFF262A38 : 0xFF1B1E28, hover ? 0xFF1B1E29 : 0xFF13151C);
        ctx.fill(x1, y1, x1 + 2, y2, ORANGE);
        CustomCapes.ensureLoaded();
        Identifier tex = CapeManager.selected.isEmpty() ? null : CapeManager.texture(CapeManager.selected);
        if (tex != null) {
            ctx.fill(x1 + 6, y1 + 3, x1 + 22, y1 + 27, 0xFF000000);
            ctx.drawTexture(RenderPipelines.GUI_TEXTURED, tex, x1 + 7, y1 + 4, 1f, 1f, 14, 22, 10, 16, 64, 32);
        } else {
            ctx.fill(x1 + 6, y1 + 3, x1 + 22, y1 + 27, 0xFF14161D);
            ctx.drawTextWithShadow(mc.textRenderer, "x", x1 + 12, y1 + 11, MUTED);
        }
        ctx.drawTextWithShadow(mc.textRenderer, "Capes", x1 + 30, y1 + 6, hover ? 0xFFFFFFFF : TEXT);
        String name = CapeManager.selected.isEmpty() ? "None" : CapeManager.name(CapeManager.selected);
        ctx.drawTextWithShadow(mc.textRenderer, mc.textRenderer.trimToWidth(name, 70), x1 + 30, y1 + 17, MUTED);
        ctx.drawTextWithShadow(mc.textRenderer, ">", x2 - 12, y1 + 11, hover ? ORANGE : MUTED);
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
            boolean primary = label.equals(back) || label.startsWith("Update available");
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
