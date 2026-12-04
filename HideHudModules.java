package com.frankuog.client.module;

import net.minecraft.item.Item;
import net.minecraft.item.Items;

/** Switches: turning these ON hides the vanilla element. */
public final class HideHudModules {
    private HideHudModules() {}

    public static class BossBar extends Module {
        public BossBar() { super("Hide Boss Bar", "Hides the vanilla boss bar."); }
        @Override public Item icon() { return Items.DRAGON_HEAD; }
        @Override public Category category() { return Category.VISUAL; }
    }

    public static class Scoreboard extends Module {
        public Scoreboard() { super("Hide Scoreboard", "Hides the sidebar scoreboard."); }
        @Override public Item icon() { return Items.OAK_SIGN; }
        @Override public Category category() { return Category.VISUAL; }
    }
}
