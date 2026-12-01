package com.frankuog.client.gui;

import com.frankuog.client.Config;
import com.frankuog.client.FrankuOGClient;
import com.frankuog.client.module.Module;
import com.frankuog.client.setting.BooleanSetting;
import com.frankuog.client.setting.ColorSetting;
import com.frankuog.client.setting.NumberSetting;
import com.frankuog.client.setting.Setting;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;

/** Left-click a module to toggle it, right-click to show its settings. */
public class ClickGuiScreen extends Screen {
    private static final int W = 190, HEAD = 24, MROW = 18, SROW = 16;
    private static final int MODULE_ROW = 0, SETTING_ROW = 1, EDIT_ROW = 2;

    private record Row(int type, Module module, Setting setting, int y, int h) {}

    private Module expanded;
    private NumberSetting dragging;
    private int top;

    public ClickGuiScreen() { super(Text.literal("FrankuOG Client")); }

    private List<Row> layout() {
        int total = HEAD + MROW;
        for (Module m : FrankuOGClient.MODULES.all()) {
            total += MROW;
            if (m == expanded) total += m.getSettings().size() * SROW;
        }
        top = Math.max(4, (height - total) / 2);
        int y = top + HEAD;
        List<Row> rows = new ArrayList<>();
        for (Module m : FrankuOGClient.MODULES.all()) {
            rows.add(new Row(MODULE_ROW, m, null, y, MROW));
            y += MROW;
            if (m == expanded) {
                for (Setting s : m.getSettings()) {
                    rows.add(new Row(SETTING_ROW, m, s, y, SROW));
                    y += SROW;
                }
            }
        }
        rows.add(new Row(EDIT_ROW, null, null, y, MROW));
        return rows;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        List<Row> rows = layout();
        int x = width / 2 - W / 2;

        ctx.fill(x, top, x + W, top + HEAD, 0xFFE8890C);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, FrankuOGClient.LOGO, x + 4, top + 4, 0f, 0f, 16, 16, 64, 64, 64, 64);
        ctx.drawTextWithShadow(textRenderer, "FrankuOG Client", x + 26, top + 8, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "R-click = settings", x + W - 92, top + 8, 0xFFFFE0B0);

        for (Row r : rows) {
            boolean hover = mouseX >= x && mouseX < x + W && mouseY >= r.y() && mouseY < r.y() + r.h();
            switch (r.type()) {
                case MODULE_ROW -> {
                    Module m = r.module();
                    int bg = m.isEnabled() ? 0xE02E8B3A : (hover ? 0xE0404040 : 0xE0202020);
                    ctx.fill(x, r.y(), x + W, r.y() + r.h(), bg);
                    ctx.drawTextWithShadow(textRenderer, m.getName(), x + 6, r.y() + 5, 0xFFFFFFFF);
                    if (!m.getSettings().isEmpty()) {
                        ctx.drawTextWithShadow(textRenderer, m == expanded ? "v" : ">", x + W - 12, r.y() + 5, 0xFFBBBBBB);
                    }
                }
                case SETTING_ROW -> renderSetting(ctx, r, x, hover);
                default -> {
                    ctx.fill(x, r.y(), x + W, r.y() + r.h(), hover ? 0xE0C8780A : 0xE0A8650A);
                    ctx.drawTextWithShadow(textRenderer, "Edit HUD Layout...", x + 6, r.y() + 5, 0xFFFFFFFF);
                }
            }
        }
    }

    private void renderSetting(DrawContext ctx, Row r, int x, boolean hover) {
        Setting s = r.setting();
        ctx.fill(x, r.y(), x + W, r.y() + r.h(), hover ? 0xE0303030 : 0xE0181818);
        int ty = r.y() + 4;
        if (s instanceof BooleanSetting b) {
            ctx.drawTextWithShadow(textRenderer, s.getName() + ": " + (b.get() ? "ON" : "OFF"),
                    x + 12, ty, b.get() ? 0xFF55FF55 : 0xFFFF5555);
        } else if (s instanceof NumberSetting n) {
            int fill = (int) ((W - 12) * n.fraction());
            ctx.fill(x + 6, r.y() + 1, x + 6 + fill, r.y() + r.h() - 1, 0xE0E8890C);
            ctx.drawTextWithShadow(textRenderer, s.getName() + ": " + n.display(), x + 12, ty, 0xFFFFFFFF);
        } else if (s instanceof ColorSetting c) {
            ctx.drawTextWithShadow(textRenderer, s.getName(), x + 12, ty, 0xFFFFFFFF);
            ctx.fill(x + W - 24, r.y() + 3, x + W - 8, r.y() + r.h() - 3, c.get());
        }
    }

    private void setSlider(NumberSetting n, double mouseX) {
        int x = width / 2 - W / 2 + 6;
        n.setFraction((mouseX - x) / (double) (W - 12));
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int x = width / 2 - W / 2;
        if (click.x() >= x && click.x() < x + W) {
            for (Row r : layout()) {
                if (click.y() < r.y() || click.y() >= r.y() + r.h()) continue;
                int btn = click.button();
                switch (r.type()) {
                    case MODULE_ROW -> {
                        if (btn == 0) r.module().toggle();
                        else if (btn == 1 && !r.module().getSettings().isEmpty()) {
                            expanded = (expanded == r.module()) ? null : r.module();
                        }
                    }
                    case SETTING_ROW -> {
                        Setting s = r.setting();
                        if (s instanceof BooleanSetting b) b.toggle();
                        else if (s instanceof ColorSetting c) c.cycle();
                        else if (s instanceof NumberSetting n) { dragging = n; setSlider(n, click.x()); }
                    }
                    default -> { if (client != null) client.setScreen(new HudEditorScreen(this)); }
                }
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragging != null) { setSlider(dragging, click.x()); return true; }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = null;
        return super.mouseReleased(click);
    }

    @Override
    public void removed() { Config.save(FrankuOGClient.MODULES); }
}
