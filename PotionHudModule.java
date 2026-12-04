package com.frankuog.client.module;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import com.frankuog.client.gui.HudEditorScreen;
import com.frankuog.client.setting.BooleanSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.util.Identifier;
import java.util.ArrayList;
import java.util.List;

/** Shows your active status effects with icon, level and time left. */
public class PotionHudModule extends Module {
    private static final String[] ROMAN = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
    private final BooleanSetting showIcons = add(new BooleanSetting("Show Icons", true));
    private final BooleanSetting showTimer = add(new BooleanSetting("Show Timer", true));

    private record Entry(String name, String time, int color, Identifier icon) {}

    public PotionHudModule() { super("Potion HUD", "Shows active potion effects."); }

    @Override public boolean hasHud() { return true; }
    @Override public int defaultX(int sw, int sh) { return 4; }
    @Override public int defaultY(int sw, int sh) { return sh / 2 - 40; }

    private List<Entry> entries(MinecraftClient mc) {
        List<Entry> out = new ArrayList<>();
        if (mc.player != null) {
            for (StatusEffectInstance e : mc.player.getStatusEffects()) {
                if (out.size() >= 10) break;
                String name = e.getEffectType().value().getName().getString();
                int amp = e.getAmplifier() + 1;
                if (amp > 1) name += " " + (amp < ROMAN.length ? ROMAN[amp] : String.valueOf(amp));
                String time;
                if (e.isInfinite()) {
                    time = "Infinite";
                } else {
                    int s = e.getDuration() / 20;
                    time = String.format("%d:%02d", s / 60, s % 60);
                }
                int color = e.getEffectType().value().getColor() | 0xFF000000;
                Identifier icon = e.getEffectType().getKey()
                        .map(k -> Identifier.of(k.getValue().getNamespace(), "mob_effect/" + k.getValue().getPath()))
                        .orElse(null);
                out.add(new Entry(name, time, color, icon));
            }
        }
        if (out.isEmpty() && mc.currentScreen instanceof HudEditorScreen) {
            out.add(new Entry("Speed II", "1:30", 0xFF7CAFC6, null));
            out.add(new Entry("Regeneration", "0:45", 0xFFCD5CAB, null));
        }
        return out;
    }

    private int iconOffset() { return showIcons.get() ? 22 : 0; }

    @Override
    public int getHudWidth(MinecraftClient mc) {
        int w = 0;
        for (Entry e : entries(mc)) {
            int tw = mc.textRenderer.getWidth(e.name());
            if (showTimer.get()) tw = Math.max(tw, mc.textRenderer.getWidth(e.time()));
            w = Math.max(w, iconOffset() + tw);
        }
        return w;
    }

    @Override public int getHudHeight(MinecraftClient mc) { return entries(mc).size() * 20; }

    @Override
    public void renderHud(DrawContext ctx, MinecraftClient mc, int x, int y) {
        int cy = y;
        for (Entry e : entries(mc)) {
            if (showIcons.get() && e.icon() != null) {
                ctx.drawGuiTexture(RenderPipelines.GUI_TEXTURED, e.icon(), x, cy, 18, 18);
            }
            int tx = x + iconOffset();
            if (showTimer.get()) {
                ctx.drawTextWithShadow(mc.textRenderer, e.name(), tx, cy + 1, e.color());
                ctx.drawTextWithShadow(mc.textRenderer, e.time(), tx, cy + 10, 0xFFAAAAAA);
            } else {
                ctx.drawTextWithShadow(mc.textRenderer, e.name(), tx, cy + 5, e.color());
            }
            cy += 20;
        }
    }

    @Override public Item icon() { return Items.POTION; }
}
