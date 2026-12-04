package com.frankuog.client.module;

import com.frankuog.client.gui.ScreenshotsScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

/** Browse the screenshots you took in Minecraft. */
public class ScreenshotsModule extends Module {
    public ScreenshotsModule() { super("Screenshots", "Browse your Minecraft screenshots."); }
    @Override public Item icon() { return Items.PAINTING; }
    @Override public Category category() { return Category.VISUAL; }
    @Override public boolean hasEditor() { return true; }
    @Override public void openEditor(MinecraftClient mc, Screen parent) { mc.setScreen(new ScreenshotsScreen(parent)); }
}
