package com.frankuog.client.module;

import com.frankuog.client.setting.BooleanSetting;
import com.frankuog.client.setting.ColorSetting;
import com.frankuog.client.setting.NumberSetting;
import com.frankuog.client.util.Draw;
import com.frankuog.client.util.WorldToScreen;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import java.util.ArrayList;
import java.util.List;

/** Block Outline, Block Highlight (filled), and Place (recently placed blocks). */
public final class BlockModules {
    private BlockModules() {}

    /** The box of the block under the crosshair, or null. */
    static Box targetedBox(MinecraftClient mc) {
        if (mc.world == null || !(mc.crosshairTarget instanceof BlockHitResult bhr)
                || bhr.getType() != HitResult.Type.BLOCK) return null;
        BlockPos pos = bhr.getBlockPos();
        var shape = mc.world.getBlockState(pos).getOutlineShape(mc.world, pos);
        if (shape.isEmpty()) return null;
        return shape.getBoundingBox().offset(pos).expand(0.002);
    }

    public static class Outline extends Module {
        private final ColorSetting color = add(new ColorSetting("Color", 0xFF55FF55));
        private final BooleanSetting thick = add(new BooleanSetting("Thick Lines", false));
        public Outline() { super("Block Outline", "Colored outline on the block you are targeting."); }
        @Override public Item icon() { return Items.GRASS_BLOCK; }
        @Override public Category category() { return Category.VISUAL; }
        @Override public void onOverlay(DrawContext ctx, MinecraftClient mc, float tp) {
            Box b = targetedBox(mc);
            if (b == null) return;
            WorldToScreen w = WorldToScreen.create(mc, ctx, tp);
            if (w != null) Draw.box3D(ctx, w, b, color.get(), thick.get() ? 2 : 1);
        }
    }

    public static class Highlight extends Module {
        private final ColorSetting color = add(new ColorSetting("Color", 0xFFFFA500));
        private final NumberSetting opacity = add(new NumberSetting("Opacity %", 25, 5, 80, 5));
        private final BooleanSetting pulse = add(new BooleanSetting("Pulse", true));
        public Highlight() { super("BlockHighlight", "Tinted highlight on the block you look at."); }
        @Override public Item icon() { return Items.GLOW_ITEM_FRAME; }
        @Override public Category category() { return Category.VISUAL; }
        @Override public void onOverlay(DrawContext ctx, MinecraftClient mc, float tp) {
            Box b = targetedBox(mc);
            if (b == null) return;
            WorldToScreen w = WorldToScreen.create(mc, ctx, tp);
            if (w == null) return;
            float[] r = w.projectBox(b);
            if (r == null) return;
            double k = pulse.get() ? 0.65 + 0.35 * Math.sin(System.currentTimeMillis() / 250.0) : 1.0;
            int a = (int) (opacity.get() * 2.55 * k);
            ctx.fill((int) r[0], (int) r[1], (int) r[2], (int) r[3], (a << 24) | (color.get() & 0x00FFFFFF));
        }
    }

    public static class Place extends Module {
        private static class Placed { BlockPos pos; long time; }
        private final List<Placed> placed = new ArrayList<>();
        private final ColorSetting color = add(new ColorSetting("Color", 0xFF55FFFF));
        private final NumberSetting seconds = add(new NumberSetting("Duration (s)", 5, 1, 30, 1));
        private final BooleanSetting thick = add(new BooleanSetting("Thick Lines", false));

        public Place() {
            super("Place", "Outlines blocks you just placed.");
            UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
                if (world.isClient() && isEnabled() && player.getStackInHand(hand).getItem() instanceof BlockItem) {
                    Placed p = new Placed();
                    p.pos = hit.getBlockPos().offset(hit.getSide());
                    p.time = System.currentTimeMillis();
                    placed.add(p);
                }
                return ActionResult.PASS;
            });
        }
        @Override public Item icon() { return Items.BRICKS; }
        @Override public Category category() { return Category.VISUAL; }
        @Override public void onOverlay(DrawContext ctx, MinecraftClient mc, float tp) {
            long now = System.currentTimeMillis(), life = (long) (seconds.get() * 1000);
            placed.removeIf(p -> now - p.time > life);
            if (placed.isEmpty()) return;
            WorldToScreen w = WorldToScreen.create(mc, ctx, tp);
            if (w == null) return;
            for (Placed p : placed) {
                double fade = 1.0 - (now - p.time) / (double) life;
                int c = ((int) (255 * Math.max(0.15, fade)) << 24) | (color.get() & 0x00FFFFFF);
                Draw.box3D(ctx, w, new Box(p.pos).expand(0.002), c, thick.get() ? 2 : 1);
            }
        }
    }
}
