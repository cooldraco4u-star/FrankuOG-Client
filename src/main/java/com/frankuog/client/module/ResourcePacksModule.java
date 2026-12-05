package com.frankuog.client.module;

import com.frankuog.client.setting.BooleanSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import java.util.ArrayList;
import java.util.List;

/** Lists the resource packs you have turned on. */
public class ResourcePacksModule extends TextHudModule {
    private final BooleanSetting title = add(new BooleanSetting("Show Title", true));

    public ResourcePacksModule() { super("Resource Packs", "Shows which resource packs you are using."); }
    @Override public int defaultY(int sw, int sh) { return 172; }
    @Override public Item icon() { return Items.BOOKSHELF; }

    @Override
    protected List<String> lines(MinecraftClient mc) {
        List<String> out = new ArrayList<>();
        if (title.get()) out.add("Resource Packs:");
        int n = 0;
        for (String id : mc.options.resourcePacks) {
            if (id.equals("vanilla") || id.equals("fabric") || id.startsWith("mod_") || id.startsWith("fabric/")) continue;
            String name = id.startsWith("file/") ? id.substring(5) : id;
            if (name.toLowerCase().endsWith(".zip")) name = name.substring(0, name.length() - 4);
            out.add(" " + name);
            n++;
        }
        if (n == 0) out.add(" none");
        return out;
    }
}
