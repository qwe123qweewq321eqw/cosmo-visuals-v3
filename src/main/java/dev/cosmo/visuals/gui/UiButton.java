package dev.cosmo.visuals.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;

/**
 * A button that is painted completely by the mod. It keeps smooth hover and on/off animations
 * and a fade-in, and hands the actual drawing to a Painter. Clicking is handled by the vanilla Button.
 */
public class UiButton extends Button {
    @FunctionalInterface
    public interface Painter {
        /** appear, hover and state are all 0..1 */
        void paint(GuiGraphicsExtractor g, Minecraft mc, int x, int y, int w, int h,
                   float appear, float hover, float state, long now);
    }

    /** colour of the menu panel: the vanilla button sprite is covered with it before painting */
    public static final int BG = 0xFF0F0F19;

    private final Painter painter;
    private final BooleanSupplier stateSupplier;
    private final long born, delay;
    private float hover, state;
    private long last = System.currentTimeMillis();

    /** born = 0 means "already visible", otherwise the fade-in starts at born + delay */
    public UiButton(int x, int y, int w, int h, long born, long delay,
                    BooleanSupplier stateSupplier, Painter painter, Runnable action) {
        super(x, y, w, h, Component.empty(), b -> action.run(), Button.DEFAULT_NARRATION);
        this.born = born;
        this.delay = delay;
        this.stateSupplier = stateSupplier;
        this.painter = painter;
    }

    @Override
    public void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Minecraft mc = Minecraft.getInstance();
        long now = System.currentTimeMillis();
        float dt = Math.min(0.05f, (now - last) / 1000.0f);
        last = now;

        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        float appear = born <= 0 ? 1.0f : Math.max(0.0f, Math.min(1.0f, (now - born - delay) / 220.0f));
        appear = appear * appear * (3.0f - 2.0f * appear);

        hover += ((isHovered() ? 1.0f : 0.0f) - hover) * Math.min(1.0f, dt * 14.0f);
        state += ((stateSupplier.getAsBoolean() ? 1.0f : 0.0f) - state) * Math.min(1.0f, dt * 12.0f);

        g.fill(x, y, x + w, y + h, BG);
        if (appear <= 0.01f) return;
        painter.paint(g, mc, x, y, w, h, appear, hover, state, now);
    }
}
