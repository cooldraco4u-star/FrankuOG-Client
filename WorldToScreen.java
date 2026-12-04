package com.frankuog.client.util;

import com.frankuog.client.module.ZoomModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/** Projects world positions onto the 2D GUI so modules can draw labels and boxes on screen. */
public final class WorldToScreen {
    public final Vec3d camPos;
    public final Entity camEntity;
    private final Vec3d fwd, right, up;
    private final int sw, sh;
    private final double tanHalf, aspect;

    private WorldToScreen(Vec3d camPos, Entity camEntity, Vec3d fwd, Vec3d right, Vec3d up,
                          int sw, int sh, double tanHalf) {
        this.camPos = camPos; this.camEntity = camEntity;
        this.fwd = fwd; this.right = right; this.up = up;
        this.sw = sw; this.sh = sh; this.tanHalf = tanHalf;
        this.aspect = sw / (double) sh;
    }

    public static WorldToScreen create(MinecraftClient mc, DrawContext ctx, float tickProgress) {
        Entity ce = mc.getCameraEntity();
        if (ce == null) return null;
        Vec3d camPos = ce.getCameraPosVec(tickProgress);
        float yaw = ce.getYaw(tickProgress), pitch = ce.getPitch(tickProgress);
        Vec3d fwd = Vec3d.fromPolar(pitch, yaw);
        double yr = Math.toRadians(yaw);
        Vec3d right = new Vec3d(-Math.cos(yr), 0, -Math.sin(yr));
        Vec3d up = right.crossProduct(fwd);
        double fov = mc.options.getFov().getValue() * ZoomModule.currentFactor();
        return new WorldToScreen(camPos, ce, fwd, right, up,
                ctx.getScaledWindowWidth(), ctx.getScaledWindowHeight(),
                Math.tan(Math.toRadians(fov) / 2.0));
    }

    /** Returns {screenX, screenY, distanceAlongView} or null if the point is behind the camera. */
    public float[] project(Vec3d p) {
        Vec3d d = p.subtract(camPos);
        double z = d.dotProduct(fwd);
        if (z < 0.05) return null;
        double nx = d.dotProduct(right) / (z * tanHalf * aspect);
        double ny = d.dotProduct(up) / (z * tanHalf);
        return new float[]{ (float) (sw / 2.0 + nx * sw / 2.0), (float) (sh / 2.0 - ny * sh / 2.0), (float) z };
    }

    /** Screen rectangle {minX, minY, maxX, maxY} around a box, or null if any corner is behind the camera. */
    public float[] projectBox(Box b) {
        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        for (int i = 0; i < 8; i++) {
            Vec3d c = new Vec3d((i & 1) == 0 ? b.minX : b.maxX, (i & 2) == 0 ? b.minY : b.maxY,
                    (i & 4) == 0 ? b.minZ : b.maxZ);
            float[] s = project(c);
            if (s == null) return null;
            minX = Math.min(minX, s[0]); maxX = Math.max(maxX, s[0]);
            minY = Math.min(minY, s[1]); maxY = Math.max(maxY, s[1]);
        }
        return new float[]{ minX, minY, maxX, maxY };
    }

    /** True if nothing solid is between the camera and the point. */
    public boolean visible(MinecraftClient mc, Vec3d to) {
        if (mc.world == null) return false;
        HitResult hit = mc.world.raycast(new RaycastContext(camPos, to,
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, camEntity));
        return hit.getType() == HitResult.Type.MISS;
    }
}
