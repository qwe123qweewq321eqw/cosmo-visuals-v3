package dev.cosmo.visuals.util;

import dev.cosmo.visuals.core.Theme;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Small 2D drawing helpers built only from fill() and text(). */
public final class Draw {
    private Draw() {}

    public static int alpha(int rgb, int a) {
        return (Math.max(0, Math.min(255, a)) << 24) | (rgb & 0xFFFFFF);
    }

    public static void rect(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + h, color);
    }

    /** rectangle with cut corners (looks rounded at GUI scale) */
    public static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x + 1, y, x + w - 1, y + h, color);
        g.fill(x, y + 1, x + w, y + h - 1, color);
    }

    public static void outline(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y + 1, x + 1, y + h - 1, color);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    /** horizontal strip coloured by the theme */
    public static void themeBar(GuiGraphicsExtractor g, int x, int y, int w, int h, long now, float spread, int a) {
        int step = 2;
        for (int i = 0; i < w; i += step) {
            int c = Theme.at(now, (i / (float) Math.max(1, w)) * spread);
            g.fill(x + i, y, x + Math.min(w, i + step), y + h, alpha(c, a));
        }
    }

    /** circle outline made of small squares */
    public static void circle(GuiGraphicsExtractor g, int cx, int cy, float r, int color, int size) {
        int n = Math.max(16, (int) (r * 1.5f));
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * i / n;
            int x = cx + (int) Math.round(Math.cos(a) * r);
            int y = cy + (int) Math.round(Math.sin(a) * r);
            g.fill(x, y, x + size, y + size, color);
        }
    }

    public static void text(GuiGraphicsExtractor g, Font f, String s, int x, int y, int color) {
        g.text(f, s, x, y, color, true);
    }

    public static void centered(GuiGraphicsExtractor g, Font f, String s, int cx, int y, int color) {
        g.text(f, s, cx - f.width(s) / 2, y, color, true);
    }

    /** text where every letter has its own theme colour */
    public static void gradientText(GuiGraphicsExtractor g, Font f, String s, int x, int y,
                                    long now, float spread, int a) {
        int px = x;
        for (int i = 0; i < s.length(); i++) {
            String ch = String.valueOf(s.charAt(i));
            int c = alpha(Theme.at(now, (i / (float) Math.max(1, s.length())) * spread), a);
            g.text(f, ch, px, y, c, true);
            px += f.width(ch);
        }
    }

    public static int gradientWidth(Font f, String s) {
        return f.width(s);
    }

    // ------------------------------------------------------------ rounded shapes

    private static int inset(int dy, int h, int r) {
        int d = Math.min(dy, h - 1 - dy);
        if (d >= r) return 0;
        double c = r - d - 0.5;
        return (int) Math.round(r - Math.sqrt(Math.max(0.0, r * r - c * c)));
    }

    /** filled rectangle with round corners */
    public static void roundRect(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int color) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        for (int dy = 0; dy < h; dy++) {
            int in = inset(dy, h, r);
            g.fill(x + in, y + dy, x + w - in, y + dy + 1, color);
        }
    }

    /** 1px outline of a rectangle with round corners */
    public static void roundOutline(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int color) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        for (int dy = 0; dy < h; dy++) {
            int in = inset(dy, h, r);
            int d = Math.min(dy, h - 1 - dy);
            if (d == 0) {
                g.fill(x + in, y + dy, x + w - in, y + dy + 1, color);
            } else {
                int prev = inset(dy < h / 2 ? dy - 1 : dy + 1, h, r);
                int edge = Math.max(1, Math.abs(in - prev));
                g.fill(x + in, y + dy, x + in + edge, y + dy + 1, color);
                g.fill(x + w - in - edge, y + dy, x + w - in, y + dy + 1, color);
            }
        }
    }
}
