package com.hudforge.screen;

import com.hudforge.Cfg;
import com.hudforge.Gfx;
import com.hudforge.Sounds;
import com.hudforge.ui.Bubbles;
import com.hudforge.ui.Ctx;
import com.hudforge.ui.Pages;
import com.hudforge.ui.Skin;
import com.hudforge.ui.Win;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Menú principal estilo burbujas: ventanas independientes (movibles, minimizables, con scroll,
 * cada una con su propio diseño y color) sobre un fondo de burbujas que se pueden reventar.
 * La posición, el estado y el diseño de cada ventana se guardan en config/hudforge.json.
 */
public class HudMenuScreen extends Screen implements Pages.Host {
    private final Screen parent;
    private final Map<String, Win> wins = new LinkedHashMap<>();
    private final List<Win> order = new ArrayList<>();   // el último está encima
    private final Ctx k = new Ctx();
    private final Bubbles bubbles = new Bubbles();

    private Win dragWin, bodyWin;
    private double grabX, grabY;
    private long lastTitleClick;
    private Win lastTitleWin;
    private long lastNanos = System.nanoTime();
    private Object lastHover;

    public HudMenuScreen(Screen parent) {
        super(Text.literal("HudForge"));
        this.parent = parent;
        boolean any = false;
        for (String id : Pages.IDS) {
            Win w = Pages.build(id, this);
            wins.put(id, w);
            order.add(w);
            if (w.st.open) any = true;
        }
        if (!any) for (String c : Pages.CATS) wins.get(c).st.open = true; // la primera vez se abren las categorías
    }

    // ------------------------------------------------------------------ colocación
    private static float clampF(float v, float lo, float hi) { return Math.max(lo, Math.min(hi, v)); }

    private void place(Win w) {
        if (w.st.x < 0f || w.st.y < 0f || Float.isNaN(w.st.x) || Float.isNaN(w.st.y)) {
            if (Pages.isCat(w.id)) {
                // categorías: en fila arriba, como un menú de columnas
                int idx = 0;
                for (int i = 0; i < Pages.CATS.length; i++) if (Pages.CATS[i].equals(w.id)) idx = i;
                w.st.x = 8 + idx * (Win.W + 8);
                w.st.y = 8;
            } else {
                // ajustes: a la derecha de las categorías, en cascada
                int n = 0;
                for (Win o : order) if (o != w && o.st.open && !Pages.isCat(o.id)) n++;
                w.st.x = 8 + Pages.CATS.length * (Win.W + 8) + n * 20;
                w.st.y = 8 + n * 16;
            }
        }
        w.st.x = clampF(w.st.x, 0f, Math.max(0, width - Win.W));
        w.st.y = clampF(w.st.y, 0f, Math.max(0, height - Win.TH));
    }

    private void placeAll() { for (Win w : order) place(w); }

    private void raise(Win w) {
        if (order.get(order.size() - 1) != w) { order.remove(w); order.add(w); }
    }

    @Override
    protected void init() {
        bubbles.resize(width, height);
        placeAll();
    }

    // ------------------------------------------------------------------ Pages.Host
    @Override
    public void openWin(String id) {
        Win w = wins.get(id);
        if (w == null) return;
        if (w.st.open && order.get(order.size() - 1) == w) {
            w.st.open = false;
            Sounds.close();
        } else {
            if (!w.st.open) { w.st.open = true; w.resetAnim(); place(w); Sounds.open(); }
            raise(w);
        }
    }

    @Override
    public boolean isOpen(String id) {
        Win w = wins.get(id);
        return w != null && w.st.open;
    }

    @Override
    public void editHud() { client.setScreen(new EditHudScreen(this)); }

    @Override
    public void closeMenu() { close(); }

    @Override
    public void resetWindows() {
        for (Win w : order) {
            w.st.x = -1f; w.st.y = -1f;
            w.st.collapsed = false;
            w.st.theme = -1; w.st.accent = -1;
            w.st.open = Pages.isCat(w.id);
            w.resetAnim();
        }
        placeAll();
        Sounds.open();
    }

    // ------------------------------------------------------------------ dibujo
    @Override
    public void renderBackground(DrawContext c, int mx, int my, float delta) { /* sin desenfoque: se ve el HUD */ }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        long now = System.nanoTime();
        float dt = Math.min(0.05f, (now - lastNanos) / 1.0e9f);
        lastNanos = now;
        Cfg.MenuCfg m = Cfg.get().menu;

        Skin base = Skin.of(m, null);
        if (m.dim > 0.01f) c.fill(0, 0, width, height, Gfx.a(0x000000, m.dim));
        bubbles.update(dt, m);
        bubbles.draw(c, base, m);

        k.c = c; k.tr = textRenderer;
        k.mx = mx; k.my = my; k.vh = height;
        k.tip = null; k.hoverObj = null;
        k.viewTop = 0; k.viewBot = 0;

        Win top = dragWin;
        if (top == null) {
            for (int i = order.size() - 1; i >= 0; i--) {
                if (order.get(i).contains(mx, my)) { top = order.get(i); break; }
            }
        }
        for (Win w : order) w.draw(k, w == top, dt, m.anim);

        if (k.hoverObj != null && !k.hoverObj.equals(lastHover)) Sounds.hover();
        lastHover = k.hoverObj;

        if (k.tip != null) tooltip(c, k.tip, mx, my);
    }

    private void tooltip(DrawContext c, String tip, int mx, int my) {
        int tw = textRenderer.getWidth(tip);
        int tx = Math.max(2, Math.min(mx + 10, width - tw - 8));
        int ty = my - 18 < 2 ? my + 14 : my - 18;
        Gfx.rrect(c, tx - 3, ty - 3, tw + 6, 13, 3, 0xEE101018);
        Gfx.rrectFrame(c, tx - 3, ty - 3, tw + 6, 13, 3, Gfx.a(0xFFFFFF, 0.25f));
        c.drawText(textRenderer, tip, tx, ty, 0xFFFFFFFF, false);
    }

    // ------------------------------------------------------------------ entrada
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        k.mx = mx; k.my = my;
        for (int i = order.size() - 1; i >= 0; i--) {
            Win w = order.get(i);
            if (!w.contains(mx, my)) continue;
            raise(w);
            switch (w.hit(mx, my)) {
                case Win.HIT_CLOSE:
                    w.st.open = false;
                    Sounds.close();
                    break;
                case Win.HIT_COLLAPSE:
                    w.toggleCollapse();
                    break;
                case Win.HIT_COLOR:
                    if (button == 1) w.cycleDesign(); else w.cycleColor();
                    break;
                case Win.HIT_TITLE: {
                    long now = System.currentTimeMillis();
                    if (lastTitleWin == w && now - lastTitleClick < 320L) {   // doble clic = minimizar
                        w.toggleCollapse();
                        lastTitleWin = null;
                    } else {
                        lastTitleWin = w;
                        lastTitleClick = now;
                        dragWin = w;
                        grabX = mx - w.x();
                        grabY = my - w.y();
                    }
                    break;
                }
                case Win.HIT_SCROLL:
                    bodyWin = w;
                    w.startScroll(my);
                    break;
                default:
                    bodyWin = w;
                    w.bodyDown(k, mx, my, button);
                    break;
            }
            return true;
        }
        if (bubbles.click(mx, my, Cfg.get().menu)) return true;
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dX, double dY) {
        k.mx = mx; k.my = my;
        if (dragWin != null) {
            dragWin.st.x = clampF((float) (mx - grabX), 0f, Math.max(0, width - Win.W));
            dragWin.st.y = clampF((float) (my - grabY), 0f, Math.max(0, height - Win.TH));
            return true;
        }
        if (bodyWin != null) {
            bodyWin.bodyDrag(k, mx, my);
            return true;
        }
        return super.mouseDragged(mx, my, button, dX, dY);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        boolean used = dragWin != null || bodyWin != null;
        dragWin = null;
        if (bodyWin != null) { bodyWin.release(); bodyWin = null; }
        if (used) Cfg.save();   // guardar al soltar: posiciones, sliders, diseños...
        return used || super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        for (int i = order.size() - 1; i >= 0; i--) {
            Win w = order.get(i);
            if (w.contains(mx, my)) {
                if (w.canScroll()) w.scrollBy(v);
                return true;
            }
        }
        return super.mouseScrolled(mx, my, h, v);
    }

    @Override
    public void removed() { Cfg.save(); }

    @Override
    public void close() {
        Cfg.save();
        client.setScreen(parent);
    }
}
