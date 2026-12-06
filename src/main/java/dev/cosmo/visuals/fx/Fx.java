package dev.cosmo.visuals.fx;

import dev.cosmo.visuals.core.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

/**
 * The only place that talks to the particle engine.
 * Has a per-tick budget so effects can never flood the game.
 */
public final class Fx {
    public static final String[] STYLE_NAMES = {
            "Theme", "Spark", "Star", "Crit", "Firework", "Soul fire", "Glow", "Flame", "Snow", "Magic", "Witch", "Totem"
    };

    private static final ParticleOptions[] FIXED = {
            null,
            ParticleTypes.ELECTRIC_SPARK,
            ParticleTypes.END_ROD,
            ParticleTypes.CRIT,
            ParticleTypes.FIREWORK,
            ParticleTypes.SOUL_FIRE_FLAME,
            ParticleTypes.GLOW,
            ParticleTypes.FLAME,
            ParticleTypes.SNOWFLAKE,
            ParticleTypes.ENCHANT,
            ParticleTypes.WITCH,
            ParticleTypes.TOTEM_OF_UNDYING
    };

    public static int maxPerTick = 80;
    public static double multiplier = 1.0;
    private static int budget = 80;

    private Fx() {}

    public static void newTick() {
        budget = maxPerTick;
    }

    /** scale a base particle count by the quality setting */
    public static int count(int base) {
        return Math.max(1, (int) Math.round(base * multiplier));
    }

    /** style 0 = coloured by the theme (t = position in the gradient), others = vanilla particles */
    public static ParticleOptions particle(int style, float t, float size) {
        int s = Math.floorMod(style, FIXED.length);
        if (s == 0) {
            int rgb = Theme.at(System.currentTimeMillis(), t) & 0xFFFFFF;
            return new DustParticleOptions(rgb, Math.max(0.4f, Math.min(2.0f, size)));
        }
        return FIXED[s];
    }

    public static void spawn(ParticleOptions p, double x, double y, double z, double vx, double vy, double vz) {
        if (budget <= 0) return;
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        budget--;
        level.addParticle(p, x, y, z, vx, vy, vz);
    }
}
