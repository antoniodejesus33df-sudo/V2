package com.hudforge.ui;

import com.hudforge.Cfg;
import com.hudforge.Gfx;
import com.hudforge.Sounds;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

/** Ventana del menú: movible, minimizable, con scroll, y con su propio diseño y color. */
public final class Win {
    public static final int W = 158, TH = 17, PAD = 6;

    public static final int HIT_NONE = 0, HIT_CLOSE = 1, HIT_COLLAPSE = 2, HIT_COLOR = 3, HIT_TITLE = 4,
            HIT_SCROLL = 5, HIT_BODY = 6;

    public final String id;
    public final String title;
    public final List<Widget> widgets = new ArrayList<>();
    public final Cfg.WinState st;

    private int contentH, viewH, h;
    private float scroll;
    private float anim = 0f;
    private boolean draggingScroll;
    private Widget active;
    private boolean wasOpen;

    public Win(String id, String title) {
        this.id = id;
        this.title = title;
        this.st = Cfg.win(id);
    }

    public Win add(Widget w) { widgets.add(w); return this; }

    public int x() { return Math.round(st.x); }
    public int y() { return Math.round(st.y); }

    public int shownHeight() { return st.collapsed ? TH : Math.max(TH, Math.round(TH + (h - TH) * (anim < 1f ? ease(anim) : 1f))); }

    private static float ease(float t) {
        t = Math.max(0f, Math.min(1f, t));
        return 1f - (1f - t) * (1f - t) * (1f - t);
    }

    public boolean contains(double mx, double my) {
        return st.open && mx >= x() && mx < x() + W && my >= y() && my < y() + shownHeight();
    }

    // ------------------------------------------------------------------ layout
    public void layout(int vh) {
        int cw = W - 2 * PAD;
        int total = 4;
        for (Widget w : widgets) { w.w = cw; total += w.height() + 2; }
        contentH = total;
        int maxH = Math.max(TH + 30, vh - 14);
        h = Math.min(TH + contentH + 3, maxH);
        viewH = h - TH - 3;
        boolean scrollable = contentH > viewH;
        if (scrollable) {
            cw = W - 2 * PAD - 5;
            total = 4;
            for (Widget w : widgets) { w.w = cw; total += w.height() + 2; }
            contentH = total;
            h = Math.min(TH + contentH + 3, maxH);
            viewH = h - TH - 3;
        }
        scroll = Math.max(0f, Math.min(scroll, Math.max(0, contentH - viewH)));
    }

    public void resetAnim() { anim = 0f; }

    // ------------------------------------------------------------------ dibujo
    public void draw(Ctx k, boolean mouseHere, float dt, boolean animate) {
        if (!st.open) { wasOpen = false; return; }
        if (!wasOpen) { wasOpen = true; anim = animate ? 0f : 1f; }
        if (anim < 1f) anim = animate ? Math.min(1f, anim + dt / 0.22f) : 1f;
        float fade = ease(anim);
        if (fade < 0.08f) return;

        Skin s = Skin.of(Cfg.get().menu, st);
        s.fade = fade;
        k.s = s;
        k.mouseHere = mouseHere;
        DrawContext c = k.c;
        int x = x(), y = y();
        layout(k.vh);
        int dispH = shownHeight();

        s.open = !st.collapsed && dispH > TH + 1;
        s.panel(c, x, y, W, dispH);
        s.header(c, x, y, W, TH);

        // título
        int titleMax = W - 56;
        if (s.t.pixel) { Gfx.rect(c, x + 7, y + 6, 6, 6, s.col(0x000000, 1f)); Gfx.rect(c, x + 8, y + 7, 4, 4, s.col(s.accent, 1f)); }
        else if (s.t.glass) { Gfx.aaCircle(c, x + 11, y + 9, 3, s.col(s.accent, 0.95f)); Gfx.aaCircle(c, x + 10, y + 8, 1, s.col(0xFFFFFF, 0.55f)); }
        else Gfx.bubble(c, x + 11, y + 10, 4, s.accent, fade);
        k.text(k.trim(title, titleMax), x + 19, y + 6, s.t.text);

        // botones de la barra de título (burbujas)
        boolean hc = k.mouseHere && dist(k.mx, k.my, x + W - 9, y + 10) <= 5;
        boolean hm = k.mouseHere && dist(k.mx, k.my, x + W - 20, y + 10) <= 5;
        boolean hp = k.mouseHere && dist(k.mx, k.my, x + W - 31, y + 10) <= 5;
        s.dot(c, x + W - 9, y + 10, 4, 0xFF5F57, hc);
        s.dot(c, x + W - 20, y + 10, 4, 0xFFBD2E, hm);
        s.dot(c, x + W - 31, y + 10, 4, s.accent, hp);
        if (hc) { k.tip = "Cerrar"; k.hoverObj = id + "c"; }
        if (hm) { k.tip = st.collapsed ? "Expandir" : "Minimizar"; k.hoverObj = id + "m"; }
        if (hp) { k.tip = "Clic: color de la ventana / clic derecho: diseño"; k.hoverObj = id + "p"; }

        if (st.collapsed || dispH <= TH + 6) return;

        // contenido con scroll
        int top = y + TH, bot = y + dispH - 3;
        k.viewTop = top;
        k.viewBot = bot;
        c.enableScissor(x + 2, top, x + W - 2, bot);
        int cy = top + 2 - Math.round(scroll);
        for (Widget w : widgets) {
            int wh = w.height();
            w.x = x + PAD;
            w.y = cy;
            if (cy + wh > top && cy < bot) w.draw(k);
            cy += wh + 2;
        }
        c.disableScissor();

        // barra de scroll
        if (contentH > viewH) {
            int maxScroll = contentH - viewH;
            int hh = Math.max(12, viewH * viewH / contentH);
            int hy = top + 2 + (int) ((viewH - 4 - hh) * (scroll / maxScroll));
            Gfx.rrect(c, x + W - 7, top + 2, 4, viewH - 4, 2, s.col(0x000000, 0.35f));
            boolean hv = (k.mouseHere && k.mx >= x + W - 9 && k.mx < x + W - 1 && k.my >= top && k.my < bot) || draggingScroll;
            Gfx.rrect(c, x + W - 7, hy, 4, hh, 2, s.col(hv ? s.accent : s.t.sub, hv ? 0.95f : 0.6f));
        }
    }

    private static double dist(double ax, double ay, double bx, double by) {
        return Math.sqrt((ax - bx) * (ax - bx) + (ay - by) * (ay - by));
    }

    // ------------------------------------------------------------------ eventos
    public int hit(double mx, double my) {
        if (!contains(mx, my)) return HIT_NONE;
        int x = x(), y = y();
        if (my < y + TH) {
            if (dist(mx, my, x + W - 9, y + 10) <= 5) return HIT_CLOSE;
            if (dist(mx, my, x + W - 20, y + 10) <= 5) return HIT_COLLAPSE;
            if (dist(mx, my, x + W - 31, y + 10) <= 5) return HIT_COLOR;
            return HIT_TITLE;
        }
        if (!st.collapsed && contentH > viewH && mx >= x + W - 10) return HIT_SCROLL;
        return HIT_BODY;
    }

    public void cycleColor() {
        st.accent++;
        if (st.accent >= Gfx.PALETTE.length) st.accent = -1;
        Sounds.click(1.2f);
    }

    public void cycleDesign() {
        st.theme++;
        if (st.theme >= Theme.ALL.length) st.theme = -1;
        Sounds.click(0.9f);
    }

    public void toggleCollapse() {
        st.collapsed = !st.collapsed;
        Sounds.click(st.collapsed ? 0.8f : 1.2f);
    }

    public void startScroll(double my) {
        draggingScroll = true;
        dragScroll(my);
    }

    public void dragScroll(double my) {
        int top = y() + TH;
        int maxScroll = Math.max(0, contentH - viewH);
        int hh = Math.max(12, viewH * viewH / Math.max(1, contentH));
        double f = (my - top - hh / 2.0) / Math.max(1.0, viewH - 4 - hh);
        scroll = (float) (Math.max(0.0, Math.min(1.0, f)) * maxScroll);
    }

    public boolean bodyDown(Ctx k, double mx, double my, int button) {
        active = null;
        for (Widget w : widgets) {
            if (w.contains(mx, my) && my >= y() + TH) {
                if (w.down(k, mx, my, button)) { active = w; return true; }
                return true;
            }
        }
        return true;
    }

    public void bodyDrag(Ctx k, double mx, double my) {
        if (draggingScroll) { dragScroll(my); return; }
        if (active != null) active.drag(k, mx, my);
    }

    public void release() {
        draggingScroll = false;
        if (active != null) active.up();
        active = null;
    }

    public void scrollBy(double amount) {
        int maxScroll = Math.max(0, contentH - viewH);
        scroll = Math.max(0f, Math.min(maxScroll, scroll - (float) amount * 14f));
    }

    public boolean canScroll() { return !st.collapsed && contentH > viewH; }
}
