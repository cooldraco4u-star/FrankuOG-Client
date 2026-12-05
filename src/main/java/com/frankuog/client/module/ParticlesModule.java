package com.frankuog.client.module;

import com.frankuog.client.setting.BooleanSetting;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.registry.Registries;

/** Turn groups of particles on or off. A switch that is OFF hides that kind of particle. */
public class ParticlesModule extends Module {
    private static ParticlesModule instance;

    private final BooleanSetting all = add(new BooleanSetting("All Particles", true));
    private final BooleanSetting explosions = add(new BooleanSetting("Explosions", true));
    private final BooleanSetting effects = add(new BooleanSetting("Potion Effects", true));
    private final BooleanSetting items = add(new BooleanSetting("Eating & Item Break", true));
    private final BooleanSetting blocks = add(new BooleanSetting("Block Break & Dust", true));
    private final BooleanSetting crits = add(new BooleanSetting("Hits & Crits", true));
    private final BooleanSetting smoke = add(new BooleanSetting("Smoke", true));
    private final BooleanSetting fire = add(new BooleanSetting("Fire & Lava", true));
    private final BooleanSetting hearts = add(new BooleanSetting("Hearts & Villagers", true));
    private final BooleanSetting water = add(new BooleanSetting("Water & Bubbles", true));
    private final BooleanSetting portal = add(new BooleanSetting("Portals", true));
    private final BooleanSetting totem = add(new BooleanSetting("Totem", true));
    private final BooleanSetting redstone = add(new BooleanSetting("Redstone & Dust", true));

    public ParticlesModule() {
        super("Particles", "Turn particle groups on or off.");
        instance = this;
    }

    @Override public Item icon() { return Items.FIREWORK_STAR; }
    @Override public Category category() { return Category.VISUAL; }

    /** Used by the particle mixin: true if this particle should NOT be shown. */
    public static boolean blocks(ParticleEffect effect) {
        if (instance == null || !instance.isEnabled()) return false;
        if (!instance.all.get()) return true;
        String p = Registries.PARTICLE_TYPE.getId(effect.getType()).getPath();
        ParticlesModule m = instance;
        if (p.equals("explosion") || p.equals("explosion_emitter") || p.equals("poof") || p.equals("flash")
                || p.equals("gust") || p.equals("gust_emitter_large") || p.equals("gust_emitter_small")) return !m.explosions.get();
        if (p.equals("effect") || p.equals("entity_effect") || p.equals("instant_effect")
                || p.equals("ambient_entity_effect") || p.equals("witch")) return !m.effects.get();
        if (p.equals("item") || p.startsWith("item_")) return !m.items.get();
        if (p.equals("block") || p.equals("falling_dust") || p.equals("dust_pillar") || p.equals("block_crumble")) return !m.blocks.get();
        if (p.equals("crit") || p.equals("enchanted_hit") || p.equals("damage_indicator") || p.equals("sweep_attack")) return !m.crits.get();
        if (p.contains("smoke")) return !m.smoke.get();
        if (p.contains("flame") || p.contains("lava") || p.equals("fire")) return !m.fire.get();
        if (p.equals("heart") || p.equals("angry_villager") || p.equals("happy_villager")) return !m.hearts.get();
        if (p.equals("splash") || p.equals("bubble") || p.equals("bubble_pop") || p.equals("rain") || p.equals("fishing")
                || p.equals("underwater") || p.contains("water") || p.equals("current_down") || p.startsWith("bubble_column")
                || p.equals("dolphin")) return !m.water.get();
        if (p.equals("portal") || p.equals("reverse_portal")) return !m.portal.get();
        if (p.equals("totem_of_undying")) return !m.totem.get();
        if (p.equals("dust") || p.equals("dust_color_transition")) return !m.redstone.get();
        return false;
    }
}
