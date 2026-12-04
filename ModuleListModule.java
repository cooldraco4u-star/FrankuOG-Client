package com.frankuog.client.module;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import com.frankuog.client.FrankuOGClient;
import net.minecraft.client.MinecraftClient;
import java.util.ArrayList;
import java.util.List;

public class ModuleListModule extends TextHudModule {
    public ModuleListModule() {
        super("Module List", "Lists your enabled modules.");
        setEnabledRaw(true);
    }

    @Override protected boolean rightAlign() { return true; }
    @Override public int defaultX(int sw, int sh) { return sw - 100; }
    @Override public int defaultY(int sw, int sh) { return 4; }

    @Override
    protected List<String> lines(MinecraftClient mc) {
        List<String> out = new ArrayList<>();
        for (Module m : FrankuOGClient.MODULES.all()) {
            if (m.isEnabled() && m != this && !(m instanceof WatermarkModule)) out.add(m.getName());
        }
        out.sort((a, b) -> mc.textRenderer.getWidth(b) - mc.textRenderer.getWidth(a));
        return out;
    }

    @Override public Item icon() { return Items.WRITABLE_BOOK; }
}
