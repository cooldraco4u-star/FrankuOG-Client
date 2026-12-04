package com.frankuog.client.module;

import com.frankuog.client.FrankuOGClient;
import com.frankuog.client.setting.BooleanSetting;
import com.frankuog.client.setting.NumberSetting;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import org.lwjgl.glfw.GLFW;

/** Zoom key (default C). Hold or toggle, scroll to adjust, smooth in/out. */
public class ZoomModule extends Module {
    private static ZoomModule instance;
    /** Set by the game-renderer mixin; if it never becomes true the mixin did not apply. */
    public static volatile boolean mixinActive;

    private final BooleanSetting toggleMode = add(new BooleanSetting("Toggle Mode (off = Hold)", false));
    private final BooleanSetting scrollAdjust = add(new BooleanSetting("Scroll Zoom", true));
    private final NumberSetting startZoom = add(new NumberSetting("Starting Zoom", 4.0, 1.5, 24.0, 0.5));
    private final NumberSetting maxZoom = add(new NumberSetting("Maximum Zoom", 24.0, 2.0, 50.0, 1.0));
    private final NumberSetting zoomTime = add(new NumberSetting("Zoom In Time (ms)", 240, 0, 1000, 20));
    private final BooleanSetting lowerSens = add(new BooleanSetting("Lower Sensitivity", true));
    private final KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.frankuog.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, FrankuOGClient.CATEGORY));

    private boolean zooming, toggled;
    private double level = 4.0;
    private double current = 1.0;
    private long lastNanos;
    private Double savedSens;
    private Integer savedFov;

    public ZoomModule() {
        super("Zoom", "Hold or toggle the zoom key. Scroll to change the zoom level.");
        instance = this;
        setEnabledRaw(true);
    }

    /** Called by the game-renderer mixin every frame: multiplier applied to the field of view. */
    public static double currentFactor() {
        return instance == null ? 1.0 : instance.factor();
    }

    private double factor() {
        long now = System.nanoTime();
        double dt = lastNanos == 0 ? 0 : Math.min((now - lastNanos) / 1.0e9, 0.1);
        lastNanos = now;
        double target = (isEnabled() && zooming) ? 1.0 / level : 1.0;
        double t = zoomTime.get() / 1000.0;
        if (t <= 0) current = target;
        else current += (target - current) * (1.0 - Math.exp(-dt * 4.6 / t));
        if (Math.abs(current - target) < 0.0005) current = target;
        return current;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        boolean want;
        if (toggleMode.get()) {
            while (key.wasPressed()) toggled = !toggled;
            want = toggled && mc.currentScreen == null;
        } else {
            toggled = false;
            while (key.wasPressed()) { /* drain */ }
            want = key.isPressed() && mc.currentScreen == null;
        }
        if (want && !zooming) { zooming = true; level = Math.min(startZoom.get(), maxZoom.get()); }
        else if (!want && zooming) zooming = false;
        updateSensitivity(mc);

        // Fallback if the FOV hook did not apply: use the normal FOV option (limited to 30 and up).
        if (zooming && !mixinActive) {
            if (savedFov == null) savedFov = mc.options.getFov().getValue();
            mc.options.getFov().setValue(Math.max(30, Math.min(110, (int) (savedFov / level))));
        } else if (savedFov != null) {
            mc.options.getFov().setValue(savedFov);
            savedFov = null;
        }
    }

    @Override
    public boolean onScroll(MinecraftClient mc, double dy) {
        if (!zooming || !scrollAdjust.get() || mc.currentScreen != null || dy == 0) return false;
        level = Math.max(1.5, Math.min(maxZoom.get(), level * (dy > 0 ? 1.15 : 1.0 / 1.15)));
        return true;
    }

    @Override
    public void onDisable(MinecraftClient mc) {
        zooming = false;
        toggled = false;
        updateSensitivity(mc);
        if (savedFov != null) { mc.options.getFov().setValue(savedFov); savedFov = null; }
    }

    @Override public boolean isPersistent() { return false; }

    private void updateSensitivity(MinecraftClient mc) {
        if (zooming && lowerSens.get()) {
            if (savedSens == null) savedSens = mc.options.getMouseSensitivity().getValue();
            mc.options.getMouseSensitivity().setValue(Math.max(0.0, savedSens / Math.sqrt(level)));
        } else if (savedSens != null) {
            mc.options.getMouseSensitivity().setValue(savedSens);
            savedSens = null;
        }
    }

    @Override public Item icon() { return Items.SPYGLASS; }
    @Override public Category category() { return Category.VISUAL; }
}
