package dev.cosmo.visuals.core;

import java.util.Map;

/** Menu language (Russian / English). Option names stay in English, they are also the config keys. */
public final class Lang {
    public static boolean ru = true;

    private static final Map<String, String> DESC_RU = Map.ofEntries(
            Map.entry("Hit Marker", "Метка у прицела при попадании"),
            Map.entry("Damage Numbers", "Числа урона над целью"),
            Map.entry("Hit Rings", "Кольцо-волна при ударе"),
            Map.entry("Target Marker", "Метка над текущей целью"),
            Map.entry("Hurt Vignette", "Красная рамка при получении урона"),
            Map.entry("Combo Counter", "Счётчик ударов подряд"),
            Map.entry("Target HUD", "Имя и здоровье цели"),
            Map.entry("Kill Banner", "Баннер при убийстве"),
            Map.entry("Hit Effect", "Фигура из частиц при ударе"),
            Map.entry("Kill Effect", "Эффект при убийстве цели"),
            Map.entry("Trail", "След из частиц при движении"),
            Map.entry("Aura", "Частицы вокруг персонажа"),
            Map.entry("Wings", "Крылья из частиц"),
            Map.entry("Jump Circles", "Кольца при прыжке и приземлении"),
            Map.entry("Step Pulse", "Волны под ногами при беге"),
            Map.entry("Ambient", "Звёздная пыль, светлячки, снег"),
            Map.entry("Watermark", "Плашка с названием мода"),
            Map.entry("Info Panel", "FPS, координаты, направление"),
            Map.entry("Keystrokes", "WASD, мышь и CPS"),
            Map.entry("FPS Graph", "График времени кадров"),
            Map.entry("Armor Status", "Прочность надетой брони"),
            Map.entry("Potion Status", "Активные эффекты зелий"),
            Map.entry("Module List", "Список включённых модулей"),
            Map.entry("Crosshair", "Свой прицел вместо ванильного"),
            Map.entry("Theme", "Цвета всего мода"),
            Map.entry("Zoom", "Приближение на зажатую клавишу"),
            Map.entry("Performance", "Лимит частиц и авто-снижение")
    );

    private Lang() {}

    public static String t(String en, String ruText) {
        return ru ? ruText : en;
    }

    public static String desc(Module m) {
        if (ru) {
            String d = DESC_RU.get(m.name);
            if (d != null) return d;
        }
        return m.description;
    }

    public static String category(Module.Category c) {
        if (!ru) return c.label;
        return switch (c) {
            case COMBAT -> "Бой";
            case EFFECTS -> "Эффекты";
            case HUD -> "Интерфейс";
            case CLIENT -> "Клиент";
        };
    }
}
