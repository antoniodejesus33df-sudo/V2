package com.hudforge;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.screen.slot.Slot;

import java.util.List;

/** Dibuja el fondo del inventario de supervivencia y la barra rápida (slots 36-44). */
public final class InventoryStyles {
    private InventoryStyles() {}

    public static final String[] INV_STYLES = Look.extend("Oscuro", "Cristal", "Neón", "Minimal", "Claro", "Redondeado");
    public static final String[] QUICK_STYLES = Look.extend("Continua", "Neón", "Cristal", "Píldoras", "Subrayado", "Pixel");

    /** Posición de los slots (los de la pantalla real o los de la vista previa). */
    private interface Pos {
        int n();
        int x(int i);
        int y(int i);
    }

    private static final class ListPos implements Pos {
        List<Slot> list;
        public int n() { return list.size(); }
        public int x(int i) { return list.get(i).x; }
        public int y(int i) { return list.get(i).y; }
    }

    private static final ListPos LIST_POS = new ListPos();

    /** Distribución del inventario de supervivencia (para la vista previa). */
    private static final Pos VANILLA = new Pos() {
        public int n() { return 46; }
        public int x(int i) {
            if (i == 0) return 154;
            if (i <= 4) return 98 + 18 * ((i - 1) % 2);
            if (i <= 8) return 8;
            if (i <= 35) return 8 + 18 * ((i - 9) % 9);
            if (i <= 44) return 8 + 18 * (i - 36);
            return 77;
        }
        public int y(int i) {
            if (i == 0) return 28;
            if (i <= 4) return 18 + 18 * ((i - 1) / 2);
            if (i <= 8) return 8 + 18 * (i - 5);
            if (i <= 35) return 84 + 18 * ((i - 9) / 9);
            if (i <= 44) return 142;
            return 62;
        }
    };

    public static void draw(DrawContext c, int x, int y, int w, int h, List<Slot> slots) {
        LIST_POS.list = slots;
        drawPos(c, x, y, w, h, LIST_POS);
        LIST_POS.list = null;
    }

    /** Vista previa para el menú: inventario de 176x166 con (0,0) = esquina. */
    public static void preview(DrawContext c) {
        drawPos(c, 0, 0, 176, 166, VANILLA);
    }

    private static void drawPos(DrawContext c, int x, int y, int w, int h, Pos slots) {
        Cfg cfg = Cfg.get();
        Cfg.Element e = cfg.inventory, q = cfg.quickbar;
        float o = e.opacity;
        int C = e.color, A = e.accent;

        // Panel
        Look iLook = e.style >= 6 ? Look.ALL[e.style - 6] : null;
        if (iLook != null) iLook.panel(c, x, y, w, h, C, A, o);
        else switch (e.style) {
            case 1:
                c.fillGradient(x, y, x + w, y + h, Gfx.a(0xFFFFFF, 0.2f * o), Gfx.a(0xFFFFFF, 0.08f * o));
                Gfx.frame(c, x, y, w, h, Gfx.a(0xFFFFFF, 0.35f * o));
                break;
            case 2:
                c.fill(x, y, x + w, y + h, Gfx.a(C, 0.95f * o));
                Gfx.glow(c, x, y, w, h, A, 0.8f * o);
                break;
            case 3: c.fill(x, y, x + w, y + h, Gfx.a(C, 0.5f * o)); break;
            case 4:
                c.fill(x, y, x + w, y + h, Gfx.a(0xC6C6C6, o));
                Gfx.frame(c, x, y, w, h, Gfx.a(0x000000, 0.9f * o));
                c.fill(x + 1, y + 1, x + w - 1, y + 2, Gfx.a(0xFFFFFF, o));
                c.fill(x + 1, y + 1, x + 2, y + h - 1, Gfx.a(0xFFFFFF, o));
                break;
            case 5:
                Gfx.round(c, x, y, w, h, Gfx.a(C, 0.95f * o));
                Gfx.roundFrame(c, x, y, w, h, Gfx.a(A, 0.8f * o));
                Gfx.round(c, x + 3, y + 3, w - 6, h - 6, Gfx.a(0xFFFFFF, 0.05f * o));
                break;
            default:
                Gfx.round(c, x, y, w, h, Gfx.a(C, 0.92f * o));
                Gfx.roundFrame(c, x, y, w, h, Gfx.a(A, 0.5f * o));
                break;
        }

        // Marco del jugador y flecha de crafteo
        Gfx.round(c, x + 26, y + 8, 49, 70, Gfx.a(0x000000, 0.35f * o));
        Gfx.roundFrame(c, x + 26, y + 8, 49, 70, Gfx.a(A, 0.35f * o));
        int ar = Gfx.a(e.style == 4 ? 0x555555 : 0xFFFFFF, 0.7f * o);
        c.fill(x + 134, y + 31, x + 145, y + 33, ar);
        c.fill(x + 145, y + 29, x + 146, y + 35, ar);
        c.fill(x + 146, y + 30, x + 147, y + 34, ar);
        c.fill(x + 147, y + 31, x + 148, y + 33, ar);

        int n = slots.n();

        // Banda de la barra rápida
        if (n > 44) {
            int bx = x + slots.x(36) - 4, by = y + slots.y(36) - 4, bw = (slots.x(44) - slots.x(36)) + 26, bh = 26;
            float qo = q.opacity;
            int qC = q.color, qA = q.accent;
            Look qLook = q.style >= 6 ? Look.ALL[q.style - 6] : null;
            if (qLook != null) qLook.panel(c, bx, by, bw, bh, qC, qA, qo);
            else switch (q.style) {
                case 0:
                    c.fill(bx, by, bx + bw, by + bh, Gfx.a(qC, 0.9f * qo));
                    Gfx.frame(c, bx, by, bw, bh, Gfx.a(qA, 0.6f * qo));
                    break;
                case 1:
                    c.fill(bx, by, bx + bw, by + bh, Gfx.a(qC, 0.9f * qo));
                    Gfx.glow(c, bx, by, bw, bh, qA, 0.9f * qo);
                    break;
                case 2:
                    c.fillGradient(bx, by, bx + bw, by + bh, Gfx.a(0xFFFFFF, 0.2f * qo), Gfx.a(0xFFFFFF, 0.08f * qo));
                    Gfx.frame(c, bx, by, bw, bh, Gfx.a(0xFFFFFF, 0.35f * qo));
                    break;
                case 4:
                    c.fill(bx, by + bh - 2, bx + bw, by + bh - 1, Gfx.a(qA, qo));
                    break;
                case 5:
                    c.fill(bx, by, bx + bw, by + bh, Gfx.a(qC, qo));
                    break;
                default: break; // 3 Píldoras: sin banda
            }
        }

        // Celdas
        for (int i = 0; i < n; i++) {
            int cx = x + slots.x(i) - 1, cy = y + slots.y(i) - 1;
            if (i >= 36 && i <= 44) {
                if (q.style >= 6) Look.ALL[q.style - 6].cell(c, cx, cy, 18, 18, q.color, q.accent, q.opacity, false);
                else quickCell(c, q, cx, cy);
            } else {
                if (iLook != null) iLook.cell(c, cx, cy, 18, 18, C, A, o, false);
                else cell(c, e, cx, cy);
            }
        }
    }

    private static void cell(DrawContext c, Cfg.Element e, int x, int y) {
        float o = e.opacity;
        int A = e.accent;
        switch (e.style) {
            case 1:
                c.fill(x, y, x + 18, y + 18, Gfx.a(0xFFFFFF, 0.1f * o));
                Gfx.frame(c, x, y, 18, 18, Gfx.a(0xFFFFFF, 0.18f * o));
                break;
            case 2:
                c.fill(x, y, x + 18, y + 18, Gfx.a(0x000000, 0.3f * o));
                Gfx.frame(c, x, y, 18, 18, Gfx.a(A, 0.35f * o));
                break;
            case 3: Gfx.frame(c, x, y, 18, 18, Gfx.a(A, 0.25f * o)); break;
            case 4:
                c.fill(x, y, x + 18, y + 18, Gfx.a(0x373737, o));
                c.fill(x + 1, y + 1, x + 18, y + 18, Gfx.a(0xFFFFFF, o));
                c.fill(x + 1, y + 1, x + 17, y + 17, Gfx.a(0x8B8B8B, o));
                break;
            case 5:
                Gfx.round(c, x, y, 18, 18, Gfx.a(0x000000, 0.3f * o));
                Gfx.roundFrame(c, x, y, 18, 18, Gfx.a(A, 0.4f * o));
                break;
            default:
                c.fill(x, y, x + 18, y + 18, Gfx.a(0x000000, 0.35f * o));
                Gfx.frame(c, x, y, 18, 18, Gfx.a(0x000000, 0.5f * o));
                break;
        }
    }

    private static void quickCell(DrawContext c, Cfg.Element q, int x, int y) {
        float o = q.opacity;
        int C = q.color, A = q.accent;
        switch (q.style) {
            case 1: Gfx.frame(c, x, y, 18, 18, Gfx.a(A, 0.35f * o)); break;
            case 2: c.fill(x, y, x + 18, y + 18, Gfx.a(0xFFFFFF, 0.1f * o)); break;
            case 3:
                Gfx.round(c, x + 1, y + 1, 16, 16, Gfx.a(C, 0.9f * o));
                Gfx.roundFrame(c, x + 1, y + 1, 16, 16, Gfx.a(A, 0.7f * o));
                break;
            case 4: c.fill(x, y, x + 18, y + 18, Gfx.a(C, 0.4f * o)); break;
            case 5:
                Gfx.frame(c, x, y, 18, 18, Gfx.a(0x000000, o));
                Gfx.frame(c, x + 1, y + 1, 16, 16, Gfx.a(A, 0.6f * o));
                c.fill(x + 2, y + 2, x + 16, y + 16, Gfx.a(0x000000, 0.4f * o));
                break;
            default:
                c.fill(x, y, x + 18, y + 18, Gfx.a(0x000000, 0.35f * o));
                break;
        }
    }
}
