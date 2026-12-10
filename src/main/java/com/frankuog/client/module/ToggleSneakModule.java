package com.frankuog.client.module;

import com.frankuog.client.setting.BooleanSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import java.util.List;

/** Press the sneak key once to keep sneaking, press again to stop. */
public class ToggleSneakModule extends TextHudModule {
    private final BooleanSetting pauseFlying = add(new BooleanSetting("Not While Flying", true));
    private boolean toggled;
    private boolean applied;

    public ToggleSneakModule() { super("Toggle Sneak", "Press sneak once to keep sneaking."); }
    @Override public int defaultY(int sw, int sh) { return sh - 90; }
    @Override public Item icon() { return Items.LEATHER_LEGGINGS; }
    @Override public Category category() { return Category.MOVEMENT; }

    @Override
    public void onPreTick(MinecraftClient mc) {
        if (mc.currentScreen != null) return;
        KeyBinding k = mc.options.sneakKey;
        while (k.wasPressed()) toggled = !toggled;
        boolean flying = pauseFlying.get() && mc.player.getAbilities().flying;
        if (toggled && !flying) {
            k.setPressed(true);
            applied = true;
        } else if (applied) {
            k.setPressed(false);          // just switched off: stop sneaking even though the key is still down
            applied = false;
        }
    }

    @Override
    public void onDisable(MinecraftClient mc) {
        if (applied) mc.options.sneakKey.setPressed(false);
        toggled = false;
        applied = false;
    }

    @Override
    protected List<String> lines(MinecraftClient mc) {
        return toggled ? List.of("[Sneaking (Toggled)]") : List.of();
    }
}
