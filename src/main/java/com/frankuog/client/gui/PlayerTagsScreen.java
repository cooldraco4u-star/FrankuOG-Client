package com.frankuog.client.gui;

import com.frankuog.client.Config;
import com.frankuog.client.FrankuOGClient;
import com.frankuog.client.util.Draw;
import com.frankuog.client.module.PlayerTagsModule;
import com.frankuog.client.module.PlayerTagsModule.TagPlayer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Editor for Player Tags: a player list on the left, settings for the selected player on the right. */
public class PlayerTagsScreen extends Screen {
    private static final int ORANGE = 0xFFE8890C;
    private static final int[] COLORS = {
            0xFFFF4D00, 0xFFFFD700, 0xFF3DFF1F, 0xFF00FFEE,
            0xFF1A6EEB, 0xFFFF3F6F, 0xFFFF1744, 0xFFFFFFFF };
    private static final String[] ROW_NAMES = {"Size", "Height Offset", "Background Opacity", "Big Tag Distance"};
    private static final double[] MIN = {0.5, -30, 0, 1};
    private static final double[] MAX = {3.0, 60, 100, 64};
    private static final double[] STEP = {0.1, 1, 5, 1};
    private static final int ROW_Y0 = 148, ROW_H = 22, ROW_GAP = 3, LIST_ROW = 24;

    private final Screen parent;
    private final PlayerTagsModule module;
    private int sel = 0;
    private double listScroll;
    private int dragRow = -1;
    private boolean updating;
    private TextFieldWidget nameField, labelField;
    private int rx, rw;

    public PlayerTagsScreen(Screen parent, PlayerTagsModule module) {
        super(Text.literal("Player Tags"));
        this.parent = parent;
        this.module = module;
    }

    private TagPlayer cur() {
        return (sel >= 0 && sel < module.players.size()) ? module.players.get(sel) : null;
    }

    @Override
    protected void init() {
        rx = 184;
        rw = Math.max(240, Math.min(width - rx - 20, 460));

        nameField = new TextFieldWidget(textRenderer, rx, 76, rw / 2 - 6, 18, Text.literal("Username"));
        nameField.setMaxLength(32);
        nameField.setChangedListener(s -> { if (!updating && cur() != null) cur().name = s.trim(); });
        labelField = new TextFieldWidget(textRenderer, rx + rw / 2 + 6, 76, rw / 2 - 6, 18, Text.literal("Label"));
        labelField.setMaxLength(32);
        labelField.setChangedListener(s -> { if (!updating && cur() != null) cur().label = s; });
        addDrawableChild(nameField);
        addDrawableChild(labelField);

        addDrawableChild(ButtonWidget.builder(Text.literal("+ New Player"), b -> {
            TagPlayer t = new TagPlayer();
            t.color = COLORS[module.players.size() % COLORS.length];
            module.players.add(t);
            sel = module.players.size() - 1;
            syncFields();
            setFocused(nameField);
        }).dimensions(20, height - 44, 150, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> close())
                .dimensions(rx, height - 44, rw / 2 - 6, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Delete"), b -> {
            if (cur() != null) {
                module.players.remove(sel);
                sel = Math.min(sel, module.players.size() - 1);
                syncFields();
            }
        }).dimensions(rx + rw / 2 + 6, height - 44, rw / 2 - 6, 20).build());

        syncFields();
    }

    private void syncFields() {
        updating = true;
        TagPlayer t = cur();
        nameField.setText(t == null ? "" : t.name);
        labelField.setText(t == null ? "" : t.label);
        nameField.setVisible(t != null);
        labelField.setVisible(t != null);
        updating = false;
    }

    // ---- row values ----
    private double get(TagPlayer t, int i) {
        return switch (i) { case 0 -> t.size; case 1 -> t.offset; case 2 -> t.opacity; default -> t.distance; };
    }
    private void set(TagPlayer t, int i, double v) {
        v = Math.max(MIN[i], Math.min(MAX[i], Math.round(v / STEP[i]) * STEP[i]));
        v = Math.round(v * 100) / 100.0;
        switch (i) { case 0 -> t.size = v; case 1 -> t.offset = v; case 2 -> t.opacity = v; default -> t.distance = v; }
    }
    private String text(TagPlayer t, int i) {
        double v = get(t, i);
        return switch (i) {
            case 0 -> String.format("%.1fx", v);
            case 1 -> (v >= 0 ? "+" : "") + (int) v + " px";
            case 2 -> (int) v + "%";
            default -> (int) v + " blocks";
        };
    }
    private int rowY(int i) { return ROW_Y0 + i * (ROW_H + ROW_GAP); }

    // ---- rendering ----
    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Draw.panel(ctx, 20, 40, 170, height - 54);
        Draw.panel(ctx, rx - 8, 40, rx + rw + 8, height - 54);
        super.render(ctx, mouseX, mouseY, delta);

        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, FrankuOGClient.LOGO, 20, 10, 0f, 0f, 22, 22, 64, 64, 64, 64);
        ctx.drawTextWithShadow(textRenderer, "FRANKUOG PLAYER TAGS", 48, 17, 0xFFFFA500);
        String hint = "Esc / Save to finish";
        ctx.drawTextWithShadow(textRenderer, hint, width - 20 - textRenderer.getWidth(hint), 17, 0xFF888888);

        // left list
        ctx.drawTextWithShadow(textRenderer, "TEAM", 28, 46, 0xFFFFA500);
        ctx.enableScissor(20, 58, 170, height - 54);
        for (int i = 0; i < module.players.size(); i++) {
            TagPlayer t = module.players.get(i);
            int y = 62 + i * (LIST_ROW + 4) - (int) listScroll;
            boolean selected = i == sel;
            ctx.fill(26, y, 164, y + LIST_ROW, selected ? ORANGE : 0xFF2A2A2A);
            ctx.fill(27, y + 1, 163, y + LIST_ROW - 1, selected ? 0xFF2A1A08 : 0xFF181818);
            ctx.fill(33, y + 7, 43, y + 17, t.color | 0xFF000000);
            String n = t.name.isEmpty() ? "(empty)" : t.name;
            ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(n, 108), 50, y + 8, 0xFFFFFFFF);
        }
        ctx.disableScissor();

        // right panel
        ctx.drawTextWithShadow(textRenderer, "PLAYER SETTINGS", rx, 46, 0xFFFFA500);

        TagPlayer t = cur();
        if (t == null) {
            ctx.drawTextWithShadow(textRenderer, "Click \"+ New Player\" to add someone.", rx, 70, 0xFF888888);
            return;
        }
        ctx.drawTextWithShadow(textRenderer, "USERNAME", rx, 64, 0xFF9AA5B1);
        ctx.drawTextWithShadow(textRenderer, "LABEL (OPTIONAL)", rx + rw / 2 + 6, 64, 0xFF9AA5B1);
        ctx.drawTextWithShadow(textRenderer, "COLOUR", rx, 102, 0xFF9AA5B1);

        for (int i = 0; i < COLORS.length; i++) {
            int x = rx + i * 28, y = 114;
            boolean on = (t.color | 0xFF000000) == COLORS[i];
            ctx.fill(x - 2, y - 2, x + 24, y + 24, on ? 0xFFFFFFFF : 0xFF222222);
            ctx.fill(x, y, x + 22, y + 22, COLORS[i]);
        }

        for (int i = 0; i < 4; i++) {
            int y = rowY(i);
            double f = (get(t, i) - MIN[i]) / (MAX[i] - MIN[i]);
            ctx.fill(rx, y, rx + rw, y + ROW_H, 0xFF202020);
            ctx.fill(rx, y, rx + (int) (rw * f), y + ROW_H, 0x60E8890C);
            ctx.drawTextWithShadow(textRenderer, ROW_NAMES[i].toUpperCase(), rx + 8, y + 7, 0xFFFFFFFF);
            String v = text(t, i);
            ctx.drawTextWithShadow(textRenderer, v, rx + rw - 8 - textRenderer.getWidth(v), y + 7, 0xFFFFA500);
        }
        int y = rowY(4);
        ctx.fill(rx, y, rx + rw, y + ROW_H, 0xFF202020);
        ctx.drawTextWithShadow(textRenderer, "TEXT SHADOW", rx + 8, y + 7, 0xFFFFFFFF);
        ctx.fill(rx + rw - 40, y + 4, rx + rw - 8, y + ROW_H - 4, t.shadow ? ORANGE : 0xFF444444);
        int knob = t.shadow ? rx + rw - 22 : rx + rw - 40;
        ctx.fill(knob, y + 5, knob + 14, y + ROW_H - 5, 0xFFFFFFFF);
    }

    // ---- input ----
    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        if (click.button() != 0) return false;
        double mx = click.x(), my = click.y();

        if (mx >= 26 && mx < 164 && my >= 58 && my < height - 54) {
            for (int i = 0; i < module.players.size(); i++) {
                int y = 62 + i * (LIST_ROW + 4) - (int) listScroll;
                if (my >= y && my < y + LIST_ROW) { sel = i; syncFields(); return true; }
            }
        }

        TagPlayer t = cur();
        if (t == null) return false;

        for (int i = 0; i < COLORS.length; i++) {
            int x = rx + i * 28;
            if (mx >= x && mx < x + 22 && my >= 114 && my < 136) { t.color = COLORS[i]; return true; }
        }
        for (int i = 0; i < 4; i++) {
            int y = rowY(i);
            if (mx >= rx && mx < rx + rw && my >= y && my < y + ROW_H) {
                dragRow = i;
                dragTo(t, mx);
                return true;
            }
        }
        int y = rowY(4);
        if (mx >= rx && mx < rx + rw && my >= y && my < y + ROW_H) { t.shadow = !t.shadow; return true; }
        return false;
    }

    private void dragTo(TagPlayer t, double mx) {
        double f = Math.max(0, Math.min(1, (mx - rx) / rw));
        set(t, dragRow, MIN[dragRow] + f * (MAX[dragRow] - MIN[dragRow]));
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragRow >= 0 && cur() != null) { dragTo(cur(), click.x()); return true; }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragRow = -1;
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (mouseX < 170) {
            double max = Math.max(0, module.players.size() * (LIST_ROW + 4) - (height - 54 - 62));
            listScroll = Math.max(0, Math.min(listScroll - verticalAmount * 20, max));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void close() { if (client != null) client.setScreen(parent); }

    @Override
    public void removed() { Config.save(FrankuOGClient.MODULES); }
}
