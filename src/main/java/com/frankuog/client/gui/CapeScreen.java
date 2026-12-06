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
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.util.ArrayList;
import java.util.List;

/** All your capes. Click one to wear it. Make your own in the Cape Editor. */
public class CapeScreen extends Screen {
    private static final int CARD_W = 62, CARD_H = 96, GAP = 8, ORANGE = 0xFFE8890C;
    private final Screen parent;
    private double scroll;
    private int gx, gy, gw, gh, cols;
    private ButtonWidget editBtn, deleteBtn;

    public CapeScreen(Screen parent) {
        super(Text.literal("Capes"));
        this.parent = parent;
    }

    /** "" = no cape, then built-in, then your own, then the "new" card (marked with "+"). */
    private List<String> items() {
        List<String> out = new ArrayList<>();
        out.add("");
        for (String[] c : CapeManager.CAPES) out.add(c[0]);
        out.addAll(CustomCapes.ids());
        out.add("+");
        return out;
    }

    @Override
    protected void init() {
        CustomCapes.ensureLoaded();
        gx = 190;
        gw = width - gx - 20;
        gy = 50;
        gh = height - gy - 64;
        cols = Math.max(1, (gw + GAP) / (CARD_W + GAP));

        int by = height - 40;
        addDrawableChild(ButtonWidget.builder(Text.literal("Cape Editor"),
                b -> client.setScreen(new CapeEditorScreen(this, null))).dimensions(gx, by, 110, 20).build());
        editBtn = addDrawableChild(ButtonWidget.builder(Text.literal("Edit Selected"),
                b -> { if (CustomCapes.isCustom(CapeManager.selected)) client.setScreen(new CapeEditorScreen(this, CapeManager.selected)); })
                .dimensions(gx + 116, by, 110, 20).build());
        deleteBtn = addDrawableChild(ButtonWidget.builder(Text.literal("Delete Selected"),
                b -> { if (CustomCapes.isCustom(CapeManager.selected)) { CustomCapes.delete(CapeManager.selected); Config.save(FrankuOGClient.MODULES); } })
                .dimensions(gx + 232, by, 110, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(width - 130, by, 110, 20).build());
    }

    private int cardX(int i) { return gx + (i % cols) * (CARD_W + GAP); }
    private int cardY(int i) { return gy + (i / cols) * (CARD_H + GAP) - (int) scroll; }
    private double maxScroll(int n) { return Math.max(0, ((n + cols - 1) / cols) * (CARD_H + GAP) - GAP - gh); }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Draw.panel(ctx, 20, 40, 170, height - 50);
        Draw.panel(ctx, gx - 8, 40, width - 12, height - 50);
        boolean custom = CustomCapes.isCustom(CapeManager.selected);
        editBtn.active = custom;
        deleteBtn.active = custom;
        super.render(ctx, mouseX, mouseY, delta);

        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, FrankuOGClient.LOGO, 20, 8, 0f, 0f, 26, 26, 64, 64, 64, 64);
        ctx.drawTextWithShadow(textRenderer, "CAPES", 54, 17, 0xFFFFA500);

        // big preview of the selected cape (the part people see from behind)
        ctx.drawTextWithShadow(textRenderer, "SELECTED", 30, 50, 0xFF9AA5B1);
        Identifier sel = CapeManager.selected.isEmpty() ? null : CapeManager.texture(CapeManager.selected);
        if (sel != null) {
            ctx.fill(44, 68, 146, 218, 0xFF000000);
            ctx.drawTexture(RenderPipelines.GUI_TEXTURED, sel, 46, 70, 1f, 1f, 98, 146, 10, 16, 64, 32);
        } else {
            ctx.fill(44, 68, 146, 218, 0xFF14161D);
            ctx.drawTextWithShadow(textRenderer, "No cape", 66, 138, 0xFF8A8FA0);
        }
        String name = CapeManager.selected.isEmpty() ? "None" : CapeManager.name(CapeManager.selected);
        ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(name, 130), 30, 226, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "Press F5 in game", 30, height - 78, 0xFF8A8FA0);
        ctx.drawTextWithShadow(textRenderer, "to see it on you.", 30, height - 68, 0xFF8A8FA0);

        List<String> list = items();
        scroll = Math.max(0, Math.min(scroll, maxScroll(list.size())));
        ctx.enableScissor(gx - 6, gy, width - 14, gy + gh);
        for (int i = 0; i < list.size(); i++) {
            int x = cardX(i), y = cardY(i);
            if (y + CARD_H < gy || y > gy + gh) continue;
            String id = list.get(i);
            boolean isNew = id.equals("+");
            boolean selected = !isNew && CapeManager.selected.equals(id);
            boolean hover = mouseX >= x && mouseX < x + CARD_W && mouseY >= y && mouseY < y + CARD_H;
            ctx.fill(x - 1, y - 1, x + CARD_W + 1, y + CARD_H + 1, selected ? ORANGE : (hover ? 0xFF6A6F80 : 0xFF2C303C));
            ctx.fillGradient(x, y, x + CARD_W, y + CARD_H, 0xFF1A1D26, 0xFF0F1117);
            if (isNew) {
                ctx.drawTextWithShadow(textRenderer, "+", x + CARD_W / 2 - 3, y + 32, ORANGE);
                String t = "New cape";
                ctx.drawTextWithShadow(textRenderer, t, x + (CARD_W - textRenderer.getWidth(t)) / 2, y + CARD_H - 14, 0xFFEAEAEA);
                continue;
            }
            Identifier tex = id.isEmpty() ? null : CapeManager.texture(id);
            if (tex != null) {
                ctx.drawTexture(RenderPipelines.GUI_TEXTURED, tex, x + 11, y + 6, 1f, 1f, 40, 64, 10, 16, 64, 32);
            } else {
                ctx.drawTextWithShadow(textRenderer, "x", x + CARD_W / 2 - 3, y + 32, 0xFF8A8FA0);
            }
            String label = id.isEmpty() ? "None" : CapeManager.name(id);
            label = textRenderer.trimToWidth(label, CARD_W - 6);
            ctx.drawTextWithShadow(textRenderer, label, x + (CARD_W - textRenderer.getWidth(label)) / 2, y + CARD_H - 14, 0xFFEAEAEA);
            if (CustomCapes.isCustom(id)) ctx.fill(x + 2, y + 2, x + 8, y + 5, ORANGE);
        }
        ctx.disableScissor();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        if (click.button() != 0 || click.y() < gy || click.y() >= gy + gh) return false;
        List<String> list = items();
        for (int i = 0; i < list.size(); i++) {
            int x = cardX(i), y = cardY(i);
            if (click.x() < x || click.x() >= x + CARD_W || click.y() < y || click.y() >= y + CARD_H) continue;
            String id = list.get(i);
            if (id.equals("+")) client.setScreen(new CapeEditorScreen(this, null));
            else { CapeManager.selected = id; Config.save(FrankuOGClient.MODULES); }
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double h, double v) {
        scroll = Math.max(0, Math.min(scroll - v * 24, maxScroll(items().size())));
        return true;
    }

    @Override public void close() { if (client != null) client.setScreen(parent); }
    @Override public void removed() { Config.save(FrankuOGClient.MODULES); }
}
