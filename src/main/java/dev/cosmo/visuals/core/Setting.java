package dev.cosmo.visuals.core;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.Locale;

/** A single option of a module. Three kinds: on/off, number slider, list of modes. */
public abstract class Setting {
    public final String name;

    protected Setting(String name) {
        this.name = name;
    }

    public abstract JsonElement save();

    public abstract void load(JsonElement e);

    public abstract void reset();

    // ------------------------------------------------------------------ on / off
    public static final class Bool extends Setting {
        public boolean value;
        private final boolean def;

        public Bool(String name, boolean def) {
            super(name);
            this.value = def;
            this.def = def;
        }

        public void toggle() {
            value = !value;
        }

        @Override
        public void reset() {
            value = def;
        }

        @Override
        public JsonElement save() {
            return new JsonPrimitive(value);
        }

        @Override
        public void load(JsonElement e) {
            try {
                if (e != null && e.isJsonPrimitive()) value = e.getAsBoolean();
            } catch (Exception ignored) {
            }
        }
    }

    // ------------------------------------------------------------------ number
    public static final class Num extends Setting {
        public double value;
        public final double min, max, step;
        private final double def;

        public Num(String name, double def, double min, double max, double step) {
            super(name);
            this.min = min;
            this.max = max;
            this.step = step;
            this.def = def;
            set(def);
        }

        public void set(double v) {
            v = Math.max(min, Math.min(max, v));
            if (step > 0) v = Math.round(v / step) * step;
            value = Math.max(min, Math.min(max, v));
        }

        @Override
        public void reset() {
            set(def);
        }

        public float f() {
            return (float) value;
        }

        public int i() {
            return (int) Math.round(value);
        }

        public double normalized() {
            return max == min ? 0 : (value - min) / (max - min);
        }

        public String display() {
            if (step >= 1) return Integer.toString(i());
            return String.format(Locale.ROOT, "%.2f", value);
        }

        @Override
        public JsonElement save() {
            return new JsonPrimitive(value);
        }

        @Override
        public void load(JsonElement e) {
            try {
                if (e != null && e.isJsonPrimitive()) set(e.getAsDouble());
            } catch (Exception ignored) {
            }
        }
    }

    // ------------------------------------------------------------------ list of modes
    public static final class Mode extends Setting {
        public int index;
        public final String[] modes;
        private final int def;

        public Mode(String name, int def, String... modes) {
            super(name);
            this.modes = modes;
            this.def = Math.max(0, Math.min(modes.length - 1, def));
            this.index = this.def;
        }

        public String get() {
            return modes[index];
        }

        public boolean is(int i) {
            return index == i;
        }

        public void next() {
            index = (index + 1) % modes.length;
        }

        @Override
        public void reset() {
            index = def;
        }

        @Override
        public JsonElement save() {
            return new JsonPrimitive(index);
        }

        @Override
        public void load(JsonElement e) {
            try {
                if (e != null && e.isJsonPrimitive()) {
                    int v = e.getAsInt();
                    if (v >= 0 && v < modes.length) index = v;
                }
            } catch (Exception ignored) {
            }
        }
    }
}
