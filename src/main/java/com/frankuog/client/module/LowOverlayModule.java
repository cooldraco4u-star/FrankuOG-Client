package com.frankuog.client.module;

import com.frankuog.client.setting.NumberSetting;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

/** Makes the shield you hold smaller and lower on screen so it does not block your view. */
public class LowOverlayModule extends Module {
    private static LowOverlayModule instance;

    private final NumberSetting shieldScale = add(new NumberSetting("Shield Size", 0.65, 0.3, 1.0, 0.05));
    private final NumberSetting shieldDrop = add(new NumberSetting("Shield Lower", 0.25, 0.0, 0.6, 0.05));

    public LowOverlayModule() { super("Low Fire & Shield", "Smaller shield (and fire) on screen."); instance = this; }
    @Override public Item icon() { return Items.SHIELD; }
    @Override public Category category() { return Category.VISUAL; }

    public static boolean active() { return instance != null && instance.isEnabled(); }
    public static float scale() { return (float) instance.shieldScale.get(); }
    public static float drop() { return (float) instance.shieldDrop.get(); }
}
