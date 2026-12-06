package dev.cosmo.visuals.module;

import dev.cosmo.visuals.core.Module;
import dev.cosmo.visuals.core.ModuleManager;
import dev.cosmo.visuals.core.Setting;
import dev.cosmo.visuals.fx.Effects;
import dev.cosmo.visuals.fx.Fx;
import dev.cosmo.visuals.fx.Shapes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.concurrent.ThreadLocalRandom;

/** Everything that spawns particles in the world. */
public final class EffectModules {
    private EffectModules() {}

    private static float viewYaw() {
        LocalPlayer p = Minecraft.getInstance().player;
        return p == null ? 0.0f : p.getYRot();
    }

    // ====================================================================== HIT
    public static final class HitEffect extends Module {
        private final Setting.Mode shape = mode("Shape", 0, "Burst", "Star", "Ring", "Heart", "Lightning", "Helix", "Cube", "Galaxy", "Gyro");
        private final Setting.Mode style = mode("Particles", 0, Fx.STYLE_NAMES);
        private final Setting.Num size = num("Size", 1.0, 0.4, 3.0, 0.1);

        public HitEffect() {
            super("Hit Effect", "A particle shape appears on the target every time you hit it.", Category.EFFECTS, true);
        }

        @Override
        public void onAttack(LivingEntity t) {
            double x = t.getX();
            double y = t.getY() + t.getBbHeight() * 0.6;
            double z = t.getZ();
            float sz = size.f();
            int st = style.index;
            float yaw = viewYaw();
            switch (shape.index) {
                case 0 -> Shapes.burst(x, y, z, Fx.count(12), 0.18 * sz, st, sz);
                case 1 -> Shapes.star(x, y + 0.2, z, 0.7 * sz, st, sz, yaw);
                case 2 -> Effects.add(new Effects.ExpandingRing(x, y, z, 1.3 * sz, 8, st, sz, 0.0));
                case 3 -> Shapes.heart(x, y + 0.3, z, 0.9 * sz, st, sz, yaw);
                case 4 -> Shapes.lightning(x, t.getY(), z, 3.0 * sz, st, sz);
                case 5 -> Effects.add(new Effects.RisingHelix(x, t.getY(), z, 0.6 * sz,
                        t.getBbHeight() + 0.4, 2.0, 12, st, sz));
                case 6 -> Shapes.cube(x, t.getY(), z, t.getBbWidth() * 0.5 + 0.15, t.getBbHeight() + 0.1, st, sz);
                case 7 -> Shapes.galaxy(x, y, z, 1.4 * sz, 3, Fx.count(7), 0.0, st, sz);
                default -> Shapes.gyro(x, y, z, 0.9 * sz, Fx.count(12), 0.0, st, sz);
            }
        }
    }

    // ====================================================================== KILL
    public static final class KillEffect extends Module {
        private final Setting.Mode shape = mode("Shape", 0, "Storm", "Soul rise", "Nova", "Hearts", "Stars", "Galaxy", "Pentagram");
        private final Setting.Mode style = mode("Particles", 0, Fx.STYLE_NAMES);
        private final Setting.Num size = num("Size", 1.0, 0.4, 3.0, 0.1);

        public KillEffect() {
            super("Kill Effect", "A big show when the target you hit dies.", Category.EFFECTS, true);
        }

        @Override
        public void onKill(LivingEntity t) {
            double x = t.getX();
            double base = t.getY();
            double y = base + t.getBbHeight() * 0.5;
            double z = t.getZ();
            float sz = size.f();
            int st = style.index;
            float yaw = viewYaw();
            switch (shape.index) {
                case 0 -> {
                    Shapes.lightning(x, base, z, 4.0 * sz, st, sz);
                    Shapes.burst(x, y, z, Fx.count(26), 0.3 * sz, st, sz);
                    Effects.add(new Effects.ExpandingRing(x, base + 0.1, z, 2.2 * sz, 10, st, sz, 0.0));
                }
                case 1 -> {
                    Effects.add(new Effects.RisingHelix(x, base, z, 0.7 * sz, 3.0 * sz, 3.0, 22, st, sz));
                    Shapes.burst(x, y, z, Fx.count(10), 0.1 * sz, st, sz);
                }
                case 2 -> {
                    Effects.add(new Effects.ExpandingRing(x, base + 0.1, z, 3.0 * sz, 14, st, sz, 0.01));
                    Effects.add(new Effects.ExpandingRing(x, base + 0.1, z, 1.8 * sz, 9, st, sz, 0.03));
                    Shapes.burst(x, y, z, Fx.count(34), 0.35 * sz, st, sz);
                }
                case 3 -> {
                    Shapes.heart(x, y + 0.3, z, 1.1 * sz, st, sz, yaw);
                    Shapes.heart(x, y + 1.5 * sz, z, 0.7 * sz, st, sz, yaw);
                    Shapes.burst(x, y, z, Fx.count(12), 0.15 * sz, st, sz);
                }
                case 4 -> {
                    Shapes.star(x, y + 0.2, z, 0.9 * sz, st, sz, yaw);
                    Shapes.star(x, y + 1.6 * sz, z, 0.55 * sz, st, sz, yaw);
                    Shapes.burst(x, y, z, Fx.count(20), 0.25 * sz, st, sz);
                }
                case 5 -> {
                    Effects.add(new Effects.Timed(18, rot ->
                            Shapes.galaxy(x, base + 0.1, z, 2.2 * sz, 3, Fx.count(8), rot, st, sz)));
                    Shapes.burst(x, y, z, Fx.count(14), 0.2 * sz, st, sz);
                }
                default -> {
                    Effects.add(new Effects.Timed(24, rot ->
                            Shapes.pentagram(x, base + 0.1, z, 1.8 * sz, rot * 0.3, st, sz)));
                    Shapes.lightning(x, base, z, 3.0 * sz, st, sz);
                }
            }
        }
    }

    // ====================================================================== TRAIL
    public static final class Trail extends Module {
        private final Setting.Mode shape = mode("Shape", 0, "Dots", "Spiral", "Wide", "Line");
        private final Setting.Mode style = mode("Particles", 0, Fx.STYLE_NAMES);
        private final Setting.Num density = num("Density", 2, 1, 6, 1);
        private double lastX, lastY, lastZ;
        private boolean hasLast;

        public Trail() {
            super("Trail", "Particles behind you while you move.", Category.EFFECTS, true);
        }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (p == null) {
                hasLast = false;
                return;
            }
            double x = p.getX(), y = p.getY(), z = p.getZ();
            Vec3 m = p.getDeltaMovement();
            double sp = m.x * m.x + m.z * m.z;
            int t = ModuleManager.ticks();

            if (sp > 0.002 && (t & 1) == 0) {
                ThreadLocalRandom rnd = ThreadLocalRandom.current();
                int st = style.index;
                int n = Fx.count(density.i());
                float phase = (t % 40) / 40.0f;
                switch (shape.index) {
                    case 0 -> {
                        for (int i = 0; i < n; i++) {
                            Fx.spawn(Fx.particle(st, phase + i * 0.1f, 0.9f),
                                    x - m.x * 1.5 + (rnd.nextDouble() - 0.5) * 0.35,
                                    y + 0.15 + rnd.nextDouble() * 0.25,
                                    z - m.z * 1.5 + (rnd.nextDouble() - 0.5) * 0.35,
                                    0.0, 0.01, 0.0);
                        }
                    }
                    case 1 -> {
                        double h = 0.2 + (t % 16) / 16.0 * 1.5;
                        for (int k = 0; k < 2; k++) {
                            double a = t * 0.6 + k * Math.PI;
                            Fx.spawn(Fx.particle(st, phase + k * 0.5f, 0.9f),
                                    x + Math.cos(a) * 0.45, y + h, z + Math.sin(a) * 0.45, 0.0, 0.0, 0.0);
                        }
                    }
                    case 2 -> {
                        double len = Math.sqrt(sp);
                        double px = -m.z / len, pz = m.x / len;
                        int pts = n + 2;
                        for (int i = 0; i < pts; i++) {
                            double off = ((i / (double) (pts - 1)) - 0.5) * 1.2;
                            Fx.spawn(Fx.particle(st, phase + i * 0.08f, 0.9f),
                                    x + px * off - m.x, y + 0.1, z + pz * off - m.z, 0.0, 0.005, 0.0);
                        }
                    }
                    default -> {
                        if (hasLast && Math.abs(x - lastX) < 3 && Math.abs(z - lastZ) < 3) {
                            int steps = Fx.count(n * 2);
                            for (int i = 0; i < steps; i++) {
                                double f = i / (double) steps;
                                Fx.spawn(Fx.particle(st, phase + (float) f * 0.3f, 0.9f),
                                        lastX + (x - lastX) * f, lastY + 0.12 + (y - lastY) * f,
                                        lastZ + (z - lastZ) * f, 0.0, 0.0, 0.0);
                            }
                        }
                    }
                }
            }
            lastX = x;
            lastY = y;
            lastZ = z;
            hasLast = true;
        }
    }

    // ====================================================================== AURA
    public static final class Aura extends Module {
        private final Setting.Mode shape = mode("Shape", 0, "Orbit", "Halo", "Helix", "Tornado", "Sparkle", "Rings", "Galaxy", "Pentagram");
        private final Setting.Mode style = mode("Particles", 0, Fx.STYLE_NAMES);
        private final Setting.Num radius = num("Radius", 0.9, 0.4, 2.0, 0.05);
        private final Setting.Bool firstPerson = bool("Show in first person", false);

        public Aura() {
            super("Aura", "Particles that circle around your body.", Category.EFFECTS, false);
        }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (p == null) return;
            if (!firstPerson.value && mc.options.getCameraType().isFirstPerson()) return;

            int t = ModuleManager.ticks();
            double x = p.getX(), y = p.getY(), z = p.getZ();
            double h = p.getBbHeight();
            double r = radius.value;
            int st = style.index;
            ThreadLocalRandom rnd = ThreadLocalRandom.current();

            switch (shape.index) {
                case 0 -> {
                    for (int k = 0; k < 3; k++) {
                        double a = t * 0.15 + k * Math.PI * 2.0 / 3.0;
                        double yy = y + h * 0.5 + Math.sin(t * 0.08 + k) * h * 0.4;
                        Fx.spawn(Fx.particle(st, k / 3.0f, 0.9f),
                                x + Math.cos(a) * r, yy, z + Math.sin(a) * r, 0.0, 0.0, 0.0);
                    }
                }
                case 1 -> {
                    if (t % 3 == 0) {
                        Shapes.ring(x, y + h + 0.3, z, r * 0.45, Fx.count(10), st, (t % 60) / 60.0f, 0.8f, 0.0);
                    }
                }
                case 2 -> {
                    double progress = (t % 30) / 30.0;
                    Shapes.helixStep(x, y, z, r, h, 1.5, progress, st, 0.9f);
                }
                case 3 -> {
                    for (int k = 0; k < 3; k++) {
                        double frac = ((t * 0.03) + k / 3.0) % 1.0;
                        double rad = 0.2 + r * frac;
                        double a = t * 0.35 + k * 2.1;
                        Fx.spawn(Fx.particle(st, (float) frac, 0.9f),
                                x + Math.cos(a) * rad, y + frac * h, z + Math.sin(a) * rad, 0.0, 0.0, 0.0);
                    }
                }
                case 4 -> {
                    int n = Fx.count(2);
                    for (int i = 0; i < n; i++) {
                        double a = rnd.nextDouble() * Math.PI * 2.0;
                        double rr = Math.sqrt(rnd.nextDouble()) * r;
                        Fx.spawn(Fx.particle(st, rnd.nextFloat(), 0.8f),
                                x + Math.cos(a) * rr, y + rnd.nextDouble() * h, z + Math.sin(a) * rr,
                                0.0, 0.005, 0.0);
                    }
                }
                case 5 -> {
                    if (t % 3 == 0) Shapes.gyro(x, y + h * 0.5, z, r, Fx.count(6), t * 0.08, st, 0.8f);
                }
                case 6 -> {
                    if (t % 3 == 0) Shapes.galaxy(x, y + 0.05, z, r * 1.4, 3, Fx.count(5), t * 0.07, st, 0.8f);
                }
                default -> {
                    if (t % 4 == 0) Shapes.pentagram(x, y + 0.05, z, r * 1.2, t * 0.05, st, 0.8f);
                }
            }
        }
    }

    // ====================================================================== WINGS
    public static final class Wings extends Module {
        private final Setting.Mode style = mode("Particles", 0, Fx.STYLE_NAMES);
        private final Setting.Num size = num("Size", 1.0, 0.5, 2.0, 0.1);
        private final Setting.Bool flap = bool("Flap", true);
        private final Setting.Bool firstPerson = bool("Show in first person", false);

        public Wings() {
            super("Wings", "Two wings of particles on your back.", Category.EFFECTS, false);
        }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (p == null) return;
            if (!firstPerson.value && mc.options.getCameraType().isFirstPerson()) return;
            int t = ModuleManager.ticks();
            if (t % 3 != 0) return;

            double body = Math.toRadians(p.yBodyRot);
            double fx = -Math.sin(body), fz = Math.cos(body);      // forward
            double rx = -Math.cos(body), rz = -Math.sin(body);     // right
            double scaleY = p.getBbHeight() / 1.8;
            double flapAngle = flap.value ? Math.sin(t * 0.22) * 0.25 : 0.0;
            double sz = size.value;
            int st = style.index;

            for (int side = -1; side <= 1; side += 2) {
                for (int f = 0; f < 4; f++) {
                    double a = Math.toRadians(-5 + f * 22) + flapAngle;
                    double len = sz * (1.5 - f * 0.22);
                    for (int k = 1; k <= 4; k++) {
                        double d = len * k / 4.0;
                        double lx = 0.15 + Math.cos(a) * d;
                        double ly = 1.25 + Math.sin(a) * d - d * d * 0.12;
                        double back = 0.3 + 0.12 * d;
                        Fx.spawn(Fx.particle(st, f / 4.0f + k * 0.06f + (side > 0 ? 0.0f : 0.5f), 0.8f),
                                p.getX() - fx * back + rx * side * lx,
                                p.getY() + ly * scaleY,
                                p.getZ() - fz * back + rz * side * lx,
                                0.0, 0.0, 0.0);
                    }
                }
            }
        }
    }

    // ====================================================================== JUMP CIRCLES
    public static final class JumpCircles extends Module {
        private final Setting.Mode style = mode("Particles", 0, Fx.STYLE_NAMES);
        private final Setting.Num size = num("Size", 1.0, 0.5, 2.5, 0.1);
        private final Setting.Bool landing = bool("Landing ring", true);

        public JumpCircles() {
            super("Jump Circles", "A ring spreads from your feet when you jump or land.", Category.EFFECTS, true);
        }

        @Override
        public void onJump(LocalPlayer p) {
            float sz = size.f();
            Effects.add(new Effects.ExpandingRing(p.getX(), p.getY() + 0.05, p.getZ(), 1.5 * sz, 10, style.index, 0.9f, 0.0));
            Effects.add(new Effects.ExpandingRing(p.getX(), p.getY() + 0.05, p.getZ(), 0.8 * sz, 6, style.index, 0.9f, 0.01));
        }

        @Override
        public void onLand(LocalPlayer p, double fall) {
            if (!landing.value || fall < 1.6) return;
            float sz = size.f();
            double r = (1.5 + Math.min(fall, 10.0) * 0.15) * sz;
            Effects.add(new Effects.ExpandingRing(p.getX(), p.getY() + 0.05, p.getZ(), r, 12, style.index, 1.0f, 0.0));
            Shapes.burst(p.getX(), p.getY() + 0.1, p.getZ(), Fx.count(8 + (int) Math.min(fall, 10)),
                    0.12 * sz, style.index, 0.9f);
        }
    }

    // ====================================================================== STEP PULSE
    public static final class StepPulse extends Module {
        private final Setting.Mode style = mode("Particles", 0, Fx.STYLE_NAMES);
        private final Setting.Num size = num("Size", 1.0, 0.5, 2.0, 0.1);
        private final Setting.Bool sprintOnly = bool("Sprint only", true);

        public StepPulse() {
            super("Step Pulse", "Small rings under your feet while you run.", Category.EFFECTS, false);
        }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (p == null || !p.onGround()) return;
            if (sprintOnly.value && !p.isSprinting()) return;
            Vec3 m = p.getDeltaMovement();
            if (m.x * m.x + m.z * m.z < 0.002) return;
            if (ModuleManager.ticks() % 8 != 0) return;
            Effects.add(new Effects.ExpandingRing(p.getX(), p.getY() + 0.05, p.getZ(),
                    0.9 * size.value, 6, style.index, 0.8f, 0.0));
        }
    }

    // ====================================================================== AMBIENT
    public static final class Ambient extends Module {
        private final Setting.Mode kind = mode("Kind", 0, "Stardust", "Fireflies", "Embers", "Snow");
        private final Setting.Num density = num("Density", 2, 1, 8, 1);
        private final Setting.Num radius = num("Radius", 12, 5, 24, 1);

        public Ambient() {
            super("Ambient", "Floating particles around you: stardust, fireflies, embers or snow.", Category.EFFECTS, false);
        }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (p == null) return;
            ThreadLocalRandom rnd = ThreadLocalRandom.current();
            int n = Fx.count(density.i());
            for (int i = 0; i < n; i++) {
                double a = rnd.nextDouble() * Math.PI * 2.0;
                double d = Math.sqrt(rnd.nextDouble()) * radius.value;
                double x = p.getX() + Math.cos(a) * d;
                double z = p.getZ() + Math.sin(a) * d;
                double y = p.getY() + rnd.nextDouble() * 6.0 - 1.5;
                double dx = (rnd.nextDouble() - 0.5) * 0.02;
                double dz = (rnd.nextDouble() - 0.5) * 0.02;
                switch (kind.index) {
                    case 0 -> Fx.spawn(Fx.particle(0, rnd.nextFloat(), 0.7f), x, y, z, dx, 0.01, dz);
                    case 1 -> Fx.spawn(Fx.particle(6, 0.0f, 1.0f), x, y, z, dx, (rnd.nextDouble() - 0.5) * 0.02, dz);
                    case 2 -> Fx.spawn(Fx.particle(7, 0.0f, 1.0f), x, p.getY() + rnd.nextDouble() * 2.0, z, dx, 0.03, dz);
                    default -> Fx.spawn(Fx.particle(8, 0.0f, 1.0f), x, p.getY() + 4.0 + rnd.nextDouble() * 4.0, z, dx, -0.03, dz);
                }
            }
        }
    }
}
