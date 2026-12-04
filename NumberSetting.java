package com.frankuog.client.setting;

import com.google.gson.JsonObject;

public class NumberSetting extends Setting {
    private double value;
    private final double min, max, step;

    public NumberSetting(String name, double def, double min, double max, double step) {
        super(name);
        this.min = min; this.max = max; this.step = step;
        set(def);
    }

    public double get() { return value; }
    public int intValue() { return (int) Math.round(value); }
    public double fraction() { return (value - min) / (max - min); }
    public void setFraction(double f) { set(min + Math.max(0, Math.min(1, f)) * (max - min)); }

    public void set(double x) {
        double v = Math.max(min, Math.min(max, x));
        v = Math.round(v / step) * step;
        value = Math.max(min, Math.min(max, Math.round(v * 1000) / 1000.0));
    }

    public String display() {
        return step >= 1 ? String.valueOf(intValue()) : String.format("%.1f", value);
    }

    @Override public void write(JsonObject o) { o.addProperty(getName(), value); }
    @Override public void read(JsonObject o) {
        if (o.has(getName())) set(o.get(getName()).getAsDouble());
    }
}
