package com.frankuog.client.setting;

import com.google.gson.JsonObject;

/** A color picked from a fixed palette; click to cycle. */
public class ColorSetting extends Setting {
    public static final int[] PALETTE = {
            0xFFFFFFFF, 0xFFFFA500, 0xFF55FF55, 0xFF55FFFF,
            0xFFFF5555, 0xFFFFFF55, 0xFFFF55FF, 0xFF5555FF };
    private int value;

    public ColorSetting(String name, int def) { super(name); this.value = def; }
    public int get() { return value; }

    public void cycle() {
        int idx = 0;
        for (int i = 0; i < PALETTE.length; i++) if (PALETTE[i] == value) idx = i;
        value = PALETTE[(idx + 1) % PALETTE.length];
    }

    @Override public void write(JsonObject o) { o.addProperty(getName(), value); }
    @Override public void read(JsonObject o) {
        if (o.has(getName())) value = o.get(getName()).getAsInt();
    }
}
