package dev.cosmo.visuals.core;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.player.LocalPlayer;

import java.util.ArrayList;
import java.util.List;

/** Base class of every feature. Override only the hooks you need. */
public abstract class Module {
    public enum Category {
        COMBAT("Combat"), EFFECTS("Effects"), HUD("HUD"), CLIENT("Client");

        public final String label;

        Category(String label) {
            this.label = label;
        }
    }

    public final String name;
    public final String description;
    public final Category category;
    public final List<Setting> settings = new ArrayList<>();

    private boolean enabled;
    private final boolean defaultEnabled;
    protected boolean locked;      // cannot be switched off (Theme, Performance)
    public boolean listed = true;  // shown in the on-screen module list

    protected Module(String name, String description, Category category, boolean enabledByDefault) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.enabled = enabledByDefault;
        this.defaultEnabled = enabledByDefault;
    }

    // ---------------------------------------------------------------- state
    public boolean isEnabled() {
        return enabled || locked;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setEnabled(boolean value) {
        if (locked) return;
        if (value == enabled) return;
        enabled = value;
        if (enabled) onEnable(); else onDisable();
    }

    /** used when loading the config: no hooks are fired */
    public void setEnabledSilently(boolean value) {
        enabled = value;
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    /** back to the factory state: on/off and every option */
    public void resetToDefaults() {
        setEnabled(defaultEnabled);
        for (Setting s : settings) s.reset();
    }

    // ---------------------------------------------------------------- setting helpers
    protected Setting.Bool bool(String n, boolean def) {
        Setting.Bool s = new Setting.Bool(n, def);
        settings.add(s);
        return s;
    }

    protected Setting.Num num(String n, double def, double min, double max, double step) {
        Setting.Num s = new Setting.Num(n, def, min, max, step);
        settings.add(s);
        return s;
    }

    protected Setting.Mode mode(String n, int def, String... modes) {
        Setting.Mode s = new Setting.Mode(n, def, modes);
        settings.add(s);
        return s;
    }

    // ---------------------------------------------------------------- hooks
    public void onEnable() {}

    public void onDisable() {}

    /** every client tick (20 per second) while in a world */
    public void onTick(Minecraft mc) {}

    /** every frame while the HUD is drawn */
    public void onHud(HudCtx c) {}

    /** the local player hit something */
    public void onAttack(LivingEntity target) {}

    /** damage seen on a target we hit */
    public void onDamage(LivingEntity target, float amount) {}

    /** the target we hit died */
    public void onKill(LivingEntity target) {}

    public void onJump(LocalPlayer p) {}

    /** fall = blocks fallen before landing */
    public void onLand(LocalPlayer p, double fall) {}
}
