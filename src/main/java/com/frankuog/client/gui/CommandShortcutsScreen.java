package com.frankuog.client.gui;

import com.frankuog.client.Config;
import com.frankuog.client.FrankuOGClient;
import com.frankuog.client.util.Draw;
import com.frankuog.client.module.CommandShortcutsModule;
import com.frankuog.client.module.CommandShortcutsModule.Alias;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class CommandShortcutsScreen extends Screen {
    private static final int ORANGE = 0xFFE8890C;
    private final Screen parent;
    private final CommandShortcutsModule module;
    private int sel = 0;
    private double scroll;
    private boolean updating;
    private TextFieldWidget fromField, toField;
    private int rx, rw;

    public CommandShortcutsScreen(Screen parent, CommandShortcutsModule module) {
        super(Text.literal("Command Shortcuts"));
        this.parent = parent;
        this.module = module;
    }

    private Alias cur() { return sel >= 0 && sel < module.aliases.size() ? module.aliases.get(sel) : null; }

    @Override
    protected void init() {
        rx = 184;
        rw = Math.max(220, Math.min(width - rx - 20, 400));
        fromField = new TextFieldWidget(textRenderer, rx, 80, rw, 18, Text.literal("Shortcut"));
        fromField.setMaxLength(32);
        fromField.setChangedListener(s -> { if (!updating && cur() != null) cur().from = s.trim().replace("/", ""); });
        toField = new TextFieldWidget(textRenderer, rx, 122, rw, 18, Text.literal("Command"));
        toField.setMaxLength(128);
        toField.setChangedListener(s -> { if (!updating && cur() != null) cur().to = s.trim().replaceFirst("^/", ""); });
        addDrawableChild(fromField);
        addDrawableChild(toField);

        addDrawableChild(ButtonWidget.builder(Text.literal("+ New Shortcut"), b -> {
            module.aliases.add(new Alias());
            sel = module.aliases.size() - 1;
            sync();
            setFocused(fromField);
        }).dimensions(20, height - 44, 150, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(rx, height - 44, rw / 2 - 6, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Delete"), b -> {
            if (cur() != null) {
                module.aliases.remove(sel);
                sel = Math.min(sel, module.aliases.size() - 1);
                sync();
            }
        }).dimensions(rx + rw / 2 + 6, height - 44, rw / 2 - 6, 20).build());
        sync();
    }

    private void sync() {
        updating = true;
        Alias a = cur();
        fromField.setText(a == null ? "" : a.from);
        toField.setText(a == null ? "" : a.to);
        fromField.setVisible(a != null);
        toField.setVisible(a != null);
        updating = false;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Draw.panel(ctx, 20, 40, 170, height - 54);
        Draw.panel(ctx, rx - 8, 40, rx + rw + 8, height - 54);
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, FrankuOGClient.LOGO, 20, 10, 0f, 0f, 22, 22, 64, 64, 64, 64);
        ctx.drawTextWithShadow(textRenderer, "FRANKUOG COMMAND SHORTCUTS", 48, 17, 0xFFFFA500);

        ctx.drawTextWithShadow(textRenderer, "SHORTCUTS", 28, 46, 0xFFFFA500);
        ctx.enableScissor(20, 58, 170, height - 54);
        for (int i = 0; i < module.aliases.size(); i++) {
            Alias a = module.aliases.get(i);
            int y = 62 + i * 28 - (int) scroll;
            boolean s = i == sel;
            ctx.fill(26, y, 164, y + 24, s ? ORANGE : 0xFF2A2A2A);
            ctx.fill(27, y + 1, 163, y + 23, s ? 0xFF2A1A08 : 0xFF181818);
            String t = "/" + (a.from.isEmpty() ? "?" : a.from);
            ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(t, 128), 32, y + 8, 0xFFFFFFFF);
        }
        ctx.disableScissor();

        ctx.drawTextWithShadow(textRenderer, "SHORTCUT", rx, 46, 0xFFFFA500);
        if (cur() == null) {
            ctx.drawTextWithShadow(textRenderer, "Click \"+ New Shortcut\" to add one.", rx, 70, 0xFF888888);
            return;
        }
        ctx.drawTextWithShadow(textRenderer, "WHEN I TYPE  /", rx, 68, 0xFF9AA5B1);
        ctx.drawTextWithShadow(textRenderer, "RUN THIS COMMAND INSTEAD (no slash)", rx, 110, 0xFF9AA5B1);
        ctx.drawTextWithShadow(textRenderer, "Example:  s   ->   gamemode survival", rx, 154, 0xFF888888);
        ctx.drawTextWithShadow(textRenderer, "Extra words you type after it are kept.", rx, 166, 0xFF888888);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        if (click.button() != 0) return false;
        if (click.x() >= 26 && click.x() < 164 && click.y() >= 58 && click.y() < height - 54) {
            for (int i = 0; i < module.aliases.size(); i++) {
                int y = 62 + i * 28 - (int) scroll;
                if (click.y() >= y && click.y() < y + 24) { sel = i; sync(); return true; }
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double h, double v) {
        double max = Math.max(0, module.aliases.size() * 28 - (height - 54 - 62));
        scroll = Math.max(0, Math.min(scroll - v * 20, max));
        return true;
    }

    @Override public void close() { if (client != null) client.setScreen(parent); }
    @Override public void removed() { Config.save(FrankuOGClient.MODULES); }
}
