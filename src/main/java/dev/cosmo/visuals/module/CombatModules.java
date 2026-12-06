package dev.cosmo.visuals.module;

import dev.cosmo.visuals.core.CombatTracker;
import dev.cosmo.visuals.core.HudCtx;
import dev.cosmo.visuals.core.HudModule;
import dev.cosmo.visuals.core.Module;
import dev.cosmo.visuals.core.ModuleManager;
import dev.cosmo.visuals.fx.Fx;
import dev.cosmo.visuals.fx.Shapes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import dev.cosmo.visuals.core.Setting;
import dev.cosmo.visuals.core.Theme;
import dev.cosmo.visuals.util.Draw;
import dev.cosmo.visuals.util.Projection;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

/** Fight related visuals: markers, floating damage, rings, combo, target info, kill banner. */
public final class CombatModules {
    private CombatModules() {}

    // ====================================================================== HIT MARKER
    public static final class HitMarker extends Module {
        private final Setting.Mode style = mode("Style", 0, "X", "Plus");
        private final Setting.Num spread = num("Spread", 4, 2, 12, 1);
        private final Setting.Num duration = num("Duration (ms)", 280, 100, 800, 20);

        public HitMarker() {
            super("Hit Marker", "A small mark around the crosshair when you hit. Gold on a kill.", Category.COMBAT, true);
        }

        @Override
        public void onHud(HudCtx c) {
            if (!c.firstPerson()) return;
            long since = c.now - CombatTracker.lastHitMs();
            if (since < 0 || since > duration.value) return;
            int a = (int) (255 * (1.0 - since / duration.value));
            if (a < 8) return;
            boolean kill = CombatTracker.lastWasKill();
            int rgb = kill ? 0xFFC832 : 0xFF4545;
            int color = Draw.alpha(rgb, a);
            int cx = c.w / 2, cy = c.h / 2;
            int s0 = spread.i() + (kill ? 1 : 0);
            int len = kill ? 5 : 3;
            GuiGraphicsExtractor g = c.g;
            if (style.index == 0) {
                for (int i = 0; i < len; i++) {
                    int d = s0 + i;
                    g.fill(cx - d, cy - d, cx - d + 1, cy - d + 1, color);
                    g.fill(cx + d, cy - d, cx + d + 1, cy - d + 1, color);
                    g.fill(cx - d, cy + d, cx - d + 1, cy + d + 1, color);
                    g.fill(cx + d, cy + d, cx + d + 1, cy + d + 1, color);
                }
            } else {
                int gap = s0 + 2;
                g.fill(cx - gap - len, cy, cx - gap, cy + 1, color);
                g.fill(cx + 1 + gap, cy, cx + 1 + gap + len, cy + 1, color);
                g.fill(cx, cy - gap - len, cx + 1, cy - gap, color);
                g.fill(cx, cy + 1 + gap, cx + 1, cy + 1 + gap + len, color);
            }
        }
    }

    // ====================================================================== DAMAGE NUMBERS
    public static final class DamageNumbers extends Module {
        private static final class Popup {
            double x, y, z;
            float amount;
            long born;
            int ox;
        }

        private final Setting.Num duration = num("Duration (ms)", 1000, 400, 2500, 50);
        private final Setting.Num rise = num("Rise (blocks)", 1.2, 0.3, 3.0, 0.1);
        private final Setting.Mode color = mode("Color", 0, "Theme", "Red", "White", "Gold");
        private final List<Popup> popups = new ArrayList<>();
        private final float[] pt = new float[3];

        public DamageNumbers() {
            super("Damage Numbers", "Floating damage numbers over the target.", Category.COMBAT, true);
        }

        @Override
        public void onDamage(LivingEntity t, float amount) {
            Popup p = new Popup();
            p.x = t.getX();
            p.y = t.getY() + t.getBbHeight() + 0.1;
            p.z = t.getZ();
            p.amount = amount;
            p.born = System.currentTimeMillis();
            p.ox = ThreadLocalRandom.current().nextInt(-14, 15);
            popups.add(p);
            if (popups.size() > 14) popups.remove(0);
        }

        @Override
        public void onHud(HudCtx c) {
            if (popups.isEmpty()) return;
            boolean fp = c.firstPerson();
            Iterator<Popup> it = popups.iterator();
            while (it.hasNext()) {
                Popup p = it.next();
                double frac = (c.now - p.born) / duration.value;
                if (frac >= 1.0) {
                    it.remove();
                    continue;
                }
                if (!fp) continue;
                double eased = 1.0 - (1.0 - frac) * (1.0 - frac);
                if (!Projection.toScreen(c.mc, c.partial, p.x, p.y + rise.value * eased, p.z, pt)) continue;
                int a = (int) (255 * (1.0 - frac * frac));
                if (a < 8) continue;
                int rgb;
                switch (color.index) {
                    case 1 -> rgb = 0xFF4545;
                    case 2 -> rgb = 0xFFFFFF;
                    case 3 -> rgb = 0xFFC832;
                    default -> rgb = Theme.at(c.now, (float) frac * 0.3f);
                }
                String s = Math.abs(p.amount - Math.round(p.amount)) < 0.05f
                        ? Integer.toString(Math.round(p.amount))
                        : String.format(Locale.ROOT, "%.1f", p.amount);
                c.text(s, (int) pt[0] - c.width(s) / 2 + p.ox, (int) pt[1], Draw.alpha(rgb, a));
            }
        }
    }

    // ====================================================================== HIT RINGS
    public static final class HitRings extends Module {
        private static final class Ring {
            double x, y, z;
            long born;
        }

        private final Setting.Num size = num("Size (blocks)", 1.2, 0.5, 3.0, 0.1);
        private final Setting.Num duration = num("Duration (ms)", 450, 200, 900, 25);
        private final Setting.Num rings = num("Rings", 2, 1, 3, 1);
        private final List<Ring> list = new ArrayList<>();
        private final float[] pt = new float[3];

        public HitRings() {
            super("Hit Rings", "A shock ring spreads around the spot you hit.", Category.COMBAT, true);
        }

        @Override
        public void onAttack(LivingEntity t) {
            Ring r = new Ring();
            r.x = t.getX();
            r.y = t.getY() + t.getBbHeight() * 0.6;
            r.z = t.getZ();
            r.born = System.currentTimeMillis();
            list.add(r);
            if (list.size() > 6) list.remove(0);
        }

        @Override
        public void onHud(HudCtx c) {
            if (list.isEmpty()) return;
            boolean fp = c.firstPerson();
            Iterator<Ring> it = list.iterator();
            while (it.hasNext()) {
                Ring r = it.next();
                double base = (c.now - r.born) / duration.value;
                if (base >= 1.4) {
                    it.remove();
                    continue;
                }
                if (!fp) continue;
                if (!Projection.toScreen(c.mc, c.partial, r.x, r.y, r.z, pt)) continue;
                float ppb = Projection.pixelsPerBlock(c.mc, pt[2]);
                for (int k = 0; k < rings.i(); k++) {
                    double f = base - k * 0.18;
                    if (f <= 0.0 || f >= 1.0) continue;
                    double eased = 1.0 - (1.0 - f) * (1.0 - f);
                    float radius = (float) (eased * size.value) * ppb;
                    int a = (int) (230 * (1.0 - f));
                    if (a < 8 || radius < 2) continue;
                    Draw.circle(c.g, (int) pt[0], (int) pt[1], radius, Draw.alpha(Theme.at(c.now, k * 0.2f), a), 2);
                }
            }
        }
    }

    // ====================================================================== COMBO
    public static final class ComboCounter extends Module {
        private static final long TIMEOUT = 3000;
        private final Setting.Num minCombo = num("Min combo", 2, 2, 10, 1);
        private final Setting.Num below = num("Below crosshair (px)", 36, 10, 140, 2);

        public ComboCounter() {
            super("Combo Counter", "Shows how many hits in a row you landed.", Category.COMBAT, true);
        }

        @Override
        public void onHud(HudCtx c) {
            int combo = CombatTracker.combo();
            long age = c.now - CombatTracker.lastHitMs();
            if (combo < minCombo.i() || age < 0 || age > TIMEOUT) return;
            int a = age > TIMEOUT - 500 ? (int) (255 * (TIMEOUT - age) / 500.0) : 255;
            if (a < 8) return;
            String s = "COMBO x" + combo;
            int x = c.w / 2 - c.width(s) / 2;
            int y = c.h / 2 + below.i();
            Draw.gradientText(c.g, c.mc.font, s, x, y, c.now, 0.6f, a);
            int bw = 60;
            int bx = c.w / 2 - bw / 2;
            int by = y + c.lineH() + 2;
            c.g.fill(bx - 1, by - 1, bx + bw + 1, by + 3, Draw.alpha(0x000000, a / 3));
            int fill = (int) (bw * (1.0 - age / (double) TIMEOUT));
            Draw.themeBar(c.g, bx, by, fill, 2, c.now, 0.5f, a);
        }
    }

    // ====================================================================== TARGET HUD
    public static final class TargetHud extends HudModule {
        private float shown = 1.0f;
        private LivingEntity lastTarget;

        public TargetHud() {
            super("Target HUD", "Name and health bar of the entity you are fighting.", true, 3, 6, 70);
            addPosition();
        }

        @Override
        public void onHud(HudCtx c) {
            LivingEntity t = CombatTracker.target();
            if (t == null) return;
            if (t != lastTarget) {
                lastTarget = t;
                shown = t.getHealth() / Math.max(1.0f, t.getMaxHealth());
            }
            float max = Math.max(1.0f, t.getMaxHealth());
            float hp = Math.max(0.0f, t.getHealth());
            float ratio = Math.min(1.0f, hp / max);
            shown += (ratio - shown) * 0.12f;

            int w = 150, h = 42;
            int x = px(c, w), y = py(c, h);
            GuiGraphicsExtractor g = c.g;
            Draw.panel(g, x, y, w, h, 0xB0101018);
            g.fill(x, y + 1, x + 2, y + h - 1, Theme.at(c.now, 0.0f));

            String name = t.getName().getString();
            if (name.length() > 20) name = name.substring(0, 20);
            c.text(name, x + 8, y + 6, 0xFFFFFFFF);

            int bx = x + 8, by = y + 20, bw = w - 16;
            g.fill(bx, by, bx + bw, by + 6, 0x66000000);
            int fw = (int) (bw * Math.max(0.0f, Math.min(1.0f, shown)));
            Draw.themeBar(g, bx, by, fw, 6, c.now, 0.6f, 255);

            String hpText = String.format(Locale.ROOT, "%.1f / %.1f", hp, max);
            int col = ratio > 0.5f ? 0xFFB8FFD0 : (ratio > 0.25f ? 0xFFFFE08A : 0xFFFF8080);
            c.text(hpText, x + 8, y + 30, col);
        }
    }

    // ====================================================================== KILL BANNER
    public static final class KillBanner extends Module {
        private final Setting.Num duration = num("Duration (ms)", 2800, 1500, 6000, 100);
        private final Setting.Bool streak = bool("Show streak", true);
        private String name = "";
        private long born = -100_000;

        public KillBanner() {
            super("Kill Banner", "A banner at the top when you eliminate someone.", Category.COMBAT, true);
        }

        @Override
        public void onKill(LivingEntity t) {
            name = t.getName().getString();
            born = System.currentTimeMillis();
        }

        @Override
        public void onHud(HudCtx c) {
            long age = c.now - born;
            if (age < 0 || age > duration.value) return;
            double slide = Math.min(1.0, age / 250.0);
            double eased = 1.0 - (1.0 - slide) * (1.0 - slide);
            long left = (long) duration.value - age;
            int a = left < 400 ? (int) (255 * left / 400.0) : 255;
            if (a < 8) return;

            String title = "ELIMINATED";
            String sub = streak.value && CombatTracker.kills() >= 2 ? name + "   x" + CombatTracker.kills() : name;
            int w = Math.max(110, Math.max(c.width(title), c.width(sub)) + 28);
            int h = 30;
            int x = c.w / 2 - w / 2;
            int y = (int) (-h + (h + 26) * eased);
            Draw.panel(c.g, x, y, w, h, Draw.alpha(0x101018, (int) (a * 0.75)));
            Draw.themeBar(c.g, x + 1, y, w - 2, 2, c.now, 0.8f, a);
            Draw.centered(c.g, c.mc.font, title, c.w / 2, y + 6, Draw.alpha(0xFFFFFF, a * 2 / 3));
            Draw.gradientText(c.g, c.mc.font, sub, c.w / 2 - c.width(sub) / 2, y + 17, c.now, 0.6f, a);
        }
    }

    // ====================================================================== TARGET MARKER
    public static final class TargetMarker extends Module {
        private final Setting.Mode shape = mode("Shape", 0, "Halo", "Orbit", "Cube");
        private final Setting.Mode style = mode("Particles", 0, Fx.STYLE_NAMES);

        public TargetMarker() {
            super("Target Marker", "A marker above the entity you are fighting.", Category.COMBAT, true);
        }

        @Override
        public void onTick(Minecraft mc) {
            LivingEntity t = CombatTracker.target();
            if (t == null || t.isDeadOrDying()) return;
            int tk = ModuleManager.ticks();
            double x = t.getX(), z = t.getZ();
            double top = t.getY() + t.getBbHeight();
            int st = style.index;
            switch (shape.index) {
                case 0 -> {
                    if (tk % 2 == 0) Shapes.ring(x, top + 0.35, z, 0.35, Fx.count(8), st, (tk % 40) / 40.0f, 0.8f, 0.0);
                }
                case 1 -> {
                    for (int k = 0; k < 2; k++) {
                        double a = tk * 0.25 + k * Math.PI;
                        Fx.spawn(Fx.particle(st, k * 0.5f, 0.9f), x + Math.cos(a) * 0.45, top + 0.4, z + Math.sin(a) * 0.45, 0.0, 0.0, 0.0);
                    }
                }
                default -> {
                    if (tk % 6 == 0) Shapes.cube(x, t.getY(), z, t.getBbWidth() * 0.5 + 0.15, t.getBbHeight() + 0.1, st, 0.8f);
                }
            }
        }
    }

    // ====================================================================== HURT VIGNETTE
    public static final class HurtVignette extends Module {
        private final Setting.Mode color = mode("Color", 0, "Red", "Theme");
        private final Setting.Num duration = num("Duration (ms)", 700, 300, 1500, 50);
        private final Setting.Num width = num("Width", 16, 6, 30, 1);
        private final Setting.Num intensity = num("Intensity", 0.6, 0.2, 1.0, 0.05);
        private float lastHealth = -1.0f;
        private long hurtMs = -100_000;

        public HurtVignette() {
            super("Hurt Vignette", "The screen edges flash when you take damage.", Category.COMBAT, true);
        }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (p == null) {
                lastHealth = -1.0f;
                return;
            }
            float hp = p.getHealth();
            if (lastHealth >= 0.0f && hp < lastHealth - 0.01f) hurtMs = System.currentTimeMillis();
            lastHealth = hp;
        }

        @Override
        public void onHud(HudCtx c) {
            long age = c.now - hurtMs;
            if (age < 0 || age > duration.value) return;
            double fade = 1.0 - age / duration.value;
            int n = width.i();
            int th = 3;
            for (int i = 0; i < n; i++) {
                double edge = 1.0 - i / (double) n;
                int a = (int) (255 * intensity.value * fade * edge * edge);
                if (a < 3) continue;
                int rgb = color.index == 0 ? 0xE01818 : Theme.at(c.now, i * 0.02f);
                int col = Draw.alpha(rgb, a);
                int o = i * th;
                c.g.fill(o, o, c.w - o, o + th, col);                 // top
                c.g.fill(o, c.h - o - th, c.w - o, c.h - o, col);     // bottom
                c.g.fill(o, o + th, o + th, c.h - o - th, col);       // left
                c.g.fill(c.w - o - th, o + th, c.w - o, c.h - o - th, col); // right
            }
        }
    }
}
