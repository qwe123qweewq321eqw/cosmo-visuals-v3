package dev.cosmo.visuals.core;

import net.minecraft.util.Mth;

/** One colour theme for the whole mod. All colours come back as opaque ARGB. */
public final class Theme {
    public static final String[] NAMES = {"Cosmo", "Rainbow", "Fire", "Ocean", "Sakura", "Mint", "Mono", "Aurora", "Sunset", "Neon", "Custom"};

    private static final int[][] STOPS = {
            {0x8E5BFF, 0x4FA8FF, 0x38E1D3, 0xC77DFF},   // Cosmo
            {},                                          // Rainbow (computed)
            {0xFF3B30, 0xFF9500, 0xFFD60A, 0xFF6A3D},   // Fire
            {0x0A84FF, 0x30D5C8, 0x64D2FF, 0x5E7BFF},   // Ocean
            {0xFF8FB8, 0xFFC2E0, 0xFF6FA5, 0xFFB3D1},   // Sakura
            {0x34D399, 0x6EE7B7, 0x22D3EE, 0x86EFAC},   // Mint
            {0xFFFFFF, 0x9CA3AF, 0xE5E7EB, 0x6B7280},   // Mono
            {0x00F5A0, 0x00D9F5, 0x7B61FF, 0xFF5CE1},   // Aurora
            {0xFF512F, 0xDD2476, 0xFFB347, 0xFF6B9D},   // Sunset
            {0xFF00E5, 0x00E5FF, 0xCCFF00, 0xFF3D00},   // Neon
            {}                                           // Custom (computed, always last)
    };

    // filled by ThemeModule
    public static Setting.Mode palette;
    public static Setting.Num customHue;
    public static Setting.Num speed;

    private Theme() {}

    public static int selected() {
        return palette == null ? 0 : palette.index;
    }

    /** colour at position t (0..1, wraps around) in the selected palette */
    public static int color(float t) {
        return colorFor(selected(), t);
    }

    /** colour at position t in any palette (used for the theme previews) */
    public static int colorFor(int p, float t) {
        t = t - (float) Math.floor(t);
        if (p == 1) return 0xFF000000 | Mth.hsvToRgb(t, 0.6f, 1.0f);
        if (p == NAMES.length - 1) {
            float base = customHue == null ? 0.75f : customHue.f();
            float wave = (float) Math.sin(t * Math.PI * 2.0) * 0.06f;
            return 0xFF000000 | Mth.hsvToRgb(base + wave, 0.65f, 1.0f);
        }
        int[] stops = STOPS[p];
        float x = t * stops.length;
        int i = (int) Math.floor(x) % stops.length;
        float f = x - (float) Math.floor(x);
        return lerp(stops[i], stops[(i + 1) % stops.length], f);
    }

    /** animated colour: moves over time, offset shifts it along the gradient */
    public static int at(long now, float offset) {
        float sp = speed == null ? 1.0f : speed.f();
        float t = (now * sp / 5000.0f) + offset;
        return color(t);
    }

    public static int accent(long now) {
        return at(now, 0.0f);
    }

    public static int lerp(int c1, int c2, float t) {
        t = Math.max(0.0f, Math.min(1.0f, t));
        int r = (int) (((c1 >> 16) & 255) + ((((c2 >> 16) & 255) - ((c1 >> 16) & 255)) * t));
        int g = (int) (((c1 >> 8) & 255) + ((((c2 >> 8) & 255) - ((c1 >> 8) & 255)) * t));
        int b = (int) ((c1 & 255) + (((c2 & 255) - (c1 & 255)) * t));
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
}
