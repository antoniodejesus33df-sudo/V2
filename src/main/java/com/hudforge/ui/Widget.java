package com.hudforge.ui;

/** Elemento de una ventana del menú. Guarda dónde se dibujó para poder recibir clics. */
public abstract class Widget {
    public int x, y, w;

    public abstract int height();

    public abstract void draw(Ctx k);

    /** @return true si consumió el clic. */
    public boolean down(Ctx k, double mx, double my, int button) { return false; }

    public void drag(Ctx k, double mx, double my) {}

    public void up() {}

    public final boolean contains(double mx, double my) {
        return mx >= x && mx < x + w && my >= y && my < y + height();
    }

    protected final boolean hover(Ctx k) {
        return k.over(x, y, w, height());
    }
}
