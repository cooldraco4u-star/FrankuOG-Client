package com.frankuog.client.module;

import net.minecraft.item.Item;
import net.minecraft.item.Items;

/** ON = the FrankuOG pause menu, OFF = the normal vanilla pause menu. */
public class MenuModule extends Module {
    public MenuModule() {
        super("FrankuOG Menu", "Use the FrankuOG pause menu instead of the vanilla one.");
        setEnabledRaw(true);
    }
    @Override public Item icon() { return Items.NETHER_STAR; }
    @Override public Category category() { return Category.VISUAL; }
}
