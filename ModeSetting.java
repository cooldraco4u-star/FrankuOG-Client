package com.frankuog.client.setting;

import com.google.gson.JsonObject;

/** A setting with a few named choices; click to cycle. */
public class ModeSetting extends Setting {
    private final String[] options;
    private int index;

    public ModeSetting(String name, String def, String... options) {
        super(name);
        this.options = options;
        for (int i = 0; i < options.length; i++) if (options[i].equals(def)) index = i;
    }

    public String get() { return options[index]; }
    public boolean is(String s) { return options[index].equals(s); }
    public void cycle() { index = (index + 1) % options.length; }

    @Override public void write(JsonObject o) { o.addProperty(getName(), options[index]); }
    @Override public void read(JsonObject o) {
        if (!o.has(getName())) return;
        String v = o.get(getName()).getAsString();
        for (int i = 0; i < options.length; i++) if (options[i].equals(v)) index = i;
    }
}
