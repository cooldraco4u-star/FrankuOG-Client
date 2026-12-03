package com.frankuog.client.gui;

import com.frankuog.client.Config;
import com.frankuog.client.FrankuOGClient;
import com.frankuog.client.module.Category;
import com.frankuog.client.module.Module;
import com.frankuog.client.setting.BooleanSetting;
import com.frankuog.client.setting.ColorSetting;
import com.frankuog.client.setting.NumberSetting;
import com.frankuog.client.setting.Setting;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;

/** Module menu: a grid of cards. Click a card to toggle, click the gear for its settings. */
public class ClickGuiScreen extends Screen {
    private static final int CW = 112, CH = 72, GAP = 8, SROW = 18, PW = 220;
    private static final int ORANGE = 0xFFE8890C;
    private static final String[] TAB_NAMES = {"All", "HUD", "Visual", "Movement"};
    private static final Category[] TAB_CATS = {null, Category.HUD, Category.VISUAL, Category.MOVEMENT};

    private int tab = 0;
    private String query = "";
    private TextFieldWidget search;
    private double scroll;
    private Module settingsFor;
    private NumberSetting dragging;
    private int cols, gridX, gridY, gridW, gridH;

    public ClickGuiScreen() { super(Text.literal("FrankuOG Client")); }

    @Override
    protected void init() {
        cols = Math.max(1, Math.min(5, (width - 40 + GAP) / (CW + GAP)));
        gridW = cols * CW + (cols - 1) * GAP;
        gridX = (width - gridW) / 2;
        gridY = 56;
        gridH = height - gridY - 12;

        search = new TextFieldWidget(textRenderer, gridX + gridW - 130, 14, 130, 18, Text.literal("Search"));
        search.setChangedListener(s -> { query = s.toLowerCase(); scroll = 0; });
        addDrawableChild(search);
        addDrawableChild(ButtonWidget.builder(Text.literal("Edit HUD"),
                b -> client.setScreen(new HudEditorScreen(this)))
                .dimensions(gridX + gridW - 130 - 74, 14, 70, 18).build());
    }

    // ---------- layout helpers ----------
    private List<Module> visible() {
        List<Module> out = new ArrayList<>();
        for (Module m : FrankuOGClient.MODULES.all()) {
            if (TAB_CATS[tab] != null && m.category() != TAB_CATS[tab]) continue;
            if (!query.isEmpty() && !m.getName().toLowerCase().contains(query)) continue;
            out.add(m);
        }
        return out;
    }

    private int cardX(int i) { return gridX + (i % cols) * (CW + GAP); }
    private int cardY(int i) { return gridY + (i / cols) * (CH + GAP) - (int) scroll; }

    private double maxScroll(int count) {
        int rows = (count + cols - 1) / cols;
        return Math.max(0, rows * (CH + GAP) - GAP - gridH);
    }

    private int tabX(int i) {
        int x = gridX;
        for (int k = 0; k < i; k++) x += textRenderer.getWidth(TAB_NAMES[k]) + 18 + 4;
        return x;
    }
    private int tabW(int i) { return textRenderer.getWidth(TAB_NAMES[i]) + 18; }

    private int panelX() { return width / 2 - PW / 2; }
    private int panelH() { return 30 + (settingsFor.getSettings().size() + (settingsFor.hasEditor() ? 1 : 0)) * SROW + 8; }
    private int panelY() { return Math.max(8, (height - panelH()) / 2); }

    // ---------- rendering ----------
    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);

        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, FrankuOGClient.LOGO, gridX, 11, 0f, 0f, 22, 22, 64, 64, 64, 64);
        ctx.drawTextWithShadow(textRenderer, "FrankuOG Client", gridX + 28, 18, 0xFFFFA500);
        if (search.getText().isEmpty() && !search.isFocused()) {
            ctx.drawTextWithShadow(textRenderer, "Search...", search.getX() + 5, search.getY() + 5, 0xFF777777);
        }

        for (int i = 0; i < TAB_NAMES.length; i++) {
            int x = tabX(i), w = tabW(i);
            boolean sel = i == tab;
            ctx.fill(x, 38, x + w, 52, sel ? ORANGE : 0xC0202020);
            ctx.drawTextWithShadow(textRenderer, TAB_NAMES[i], x + 9, 41, 0xFFFFFFFF);
        }

        List<Module> list = visible();
        scroll = Math.max(0, Math.min(scroll, maxScroll(list.size())));

        ctx.enableScissor(gridX - 2, gridY, gridX + gridW + 2, gridY + gridH);
        for (int i = 0; i < list.size(); i++) {
            int x = cardX(i), y = cardY(i);
            if (y + CH < gridY || y > gridY + gridH) continue;
            drawCard(ctx, list.get(i), x, y, mouseX, mouseY);
        }
        ctx.disableScissor();

        if (settingsFor != null) drawPanel(ctx, mouseX, mouseY);
    }

    private void drawCard(DrawContext ctx, Module m, int x, int y, int mx, int my) {
        boolean hover = settingsFor == null && mx >= x && mx < x + CW && my >= y && my < y + CH;
        int border = m.isEnabled() ? ORANGE : 0xFF3A3A3A;
        ctx.fill(x, y, x + CW, y + CH, border);
        ctx.fill(x + 1, y + 1, x + CW - 1, y + CH - 1, hover ? 0xFF262626 : 0xFF1A1A1A);

        ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(m.getName(), CW - 12), x + 6, y + 6, 0xFFFFFFFF);
        ctx.drawItem(new ItemStack(m.icon()), x + CW / 2 - 8, y + 26);

        if (!m.getSettings().isEmpty() || m.hasEditor()) {          // little "sliders" icon = settings button
            boolean gh = settingsFor == null && mx >= x + 4 && mx < x + 24 && my >= y + CH - 20 && my < y + CH - 4;
            int c = gh ? 0xFFFFA500 : 0xFF999999;
            ctx.fill(x + 8, y + CH - 16, x + 20, y + CH - 14, c);
            ctx.fill(x + 8, y + CH - 12, x + 20, y + CH - 10, c);
            ctx.fill(x + 8, y + CH - 8, x + 20, y + CH - 6, c);
        }
        String st = m.isEnabled() ? "Enabled" : "Disabled";
        int sw = textRenderer.getWidth(st);
        ctx.drawTextWithShadow(textRenderer, st, x + CW - 6 - sw, y + CH - 15, m.isEnabled() ? 0xFF55FF55 : 0xFF888888);
    }

    private void drawPanel(DrawContext ctx, int mx, int my) {
        int px = panelX(), py = panelY(), ph = panelH();
        ctx.fill(0, 0, width, height, 0xA0000000);
        ctx.fill(px - 1, py - 1, px + PW + 1, py + ph + 1, ORANGE);
        ctx.fill(px, py, px + PW, py + ph, 0xFF141414);
        ctx.drawTextWithShadow(textRenderer, settingsFor.getName() + " Settings", px + 8, py + 6, 0xFFFFA500);
        ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(settingsFor.getDescription(), PW - 16),
                px + 8, py + 17, 0xFF888888);

        int ry = py + 30;
        for (Setting s : settingsFor.getSettings()) {
            boolean hover = mx >= px && mx < px + PW && my >= ry && my < ry + SROW;
            ctx.fill(px + 6, ry, px + PW - 6, ry + SROW - 2, hover ? 0xFF2C2C2C : 0xFF202020);
            int ty = ry + 5;
            if (s instanceof BooleanSetting b) {
                ctx.drawTextWithShadow(textRenderer, s.getName() + ": " + (b.get() ? "ON" : "OFF"),
                        px + 12, ty, b.get() ? 0xFF55FF55 : 0xFFFF5555);
            } else if (s instanceof NumberSetting n) {
                int fill = (int) ((PW - 12) * n.fraction());
                ctx.fill(px + 6, ry, px + 6 + fill, ry + SROW - 2, 0xC0E8890C);
                ctx.drawTextWithShadow(textRenderer, s.getName() + ": " + n.display(), px + 12, ty, 0xFFFFFFFF);
            } else if (s instanceof ColorSetting c) {
                ctx.drawTextWithShadow(textRenderer, s.getName(), px + 12, ty, 0xFFFFFFFF);
                ctx.fill(px + PW - 30, ry + 3, px + PW - 10, ry + SROW - 5, c.get());
            }
            ry += SROW;
        }
        if (settingsFor.hasEditor()) {
            boolean hover = mx >= px && mx < px + PW && my >= ry && my < ry + SROW;
            ctx.fill(px + 6, ry, px + PW - 6, ry + SROW - 2, hover ? 0xFFC8780A : 0xFFA8650A);
            ctx.drawTextWithShadow(textRenderer, "Open Editor...", px + 12, ry + 5, 0xFFFFFFFF);
        }
    }

    // ---------- input ----------
    private void setSlider(NumberSetting n, double mouseX) {
        n.setFraction((mouseX - (panelX() + 6)) / (double) (PW - 12));
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int btn = click.button();

        if (settingsFor != null) {
            int px = panelX(), py = panelY();
            boolean inside = mx >= px && mx < px + PW && my >= py && my < py + panelH();
            if (!inside) { settingsFor = null; return true; }
            int idx = (int) ((my - (py + 30)) / SROW);
            List<Setting> list = settingsFor.getSettings();
            if (my >= py + 30 && idx >= 0 && idx < list.size()) {
                Setting s = list.get(idx);
                if (s instanceof BooleanSetting b) b.toggle();
                else if (s instanceof ColorSetting c) c.cycle();
                else if (s instanceof NumberSetting n) { dragging = n; setSlider(n, mx); }
            } else if (settingsFor.hasEditor() && my >= py + 30 && idx == list.size()) {
                settingsFor.openEditor(client, this);
            }
            return true;
        }

        if (super.mouseClicked(click, doubled)) return true;
        if (btn != 0) return false;

        for (int i = 0; i < TAB_NAMES.length; i++) {
            if (mx >= tabX(i) && mx < tabX(i) + tabW(i) && my >= 38 && my < 52) {
                tab = i; scroll = 0; return true;
            }
        }

        if (my >= gridY && my < gridY + gridH) {
            List<Module> list = visible();
            for (int i = 0; i < list.size(); i++) {
                int x = cardX(i), y = cardY(i);
                if (mx < x || mx >= x + CW || my < y || my >= y + CH) continue;
                Module m = list.get(i);
                boolean gear = (!m.getSettings().isEmpty() || m.hasEditor()) && mx < x + 24 && my >= y + CH - 20;
                if (gear) settingsFor = m; else m.toggle();
                return true;
            }
        }
        return false;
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
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (settingsFor != null) return true;
        scroll = Math.max(0, Math.min(scroll - verticalAmount * 24, maxScroll(visible().size())));
        return true;
    }

    @Override
    public void removed() { Config.save(FrankuOGClient.MODULES); }
}
