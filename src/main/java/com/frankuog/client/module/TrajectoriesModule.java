package com.frankuog.client.module;

import com.frankuog.client.setting.BooleanSetting;
import com.frankuog.client.setting.ColorSetting;
import com.frankuog.client.util.Draw;
import com.frankuog.client.util.WorldToScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import java.util.Optional;

/** Shows the path of a bow shot or a thrown item, where it lands, and whether it would hit something. */
public class TrajectoriesModule extends Module {
    private final ColorSetting color = add(new ColorSetting("Path Color", 0xFF55FFFF));
    private final ColorSetting hitColor = add(new ColorSetting("Hit Color", 0xFFFF5555));
    private final BooleanSetting info = add(new BooleanSetting("Show Distance & Time", true));
    private final BooleanSetting entities = add(new BooleanSetting("Detect Entity Hits", true));

    public TrajectoriesModule() { super("Trajectories", "Shows where projectiles will land."); }
    @Override public Item icon() { return Items.ARROW; }
    @Override public Category category() { return Category.VISUAL; }

    /** {speed, gravity, pitchOffsetDegrees} or null if the held item does not throw anything. */
    private double[] shot(MinecraftClient mc, ItemStack s) {
        if (s.isOf(Items.BOW) && mc.player.isUsingItem() && mc.player.getActiveItem().isOf(Items.BOW)) {
            float pull = BowItem.getPullProgress(mc.player.getItemUseTime());
            return pull < 0.1f ? null : new double[]{ pull * 3.0, 0.05, 0 };
        }
        if (s.isOf(Items.CROSSBOW) && CrossbowItem.isCharged(s)) return new double[]{ 3.15, 0.05, 0 };
        if (s.isOf(Items.TRIDENT) && mc.player.isUsingItem()) return new double[]{ 2.5, 0.05, 0 };
        if (s.isOf(Items.ENDER_PEARL) || s.isOf(Items.SNOWBALL) || s.isOf(Items.EGG)) return new double[]{ 1.5, 0.03, 0 };
        if (s.isOf(Items.SPLASH_POTION) || s.isOf(Items.LINGERING_POTION)) return new double[]{ 0.5, 0.05, -20 };
        if (s.isOf(Items.EXPERIENCE_BOTTLE)) return new double[]{ 0.7, 0.07, -20 };
        return null;
    }

    @Override
    public void onOverlay(DrawContext ctx, MinecraftClient mc, float tp) {
        if (mc.player == null || mc.world == null) return;
        double[] sh = shot(mc, mc.player.getMainHandStack());
        if (sh == null) sh = shot(mc, mc.player.getOffHandStack());
        if (sh == null) return;

        WorldToScreen w = WorldToScreen.create(mc, ctx, tp);
        if (w == null) return;

        Vec3d pos = mc.player.getCameraPosVec(tp).subtract(0, 0.1, 0);
        Vec3d dir = Vec3d.fromPolar(mc.player.getPitch(tp) + (float) sh[2], mc.player.getYaw(tp));
        Vec3d pv = mc.player.getVelocity();
        Vec3d vel = dir.multiply(sh[0]).add(pv.x, mc.player.isOnGround() ? 0 : pv.y, pv.z);
        double gravity = sh[1];
        Vec3d start = pos;

        float[] prev = w.project(pos);
        boolean hitEntity = false;
        Vec3d end = pos;
        int steps = 0;

        for (int i = 0; i < 240; i++) {
            Vec3d next = pos.add(vel);
            HitResult hit = mc.world.raycast(new RaycastContext(pos, next,
                    RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, mc.player));
            boolean landed = hit.getType() != HitResult.Type.MISS;
            Vec3d segEnd = landed ? hit.getPos() : next;

            if (entities.get()) {
                double best = Double.MAX_VALUE;
                for (Entity e : mc.world.getOtherEntities(mc.player, new Box(pos, segEnd).expand(1.0))) {
                    if (!e.isAlive() || e.isSpectator()) continue;
                    Optional<Vec3d> h = e.getBoundingBox().expand(0.3).raycast(pos, segEnd);
                    if (h.isPresent()) {
                        double d = pos.squaredDistanceTo(h.get());
                        if (d < best) { best = d; segEnd = h.get(); hitEntity = true; landed = true; }
                    }
                }
            }

            float[] cur = w.project(segEnd);
            int c = hitEntity ? hitColor.get() : color.get();
            int fade = (int) (255 * Math.max(0.35, 1.0 - i / 240.0));
            int lc = (fade << 24) | (c & 0x00FFFFFF);
            if (prev != null && cur != null) Draw.line(ctx, prev[0], prev[1], cur[0], cur[1], lc, 1);
            prev = cur;
            end = segEnd;
            steps = i + 1;
            if (landed) break;
            pos = next;
            vel = vel.multiply(0.99).subtract(0, gravity, 0);
        }

        float[] e = w.project(end);
        if (e == null) return;
        int c = (hitEntity ? hitColor.get() : color.get()) | 0xFF000000;
        int x = (int) e[0], y = (int) e[1];
        ctx.fill(x - 4, y - 4, x + 5, y + 5, 0xFF000000);
        ctx.fill(x - 3, y - 3, x + 4, y + 4, c);
        if (info.get()) {
            String t = String.format("%.1fm  %.1fs", start.distanceTo(end), steps / 20.0);
            Draw.label(ctx, mc, t, x, y - 16, c);
        }
    }
}
