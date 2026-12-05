package com.frankuog.client.module;

import com.frankuog.client.cape.CapeManager;
import com.google.gson.JsonObject;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

/** ON = the FrankuOG pause menu, OFF = the normal vanilla pause menu. Also remembers your cape. */
public class MenuModule extends Module {
    public MenuModule() {
        super("FrankuOG Menu", "Use the FrankuOG pause menu instead of the vanilla one.");
        setEnabledRaw(true);
    }
    @Override public Item icon() { return Items.NETHER_STAR; }
    @Override public Category category() { return Category.VISUAL; }

    @Override public void writeExtra(JsonObject o) { o.addProperty("cape", CapeManager.selected); }
    @Override public void readExtra(JsonObject o) {
        if (o.has("cape")) {
            String c = o.get("cape").getAsString();
            CapeManager.selected = (c.isEmpty() || CapeManager.exists(c)) ? c : "";
        }
    }
}
