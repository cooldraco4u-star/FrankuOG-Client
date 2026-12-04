package com.frankuog.client.module;

import com.frankuog.client.setting.ColorSetting;
import com.frankuog.client.util.WorldToScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.BowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/** Shows where a bow shot or a thrown item will land. */
public class TrajectoriesModule extends Module {
    private final ColorSetting color = add(new ColorSetting("Color", 0xFF55FFFF));

    public TrajectoriesModule() { super("Trajectories", "Shows where projectiles will land."); }
    @Override public Item icon() { return Items.ARROW; }
    @Override public Category category() { return Category.VISUAL; }

    @Override
    public void onOverlay(DrawContext ctx, MinecraftClient mc, float tp) {
        if (mc.player == null || mc.world == null) return;
        ItemStack held = mc.player.getMainHandStack();
        double speed, gravity;
        if (held.isOf(Items.BOW) && mc.player.isUsingItem()) {
            float pull = BowItem.getPullProgress(mc.player.getItemUseTime());
            if (pull < 0.1f) return;
            speed = pull * 3.0; gravity = 0.05;
        } else if (held.isOf(Items.TRIDENT) && mc.player.isUsingItem()) {
            speed = 2.5; gravity = 0.05;
        } else if (held.isOf(Items.ENDER_PEARL) || held.isOf(Items.SNOWBALL) || held.isOf(Items.EGG)) {
            speed = 1.5; gravity = 0.03;
        } else {
            return;
        }

        WorldToScreen w = WorldToScreen.create(mc, ctx, tp);
        if (w == null) return;

        Vec3d pos = mc.player.getCameraPosVec(tp).subtract(0, 0.1, 0);
        Vec3d vel = Vec3d.fromPolar(mc.player.getPitch(tp), mc.player.getYaw(tp)).multiply(speed);
        int c = color.get();

        for (int i = 0; i < 160; i++) {
            Vec3d next = pos.add(vel);
            HitResult hit = mc.world.raycast(new RaycastContext(pos, next,
                    RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, mc.player));
            boolean landed = hit.getType() != HitResult.Type.MISS;
            Vec3d at = landed ? hit.getPos() : next;
            float[] s = w.project(at);
            if (s != null) {
                int x = (int) s[0], y = (int) s[1];
                if (landed) {
                    ctx.fill(x - 3, y - 3, x + 4, y + 4, 0xFF000000);
                    ctx.fill(x - 2, y - 2, x + 3, y + 3, c);
                } else if (i % 2 == 0) {
                    ctx.fill(x - 1, y - 1, x + 1, y + 1, c);
                }
            }
            if (landed) break;
            pos = next;
            vel = vel.multiply(0.99).subtract(0, gravity, 0);
        }
    }
}
