package com.frankuog.client.gui;

import com.frankuog.client.Config;
import com.frankuog.client.FrankuOGClient;
import com.frankuog.client.util.Draw;
import com.frankuog.client.module.WaypointsModule;
import com.frankuog.client.module.WaypointsModule.Waypoint;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** List of waypoints on the left; name, color and position of the selected one on the right. */
public class WaypointsScreen extends Screen {
    private static final int ORANGE = 0xFFE8890C;
    private static final int[] COLORS = {
            0xFFFF4D00, 0xFFFFD700, 0xFF3DFF1F, 0xFF00FFEE,
            0xFF1A6EEB, 0xFFFF3F6F, 0xFFFF1744, 0xFFFFFFFF };

    private final Screen parent;
    private final WaypointsModule module;
    private int sel = 0;
    private double scroll;
    private boolean updating;
    private TextFieldWidget nameField;
    private int rx, rw;

    public WaypointsScreen(Screen parent, WaypointsModule module) {
        super(Text.literal("Waypoints"));
        this.parent = parent;
        this.module = module;
    }

    private Waypoint cur() { return sel >= 0 && sel < module.points.size() ? module.points.get(sel) : null; }

    @Override
    protected void init() {
        rx = 184;
        rw = Math.max(220, Math.min(width - rx - 20, 400));
        nameField = new TextFieldWidget(textRenderer, rx, 80, rw, 18, Text.literal("Name"));
        nameField.setMaxLength(24);
        nameField.setChangedListener(s -> { if (!updating && cur() != null) cur().name = s; });
        addDrawableChild(nameField);

        addDrawableChild(ButtonWidget.builder(Text.literal("+ Add Here"), b -> {
            if (client != null && client.player != null) {
                module.addHere(client);
                sel = module.points.size() - 1;
                sync();
            }
        }).dimensions(20, height - 44, 150, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(rx, height - 44, rw / 2 - 6, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Delete"), b -> {
            if (cur() != null) {
                module.points.remove(sel);
                sel = Math.min(sel, module.points.size() - 1);
                sync();
            }
        }).dimensions(rx + rw / 2 + 6, height - 44, rw / 2 - 6, 20).build());
        sync();
    }

    private void sync() {
        updating = true;
        Waypoint w = cur();
        nameField.setText(w == null ? "" : w.name);
        nameField.setVisible(w != null);
        updating = false;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Draw.panel(ctx, 20, 40, 170, height - 54);
        Draw.panel(ctx, rx - 8, 40, rx + rw + 8, height - 54);
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, FrankuOGClient.LOGO, 20, 10, 0f, 0f, 22, 22, 64, 64, 64, 64);
        ctx.drawTextWithShadow(textRenderer, "FRANKUOG WAYPOINTS", 48, 17, 0xFFFFA500);

        ctx.drawTextWithShadow(textRenderer, "SAVED", 28, 46, 0xFFFFA500);
        ctx.enableScissor(20, 58, 170, height - 54);
        for (int i = 0; i < module.points.size(); i++) {
            Waypoint w = module.points.get(i);
            int y = 62 + i * 28 - (int) scroll;
            boolean s = i == sel;
            ctx.fill(26, y, 164, y + 24, s ? ORANGE : 0xFF2A2A2A);
            ctx.fill(27, y + 1, 163, y + 23, s ? 0xFF2A1A08 : 0xFF181818);
            ctx.fill(33, y + 7, 43, y + 17, w.color | 0xFF000000);
            ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(w.name, 108), 50, y + 8, 0xFFFFFFFF);
        }
        ctx.disableScissor();

        ctx.drawTextWithShadow(textRenderer, "WAYPOINT", rx, 46, 0xFFFFA500);
        Waypoint w = cur();
        if (w == null) {
            ctx.drawTextWithShadow(textRenderer, "Click \"+ Add Here\" (or press B in game).", rx, 70, 0xFF888888);
            return;
        }
        ctx.drawTextWithShadow(textRenderer, "NAME", rx, 68, 0xFF9AA5B1);
        ctx.drawTextWithShadow(textRenderer, "COLOUR", rx, 108, 0xFF9AA5B1);
        for (int i = 0; i < COLORS.length; i++) {
            int x = rx + i * 28;
            boolean on = (w.color | 0xFF000000) == COLORS[i];
            ctx.fill(x - 2, 118, x + 24, 144, on ? 0xFFFFFFFF : 0xFF222222);
            ctx.fill(x, 120, x + 22, 142, COLORS[i]);
        }
        ctx.drawTextWithShadow(textRenderer, String.format("X %.0f   Y %.0f   Z %.0f", w.x, w.y, w.z), rx, 158, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "Dimension: " + w.dim, rx, 172, 0xFF888888);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        if (click.button() != 0) return false;
        double mx = click.x(), my = click.y();
        if (mx >= 26 && mx < 164 && my >= 58 && my < height - 54) {
            for (int i = 0; i < module.points.size(); i++) {
                int y = 62 + i * 28 - (int) scroll;
                if (my >= y && my < y + 24) { sel = i; sync(); return true; }
            }
        }
        Waypoint w = cur();
        if (w == null) return false;
        for (int i = 0; i < COLORS.length; i++) {
            int x = rx + i * 28;
            if (mx >= x && mx < x + 22 && my >= 120 && my < 142) { w.color = COLORS[i]; return true; }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double h, double v) {
        double max = Math.max(0, module.points.size() * 28 - (height - 54 - 62));
        scroll = Math.max(0, Math.min(scroll - v * 20, max));
        return true;
    }

    @Override public void close() { if (client != null) client.setScreen(parent); }
    @Override public void removed() { Config.save(FrankuOGClient.MODULES); }
}
