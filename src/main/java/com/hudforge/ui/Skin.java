package com.hudforge.ui;

import com.hudforge.Cfg;
import com.hudforge.Gfx;
import net.minecraft.client.gui.DrawContext;

/** Aspecto resuelto de una ventana: tema (global o propio), acento, redondeo y opacidad. */
public final class Skin {
    public Theme t;
    public int accent;
    public int radius;
    public float fade = 1f;      // animación de aparición
    public boolean open = true;  // la ventana está desplegada (el título no redondea abajo)
    private float opacity, glow;

    /** @param st estado de la ventana (null = solo el tema global) */
    public static Skin of(Cfg.MenuCfg m, Cfg.WinState st) {
        Skin s = new Skin();
        int ti = (st != null && st.theme >= 0) ? st.theme : m.theme;
        s.t = Theme.ALL[Math.max(0, Math.min(Theme.ALL.length - 1, ti))];
        if (st != null && st.accent >= 0 && st.accent < Gfx.PALETTE.length) s.accent = Gfx.PALETTE[st.accent];
        else if (m.rainbow) s.accent = Gfx.hsv((System.currentTimeMillis() % 6000L) / 6000f);
        else if (m.customAccent) s.accent = m.accent & 0xFFFFFF;
        else s.accent = s.t.accent;
        s.radius = s.t.pixel ? 0 : Math.max(0, Math.min(14, s.t.radius + m.cornerBonus));
        s.opacity = m.opacity;
        s.glow = m.glow;
        return s;
    }

    /** Color con el alfa multiplicado por la animación de aparición. */
    public int col(int rgb, float alpha) { return Gfx.a(rgb, alpha * fade); }

    /** Texto de un elemento seleccionado (en cristal el relleno es translúcido: el texto sigue claro). */
    public int selText() { return t.glass ? t.text : Gfx.contrast(accent); }

    /** Color de texto legible sobre el acento. */
    public int ctr() { return Gfx.contrast(accent); }

    // ------------------------------------------------------------------ ventana
    public void panel(DrawContext c, int x, int y, int w, int h) {
        float o = opacity * fade;
        if (t.glass) {
            // cristal: tinte azul oscuro translúcido + brillo suave + borde claro fino
            Gfx.shadow(c, x, y, w, h, radius, 0.55f * fade);
            Gfx.rrectGrad(c, x, y, w, h, radius, Gfx.a(Gfx.lighten(t.bg, 0.10f), 0.78f * o), Gfx.a(t.bg, 0.64f * o));
            Gfx.rrectGrad(c, x + 1, y + 1, w - 2, Math.max(1, h / 2), Math.max(0, radius - 1), Gfx.a(0xFFFFFF, 0.10f * fade), Gfx.a(0xFFFFFF, 0.0f));
            Gfx.rrectFrame(c, x, y, w, h, radius, Gfx.a(0xFFFFFF, 0.30f * fade));
            if (glow > 0.01f) Gfx.rrectFrame(c, x - 1, y - 1, w + 2, h + 2, radius + 1, Gfx.a(accent, 0.22f * glow * fade));
            return;
        }
        if (t.mc) {
            // panel oscuro con bisel vanilla: borde negro, luz arriba/izquierda, sombra abajo/derecha
            c.fill(x + 2, y + 3, x + w + 2, y + h + 3, Gfx.a(0x000000, 0.35f * fade)); // sombra suave
            Gfx.rrectGrad(c, x, y, w, h, 0, Gfx.a(Gfx.lighten(t.bg, 0.06f), o), Gfx.a(Gfx.darken(t.bg, 0.12f), o));
            c.fill(x + 1, y + 1, x + w - 1, y + 2, Gfx.a(0x6E6E6E, 0.9f * fade));
            c.fill(x + 1, y + 1, x + 2, y + h - 1, Gfx.a(0x6E6E6E, 0.9f * fade));
            c.fill(x + 2, y + h - 2, x + w - 1, y + h - 1, Gfx.a(0x151515, 0.9f * fade));
            c.fill(x + w - 2, y + 2, x + w - 1, y + h - 1, Gfx.a(0x151515, 0.9f * fade));
            Gfx.frame(c, x, y, w, h, Gfx.a(0x000000, fade));
            return;
        }
        if (t.pixel) {
            Gfx.rect(c, x, y, w, h, Gfx.a(t.bg, o));
            c.fill(x, y, x + w - 1, y + 1, Gfx.a(0xFFFFFF, 0.55f * fade));
            c.fill(x, y, x + 1, y + h - 1, Gfx.a(0xFFFFFF, 0.55f * fade));
            c.fill(x + 1, y + h - 1, x + w, y + h, Gfx.a(0x000000, 0.7f * fade));
            c.fill(x + w - 1, y + 1, x + w, y + h, Gfx.a(0x000000, 0.7f * fade));
            return;
        }
        Gfx.shadow(c, x, y, w, h, radius, 0.8f * fade);
        Gfx.rrectGrad(c, x, y, w, h, radius, Gfx.a(Gfx.lighten(t.bg, 0.07f), o), Gfx.a(t.bg, o));
        if (glow > 0.01f) Gfx.glowR(c, x, y, w, h, radius, accent, glow * fade * 0.9f);
        else Gfx.rrectFrame(c, x, y, w, h, radius, Gfx.a(t.outline, 0.7f * fade));
    }

    public void header(DrawContext c, int x, int y, int w, int th) {
        int hc = Gfx.a(t.header, Math.min(1f, opacity + 0.1f) * fade);
        if (t.glass) {
            Gfx.rrectTop(c, x + 1, y + 1, w - 2, th - 1, Math.max(0, radius - 1), Gfx.a(0xFFFFFF, 0.09f * fade));
            c.fill(x + 1, y + th - 1, x + w - 1, y + th, Gfx.a(open ? accent : 0xFFFFFF, (open ? 0.40f : 0.12f) * fade));
            return;
        }
        if (t.mc) {
            Gfx.rrectGrad(c, x + 2, y + 2, w - 4, th - 3, 0, Gfx.a(0x4A4A4A, fade), Gfx.a(0x343434, fade));
            c.fill(x + 2, y + th - 1, x + w - 2, y + th, Gfx.a(0x000000, 0.8f * fade));
            if (open) c.fill(x + 2, y + th, x + w - 2, y + th + 1, Gfx.a(accent, 0.55f * fade));
            return;
        }
        if (t.pixel) {
            Gfx.rect(c, x + 1, y + 1, w - 2, th - 1, hc);
        } else {
            Gfx.rrect(c, x, y, w, th, radius, hc);
            if (open && radius > 0) c.fill(x, y + th / 2, x + w, y + th, hc); // abajo, recto
        }
        if (open) c.fill(x + 1, y + th - 1, x + w - 1, y + th, Gfx.a(accent, 0.45f * fade));
    }

    // ------------------------------------------------------------------ controles
    public void pill(DrawContext c, int x, int y, int w, int h, boolean hov, boolean sel) {
        int base = sel ? accent : t.title;
        float a = sel ? 0.9f : (hov ? 0.95f : 0.65f);
        if (t.glass) {
            int r = Math.min(radius, h / 2);
            if (sel) {
                Gfx.rrect(c, x, y, w, h, r, col(accent, 0.42f));
                Gfx.rrectFrame(c, x, y, w, h, r, col(accent, 0.95f));
            } else {
                Gfx.rrect(c, x, y, w, h, r, col(0xFFFFFF, hov ? 0.20f : 0.08f));
                Gfx.rrectFrame(c, x, y, w, h, r, col(hov ? accent : 0xFFFFFF, hov ? 0.85f : 0.22f));
            }
            c.fill(x + r, y + 1, x + w - r, y + 2, col(0xFFFFFF, sel ? 0.30f : 0.16f));   // brillo superior
            return;
        }
        if (t.mc) {
            // botón vanilla: relleno gris, luz arriba/izquierda, sombra abajo/derecha, contorno negro (blanco al pasar el mouse)
            int fill = sel ? Gfx.darken(accent, 0.15f) : (hov ? Gfx.lighten(t.title, 0.18f) : t.title);
            c.fill(x, y, x + w, y + h, col(hov ? 0xFFFFFF : 0x000000, 1f));
            c.fill(x + 1, y + 1, x + w - 1, y + h - 1, col(fill, 1f));
            c.fill(x + 1, y + 1, x + w - 1, y + 2, col(0xFFFFFF, sel ? 0.45f : 0.30f));
            c.fill(x + 1, y + 1, x + 2, y + h - 1, col(0xFFFFFF, sel ? 0.30f : 0.18f));
            c.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, col(0x000000, 0.40f));
            c.fill(x + w - 2, y + 2, x + w - 1, y + h - 1, col(0x000000, 0.30f));
            return;
        }
        if (t.pixel) {
            Gfx.rect(c, x, y, w, h, col(base, a));
            c.fill(x, y, x + w - 1, y + 1, col(0xFFFFFF, 0.35f));
            c.fill(x, y + h - 1, x + w, y + h, col(0x000000, 0.45f));
        } else {
            int r = Math.min(radius, h / 2);
            Gfx.rrect(c, x, y, w, h, r, col(base, a));
            if (hov || sel) Gfx.rrectFrame(c, x, y, w, h, r, col(accent, 0.8f));
            else Gfx.rrectFrame(c, x, y, w, h, r, col(t.outline, 0.35f));
        }
    }

    public void dot(DrawContext c, int cx, int cy, int r, int rgb, boolean hov) {
        if (t.glass) {
            Gfx.aaCircle(c, cx, cy, r, col(rgb, 0.95f));
            if (r >= 3) Gfx.aaCircle(c, cx - 1, cy - 1, Math.max(1, r / 2 - 1), col(0xFFFFFF, 0.35f));
            if (hov) Gfx.rrectFrame(c, cx - r - 1, cy - r - 1, 2 * r + 3, 2 * r + 3, r + 1, col(0xFFFFFF, 0.9f));
            return;
        }
        if (t.pixel) {
            Gfx.rect(c, cx - r, cy - r, 2 * r + 1, 2 * r + 1, col(rgb, 1f));
            if (hov) Gfx.frame(c, cx - r - 1, cy - r - 1, 2 * r + 3, 2 * r + 3, col(0xFFFFFF, 0.9f));
            return;
        }
        Gfx.circle(c, cx, cy, r, col(rgb, 1f));
        if (r >= 3) c.fill(cx - r / 2, cy - r / 2, cx - r / 2 + 2, cy - r / 2 + 1, col(0xFFFFFF, 0.7f));
        if (hov) Gfx.ring(c, cx, cy, r + 1, 1, col(0xFFFFFF, 0.9f));
    }
}
