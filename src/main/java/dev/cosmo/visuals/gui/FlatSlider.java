package dev.cosmo.visuals.gui;

import dev.cosmo.visuals.core.Setting;
import dev.cosmo.visuals.core.Theme;
import dev.cosmo.visuals.util.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

/** Slider for a number setting, drawn as a card whose background fills up. Dragging is handled by the vanilla slider. */
public class FlatSlider extends AbstractSliderButton {
    private final Setting.Num setting;
    private final long born, delay;
    private float hover;
    private long last = System.currentTimeMillis();

    public FlatSlider(int x, int y, int w, int h, Setting.Num setting, long born, long delay) {
        super(x, y, w, h, Component.empty(), setting.normalized());
        this.setting = setting;
        this.born = born;
        this.delay = delay;
    }

    @Override
    protected void updateMessage() {
    }

    @Override
    protected void applyValue() {
        setting.set(setting.min + this.value * (setting.max - setting.min));
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Minecraft mc = Minecraft.getInstance();
        long now = System.currentTimeMillis();
        float dt = Math.min(0.05f, (now - last) / 1000.0f);
        last = now;

        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        float ap = born <= 0 ? 1.0f : Math.max(0.0f, Math.min(1.0f, (now - born - delay) / 220.0f));
        ap = ap * ap * (3.0f - 2.0f * ap);
        if (ap <= 0.01f) return;
        hover += ((isHovered() ? 1.0f : 0.0f) - hover) * Math.min(1.0f, dt * 14.0f);

        int accent = Theme.at(now, y * 0.003f);
        int base = Theme.lerp(Ui.CARD, Ui.CARD_HOVER, hover);
        Ui.box(g, x, y, w, h, 6, Ui.fade(base, ap), Ui.fade(Theme.lerp(Ui.BORDER, Ui.BORDER_HOVER, hover), ap));

        int inner = w - 4;
        int fill = (int) (inner * Math.max(0.0, Math.min(1.0, setting.normalized())));
        if (fill > 3) {
            Draw.roundRect(g, x + 2, y + 2, fill, h - 4, 4, Ui.fade(Theme.lerp(base, accent, 0.5f), ap));
        }

        int ty = y + (h - mc.font.lineHeight) / 2 + 1;
        g.text(mc.font, Ui.fit(mc.font, setting.name, w / 2 - 6), x + 9, ty, Ui.fade(0xFFFFFFFF, ap), true);
        String v = setting.display();
        g.text(mc.font, v, x + w - 9 - mc.font.width(v), ty, Ui.fade(0xFFE6E6FF, ap), true);
    }
}
