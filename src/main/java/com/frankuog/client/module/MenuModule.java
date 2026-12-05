package com.frankuog.client.module;

import com.frankuog.client.cape.CapeManager;
import com.frankuog.client.cape.CapeNet;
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

    @Override public void writeExtra(JsonObject o) {
        o.addProperty("cape", CapeManager.selected);
        o.addProperty("server", CapeNet.serverOverride == null ? "" : CapeNet.serverOverride);
        o.addProperty("key", CapeNet.secret);
    }
    @Override public void readExtra(JsonObject o) {
        if (o.has("cape")) {
            String c = o.get("cape").getAsString();
            CapeManager.selected = (c.isEmpty() || CapeManager.exists(c)) ? c : "";
        }
        if (o.has("server")) CapeNet.serverOverride = o.get("server").getAsString();
        if (o.has("key") && o.get("key").getAsString().length() >= 16) CapeNet.secret = o.get("key").getAsString();
    }
}
