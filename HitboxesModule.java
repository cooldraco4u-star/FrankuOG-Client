package com.frankuog.client.module;

import com.frankuog.client.setting.BooleanSetting;
import com.frankuog.client.setting.ColorSetting;
import com.frankuog.client.setting.NumberSetting;
import com.frankuog.client.util.Draw;
import com.frankuog.client.util.WorldToScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Custom hitbox boxes with your own colors. */
public class HitboxesModule extends Module {
    private final ColorSetting playerColor = add(new ColorSetting("Player Color", 0xFF55FFFF));
    private final ColorSetting mobColor = add(new ColorSetting("Mob Color", 0xFFFF5555));
    private final ColorSetting otherColor = add(new ColorSetting("Other Color", 0xFFFFFF55));
    private final BooleanSetting players = add(new BooleanSetting("Players", true));
    private final BooleanSetting mobs = add(new BooleanSetting("Mobs & Animals", true));
    private final BooleanSetting items = add(new BooleanSetting("Dropped Items", false));
    private final BooleanSetting projectiles = add(new BooleanSetting("Projectiles", false));
    private final BooleanSetting eyeLine = add(new BooleanSetting("Eye Height Line", true));
    private final BooleanSetting hideWalls = add(new BooleanSetting("Hide Behind Walls", true));
    private final BooleanSetting thick = add(new BooleanSetting("Thick Lines", false));
    private final NumberSetting maxDistance = add(new NumberSetting("Max Distance", 32, 4, 128, 4));

    public HitboxesModule() { super("Hitboxes", "Draws hitboxes in your own colors."); }
    @Override public Item icon() { return Items.BARRIER; }
    @Override public Category category() { return Category.VISUAL; }

    @Override
    public void onOverlay(DrawContext ctx, MinecraftClient mc, float tp) {
        if (mc.world == null) return;
        WorldToScreen w = WorldToScreen.create(mc, ctx, tp);
        if (w == null) return;
        int thickness = thick.get() ? 2 : 1;

        for (Entity e : mc.world.getEntities()) {
            if (e == w.camEntity) continue;
            int color;
            if (e instanceof PlayerEntity) { if (!players.get()) continue; color = playerColor.get(); }
            else if (e instanceof LivingEntity) { if (!mobs.get()) continue; color = mobColor.get(); }
            else if (e instanceof ItemEntity) { if (!items.get()) continue; color = otherColor.get(); }
            else if (e instanceof ProjectileEntity) { if (!projectiles.get()) continue; color = otherColor.get(); }
            else continue;

            Vec3d lerp = e.getLerpedPos(tp);
            if (w.camPos.distanceTo(lerp) > maxDistance.get()) continue;
            double h = e.getHeight();
            if (hideWalls.get() && !w.visible(mc, lerp.add(0, h * 0.5, 0))) continue;

            Vec3d cur = new Vec3d(e.getX(), e.getY(), e.getZ());
            Box box = e.getBoundingBox().offset(lerp.subtract(cur));
            Draw.box3D(ctx, w, box, color, thickness);
            if (eyeLine.get() && e instanceof LivingEntity) {
                double eyeY = box.minY + h * 0.9;
                Draw.box3D(ctx, w, new Box(box.minX, eyeY - 0.005, box.minZ, box.maxX, eyeY + 0.005, box.maxZ),
                        0xFFFF2222, 1);
            }
        }
    }
}
