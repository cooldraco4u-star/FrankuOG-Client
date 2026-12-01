package com.frankuog.client.gui;

import com.frankuog.client.Config;
import com.frankuog.client.FrankuOGClient;
import com.frankuog.client.module.Module;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Drag HUD elements around. Press Esc or Done to save. */
public class HudEditorScreen extends Screen {
    private final Screen parent;
    private Module dragged;
    private int offX, offY;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("HUD Editor"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset Positions"), b -> {
            for (Module m : FrankuOGClient.MODULES.all()) m.resetPosition();
        }).dimensions(width / 2 - 105, height - 28, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(width / 2 + 5, height - 28, 100, 20).build());
    }

    /** {x, y, w, h} of a module's box, or null if it has nothing to show. */
    private int[] rect(Module m) {
        if (!m.isEnabled() || !m.hasHud()) return null;
        m.ensurePlaced(width, height);
        int w = m.getHudWidth(client), h = m.getHudHeight(client);
        if (w <= 0 || h <= 0) return null;
        return new int[]{ m.clampX(width, w), m.clampY(height, h), w, h };
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        String hint = "Drag elements to move them. Esc / Done to save.";
        ctx.drawTextWithShadow(textRenderer, hint, width / 2 - textRenderer.getWidth(hint) / 2, 10, 0xFFFFFFFF);

        for (Module m : FrankuOGClient.MODULES.all()) {
            int[] r = rect(m);
            if (r == null) continue;
            int color = (m == dragged) ? 0xFFFFA500 : 0xFF55FF55;
            ctx.fill(r[0] - 2, r[1] - 2, r[0] + r[2] + 2, r[1] + r[3] + 2, 0x40000000);
            ctx.fill(r[0] - 2, r[1] - 2, r[0] + r[2] + 2, r[1] - 1, color);
            ctx.fill(r[0] - 2, r[1] + r[3] + 1, r[0] + r[2] + 2, r[1] + r[3] + 2, color);
            ctx.fill(r[0] - 2, r[1] - 2, r[0] - 1, r[1] + r[3] + 2, color);
            ctx.fill(r[0] + r[2] + 1, r[1] - 2, r[0] + r[2] + 2, r[1] + r[3] + 2, color);
            m.renderHud(ctx, client, r[0], r[1]);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        if (click.button() != 0) return false;
        var mods = FrankuOGClient.MODULES.all();
        for (int i = mods.size() - 1; i >= 0; i--) {
            Module m = mods.get(i);
            int[] r = rect(m);
            if (r == null) continue;
            if (click.x() >= r[0] - 2 && click.x() < r[0] + r[2] + 2
                    && click.y() >= r[1] - 2 && click.y() < r[1] + r[3] + 2) {
                dragged = m;
                offX = (int) click.x() - r[0];
                offY = (int) click.y() - r[1];
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragged != null) {
            int w = dragged.getHudWidth(client), h = dragged.getHudHeight(client);
            int nx = Math.max(0, Math.min((int) click.x() - offX, width - w));
            int ny = Math.max(0, Math.min((int) click.y() - offY, height - h));
            // light snapping to screen edges and horizontal centre
            if (nx < 5) nx = 0;
            if (nx > width - w - 5) nx = width - w;
            if (ny < 5) ny = 0;
            if (ny > height - h - 5) ny = height - h;
            if (Math.abs(nx + w / 2 - width / 2) < 5) nx = width / 2 - w / 2;
            dragged.hudX = nx;
            dragged.hudY = ny;
            dragged.setPlaced(true);
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragged = null;
        return super.mouseReleased(click);
    }

    @Override
    public void close() { if (client != null) client.setScreen(parent); }

    @Override
    public void removed() { Config.save(FrankuOGClient.MODULES); }
}
