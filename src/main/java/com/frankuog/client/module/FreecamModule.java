package com.frankuog.client.module;

import com.frankuog.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

/**
 * Detaches the camera from your player so you can fly around while your character stays put.
 * The camera is a client-only dummy entity; your real player's input is blocked while active.
 */
public class FreecamModule extends Module {
    private final NumberSetting speed = add(new NumberSetting("Speed", 0.8, 0.1, 5.0, 0.1));

    private OtherClientPlayerEntity cam;
    private float savedYaw, savedPitch;
    private long lastNanos;

    public FreecamModule() { super("Freecam", "Fly the camera around without moving your player.", GLFW.GLFW_KEY_F6); }

    @Override public boolean isPersistent() { return false; }

    @Override
    public void onEnable(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) { setEnabledRaw(false); return; }
        cam = new OtherClientPlayerEntity(mc.world, mc.player.getGameProfile());
        cam.copyPositionAndRotation(mc.player);
        savedYaw = mc.player.getYaw();
        savedPitch = mc.player.getPitch();
        lastNanos = 0;
        mc.setCameraEntity(cam);
    }

    @Override public void onDisable(MinecraftClient mc) { restore(mc); }

    /** Called when leaving a world. */
    public void reset() { cam = null; setEnabledRaw(false); }

    private void restore(MinecraftClient mc) {
        cam = null;
        if (mc.player != null) mc.setCameraEntity(mc.player);
        KeyBinding.updatePressedStates();
    }

    @Override
    public void onPreTick(MinecraftClient mc) {
        if (cam == null || mc.getCameraEntity() != cam) {   // respawned or lost the camera
            if (isEnabled()) { setEnabledRaw(false); restore(mc); }
            return;
        }
        // Block the real player's controls this tick.
        GameOptions o = mc.options;
        KeyBinding[] blocked = { o.forwardKey, o.backKey, o.leftKey, o.rightKey, o.jumpKey,
                o.sneakKey, o.sprintKey, o.attackKey, o.useKey };
        for (KeyBinding k : blocked) {
            k.setPressed(false);
            while (k.wasPressed()) { /* consume */ }
        }
        update(mc);
    }

    @Override public void onFrame(MinecraftClient mc) { update(mc); }

    private void update(MinecraftClient mc) {
        if (cam == null || mc.player == null) return;
        long now = System.nanoTime();
        double dt = lastNanos == 0 ? 0 : Math.min((now - lastNanos) / 1.0e9, 0.1);
        lastNanos = now;

        // Mouse look turns the real player; move that rotation onto the camera and put the player back.
        ClientPlayerEntity p = mc.player;
        float yaw = cam.getYaw() + (p.getYaw() - savedYaw);
        float pitch = MathHelper.clamp(cam.getPitch() + (p.getPitch() - savedPitch), -90f, 90f);
        p.setYaw(savedYaw);
        p.setPitch(savedPitch);

        // Movement (read raw keys because the game's own key states are blocked).
        Vec3d move = Vec3d.ZERO;
        if (mc.currentScreen == null) {
            GameOptions o = mc.options;
            double yawRad = Math.toRadians(yaw);
            Vec3d fwd = Vec3d.fromPolar(pitch, yaw);
            Vec3d right = new Vec3d(-Math.cos(yawRad), 0, -Math.sin(yawRad));
            if (down(mc, o.forwardKey)) move = move.add(fwd);
            if (down(mc, o.backKey)) move = move.subtract(fwd);
            if (down(mc, o.rightKey)) move = move.add(right);
            if (down(mc, o.leftKey)) move = move.subtract(right);
            if (down(mc, o.jumpKey)) move = move.add(0, 1, 0);
            if (down(mc, o.sneakKey)) move = move.add(0, -1, 0);
            double boost = down(mc, o.sprintKey) ? 2.5 : 1.0;
            if (move.lengthSquared() > 1.0e-6) {
                move = move.normalize().multiply(speed.get() * 20.0 * dt * boost);
            }
        }
        cam.refreshPositionAndAngles(cam.getX() + move.x, cam.getY() + move.y, cam.getZ() + move.z, yaw, pitch);
    }

    private static boolean down(MinecraftClient mc, KeyBinding kb) {
        try {
            InputUtil.Key k = InputUtil.fromTranslationKey(kb.getBoundKeyTranslationKey());
            long h = mc.getWindow().getHandle();
            if (k.getCategory() == InputUtil.Type.MOUSE) {
                return GLFW.glfwGetMouseButton(h, k.getCode()) == GLFW.GLFW_PRESS;
            }
            return k.getCode() >= 0 && GLFW.glfwGetKey(h, k.getCode()) == GLFW.GLFW_PRESS;
        } catch (Exception e) {
            return false;
        }
    }
}
