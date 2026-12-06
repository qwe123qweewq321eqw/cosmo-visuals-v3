package dev.cosmo.visuals.gui;

import dev.cosmo.visuals.core.Lang;
import dev.cosmo.visuals.core.Module;
import dev.cosmo.visuals.core.ModuleManager;
import dev.cosmo.visuals.core.Setting;
import dev.cosmo.visuals.core.Theme;
import dev.cosmo.visuals.util.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * The menu. Left: categories, themes, presets. Top: search and language. Middle: cards.
 * Click a card to switch the module, click the gear to open its options.
 */
public class ClickGui extends Screen {
    private enum Page { MODULES, THEMES, PRESETS }

    private static Page lastPage = Page.MODULES;
    private static Module.Category lastFilter;

    private final Screen parent;
    private final EditBox search;
    private final long openMs = System.currentTimeMillis();

    private Page page = lastPage;
    private Module.Category filter = lastFilter;
    private Module viewing;
    private String query = "";
    private int gridPage;
    private boolean animate = true;
    private boolean keepFocus;
    private int stagger;

    private String toast = "";
    private long toastUntil;

    // layout
    private int px, py, pw, ph, ax, ay, cw, ab;

    // text drawn on top of the widgets
    private String pageLabel = "";
    private int pageLabelX, pageLabelY;
    private Module titleModule;
    private int titleX, titleY;
    private String sectionText;
    private int sectionX, sectionY;

    public ClickGui(Screen parent) {
        super(Component.literal("Cosmo Visuals"));
        this.parent = parent;
        this.search = new EditBox(Minecraft.getInstance().font, 0, 0, 100, 10, Component.literal("search"));
        this.search.setBordered(false);
        this.search.setMaxLength(24);
        this.search.setResponder(text -> {
            query = text.toLowerCase(Locale.ROOT);
            gridPage = 0;
            keepFocus = true;
            this.rebuildWidgets();
        });
    }

    // ================================================================== helpers

    private long delay() {
        return Math.min(stagger++ * 20L, 360L);
    }

    private void add(int x, int y, int w, int h, long born, BooleanSupplier state, UiButton.Painter painter, Runnable action) {
        this.addRenderableWidget(new UiButton(x, y, w, h, born, delay(), state, painter, action));
    }

    private void toast(String text) {
        toast = text;
        toastUntil = System.currentTimeMillis() + 2200;
    }

    private void go(Page p, Module.Category f) {
        page = p;
        filter = f;
        viewing = null;
        gridPage = 0;
        lastPage = p;
        lastFilter = f;
        animate = true;
        this.rebuildWidgets();
    }

    private List<Module> filtered() {
        List<Module> list = new ArrayList<>();
        for (Module m : ModuleManager.all()) {
            if (filter != null && m.category != filter) continue;
            if (!query.isEmpty()
                    && !m.name.toLowerCase(Locale.ROOT).contains(query)
                    && !Lang.desc(m).toLowerCase(Locale.ROOT).contains(query)) continue;
            list.add(m);
        }
        return list;
    }

    // ================================================================== build

    @Override
    protected void init() {
        pw = Math.min(this.width - 20, 600);
        ph = Math.min(this.height - 20, 340);
        px = (this.width - pw) / 2;
        py = (this.height - ph) / 2;
        ax = px + 130;
        cw = pw - 130 - 12;
        ay = py + 46;
        ab = py + ph - 34;

        long born = animate ? System.currentTimeMillis() : 0L;
        animate = false;
        stagger = 0;
        pageLabel = "";
        titleModule = null;
        sectionText = null;

        int sx = ax, sy = py + 12, sw = cw - 96, sh = 20;
        this.addRenderableWidget(new PanelWidget(px, py, pw, ph, openMs, sx, sy, sw, sh));

        // search box sits inside the pill painted by the panel
        search.setX(sx + 24);
        search.setY(sy + 5);
        search.setWidth(sw - 32);
        search.setHint(Component.literal(Lang.t("Search", "Поиск")));
        this.addRenderableWidget(search);
        if (keepFocus) {
            this.setFocused(search);
            search.setFocused(true);
            keepFocus = false;
        }

        buildSidebar(born);
        buildTopRight(born);
        switch (page) {
            case MODULES -> {
                if (viewing == null) buildModules(born); else buildSettings(born);
            }
            case THEMES -> buildThemes(born);
            default -> buildPresets(born);
        }
    }

    private void nav(int x, int y, int w, long born, Supplier<String> label, IntSupplier count,
                     BooleanSupplier selected, Runnable action) {
        add(x, y, w, 22, born, selected, Ui.nav(label, count), action);
    }

    private void buildSidebar(long born) {
        int nx = px + 10, nw = 108, ny = py + 46, step = 25;

        nav(nx, ny, nw, born, () -> Lang.t("All modules", "Все модули"), () -> ModuleManager.all().size(),
                () -> page == Page.MODULES && filter == null, () -> go(Page.MODULES, null));
        int i = 1;
        for (Module.Category c : Module.Category.values()) {
            final Module.Category cc = c;
            nav(nx, ny + i * step, nw, born, () -> Lang.category(cc), () -> ModuleManager.of(cc).size(),
                    () -> page == Page.MODULES && filter == cc, () -> go(Page.MODULES, cc));
            i++;
        }

        int by = py + ph - 62;
        nav(nx, by, nw, born, () -> Lang.t("Presets", "Пресеты"), null,
                () -> page == Page.PRESETS, () -> go(Page.PRESETS, null));
        nav(nx, by + step, nw, born, () -> Lang.t("Themes", "Темы"), null,
                () -> page == Page.THEMES, () -> go(Page.THEMES, null));
    }

    private void buildTopRight(long born) {
        int closeX = ax + cw - 22;
        int enX = closeX - 6 - 26;
        int ruX = enX - 3 - 26;
        int y = py + 12;
        add(ruX, y, 26, 20, born, () -> Lang.ru, Ui.small(() -> "RU"), () -> {
            Lang.ru = true;
            ModuleManager.save();
            this.rebuildWidgets();
        });
        add(enX, y, 26, 20, born, () -> !Lang.ru, Ui.small(() -> "EN"), () -> {
            Lang.ru = false;
            ModuleManager.save();
            this.rebuildWidgets();
        });
        add(closeX, y, 22, 20, born, () -> false, Ui.small(() -> "x"), this::onClose);
    }

    private void pagination(int pages, long born) {
        if (pages <= 1) return;
        int cx = ax + cw / 2;
        int y = py + ph - 28;
        add(cx - 20 - 56, y, 56, 16, born, () -> false, Ui.small(() -> "< " + Lang.t("Prev", "Назад")), () -> {
            gridPage = Math.max(0, gridPage - 1);
            animate = true;
            this.rebuildWidgets();
        });
        add(cx + 20, y, 56, 16, born, () -> false, Ui.small(() -> Lang.t("Next", "Далее") + " >"), () -> {
            gridPage = Math.min(pages - 1, gridPage + 1);
            animate = true;
            this.rebuildWidgets();
        });
        pageLabel = (gridPage + 1) + " / " + pages;
        pageLabelX = cx;
        pageLabelY = y + 4;
    }

    // ------------------------------------------------------------------ modules
    private void buildModules(long born) {
        List<Module> list = filtered();
        int gap = 8, cardH = 40, cardW = (cw - gap) / 2;
        int rows = Math.max(1, (ab - ay + gap) / (cardH + gap));
        int per = rows * 2;
        int pages = Math.max(1, (list.size() + per - 1) / per);
        gridPage = Math.min(gridPage, pages - 1);

        int from = gridPage * per;
        int to = Math.min(list.size(), from + per);
        for (int i = from; i < to; i++) {
            final Module m = list.get(i);
            int k = i - from;
            int x = ax + (k % 2) * (cardW + gap);
            int y = ay + (k / 2) * (cardH + gap);
            add(x, y, cardW - 28, cardH, born, () -> m.isEnabled(), Ui.card(m), () -> m.toggle());
            add(x + cardW - 26, y, 26, cardH, born, () -> false, Ui.gear(), () -> {
                viewing = m;
                gridPage = 0;
                animate = true;
                this.rebuildWidgets();
            });
        }
        pagination(pages, born);
    }

    // ------------------------------------------------------------------ options of one module
    private void buildSettings(long born) {
        final Module m = viewing;
        add(ax, ay, 72, 20, born, () -> false, Ui.small(() -> "< " + Lang.t("Back", "Назад")), () -> {
            viewing = null;
            gridPage = 0;
            animate = true;
            this.rebuildWidgets();
        });
        titleModule = m;
        titleX = ax + 82;
        titleY = ay + 1;

        int top = ay + 30;
        int cols = cw > 380 ? 2 : 1;
        int gap = 8, h = 24, step = h + 6;
        int w = (cw - gap * (cols - 1)) / cols;
        int rows = Math.max(1, (ab - top + 6) / step);
        int per = rows * cols;
        List<Setting> list = m.settings;
        int pages = Math.max(1, (list.size() + per - 1) / per);
        gridPage = Math.min(gridPage, pages - 1);

        int from = gridPage * per;
        int to = Math.min(list.size(), from + per);
        for (int i = from; i < to; i++) {
            Setting s = list.get(i);
            int k = i - from;
            int x = ax + (k % cols) * (w + gap);
            int y = top + (k / cols) * step;
            if (s instanceof Setting.Bool b) {
                add(x, y, w, h, born, () -> b.value, Ui.toggle(b.name), () -> b.toggle());
            } else if (s instanceof Setting.Mode md) {
                add(x, y, w, h, born, () -> false, Ui.mode(md), () -> md.next());
            } else if (s instanceof Setting.Num n) {
                this.addRenderableWidget(new FlatSlider(x, y, w, h, n, born, delay()));
            }
        }
        pagination(pages, born);
    }

    // ------------------------------------------------------------------ themes
    private void buildThemes(long born) {
        int gap = 8, cardH = 44, cardW = (cw - gap * 2) / 3;
        for (int p = 0; p < Theme.NAMES.length; p++) {
            final int pi = p;
            int x = ax + (p % 3) * (cardW + gap);
            int y = ay + (p / 3) * (cardH + gap);
            add(x, y, cardW, cardH, born, () -> Theme.selected() == pi, Ui.themeCard(pi), () -> {
                if (Theme.palette != null) Theme.palette.index = pi;
                ModuleManager.save();
            });
        }
        int rows = (Theme.NAMES.length + 2) / 3;
        int sy = ay + rows * (cardH + gap) + 2;
        int half = (cw - gap) / 2;
        if (Theme.customHue != null) {
            this.addRenderableWidget(new FlatSlider(ax, sy, half, 24, Theme.customHue, born, delay()));
        }
        if (Theme.speed != null) {
            this.addRenderableWidget(new FlatSlider(ax + half + gap, sy, half, 24, Theme.speed, born, delay()));
        }
    }

    // ------------------------------------------------------------------ presets
    private void buildPresets(long born) {
        int gap = 8, cardH = 40, cardW = (cw - gap) / 2;
        List<Presets.Preset> all = Presets.all();
        for (int i = 0; i < all.size(); i++) {
            final Presets.Preset p = all.get(i);
            int x = ax + (i % 2) * (cardW + gap);
            int y = ay + (i / 2) * (cardH + gap);
            add(x, y, cardW, cardH, born, () -> false, Ui.presetCard(p), () -> {
                p.apply().run();
                ModuleManager.save();
                toast(Lang.t("Preset applied: ", "Пресет применён: ") + Lang.t(p.en(), p.ru()));
            });
        }
        int rows = (all.size() + 1) / 2;
        int y0 = ay + rows * (cardH + gap) + 16;
        sectionText = Lang.t("MY SLOTS", "МОИ СЛОТЫ");
        sectionX = ax;
        sectionY = y0 - 13;
        for (int slot = 1; slot <= 3; slot++) {
            final int sl = slot;
            int y = y0 + (slot - 1) * 30;
            add(ax, y, cw - 132, 26, born, () -> false, Ui.slotCard(sl), () -> { });
            add(ax + cw - 126, y, 60, 26, born, () -> false, Ui.small(() -> Lang.t("Save", "Сохранить")), () -> {
                boolean ok = ModuleManager.saveSlot(sl);
                toast(ok ? Lang.t("Saved to slot ", "Сохранено в слот ") + sl : Lang.t("Could not save", "Не удалось сохранить"));
            });
            add(ax + cw - 62, y, 60, 26, born, () -> false, Ui.small(() -> Lang.t("Load", "Загрузить")), () -> {
                boolean ok = ModuleManager.loadSlot(sl);
                if (ok) ModuleManager.save();
                toast(ok ? Lang.t("Loaded slot ", "Загружен слот ") + sl : Lang.t("Slot is empty", "Слот пуст"));
            });
        }
    }

    // ================================================================== draw

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        long now = System.currentTimeMillis();

        if (!pageLabel.isEmpty()) {
            Draw.centered(graphics, this.font, pageLabel, pageLabelX, pageLabelY, 0xFFA8A8C0);
        }
        if (titleModule != null) {
            Draw.gradientText(graphics, this.font, titleModule.name, titleX, titleY, now, 0.5f, 255);
            String d = Ui.fit(this.font, Lang.desc(titleModule), cw - 90);
            graphics.text(this.font, d, titleX, titleY + 10, 0xFF8A8AA6, true);
        }
        if (sectionText != null) {
            graphics.text(this.font, sectionText, sectionX, sectionY, 0xFF8A8AA6, true);
        }
        if (now < toastUntil) {
            Draw.centered(graphics, this.font, toast, px + pw / 2, py + ph - 13, Theme.at(now, 0.0f));
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;   // the world keeps running so you can watch the effects while you edit them
    }

    @Override
    public void onClose() {
        ModuleManager.save();
        this.minecraft.gui.setScreen(this.parent);
    }
}
