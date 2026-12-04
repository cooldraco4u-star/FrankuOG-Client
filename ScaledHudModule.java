package com.frankuog.client.module;

import com.frankuog.client.setting.BooleanSetting;
import com.frankuog.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Draggable HUD element with a background, scale and opacity setting. */
public abstract class ScaledHudModule extends Module {
    protected static final int PAD = 3;
    protected final BooleanSetting background = add(new BooleanSetting("Background", true));
    protected final NumberSetting scale = add(new NumberSetting("HUD Scale", 1.0, 0.5, 3.0, 0.05));
    protected final NumberSetting bgOpacity = add(new NumberSetting("Background Opacity", 140, 0, 255, 1));

    protected ScaledHudModule(String name, String description) { super(name, description); }

    protected abstract int contentW(MinecraftClient mc);
    protected abstract int contentH(MinecraftClient mc);
    /** Draw at (0,0); the base class handles position, scale and background. */
    protected abstract void drawContent(DrawContext ctx, MinecraftClient mc);

    @Override public boolean hasHud() { return true; }

    @Override
    public int getHudWidth(MinecraftClient mc) {
        int cw = contentW(mc);
        return cw <= 0 ? 0 : (int) Math.ceil((cw + 2 * PAD) * scale.get());
    }

    @Override
    public int getHudHeight(MinecraftClient mc) {
        int ch = contentH(mc);
        return ch <= 0 ? 0 : (int) Math.ceil((ch + 2 * PAD) * scale.get());
    }

    @Override
    public void renderHud(DrawContext ctx, MinecraftClient mc, int x, int y) {
        int cw = contentW(mc), ch = contentH(mc);
        if (cw <= 0 || ch <= 0) return;
        float s = (float) scale.get();
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(x, y);
        ctx.getMatrices().scale(s, s);
        if (background.get()) {
            ctx.fill(0, 0, cw + 2 * PAD, ch + 2 * PAD, bgOpacity.intValue() << 24);
        }
        ctx.getMatrices().translate(PAD, PAD);
        drawContent(ctx, mc);
        ctx.getMatrices().popMatrix();
    }
}
