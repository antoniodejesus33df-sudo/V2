package com.hudforge;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

/** Mueve/escala el grupo vida-hambre-armadura-aire de vanilla con una transformación de matriz. */
public final class StatusBars {
    private StatusBars() {}
    private static boolean pushed;

    public static void push(DrawContext c) {
        Cfg.Element e = Cfg.get().bars;
        if (e.dx == 0f && e.dy == 0f && e.scale == 1f) { pushed = false; return; }
        int W = c.getScaledWindowWidth(), H = c.getScaledWindowHeight();
        HudElement b = HudElement.BARS;
        float px = b.px(W), py = b.py(H);
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(px + e.dx, py + e.dy, 0f);
        m.scale(e.scale, e.scale, 1f);
        m.translate(-px, -py, 0f);
        pushed = true;
    }

    public static void pop(DrawContext c) {
        if (pushed) { c.getMatrices().pop(); pushed = false; }
    }
}
