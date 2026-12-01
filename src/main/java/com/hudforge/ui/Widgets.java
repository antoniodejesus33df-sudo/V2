package com.hudforge.ui;

import com.hudforge.Cfg;
import com.hudforge.Gfx;
import com.hudforge.Previews;
import com.hudforge.Sounds;
import net.minecraft.client.gui.DrawContext;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** Controles de las ventanas: interruptor, deslizador, selector, cuadrícula de diseños, color, botón... */
public final class Widgets {
    private Widgets() {}

    // ------------------------------------------------------------------ título de sección
    public static final class Header extends Widget {
        private final String text;
        public Header(String text) { this.text = text; }
        @Override public int height() { return 12; }
        @Override public void draw(Ctx k) {
            k.text(text, x + 2, y + 2, k.s.accent);
            int tw = k.width(text);
            k.c.fill(x + tw + 6, y + 6, x + w - 2, y + 7, k.s.col(k.s.accent, 0.35f));
        }
    }

    public static final class Label extends Widget {
        private final String text;
        public Label(String text) { this.text = text; }
        @Override public int height() { return 11; }
        @Override public void draw(Ctx k) {
            k.text(k.trim(text, w - 4), x + 2, y + 1, k.s.t.sub);
        }
    }

    // ------------------------------------------------------------------ interruptor
    public static final class Toggle extends Widget {
        private final String label;
        private final BooleanSupplier get;
        private final Consumer<Boolean> set;
        private float anim = -1f;

        public Toggle(String label, BooleanSupplier get, Consumer<Boolean> set) {
            this.label = label; this.get = get; this.set = set;
        }

        @Override public int height() { return 14; }

        @Override public void draw(Ctx k) {
            boolean on = get.getAsBoolean();
            if (anim < 0f) anim = on ? 1f : 0f;
            anim += ((on ? 1f : 0f) - anim) * 0.35f;
            boolean hov = hover(k);
            if (hov) { k.hoverObj = this; Gfx.rrect(k.c, x, y, w, 13, Math.min(k.s.radius, 5), k.s.col(k.s.accent, 0.16f)); }
            k.text(k.trim(label, w - 32), x + 3, y + 3, k.s.t.text);
            int sx = x + w - 25, sy = y + 2;
            int track = Gfx.lerp(0x4A4F5C, k.s.accent, anim);
            Gfx.rrect(k.c, sx, sy, 21, 9, k.s.t.pixel ? 0 : 4, k.s.col(track, 0.95f));
            int kx = sx + 5 + (int) (anim * 11f), ky = sy + 4;
            if (k.s.t.pixel) Gfx.rect(k.c, kx - 3, ky - 3, 7, 7, k.s.col(0xFFFFFF, 1f));
            else {
                Gfx.aaCircle(k.c, kx, ky, 3, k.s.col(0xFFFFFF, 1f));
            }
        }

        @Override public boolean down(Ctx k, double mx, double my, int b) {
            boolean v = !get.getAsBoolean();
            set.accept(v);
            Sounds.click(v ? 1.25f : 0.8f);
            return true;
        }
    }

    // ------------------------------------------------------------------ deslizador
    public static final class Slider extends Widget {
        private final String label;
        private final double min, max, step;
        private final DoubleSupplier get;
        private final DoubleConsumer set;
        private final DoubleFunction<String> fmt;
        private final boolean compact;
        private boolean dragging;

        public Slider(String label, double min, double max, double step, DoubleSupplier get, DoubleConsumer set,
                      DoubleFunction<String> fmt, boolean compact) {
            this.label = label; this.min = min; this.max = max; this.step = step;
            this.get = get; this.set = set; this.fmt = fmt; this.compact = compact;
        }

        public Slider(String label, double min, double max, double step, DoubleSupplier get, DoubleConsumer set,
                      DoubleFunction<String> fmt) {
            this(label, min, max, step, get, set, fmt, false);
        }

        @Override public int height() { return compact ? 13 : 21; }

        @Override public void draw(Ctx k) {
            double v = Math.max(min, Math.min(max, get.getAsDouble()));
            float f = (float) ((v - min) / (max - min));
            boolean hov = hover(k) || dragging;
            if (hov) k.hoverObj = this;
            int tx, tw, ty;
            if (compact) {
                k.text(label, x + 3, y + 3, k.s.t.text);
                tx = x + 16; tw = w - 16 - 28; ty = y + 5;
                k.text(fmt.apply(v), x + w - 3 - k.width(fmt.apply(v)), y + 3, k.s.t.sub);
            } else {
                k.text(k.trim(label, w - 40), x + 3, y + 2, k.s.t.text);
                String vs = fmt.apply(v);
                k.text(vs, x + w - 3 - k.width(vs), y + 2, hov ? k.s.accent : k.s.t.sub);
                tx = x + 4; tw = w - 8; ty = y + 14;
            }
            int r = k.s.t.pixel ? 0 : 2;
            Gfx.rrect(k.c, tx, ty, tw, 4, r, k.s.col(0x000000, 0.45f));
            int fw = (int) (tw * f);
            if (fw > 0) Gfx.rrect(k.c, tx, ty, Math.max(2, fw), 4, r, k.s.col(k.s.accent, 0.95f));
            int kx = tx + fw, ky = ty + 2;
            if (k.s.t.pixel) {
                Gfx.rect(k.c, kx - 2, ky - 4, 5, 9, k.s.col(0xFFFFFF, 1f));
            } else {
                Gfx.aaCircle(k.c, kx, ky, 4, k.s.col(k.s.accent, 1f));
                Gfx.aaCircle(k.c, kx, ky, 3, k.s.col(hov ? 0xFFFFFF : Gfx.lighten(k.s.accent, 0.6f), 1f));
            }
        }

        private void apply(double mx) {
            int tx = compact ? x + 16 : x + 4;
            int tw = compact ? w - 16 - 28 : w - 8;
            double f = Math.max(0.0, Math.min(1.0, (mx - tx) / (double) tw));
            double v = min + f * (max - min);
            if (step > 0) v = Math.round(v / step) * step;
            set.accept(Math.max(min, Math.min(max, v)));
        }

        @Override public boolean down(Ctx k, double mx, double my, int b) {
            dragging = true;
            apply(mx);
            Sounds.click(1.1f);
            return true;
        }

        @Override public void drag(Ctx k, double mx, double my) { apply(mx); }

        @Override public void up() { dragging = false; }
    }

    // ------------------------------------------------------------------ selector: un clic = siguiente
    public static final class Choice extends Widget {
        private final String label;
        private final String[] names;
        private final IntSupplier get;
        private final IntConsumer set;
        private boolean quiet;

        public Choice(String label, String[] names, IntSupplier get, IntConsumer set) {
            this.label = label; this.names = names; this.get = get; this.set = set;
        }

        /** Sin sonido de click del menú (cuando la opción ya hace su propio sonido). */
        public Choice quiet() { quiet = true; return this; }

        @Override public int height() { return 17; }

        @Override public void draw(Ctx k) {
            boolean hov = hover(k);
            if (hov) { k.hoverObj = this; k.tip = "Clic: siguiente / clic derecho: anterior"; }
            k.s.pill(k.c, x, y, w, 16, hov, false);
            int cur = Math.max(0, Math.min(names.length - 1, get.getAsInt()));
            k.text(k.trim(label, w / 2 - 12), x + 5, y + 4, k.s.t.sub);
            String v = k.trim(names[cur], w / 2 - 6);
            k.text(">", x + w - 9, y + 4, hov ? k.s.accent : k.s.t.sub);
            k.text(v, x + w - 14 - k.width(v), y + 4, hov ? k.s.accent : k.s.t.text);
        }

        @Override public boolean down(Ctx k, double mx, double my, int b) {
            int cur = Math.max(0, Math.min(names.length - 1, get.getAsInt()));
            boolean back = b == 1;
            int n = (cur + (back ? names.length - 1 : 1)) % names.length;
            set.accept(n);
            if (!quiet) Sounds.click(back ? 0.9f : 1.1f);
            return true;
        }
    }

    // ------------------------------------------------------------------ vista previa del elemento del HUD
    public static final class Preview extends Widget {
        private final String key;
        public Preview(String key) { this.key = key; }
        @Override public int height() { return Previews.boxHeight(key) + 4; }
        @Override public void draw(Ctx k) {
            if (k.s.fade < 0.6f) return;
            Previews.draw(key, k.c, k.tr, x + 1, y + 2, w - 2, Previews.boxHeight(key));
        }
    }

    // ------------------------------------------------------------------ cuadrícula de diseños
    public static final class Grid extends Widget {
        private static final int CHIP = 14, GAP = 3;
        private final String label;
        private final String[] names;
        private final IntSupplier get;
        private final IntConsumer set;
        private final int numberOffset;
        private boolean quiet;

        /** Sin sonido de click al elegir (los sonidos de golpe ya se escuchan solos al elegirlos). */
        public Grid quiet() { quiet = true; return this; }

        /** @param numberOffset número que se muestra en el primer chip (1 para diseños, 0 para sonidos). */
        public Grid(String label, String[] names, int numberOffset, IntSupplier get, IntConsumer set) {
            this.label = label; this.names = names; this.numberOffset = numberOffset; this.get = get; this.set = set;
        }

        private int cols() { return Math.max(1, (w + GAP) / (CHIP + GAP)); }

        @Override public int height() {
            int cols = Math.max(1, (Math.max(w, 120) + GAP) / (CHIP + GAP));
            int rows = (names.length + cols - 1) / cols;
            return 13 + rows * (CHIP + GAP);
        }

        @Override public void draw(Ctx k) {
            int cur = Math.max(0, Math.min(names.length - 1, get.getAsInt()));
            k.text(k.trim(label, w / 2 - 4), x + 3, y + 2, k.s.t.text);
            String cn = k.trim(names[cur], w / 2 - 6);
            k.text(cn, x + w - 3 - k.width(cn), y + 2, k.s.accent);
            int cols = cols();
            for (int i = 0; i < names.length; i++) {
                int cx = x + (i % cols) * (CHIP + GAP) + 1;
                int cy = y + 13 + (i / cols) * (CHIP + GAP);
                boolean hov = k.over(cx, cy, CHIP, CHIP);
                boolean sel = i == cur;
                if (hov) { k.hoverObj = names[i] + "#" + System.identityHashCode(this); k.tip = names[i]; }
                if (k.s.t.pixel) {
                    k.s.pill(k.c, cx, cy, CHIP, CHIP, hov, sel);
                } else if (sel) {
                    Gfx.circle(k.c, cx + 7, cy + 7, 7, k.s.col(k.s.accent, 0.95f));
                    Gfx.ring(k.c, cx + 7, cy + 7, 7, 1, k.s.col(0xFFFFFF, 0.6f));
                } else {
                    Gfx.circle(k.c, cx + 7, cy + 7, 7, k.s.col(hov ? Gfx.lerp(k.s.t.title, k.s.accent, 0.4f) : k.s.t.title, 0.85f));
                    Gfx.ring(k.c, cx + 7, cy + 7, 7, 1, k.s.col(hov ? k.s.accent : k.s.t.outline, hov ? 0.9f : 0.4f));
                }
                String n = String.valueOf(i + numberOffset);
                k.c.drawText(k.tr, n, cx + 7 - k.width(n) / 2, cy + 3,
                        Gfx.a(sel ? k.s.selText() : k.s.t.text, k.s.fade), false);
            }
        }

        @Override public boolean down(Ctx k, double mx, double my, int b) {
            int cols = cols();
            for (int i = 0; i < names.length; i++) {
                int cx = x + (i % cols) * (CHIP + GAP) + 1;
                int cy = y + 13 + (i / cols) * (CHIP + GAP);
                if (mx >= cx && mx < cx + CHIP && my >= cy && my < cy + CHIP) {
                    set.accept(i);
                    if (!quiet) Sounds.click(1f + (i % 5) * 0.04f);
                    return true;
                }
            }
            return false;
        }
    }

    // ------------------------------------------------------------------ botón
    public static final class Btn extends Widget {
        private final String label;
        private final Runnable action;
        public Btn(String label, Runnable action) { this.label = label; this.action = action; }
        @Override public int height() { return 17; }
        @Override public void draw(Ctx k) {
            boolean hov = hover(k);
            if (hov) k.hoverObj = this;
            k.s.pill(k.c, x, y, w, 16, hov, false);
            k.textC(k.trim(label, w - 8), x + w / 2, y + 4, hov ? k.s.accent : k.s.t.text);
        }
        @Override public boolean down(Ctx k, double mx, double my, int b) {
            Sounds.click();
            action.run();
            return true;
        }
    }

    /** Opción de una ventana-categoría: píldora redonda con el nombre centrado; resaltada si su ventana está abierta. */
    public static final class Entry extends Widget {
        private final String label;
        private final BooleanSupplier open;
        private final Runnable action;
        public Entry(String label, BooleanSupplier open, Runnable action) {
            this.label = label; this.open = open; this.action = action;
        }
        @Override public int height() { return 19; }
        @Override public void draw(Ctx k) {
            boolean hov = hover(k);
            boolean on = open.getAsBoolean();
            if (hov) k.hoverObj = this;
            k.s.pill(k.c, x, y, w, 18, hov, on);
            int col = on ? k.s.selText() : (hov ? k.s.accent : k.s.t.text);
            k.textC(k.trim(label, w - 12), x + w / 2, y + 5, col);
        }
        @Override public boolean down(Ctx k, double mx, double my, int b) {
            action.run();
            return true;
        }
    }

    // ------------------------------------------------------------------ selector de color
    public static final class ColorPick extends Widget {
        private final String label;
        private final IntSupplier get;
        private final IntConsumer set;
        private boolean open;
        private final Slider[] ch = new Slider[3];
        private Slider active;

        public ColorPick(String label, IntSupplier get, IntConsumer set) {
            this.label = label; this.get = get; this.set = set;
            String[] n = {"R", "G", "B"};
            int[] shift = {16, 8, 0};
            for (int i = 0; i < 3; i++) {
                final int sh = shift[i];
                ch[i] = new Slider(n[i], 0, 255, 1, () -> (get.getAsInt() >> sh) & 0xFF,
                        v -> set.accept((get.getAsInt() & ~(0xFF << sh)) | (((int) Math.round(v)) << sh)),
                        v -> String.valueOf((int) Math.round(v)), true);
            }
        }

        @Override public int height() { return open ? 15 + 2 * 13 + 3 * 14 + 2 : 15; }

        @Override public void draw(Ctx k) {
            int cur = get.getAsInt() & 0xFFFFFF;
            boolean hov = k.over(x, y, w, 14);
            if (hov) k.hoverObj = this;
            k.s.pill(k.c, x, y, w, 14, hov, false);
            k.text(k.trim(label, w - 40), x + 4, y + 3, k.s.t.text);
            k.s.dot(k.c, x + w - 12, y + 7, 4, cur, hov);
            k.text(open ? "-" : "+", x + w - 28, y + 3, k.s.t.sub);
            if (!open) return;
            int sy = y + 17;
            for (int i = 0; i < Gfx.PALETTE.length; i++) {
                int cx = x + 9 + (i % 8) * 17, cy = sy + 5 + (i / 8) * 13;
                boolean sel = (Gfx.PALETTE[i] & 0xFFFFFF) == cur;
                boolean h = k.over(cx - 6, cy - 6, 13, 13);
                if (h) { k.hoverObj = "pal" + i + "#" + System.identityHashCode(this); }
                k.s.dot(k.c, cx, cy, 5, Gfx.PALETTE[i], h);
                if (sel) Gfx.rrectFrame(k.c, cx - 7, cy - 7, 15, 15, 7, k.s.col(0xFFFFFF, 1f));
            }
            int cy = sy + 2 * 13 + 1;
            for (int i = 0; i < 3; i++) {
                ch[i].x = x; ch[i].y = cy + i * 14; ch[i].w = w;
                ch[i].draw(k);
            }
        }

        @Override public boolean down(Ctx k, double mx, double my, int b) {
            if (my < y + 14) {
                open = !open;
                Sounds.click(open ? 1.2f : 0.85f);
                return true;
            }
            if (!open) return false;
            int sy = y + 17;
            for (int i = 0; i < Gfx.PALETTE.length; i++) {
                int cx = x + 9 + (i % 8) * 17, cy = sy + 5 + (i / 8) * 13;
                if (Math.abs(mx - cx) <= 6 && Math.abs(my - cy) <= 6) {
                    set.accept(Gfx.PALETTE[i] & 0xFFFFFF);
                    Sounds.click(1f + (i % 4) * 0.05f);
                    return true;
                }
            }
            for (Slider s : ch) {
                if (s.contains(mx, my)) { active = s; return s.down(k, mx, my, b); }
            }
            return false;
        }

        @Override public void drag(Ctx k, double mx, double my) { if (active != null) active.drag(k, mx, my); }

        @Override public void up() { if (active != null) active.up(); active = null; }
    }

    // ------------------------------------------------------------------ color / diseño propio de la ventana
    public static final class WinStyle extends Widget {
        private final Cfg.WinState st;
        private final Choice design;

        public WinStyle(Cfg.WinState st) {
            this.st = st;
            String[] t = Theme.names();
            String[] names = new String[t.length + 1];
            names[0] = "Global";
            System.arraycopy(t, 0, names, 1, t.length);
            this.design = new Choice("Diseño ventana", names, () -> st.theme + 1, v -> st.theme = v - 1);
        }

        @Override public int height() { return 15 + 14; }

        @Override public void draw(Ctx k) {
            design.x = x; design.y = y; design.w = w;
            design.draw(k);
            int sy = y + 15 + 6;
            // primer círculo = color del tema; luego la paleta
            for (int i = -1; i < Gfx.PALETTE.length; i++) {
                int cx = x + 5 + (i + 1) * 8, cy = sy;
                int col = i < 0 ? k.s.t.accent : Gfx.PALETTE[i];
                boolean h = k.over(cx - 4, cy - 4, 9, 9);
                if (h) { k.hoverObj = "ws" + i + "#" + System.identityHashCode(this); k.tip = i < 0 ? "Color del tema" : "Color de ventana"; }
                k.s.dot(k.c, cx, cy, 3, col, h);
                if (st.accent == i) Gfx.rrectFrame(k.c, cx - 5, cy - 5, 11, 11, 5, k.s.col(0xFFFFFF, 1f));
            }
        }

        @Override public boolean down(Ctx k, double mx, double my, int b) {
            if (design.contains(mx, my)) return design.down(k, mx, my, b);
            int sy = y + 15 + 6;
            for (int i = -1; i < Gfx.PALETTE.length; i++) {
                int cx = x + 5 + (i + 1) * 8;
                if (Math.abs(mx - cx) <= 4 && Math.abs(my - sy) <= 4) {
                    st.accent = i;
                    Sounds.click(1.1f);
                    return true;
                }
            }
            return false;
        }
    }
}
