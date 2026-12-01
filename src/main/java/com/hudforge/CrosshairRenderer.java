package com.hudforge;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class CrosshairRenderer {
    private CrosshairRenderer() {}

    public static final String[] STYLES = {"Cruz", "Punto", "Círculo", "Cuadrado", "T", "Diamante", "Cruz+Punto", "Esquinas",
            // 10 nuevos
            "X", "Punto + anillo", "Doble anillo", "Corchetes", "Cruz punteada", "Chevron", "Estrella", "Cuatro puntos",
            "Rombo + punto", "Triángulo"};

    // Caché de formas (círculo/diamante) para no recalcular por frame
    private static int cKind = -1, cR = -1, cN = 0;
    private static int[] cx = new int[1], cy = new int[1];

    private static void shape(int kind, int r) {
        if (kind == cKind && r == cR) return;
        cKind = kind; cR = r;
        int side = 2 * r + 1;
        if (cx.length < side * side) { cx = new int[side * side]; cy = new int[side * side]; }
        int n = 0;
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
                boolean on;
                if (kind == 0) on = Math.abs(Math.sqrt(dx * dx + dy * dy) - r) < 0.5;
                else on = Math.abs(dx) + Math.abs(dy) == r;
                if (on) { cx[n] = dx; cy[n] = dy; n++; }
            }
        }
        cN = n;
    }

    private static void r(DrawContext c, int pass, int x, int y, int w, int h, int col) {
        if (pass == 0) c.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xAA000000);
        else c.fill(x, y, x + w, y + h, col);
    }

    public static boolean render(DrawContext c) {
        Cfg.Element e = Cfg.get().crosshair;
        if (!e.enabled) return false;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return false;
        if (!mc.options.getPerspective().isFirstPerson()) return true;

        float prog = e.flagB ? mc.player.getAttackCooldownProgress(0f) : 1f;
        boolean cd = prog < 1f;
        int col = Gfx.a(cd ? e.accent : e.color, e.opacity);
        int g = e.gap + (cd ? Math.round((1f - prog) * 3f) : 0);

        HudElement.CROSSHAIR.begin(c, mc);
        int m = (HudElement.CROSSHAIR.w(mc)) / 2; // centro local
        drawShape(c, e, m, col, g);
        HudElement.CROSSHAIR.end(c);
        return true;
    }

    /** Dibuja la mira (con su contorno si está activo) centrada en m,m del origen actual. */
    private static void drawShape(DrawContext c, Cfg.Element e, int m, int col, int g) {
        int s = e.size, t = e.thickness;
        int hx = t / 2;
        for (int pass = e.flagA ? 0 : 1; pass < 2; pass++) {
            switch (e.style) {
                case 1: { int d = t + 1; r(c, pass, m - d / 2, m - d / 2, d, d, col); break; }
                case 2: {
                    int rad = Math.max(2, s / 2 + g);
                    shape(0, rad);
                    for (int i = 0; i < cN; i++) r(c, pass, m + cx[i], m + cy[i], 1, 1, col);
                    break;
                }
                case 3: {
                    int half = s / 2 + g + 1;
                    r(c, pass, m - half, m - half, 2 * half + 1, t, col);
                    r(c, pass, m - half, m + half - t + 1, 2 * half + 1, t, col);
                    r(c, pass, m - half, m - half + t, t, 2 * half + 1 - 2 * t, col);
                    r(c, pass, m + half - t + 1, m - half + t, t, 2 * half + 1 - 2 * t, col);
                    break;
                }
                case 4:
                    r(c, pass, m - hx - g - s, m - hx, s, t, col);
                    r(c, pass, m - hx + t + g, m - hx, s, t, col);
                    r(c, pass, m - hx, m - hx + t + g, t, s, col);
                    break;
                case 5: {
                    int rad = Math.max(2, s / 2 + g + 1);
                    shape(1, rad);
                    for (int i = 0; i < cN; i++) r(c, pass, m + cx[i], m + cy[i], 1, 1, col);
                    break;
                }
                case 7: {
                    int half = s / 2 + g + 2, a = Math.max(2, s / 2 + 1);
                    r(c, pass, m - half, m - half, a, t, col); r(c, pass, m - half, m - half, t, a, col);
                    r(c, pass, m + half - a + 1, m - half, a, t, col); r(c, pass, m + half - t + 1, m - half, t, a, col);
                    r(c, pass, m - half, m + half - t + 1, a, t, col); r(c, pass, m - half, m + half - a + 1, t, a, col);
                    r(c, pass, m + half - a + 1, m + half - t + 1, a, t, col); r(c, pass, m + half - t + 1, m + half - a + 1, t, a, col);
                    break;
                }
                case 8: { // X
                    for (int k = 0; k < s; k++) {
                        int d = g + 1 + k;
                        r(c, pass, m - d - hx, m - d - hx, t, t, col);
                        r(c, pass, m + d - hx, m - d - hx, t, t, col);
                        r(c, pass, m - d - hx, m + d - hx, t, t, col);
                        r(c, pass, m + d - hx, m + d - hx, t, t, col);
                    }
                    break;
                }
                case 9: { // Punto + anillo
                    shape(0, Math.max(2, s / 2 + g + 2));
                    for (int i = 0; i < cN; i++) r(c, pass, m + cx[i], m + cy[i], 1, 1, col);
                    int d = t + 1;
                    r(c, pass, m - d / 2, m - d / 2, d, d, col);
                    break;
                }
                case 10: { // Doble anillo
                    int rad = Math.max(2, s / 2 + g);
                    shape(0, rad);
                    for (int i = 0; i < cN; i++) r(c, pass, m + cx[i], m + cy[i], 1, 1, col);
                    shape(0, rad + 3);
                    for (int i = 0; i < cN; i++) r(c, pass, m + cx[i], m + cy[i], 1, 1, col);
                    break;
                }
                case 11: { // Corchetes [ ]
                    int half = s / 2 + g + 1, a = Math.max(2, s / 2);
                    r(c, pass, m - half, m - half, t, 2 * half + 1, col);
                    r(c, pass, m - half, m - half, a, t, col);
                    r(c, pass, m - half, m + half - t + 1, a, t, col);
                    r(c, pass, m + half - t + 1, m - half, t, 2 * half + 1, col);
                    r(c, pass, m + half - a + 1, m - half, a, t, col);
                    r(c, pass, m + half - a + 1, m + half - t + 1, a, t, col);
                    break;
                }
                case 12: { // Cruz punteada
                    for (int k = 0; k < s; k += 2) {
                        r(c, pass, m - hx - g - 1 - k, m - hx, 1, t, col);
                        r(c, pass, m - hx + t + g + k, m - hx, 1, t, col);
                        r(c, pass, m - hx, m - hx - g - 1 - k, t, 1, col);
                        r(c, pass, m - hx, m - hx + t + g + k, t, 1, col);
                    }
                    r(c, pass, m - hx, m - hx, t, t, col);
                    break;
                }
                case 13: { // Chevron (^ apuntando al centro)
                    for (int k = 0; k < s; k++) {
                        r(c, pass, m - k - hx, m + g + k, t, t, col);
                        r(c, pass, m + k - hx, m + g + k, t, t, col);
                    }
                    break;
                }
                case 14: { // Estrella: cruz + diagonales cortas
                    r(c, pass, m - hx - g - s, m - hx, s, t, col);
                    r(c, pass, m - hx + t + g, m - hx, s, t, col);
                    r(c, pass, m - hx, m - hx - g - s, t, s, col);
                    r(c, pass, m - hx, m - hx + t + g, t, s, col);
                    int dl = Math.max(1, s / 2);
                    for (int k = 0; k < dl; k++) {
                        int d = g + 2 + k;
                        r(c, pass, m - d - hx, m - d - hx, t, t, col);
                        r(c, pass, m + d - hx, m - d - hx, t, t, col);
                        r(c, pass, m - d - hx, m + d - hx, t, t, col);
                        r(c, pass, m + d - hx, m + d - hx, t, t, col);
                    }
                    break;
                }
                case 15: { // Cuatro puntos
                    int d = g + s / 2 + 2, q = t + 1;
                    r(c, pass, m - q / 2, m - d - q / 2, q, q, col);
                    r(c, pass, m - q / 2, m + d - q / 2, q, q, col);
                    r(c, pass, m - d - q / 2, m - q / 2, q, q, col);
                    r(c, pass, m + d - q / 2, m - q / 2, q, q, col);
                    break;
                }
                case 16: { // Rombo + punto
                    shape(1, Math.max(2, s / 2 + g + 1));
                    for (int i = 0; i < cN; i++) r(c, pass, m + cx[i], m + cy[i], 1, 1, col);
                    int d = t + 1;
                    r(c, pass, m - d / 2, m - d / 2, d, d, col);
                    break;
                }
                case 17: { // Triángulo
                    int hh = Math.max(3, s / 2 + g + 1);
                    for (int k = 0; k <= 2 * hh; k++) {
                        r(c, pass, m - k / 2 - hx, m - hh + k, t, 1, col);
                        r(c, pass, m + k / 2 - hx, m - hh + k, t, 1, col);
                    }
                    r(c, pass, m - hh, m + hh, 2 * hh + 1, t, col);
                    break;
                }
                default: // 0 Cruz y 6 Cruz+Punto
                    r(c, pass, m - hx - g - s, m - hx, s, t, col);
                    r(c, pass, m - hx + t + g, m - hx, s, t, col);
                    r(c, pass, m - hx, m - hx - g - s, t, s, col);
                    r(c, pass, m - hx, m - hx + t + g, t, s, col);
                    if (e.style == 6) r(c, pass, m - hx, m - hx, t, t, col);
                    break;
            }
        }
    }

    /** Vista previa para el menú: dibuja la mira con la configuración actual; (0,0) = esquina del recuadro. */
    public static void preview(DrawContext c) {
        Cfg.Element e = Cfg.get().crosshair;
        int m = previewSize(e) / 2;
        drawShape(c, e, m, Gfx.a(e.color, e.opacity), e.gap);
    }

    public static int previewSize(Cfg.Element e) { return 2 * (e.size + e.gap + 4) + 1; }
}
