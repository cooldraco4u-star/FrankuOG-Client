package com.frankuog.client.gui;

import com.frankuog.client.Config;
import com.frankuog.client.FrankuOGClient;
import com.frankuog.client.module.CrosshairModule;
import com.frankuog.client.setting.ColorSetting;
import com.frankuog.client.util.Draw;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Pixel editor for your crosshair. Left click / drag paints, right click erases. */
public class CrosshairScreen extends Screen {
    private static final int CELL = 16, N = CrosshairModule.N;
    private final Screen parent;
    private final CrosshairModule module;
    private int brush = 1;          // palette index + 1; 0 = eraser
    private int gx, gy, sx;

    public CrosshairScreen(Screen parent, CrosshairModule module) {
        super(Text.literal("Crosshair Editor"));
        this.parent = parent;
        this.module = module;
    }

    @Override
    protected void init() {
        int total = N * CELL + 30 + 190;
        gx = Math.max(10, (width - total) / 2);
        gy = 50;
        sx = gx + N * CELL + 30;

        String[] names = {"Plus", "Dot", "X", "Circle", "Clear"};
        for (int i = 0; i < names.length; i++) {
            final String n = names[i];
            addDrawableChild(ButtonWidget.builder(Text.literal(n), b -> module.preset(n))
                    .dimensions(sx + (i % 3) * 64, gy + 130 + (i / 3) * 24, 60, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(sx, gy + 190, 190, 20).build());
    }

    private int cellAt(double mx, double my) {
        int x = (int) ((mx - gx) / CELL), y = (int) ((my - gy) / CELL);
        if (mx < gx || my < gy || x < 0 || y < 0 || x >= N || y >= N) return -1;
        return y * N + x;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Draw.panel(ctx, gx - 8, gy - 28, gx + N * CELL + 8, gy + N * CELL + 8);
        Draw.panel(ctx, sx - 8, gy - 28, sx + 198, gy + 222);
        super.render(ctx, mouseX, mouseY, delta);

        ctx.drawTextWithShadow(textRenderer, "CROSSHAIR EDITOR", gx, gy - 18, 0xFFFFA500);
        ctx.drawTextWithShadow(textRenderer, "Left click paints, right click erases", sx, gy - 18, 0xFF888888);

        for (int y = 0; y < N; y++) {
            for (int x = 0; x < N; x++) {
                int px = gx + x * CELL, py = gy + y * CELL;
                ctx.fill(px, py, px + CELL, py + CELL, ((x + y) & 1) == 0 ? 0xFF1C1C1C : 0xFF232323);
                int v = module.cells[y * N + x];
                if (v > 0) ctx.fill(px + 1, py + 1, px + CELL - 1, py + CELL - 1,
                        ColorSetting.PALETTE[(v - 1) % ColorSetting.PALETTE.length]);
            }
        }
        int mid = gx + (N / 2) * CELL;
        ctx.fill(mid + CELL / 2, gy, mid + CELL / 2 + 1, gy + N * CELL, 0x40FFFFFF);
        ctx.fill(gx, gy + (N / 2) * CELL + CELL / 2, gx + N * CELL, gy + (N / 2) * CELL + CELL / 2 + 1, 0x40FFFFFF);

        // palette
        ctx.drawTextWithShadow(textRenderer, "COLOUR", sx, gy, 0xFF9AA5B1);
        for (int i = 0; i < ColorSetting.PALETTE.length; i++) {
            int px = sx + (i % 4) * 30, py = gy + 14 + (i / 4) * 30;
            ctx.fill(px - 2, py - 2, px + 26, py + 26, brush == i + 1 ? 0xFFFFFFFF : 0xFF2A2A2A);
            ctx.fill(px, py, px + 24, py + 24, ColorSetting.PALETTE[i]);
        }
        int ey = gy + 78;
        ctx.fill(sx - 2, ey - 2, sx + 62, ey + 20, brush == 0 ? 0xFFFFFFFF : 0xFF2A2A2A);
        ctx.fill(sx, ey, sx + 60, ey + 18, 0xFF181818);
        ctx.drawTextWithShadow(textRenderer, "Eraser", sx + 12, ey + 5, 0xFFFFFFFF);

        // live preview at the real in-game size
        ctx.drawTextWithShadow(textRenderer, "PREVIEW", sx + 100, ey + 5, 0xFF9AA5B1);
        ctx.fill(sx + 96, gy + 14 + 0, sx + 96, gy + 14, 0);
        int pcx = sx + 140, pcy = gy + 40;
        ctx.fill(pcx - 36, pcy - 30, pcx + 36, pcy + 30, 0xFF2D4A2D);
        module.draw(ctx, pcx, pcy, Math.min(2, module.scaleValue()), module.alpha());
    }

    private void paint(double mx, double my, int button) {
        int i = cellAt(mx, my);
        if (i < 0) return;
        module.cells[i] = button == 1 ? 0 : brush;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        double mx = click.x(), my = click.y();
        if (cellAt(mx, my) >= 0) { paint(mx, my, click.button()); return true; }
        if (click.button() == 0) {
            for (int i = 0; i < ColorSetting.PALETTE.length; i++) {
                int px = sx + (i % 4) * 30, py = gy + 14 + (i / 4) * 30;
                if (mx >= px && mx < px + 24 && my >= py && my < py + 24) { brush = i + 1; return true; }
            }
            int ey = gy + 78;
            if (mx >= sx && mx < sx + 60 && my >= ey && my < ey + 18) { brush = 0; return true; }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (cellAt(click.x(), click.y()) >= 0) { paint(click.x(), click.y(), click.button()); return true; }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override public void close() { if (client != null) client.setScreen(parent); }
    @Override public void removed() { Config.save(FrankuOGClient.MODULES); }
}
