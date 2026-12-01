package com.hudforge.ui;

/** Los 10 temas del menú. Cada tema trae sus colores y el sonido de click que le va. */
public final class Theme {
    public final String name;
    public final int bg;       // fondo de las ventanas
    public final int header;   // barra de título
    public final int title;    // base de botones / chips
    public final int text;
    public final int sub;      // texto secundario
    public final int outline;
    public final int accent;
    public final int click;    // índice en Sounds.CLICK_NAMES
    public final int radius;   // redondeo base
    public final boolean pixel;
    public final boolean glass; // estilo cristal: translúcido, bordes suavizados
    public final boolean mc;   // estilo Minecraft: paneles con bisel, botones tipo vanilla, texto con sombra

    private Theme(String name, int bg, int header, int title, int text, int sub, int outline, int accent,
                  int click, int radius, boolean pixel, boolean mc, boolean glass) {
        this.name = name; this.bg = bg; this.header = header; this.title = title; this.text = text;
        this.sub = sub; this.outline = outline; this.accent = accent; this.click = click;
        this.radius = radius; this.pixel = pixel; this.mc = mc; this.glass = glass;
    }

    public static final Theme[] ALL = {
            new Theme("Burbujas",   0x0F2438, 0x17405C, 0x1E4A66, 0xE8F8FF, 0x8FB8CC, 0x4FC3F7, 0x5CE1FF, 1, 11, false, false, false),
            new Theme("Océano",     0x0A1B3A, 0x12306A, 0x1A3F80, 0xE3EEFF, 0x8AA6D6, 0x3A7BFF, 0x4D9CFF, 3, 9, false, false, false),
            new Theme("Atardecer",  0x2B1632, 0x4A2147, 0x5A2B52, 0xFFEEE3, 0xD2A5A0, 0xFF8A3D, 0xFF9E5C, 8, 10, false, false, false),
            new Theme("Bosque",     0x102618, 0x1B4A2C, 0x235A36, 0xEAFBE6, 0x9CC79A, 0x2BD67B, 0x8CF04D, 6, 5, false, false, false),
            new Theme("Sakura",     0x2E1A28, 0x55294A, 0x66335A, 0xFFEAF4, 0xD9A6C1, 0xFF8FB8, 0xFF8FB8, 4, 12, false, false, false),
            new Theme("Medianoche", 0x0D0D14, 0x1A1A2C, 0x23233A, 0xEDEDFF, 0x8C8CB0, 0x7C5CFF, 0x9B7DFF, 2, 4, false, false, false),
            new Theme("Hielo",      0x17303F, 0x25506A, 0x2E6080, 0xF0FBFF, 0xA9D3E6, 0xBFF0FF, 0xBFF0FF, 5, 10, false, false, false),
            new Theme("Lava",       0x2A0E0B, 0x56180F, 0x6A2012, 0xFFEDE6, 0xD9A08F, 0xFF5555, 0xFF6B3D, 7, 4, false, false, false),
            new Theme("Pixel",      0x2B2B2B, 0x3C3C3C, 0x4A4A4A, 0xFFFFFF, 0xAAAAAA, 0x8B8B8B, 0x55FF55, 9, 0, true, false, false),
            new Theme("Claro",      0xF1F5FA, 0xD6E2F2, 0xDCE5F1, 0x1A2230, 0x5B6678, 0x9FB4D0, 0x2F6FE8, 1, 9, false, false, false),
            new Theme("Minecraft", 0x2E2E2E, 0x3A3A3A, 0x6B6B6B, 0xFFFFFF, 0xB8B8B8, 0x000000, 0x5DBB3A, 2, 0, true, true, false),
            new Theme("Cristal", 0x0C1A2C, 0x1B2B42, 0xFFFFFF, 0xF4F8FF, 0xB4C2D6, 0xFFFFFF, 0x7CD4FF, 5, 4, false, false, true),
    };

    /** Tema por defecto del menú. */
    public static final int DEFAULT = ALL.length - 1;

    /** El texto lleva sombra (Minecraft y Cristal). */
    public boolean shadow() { return mc || glass; }

    public static String[] names() {
        String[] n = new String[ALL.length];
        for (int i = 0; i < n.length; i++) n[i] = ALL[i].name;
        return n;
    }
}
