package com.frankuog.client.gui;

import com.frankuog.client.Config;
import com.frankuog.client.FrankuOGClient;
import com.frankuog.client.util.Draw;
import com.frankuog.client.module.InventoryLayoutModule;
import com.frankuog.client.module.InventoryLayoutModule.Kit;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class InventoryLayoutScreen extends Screen {
    private static final int ORANGE = 0xFFE8890C;
    private final Screen parent;
    private final InventoryLayoutModule module;
    private int sel = 0;
    private double scroll;
    private boolean updating;
    private TextFieldWidget nameField;
    private int rx, rw;

    public InventoryLayoutScreen(Screen parent, InventoryLayoutModule module) {
        super(Text.literal("Inventory Layout"));
        this.parent = parent;
        this.module = module;
    }

    private Kit cur() { return sel >= 0 && sel < module.kits.size() ? module.kits.get(sel) : null; }

    @Override
    protected void init() {
        rx = 184;
        rw = Math.max(220, Math.min(width - rx - 20, 400));
        nameField = new TextFieldWidget(textRenderer, rx, 80, rw, 18, Text.literal("Kit name"));
        nameField.setMaxLength(24);
        nameField.setChangedListener(s -> { if (!updating && cur() != null) cur().name = s; });
        addDrawableChild(nameField);

        addDrawableChild(ButtonWidget.builder(Text.literal("+ New Kit"), b -> {
            Kit k = new Kit();
            k.name = "Kit " + (module.kits.size() + 1);
            module.kits.add(k);
            sel = module.kits.size() - 1;
            sync();
        }).dimensions(20, height - 44, 150, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Save Kit (current inventory)"), b -> {
            if (cur() != null && client != null && client.player != null) module.saveKit(cur(), client);
        }).dimensions(rx, 112, rw, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Apply Kit"), b -> {
            if (cur() != null && client != null) { module.apply(cur(), client); close(); }
        }).dimensions(rx, 138, rw, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Delete Kit"), b -> {
            if (cur() != null) {
                module.kits.remove(sel);
                sel = Math.min(sel, module.kits.size() - 1);
                sync();
            }
        }).dimensions(rx, 164, rw, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(rx, height - 44, rw, 20).build());
        sync();
    }

    private void sync() {
        updating = true;
        Kit k = cur();
        nameField.setText(k == null ? "" : k.name);
        nameField.setVisible(k != null);
        updating = false;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Draw.panel(ctx, 20, 40, 170, height - 54);
        Draw.panel(ctx, rx - 8, 40, rx + rw + 8, height - 54);
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, FrankuOGClient.LOGO, 20, 10, 0f, 0f, 22, 22, 64, 64, 64, 64);
        ctx.drawTextWithShadow(textRenderer, "FRANKUOG INVENTORY LAYOUT", 48, 17, 0xFFFFA500);

        ctx.drawTextWithShadow(textRenderer, "KITS", 28, 46, 0xFFFFA500);
        ctx.enableScissor(20, 58, 170, height - 54);
        for (int i = 0; i < module.kits.size(); i++) {
            Kit k = module.kits.get(i);
            int y = 62 + i * 28 - (int) scroll;
            boolean s = i == sel;
            ctx.fill(26, y, 164, y + 24, s ? ORANGE : 0xFF2A2A2A);
            ctx.fill(27, y + 1, 163, y + 23, s ? 0xFF2A1A08 : 0xFF181818);
            ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(k.name, 128), 32, y + 8, 0xFFFFFFFF);
        }
        ctx.disableScissor();

        ctx.drawTextWithShadow(textRenderer, "KIT", rx, 46, 0xFFFFA500);
        if (cur() == null) {
            ctx.drawTextWithShadow(textRenderer, "Click \"+ New Kit\", arrange your inventory, then Save Kit.", rx, 70, 0xFF888888);
            return;
        }
        ctx.drawTextWithShadow(textRenderer, "KIT NAME", rx, 68, 0xFF9AA5B1);
        ctx.drawTextWithShadow(textRenderer, "Apply moves items so your inventory matches the saved layout.", rx, 196, 0xFF888888);
        ctx.drawTextWithShadow(textRenderer, "\"Last Death\" is saved automatically when you die.", rx, 208, 0xFF888888);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        if (click.button() != 0) return false;
        if (click.x() >= 26 && click.x() < 164 && click.y() >= 58 && click.y() < height - 54) {
            for (int i = 0; i < module.kits.size(); i++) {
                int y = 62 + i * 28 - (int) scroll;
                if (click.y() >= y && click.y() < y + 24) { sel = i; sync(); return true; }
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double h, double v) {
        double max = Math.max(0, module.kits.size() * 28 - (height - 54 - 62));
        scroll = Math.max(0, Math.min(scroll - v * 20, max));
        return true;
    }

    @Override public void close() { if (client != null) client.setScreen(parent); }
    @Override public void removed() { Config.save(FrankuOGClient.MODULES); }
}
