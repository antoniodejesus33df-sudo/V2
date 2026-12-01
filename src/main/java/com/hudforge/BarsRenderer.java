package com.hudforge;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;

/**
 * Vida / hambre / armadura / aire con diseños propios.
 * Diseño 0 = vanilla (se sigue moviendo con StatusBars); 1..10 = diseños nuevos.
 */
public final class BarsRenderer {
    private BarsRenderer() {}

    public static final String[] STYLES = {
            "Vanilla", "Barras", "Píldoras", "Neón", "Cristal", "Segmentadas",
            "Burbujas", "Degradado", "Pixel", "Fina", "Solo texto"};

    private static final String[] NUM = new String[201];
    static {
        for (int i = 0; i < NUM.length; i++) NUM[i] = String.valueOf(i);
    }

    private static String num(int v) { return NUM[Math.max(0, Math.min(200, v))]; }

    private static final int HP = 0xE23B4B, HUNGER = 0xD9902F, ARMOR = 0xB9C7DA, AIR = 0x4FC3F7, ABS = 0xFFD34D;

    /** true = dibujó las barras y hay que cancelar el dibujo vanilla. */
    public static boolean render(DrawContext c) {
        Cfg.Element e = Cfg.get().bars;
        if (e.style <= 0) return false;
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (p == null) return false;

        TextRenderer tr = mc.textRenderer;
        float o = e.opacity;
        float hp = p.getHealth(), max = Math.max(1f, p.getMaxHealth());
        int abs = (int) Math.ceil(p.getAbsorptionAmount());
        int food = p.getHungerManager().getFoodLevel();
        int armor = p.getArmor();
        int airNow = p.getAir(), airMax = Math.max(1, p.getMaxAir());
        boolean showAir = e.flagB && (p.isSubmergedInWater() || airNow < airMax);
        boolean showArmor = e.flagB && armor > 0;
        boolean riding = p.getVehicle() instanceof LivingEntity;
        boolean blink = ((System.currentTimeMillis() / 250L) & 1L) == 0L;

        int hpCol = (hp <= 4f && blink) ? 0xFF8A8A : HP;
        int track = e.color, acc = e.accent;

        HudElement.BARS.begin(c, mc);
        drawBars(c, tr, e, hp, max, abs, food, armor, airNow, airMax, showAir, showArmor, riding, hpCol);
        HudElement.BARS.end(c);
        return true;
    }

    private static void drawBars(DrawContext c, TextRenderer tr, Cfg.Element e, float hp, float max, int abs, int food,
                                 int armor, int airNow, int airMax, boolean showAir, boolean showArmor,
                                 boolean riding, int hpCol) {
        float o = e.opacity;
        int track = e.color, acc = e.accent;
        int s = e.style;
        boolean text = e.flagA;

        if (s == 10) { // Solo texto
            String left = "HP " + num((int) Math.ceil(hp)) + (abs > 0 ? " +" + num(abs) : "");
            c.drawText(tr, left, 0, 20, Gfx.a(hpCol, o), true);
            if (!riding) {
                String right = "Hambre " + num(food);
                c.drawText(tr, right, 182 - tr.getWidth(right), 20, Gfx.a(HUNGER, o), true);
            }
            if (showArmor) c.drawText(tr, "Armadura " + num(armor), 0, 10, Gfx.a(ARMOR, o), true);
            if (showAir) {
                String a = "Aire " + num(Math.max(0, airNow) * 100 / airMax) + "%";
                c.drawText(tr, a, 182 - tr.getWidth(a), 10, Gfx.a(AIR, o), true);
            }
            return;
        }

        int bh = s == 9 ? 4 : 9;
        int by = 28 - bh;       // la barra principal queda pegada abajo, sobre la hotbar
        bar(c, s, 0, by, 88, bh, hp / max, hpCol, track, acc, o);
        if (abs > 0) {
            // absorción: línea dorada sobre la barra de vida
            c.fill(0, by - 2, (int) (88 * Math.min(1f, abs / max)), by - 1, Gfx.a(ABS, o));
        }
        if (!riding) bar(c, s, 94, by, 88, bh, food / 20f, HUNGER, track, acc, o);
        if (showArmor) bar(c, s, 0, by - 8, 88, 5, Math.min(1f, armor / 20f), ARMOR, track, acc, o);
        if (showAir) bar(c, s, 94, by - 8, 88, 5, Math.max(0f, Math.min(1f, airNow / (float) airMax)), AIR, track, acc, o);

        if (text && s != 6 && s != 5 && s != 9) {
            String hs = num((int) Math.ceil(hp)) + (abs > 0 ? "+" + num(abs) : "");
            int tcol = Gfx.a(abs > 0 ? ABS : acc, o);
            c.drawText(tr, hs, 44 - tr.getWidth(hs) / 2, by + (bh - 8) / 2 + 1, tcol, true);
            if (!riding) {
                String fs = num(food);
                c.drawText(tr, fs, 138 - tr.getWidth(fs) / 2, by + (bh - 8) / 2 + 1, Gfx.a(acc, o), true);
            }
        }
    }

    /** Vista previa para el menú: (0,0) = esquina del recuadro de 182x30. */
    public static void preview(DrawContext c, TextRenderer tr) {
        Cfg.Element e = Cfg.get().bars;
        if (e.style <= 0) { // vanilla: corazones y comida simplificados
            float o = e.opacity;
            for (int i = 0; i < 10; i++) {
                int hx = i * 8, fx = 182 - 9 - i * 8;
                c.fill(hx, 17, hx + 8, 26, Gfx.a(0x000000, 0.9f * o));
                c.fill(hx + 1, 18, hx + 7, 25, Gfx.a(i < 8 ? HP : 0x3A1A1A, o));
                c.fill(fx, 17, fx + 8, 26, Gfx.a(0x000000, 0.9f * o));
                c.fill(fx + 1, 18, fx + 7, 25, Gfx.a(i < 7 ? HUNGER : 0x3A2A10, o));
            }
            return;
        }
        drawBars(c, tr, e, 16f, 20f, 0, 14, 12, 300, 300, false, e.flagB, false, HP);
    }

    private static void bar(DrawContext c, int style, int x, int y, int w, int h, float f, int fill, int track, int acc, float o) {
        f = Math.max(0f, Math.min(1f, f));
        int fw = (int) (w * f);
        switch (style) {
            case 2: { // Píldoras
                Gfx.rrect(c, x, y, w, h, h / 2, Gfx.a(track, 0.65f * o));
                if (fw > 0) Gfx.rrect(c, x, y, Math.max(h, fw), h, h / 2, Gfx.a(fill, o));
                Gfx.rrectFrame(c, x, y, w, h, h / 2, Gfx.a(0x000000, 0.5f * o));
                break;
            }
            case 3: { // Neón
                Gfx.rect(c, x, y, w, h, Gfx.a(track, 0.8f * o));
                if (fw > 0) {
                    Gfx.rect(c, x, y, fw, h, Gfx.a(fill, 0.85f * o));
                    Gfx.glow(c, x, y, fw, h, fill, 0.8f * o);
                }
                break;
            }
            case 4: { // Cristal
                c.fillGradient(x, y, x + w, y + h, Gfx.a(0xFFFFFF, 0.24f * o), Gfx.a(0xFFFFFF, 0.08f * o));
                if (fw > 0) c.fillGradient(x, y, x + fw, y + h, Gfx.a(Gfx.lighten(fill, 0.35f), 0.9f * o), Gfx.a(fill, 0.75f * o));
                Gfx.frame(c, x, y, w, h, Gfx.a(0xFFFFFF, 0.35f * o));
                break;
            }
            case 5: { // Segmentadas (10)
                int seg = w / 10;
                for (int i = 0; i < 10; i++) {
                    float part = Math.max(0f, Math.min(1f, f * 10f - i));
                    int sx = x + i * seg;
                    c.fill(sx, y, sx + seg - 2, y + h, Gfx.a(track, 0.65f * o));
                    if (part > 0f) c.fill(sx, y, sx + Math.max(1, (int) ((seg - 2) * part)), y + h, Gfx.a(fill, o));
                }
                break;
            }
            case 6: { // Burbujas (10)
                int rad = Math.max(2, h / 2);
                int step = w / 10;
                for (int i = 0; i < 10; i++) {
                    float part = Math.max(0f, Math.min(1f, f * 10f - i));
                    int cx = x + i * step + step / 2, cy = y + h / 2;
                    Gfx.bubble(c, cx, cy, rad, 0xFFFFFF, 0.35f * o);
                    if (part > 0f) {
                        Gfx.circle(c, cx, cy, rad - 1, Gfx.a(fill, (0.4f + 0.6f * part) * o));
                        Gfx.bubble(c, cx, cy, rad, fill, o);
                    }
                }
                break;
            }
            case 7: { // Degradado
                Gfx.rrect(c, x, y, w, h, 2, Gfx.a(track, 0.7f * o));
                if (fw > 0) Gfx.rrectGrad(c, x, y, Math.max(3, fw), h, 2, Gfx.a(Gfx.lighten(fill, 0.25f), o), Gfx.a(Gfx.lerp(fill, acc, 0.35f), o));
                break;
            }
            case 8: { // Pixel
                Gfx.rect(c, x, y, w, h, Gfx.a(0x000000, 0.85f * o));
                Gfx.rect(c, x + 1, y + 1, w - 2, h - 2, Gfx.a(Gfx.lighten(track, 0.1f), 0.9f * o));
                if (fw > 2) {
                    Gfx.rect(c, x + 1, y + 1, fw - 2, h - 2, Gfx.a(fill, o));
                    c.fill(x + 1, y + 1, x + fw - 1, y + 2, Gfx.a(0xFFFFFF, 0.35f * o));
                }
                break;
            }
            case 9: { // Fina
                int ty = y + h / 2 - 1;
                c.fill(x, ty, x + w, ty + 2, Gfx.a(0x000000, 0.45f * o));
                if (fw > 0) c.fill(x, ty, x + fw, ty + 2, Gfx.a(fill, o));
                break;
            }
            default: { // 1 Barras
                Gfx.rect(c, x, y, w, h, Gfx.a(track, 0.65f * o));
                if (fw > 0) Gfx.rect(c, x, y, fw, h, Gfx.a(fill, o));
                Gfx.frame(c, x, y, w, h, Gfx.a(0x000000, 0.55f * o));
                break;
            }
        }
    }
}
