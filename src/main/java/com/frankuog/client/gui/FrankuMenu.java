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
 * Re-skins the pause menu: orange / red / blue buttons with colourful lettering, a big F logo
 * and the FrankuOG name. All the normal pause-menu buttons stay (they are still the real ones),
 * and a Modules button is added. A button switches between this and the vanilla look.
 */
public final class FrankuMenu {
    private FrankuMenu() {}

    private static final int[][] PALETTE = {
            {0xFFFF9A1F, 0xFFC2500A},   // orange
            {0xFFF03A2E, 0xFF8E1410},   // red
            {0xFF3F7BFF, 0xFF1C3FA8},   // blue
    };
    private static final int[] TEXT_COLORS = {0xFFFFB03A, 0xFFFF5A3C, 0xFF5C9BFF};

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof GameMenuScreen)) return;
            MenuModule menu = FrankuOGClient.MODULES.get(MenuModule.class);
            List<ClickableWidget> buttons = Screens.getButtons(screen);

            int left = w / 2 - 102, bottom = 0;
            for (ClickableWidget b : buttons) {
                bottom = Math.max(bottom, b.getY() + b.getHeight());
                left = Math.min(left, b.getX());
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

    // ---------- player preview + capes ----------
    private static final int PREV_X1 = 12, PREV_Y1 = 78, PREV_X2 = 140, PREV_Y2 = 238;
    private static final int CAPE_X = 12, CAPE_Y = 262, CAPE_W = 20, CAPE_H = 32, CAPE_COLS = 7;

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
        // player preview: this is your real in-game player, so whatever skin the game shows (also on cracked) is shown here
        ctx.fill(PREV_X1 - 2, PREV_Y1 - 2, PREV_X2 + 2, PREV_Y2 + 2, 0xFF000000);
        ctx.fillGradient(PREV_X1, PREV_Y1, PREV_X2, PREV_Y2, 0xFF2A0F0A, 0xFF0A1236);
        if (mc.player != null) {
            InventoryScreen.drawEntity(ctx, PREV_X1, PREV_Y1, PREV_X2, PREV_Y2, 66, 0.0625f,
                    (float) mx, (float) my, mc.player);
        }

        // capes
        ctx.drawTextWithShadow(mc.textRenderer, gradient("CAPES", true), CAPE_X, CAPE_Y - 12, 0xFFFFFFFF);
        for (int i = 0; i <= CapeManager.CAPES.length; i++) {
            String id = i == 0 ? "" : CapeManager.CAPES[i - 1][0];
            int x = capeX(i), y = capeY(i);
            boolean sel = CapeManager.selected.equals(id);
            boolean hover = mx >= x && mx < x + CAPE_W && my >= y && my < y + CAPE_H;
            ctx.fill(x - 1, y - 1, x + CAPE_W + 1, y + CAPE_H + 1, sel ? 0xFFFFFFFF : (hover ? 0xFFFFA500 : 0xFF333333));
            if (i == 0) {
                ctx.fill(x, y, x + CAPE_W, y + CAPE_H, 0xFF181818);
                ctx.drawTextWithShadow(mc.textRenderer, "X", x + 7, y + 12, 0xFFFF5555);
            } else {
                ctx.drawTexture(RenderPipelines.GUI_TEXTURED, CapeManager.texture(id), x, y, 1f, 1f,
                        CAPE_W, CAPE_H, 10, 16, 64, 32);
            }
        }
        String name = CapeManager.selected.isEmpty() ? "No cape" : "Cape";
        for (String[] c : CapeManager.CAPES) if (c[0].equals(CapeManager.selected)) name = c[1];
        ctx.drawTextWithShadow(mc.textRenderer, name, CAPE_X + 44, CAPE_Y - 12, 0xFFAAAAAA);
    }

    // ---------- styled text ----------
    /** Text with every letter coloured, cycling orange -> red -> blue, in bold. */
    public static MutableText gradient(String s, boolean bold) {
        MutableText out = Text.empty();
        int n = Math.max(1, s.length() - 1);
        for (int i = 0; i < s.length(); i++) {
            float t = i / (float) n * 2f;              // 0..2 across the word
            int lo = (int) Math.floor(t), hi = Math.min(2, lo + 1);
            float f = t - lo;
            int c = lerp(TEXT_COLORS[lo], TEXT_COLORS[hi], f);
            out.append(Text.literal(String.valueOf(s.charAt(i)))
                    .setStyle(Style.EMPTY.withColor(c & 0xFFFFFF).withBold(bold)));
        }
        return out;
    }

    private static int lerp(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    private static void drawScaled(DrawContext ctx, Text text, int x, int y, float scale) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(x, y);
        ctx.getMatrices().scale(scale, scale);
        ctx.drawTextWithShadow(mc.textRenderer, text, 0, 0, 0xFFFFFFFF);
        ctx.getMatrices().popMatrix();
    }

    // ---------- drawing ----------
    private static void drawFranku(Screen screen, DrawContext ctx, int mx, int my) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int w = screen.width, h = screen.height;

        // colour wash over the whole menu
        ctx.fillGradient(0, 0, w, h, 0x55FF5A00, 0x661A3CFF);
        // top banner (also hides the vanilla title text)
        ctx.fillGradient(0, 0, w, 66, 0xF0180808, 0xF00E1230);
        ctx.fill(0, 66, w, 68, 0xFFE8890C);

        // restyle every button
        List<ClickableWidget> buttons = Screens.getButtons(screen);
        int i = 0;
        for (ClickableWidget b : buttons) {
            String label = b.getMessage().getString();
            if (label.isEmpty()) continue;
            int x1 = b.getX(), y1 = b.getY(), x2 = x1 + b.getWidth(), y2 = y1 + b.getHeight();
            boolean hover = b.active && mx >= x1 && mx < x2 && my >= y1 && my < y2;
            int[] pal = PALETTE[i % PALETTE.length];
            i++;
            int top = b.active ? pal[0] : 0xFF3A3A3A, bot = b.active ? pal[1] : 0xFF202020;
            ctx.fill(x1 - 1, y1 - 1, x2 + 1, y2 + 1, hover ? 0xFFFFFFFF : 0xFF000000);
            ctx.fillGradient(x1, y1, x2, y2, hover ? lerp(top, 0xFFFFFFFF, 0.25f) : top, bot);
            Text t = gradientOnButton(label, b.active);
            int tw = mc.textRenderer.getWidth(t);
            ctx.drawTextWithShadow(mc.textRenderer, t, x1 + (x2 - x1 - tw) / 2, y1 + (y2 - y1 - 8) / 2, 0xFFFFFFFF);
        }

        drawPreviewAndCapes(ctx, mc, mx, my);

        // big F logo, top centre
        int logo = 54;
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, FrankuOGClient.LOGO, w / 2 - logo / 2, 6,
                0f, 0f, logo, logo, 64, 64, 64, 64);

        // name, top left
        drawScaled(ctx, gradient("FrankuOG", true), 12, 8, 3.0f);
        drawScaled(ctx, gradient("C L I E N T", true), 14, 38, 1.5f);
    }

    /** Button text: white letters with a coloured shadow feel, bold. */
    private static Text gradientOnButton(String label, boolean active) {
        MutableText out = Text.empty();
        for (int i = 0; i < label.length(); i++) {
            out.append(Text.literal(String.valueOf(label.charAt(i)))
                    .setStyle(Style.EMPTY.withColor(active ? 0xFFFFFF : 0x999999).withBold(true)));
        }
        return out;
    }
}
