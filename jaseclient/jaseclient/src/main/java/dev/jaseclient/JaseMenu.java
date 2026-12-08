package dev.jaseclient;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Jase Client menu: sidebar with categories, a search box and a card per module.
 * All the looks are drawn in renderBackground. The real (clickable) widgets on top are
 * see-through buttons, so only vanilla widget APIs are used.
 */
public class JaseMenu extends Screen {

    private static final int SIDEBAR_W = 96;
    private static final int CARD_H = 32;
    private static final int CARD_GAP = 4;
    private static final int MAX_CARDS = 5;

    private static final int BG = 0xF0100D16;
    private static final int SIDEBAR = 0xFF0B0911;
    private static final int CARD = 0xFF1B1724;
    private static final int CARD_HOVER = 0xFF241E31;
    private static final int ACCENT = 0xFF8B5CF6;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GRAY = 0xFF9CA3AF;
    private static final int OFF = 0xFF3F3A4D;

    private int selected = 0;
    private String query = "";

    private int px, py, pw, ph, cx, cw, cardsTop;
    private EditBox search;
    private final List<Button> catButtons = new ArrayList<>();
    private Button[] toggles;
    private RangeSlider[] sliders;
    private final List<Integer> shown = new ArrayList<>();

    public JaseMenu() {
        super(Component.literal("Jase Client"));
    }

    @Override
    protected void init() {
        pw = Math.min(460, this.width - 10);
        ph = 250;
        px = (this.width - pw) / 2;
        py = Math.max(2, (this.height - ph) / 2);
        cx = px + SIDEBAR_W + 12;
        cw = pw - SIDEBAR_W - 24;
        cardsTop = py + 54;

        catButtons.clear();
        for (int i = 0; i < JaseModules.CATEGORIES.length; i++) {
            final int index = i;
            Button b = Button.builder(Component.literal(JaseModules.CATEGORIES[i]), btn -> {
                selected = index;
                query = "";
                if (search != null) search.setValue("");
                layout();
            }).bounds(px + 6, py + 54 + i * 22, SIDEBAR_W - 12, 18).build();
            b.setAlpha(0f);
            this.addRenderableWidget(b);
            catButtons.add(b);
        }

        List<JaseModules.Module> all = JaseModules.ALL;
        toggles = new Button[all.size()];
        sliders = new RangeSlider[all.size()];
        for (int i = 0; i < all.size(); i++) {
            final JaseModules.Module m = all.get(i);
            Button t = Button.builder(Component.empty(), btn -> {
                m.set().accept(!m.get().getAsBoolean());
                JaseConfig.save();
            }).bounds(0, 0, 44, 24).build();
            t.setAlpha(0f);
            t.visible = false;
            this.addRenderableWidget(t);
            toggles[i] = t;

            if (m.slider() != null) {
                RangeSlider s = new RangeSlider(100, 20, m.slider());
                s.visible = false;
                this.addRenderableWidget(s);
                sliders[i] = s;
            }
        }

        search = new EditBox(this.font, cx, py + 10, cw, 18, Component.literal("Search"));
        search.setHint(Component.literal("Search modules..."));
        search.setValue(query);
        search.setResponder(text -> {
            query = text;
            layout();
        });
        this.addRenderableWidget(search);

        layout();
    }

    /** Decides which modules are on screen and moves their buttons into place. */
    private void layout() {
        for (int i = 0; i < toggles.length; i++) {
            toggles[i].visible = false;
            if (sliders[i] != null) sliders[i].visible = false;
        }

        shown.clear();
        String q = query.trim().toLowerCase(Locale.ROOT);
        List<JaseModules.Module> all = JaseModules.ALL;
        for (int i = 0; i < all.size(); i++) {
            JaseModules.Module m = all.get(i);
            boolean match = q.isEmpty()
                    ? m.category().equals(JaseModules.CATEGORIES[selected])
                    : m.name().toLowerCase(Locale.ROOT).contains(q);
            if (match && shown.size() < MAX_CARDS) shown.add(i);
        }

        for (int k = 0; k < shown.size(); k++) {
            int i = shown.get(k);
            int y = cardsTop + k * (CARD_H + CARD_GAP);

            Button t = toggles[i];
            t.setX(cx + cw - 8 - 44);
            t.setY(y + 4);
            t.visible = true;

            if (sliders[i] != null) {
                RangeSlider s = sliders[i];
                s.setX(cx + cw - 8 - 44 - 8 - 100);
                s.setY(y + (CARD_H - 20) / 2);
                s.visible = true;
            }
        }
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);

        // Panel and sidebar
        g.fill(px, py, px + pw, py + ph, BG);
        g.fill(px, py, px + SIDEBAR_W, py + ph, SIDEBAR);
        g.fill(px, py, px + pw, py + 1, ACCENT);
        g.drawString(this.font, "Jase Client", px + 10, py + 10, ACCENT, true);
        g.drawString(this.font, "MODULES", px + 10, py + 40, GRAY, false);
        g.drawString(this.font, "Esc to close", px + 10, py + ph - 14, GRAY, false);

        // Category buttons
        boolean searching = !query.trim().isEmpty();
        for (int i = 0; i < catButtons.size(); i++) {
            Button b = catButtons.get(i);
            boolean sel = i == selected && !searching;
            if (sel) {
                g.fill(b.getX(), b.getY(), b.getX() + b.getWidth(), b.getY() + b.getHeight(), 0xFF1F1A2E);
                g.fill(b.getX(), b.getY(), b.getX() + 2, b.getY() + b.getHeight(), ACCENT);
            } else if (b.isHovered()) {
                g.fill(b.getX(), b.getY(), b.getX() + b.getWidth(), b.getY() + b.getHeight(), 0xFF16121F);
            }
            g.drawString(this.font, JaseModules.CATEGORIES[i], b.getX() + 8, b.getY() + 5, sel ? WHITE : GRAY, false);
        }

        // Header
        String title = searching ? "Search results" : JaseModules.CATEGORIES[selected] + " Modules";
        g.drawString(this.font, title, cx, py + 36, WHITE, true);
        String count = shown.size() + (shown.size() == 1 ? " module" : " modules");
        g.drawString(this.font, count, cx + cw - this.font.width(count), py + 36, GRAY, false);

        if (shown.isEmpty()) {
            g.drawString(this.font, "No modules found", cx, cardsTop + 6, GRAY, false);
        }

        // Cards
        List<JaseModules.Module> all = JaseModules.ALL;
        for (int k = 0; k < shown.size(); k++) {
            int i = shown.get(k);
            JaseModules.Module m = all.get(i);
            int y = cardsTop + k * (CARD_H + CARD_GAP);

            g.fill(cx, y, cx + cw, y + CARD_H, toggles[i].isHovered() ? CARD_HOVER : CARD);

            int textMax = cw - 10 - 8 - 44 - 8 - (m.slider() != null ? 108 : 0);
            g.drawString(this.font, m.name(), cx + 10, y + 7, WHITE, true);
            g.drawString(this.font, this.font.plainSubstrByWidth(m.desc(), textMax), cx + 10, y + 19, GRAY, false);

            boolean on = m.get().getAsBoolean();
            int pillX = cx + cw - 44;
            int pillY = y + (CARD_H - 14) / 2;
            g.fill(pillX, pillY, pillX + 28, pillY + 14, on ? ACCENT : OFF);
            int knobX = on ? pillX + 28 - 12 : pillX + 2;
            g.fill(knobX, pillY + 2, knobX + 10, pillY + 12, WHITE);
        }
    }

    @Override
    public void removed() {
        JaseConfig.save();
    }

    /** Slider for a module setting (FOV, zoom). */
    private static final class RangeSlider extends AbstractSliderButton {
        private final JaseModules.Slider def;

        RangeSlider(int w, int h, JaseModules.Slider def) {
            super(0, 0, w, h, Component.empty(), norm(def));
            this.def = def;
            updateMessage();
        }

        private static double norm(JaseModules.Slider d) {
            return (d.get().get() - d.min()) / (d.max() - d.min());
        }

        @Override
        protected void updateMessage() {
            if (def == null) return;
            setMessage(Component.literal(def.label() + ": " + String.format(def.format(), def.get().get())));
        }

        @Override
        protected void applyValue() {
            def.set().accept((float) (def.min() + this.value * (def.max() - def.min())));
        }
    }
}
