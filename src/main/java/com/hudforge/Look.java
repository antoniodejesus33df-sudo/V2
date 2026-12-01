package com.hudforge;

import net.minecraft.client.gui.DrawContext;

/**
 * Los 10 diseños nuevos que se suman a los que ya existían en cada elemento
 * (hotbar, inventario, barra rápida, efectos). Un "look" = panel + celdas.
 */
public final class Look {
    public final String name;
    private final int fill;    // 0 sólido, 1 degradado, 2 cristal/hielo, 3 madera, 4 pergamino, 5 piedra
    private final int border;  // 0 línea, 1 doble, 2 resplandor, 3 arcoíris, 4 bisel, 5 marco oscuro, 6 ninguno
    private final int radius;
    private final int cell;    // 0 cuadro, 1 redondo, 2 burbuja, 3 subrayado, 4 bisel hundido, 5 sombra, 6 marco, 7 arcoíris
    private final float alpha;

    private Look(String name, int fill, int border, int radius, int cell, float alpha) {
        this.name = name; this.fill = fill; this.border = border;
        this.radius = radius; this.cell = cell; this.alpha = alpha;
    }

    public static final Look[] ALL = {
            new Look("Burbujas", 0, 0, 8, 2, 0.40f),
            new Look("Hielo", 2, 0, 3, 1, 1f),
            new Look("Madera", 3, 4, 0, 4, 1f),
            new Look("Pergamino", 4, 5, 2, 1, 1f),
            new Look("Piedra", 5, 4, 0, 4, 1f),
            new Look("Degradado", 1, 6, 4, 1, 0.80f),
            new Look("Pixel retro", 0, 4, 0, 4, 0.95f),
            new Look("Doble borde", 0, 1, 1, 6, 0.85f),
            new Look("Sombra", 0, 6, 3, 5, 0.60f),
            new Look("Arcoíris", 0, 3, 2, 7, 0.85f),
    };

    public static final int BASE_COUNT_NEW = ALL.length;

    /** Nombres originales + los 10 nuevos. */
    public static String[] extend(String... base) {
        String[] out = new String[base.length + ALL.length];
        System.arraycopy(base, 0, out, 0, base.length);
        for (int i = 0; i < ALL.length; i++) out[base.length + i] = ALL[i].name;
        return out;
    }

    private static int hue(long salt) {
        return Gfx.hsv(((System.currentTimeMillis() / 12L) + salt) % 3600L / 3600f);
    }

    private static int hash(int x, int y) {
        int h = x * 374761393 + y * 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        return h ^ (h >>> 16);
    }

    // ------------------------------------------------------------------ panel
    public void panel(DrawContext c, int x, int y, int w, int h, int C, int A, float o) {
        int r = radius;
        float fa = alpha * o;
        switch (fill) {
            case 1:
                Gfx.rrectGrad(c, x, y, w, h, r, Gfx.a(C, fa), Gfx.a(Gfx.lerp(C, A, 0.6f), fa));
                break;
            case 2:
                Gfx.rrectGrad(c, x, y, w, h, r, Gfx.a(0xE8F6FF, 0.34f * o), Gfx.a(0x8FCFFF, 0.16f * o));
                break;
            case 3: {
                int wd = Gfx.lerp(0x7A5230, C, 0.3f);
                Gfx.rrect(c, x, y, w, h, r, Gfx.a(wd, 0.96f * o));
                int dk = Gfx.a(Gfx.darken(wd, 0.3f), 0.55f * o);
                for (int yy = y + 3; yy < y + h - 1; yy += 4) c.fill(x + 1, yy, x + w - 1, yy + 1, dk);
                break;
            }
            case 4:
                Gfx.rrect(c, x, y, w, h, r, Gfx.a(Gfx.lerp(0xD8C595, C, 0.12f), 0.94f * o));
                break;
            case 5: {
                int st = Gfx.lerp(0x707070, C, 0.2f);
                Gfx.rrect(c, x, y, w, h, r, Gfx.a(st, 0.97f * o));
                int dk = Gfx.a(Gfx.darken(st, 0.25f), 0.7f * o);
                int lt = Gfx.a(Gfx.lighten(st, 0.18f), 0.7f * o);
                for (int gy = y + 2; gy < y + h - 2; gy += 6) {
                    for (int gx = x + 2; gx < x + w - 3; gx += 6) {
                        int hh = hash(gx, gy);
                        if ((hh & 3) == 0) c.fill(gx + (hh >>> 8 & 3), gy + (hh >>> 12 & 3), gx + 2 + (hh >>> 8 & 3), gy + 1 + (hh >>> 12 & 3), dk);
                        else if ((hh & 7) == 1) c.fill(gx + (hh >>> 8 & 3), gy + (hh >>> 12 & 3), gx + 1 + (hh >>> 8 & 3), gy + 1 + (hh >>> 12 & 3), lt);
                    }
                }
                break;
            }
            default:
                if (cell == 5) Gfx.shadow(c, x, y, w, h, r, 0.8f * o);
                Gfx.rrect(c, x, y, w, h, r, Gfx.a(C, fa));
                break;
        }
        switch (border) {
            case 0: Gfx.rrectFrame(c, x, y, w, h, r, Gfx.a(A, 0.8f * o)); break;
            case 1:
                Gfx.rrectFrame(c, x, y, w, h, r, Gfx.a(A, 0.95f * o));
                if (w > 8 && h > 8) Gfx.rrectFrame(c, x + 2, y + 2, w - 4, h - 4, Math.max(0, r - 2), Gfx.a(A, 0.4f * o));
                break;
            case 2: Gfx.glowR(c, x, y, w, h, r, A, 0.9f * o); break;
            case 3: {
                int seg = 4;
                for (int i = 0; i < w; i += seg) {
                    int col = Gfx.a(hue(i * 6L), 0.95f * o);
                    int sw = Math.min(seg, w - i);
                    c.fill(x + i, y, x + i + sw, y + 1, col);
                    c.fill(x + w - i - sw, y + h - 1, x + w - i, y + h, col);
                }
                for (int j = 1; j < h - 1; j += seg) {
                    int col = Gfx.a(hue(w * 6L + j * 6L), 0.95f * o);
                    int sh = Math.min(seg, h - 1 - j);
                    c.fill(x + w - 1, y + j, x + w, y + j + sh, col);
                    c.fill(x, y + h - j - sh, x + 1, y + h - j, col);
                }
                break;
            }
            case 4: {
                c.fill(x, y, x + w - 1, y + 1, Gfx.a(0xFFFFFF, 0.75f * o));
                c.fill(x, y, x + 1, y + h - 1, Gfx.a(0xFFFFFF, 0.75f * o));
                c.fill(x + 1, y + h - 1, x + w, y + h, Gfx.a(0x000000, 0.65f * o));
                c.fill(x + w - 1, y + 1, x + w, y + h, Gfx.a(0x000000, 0.65f * o));
                break;
            }
            case 5: Gfx.rrectFrame(c, x, y, w, h, r, Gfx.a(0x5A4520, 0.95f * o)); break;
            default: break;
        }
    }

    // ------------------------------------------------------------------ celda
    public void cell(DrawContext c, int x, int y, int w, int h, int C, int A, float o, boolean sel) {
        switch (cell) {
            case 0:
                c.fill(x, y, x + w, y + h, Gfx.a(0x000000, 0.35f * o));
                if (sel) { c.fill(x, y, x + w, y + h, Gfx.a(A, 0.25f * o)); Gfx.frame(c, x, y, w, h, Gfx.a(A, 0.95f * o)); }
                break;
            case 1:
                Gfx.rrect(c, x, y, w, h, 3, Gfx.a(0x000000, 0.28f * o));
                if (sel) { Gfx.rrect(c, x, y, w, h, 3, Gfx.a(A, 0.3f * o)); Gfx.rrectFrame(c, x, y, w, h, 3, Gfx.a(A, 0.95f * o)); }
                break;
            case 2: {
                int cx = x + w / 2, cy = y + h / 2, rad = Math.min(w, h) / 2;
                if (sel) {
                    Gfx.circle(c, cx, cy, rad, Gfx.a(A, 0.30f * o));
                    Gfx.ring(c, cx, cy, rad, 1, Gfx.a(A, 1f * o));
                    Gfx.ring(c, cx, cy, rad + 1, 1, Gfx.a(A, 0.35f * o));
                } else {
                    Gfx.bubble(c, cx, cy, rad, 0xFFFFFF, 0.55f * o);
                }
                break;
            }
            case 3:
                c.fill(x, y, x + w, y + h, Gfx.a(0xFFFFFF, 0.07f * o));
                if (sel) { c.fill(x, y, x + w, y + h, Gfx.a(A, 0.22f * o)); c.fill(x, y + h - 2, x + w, y + h, Gfx.a(A, o)); }
                break;
            case 4:
                c.fill(x, y, x + w, y + h, Gfx.a(0x373737, o));
                c.fill(x + 1, y + 1, x + w, y + h, Gfx.a(0xFFFFFF, 0.85f * o));
                c.fill(x + 1, y + 1, x + w - 1, y + h - 1, Gfx.a(Gfx.lerp(0x8B8B8B, C, 0.2f), o));
                if (sel) Gfx.frame(c, x, y, w, h, Gfx.a(A, o));
                break;
            case 5:
                if (sel) {
                    Gfx.rrect(c, x - 1, y - 2, w + 2, h + 2, 3, Gfx.a(A, 0.55f * o));
                } else {
                    Gfx.rrect(c, x + 1, y + 1, w, h, 3, Gfx.a(0x000000, 0.35f * o));
                    Gfx.rrect(c, x, y, w, h, 3, Gfx.a(Gfx.lighten(C, 0.1f), 0.55f * o));
                }
                break;
            case 6:
                Gfx.frame(c, x, y, w, h, Gfx.a(A, 0.3f * o));
                if (sel) { c.fill(x, y, x + w, y + h, Gfx.a(A, 0.16f * o)); Gfx.glow(c, x, y, w, h, A, o); }
                break;
            default: {
                c.fill(x, y, x + w, y + h, Gfx.a(0xFFFFFF, 0.07f * o));
                if (sel) {
                    int col = Gfx.a(hue(x * 9L), o);
                    c.fill(x, y + h - 2, x + w, y + h, col);
                    Gfx.frame(c, x, y, w, h, Gfx.a(col, 0.6f * o));
                }
                break;
            }
        }
    }
}
