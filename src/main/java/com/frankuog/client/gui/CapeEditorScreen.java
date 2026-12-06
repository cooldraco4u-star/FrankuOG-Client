package com.frankuog.client.gui;

import com.frankuog.client.Config;
import com.frankuog.client.FrankuOGClient;
import com.frankuog.client.cape.CapeManager;
import com.frankuog.client.cape.CustomCapes;
import com.frankuog.client.util.Draw;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.text.Text;
import java.util.ArrayDeque;

/** Draw your own cape: a 10x16 pixel canvas (the back of the cape). Saved as a PNG and ready to wear. */
public class CapeEditorScreen extends Screen {
    private static final int W = 10, H = 16, CELL = 14, ORANGE = 0xFFE8890C;
    private static final int[] PRESETS = {
            0xFFFF0000, 0xFFFF8000, 0xFFFFD000, 0xFF50E050, 0xFF00C0C0, 0xFF2080FF, 0xFF8040FF, 0xFFFF50C0,
            0xFFFFFFFF, 0xFFC0C0C0, 0xFF808080, 0xFF404040, 0xFF000000, 0xFF8B4513, 0xFFFFB080, 0xFF5C3A1E };
    private static final String[] TOOLS = {"Pencil", "Eraser", "Fill", "Picker"};

    private final Screen parent;
    private final String editId;
    private final int[] px = new int[W * H];
    private int color = 0xFFFF8A00;
    private int tool = 0;
    private int dragSlider = -1;
    private String message = "";
    private TextFieldWidget nameField;
    private int gx, gy, sx;

    public CapeEditorScreen(Screen parent, String editId) {
        super(Text.literal("Cape Editor"));
        this.parent = parent;
        this.editId = editId;
        int[] loaded = editId == null ? null : CustomCapes.readPanel(editId);
        if (loaded != null) System.arraycopy(loaded, 0, px, 0, px.length);
        else for (int y = 0; y < H; y++) {
            int r = 255, g = 150 - y * 6, b = 20 + y * 2;
            for (int x = 0; x < W; x++) px[y * W + x] = 0xFF000000 | (r << 16) | (g << 8) | b;
        }
    }

    @Override
    protected void init() {
        gx = 34;
        gy = 66;
        sx = gx + W * CELL + 44;

        for (int i = 0; i < TOOLS.length; i++) {
            final int t = i;
            addDrawableChild(ButtonWidget.builder(Text.literal(TOOLS[i]), b -> tool = t)
                    .dimensions(sx + (i % 2) * 70, gy + (i / 2) * 24, 66, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Clear"), b -> java.util.Arrays.fill(px, 0))
                .dimensions(sx + 140, gy, 66, 20).build());

        nameField = new TextFieldWidget(textRenderer, sx, gy + 214, 206, 18, Text.literal("Name"));
        nameField.setMaxLength(20);
        nameField.setText(editId == null ? "" : CustomCapes.displayName(editId));
        addDrawableChild(nameField);

        addDrawableChild(ButtonWidget.builder(Text.literal("Save & Wear"), b -> save())
                .dimensions(sx, gy + 240, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Cancel"), b -> close())
                .dimensions(sx + 106, gy + 240, 100, 20).build());
    }

    // ---------- saving ----------
    private void save() {
        String name = nameField.getText().trim();
        String id = editId != null && name.equals(CustomCapes.displayName(editId)) ? editId : CustomCapes.idFor(name.isEmpty() ? "cape" : name);
        if (editId == null || !id.equals(editId)) {                 // pick a free name for a new cape
            String base = id; int n = 2;
            while (CustomCapes.fileExists(id)) id = base + n++;
        }
        long r = 0, g = 0, b = 0; int count = 0;
        for (int p : px) {
            if (((p >>> 24) & 255) < 128) continue;
            r += (p >> 16) & 255; g += (p >> 8) & 255; b += p & 255; count++;
        }
        int ar = count == 0 ? 90 : (int) (r / count), ag = count == 0 ? 90 : (int) (g / count), ab = count == 0 ? 90 : (int) (b / count);

        NativeImage img = new NativeImage(64, 32, true);
        img.fillRect(0, 0, 64, 32, 0);
        for (int y = 0; y <= 16; y++) for (int x = 0; x < 22; x++) img.setColorArgb(x, y, shade(ar, ag, ab, 0.85f));
        for (int y = 1; y <= 16; y++) for (int x = 12; x <= 21; x++) img.setColorArgb(x, y, shade(ar, ag, ab, 0.7f));
        for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) {
            int p = px[y * W + x];
            if (((p >>> 24) & 255) >= 128) img.setColorArgb(1 + x, 1 + y, p | 0xFF000000);
        }
        for (int y = 0; y < 23; y++) for (int x = 22; x < 64; x++) img.setColorArgb(x, y, shade(ar, ag, ab, 1.0f - y * 0.018f));

        try {
            CustomCapes.save(id, img);
            CapeManager.selected = id;
            Config.save(FrankuOGClient.MODULES);
            close();
        } catch (Exception e) {
            message = "Could not save the cape.";
            FrankuOGClient.LOGGER.warn("Cape save failed", e);
        }
    }

    private static int shade(int r, int g, int b, float f) {
        return 0xFF000000 | ((int) Math.min(255, r * f) << 16) | ((int) Math.min(255, g * f) << 8) | (int) Math.min(255, b * f);
    }

    // ---------- rendering ----------
    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Draw.panel(ctx, gx - 14, 44, gx + W * CELL + 14, gy + H * CELL + 14);
        Draw.panel(ctx, sx - 12, 44, sx + 220, gy + 272);
        super.render(ctx, mouseX, mouseY, delta);

        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, FrankuOGClient.LOGO, 20, 8, 0f, 0f, 26, 26, 64, 64, 64, 64);
        ctx.drawTextWithShadow(textRenderer, "CAPE EDITOR", 54, 17, 0xFFFFA500);
        ctx.drawTextWithShadow(textRenderer, "BACK OF THE CAPE", gx, 52, 0xFF9AA5B1);

        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                int cx = gx + x * CELL, cy = gy + y * CELL;
                ctx.fill(cx, cy, cx + CELL, cy + CELL, ((x + y) & 1) == 0 ? 0xFF1C1C1C : 0xFF262626);
                int p = px[y * W + x];
                if (((p >>> 24) & 255) >= 128) ctx.fill(cx, cy, cx + CELL, cy + CELL, p);
            }
        }

        // current tool and colour
        ctx.drawTextWithShadow(textRenderer, "Tool: " + TOOLS[tool], sx, gy + 52, ORANGE);
        ctx.fill(sx + 140, gy + 50, sx + 206, gy + 70, 0xFF000000);
        ctx.fill(sx + 141, gy + 51, sx + 205, gy + 69, color);

        String[] ch = {"R", "G", "B"};
        for (int i = 0; i < 3; i++) {
            int y = gy + 78 + i * 20;
            int v = (color >> (16 - 8 * i)) & 255;
            ctx.drawTextWithShadow(textRenderer, ch[i], sx, y + 3, 0xFFFFFFFF);
            ctx.fill(sx + 14, y + 6, sx + 14 + 150, y + 10, 0xFF333333);
            ctx.fill(sx + 14, y + 6, sx + 14 + (int) (150 * v / 255.0), y + 10, ORANGE);
            int kx = sx + 14 + (int) (150 * v / 255.0);
            ctx.fill(kx - 3, y + 2, kx + 3, y + 14, 0xFFFFFFFF);
            ctx.drawTextWithShadow(textRenderer, String.valueOf(v), sx + 172, y + 3, 0xFFAAAAAA);
        }

        ctx.drawTextWithShadow(textRenderer, "COLOURS", sx, gy + 142, 0xFF9AA5B1);
        for (int i = 0; i < PRESETS.length; i++) {
            int x = sx + (i % 8) * 26, y = gy + 156 + (i / 8) * 26;
            ctx.fill(x - 1, y - 1, x + 23, y + 23, color == PRESETS[i] ? 0xFFFFFFFF : 0xFF2C303C);
            ctx.fill(x, y, x + 22, y + 22, PRESETS[i]);
        }
        ctx.drawTextWithShadow(textRenderer, "NAME", sx, gy + 204, 0xFF9AA5B1);
        if (!message.isEmpty()) ctx.drawTextWithShadow(textRenderer, message, sx, gy + 266, 0xFFFF5555);
    }

    // ---------- input ----------
    private int cellAt(double mx, double my) {
        int x = (int) Math.floor((mx - gx) / CELL), y = (int) Math.floor((my - gy) / CELL);
        if (mx < gx || my < gy || x < 0 || y < 0 || x >= W || y >= H) return -1;
        return y * W + x;
    }

    private void apply(int cell) {
        if (cell < 0) return;
        switch (tool) {
            case 0 -> px[cell] = color;
            case 1 -> px[cell] = 0;
            case 2 -> fill(cell);
            default -> { if (((px[cell] >>> 24) & 255) >= 128) color = px[cell] | 0xFF000000; }
        }
    }

    private void fill(int start) {
        int target = px[start];
        if (target == color) return;
        ArrayDeque<Integer> q = new ArrayDeque<>();
        q.add(start);
        while (!q.isEmpty()) {
            int c = q.poll();
            if (px[c] != target) continue;
            px[c] = color;
            int x = c % W, y = c / W;
            if (x > 0) q.add(c - 1);
            if (x < W - 1) q.add(c + 1);
            if (y > 0) q.add(c - W);
            if (y < H - 1) q.add(c + W);
        }
    }

    private void setChannel(int i, double mx) {
        int v = (int) Math.max(0, Math.min(255, (mx - (sx + 14)) / 150.0 * 255));
        int shift = 16 - 8 * i;
        color = 0xFF000000 | (color & ~(255 << shift) & 0x00FFFFFF) | (v << shift);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        double mx = click.x(), my = click.y();
        int cell = cellAt(mx, my);
        if (cell >= 0) { apply(cell); return true; }
        for (int i = 0; i < 3; i++) {
            int y = gy + 78 + i * 20;
            if (mx >= sx + 10 && mx <= sx + 170 && my >= y && my < y + 16) { dragSlider = i; setChannel(i, mx); return true; }
        }
        for (int i = 0; i < PRESETS.length; i++) {
            int x = sx + (i % 8) * 26, y = gy + 156 + (i / 8) * 26;
            if (mx >= x && mx < x + 22 && my >= y && my < y + 22) { color = PRESETS[i]; return true; }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragSlider >= 0) { setChannel(dragSlider, click.x()); return true; }
        int cell = cellAt(click.x(), click.y());
        if (cell >= 0 && (tool == 0 || tool == 1)) { apply(cell); return true; }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragSlider = -1;
        return super.mouseReleased(click);
    }

    @Override public void close() { if (client != null) client.setScreen(parent); }
}
