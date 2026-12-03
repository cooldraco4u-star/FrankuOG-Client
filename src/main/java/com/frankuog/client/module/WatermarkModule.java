package com.frankuog.client.module;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import com.frankuog.client.FrankuOGClient;
import com.frankuog.client.setting.BooleanSetting;
import com.frankuog.client.setting.ColorSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;

public class WatermarkModule extends Module {
    private final BooleanSetting showLogo = add(new BooleanSetting("Show Logo", true));
    private final ColorSetting color = add(new ColorSetting("Color", 0xFFFFA500));

    public WatermarkModule() {
        super("Watermark", "FrankuOG logo and name on screen.");
        setEnabledRaw(true);
    }

    @Override public boolean hasHud() { return true; }
    @Override public int defaultX(int sw, int sh) { return 4; }
    @Override public int defaultY(int sw, int sh) { return 4; }

    @Override
    public int getHudWidth(MinecraftClient mc) {
        return (showLogo.get() ? 20 : 0) + mc.textRenderer.getWidth(FrankuOGClient.NAME);
    }

    @Override public int getHudHeight(MinecraftClient mc) { return 16; }

    @Override
    public void renderHud(DrawContext ctx, MinecraftClient mc, int x, int y) {
        int tx = x;
        if (showLogo.get()) {
            ctx.drawTexture(RenderPipelines.GUI_TEXTURED, FrankuOGClient.LOGO, x, y, 0f, 0f, 16, 16, 64, 64, 64, 64);
            tx += 20;
        }
        ctx.drawTextWithShadow(mc.textRenderer, FrankuOGClient.NAME, tx, y + 4, color.get());
    }

    @Override public Item icon() { return Items.NAME_TAG; }
}
