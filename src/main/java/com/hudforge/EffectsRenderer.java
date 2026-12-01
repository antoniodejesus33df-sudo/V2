package com.hudforge;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

import java.util.Collection;
import java.util.HashMap;

/** HUD de efectos que reemplaza al vanilla, con tiempo restante. */
public final class EffectsRenderer {
    private EffectsRenderer() {}

    /** 5 originales + 10 nuevos (los nuevos usan los "looks" compartidos). */
    public static final String[] STYLES = Look.extend("Compacto", "Detallado", "Barra", "Horizontal", "Texto");
    private static final int BASE = 5;

    private static final String[] ROMAN = {"", "", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
    private static final String[] TIMES = new String[7200];

    // Cómo se dibuja el icono de un efecto
    private static final int ICON_SPRITE = 0;   // sprite del atlas GUI (lo que usa vanilla y los texture packs)
    private static final int ICON_LEGACY = 1;   // textura suelta textures/mob_effect/*.png (packs antiguos)
    private static final int ICON_FALLBACK = 2; // cuadro de color con la inicial (nunca más magenta)

    private static final class Info {
        int max, last, amp = -1, labelW, mode = -1, tint = 0x888888;
        String label, letter = "?";
        Identifier sprite, legacy;
        boolean harmful;
    }

    private static final HashMap<RegistryEntry<StatusEffect>, Info> INFO = new HashMap<>();

    // ---------------------------------------------------------------- medidas
    private static boolean horizontal(int s) { return s == 3; }
    private static boolean compact(int s) { return s >= BASE && ((s - BASE) & 1) == 1; }

    private static int cw(int s) {
        switch (s) {
            case 0: return 44;
            case 2: return 104;
            case 3: return 24;
            case 4: return 90;
            case 1: return 112;
            default: return compact(s) ? 46 : 104;
        }
    }

    private static int ch(int s) {
        switch (s) {
            case 0: return 20;
            case 2: return 24;
            case 3: return 32;
            case 4: return 11;
            case 1: return 22;
            default: return compact(s) ? 20 : 22;
        }
    }

    private static int gapOf(int s) { return s >= BASE ? 2 : 0; }

    public static int width(Cfg.Element e, int n) {
        n = Math.max(1, n);
        int s = e.style;
        return horizontal(s) ? cw(s) * n : cw(s);
    }

    public static int height(Cfg.Element e, int n) {
        n = Math.max(1, n);
        int s = e.style;
        return horizontal(s) ? ch(s) : n * (ch(s) + gapOf(s)) - gapOf(s);
    }

    // ---------------------------------------------------------------- textos
    private static String time(int s) {
        if (s < TIMES.length) {
            String v = TIMES[s];
            if (v == null) { v = fmt(s); TIMES[s] = v; }
            return v;
        }
        return fmt(s);
    }

    private static String fmt(int s) {
        int h = s / 3600, m = (s / 60) % 60, sec = s % 60;
        if (h > 0) return h + ":" + (m < 10 ? "0" : "") + m + ":" + (sec < 10 ? "0" : "") + sec;
        return m + ":" + (sec < 10 ? "0" : "") + sec;
    }

    // ---------------------------------------------------------------- iconos
    private static boolean exists(MinecraftClient mc, Identifier id) {
        try {
            return mc.getResourceManager().getResource(id).isPresent();
        } catch (Exception ex) {
            return false;
        }
    }

    /** Decide una sola vez por efecto cómo dibujar su icono, mirando los recursos cargados (texture pack incluido). */
    private static void resolveIcon(MinecraftClient mc, Info in, RegistryEntry<StatusEffect> key) {
        Identifier id = key.getKey().map(k -> k.getValue()).orElse(null);
        if (id == null) {
            in.mode = ICON_FALLBACK;
            return;
        }
        String ns = id.getNamespace(), path = id.getPath();
        in.sprite = Identifier.of(ns, "mob_effect/" + path);
        Identifier spritePng = Identifier.of(ns, "textures/gui/sprites/mob_effect/" + path + ".png");
        in.legacy = Identifier.of(ns, "textures/mob_effect/" + path + ".png");
        if (exists(mc, spritePng)) in.mode = ICON_SPRITE;
        else if (exists(mc, in.legacy)) in.mode = ICON_LEGACY;
        else in.mode = ICON_FALLBACK;
    }

    private static Info info(MinecraftClient mc, StatusEffectInstance inst, TextRenderer tr) {
        RegistryEntry<StatusEffect> key = inst.getEffectType();
        Info in = INFO.get(key);
        if (in == null) {
            in = new Info();
            in.harmful = key.value().getCategory() == StatusEffectCategory.HARMFUL;
            in.tint = key.value().getColor() & 0xFFFFFF;
            resolveIcon(mc, in, key);
            INFO.put(key, in);
        }
        int amp = inst.getAmplifier();
        if (amp != in.amp) {
            in.amp = amp;
            String name = key.value().getName().getString();
            in.letter = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
            in.label = amp > 0 ? name + " " + (amp + 1 < ROMAN.length ? ROMAN[amp + 1] : String.valueOf(amp + 1)) : name;
            in.labelW = tr.getWidth(in.label);
        }
        in.last = inst.getDuration();
        if (in.last > in.max) in.max = in.last;
        return in;
    }

    private static void icon(DrawContext c, TextRenderer tr, Info in, int x, int y) {
        switch (in.mode) {
            case ICON_SPRITE:
                // Los iconos de efectos de 1.21.4 son sprites del atlas GUI: igual que vanilla,
                // así se adaptan a cualquier texture pack.
                c.drawGuiTexture(RenderLayer::getGuiTextured, in.sprite, x, y, 18, 18);
                break;
            case ICON_LEGACY:
                c.drawTexture(RenderLayer::getGuiTextured, in.legacy, x, y, 0.0f, 0.0f, 18, 18, 18, 18);
                break;
            default:
                Gfx.rrect(c, x, y, 18, 18, 3, 0xFF000000 | Gfx.darken(in.tint, 0.15f));
                Gfx.rrectFrame(c, x, y, 18, 18, 3, 0xFF000000 | Gfx.lighten(in.tint, 0.35f));
                c.drawCenteredTextWithShadow(tr, in.letter, x + 9, y + 5, 0xFFFFFFFF);
                break;
        }
    }

    /** Dibuja un efecto en la posición i de la lista, según el diseño actual. */
    private static void drawEntry(DrawContext c, TextRenderer tr, Cfg.Element e, int i, Info in, boolean inf, int secs, boolean blinkOn) {
        float o = e.opacity;
        int bg = Gfx.a(e.color, 0.6f * o);
        int white = Gfx.a(0xFFFFFF, o);
        Look look = e.style >= BASE ? Look.ALL[e.style - BASE] : null;
        boolean cmp = compact(e.style);
            String t = inf ? "**:**" : time(secs);
            int tc = Gfx.a(e.accent, o);
            if (e.flagB && in.harmful) tc = Gfx.a(0xFF5555, o);
            if (e.flagA && !inf && secs <= 10 && blinkOn) tc = Gfx.a(0xFFAA00, o);

            if (look != null) {
                int y = i * (ch(e.style) + gapOf(e.style));
                int w = cw(e.style), h = ch(e.style);
                look.panel(c, 0, y, w, h, e.color, e.accent, o);
                icon(c, tr, in, 3, y + 2);
                if (cmp) {
                    c.drawText(tr, t, 24, y + 6, tc, true);
                } else {
                    c.drawText(tr, in.label, 24, y + 3, white, true);
                    c.drawText(tr, t, 24, y + 12, tc, true);
                }
                return;
            }

            switch (e.style) {
                case 0: {
                    int y = i * 20;
                    Gfx.round(c, 0, y, 44, 20, bg);
                    icon(c, tr, in, 2, y + 1);
                    c.drawText(tr, t, 23, y + 6, tc, true);
                    break;
                }
                case 2: {
                    int y = i * 24;
                    Gfx.round(c, 0, y, 104, 24, bg);
                    icon(c, tr, in, 2, y + 3);
                    c.drawText(tr, t, 24, y + 3, tc, true);
                    c.fill(24, y + 15, 100, y + 19, Gfx.a(0x000000, 0.5f * o));
                    float r = inf ? 1f : Math.min(1f, in.last / (float) Math.max(1, in.max));
                    c.fill(24, y + 15, 24 + (int) (76 * r), y + 19, Gfx.a(e.accent, o));
                    break;
                }
                case 3: {
                    int x = i * 24;
                    Gfx.round(c, x, 0, 24, 32, bg);
                    icon(c, tr, in, x + 3, 2);
                    c.drawCenteredTextWithShadow(tr, t, x + 12, 22, tc);
                    break;
                }
                case 4: {
                    int y = i * 11;
                    c.drawText(tr, in.label, 0, y + 1, white, true);
                    c.drawText(tr, t, in.labelW + 4, y + 1, tc, true);
                    break;
                }
                default: { // 1 Detallado
                    int y = i * 22;
                    Gfx.round(c, 0, y, 112, 22, bg);
                    icon(c, tr, in, 2, y + 2);
                    c.drawText(tr, in.label, 24, y + 2, white, true);
                    c.drawText(tr, t, 24, y + 12, tc, true);
                    break;
                }
            }
    }

    // ---------------------------------------------------------------- vista previa (menú)
    private static Info demo(String label, String letter, int tint, int last, boolean harmful) {
        Info in = new Info();
        in.mode = ICON_FALLBACK; in.label = label; in.letter = letter; in.tint = tint;
        in.last = last; in.max = 3600; in.harmful = harmful;
        return in;
    }

    private static Info[] DEMO;

    /** Vista previa para el menú con 3 efectos de ejemplo; (0,0) = esquina del recuadro. */
    public static void preview(DrawContext c, TextRenderer tr) {
        Cfg.Element e = Cfg.get().effects;
        if (DEMO == null) {
            DEMO = new Info[]{
                    demo("Velocidad II", "V", 0x7CAFC6, 83 * 20, false),
                    demo("Fuerza", "F", 0x932423, 41 * 20, false),
                    demo("Veneno", "V", 0x4E9331, 8 * 20, true)};
            DEMO[0].labelW = tr.getWidth(DEMO[0].label);
            DEMO[1].labelW = tr.getWidth(DEMO[1].label);
            DEMO[2].labelW = tr.getWidth(DEMO[2].label);
        }
        boolean blinkOn = ((System.currentTimeMillis() / 250L) & 1L) == 0L;
        for (int i = 0; i < DEMO.length; i++) {
            Info in = DEMO[i];
            drawEntry(c, tr, e, i, in, false, (in.last + 19) / 20, blinkOn);
        }
    }

    // ---------------------------------------------------------------- render
    public static boolean render(DrawContext c) {
        Cfg.Element e = Cfg.get().effects;
        if (!e.enabled) return false;
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (p == null) return false;

        Collection<StatusEffectInstance> col = p.getStatusEffects();
        if (col.isEmpty()) {
            if (!INFO.isEmpty()) INFO.clear();
            return true;
        }

        TextRenderer tr = mc.textRenderer;
        float o = e.opacity;
        int bg = Gfx.a(e.color, 0.6f * o);
        boolean blinkOn = ((System.currentTimeMillis() / 250L) & 1L) == 0L;
        int white = Gfx.a(0xFFFFFF, o);
        Look look = e.style >= BASE ? Look.ALL[e.style - BASE] : null;
        boolean cmp = compact(e.style);

        HudElement.EFFECTS.begin(c, mc);
        int i = 0;
        for (StatusEffectInstance inst : col) {
            Info in = info(mc, inst, tr);
            drawEntry(c, tr, e, i, in, inst.isInfinite(), (in.last + 19) / 20, blinkOn);
            i++;
        }
        HudElement.EFFECTS.end(c);
        return true;
    }
}
