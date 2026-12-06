package dev.cosmo.visuals.fx;

import net.minecraft.client.multiplayer.ClientLevel;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Runs effects that last more than one tick (expanding rings, rising helixes). */
public final class Effects {
    public interface Effect {
        /** returns true when the effect is finished */
        boolean tick(ClientLevel level);
    }

    private static final List<Effect> ACTIVE = new ArrayList<>();
    private static final int MAX_ACTIVE = 40;

    private Effects() {}

    public static void add(Effect e) {
        if (ACTIVE.size() < MAX_ACTIVE) ACTIVE.add(e);
    }

    public static void clear() {
        ACTIVE.clear();
    }

    public static void tick(ClientLevel level) {
        Iterator<Effect> it = ACTIVE.iterator();
        while (it.hasNext()) {
            if (it.next().tick(level)) it.remove();
        }
    }

    // ------------------------------------------------------------ ring that grows outward
    public static final class ExpandingRing implements Effect {
        private final double x, y, z, maxR, vy;
        private final int duration, style;
        private final float size;
        private int age;

        public ExpandingRing(double x, double y, double z, double maxR, int duration, int style, float size, double vy) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.maxR = maxR;
            this.duration = Math.max(2, duration);
            this.style = style;
            this.size = size;
            this.vy = vy;
        }

        @Override
        public boolean tick(ClientLevel level) {
            age++;
            double f = Math.min(1.0, age / (double) duration);
            double eased = 1.0 - (1.0 - f) * (1.0 - f);      // fast start, slow end
            double r = maxR * eased;
            int n = Fx.count(Math.max(8, (int) (r * 9)));
            Shapes.ring(x, y, z, r, n, style, age * 0.05f, size, vy);
            return age >= duration;
        }
    }

    // ------------------------------------------------------------ helix climbing upwards
    public static final class RisingHelix implements Effect {
        private final double x, y, z, r, height, turns;
        private final int duration, style;
        private final float size;
        private int age;

        public RisingHelix(double x, double y, double z, double r, double height, double turns,
                           int duration, int style, float size) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.r = r;
            this.height = height;
            this.turns = turns;
            this.duration = Math.max(2, duration);
            this.style = style;
            this.size = size;
        }

        @Override
        public boolean tick(ClientLevel level) {
            // two steps per tick make the line look continuous
            for (int k = 0; k < 2; k++) {
                double progress = Math.min(1.0, (age + k * 0.5) / duration);
                Shapes.helixStep(x, y, z, r, height, turns, progress, style, size);
            }
            age++;
            return age >= duration;
        }
    }

    // ------------------------------------------------------------ anything that needs a rotation angle over time
    public static final class Timed implements Effect {
        private final int duration;
        private final java.util.function.DoubleConsumer drawer;
        private int age;

        public Timed(int duration, java.util.function.DoubleConsumer drawer) {
            this.duration = Math.max(2, duration);
            this.drawer = drawer;
        }

        @Override
        public boolean tick(ClientLevel level) {
            drawer.accept(age * 0.25);
            age++;
            return age >= duration;
        }
    }
}
