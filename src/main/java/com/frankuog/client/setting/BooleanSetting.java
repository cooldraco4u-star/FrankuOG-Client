package com.frankuog.client.setting;

import com.google.gson.JsonObject;

public class BooleanSetting extends Setting {
    private boolean value;
    public BooleanSetting(String name, boolean def) { super(name); this.value = def; }
    public boolean get() { return value; }
    public void toggle() { value = !value; }
    @Override public void write(JsonObject o) { o.addProperty(getName(), value); }
    @Override public void read(JsonObject o) {
        if (o.has(getName())) value = o.get(getName()).getAsBoolean();
    }
}
