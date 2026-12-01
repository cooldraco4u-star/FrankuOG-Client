package com.frankuog.client.module;

import com.frankuog.client.FrankuOGClient;
import com.frankuog.client.setting.NumberSetting;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/** Hold the zoom key (default C) to zoom in. */
public class ZoomModule extends Module {
    private final NumberSetting zoomFov = add(new NumberSetting("Zoom FOV", 30, 5, 60, 1));
    private final KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.frankuog.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, FrankuOGClient.CATEGORY));
    private Integer savedFov = null;

    public ZoomModule() { super("Zoom", "Hold C to zoom in."); }

    @Override
    public void onTick(MinecraftClient mc) {
        if (key.isPressed() && mc.currentScreen == null) {
            if (savedFov == null) savedFov = mc.options.getFov().getValue();
            mc.options.getFov().setValue(zoomFov.intValue());
        } else {
            restore(mc);
        }
    }

    @Override public void onDisable(MinecraftClient mc) { restore(mc); }

    private void restore(MinecraftClient mc) {
        if (savedFov != null) {
            mc.options.getFov().setValue(savedFov);
            savedFov = null;
        }
    }
}
