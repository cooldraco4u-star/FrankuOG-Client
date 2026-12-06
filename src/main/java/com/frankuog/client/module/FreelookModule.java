package com.frankuog.client.module;

import com.frankuog.client.FrankuOGClient;
import com.frankuog.client.setting.BooleanSetting;
import com.frankuog.client.setting.ModeSetting;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

/** Look around freely with the mouse while your character keeps facing (and walking) the same way. */
public class FreelookModule extends Module {
    private static FreelookModule instance;

    private final ModeSetting activation = add(new ModeSetting("Activation", "Hold", "Hold", "Toggle"));
    private final BooleanSetting thirdPerson = add(new BooleanSetting("Switch To Third Person", true));
    private final BooleanSetting invertPitch = add(new BooleanSetting("Invert Pitch", false));
    private final KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.frankuog.freelook", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, FrankuOGClient.CATEGORY));

    private boolean active, toggled;
    private float yaw, pitch, anchorYaw, anchorPitch;
    private Perspective savedPerspective;

    public FreelookModule() {
        super("Freelook", "Hold the key and look around without turning your character.");
        instance = this;
        setEnabledRaw(true);
    }

    @Override public Item icon() { return Items.ENDER_EYE; }
    @Override public Category category() { return Category.VISUAL; }

    // ---- used by the mixins ----
    public static boolean isActive() { return instance != null && instance.active && instance.isEnabled(); }
    public static float yaw() { return instance.yaw; }
    public static float pitch() { return instance.pitch; }

    /** Mouse movement while active (same scale the game uses for turning). */
    public static void look(double dx, double dy) {
        if (instance == null) return;
        instance.yaw += (float) (dx * 0.15);
        instance.pitch = MathHelper.clamp(instance.pitch + (float) (dy * 0.15) * (instance.invertPitch.get() ? -1f : 1f), -90f, 90f);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        boolean want;
        if (activation.is("Toggle")) {
            while (key.wasPressed()) toggled = !toggled;
            want = toggled;
        } else {
            toggled = false;
            while (key.wasPressed()) { /* drain */ }
            want = key.isPressed();
        }
        if (mc.currentScreen != null) want = false;
        if (want && !active) start(mc);
        else if (!want && active) stop(mc);
    }

    @Override public void onDisable(MinecraftClient mc) { if (active) stop(mc); toggled = false; }

    @Override
    public void onFrame(MinecraftClient mc) {
        // fallback: if the game turned the player instead, move that turn onto the free camera
        if (!active || mc.player == null) return;
        float dy = mc.player.getYaw() - anchorYaw, dp = mc.player.getPitch() - anchorPitch;
        if (dy != 0 || dp != 0) {
            yaw += dy;
            pitch = MathHelper.clamp(pitch + dp, -90f, 90f);
            mc.player.setYaw(anchorYaw);
            mc.player.setPitch(anchorPitch);
        }
    }

    private void start(MinecraftClient mc) {
        active = true;
        yaw = mc.player.getYaw();
        pitch = mc.player.getPitch();
        anchorYaw = yaw;
        anchorPitch = pitch;
        if (thirdPerson.get()) {
            savedPerspective = mc.options.getPerspective();
            mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        }
    }

    private void stop(MinecraftClient mc) {
        active = false;
        if (savedPerspective != null) {
            mc.options.setPerspective(savedPerspective);
            savedPerspective = null;
        }
    }
}
