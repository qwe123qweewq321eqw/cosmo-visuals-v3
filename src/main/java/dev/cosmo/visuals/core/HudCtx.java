package dev.cosmo.visuals.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Everything a module needs to draw one HUD frame. */
public final class HudCtx {
    public final GuiGraphicsExtractor g;
    public final Minecraft mc;
    public final int w, h;
    public final float partial;
    public final long now;

    public HudCtx(GuiGraphicsExtractor g, Minecraft mc, float partial) {
        this.g = g;
        this.mc = mc;
        this.partial = partial;
        this.w = mc.getWindow().getGuiScaledWidth();
        this.h = mc.getWindow().getGuiScaledHeight();
        this.now = System.currentTimeMillis();
    }

    public void text(String s, int x, int y, int color) {
        g.text(mc.font, s, x, y, color, true);
    }

    public int width(String s) {
        return mc.font.width(s);
    }

    public int lineH() {
        return mc.font.lineHeight;
    }

    public boolean firstPerson() {
        return mc.options.getCameraType().isFirstPerson();
    }
}
