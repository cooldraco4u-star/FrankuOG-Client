package com.frankuog.client.setting;

import com.google.gson.JsonObject;

public abstract class Setting {
    private final String name;
    protected Setting(String name) { this.name = name; }
    public String getName() { return name; }
    public abstract void write(JsonObject o);
    public abstract void read(JsonObject o);
}
