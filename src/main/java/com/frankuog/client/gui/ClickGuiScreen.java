package com.frankuog.client.gui;

import com.frankuog.client.Config;
import com.frankuog.client.FrankuOGClient;
import com.frankuog.client.Updater;
import com.frankuog.client.module.Category;
import com.frankuog.client.module.Module;
import com.frankuog.client.setting.BooleanSetting;
import com.frankuog.client.setting.ColorSetting;
import com.frankuog.client.setting.ModeSetting;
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

/** Module menu: a grid of cards. Click a card to toggle, click the sliders icon for its settings. */
public class ClickGuiScreen extends Screen {
    private static final int CW = 112, CH = 72, GAP = 8, PW = 290, HEADER = 44;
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
    private ButtonWidget updateBtn;

    private final Screen parent;

    public ClickGuiScreen() { this(null); }
    public ClickGuiScreen(Screen parent) {
        super(Text.literal("FrankuOG Client"));
        this.parent = parent;
    }

    @Override public void close() { if (client != null) client.setScreen(parent); }

    @Override
    protected void init() {
        cols = Math.max(1, Math.min(5, (width - 40 + GAP) / (CW + GAP)));
        gridW = cols * CW + (cols - 1) * GAP;
        gridX = (width - gridW) / 2;
        gridY = 56;
        gridH = height - gridY - 34;

        search = new TextFieldWidget(textRenderer, gridX + gridW - 130, 14, 130, 18, Text.literal("Search"));
        search.setChangedListener(s -> { query = s.toLowerCase(); scroll = 0; });
        addDrawableChild(search);
        addDrawableChild(ButtonWidget.builder(Text.literal("Edit HUD"),
                b -> client.setScreen(new HudEditorScreen(this)))
                .dimensions(gridX + gridW - 130 - 74, 14, 70, 18).build());

        updateBtn = addDrawableChild(ButtonWidget.builder(Text.literal("Update"),
                b -> client.setScreen(new UpdateScreen(this)))
                .dimensions(gridX + gridW - 130 - 74 - 74, 14, 70, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Check for updates"), b -> {
            Updater.check();
            client.setScreen(new UpdateScreen(this));
        }).dimensions(gridX, height - 24, 110, 16).build());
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

    // ---- settings panel geometry: rows are {settingIndex (-1 = editor button), y, height} ----
    private int rowH(Setting s) { return s instanceof NumberSetting ? 34 : 26; }

    private List<int[]> panelRows(int py) {
        List<int[]> rows = new ArrayList<>();
        int y = py + HEADER + 8;
        List<Setting> list = settingsFor.getSettings();
        for (int i = 0; i < list.size(); i++) {
            int h = rowH(list.get(i));
            rows.add(new int[]{i, y, h});
            y += h + 4;
        }
        if (settingsFor.hasEditor()) rows.add(new int[]{-1, y, 26});
        return rows;
    }

    private int panelH() {
        int h = HEADER + 8;
        for (Setting s : settingsFor.getSettings()) h += rowH(s) + 4;
        if (settingsFor.hasEditor()) h += 30;
        return h + 8;
    }
    private int panelX() { return width / 2 - PW / 2; }
    private int panelY() { return Math.max(8, (height - panelH()) / 2); }

    // ---------- rendering ----------
    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        updateBtn.visible = Updater.updateAvailable();
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawTextWithShadow(textRenderer, "VERSION  v" + Updater.current(), gridX + 118, height - 21, 0xFF8A8FA0);
        if (Updater.updateAvailable()) {
            String u = "Update available: v" + Updater.latest;
            ctx.drawTextWithShadow(textRenderer, u, gridX + gridW - textRenderer.getWidth(u), height - 21, 0xFF55FF55);
        }

        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, FrankuOGClient.LOGO, gridX, 11, 0f, 0f, 22, 22, 64, 64, 64, 64);
        ctx.drawTextWithShadow(textRenderer, "FrankuOG Client", gridX + 28, 18, 0xFFFFA500);
        if (search.getText().isEmpty() && !search.isFocused()) {
            ctx.drawTextWithShadow(textRenderer, "Search...", search.getX() + 5, search.getY() + 5, 0xFF777777);
        }

        for (int i = 0; i < TAB_NAMES.length; i++) {
            int x = tabX(i), w = tabW(i);
            ctx.fill(x, 38, x + w, 52, i == tab ? ORANGE : 0xC0202020);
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
        ctx.fill(x, y, x + CW, y + CH, m.isEnabled() ? ORANGE : 0xFF3A3A3A);
        ctx.fill(x + 1, y + 1, x + CW - 1, y + CH - 1, hover ? 0xFF262626 : 0xFF1A1A1A);

        ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(m.getName(), CW - 12), x + 6, y + 6, 0xFFFFFFFF);
        ctx.drawItem(new ItemStack(m.icon()), x + CW / 2 - 8, y + 26);

        if (!m.getSettings().isEmpty() || m.hasEditor()) {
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
        ctx.fill(0, 0, width, height, 0xB0000000);
        ctx.fill(px - 1, py - 1, px + PW + 1, py + ph + 1, ORANGE);
        ctx.fill(px, py, px + PW, py + ph, 0xFF141414);

        // header
        ctx.fill(px, py, px + PW, py + HEADER, 0xFF1E1E1E);
        ctx.fill(px, py + HEADER - 1, px + PW, py + HEADER, ORANGE);
        ctx.fill(px + 8, py + 8, px + 34, py + 34, 0xFF2A2A2A);
        ctx.drawItem(new ItemStack(settingsFor.icon()), px + 13, py + 13);
        ctx.drawTextWithShadow(textRenderer, settingsFor.getName(), px + 42, py + 10, 0xFFFFA500);
        ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(settingsFor.getDescription(), PW - 54),
                px + 42, py + 24, 0xFF9A9A9A);

        List<Setting> list = settingsFor.getSettings();
        for (int[] r : panelRows(py)) {
            int ry = r[1], rh = r[2];
            boolean hover = mx >= px && mx < px + PW && my >= ry && my < ry + rh;
            int left = px + 8, right = px + PW - 8;

            if (r[0] < 0) {                          // editor button
                ctx.fill(left, ry, right, ry + rh, hover ? 0xFFC8780A : 0xFFA8650A);
                String t = "Open Editor...";
                ctx.drawTextWithShadow(textRenderer, t, px + PW / 2 - textRenderer.getWidth(t) / 2, ry + 9, 0xFFFFFFFF);
                continue;
            }
            Setting s = list.get(r[0]);
            ctx.fill(left, ry, right, ry + rh, hover ? 0xFF222222 : 0xFF1B1B1B);
            ctx.fill(left, ry, left + 2, ry + rh, 0xFF3A3A3A);
            int lx = px + 16, rx = px + PW - 16;

            if (s instanceof BooleanSetting b) {
                ctx.drawTextWithShadow(textRenderer, s.getName(), lx, ry + 9, 0xFFFFFFFF);
                int tx = rx - 30;
                ctx.fill(tx, ry + 6, tx + 30, ry + 20, b.get() ? ORANGE : 0xFF444444);
                int kx = b.get() ? tx + 17 : tx + 2;
                ctx.fill(kx, ry + 8, kx + 11, ry + 18, 0xFFFFFFFF);
            } else if (s instanceof NumberSetting n) {
                ctx.drawTextWithShadow(textRenderer, s.getName(), lx, ry + 6, 0xFFFFFFFF);
                String v = n.display();
                ctx.drawTextWithShadow(textRenderer, v, rx - textRenderer.getWidth(v), ry + 6, 0xFFFFA500);
                int trackW = rx - lx;
                ctx.fill(lx, ry + 23, rx, ry + 26, 0xFF333333);
                int fill = (int) (trackW * n.fraction());
                ctx.fill(lx, ry + 23, lx + fill, ry + 26, ORANGE);
                ctx.fill(lx + fill - 3, ry + 19, lx + fill + 3, ry + 30, 0xFFFFFFFF);
            } else if (s instanceof ColorSetting c) {
                ctx.drawTextWithShadow(textRenderer, s.getName(), lx, ry + 9, 0xFFFFFFFF);
                ctx.fill(rx - 28, ry + 5, rx, ry + 21, 0xFF000000);
                ctx.fill(rx - 27, ry + 6, rx - 1, ry + 20, c.get());
            } else if (s instanceof ModeSetting m) {
                ctx.drawTextWithShadow(textRenderer, s.getName(), lx, ry + 9, 0xFFFFFFFF);
                String v = "< " + m.get() + " >";
                int w = textRenderer.getWidth(v) + 12;
                ctx.fill(rx - w, ry + 4, rx, ry + 22, 0xFF2A2A2A);
                ctx.drawTextWithShadow(textRenderer, v, rx - w + 6, ry + 9, 0xFFFFA500);
            }
        }
    }

    // ---------- input ----------
    private void setSlider(NumberSetting n, double mouseX) {
        int lx = panelX() + 16, rx = panelX() + PW - 16;
        n.setFraction((mouseX - lx) / (double) (rx - lx));
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int btn = click.button();

        if (settingsFor != null) {
            int px = panelX(), py = panelY();
            if (mx < px || mx >= px + PW || my < py || my >= py + panelH()) { settingsFor = null; return true; }
            List<Setting> list = settingsFor.getSettings();
            for (int[] r : panelRows(py)) {
                if (my < r[1] || my >= r[1] + r[2]) continue;
                if (r[0] < 0) { settingsFor.openEditor(client, this); return true; }
                Setting s = list.get(r[0]);
                if (s instanceof BooleanSetting b) b.toggle();
                else if (s instanceof ColorSetting c) c.cycle();
                else if (s instanceof ModeSetting m) m.cycle();
                else if (s instanceof NumberSetting n) { dragging = n; setSlider(n, mx); }
                return true;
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
