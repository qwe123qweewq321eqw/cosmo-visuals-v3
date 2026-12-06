package dev.cosmo.visuals.gui;

import dev.cosmo.visuals.core.Module;
import dev.cosmo.visuals.core.ModuleManager;
import dev.cosmo.visuals.core.Setting;

import java.util.List;

/** Ready-made setups the player can apply with one click. */
public final class Presets {
    public record Preset(String en, String ru, String descEn, String descRu, Runnable apply) {}

    private Presets() {}

    private static void resetAll() {
        for (Module m : ModuleManager.all()) m.resetToDefaults();
    }

    private static void on(String... names) {
        for (String n : names) {
            Module m = ModuleManager.find(n);
            if (m != null) m.setEnabled(true);
        }
    }

    private static void off(String... names) {
        for (String n : names) {
            Module m = ModuleManager.find(n);
            if (m != null) m.setEnabled(false);
        }
    }

    private static void category(Module.Category c, boolean enabled) {
        for (Module m : ModuleManager.of(c)) m.setEnabled(enabled);
    }

    private static void mode(String module, String setting, int index) {
        Module m = ModuleManager.find(module);
        if (m == null) return;
        for (Setting s : m.settings) {
            if (s.name.equals(setting) && s instanceof Setting.Mode md) md.index = index;
        }
    }

    private static void num(String module, String setting, double value) {
        Module m = ModuleManager.find(module);
        if (m == null) return;
        for (Setting s : m.settings) {
            if (s.name.equals(setting) && s instanceof Setting.Num n) n.set(value);
        }
    }

    public static List<Preset> all() {
        return List.of(
                new Preset("Default", "Стандартный",
                        "Factory settings", "Заводские настройки",
                        Presets::resetAll),

                new Preset("Minimal", "Минимальный",
                        "Only the basics, almost no effects", "Только основное, почти без эффектов",
                        () -> {
                            resetAll();
                            category(Module.Category.EFFECTS, false);
                            category(Module.Category.COMBAT, false);
                            on("Hit Marker", "Damage Numbers", "Jump Circles");
                            off("Info Panel", "Keystrokes", "Armor Status", "Potion Status", "FPS Graph");
                        }),

                new Preset("Showcase", "Показ",
                        "Every effect on, high quality", "Все эффекты, высокое качество",
                        () -> {
                            resetAll();
                            on("Aura", "Wings", "Ambient", "Step Pulse", "Target Marker", "Hurt Vignette", "FPS Graph");
                            mode("Performance", "Quality", 2);
                            num("Performance", "Max particles / tick", 160);
                            mode("Aura", "Shape", 5);
                            mode("Hit Effect", "Shape", 7);
                            mode("Kill Effect", "Shape", 6);
                        }),

                new Preset("Performance", "Производительность",
                        "Light on FPS: few particles", "Лёгкий для FPS: мало частиц",
                        () -> {
                            resetAll();
                            category(Module.Category.EFFECTS, false);
                            on("Hit Effect", "Jump Circles");
                            off("Hurt Vignette", "Ambient", "FPS Graph");
                            mode("Performance", "Quality", 0);
                            num("Performance", "Max particles / tick", 40);
                        }),

                new Preset("Fight", "Бой",
                        "Everything that helps to read a fight", "Всё для красивого боя",
                        () -> {
                            resetAll();
                            on("Target Marker", "Hurt Vignette", "Combo Counter", "Damage Numbers",
                                    "Hit Rings", "Kill Banner", "Target HUD", "Keystrokes", "Armor Status");
                            mode("Hit Effect", "Shape", 4);
                            mode("Kill Effect", "Shape", 0);
                            off("Trail");
                        })
        );
    }
}
