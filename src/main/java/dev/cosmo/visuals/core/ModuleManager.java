package dev.cosmo.visuals.core;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.cosmo.visuals.fx.Effects;
import dev.cosmo.visuals.fx.Fx;
import dev.cosmo.visuals.module.ClientModules;
import dev.cosmo.visuals.module.CombatModules;
import dev.cosmo.visuals.module.EffectModules;
import dev.cosmo.visuals.module.HudModules;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Registry of all modules + event dispatching + config file. */
public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();
    private static int ticks;

    // jump / landing tracking
    private static boolean wasOnGround = true;
    private static double peakY;

    private ModuleManager() {}

    public static void init() {
        // order = order in the menu and drawing order on the HUD
        add(new CombatModules.HitMarker());
        add(new CombatModules.DamageNumbers());
        add(new CombatModules.HitRings());
        add(new CombatModules.TargetMarker());
        add(new CombatModules.HurtVignette());
        add(new CombatModules.ComboCounter());
        add(new CombatModules.TargetHud());
        add(new CombatModules.KillBanner());

        add(new EffectModules.HitEffect());
        add(new EffectModules.KillEffect());
        add(new EffectModules.Trail());
        add(new EffectModules.Aura());
        add(new EffectModules.Wings());
        add(new EffectModules.JumpCircles());
        add(new EffectModules.StepPulse());
        add(new EffectModules.Ambient());

        add(new HudModules.Watermark());
        add(new HudModules.InfoPanel());
        add(new HudModules.Keystrokes());
        add(new HudModules.FpsGraph());
        add(new HudModules.ArmorStatus());
        add(new HudModules.PotionStatus());
        add(new HudModules.ModuleList());
        add(new HudModules.Crosshair());

        add(new ClientModules.ThemeModule());
        add(new ClientModules.Zoom());
        add(new ClientModules.Performance());

        load();
    }

    private static void add(Module m) {
        MODULES.add(m);
    }

    public static List<Module> all() {
        return MODULES;
    }

    public static List<Module> of(Module.Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : MODULES) if (m.category == c) out.add(m);
        return out;
    }

    @SuppressWarnings("unchecked")
    public static <T extends Module> T get(Class<T> type) {
        for (Module m : MODULES) if (type.isInstance(m)) return (T) m;
        return null;
    }

    public static int ticks() {
        return ticks;
    }

    // ------------------------------------------------------------------ tick
    public static void tick(Minecraft mc) {
        ticks++;
        Fx.newTick();

        LocalPlayer p = mc.player;
        ClientLevel level = mc.level;
        if (p == null || level == null) {
            Effects.clear();
            CombatTracker.reset();
            for (Module m : MODULES) if (m.isLocked() || m.isEnabled()) m.onTick(mc);
            return;
        }

        Effects.tick(level);
        trackPlayer(p);
        CombatTracker.tick();

        for (Module m : MODULES) {
            if (m.isEnabled()) m.onTick(mc);
        }
    }

    private static void trackPlayer(LocalPlayer p) {
        boolean ground = p.onGround();
        if (ground) {
            if (!wasOnGround) {
                dispatchLand(p, peakY - p.getY());
            }
            peakY = p.getY();
        } else {
            if (wasOnGround) {
                peakY = p.getY();
                if (p.getDeltaMovement().y > 0.1) dispatchJump(p);
            } else {
                peakY = Math.max(peakY, p.getY());
            }
        }
        wasOnGround = ground;
    }

    // ------------------------------------------------------------------ hud
    public static void hud(HudCtx c) {
        Stats.frame(c.mc);
        for (Module m : MODULES) {
            if (m.isEnabled()) m.onHud(c);
        }
    }

    // ------------------------------------------------------------------ events
    public static void dispatchAttack(LivingEntity t) {
        for (Module m : MODULES) if (m.isEnabled()) m.onAttack(t);
    }

    public static void dispatchDamage(LivingEntity t, float amount) {
        for (Module m : MODULES) if (m.isEnabled()) m.onDamage(t, amount);
    }

    public static void dispatchKill(LivingEntity t) {
        for (Module m : MODULES) if (m.isEnabled()) m.onKill(t);
    }

    private static void dispatchJump(LocalPlayer p) {
        for (Module m : MODULES) if (m.isEnabled()) m.onJump(p);
    }

    private static void dispatchLand(LocalPlayer p, double fall) {
        for (Module m : MODULES) if (m.isEnabled()) m.onLand(p, fall);
    }

    // ------------------------------------------------------------------ config file
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("cosmovisuals.json");
    }

    public static Module find(String name) {
        for (Module m : MODULES) if (m.name.equals(name)) return m;
        return null;
    }

    /** every module state + option as json */
    public static JsonObject toJson(boolean withLanguage) {
        JsonObject mods = new JsonObject();
        for (Module m : MODULES) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.isEnabled());
            JsonObject s = new JsonObject();
            for (Setting st : m.settings) s.add(st.name, st.save());
            o.add("settings", s);
            mods.add(m.name, o);
        }
        JsonObject root = new JsonObject();
        if (withLanguage) root.addProperty("language", Lang.ru ? "ru" : "en");
        root.add("modules", mods);
        return root;
    }

    public static void applyJson(JsonObject root, boolean withLanguage) {
        if (withLanguage && root.has("language")) {
            try {
                Lang.ru = "ru".equals(root.get("language").getAsString());
            } catch (Exception ignored) {
            }
        }
        JsonElement modsEl = root.get("modules");
        if (modsEl == null || !modsEl.isJsonObject()) return;
        JsonObject mods = modsEl.getAsJsonObject();
        for (Module m : MODULES) {
            JsonElement me = mods.get(m.name);
            if (me == null || !me.isJsonObject()) continue;
            JsonObject o = me.getAsJsonObject();
            if (o.has("enabled") && !m.isLocked()) {
                try {
                    m.setEnabled(o.get("enabled").getAsBoolean());
                } catch (Exception ignored) {
                }
            }
            JsonElement se = o.get("settings");
            if (se != null && se.isJsonObject()) {
                JsonObject s = se.getAsJsonObject();
                for (Setting st : m.settings) st.load(s.get(st.name));
            }
        }
    }

    public static void save() {
        try {
            Files.writeString(file(), GSON.toJson(toJson(true)));
        } catch (IOException e) {
            System.err.println("[CosmoVisuals] Could not save config: " + e);
        }
    }

    public static void load() {
        Path f = file();
        if (Files.exists(f)) {
            try {
                JsonElement parsed = JsonParser.parseString(Files.readString(f));
                if (parsed.isJsonObject()) applyJson(parsed.getAsJsonObject(), true);
            } catch (Exception e) {
                System.err.println("[CosmoVisuals] Could not read config, using defaults: " + e);
            }
        }
        save();
    }

    // ------------------------------------------------------------------ user preset slots
    private static Path slotFile(int n) {
        return FabricLoader.getInstance().getConfigDir().resolve("cosmovisuals-slot" + n + ".json");
    }

    public static boolean slotExists(int n) {
        return Files.exists(slotFile(n));
    }

    public static boolean saveSlot(int n) {
        try {
            Files.writeString(slotFile(n), GSON.toJson(toJson(false)));
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public static boolean loadSlot(int n) {
        try {
            if (!slotExists(n)) return false;
            JsonElement parsed = JsonParser.parseString(Files.readString(slotFile(n)));
            if (!parsed.isJsonObject()) return false;
            applyJson(parsed.getAsJsonObject(), false);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
