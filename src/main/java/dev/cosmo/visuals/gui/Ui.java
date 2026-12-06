package dev.cosmo.visuals.gui;

import dev.cosmo.visuals.core.Lang;
import dev.cosmo.visuals.core.Module;
import dev.cosmo.visuals.core.Setting;
import dev.cosmo.visuals.core.Theme;
import dev.cosmo.visuals.util.Draw;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.function.IntSupplier;
import java.util.function.Supplier;

/** All the looks of the menu: cards, sidebar items, switches, small buttons. */
public final class Ui {
    static final int CARD = 0xFF161624;
    static final int CARD_HOVER = 0xFF1F1F32;
    static final int BORDER = 0xFF26263A;
    static final int BORDER_HOVER = 0xFF3C3C5A;
    static final int TEXT = 0xFFD0D0E4;
    static final int DIM = 0xFF8A8AA6;

    private Ui() {}

    /** fades an opaque colour in from the panel colour (0 = invisible, 1 = full) */
    static int fade(int color, float appear) {
        return Theme.lerp(UiButton.BG, color, appear);
    }

    static void box(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int fill, int border) {
        Draw.roundRect(g, x, y, w, h, r, border);
        Draw.roundRect(g, x + 1, y + 1, w - 2, h - 2, Math.max(1, r - 1), fill);
    }

    static String fit(Font f, String s, int maxWidth) {
        if (f.width(s) <= maxWidth) return s;
        String t = s;
        while (t.length() > 1 && f.width(t + "...") > maxWidth) t = t.substring(0, t.length() - 1);
        return t + "...";
    }

    // ------------------------------------------------------------ module card
    public static UiButton.Painter card(Module m) {
        return (g, mc, x, y, w, h, ap, hv, st, now) -> {
            int accent = Theme.at(now, y * 0.003f);
            int tint = Theme.lerp(CARD, accent, 0.22f);
            int fill = Theme.lerp(Theme.lerp(CARD, CARD_HOVER, hv), tint, st * 0.6f);
            int border = Theme.lerp(Theme.lerp(BORDER, BORDER_HOVER, hv), accent, st * 0.9f);
            box(g, x, y, w, h, 6, fade(fill, ap), fade(border, ap));

            int dot = Theme.lerp(0xFFFF6B6B, 0xFF7CFFB0, st);
            g.fill(x + 9, y + 9, x + 13, y + 13, fade(dot, ap));
            g.text(mc.font, fit(mc.font, m.name, w - 30), x + 19, y + 8,
                    fade(Theme.lerp(TEXT, 0xFFFFFFFF, Math.max(hv, st)), ap), true);
            g.text(mc.font, fit(mc.font, Lang.desc(m), w - 20), x + 10, y + 23, fade(DIM, ap), true);
        };
    }

    /** the small gear tile next to a card */
    public static UiButton.Painter gear() {
        return (g, mc, x, y, w, h, ap, hv, st, now) -> {
            int accent = Theme.at(now, y * 0.003f);
            int border = Theme.lerp(BORDER, accent, hv);
            box(g, x, y, w, h, 6, fade(Theme.lerp(CARD, CARD_HOVER, hv), ap), fade(border, ap));
            int cx = x + w / 2, cy = y + h / 2;
            int col = fade(Theme.lerp(DIM, 0xFFFFFFFF, hv), ap);
            Draw.circle(g, cx, cy, 3.0f, col, 1);
            g.fill(cx - 1, cy - 6, cx + 1, cy - 4, col);
            g.fill(cx - 1, cy + 4, cx + 1, cy + 6, col);
            g.fill(cx - 6, cy - 1, cx - 4, cy + 1, col);
            g.fill(cx + 4, cy - 1, cx + 6, cy + 1, col);
        };
    }

    // ------------------------------------------------------------ sidebar item
    public static UiButton.Painter nav(Supplier<String> label, IntSupplier count) {
        return (g, mc, x, y, w, h, ap, hv, st, now) -> {
            int accent = Theme.at(now, 0.1f);
            if (st > 0.02f) {
                Draw.roundRect(g, x, y, w, h, 5, fade(Theme.lerp(UiButton.BG, accent, 0.22f * st), ap));
                g.fill(x, y + 4, x + 2, y + h - 4, fade(accent, ap));
            } else if (hv > 0.02f) {
                Draw.roundRect(g, x, y, w, h, 5, fade(Theme.lerp(UiButton.BG, 0xFF1C1C2C, hv), ap));
            }
            int ty = y + (h - mc.font.lineHeight) / 2 + 1;
            int col = Theme.lerp(0xFFA8A8C0, 0xFFFFFFFF, Math.max(st, hv));
            g.text(mc.font, label.get(), x + 10, ty, fade(col, ap), true);
            int n = count == null ? -1 : count.getAsInt();
            if (n >= 0) {
                String s = Integer.toString(n);
                g.text(mc.font, s, x + w - 8 - mc.font.width(s), ty, fade(DIM, ap), true);
            }
        };
    }

    // ------------------------------------------------------------ small pill button (Back, Prev, RU, EN ...)
    public static UiButton.Painter small(Supplier<String> label) {
        return (g, mc, x, y, w, h, ap, hv, st, now) -> {
            int accent = Theme.at(now, 0.0f);
            int fill = Theme.lerp(Theme.lerp(CARD, CARD_HOVER, hv), Theme.lerp(CARD, accent, 0.35f), st);
            int border = Theme.lerp(Theme.lerp(BORDER, BORDER_HOVER, hv), accent, st);
            box(g, x, y, w, h, Math.min(8, h / 2), fade(fill, ap), fade(border, ap));
            String s = label.get();
            g.text(mc.font, s, x + (w - mc.font.width(s)) / 2, y + (h - mc.font.lineHeight) / 2 + 1,
                    fade(Theme.lerp(TEXT, 0xFFFFFFFF, Math.max(hv, st)), ap), true);
        };
    }

    // ------------------------------------------------------------ option rows
    public static UiButton.Painter toggle(String name) {
        return (g, mc, x, y, w, h, ap, hv, st, now) -> {
            int accent = Theme.at(now, y * 0.003f);
            box(g, x, y, w, h, 6, fade(Theme.lerp(CARD, CARD_HOVER, hv), ap),
                    fade(Theme.lerp(BORDER, BORDER_HOVER, hv), ap));
            g.text(mc.font, fit(mc.font, name, w - 50), x + 9, y + (h - mc.font.lineHeight) / 2 + 1, fade(TEXT, ap), true);
            // switch
            int sw = 24, sh = 12;
            int sx = x + w - sw - 8, sy = y + (h - sh) / 2;
            Draw.roundRect(g, sx, sy, sw, sh, 6, fade(Theme.lerp(0xFF34344A, accent, st), ap));
            int kx = sx + 2 + Math.round(st * (sw - sh));
            Draw.roundRect(g, kx, sy + 2, sh - 4, sh - 4, 4, fade(0xFFFFFFFF, ap));
        };
    }

    public static UiButton.Painter mode(Setting.Mode s) {
        return (g, mc, x, y, w, h, ap, hv, st, now) -> {
            int accent = Theme.at(now, y * 0.003f);
            box(g, x, y, w, h, 6, fade(Theme.lerp(CARD, CARD_HOVER, hv), ap),
                    fade(Theme.lerp(BORDER, BORDER_HOVER, hv), ap));
            int ty = y + (h - mc.font.lineHeight) / 2 + 1;
            g.text(mc.font, fit(mc.font, s.name, w / 2 - 10), x + 9, ty, fade(TEXT, ap), true);
            String v = s.get() + " >";
            g.text(mc.font, v, x + w - 9 - mc.font.width(v), ty, fade(accent, ap), true);
        };
    }

    // ------------------------------------------------------------ theme card
    public static UiButton.Painter themeCard(int palette) {
        return (g, mc, x, y, w, h, ap, hv, st, now) -> {
            int accent = Theme.colorFor(palette, now * 0.0002f);
            int border = Theme.lerp(Theme.lerp(BORDER, BORDER_HOVER, hv), accent, st);
            box(g, x, y, w, h, 6, fade(Theme.lerp(CARD, CARD_HOVER, hv), ap), fade(border, ap));
            g.text(mc.font, Theme.NAMES[palette], x + 9, y + 8, fade(Theme.lerp(TEXT, 0xFFFFFFFF, Math.max(st, hv)), ap), true);
            int bw = w - 18;
            for (int i = 0; i < bw; i += 2) {
                int c = Theme.colorFor(palette, (i / (float) bw) + now * 0.0002f);
                g.fill(x + 9 + i, y + h - 15, x + 9 + Math.min(bw, i + 2), y + h - 8, fade(c, ap));
            }
            if (st > 0.5f) g.text(mc.font, "*", x + w - 13, y + 8, fade(accent, ap), true);
        };
    }

    // ------------------------------------------------------------ preset card
    public static UiButton.Painter presetCard(Presets.Preset p) {
        return (g, mc, x, y, w, h, ap, hv, st, now) -> {
            int accent = Theme.at(now, y * 0.003f);
            int border = Theme.lerp(BORDER, accent, hv);
            box(g, x, y, w, h, 6, fade(Theme.lerp(CARD, CARD_HOVER, hv), ap), fade(border, ap));
            g.text(mc.font, Lang.t(p.en(), p.ru()), x + 10, y + 8, fade(Theme.lerp(TEXT, 0xFFFFFFFF, hv), ap), true);
            g.text(mc.font, fit(mc.font, Lang.t(p.descEn(), p.descRu()), w - 20), x + 10, y + 23, fade(DIM, ap), true);
        };
    }

    public static UiButton.Painter slotCard(int slot) {
        return (g, mc, x, y, w, h, ap, hv, st, now) -> {
            box(g, x, y, w, h, 6, fade(CARD, ap), fade(BORDER, ap));
            boolean has = dev.cosmo.visuals.core.ModuleManager.slotExists(slot);
            g.text(mc.font, Lang.t("Slot ", "Слот ") + slot, x + 10, y + (h - mc.font.lineHeight) / 2 + 1, fade(TEXT, ap), true);
            String s = has ? Lang.t("saved", "сохранён") : Lang.t("empty", "пусто");
            g.text(mc.font, s, x + w - 10 - mc.font.width(s), y + (h - mc.font.lineHeight) / 2 + 1,
                    fade(has ? 0xFF7CFFB0 : DIM, ap), true);
        };
    }
}
