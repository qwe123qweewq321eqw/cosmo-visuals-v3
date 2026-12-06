package dev.cosmo.visuals.module;

import dev.cosmo.visuals.core.CombatTracker;
import dev.cosmo.visuals.core.HudCtx;
import dev.cosmo.visuals.core.HudModule;
import dev.cosmo.visuals.core.Module;
import dev.cosmo.visuals.core.ModuleManager;
import dev.cosmo.visuals.core.Setting;
import dev.cosmo.visuals.core.Stats;
import dev.cosmo.visuals.core.Theme;
import dev.cosmo.visuals.util.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Everything drawn on the screen that is not tied to a fight. */
public final class HudModules {
    private HudModules() {}

    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");

    // ====================================================================== WATERMARK
    public static final class Watermark extends HudModule {
        private final Setting.Mode style = mode("Style", 3, "Gradient", "Box", "Minimal", "Pill");
        private final Setting.Bool fps = bool("Show FPS", true);
        private final Setting.Bool time = bool("Show time", true);

        public Watermark() {
            super("Watermark", "The Cosmo Visuals name tag.", true, 4, 0, 6);
            addPosition();
        }

        @Override
        public void onHud(HudCtx c) {
            if (style.index == 3) {
                pill(c);
                return;
            }
            String title = "Cosmo Visuals";
            StringBuilder extra = new StringBuilder();
            if (fps.value) extra.append(Stats.fps()).append(" FPS");
            if (time.value) {
                if (extra.length() > 0) extra.append("  |  ");
                extra.append(LocalTime.now().format(CLOCK));
            }
            String suffix = extra.length() > 0 ? "  |  " + extra : "";

            int tw = c.width(title);
            int sw = c.width(suffix);
            int w = tw + sw + 14;
            int h = c.lineH() + 8;
            int x = px(c, w), y = py(c, h);
            GuiGraphicsExtractor g = c.g;

            switch (style.index) {
                case 0 -> {
                    Draw.panel(g, x, y, w, h, 0x70000000);
                    Draw.gradientText(g, c.mc.font, title, x + 7, y + 4, c.now, 0.7f, 255);
                    c.text(suffix, x + 7 + tw, y + 4, 0xFFCFCFE0);
                }
                case 1 -> {
                    Draw.panel(g, x, y, w, h, 0xA0101018);
                    g.fill(x, y + 1, x + 2, y + h - 1, Theme.at(c.now, 0.0f));
                    Draw.themeBar(g, x + 2, y + h - 1, w - 4, 1, c.now, 0.8f, 255);
                    Draw.gradientText(g, c.mc.font, title, x + 7, y + 4, c.now, 0.7f, 255);
                    c.text(suffix, x + 7 + tw, y + 4, 0xFFCFCFE0);
                }
                default -> Draw.gradientText(g, c.mc.font, title, x + 7, y + 4, c.now, 0.7f, 255);
            }
        }

        /** rounded pill: logo | name | player | fps | clock */
        private void pill(HudCtx c) {
            GuiGraphicsExtractor g = c.g;
            String title = "Cosmo Visuals";
            String player = c.mc.player != null ? c.mc.player.getName().getString() : "Player";
            List<String> parts = new ArrayList<>();
            parts.add(player);
            if (fps.value) parts.add(Stats.fps() + " FPS");
            if (time.value) parts.add(LocalTime.now().format(CLOCK));

            int pad = 10, logo = 9, gap = 7;
            int w = pad + logo + gap + c.width(title);
            for (String p : parts) w += gap * 2 + 1 + c.width(p);
            w += pad;
            int h = 18;
            int x = px(c, w), y = py(c, h);

            Draw.roundRect(g, x, y, w, h, 9, 0xB00B0B14);
            Draw.roundOutline(g, x, y, w, h, 9, Draw.alpha(Theme.at(c.now, 0.0f), 150));

            // little diamond logo in the theme colour
            int lx = x + pad, ly = y + (h - logo) / 2;
            int col = Theme.at(c.now, 0.2f);
            for (int i = 0; i < logo; i++) {
                int half = i <= logo / 2 ? i : logo - 1 - i;
                g.fill(lx + logo / 2 - half, ly + i, lx + logo / 2 + half + 1, ly + i + 1, col);
            }

            int tx = lx + logo + gap;
            int ty = y + (h - c.lineH()) / 2 + 1;
            Draw.gradientText(g, c.mc.font, title, tx, ty, c.now, 0.7f, 255);
            tx += c.width(title);
            for (String p : parts) {
                tx += gap;
                g.fill(tx, y + 5, tx + 1, y + h - 5, 0x55FFFFFF);
                tx += 1 + gap;
                c.text(p, tx, ty, 0xFFE6E6F4);
                tx += c.width(p);
            }
        }
    }

    // ====================================================================== INFO PANEL
    public static final class InfoPanel extends HudModule {
        private static final String[] FACING = {"South (+Z)", "West (-X)", "North (-Z)", "East (+X)"};
        private final Setting.Bool fps = bool("FPS", true);
        private final Setting.Bool coords = bool("Coordinates", true);
        private final Setting.Bool facing = bool("Direction", true);
        private final Setting.Bool speed = bool("Speed (blocks/s)", false);
        private final Setting.Bool time = bool("Clock", false);
        private final Setting.Bool background = bool("Background", true);

        public InfoPanel() {
            super("Info Panel", "FPS, coordinates, direction, speed and time.", true, 0, 4, 28);
            addPosition();
        }

        @Override
        public void onHud(HudCtx c) {
            LocalPlayer p = c.mc.player;
            List<String[]> rows = new ArrayList<>();
            if (fps.value) rows.add(new String[]{"FPS", Integer.toString(Stats.fps())});
            if (p != null) {
                if (coords.value) {
                    rows.add(new String[]{"XYZ", String.format(Locale.ROOT, "%.0f  %.0f  %.0f", p.getX(), p.getY(), p.getZ())});
                }
                if (facing.value) {
                    int idx = Math.floorMod(Math.round(p.getYRot() / 90.0f), 4);
                    rows.add(new String[]{"Facing", FACING[idx]});
                }
                if (speed.value) {
                    Vec3 m = p.getDeltaMovement();
                    double bps = Math.sqrt(m.x * m.x + m.z * m.z) * 20.0;
                    rows.add(new String[]{"Speed", String.format(Locale.ROOT, "%.1f", bps)});
                }
            }
            if (time.value) rows.add(new String[]{"Time", LocalTime.now().format(CLOCK)});
            if (rows.isEmpty()) return;

            int lh = c.lineH() + 2;
            int w = 0;
            for (String[] r : rows) w = Math.max(w, c.width(r[0]) + 8 + c.width(r[1]));
            w += 14;
            int h = rows.size() * lh + 6;
            int x = px(c, w), y = py(c, h);
            if (background.value) {
                Draw.panel(c.g, x, y, w, h, 0x90101018);
                c.g.fill(x, y + 1, x + 2, y + h - 1, Theme.at(c.now, 0.15f));
            }
            for (int i = 0; i < rows.size(); i++) {
                int ty = y + 4 + i * lh;
                c.text(rows.get(i)[0], x + 7, ty, 0xFFA8A8C8);
                c.text(rows.get(i)[1], x + 7 + c.width(rows.get(i)[0]) + 8, ty, Theme.at(c.now, i * 0.1f));
            }
        }
    }

    // ====================================================================== KEYSTROKES
    public static final class Keystrokes extends HudModule {
        private final Setting.Bool mouse = bool("Mouse buttons + CPS", true);
        private final Setting.Bool space = bool("Space bar", true);

        public Keystrokes() {
            super("Keystrokes", "WASD, mouse buttons and CPS.", true, 2, 6, 6);
            addPosition();
        }

        private void key(HudCtx c, int x, int y, int w, int h, String label, boolean down) {
            int bg = down ? Draw.alpha(Theme.at(c.now, x * 0.004f), 190) : 0x80000000;
            Draw.panel(c.g, x, y, w, h, bg);
            if (label != null) {
                Draw.centered(c.g, c.mc.font, label, x + w / 2, y + (h - c.lineH()) / 2 + 1,
                        down ? 0xFF101018 : 0xFFFFFFFF);
            }
        }

        @Override
        public void onHud(HudCtx c) {
            var o = c.mc.options;
            int k = 22, gap = 2;
            int w = k * 3 + gap * 2;
            int h = k * 2 + gap + (mouse.value ? gap + 20 : 0) + (space.value ? gap + 10 : 0);
            int x = px(c, w), y = py(c, h);

            key(c, x + k + gap, y, k, k, "W", o.keyUp.isDown());
            key(c, x, y + k + gap, k, k, "A", o.keyLeft.isDown());
            key(c, x + k + gap, y + k + gap, k, k, "S", o.keyDown.isDown());
            key(c, x + (k + gap) * 2, y + k + gap, k, k, "D", o.keyRight.isDown());

            int yy = y + k * 2 + gap * 2;
            if (mouse.value) {
                int bw = (w - gap) / 2;
                boolean l = o.keyAttack.isDown(), r = o.keyUse.isDown();
                key(c, x, yy, bw, 20, null, l);
                key(c, x + bw + gap, yy, bw, 20, null, r);
                int tl = l ? 0xFF101018 : 0xFFFFFFFF;
                int tr = r ? 0xFF101018 : 0xFFFFFFFF;
                Draw.centered(c.g, c.mc.font, "LMB", x + bw / 2, yy + 2, tl);
                Draw.centered(c.g, c.mc.font, Stats.cpsLeft() + " CPS", x + bw / 2, yy + 11, tl);
                Draw.centered(c.g, c.mc.font, "RMB", x + bw + gap + bw / 2, yy + 2, tr);
                Draw.centered(c.g, c.mc.font, Stats.cpsRight() + " CPS", x + bw + gap + bw / 2, yy + 11, tr);
                yy += 20 + gap;
            }
            if (space.value) {
                key(c, x, yy, w, 10, null, o.keyJump.isDown());
            }
        }
    }

    // ====================================================================== ARMOR STATUS
    public static final class ArmorStatus extends HudModule {
        private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        private static final String[] NAMES = {"Helmet", "Chest", "Legs", "Boots"};

        public ArmorStatus() {
            super("Armor Status", "Durability of the armor you wear.", true, 3, 6, 6);
            addPosition();
        }

        @Override
        public void onHud(HudCtx c) {
            LocalPlayer p = c.mc.player;
            if (p == null) return;
            int lh = c.lineH() + 3;
            int count = 0;
            for (EquipmentSlot s : SLOTS) {
                ItemStack st = p.getItemBySlot(s);
                if (!st.isEmpty() && st.isDamageableItem()) count++;
            }
            if (count == 0) return;

            int w = 104, h = count * lh + 6;
            int x = px(c, w), y = py(c, h);
            Draw.panel(c.g, x, y, w, h, 0x90101018);
            c.g.fill(x, y + 1, x + 2, y + h - 1, Theme.at(c.now, 0.5f));

            int row = 0;
            for (int i = 0; i < SLOTS.length; i++) {
                ItemStack st = p.getItemBySlot(SLOTS[i]);
                if (st.isEmpty() || !st.isDamageableItem()) continue;
                int max = Math.max(1, st.getMaxDamage());
                float ratio = Math.max(0.0f, Math.min(1.0f, 1.0f - st.getDamageValue() / (float) max));
                int ty = y + 4 + row * lh;
                c.text(NAMES[i], x + 7, ty, 0xFFA8A8C8);
                int bx = x + 46, bw = 34;
                c.g.fill(bx, ty + 2, bx + bw, ty + 6, 0x66000000);
                c.g.fill(bx, ty + 2, bx + (int) (bw * ratio), ty + 6, Theme.lerp(0xFF4040, 0x40FF80, ratio));
                c.text(Math.round(ratio * 100) + "%", bx + bw + 4, ty, 0xFFFFFFFF);
                row++;
            }
        }
    }

    // ====================================================================== POTION STATUS
    public static final class PotionStatus extends HudModule {
        private static final String[] ROMAN = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};

        public PotionStatus() {
            super("Potion Status", "Active potion effects with time left.", true, 2, 6, 94);
            addPosition();
        }

        @Override
        public void onHud(HudCtx c) {
            LocalPlayer p = c.mc.player;
            if (p == null || p.getActiveEffects().isEmpty()) return;

            List<String> names = new ArrayList<>();
            List<String> times = new ArrayList<>();
            List<Boolean> low = new ArrayList<>();
            for (MobEffectInstance inst : p.getActiveEffects()) {
                String name = inst.getEffect().value().getDisplayName().getString();
                int amp = inst.getAmplifier();
                names.add(name + " " + (amp < ROMAN.length ? ROMAN[amp] : Integer.toString(amp + 1)));
                int ticks = inst.getDuration();
                if (ticks < 0) {
                    times.add("inf");
                    low.add(false);
                } else {
                    int sec = ticks / 20;
                    times.add(String.format(Locale.ROOT, "%d:%02d", sec / 60, sec % 60));
                    low.add(sec < 10);
                }
            }

            int lh = c.lineH() + 2;
            int w = 0;
            for (int i = 0; i < names.size(); i++) w = Math.max(w, c.width(names.get(i)) + 10 + c.width(times.get(i)));
            w += 14;
            int h = names.size() * lh + 6;
            int x = px(c, w), y = py(c, h);
            Draw.panel(c.g, x, y, w, h, 0x90101018);
            c.g.fill(x, y + 1, x + 2, y + h - 1, Theme.at(c.now, 0.3f));
            boolean blink = (c.now / 300) % 2 == 0;
            for (int i = 0; i < names.size(); i++) {
                int ty = y + 4 + i * lh;
                c.text(names.get(i), x + 7, ty, Theme.at(c.now, i * 0.12f));
                int tc = low.get(i) && blink ? 0xFFFF6060 : 0xFFE6E6FF;
                c.text(times.get(i), x + w - 7 - c.width(times.get(i)), ty, tc);
            }
        }
    }

    // ====================================================================== MODULE LIST
    public static final class ModuleList extends HudModule {
        private final Setting.Bool background = bool("Background", true);
        private final Setting.Bool bar = bool("Side bar", true);
        private final Setting.Bool hideHud = bool("Hide HUD modules", true);

        public ModuleList() {
            super("Module List", "List of the enabled modules.", true, 1, 4, 4);
            listed = false;
            addPosition();
        }

        @Override
        public void onHud(HudCtx c) {
            List<Module> shown = new ArrayList<>();
            for (Module m : ModuleManager.all()) {
                if (!m.isEnabled() || !m.listed) continue;
                if (hideHud.value && m.category == Category.HUD) continue;
                shown.add(m);
            }
            if (shown.isEmpty()) return;
            shown.sort(Comparator.comparingInt((Module m) -> -c.width(m.name)));

            int lh = c.lineH() + 3;
            int maxW = c.width(shown.get(0).name) + 10;
            int h = shown.size() * lh;
            int baseX = px(c, maxW);
            int y = py(c, h);
            boolean right = alignRight();

            for (int i = 0; i < shown.size(); i++) {
                Module m = shown.get(i);
                int w = c.width(m.name) + 10;
                int x = right ? baseX + (maxW - w) : baseX;
                int ry = y + i * lh;
                int col = Theme.at(c.now, i * 0.07f);
                if (background.value) c.g.fill(x, ry, x + w, ry + lh, 0x78000000);
                if (bar.value) {
                    int bx = right ? x + w - 2 : x;
                    c.g.fill(bx, ry, bx + 2, ry + lh, col);
                }
                int tx = right ? x + 3 : x + 5;
                c.text(m.name, tx, ry + 2, col);
            }
        }
    }

    // ====================================================================== CROSSHAIR
    public static final class Crosshair extends Module {
        private final Setting.Mode style = mode("Style", 3, "Classic", "Dot", "Gap", "Cosmo", "Circle");
        private final Setting.Mode color = mode("Color", 0, "Theme", "White", "Red", "Green");
        private final Setting.Num size = num("Size", 5, 2, 12, 1);
        private final Setting.Num gap = num("Gap", 3, 0, 10, 1);
        private final Setting.Num thickness = num("Thickness", 1, 1, 3, 1);
        private final Setting.Bool dynamic = bool("Dynamic gap", true);
        private final Setting.Bool cooldown = bool("Attack cooldown bar", true);
        private final Setting.Bool outline = bool("Outline", true);
        private float dyn;

        public Crosshair() {
            super("Crosshair", "Replaces the vanilla crosshair. When off, a plain white cross is drawn.", Category.HUD, true);
            listed = false;
        }

        /** called from the replaced vanilla crosshair element */
        public static void renderElement(HudCtx c) {
            LocalPlayer p = c.mc.player;
            if (p == null || !c.firstPerson()) return;
            Crosshair m = ModuleManager.get(Crosshair.class);
            if (m == null || !m.isEnabled()) {
                plain(c);
                return;
            }
            m.draw(c, p);
        }

        private static void plain(HudCtx c) {
            int cx = c.w / 2, cy = c.h / 2;
            int[] cols = {0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF};
            plus(c.g, cx, cy, 0, 5, 1, cols, true);
        }

        private static void arm(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int col, boolean outline) {
            if (outline) g.fill(x1 - 1, y1 - 1, x2 + 1, y2 + 1, 0xA0000000);
            g.fill(x1, y1, x2, y2, col);
        }

        /** cols = colours of the left, top, right and bottom arm */
        private static void plus(GuiGraphicsExtractor g, int cx, int cy, int gap, int len, int th, int[] cols, boolean outline) {
            int half = th / 2;
            arm(g, cx - gap - len, cy - half, cx - gap, cy - half + th, cols[0], outline);          // left
            arm(g, cx - half, cy - gap - len, cx - half + th, cy - gap, cols[1], outline);          // top
            arm(g, cx + 1 + gap, cy - half, cx + 1 + gap + len, cy - half + th, cols[2], outline);  // right
            arm(g, cx - half, cy + 1 + gap, cx - half + th, cy + 1 + gap + len, cols[3], outline);  // bottom
        }

        private int baseColor(HudCtx c, float offset) {
            return switch (color.index) {
                case 1 -> 0xFFFFFFFF;
                case 2 -> 0xFFFF5555;
                case 3 -> 0xFF55FF77;
                default -> Theme.at(c.now, offset);
            };
        }

        private void draw(HudCtx c, LocalPlayer p) {
            GuiGraphicsExtractor g = c.g;
            int cx = c.w / 2, cy = c.h / 2;
            int th = thickness.i();
            int len = size.i();

            // gap grows while moving and pulses after a hit
            float target = 0.0f;
            if (dynamic.value) {
                Vec3 m = p.getDeltaMovement();
                if (m.x * m.x + m.z * m.z > 0.002) target += 2.0f;
                if (!p.onGround()) target += 2.0f;
                long since = c.now - CombatTracker.lastHitMs();
                if (since >= 0 && since < 150) target += (150 - since) / 50.0f;
            }
            dyn += (target - dyn) * 0.25f;
            int gp = gap.i() + Math.round(dyn);

            int[] cols = {baseColor(c, 0.0f), baseColor(c, 0.25f), baseColor(c, 0.5f), baseColor(c, 0.75f)};
            switch (style.index) {
                case 0 -> plus(g, cx, cy, 0, len, th, cols, outline.value);
                case 1 -> {
                    int r = th + 1;
                    arm(g, cx - r / 2, cy - r / 2, cx - r / 2 + r + 1, cy - r / 2 + r + 1, cols[0], outline.value);
                }
                case 2 -> plus(g, cx, cy, gp, len, th, cols, outline.value);
                case 3 -> {
                    plus(g, cx, cy, gp, len, th, cols, outline.value);
                    g.fill(cx, cy, cx + 1, cy + 1, cols[0]);
                }
                default -> Draw.circle(g, cx, cy, len + gp + 1, cols[0], th);
            }

            if (cooldown.value) {
                float charge = p.getAttackStrengthScale(0.0f);
                if (charge < 1.0f) {
                    int bw = 18;
                    int x0 = cx - bw / 2;
                    int y0 = cy + len + gp + 8;
                    g.fill(x0 - 1, y0 - 1, x0 + bw + 1, y0 + 3, 0x88000000);
                    g.fill(x0, y0, x0 + (int) (bw * charge), y0 + 2, cols[0]);
                }
            }
        }
    }

    // ====================================================================== FPS GRAPH
    public static final class FpsGraph extends HudModule {
        private static final int BARS = 60;
        private final float[] history = new float[BARS];
        private int head;
        private long lastNs = System.nanoTime();

        public FpsGraph() {
            super("FPS Graph", "A small graph of your frame times.", false, 0, 4, 96);
            addPosition();
        }

        @Override
        public void onHud(HudCtx c) {
            long ns = System.nanoTime();
            float ms = (ns - lastNs) / 1_000_000.0f;
            lastNs = ns;
            history[head] = Math.min(ms, 100.0f);
            head = (head + 1) % BARS;

            int w = BARS * 2 + 10, h = 44;
            int x = px(c, w), y = py(c, h);
            Draw.panel(c.g, x, y, w, h, 0x90101018);
            c.g.fill(x, y + 1, x + 2, y + h - 1, Theme.at(c.now, 0.4f));
            c.text("Frame time", x + 7, y + 3, 0xFFA8A8C8);

            int base = y + h - 3;
            for (int i = 0; i < BARS; i++) {
                float v = history[(head + i) % BARS];
                int bh = Math.max(1, (int) (Math.min(v / 33.3f, 1.0f) * 26));
                float bad = Math.max(0.0f, Math.min(1.0f, (v - 16.0f) / 34.0f));
                c.g.fill(x + 6 + i * 2, base - bh, x + 6 + i * 2 + 2, base, Theme.lerp(0xFF40FF90, 0xFFFF4040, bad));
            }
        }
    }
}
