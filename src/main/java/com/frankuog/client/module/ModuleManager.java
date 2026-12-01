package com.frankuog.client.module;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        modules.add(new WatermarkModule());
        modules.add(new ModuleListModule());
        modules.add(new ToggleSprintModule());
        modules.add(new ZoomModule());
        modules.add(new FullbrightModule());
        modules.add(new FreecamModule());
        modules.add(new NoHurtCamModule());
        modules.add(new InfoHudModule());
        modules.add(new KeystrokesModule());
        modules.add(new CpsModule());
        modules.add(new ArmorHudModule());
        modules.add(new PotionHudModule());
    }

    public List<Module> all() { return modules; }

    public <T extends Module> T get(Class<T> type) {
        for (Module m : modules) if (type.isInstance(m)) return type.cast(m);
        throw new IllegalArgumentException("No module of type " + type);
    }
}
