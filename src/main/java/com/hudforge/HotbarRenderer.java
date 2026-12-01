package com.hudforge;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;

/**
 * Hotbar custom. Solo usa rectángulos (sin texturas), sin asignaciones por frame
 * y sin recalcular nada que no cambie. Devuelve true si reemplazó a la vanilla.
 */
public final class HotbarRenderer {
    private HotbarRenderer() {}

    public static final String[] STYLES = Look.extend("Oscuro", "Minimal", "Redondeado", "Neón", "Cristal", "Separado");
    private static final String[] NUM = {"1", "2", "3", "4", "5", "6", "7", "8", "9"};

    public static boolean render(DrawContext c) {
        Cfg.Element e = Cfg.get().hotbar;
        if (!e.enabled) return false;
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (p == null) return false;

        PlayerInventory inv = p.getInventory();
        int sel = inv.selectedSlot;
        float o = e.opacity;
        int C = e.color, A = e.accent;
        TextRenderer tr = mc.textRenderer;

        HudElement.HOTBAR.begin(c, mc);
        drawFrame(c, e, sel);

        // Ítems
        for (int i = 0; i < 9; i++) {
            ItemStack s = inv.getStack(i);
            if (s.isEmpty()) {
                if (e.flagB) {
                    c.drawText(tr, NUM[i], i * 20 + 2 + (18 - tr.getWidth(NUM[i])) / 2, 7, Gfx.a(A, 0.35f * o), false);
                }
            } else {
                int x = i * 20 + 3;
                c.drawItem(s, x, 3);
                c.drawStackOverlay(tr, s, x, 3);
            }
        }

        // Mano secundaria
        if (e.flagA) {
            ItemStack off = p.getOffHandStack();
            if (!off.isEmpty()) {
                int ox = p.getMainArm() == Arm.RIGHT ? -29 : 189;
                Gfx.round(c, ox, 0, 22, 22, Gfx.a(C, 0.6f * o));
                c.drawItem(off, ox + 3, 3);
                c.drawStackOverlay(tr, off, ox + 3, 3);
            }
        }

        HudElement.HOTBAR.end(c);
        return true;
    }

    private static void cell(DrawContext c, Cfg.Element e, int x, int y, int w, int h, boolean sel) {
        float o = e.opacity;
        int C = e.color, A = e.accent;
        switch (e.style) {
            case 0:
                c.fill(x, y, x + w, y + h, Gfx.a(0x000000, 0.35f * o));
                if (sel) {
                    c.fill(x, y, x + w, y + h, Gfx.a(A, 0.25f * o));
                    Gfx.frame(c, x, y, w, h, Gfx.a(A, 0.95f * o));
                }
                break;
            case 1:
                c.fill(x, y, x + w, y + h, Gfx.a(C, 0.25f * o));
                if (sel) {
                    c.fill(x, y, x + w, y + h, Gfx.a(A, 0.3f * o));
                    c.fill(x, y + h, x + w, y + h + 2, Gfx.a(A, o));
                }
                break;
            case 2:
                Gfx.round(c, x, y, w, h, Gfx.a(0x000000, 0.3f * o));
                if (sel) {
                    Gfx.round(c, x, y, w, h, Gfx.a(A, 0.25f * o));
                    Gfx.roundFrame(c, x, y, w, h, Gfx.a(A, 0.95f * o));
                }
                break;
            case 3:
                Gfx.frame(c, x, y, w, h, Gfx.a(A, 0.2f * o));
                if (sel) {
                    c.fill(x, y, x + w, y + h, Gfx.a(A, 0.15f * o));
                    Gfx.glow(c, x, y, w, h, A, o);
                }
                break;
            case 4:
                c.fill(x, y, x + w, y + h, Gfx.a(0xFFFFFF, 0.08f * o));
                if (sel) {
                    c.fill(x, y, x + w, y + h, Gfx.a(A, 0.4f * o));
                    Gfx.frame(c, x, y, w, h, Gfx.a(A, 0.9f * o));
                }
                break;
            default: // 5 Separado
                if (sel) {
                    Gfx.round(c, x - 1, y - 1, w + 2, h + 2, Gfx.a(A, 0.4f * o));
                    Gfx.roundFrame(c, x - 1, y - 1, w + 2, h + 2, Gfx.a(A, 0.95f * o));
                } else {
                    Gfx.round(c, x, y, w, h, Gfx.a(C, 0.7f * o));
                }
                break;
        }
    }

    /** Fondo y celdas de la hotbar según el diseño (sin ítems). */
    private static void drawFrame(DrawContext c, Cfg.Element e, int sel) {
        float o = e.opacity;
        int C = e.color, A = e.accent;
        Look look = e.style >= 6 ? Look.ALL[e.style - 6] : null;

        // Fondo
        if (look != null) look.panel(c, 0, 0, 182, 22, C, A, o);
        else switch (e.style) {
            case 0:
                c.fill(0, 0, 182, 22, Gfx.a(C, 0.6f * o));
                Gfx.frame(c, 0, 0, 182, 22, Gfx.a(0x000000, 0.7f * o));
                break;
            case 2: Gfx.round(c, 0, 0, 182, 22, Gfx.a(C, 0.55f * o)); break;
            case 3:
                c.fill(0, 0, 182, 22, Gfx.a(C, 0.75f * o));
                Gfx.glow(c, 0, 0, 182, 22, A, 0.8f * o);
                break;
            case 4:
                c.fillGradient(0, 0, 182, 22, Gfx.a(0xFFFFFF, 0.22f * o), Gfx.a(0xFFFFFF, 0.07f * o));
                Gfx.frame(c, 0, 0, 182, 22, Gfx.a(0xFFFFFF, 0.35f * o));
                break;
            default: break; // 1 y 5: sin panel
        }

        // Celdas
        for (int i = 0; i < 9; i++) {
            if (look != null) look.cell(c, i * 20 + 2, 2, 18, 18, C, A, o, i == sel);
            else cell(c, e, i * 20 + 2, 2, 18, 18, i == sel);
        }

    }

    /** Vista previa para el menú: (0,0) = esquina del recuadro de 182x22. */
    public static void preview(DrawContext c, TextRenderer tr) {
        Cfg.Element e = Cfg.get().hotbar;
        int sel = 2;
        drawFrame(c, e, sel);
        int[] cols = {0xC0C0C0, 0x6FD3FF, 0xE8B04A, 0, 0x5CBF5C, 0, 0xD35B5B, 0, 0xA070D0};
        for (int i = 0; i < 9; i++) {
            if (cols[i] == 0) {
                if (e.flagB) c.drawText(tr, NUM[i], i * 20 + 2 + (18 - tr.getWidth(NUM[i])) / 2, 7, Gfx.a(e.accent, 0.35f * e.opacity), false);
                continue;
            }
            int x = i * 20 + 5;
            c.fill(x, 5, x + 12, 17, Gfx.a(0x000000, 0.5f));
            c.fill(x + 1, 6, x + 11, 16, 0xFF000000 | cols[i]);
            c.fill(x + 1, 6, x + 11, 7, 0x55FFFFFF);
        }
    }
}
