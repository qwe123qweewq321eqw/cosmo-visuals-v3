package dev.cosmo.visuals.gui;

import dev.cosmo.visuals.core.Theme;
import dev.cosmo.visuals.util.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

/** Background of the menu: star field, glass panel, sidebar, logo and the search pill. Never clickable. */
public class PanelWidget extends AbstractWidget {
    private final long openMs;
    private final int sx, sy, sw, sh;   // search pill

    public PanelWidget(int x, int y, int w, int h, long openMs, int sx, int sy, int sw, int sh) {
        super(x, y, w, h, Component.empty());
        this.active = false;
        this.openMs = openMs;
        this.sx = sx;
        this.sy = sy;
        this.sw = sw;
        this.sh = sh;
    }

    private static double frac(double v) {
        return v - Math.floor(v);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Minecraft mc = Minecraft.getInstance();
        long now = System.currentTimeMillis();
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();

        float open = Math.max(0.0f, Math.min(1.0f, (now - openMs) / 260.0f));
        open = open * open * (3.0f - 2.0f * open);

        // twinkling star field behind the menu
        int scrW = mc.getWindow().getGuiScaledWidth();
        int scrH = mc.getWindow().getGuiScaledHeight();
        for (int i = 0; i < 70; i++) {
            double rx = frac(Math.sin(i * 12.9898) * 43758.5453);
            double ry = frac(Math.sin(i * 78.233) * 12345.6789);
            double speed = 0.004 + frac(Math.sin(i * 3.17) * 999.0) * 0.012;
            int stx = (int) (rx * scrW);
            int sty = (int) (((ry * scrH - now * speed) % scrH + scrH) % scrH);
            double tw = 0.35 + 0.65 * Math.abs(Math.sin(now * 0.002 + i));
            int size = (i % 5 == 0) ? 2 : 1;
            g.fill(stx, sty, stx + size, sty + size, Draw.alpha(Theme.at(now, i * 0.03f), (int) (190 * tw * open)));
        }

        // glass panel
        Draw.roundRect(g, x, y, w, h, 10, Draw.alpha(0x0C0C16, (int) (0xE8 * open)));
        Draw.roundOutline(g, x, y, w, h, 10, Draw.alpha(Theme.at(now, 0.0f), (int) (150 * open)));

        // sidebar
        Draw.roundRect(g, x + 6, y + 6, 116, h - 12, 8, Draw.alpha(0x000000, (int) (90 * open)));

        // logo
        Draw.gradientText(g, mc.font, "COSMO", x + 16, y + 14, now, 0.6f, (int) (255 * open));
        Draw.gradientText(g, mc.font, "VISUALS", x + 16, y + 25, now, 0.6f, (int) (255 * open));
        g.fill(x + 14, y + 38, x + 114, y + 39, Draw.alpha(0xFFFFFF, (int) (28 * open)));

        // search pill + magnifier
        Draw.roundRect(g, sx, sy, sw, sh, sh / 2, Draw.alpha(0x151522, (int) (255 * open)));
        Draw.roundOutline(g, sx, sy, sw, sh, sh / 2, Draw.alpha(0x2E2E48, (int) (255 * open)));
        int mx = sx + 11, my = sy + sh / 2 - 1;
        int mcol = Draw.alpha(0x8A8AA6, (int) (255 * open));
        Draw.circle(g, mx, my, 3.0f, mcol, 1);
        g.fill(mx + 3, my + 3, mx + 5, my + 5, mcol);
        g.fill(mx + 5, my + 5, mx + 7, my + 7, mcol);

        // divider between the bottom items and the list in the sidebar
        g.fill(x + 14, y + h - 66, x + 114, y + h - 65, Draw.alpha(0xFFFFFF, (int) (28 * open)));
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
}
