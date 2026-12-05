package com.frankuog.client.module;

import com.frankuog.client.setting.BooleanSetting;
import com.frankuog.client.setting.NumberSetting;
import net.minecraft.client.particle.BillboardParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.registry.Registries;

/** Recolours the crit particles (and optionally enchanted-hit sparkles) with your own colour. */
public class CritColorModule extends Module {
    private static CritColorModule instance;

    private final NumberSetting red = add(new NumberSetting("Red", 255, 0, 255, 5));
    private final NumberSetting green = add(new NumberSetting("Green", 90, 0, 255, 5));
    private final NumberSetting blue = add(new NumberSetting("Blue", 0, 0, 255, 5));
    private final BooleanSetting rainbow = add(new BooleanSetting("Rainbow", false));
    private final BooleanSetting enchanted = add(new BooleanSetting("Also Enchanted Hits", true));

    public CritColorModule() { super("Crit Color", "Colour of crit particles."); instance = this; }
    @Override public Item icon() { return Items.DIAMOND_SWORD; }
    @Override public Category category() { return Category.VISUAL; }

    /** Called by the particle mixin after a particle was created. */
    public static void apply(ParticleEffect effect, Particle particle) {
        if (instance == null || !instance.isEnabled() || !(particle instanceof BillboardParticle bp)) return;
        String p = Registries.PARTICLE_TYPE.getId(effect.getType()).getPath();
        if (!(p.equals("crit") || (instance.enchanted.get() && p.equals("enchanted_hit")))) return;
        float r, g, b;
        if (instance.rainbow.get()) {
            float h = (System.currentTimeMillis() / 12 % 360) / 60f;
            int i = (int) h; float f = h - i, q = 1 - f;
            switch (i % 6) {
                case 0 -> { r = 1; g = f; b = 0; }
                case 1 -> { r = q; g = 1; b = 0; }
                case 2 -> { r = 0; g = 1; b = f; }
                case 3 -> { r = 0; g = q; b = 1; }
                case 4 -> { r = f; g = 0; b = 1; }
                default -> { r = 1; g = 0; b = q; }
            }
        } else {
            r = (float) (instance.red.get() / 255.0);
            g = (float) (instance.green.get() / 255.0);
            b = (float) (instance.blue.get() / 255.0);
        }
        bp.setColor(r, g, b);
    }
}
