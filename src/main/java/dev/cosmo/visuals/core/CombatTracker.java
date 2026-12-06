package dev.cosmo.visuals.core;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Follows the last entity the player hit: damage, kill, combo and kill streak. */
public final class CombatTracker {
    private static LivingEntity target;
    private static int targetTicks;
    private static float lastHealth;
    private static boolean killHandled;

    private static int combo;
    private static long lastHitMs = -100_000;
    private static boolean lastWasKill;

    private static int kills;
    private static long lastKillMs = -100_000;
    private static String lastKillName = "";

    private CombatTracker() {}

    public static void reset() {
        target = null;
        targetTicks = 0;
        combo = 0;
    }

    public static void onAttack(Entity e) {
        if (!(e instanceof LivingEntity le)) return;
        long now = System.currentTimeMillis();
        if (now - lastHitMs > 3000) combo = 0;
        combo++;
        lastHitMs = now;
        lastWasKill = false;
        if (target != le) {
            target = le;
            lastHealth = le.getHealth();
            killHandled = false;
        }
        targetTicks = 100;
        ModuleManager.dispatchAttack(le);
    }

    public static void tick() {
        if (target == null) return;
        targetTicks--;

        float health = target.getHealth();
        if (health < lastHealth - 0.01f) {
            ModuleManager.dispatchDamage(target, lastHealth - health);
        }
        lastHealth = health;

        if (!killHandled && (target.isDeadOrDying() || target.isRemoved())) {
            killHandled = true;
            long now = System.currentTimeMillis();
            if (now - lastKillMs > 10_000) kills = 0;
            kills++;
            lastKillMs = now;
            lastHitMs = now;
            lastWasKill = true;
            lastKillName = target.getName().getString();
            ModuleManager.dispatchKill(target);
        }
        if (targetTicks <= 0) target = null;
    }

    /** the entity we hit recently, or null */
    public static LivingEntity target() {
        return target;
    }

    public static int combo() {
        return combo;
    }

    public static long lastHitMs() {
        return lastHitMs;
    }

    public static boolean lastWasKill() {
        return lastWasKill;
    }

    public static int kills() {
        return kills;
    }

    public static long lastKillMs() {
        return lastKillMs;
    }

    public static String lastKillName() {
        return lastKillName;
    }
}
