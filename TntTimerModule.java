package com.frankuog.client.module;

import com.frankuog.client.setting.NumberSetting;
import com.frankuog.client.util.Draw;
import com.frankuog.client.util.WorldToScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.TntEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;

public class TntTimerModule extends Module {
    private final NumberSetting maxDistance = add(new NumberSetting("Max Distance", 64, 8, 128, 4));

    public TntTimerModule() { super("TNT Timer", "Shows the fuse countdown of primed TNT."); }
    @Override public Item icon() { return Items.TNT; }
    @Override public Category category() { return Category.VISUAL; }

    @Override
    public void onOverlay(DrawContext ctx, MinecraftClient mc, float tp) {
        if (mc.world == null) return;
        WorldToScreen w = WorldToScreen.create(mc, ctx, tp);
        if (w == null) return;
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof TntEntity tnt)) continue;
            float[] s = w.project(new Vec3d(e.getX(), e.getY() + 1.3, e.getZ()));
            if (s == null || s[2] > maxDistance.get()) continue;
            int fuse = tnt.getFuse();
            Draw.label(ctx, mc, String.format("%.1fs", fuse / 20.0), (int) s[0], (int) s[1],
                    fuse < 20 ? 0xFFFF5555 : 0xFFFFFF55);
        }
    }
}
