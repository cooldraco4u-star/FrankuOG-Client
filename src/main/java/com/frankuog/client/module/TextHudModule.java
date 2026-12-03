package com.frankuog.client.module;

import com.frankuog.client.gui.HudEditorScreen;
import com.frankuog.client.setting.ColorSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import java.util.List;

/** Base class for modules that just show lines of text. */
public abstract class TextHudModule extends ScaledHudModule {
    protected final ColorSetting color = add(new ColorSetting("Color", 0xFFFFFFFF));

    protected TextHudModule(String name, String description) { super(name, description); }

    protected abstract List<String> lines(MinecraftClient mc);
    protected boolean rightAlign() { return false; }

    private List<String> shown(MinecraftClient mc) {
        List<String> l = lines(mc);
        if (l.isEmpty() && mc.currentScreen instanceof HudEditorScreen) return List.of(getName());
        return l;
    }

    @Override
    protected int contentW(MinecraftClient mc) {
        int w = 0;
        for (String s : shown(mc)) w = Math.max(w, mc.textRenderer.getWidth(s));
        return w;
    }

    @Override protected int contentH(MinecraftClient mc) { return shown(mc).size() * 10; }

    @Override
    protected void drawContent(DrawContext ctx, MinecraftClient mc) {
        int w = contentW(mc), cy = 0;
        for (String s : shown(mc)) {
            int lx = rightAlign() ? w - mc.textRenderer.getWidth(s) : 0;
            ctx.drawTextWithShadow(mc.textRenderer, s, lx, cy, color.get());
            cy += 10;
        }
    }
}
