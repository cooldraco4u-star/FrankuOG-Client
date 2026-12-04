package com.frankuog.client.module;

import com.frankuog.client.FrankuOGClient;
import com.frankuog.client.setting.Setting;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import com.google.gson.JsonObject;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    private final String name;
    private final String description;
    private boolean enabled;
    private final List<Setting> settings = new ArrayList<>();
    private final KeyBinding toggleKey;

    public int hudX, hudY;
    private boolean placed;

    protected Module(String name, String description) { this(name, description, GLFW.GLFW_KEY_UNKNOWN); }

    protected Module(String name, String description, int defaultKey) {
        this.name = name;
        this.description = description;
        this.toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.frankuog.toggle." + name.toLowerCase().replace(' ', '_'),
                InputUtil.Type.KEYSYM, defaultKey, FrankuOGClient.CATEGORY));
    }

    protected <S extends Setting> S add(S s) { settings.add(s); return s; }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public List<Setting> getSettings() { return settings; }
    public KeyBinding getToggleKey() { return toggleKey; }

    public boolean isEnabled() { return enabled; }
    public void setEnabledRaw(boolean e) { enabled = e; }
    public boolean isPersistent() { return true; }

    public void toggle() {
        enabled = !enabled;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (enabled) onEnable(mc); else onDisable(mc);
    }

    // ---- menu info ----
    public Category category() { return hasHud() ? Category.HUD : Category.VISUAL; }
    public Item icon() { return Items.PAPER; }

    // ---- optional editor screen + extra saved data ----
    public boolean hasEditor() { return false; }
    public void openEditor(MinecraftClient mc, Screen parent) {}
    public void writeExtra(JsonObject o) {}
    public void readExtra(JsonObject o) {}

    // ---- lifecycle hooks ----
    /** Free-form drawing on top of the screen (not draggable). */
    public void onOverlay(DrawContext ctx, MinecraftClient mc, float tickProgress) {}
    /** Mouse wheel. Return true to stop the game from also using the scroll (e.g. hotbar). */
    public boolean onScroll(MinecraftClient mc, double dy) { return false; }
    public void onEnable(MinecraftClient mc) {}
    public void onDisable(MinecraftClient mc) {}
    public void onPreTick(MinecraftClient mc) {}
    public void onTick(MinecraftClient mc) {}
    public void onFrame(MinecraftClient mc) {}

    // ---- draggable HUD API ----
    public boolean hasHud() { return false; }
    public int getHudWidth(MinecraftClient mc) { return 0; }
    public int getHudHeight(MinecraftClient mc) { return 0; }
    public void renderHud(DrawContext ctx, MinecraftClient mc, int x, int y) {}
    public int defaultX(int sw, int sh) { return 4; }
    public int defaultY(int sw, int sh) { return 40; }

    public boolean isPlaced() { return placed; }
    public void setPlaced(boolean p) { placed = p; }
    public void resetPosition() { placed = false; }

    public void ensurePlaced(int sw, int sh) {
        if (!placed) {
            hudX = defaultX(sw, sh);
            hudY = defaultY(sw, sh);
            placed = true;
        }
    }
    public int clampX(int sw, int w) { return Math.max(0, Math.min(hudX, sw - w)); }
    public int clampY(int sh, int h) { return Math.max(0, Math.min(hudY, sh - h)); }
}
