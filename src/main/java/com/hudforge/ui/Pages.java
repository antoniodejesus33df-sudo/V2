package com.hudforge.ui;

import com.hudforge.Cfg;
import com.hudforge.Designs;
import com.hudforge.Sounds;
import com.hudforge.ui.Widgets.*;

/** Contenido de cada ventana del menú. */
public final class Pages {
    private Pages() {}

    /** Lo que las ventanas necesitan pedirle a la pantalla del menú. */
    public interface Host {
        void openWin(String id);
        boolean isOpen(String id);
        void editHud();
        void closeMenu();
        void resetWindows();
    }

    /** Ventanas-categoría (van en fila arriba) y ventanas de ajustes (se abren al elegir una opción). */
    public static final String[] CATS = {"main", "cat_sound", "cat_menu"};
    public static final String[] IDS = {"main", "cat_sound", "cat_menu", "hotbar", "inventory", "quickbar", "crosshair", "effects", "bars", "sound", "menu"};

    public static boolean isCat(String id) {
        for (String c : CATS) if (c.equals(id)) return true;
        return false;
    }

    public static String titleOf(String id) {
        switch (id) {
            case "main": return "HUD";
            case "cat_sound": return "Sonido";
            case "cat_menu": return "Menú";
            case "hotbar": return "Hotbar";
            case "inventory": return "Inventario";
            case "quickbar": return "Barra rápida";
            case "crosshair": return "Mira";
            case "effects": return "Efectos";
            case "bars": return "Vida / hambre";
            case "sound": return "Sonidos de golpe";
            default: return "Personalizar menú";
        }
    }

    public static Win build(String id, Host host) {
        switch (id) {
            case "main": return main(host);
            case "cat_sound": return catSound(host);
            case "cat_menu": return catMenu(host);
            case "sound": return sound();
            case "menu": return menu(host);
            default: return element(id, host);
        }
    }

    private static String pct(double v) { return Math.round(v * 100) + "%"; }
    private static String i0(double v) { return String.valueOf((int) Math.round(v)); }
    private static String d2(double v) { return String.format("%.2f", v); }
    private static String d1(double v) { return String.format("%.1f", v); }

    // ------------------------------------------------------------------ categorías (lista de opciones)
    private static void entry(Win w, Host host, String label, String id) {
        w.add(new Entry(label, () -> host.isOpen(id), () -> { Sounds.click(); host.openWin(id); }));
    }

    private static Win main(Host host) {
        Win w = new Win("main", titleOf("main"));
        entry(w, host, "Hotbar", "hotbar");
        entry(w, host, "Inventario", "inventory");
        entry(w, host, "Barra rápida", "quickbar");
        entry(w, host, "Mira", "crosshair");
        entry(w, host, "Efectos", "effects");
        entry(w, host, "Vida / hambre", "bars");
        w.add(new Header("Acciones"));
        w.add(new Btn("Mover HUD en pantalla", host::editHud));
        w.add(new Btn("Restablecer HUD", Cfg::resetAll));
        w.add(new Btn("Cerrar menú", host::closeMenu));
        w.add(new Header("Ventana"));
        w.add(new WinStyle(w.st));
        return w;
    }

    private static Win catSound(Host host) {
        Win w = new Win("cat_sound", titleOf("cat_sound"));
        entry(w, host, "Golpe / crítico / barrido", "sound");
        w.add(new Header("Atajos"));
        w.add(new Btn("Probar golpe", () -> Sounds.preview(Cfg.get().sound.hit)));
        w.add(new Btn("Probar crítico", () -> Sounds.preview(Cfg.get().sound.crit)));
        w.add(new Btn("Probar barrido", () -> Sounds.preview(Cfg.get().sound.sweep)));
        w.add(new Header("Ventana"));
        w.add(new WinStyle(w.st));
        return w;
    }

    private static Win catMenu(Host host) {
        Win w = new Win("cat_menu", titleOf("cat_menu"));
        entry(w, host, "Personalizar menú", "menu");
        w.add(new Header("Acciones"));
        w.add(new Btn("Restablecer ventanas", host::resetWindows));
        w.add(new Header("Ventana"));
        w.add(new WinStyle(w.st));
        return w;
    }

    // ------------------------------------------------------------------ elementos del HUD
    private static Win element(String key, Host host) {
        Win w = new Win(key, titleOf(key));
        boolean movable = key.equals("hotbar") || key.equals("crosshair") || key.equals("effects") || key.equals("bars");

        String c1 = "Fondo", c2 = "Acento";
        switch (key) {
            case "crosshair": c1 = "Color"; c2 = "Recarga"; break;
            case "effects": c2 = "Texto"; break;
            case "bars": c1 = "Fondo de barras"; c2 = "Texto"; break;
            default: break;
        }

        w.add(new Header("Diseño"));
        if (!key.equals("bars")) {
            w.add(new Toggle("Activado", () -> Cfg.element(key).enabled, v -> Cfg.element(key).enabled = v));
        }
        w.add(new Choice("Diseño", Designs.names(key), () -> Cfg.element(key).style, v -> Cfg.element(key).style = v));
        w.add(new Preview(key));
        if (key.equals("bars")) w.add(new Label("Diseño 1 = vanilla (movible y escalable)."));

        w.add(new Header("Ajustes"));
        w.add(new Slider("Opacidad", 0.1, 1.0, 0.01, () -> Cfg.element(key).opacity, v -> Cfg.element(key).opacity = (float) v, Pages::pct));
        if (movable) {
            w.add(new Slider("Escala", 0.5, 3.0, 0.05, () -> Cfg.element(key).scale, v -> Cfg.element(key).scale = (float) v, Pages::d2));
            w.add(new Slider("Posición X", -600, 600, 1, () -> Cfg.element(key).dx, v -> Cfg.element(key).dx = (float) v, Pages::i0));
            w.add(new Slider("Posición Y", -600, 600, 1, () -> Cfg.element(key).dy, v -> Cfg.element(key).dy = (float) v, Pages::i0));
        }
        switch (key) {
            case "hotbar":
                w.add(new Toggle("Mano secundaria", () -> Cfg.element(key).flagA, v -> Cfg.element(key).flagA = v));
                w.add(new Toggle("Números en vacío", () -> Cfg.element(key).flagB, v -> Cfg.element(key).flagB = v));
                break;
            case "crosshair":
                w.add(new Slider("Tamaño", 1, 20, 1, () -> Cfg.element(key).size, v -> Cfg.element(key).size = (int) Math.round(v), Pages::i0));
                w.add(new Slider("Grosor", 1, 6, 1, () -> Cfg.element(key).thickness, v -> Cfg.element(key).thickness = (int) Math.round(v), Pages::i0));
                w.add(new Slider("Separación", 0, 12, 1, () -> Cfg.element(key).gap, v -> Cfg.element(key).gap = (int) Math.round(v), Pages::i0));
                w.add(new Toggle("Contorno", () -> Cfg.element(key).flagA, v -> Cfg.element(key).flagA = v));
                w.add(new Toggle("Dinámica (recarga)", () -> Cfg.element(key).flagB, v -> Cfg.element(key).flagB = v));
                break;
            case "effects":
                w.add(new Toggle("Parpadeo al acabar", () -> Cfg.element(key).flagA, v -> Cfg.element(key).flagA = v));
                w.add(new Toggle("Rojo en dañinos", () -> Cfg.element(key).flagB, v -> Cfg.element(key).flagB = v));
                break;
            case "bars":
                w.add(new Toggle("Mostrar números", () -> Cfg.element(key).flagA, v -> Cfg.element(key).flagA = v));
                w.add(new Toggle("Armadura y aire", () -> Cfg.element(key).flagB, v -> Cfg.element(key).flagB = v));
                break;
            default: break;
        }

        w.add(new Header("Colores"));
        w.add(new ColorPick(c1, () -> Cfg.element(key).color, v -> Cfg.element(key).color = v));
        w.add(new ColorPick(c2, () -> Cfg.element(key).accent, v -> Cfg.element(key).accent = v));

        w.add(new Header("Acciones"));
        if (movable) w.add(new Btn("Mover en pantalla", host::editHud));
        w.add(new Btn("Restablecer", () -> Cfg.reset(key)));
        w.add(new Header("Ventana"));
        w.add(new WinStyle(w.st));
        return w;
    }

    // ------------------------------------------------------------------ sonidos de golpe / crítico / barrido
    private static Win sound() {
        Win w = new Win("sound", titleOf("sound"));
        w.add(new Toggle("Sonidos personalizados", () -> Cfg.get().sound.enabled, v -> Cfg.get().sound.enabled = v));
        w.add(new Label("Clic en cada opción para cambiar y escuchar."));
        w.add(new Header("Golpe"));
        w.add(new Choice("Golpe", Sounds.HIT_NAMES, () -> Cfg.get().sound.hit, v -> { Cfg.get().sound.hit = v; Sounds.preview(v); }).quiet());
        w.add(new Header("Crítico"));
        w.add(new Choice("Crítico", Sounds.HIT_NAMES, () -> Cfg.get().sound.crit, v -> { Cfg.get().sound.crit = v; Sounds.preview(v); }).quiet());
        w.add(new Header("Barrido"));
        w.add(new Choice("Barrido", Sounds.HIT_NAMES, () -> Cfg.get().sound.sweep, v -> { Cfg.get().sound.sweep = v; Sounds.preview(v); }).quiet());
        w.add(new Header("Ajustes"));
        w.add(new Slider("Volumen", 0.0, 1.5, 0.05, () -> Cfg.get().sound.volume, v -> Cfg.get().sound.volume = (float) v, Pages::pct));
        w.add(new Slider("Tono", 0.5, 2.0, 0.05, () -> Cfg.get().sound.pitch, v -> Cfg.get().sound.pitch = (float) v, Pages::d2));
        w.add(new Toggle("Variar el tono", () -> Cfg.get().sound.randomPitch, v -> Cfg.get().sound.randomPitch = v));
        w.add(new Header("Probar"));
        w.add(new Btn("Probar golpe", () -> Sounds.preview(Cfg.get().sound.hit)));
        w.add(new Btn("Probar crítico", () -> Sounds.preview(Cfg.get().sound.crit)));
        w.add(new Btn("Probar barrido", () -> Sounds.preview(Cfg.get().sound.sweep)));
        w.add(new Header("Ventana"));
        w.add(new WinStyle(w.st));
        return w;
    }

    // ------------------------------------------------------------------ personalización del menú
    private static Win menu(Host host) {
        Win w = new Win("menu", titleOf("menu"));
        w.add(new Header("Tema"));
        w.add(new Choice("Tema", Theme.names(), () -> Cfg.get().menu.theme, v -> {
            Cfg.MenuCfg m = Cfg.get().menu;
            m.theme = v;
            m.clickSound = Theme.ALL[v].click;   // cada tema trae su sonido
            Sounds.previewClick(m.clickSound);
        }).quiet());

        w.add(new Header("Apariencia"));
        w.add(new Slider("Opacidad ventanas", 0.3, 1.0, 0.01, () -> Cfg.get().menu.opacity, v -> Cfg.get().menu.opacity = (float) v, Pages::pct));
        w.add(new Slider("Redondeo", -6, 6, 1, () -> Cfg.get().menu.cornerBonus, v -> Cfg.get().menu.cornerBonus = (int) Math.round(v), Pages::i0));
        w.add(new Slider("Resplandor", 0.0, 1.0, 0.05, () -> Cfg.get().menu.glow, v -> Cfg.get().menu.glow = (float) v, Pages::pct));
        w.add(new Slider("Oscurecer fondo", 0.0, 0.9, 0.05, () -> Cfg.get().menu.dim, v -> Cfg.get().menu.dim = (float) v, Pages::pct));
        w.add(new Toggle("Animación al abrir", () -> Cfg.get().menu.anim, v -> Cfg.get().menu.anim = v));
        w.add(new Toggle("Acento propio", () -> Cfg.get().menu.customAccent, v -> Cfg.get().menu.customAccent = v));
        w.add(new ColorPick("Color de acento", () -> Cfg.get().menu.accent, v -> Cfg.get().menu.accent = v));
        w.add(new Toggle("Acento arcoíris", () -> Cfg.get().menu.rainbow, v -> Cfg.get().menu.rainbow = v));

        w.add(new Header("Burbujas de fondo"));
        w.add(new Slider("Cantidad", 0, 80, 1, () -> Cfg.get().menu.bubbles, v -> Cfg.get().menu.bubbles = (int) Math.round(v), Pages::i0));
        w.add(new Slider("Velocidad", 0.2, 3.0, 0.1, () -> Cfg.get().menu.bubbleSpeed, v -> Cfg.get().menu.bubbleSpeed = (float) v, Pages::d1));
        w.add(new Slider("Tamaño", 0.5, 2.0, 0.1, () -> Cfg.get().menu.bubbleSize, v -> Cfg.get().menu.bubbleSize = (float) v, Pages::d1));

        w.add(new Header("Sonidos del menú"));
        w.add(new Choice("Sonido de click", Sounds.CLICK_NAMES, () -> Cfg.get().menu.clickSound, v -> {
            Cfg.get().menu.clickSound = v;
            Sounds.previewClick(v);
        }));
        w.add(new Slider("Volumen", 0.0, 1.0, 0.05, () -> Cfg.get().menu.volume, v -> Cfg.get().menu.volume = (float) v, Pages::pct));
        w.add(new Toggle("Sonido al pasar el mouse", () -> Cfg.get().menu.hoverSound, v -> Cfg.get().menu.hoverSound = v));

        w.add(new Header("Acciones"));
        w.add(new Btn("Restablecer ventanas", host::resetWindows));
        w.add(new Btn("Restablecer menú", () -> {
            Cfg.MenuCfg old = Cfg.get().menu;
            Cfg.MenuCfg fresh = new Cfg.MenuCfg();
            fresh.wins = old.wins;
            Cfg.get().menu = fresh;
        }));
        w.add(new Header("Ventana"));
        w.add(new WinStyle(w.st));
        return w;
    }
}
