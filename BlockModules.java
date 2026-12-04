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
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import java.util.ArrayList;
import java.util.List;

/** Block Outline, Block Highlight (filled face), and Place (recently placed blocks). */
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

    static Direction targetedSide(MinecraftClient mc) {
        if (mc.crosshairTarget instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK) return b.getSide();
        return null;
    }

    static Vec3d[] faceCorners(Box b, Direction d) {
        return switch (d) {
            case UP -> new Vec3d[]{ new Vec3d(b.minX, b.maxY, b.minZ), new Vec3d(b.maxX, b.maxY, b.minZ),
                    new Vec3d(b.maxX, b.maxY, b.maxZ), new Vec3d(b.minX, b.maxY, b.maxZ) };
            case DOWN -> new Vec3d[]{ new Vec3d(b.minX, b.minY, b.minZ), new Vec3d(b.maxX, b.minY, b.minZ),
                    new Vec3d(b.maxX, b.minY, b.maxZ), new Vec3d(b.minX, b.minY, b.maxZ) };
            case NORTH -> new Vec3d[]{ new Vec3d(b.minX, b.minY, b.minZ), new Vec3d(b.maxX, b.minY, b.minZ),
                    new Vec3d(b.maxX, b.maxY, b.minZ), new Vec3d(b.minX, b.maxY, b.minZ) };
            case SOUTH -> new Vec3d[]{ new Vec3d(b.minX, b.minY, b.maxZ), new Vec3d(b.maxX, b.minY, b.maxZ),
                    new Vec3d(b.maxX, b.maxY, b.maxZ), new Vec3d(b.minX, b.maxY, b.maxZ) };
            case WEST -> new Vec3d[]{ new Vec3d(b.minX, b.minY, b.minZ), new Vec3d(b.minX, b.minY, b.maxZ),
                    new Vec3d(b.minX, b.maxY, b.maxZ), new Vec3d(b.minX, b.maxY, b.minZ) };
            default -> new Vec3d[]{ new Vec3d(b.maxX, b.minY, b.minZ), new Vec3d(b.maxX, b.minY, b.maxZ),
                    new Vec3d(b.maxX, b.maxY, b.maxZ), new Vec3d(b.maxX, b.maxY, b.minZ) };
        };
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
        private final NumberSetting opacity = add(new NumberSetting("Opacity %", 30, 5, 80, 5));
        private final BooleanSetting pulse = add(new BooleanSetting("Pulse", true));
        private final BooleanSetting outline = add(new BooleanSetting("Outline", true));
        public Highlight() { super("BlockHighlight", "Tints the face of the block you look at."); }
        @Override public Item icon() { return Items.GLOW_ITEM_FRAME; }
        @Override public Category category() { return Category.VISUAL; }
        @Override public void onOverlay(DrawContext ctx, MinecraftClient mc, float tp) {
            Box b = targetedBox(mc);
            Direction side = targetedSide(mc);
            if (b == null || side == null) return;
            WorldToScreen w = WorldToScreen.create(mc, ctx, tp);
            if (w == null) return;
            Vec3d[] c = faceCorners(b, side);
            float[][] p = new float[4][];
            for (int i = 0; i < 4; i++) {
                float[] s = w.project(c[i]);
                if (s == null) return;
                p[i] = s;
            }
            double k = pulse.get() ? 0.7 + 0.3 * Math.sin(System.currentTimeMillis() / 250.0) : 1.0;
            int a = (int) (opacity.get() * 2.55 * k);
            Draw.fillQuad(ctx, p, (a << 24) | (color.get() & 0x00FFFFFF));
            if (outline.get()) Draw.box3D(ctx, w, b, color.get(), 1);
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
