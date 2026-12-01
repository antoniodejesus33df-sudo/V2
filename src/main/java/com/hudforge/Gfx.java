package com.hudforge;

import net.minecraft.client.gui.DrawContext;

/** Primitivas de dibujo baratas (solo rectángulos/scanlines, sin texturas ni asignaciones por frame). */
public final class Gfx {
    private Gfx() {}

    /** Paleta compartida (selector de color de ventanas y de elementos). */
    public static final int[] PALETTE = {
            0xFF5555, 0xFF8A3D, 0xFFD23F, 0x8CF04D, 0x2BD67B, 0x2EE6D6, 0x4FC3F7, 0x3A7BFF,
            0x7C5CFF, 0xB65CFF, 0xFF5CCB, 0xFF8FB8, 0xFFFFFF, 0xBFC7D5, 0x6B7280, 0x15151A
    };

    // ---------- color ----------
    public static int a(int rgb, float alpha) {
        int al = (int) (Math.max(0f, Math.min(1f, alpha)) * 255f);
        return (al << 24) | (rgb & 0xFFFFFF);
    }

    public static int lerp(int c1, int c2, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int r = (int) (((c1 >> 16) & 255) * (1 - t) + ((c2 >> 16) & 255) * t);
        int g = (int) (((c1 >> 8) & 255) * (1 - t) + ((c2 >> 8) & 255) * t);
        int b = (int) ((c1 & 255) * (1 - t) + (c2 & 255) * t);
        return (r << 16) | (g << 8) | b;
    }

    public static int lighten(int rgb, float t) { return lerp(rgb, 0xFFFFFF, t); }
    public static int darken(int rgb, float t) { return lerp(rgb, 0x000000, t); }

    /** Color arcoíris a partir de un tono 0..1 (se envuelve solo). */
    public static int hsv(float h) {
        h = h - (float) Math.floor(h);
        float x = h * 6f;
        int i = (int) x;
        float f = x - i;
        float q = 1f - f;
        float r, g, b;
        switch (i % 6) {
            case 0: r = 1; g = f; b = 0; break;
            case 1: r = q; g = 1; b = 0; break;
            case 2: r = 0; g = 1; b = f; break;
            case 3: r = 0; g = q; b = 1; break;
            case 4: r = f; g = 0; b = 1; break;
            default: r = 1; g = 0; b = q; break;
        }
        return ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
    }

    /** Negro o blanco según qué contraste mejor con el color de fondo. */
    public static int contrast(int rgb) {
        int r = (rgb >> 16) & 255, g = (rgb >> 8) & 255, b = rgb & 255;
        return (r * 299 + g * 587 + b * 114) / 1000 > 150 ? 0x101018 : 0xFFFFFF;
    }

    // ---------- rectángulos ----------
    public static void rect(DrawContext c, int x, int y, int w, int h, int col) {
        c.fill(x, y, x + w, y + h, col);
    }

    public static void frame(DrawContext c, int x, int y, int w, int h, int col) {
        c.fill(x, y, x + w, y + 1, col);
        c.fill(x, y + h - 1, x + w, y + h, col);
        c.fill(x, y + 1, x + 1, y + h - 1, col);
        c.fill(x + w - 1, y + 1, x + w, y + h - 1, col);
    }

    /** Rectángulo con esquinas recortadas (aspecto redondeado barato). */
    public static void round(DrawContext c, int x, int y, int w, int h, int col) {
        c.fill(x + 1, y, x + w - 1, y + h, col);
        c.fill(x, y + 1, x + 1, y + h - 1, col);
        c.fill(x + w - 1, y + 1, x + w, y + h - 1, col);
    }

    public static void roundFrame(DrawContext c, int x, int y, int w, int h, int col) {
        c.fill(x + 1, y, x + w - 1, y + 1, col);
        c.fill(x + 1, y + h - 1, x + w - 1, y + h, col);
        c.fill(x, y + 1, x + 1, y + h - 1, col);
        c.fill(x + w - 1, y + 1, x + w, y + h - 1, col);
    }

    public static void glow(DrawContext c, int x, int y, int w, int h, int rgb, float alpha) {
        for (int k = 3; k >= 1; k--) {
            frame(c, x - k, y - k, w + 2 * k, h + 2 * k, a(rgb, alpha * 0.12f * (4 - k)));
        }
        frame(c, x, y, w, h, a(rgb, alpha));
    }

    // ---------- rectángulos redondeados reales (por scanlines) ----------
    private static final int[][] INSET = new int[18][];

    /** inset[i] = píxeles recortados en la fila i (0 = borde) de una esquina de radio r. */
    private static int[] insets(int r) {
        int[] t = INSET[r];
        if (t == null) {
            t = new int[r];
            for (int i = 0; i < r; i++) {
                double dy = r - i - 0.5;
                t[i] = (int) Math.round(r - Math.sqrt(r * r - dy * dy));
            }
            INSET[r] = t;
        }
        return t;
    }

    private static int clampR(int r, int w, int h) {
        return Math.max(0, Math.min(Math.min(r, 17), Math.min(w, h) / 2));
    }

    // Bordes suavizados: cada esquina se calcula con cobertura parcial por fila (sin escalones duros).
    private static final float[][] EDGE_O = new float[18][];
    private static final float[][] EDGE_I = new float[18][];

    /** x del borde exterior del círculo de la esquina en cada fila (centro de fila). */
    private static float[] edgeO(int r) {
        float[] t = EDGE_O[r];
        if (t == null) {
            t = new float[r];
            for (int i = 0; i < r; i++) {
                double dy = r - i - 0.5;
                t[i] = (float) (r - Math.sqrt(Math.max(0.0, (double) r * r - dy * dy)));
            }
            EDGE_O[r] = t;
        }
        return t;
    }

    /** x del borde interior (anillo de 1 px); r = el radio de la esquina cuando la fila ya no toca el interior. */
    private static float[] edgeI(int r) {
        float[] t = EDGE_I[r];
        if (t == null) {
            t = new float[r];
            for (int i = 0; i < r; i++) {
                double dy = r - i - 0.5;
                double q = (double) (r - 1) * (r - 1) - dy * dy;
                t[i] = q > 0 ? (float) (r - Math.sqrt(q)) : (float) r;
            }
            EDGE_I[r] = t;
        }
        return t;
    }

    /** Multiplica el alfa de un color ARGB. */
    private static int mulA(int col, float f) {
        int al = (int) ((col >>> 24) * Math.max(0f, Math.min(1f, f)));
        return (al << 24) | (col & 0xFFFFFF);
    }

    private static void rowRound(DrawContext c, int x, int y, int w, float xo, int col) {
        int full = (int) Math.ceil(xo);
        float cov = full - xo;
        if (cov > 0.03f && full > 0) {
            int pc = mulA(col, cov);
            c.fill(x + full - 1, y, x + full, y + 1, pc);
            c.fill(x + w - full, y, x + w - full + 1, y + 1, pc);
        }
        if (w - 2 * full > 0) c.fill(x + full, y, x + w - full, y + 1, col);
    }

    public static void rrect(DrawContext c, int x, int y, int w, int h, int r, int col) {
        if (w <= 0 || h <= 0) return;
        r = clampR(r, w, h);
        if (r <= 0) { c.fill(x, y, x + w, y + h, col); return; }
        float[] eo = edgeO(r);
        for (int i = 0; i < r; i++) {
            rowRound(c, x, y + i, w, eo[i], col);
            rowRound(c, x, y + h - 1 - i, w, eo[i], col);
        }
        if (h > 2 * r) c.fill(x, y + r, x + w, y + h - r, col);
    }

    /** Solo las esquinas de arriba redondeadas (barra de título). */
    public static void rrectTop(DrawContext c, int x, int y, int w, int h, int r, int col) {
        if (w <= 0 || h <= 0) return;
        r = Math.max(0, Math.min(Math.min(r, 17), Math.min(w / 2, h)));
        if (r <= 0) { c.fill(x, y, x + w, y + h, col); return; }
        float[] eo = edgeO(r);
        for (int i = 0; i < r; i++) rowRound(c, x, y + i, w, eo[i], col);
        if (h > r) c.fill(x, y + r, x + w, y + h, col);
    }

    /** Degradado vertical con esquinas redondeadas. */
    public static void rrectGrad(DrawContext c, int x, int y, int w, int h, int r, int top, int bot) {
        if (w <= 0 || h <= 0) return;
        r = clampR(r, w, h);
        float[] eo = r > 0 ? edgeO(r) : null;
        int ta = top >>> 24, ba = bot >>> 24;
        for (int i = 0; i < h; i++) {
            float t = h <= 1 ? 0f : i / (float) (h - 1);
            int rgb = lerp(top & 0xFFFFFF, bot & 0xFFFFFF, t);
            int al = (int) (ta + (ba - ta) * t);
            int col = (al << 24) | rgb;
            if (eo != null && (i < r || h - 1 - i < r)) rowRound(c, x, y + i, w, i < r ? eo[i] : eo[h - 1 - i], col);
            else c.fill(x, y + i, x + w, y + i + 1, col);
        }
    }

    private static void ringPixels(DrawContext c, int x, int y, int w, int h, int r, float xo, float xi, int row, boolean bottom, int col) {
        int p0 = (int) Math.floor(xo), p1 = (int) Math.ceil(xi);
        int yy = bottom ? y + h - 1 - row : y + row;
        int runStart = -1;
        for (int p = p0; p <= p1; p++) {
            float cov = p < p1 ? Math.min(p + 1f, xi) - Math.max((float) p, xo) : 0f;
            boolean full = cov >= 0.97f;
            if (full) { if (runStart < 0) runStart = p; continue; }
            if (runStart >= 0) {
                c.fill(x + runStart, yy, x + p, yy + 1, col);
                c.fill(x + w - p, yy, x + w - runStart, yy + 1, col);
                runStart = -1;
            }
            if (cov > 0.03f) {
                int pc = mulA(col, cov);
                c.fill(x + p, yy, x + p + 1, yy + 1, pc);
                c.fill(x + w - p - 1, yy, x + w - p, yy + 1, pc);
            }
        }
    }

    /** Contorno de 1 px con esquinas redondeadas suavizadas. */
    public static void rrectFrame(DrawContext c, int x, int y, int w, int h, int r, int col) {
        if (w <= 1 || h <= 1) return;
        r = clampR(r, w, h);
        if (r <= 1) { frame(c, x, y, w, h, col); return; }
        float[] eo = edgeO(r), ei = edgeI(r);
        c.fill(x + r, y, x + w - r, y + 1, col);
        c.fill(x + r, y + h - 1, x + w - r, y + h, col);
        for (int i = 0; i < r; i++) {
            ringPixels(c, x, y, w, h, r, eo[i], ei[i], i, false, col);
            ringPixels(c, x, y, w, h, r, eo[i], ei[i], i, true, col);
        }
        if (h > 2 * r) {
            c.fill(x, y + r, x + 1, y + h - r, col);
            c.fill(x + w - 1, y + r, x + w, y + h - r, col);
        }
    }

    /** Círculo suavizado de radio r (diámetro 2r+1). */
    public static void aaCircle(DrawContext c, int cx, int cy, int r, int col) {
        rrect(c, cx - r, cy - r, 2 * r + 1, 2 * r + 1, r, col);
    }

    /** Resplandor suave alrededor de un rectángulo redondeado. */
    public static void glowR(DrawContext c, int x, int y, int w, int h, int r, int rgb, float alpha) {
        for (int k = 3; k >= 1; k--) {
            rrectFrame(c, x - k, y - k, w + 2 * k, h + 2 * k, r + k, a(rgb, alpha * 0.10f * (4 - k)));
        }
        rrectFrame(c, x, y, w, h, r, a(rgb, alpha));
    }

    /** Sombra suave bajo un rectángulo redondeado. */
    public static void shadow(DrawContext c, int x, int y, int w, int h, int r, float alpha) {
        rrect(c, x - 2, y, w + 4, h + 4, r + 2, a(0, alpha * 0.20f));
        rrect(c, x - 1, y + 1, w + 2, h + 3, r + 1, a(0, alpha * 0.25f));
        rrect(c, x, y + 2, w, h + 2, r, a(0, alpha * 0.30f));
    }

    // ---------- círculos y burbujas ----------
    public static void circle(DrawContext c, int cx, int cy, int r, int col) {
        double rr = (r + 0.5) * (r + 0.5);
        for (int dy = -r; dy <= r; dy++) {
            int half = (int) Math.sqrt(rr - dy * dy);
            c.fill(cx - half, cy + dy, cx + half + 1, cy + dy + 1, col);
        }
    }

    public static void ring(DrawContext c, int cx, int cy, int r, int t, int col) {
        double ro = (r + 0.5) * (r + 0.5);
        double ri = (r - t + 0.5);
        double ri2 = ri * ri;
        for (int dy = -r; dy <= r; dy++) {
            int ho = (int) Math.sqrt(ro - dy * dy);
            double q = ri2 - dy * dy;
            if (ri <= 0 || q <= 0) {
                c.fill(cx - ho, cy + dy, cx + ho + 1, cy + dy + 1, col);
            } else {
                int hi = (int) Math.ceil(Math.sqrt(q));
                if (hi > ho) hi = ho;
                c.fill(cx - ho, cy + dy, cx - hi + 1, cy + dy + 1, col);
                c.fill(cx + hi, cy + dy, cx + ho + 1, cy + dy + 1, col);
            }
        }
    }

    /** Burbuja: relleno translúcido, aro y brillo. */
    public static void bubble(DrawContext c, int cx, int cy, int r, int rgb, float alpha) {
        circle(c, cx, cy, r, a(rgb, alpha * 0.16f));
        ring(c, cx, cy, r, 1, a(rgb, alpha * 0.8f));
        if (r >= 4) {
            int hx = cx - (r * 3) / 5, hy = cy - r / 2;
            int white = a(0xFFFFFF, alpha * 0.85f);
            c.fill(hx, hy, hx + Math.max(2, r / 3), hy + 1, white);
            c.fill(hx, hy + 1, hx + 1, hy + 2, white);
        }
    }
}
