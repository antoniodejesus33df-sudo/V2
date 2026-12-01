package com.hudforge.ui;

import com.hudforge.Gfx;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/** Contexto de dibujo/entrada que la pantalla del menú comparte con las ventanas y los controles. */
public final class Ctx {
    public DrawContext c;
    public TextRenderer tr;
    public Skin s;

    public boolean mouseHere;     // el mouse está sobre la ventana que se está dibujando (y es la de arriba)
    public double mx, my;
    public int vh;                // alto de la pantalla
    public int viewTop, viewBot;  // zona visible del contenido de la ventana actual (para el hover)

    public String tip;            // texto flotante del frame
    public Object hoverObj;       // lo que está bajo el mouse (para el sonido de hover)

    public void text(String t, int x, int y, int rgb) {
        if (s.fade < 0.05f) return; // vanilla dibuja opaco cualquier alfa < 4/255
        c.drawText(tr, t, x, y, Gfx.a(rgb, s.fade), s.t.shadow()); // Minecraft/Cristal: texto con sombra
    }

    public void textC(String t, int cx, int y, int rgb) {
        text(t, cx - tr.getWidth(t) / 2, y, rgb);
    }

    public int width(String t) { return tr.getWidth(t); }

    public String trim(String t, int maxW) {
        if (tr.getWidth(t) <= maxW) return t;
        String dots = "..";
        return tr.trimToWidth(t, Math.max(0, maxW - tr.getWidth(dots))) + dots;
    }

    public boolean over(int x, int y, int w, int h) {
        if (!mouseHere) return false;
        if (viewBot > viewTop && (my < viewTop || my >= viewBot)) return false;
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
