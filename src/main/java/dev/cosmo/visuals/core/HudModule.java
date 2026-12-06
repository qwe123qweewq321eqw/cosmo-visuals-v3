package dev.cosmo.visuals.core;

/** A module that sits in a screen corner with adjustable offsets. */
public abstract class HudModule extends Module {
    private final Setting.Mode corner;
    private final Setting.Num offX, offY;

    /** corner: 0 top-left, 1 top-right, 2 bottom-left, 3 bottom-right */
    protected HudModule(String name, String description, boolean def, int corner, int ox, int oy) {
        super(name, description, Category.HUD, def);
        this.corner = new Setting.Mode("Corner", corner, "Top left", "Top right", "Bottom left", "Bottom right", "Top center", "Bottom center");
        this.offX = new Setting.Num("Offset X", ox, 0, 500, 1);
        this.offY = new Setting.Num("Offset Y", oy, 0, 300, 1);
    }

    /** call at the end of the subclass constructor so these options are listed last */
    protected void addPosition() {
        settings.add(corner);
        settings.add(offX);
        settings.add(offY);
    }

    protected int px(HudCtx c, int w) {
        if (corner.index >= 4) return (c.w - w) / 2 + offX.i();
        boolean right = corner.index == 1 || corner.index == 3;
        return right ? c.w - w - offX.i() : offX.i();
    }

    protected int py(HudCtx c, int h) {
        boolean bottom = corner.index == 2 || corner.index == 3 || corner.index == 5;
        return bottom ? c.h - h - offY.i() : offY.i();
    }

    protected boolean alignRight() {
        return corner.index == 1 || corner.index == 3;
    }
}
