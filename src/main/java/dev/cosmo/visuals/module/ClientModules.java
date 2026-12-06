package dev.cosmo.visuals.module;

import dev.cosmo.visuals.core.Module;
import dev.cosmo.visuals.core.ModuleManager;
import dev.cosmo.visuals.core.Setting;
import dev.cosmo.visuals.core.Stats;
import dev.cosmo.visuals.core.Theme;
import dev.cosmo.visuals.fx.Fx;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/** Client-wide settings: theme, zoom and the performance guard. */
public final class ClientModules {
    private ClientModules() {}

    // ====================================================================== THEME
    public static final class ThemeModule extends Module {
        public ThemeModule() {
            super("Theme", "Colours used by every module. Always active.", Category.CLIENT, true);
            locked = true;
            listed = false;
            Theme.palette = mode("Palette", 0, Theme.NAMES);
            Theme.customHue = num("Custom hue", 0.75, 0.0, 1.0, 0.01);
            Theme.speed = num("Animation speed", 1.0, 0.0, 4.0, 0.1);
        }
    }

    // ====================================================================== ZOOM
    public static final class Zoom extends Module {
        /** set by the entrypoint after the key is registered */
        public static KeyMapping key;

        private final Setting.Num fov = num("Zoom FOV", 30, 30, 70, 1);
        private final Setting.Bool smooth = bool("Smooth", true);
        private Integer original;
        private double current;

        public Zoom() {
            super("Zoom", "Hold the zoom key (C by default) to zoom in.", Category.CLIENT, true);
        }

        @Override
        public void onTick(Minecraft mc) {
            if (mc.player == null || key == null) {
                restore();
                return;
            }
            var opt = mc.options.fov();
            boolean zooming = key.isDown() && mc.gui.screen() == null;

            if (zooming) {
                if (original == null) {
                    original = opt.get();
                    current = original;
                }
                double target = fov.value;
                current = smooth.value ? current + (target - current) * 0.35 : target;
                opt.set((int) Math.round(current));
            } else if (original != null) {
                if (smooth.value) {
                    current = current + (original - current) * 0.35;
                    if (Math.abs(current - original) < 1.0) {
                        restore();
                    } else {
                        opt.set((int) Math.round(current));
                    }
                } else {
                    restore();
                }
            }
        }

        @Override
        public void onDisable() {
            restore();
        }

        /** puts the player's real FOV back */
        public void restore() {
            if (original != null) {
                Minecraft.getInstance().options.fov().set(original);
                original = null;
            }
        }

        public static void restoreIfActive() {
            Zoom z = ModuleManager.get(Zoom.class);
            if (z != null) z.restore();
        }
    }

    // ====================================================================== PERFORMANCE
    public static final class Performance extends Module {
        private static final double[] MULT = {0.5, 1.0, 1.5};
        private final Setting.Mode quality = mode("Quality", 1, "Low", "Medium", "High");
        private final Setting.Num maxParticles = num("Max particles / tick", 80, 10, 300, 5);
        private final Setting.Bool auto = bool("Auto-lower when FPS is low", true);
        private final Setting.Num threshold = num("FPS threshold", 40, 15, 120, 5);

        public Performance() {
            super("Performance", "Keeps the effects cheap. Always active.", Category.CLIENT, true);
            locked = true;
            listed = false;
        }

        @Override
        public void onTick(Minecraft mc) {
            double m = MULT[quality.index];
            int max = maxParticles.i();
            int fps = Stats.fps();
            if (auto.value && fps > 0 && fps < threshold.i()) {
                m *= 0.4;
                max = Math.max(10, max / 2);
            }
            Fx.multiplier = m;
            Fx.maxPerTick = max;
        }
    }
}
