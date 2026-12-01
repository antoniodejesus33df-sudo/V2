package com.hudforge;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

/** Elementos del HUD que se pueden mover/escalar. Todos usan el mismo sistema de anclaje. */
public enum HudElement {
    HOTBAR("Hotbar", "hotbar", 0.5f, 1f),
    CROSSHAIR("Mira", "crosshair", 0.5f, 0.5f),
    EFFECTS("Efectos", "effects", 1f, 0f),
    BARS("Vida / hambre", "bars", 0.5f, 1f);

    public final String label;
    public final String key;
    public final float ax, ay; // punto del recuadro que queda fijo (0..1)

    HudElement(String label, String key, float ax, float ay) {
        this.label = label; this.key = key; this.ax = ax; this.ay = ay;
    }

    public Cfg.Element cfg() { return Cfg.element(key); }

    public int w(MinecraftClient mc) {
        Cfg.Element e = cfg();
        switch (this) {
            case HOTBAR: return 182;
            case CROSSHAIR: return 2 * (e.size + e.gap + 4) + 1;
            case EFFECTS: return EffectsRenderer.width(e, count(mc));
            default: return 182;
        }
    }

    public int h(MinecraftClient mc) {
        Cfg.Element e = cfg();
        switch (this) {
            case HOTBAR: return 22;
            case CROSSHAIR: return 2 * (e.size + e.gap + 4) + 1;
            case EFFECTS: return EffectsRenderer.height(e, count(mc));
            default: return 30;
        }
    }

    private static int count(MinecraftClient mc) {
        return mc.player == null ? 0 : mc.player.getStatusEffects().size();
    }

    public float px(int W) {
        switch (this) {
            case EFFECTS: return W - 2;
            default: return W / 2f;
        }
    }

    public float py(int H) {
        switch (this) {
            case HOTBAR: return H;
            case CROSSHAIR: return H / 2f;
            case EFFECTS: return 2;
            default: return H - 29;
        }
    }

    /** Deja la matriz con el origen en la esquina superior izquierda del recuadro. */
    public void begin(DrawContext c, MinecraftClient mc) {
        Cfg.Element e = cfg();
        int W = c.getScaledWindowWidth(), H = c.getScaledWindowHeight();
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(px(W) + e.dx, py(H) + e.dy, 0f);
        m.scale(e.scale, e.scale, 1f);
        m.translate(-ax * w(mc), -ay * h(mc), 0f);
    }

    public void end(DrawContext c) { c.getMatrices().pop(); }

    /** {x, y, ancho, alto} en coordenadas de pantalla. */
    public float[] bounds(MinecraftClient mc, int W, int H) {
        Cfg.Element e = cfg();
        float w = w(mc) * e.scale, h = h(mc) * e.scale;
        return new float[]{px(W) + e.dx - ax * w, py(H) + e.dy - ay * h, w, h};
    }
}
