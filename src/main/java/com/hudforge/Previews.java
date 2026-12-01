package com.hudforge;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

/**
 * Recuadro de vista previa del menú: dibuja el elemento del HUD con la configuración actual
 * (diseño, colores, opacidad, tamaño...) para ver el cambio al instante, sin salir del menú.
 */
public final class Previews {
    private Previews() {}

    /** Alto del recuadro según el elemento. */
    public static int boxHeight(String key) {
        switch (key) {
            case "crosshair": return 46;
            case "hotbar": return 38;
            case "bars": return 40;
            case "effects": return 78;
            default: return 100; // inventory, quickbar
        }
    }

    public static void draw(String key, DrawContext c, TextRenderer tr, int x, int y, int w, int h) {
        // fondo: "mundo" de ejemplo (cielo y pasto) para que se vea cómo queda sobre el juego
        Gfx.rrectGrad(c, x, y, w, h, 4, 0xFF86B7E3, 0xFF5E9A45);
        c.fill(x + 2, y + h - h / 4, x + w - 2, y + h - 2, Gfx.a(0x7A5A35, 0.55f));
        Gfx.rrectFrame(c, x, y, w, h, 4, Gfx.a(0xFFFFFF, 0.35f));

        Cfg.Element e = Cfg.element(key);
        if (!e.enabled && !key.equals("bars")) {
            String t = "Desactivado";
            c.drawText(tr, t, x + (w - tr.getWidth(t)) / 2, y + h / 2 - 4, 0xFFFFFFFF, true);
            return;
        }

        int cw, ch;
        float maxScale = 1f;
        switch (key) {
            case "crosshair": cw = ch = CrosshairRenderer.previewSize(e); maxScale = 2.5f; break;
            case "hotbar": cw = 182; ch = 22; break;
            case "bars": cw = 182; ch = 30; break;
            case "effects": cw = EffectsRenderer.width(e, 3); ch = EffectsRenderer.height(e, 3); break;
            default: cw = 176; ch = 166; break;
        }
        float sc = Math.min(maxScale, Math.min((w - 10f) / cw, (h - 10f) / ch));
        if (sc <= 0f) return;

        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(x + (w - cw * sc) / 2f, y + (h - ch * sc) / 2f, 0f);
        m.scale(sc, sc, 1f);
        switch (key) {
            case "crosshair": CrosshairRenderer.preview(c); break;
            case "hotbar": HotbarRenderer.preview(c, tr); break;
            case "bars": BarsRenderer.preview(c, tr); break;
            case "effects": EffectsRenderer.preview(c, tr); break;
            default: InventoryStyles.preview(c); break;
        }
        m.pop();
    }
}
