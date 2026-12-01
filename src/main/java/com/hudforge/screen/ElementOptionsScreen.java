package com.hudforge.screen;

import com.hudforge.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.*;

/** Opciones de un elemento, en páginas de 8 (2 columnas x 4 filas) para que entren en pantallas de celular. */
public class ElementOptionsScreen extends Screen {
    private interface Maker { ClickableWidget make(int x, int y, int w); }

    private static final int PER_PAGE = 8;

    private final Screen parent;
    private final String key;
    private final Cfg.Element e;
    private final List<Maker> opts = new ArrayList<>();
    private int page = 0;

    public ElementOptionsScreen(Screen parent, String key) {
        super(Text.literal(titleOf(key)));
        this.parent = parent;
        this.key = key;
        this.e = Cfg.element(key);
        build();
    }

    private static String titleOf(String key) {
        switch (key) {
            case "hotbar": return "Hotbar";
            case "inventory": return "Inventario";
            case "quickbar": return "Barra rápida (bajo el inventario)";
            case "crosshair": return "Mira";
            case "effects": return "HUD de efectos";
            default: return "Vida / hambre / armadura";
        }
    }

    // ---- fábricas de opciones ----
    private static Maker toggle(String name, BooleanSupplier get, Consumer<Boolean> set) {
        return (x, y, w) -> CyclingButtonWidget.onOffBuilder(get.getAsBoolean())
                .build(x, y, w, 20, Text.literal(name), (b, v) -> set.accept(v));
    }

    private static Maker choice(String name, String[] vals, IntSupplier get, IntConsumer set) {
        return (x, y, w) -> {
            List<Integer> l = new ArrayList<>();
            for (int i = 0; i < vals.length; i++) l.add(i);
            int cur = Math.max(0, Math.min(vals.length - 1, get.getAsInt()));
            return CyclingButtonWidget.<Integer>builder(i -> Text.literal(vals[i]))
                    .values(l).initially(cur)
                    .build(x, y, w, 20, Text.literal(name), (b, v) -> set.accept(v));
        };
    }

    private static Maker slider(String name, double min, double max, DoubleSupplier get, DoubleConsumer set, DoubleFunction<String> fmt) {
        return (x, y, w) -> new Slider(x, y, w, 20, name, min, max, get.getAsDouble(), set, fmt);
    }

    private static Maker channel(String name, IntSupplier rgb, IntConsumer setRgb, int shift) {
        return slider(name, 0, 255, () -> (rgb.getAsInt() >> shift) & 0xFF,
                v -> setRgb.accept((rgb.getAsInt() & ~(0xFF << shift)) | (((int) Math.round(v)) << shift)),
                v -> String.valueOf((int) Math.round(v)));
    }

    private static final class Slider extends SliderWidget {
        private final String name; private final double min, max;
        private final DoubleConsumer set; private final DoubleFunction<String> fmt;

        Slider(int x, int y, int w, int h, String name, double min, double max, double cur,
               DoubleConsumer set, DoubleFunction<String> fmt) {
            super(x, y, w, h, Text.empty(), (Math.max(min, Math.min(max, cur)) - min) / (max - min));
            this.name = name; this.min = min; this.max = max; this.set = set; this.fmt = fmt;
            updateMessage();
        }

        @Override protected void updateMessage() {
            setMessage(Text.literal(name + ": " + fmt.apply(min + (max - min) * value)));
        }

        @Override protected void applyValue() { set.accept(min + (max - min) * value); }
    }

    private void build() {
        String[] styles;
        String c1 = "Fondo", c2 = "Acento";
        switch (key) {
            case "hotbar": styles = HotbarRenderer.STYLES; break;
            case "inventory": styles = InventoryStyles.INV_STYLES; break;
            case "quickbar": styles = InventoryStyles.QUICK_STYLES; break;
            case "crosshair": styles = CrosshairRenderer.STYLES; c1 = "Color"; c2 = "Recarga"; break;
            case "effects": styles = EffectsRenderer.STYLES; c2 = "Texto"; break;
            default: styles = null; break;
        }
        boolean movable = key.equals("hotbar") || key.equals("crosshair") || key.equals("effects") || key.equals("bars");

        if (styles != null) {
            opts.add(toggle("Activado", () -> e.enabled, v -> e.enabled = v));
            opts.add(choice("Estilo", styles, () -> e.style, v -> e.style = v));
        } else {
            opts.add((Maker) (x, y, w) -> ButtonWidget.builder(
                    Text.literal("Usa Mover elementos"), b -> {}).dimensions(x, y, w, 20).build());
        }
        if (movable) {
            opts.add(slider("Escala", 0.5, 3.0, () -> e.scale, v -> e.scale = (float) v, v -> String.format("%.2f", v)));
        }
        if (styles != null) {
            opts.add(slider("Opacidad", 0.1, 1.0, () -> e.opacity, v -> e.opacity = (float) v, v -> (int) Math.round(v * 100) + "%"));
        }
        if (movable) {
            opts.add(slider("Posición X", -600, 600, () -> e.dx, v -> e.dx = (float) v, v -> String.valueOf((int) Math.round(v))));
            opts.add(slider("Posición Y", -600, 600, () -> e.dy, v -> e.dy = (float) v, v -> String.valueOf((int) Math.round(v))));
        }
        if (styles != null) {
            opts.add(channel(c1 + " R", () -> e.color, v -> e.color = v, 16));
            opts.add(channel(c1 + " G", () -> e.color, v -> e.color = v, 8));
            opts.add(channel(c1 + " B", () -> e.color, v -> e.color = v, 0));
            opts.add(channel(c2 + " R", () -> e.accent, v -> e.accent = v, 16));
            opts.add(channel(c2 + " G", () -> e.accent, v -> e.accent = v, 8));
            opts.add(channel(c2 + " B", () -> e.accent, v -> e.accent = v, 0));
        }
        switch (key) {
            case "hotbar":
                opts.add(toggle("Mano secundaria", () -> e.flagA, v -> e.flagA = v));
                opts.add(toggle("Números en vacío", () -> e.flagB, v -> e.flagB = v));
                break;
            case "crosshair":
                opts.add(slider("Tamaño", 1, 20, () -> e.size, v -> e.size = (int) Math.round(v), v -> String.valueOf((int) Math.round(v))));
                opts.add(slider("Grosor", 1, 6, () -> e.thickness, v -> e.thickness = (int) Math.round(v), v -> String.valueOf((int) Math.round(v))));
                opts.add(slider("Separación", 0, 12, () -> e.gap, v -> e.gap = (int) Math.round(v), v -> String.valueOf((int) Math.round(v))));
                opts.add(toggle("Contorno", () -> e.flagA, v -> e.flagA = v));
                opts.add(toggle("Dinámica (recarga)", () -> e.flagB, v -> e.flagB = v));
                break;
            case "effects":
                opts.add(toggle("Parpadeo al acabar", () -> e.flagA, v -> e.flagA = v));
                opts.add(toggle("Rojo en dañinos", () -> e.flagB, v -> e.flagB = v));
                break;
            default: break;
        }
    }

    private int pages() { return Math.max(1, (opts.size() + PER_PAGE - 1) / PER_PAGE); }

    @Override
    protected void init() {
        int cx = width / 2;
        int top = Math.max(26, (height - 130) / 2 + 6);
        int from = page * PER_PAGE, to = Math.min(opts.size(), from + PER_PAGE);
        for (int i = from; i < to; i++) {
            int k = i - from;
            addDrawableChild(opts.get(i).make(cx - 154 + (k % 2) * 156, top + (k / 2) * 24, 152));
        }
        int ny = top + 4 * 24 + 4;
        addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> { page = (page + pages() - 1) % pages(); clearAndInit(); })
                .dimensions(cx - 154, ny, 40, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> { page = (page + 1) % pages(); clearAndInit(); })
                .dimensions(cx - 110, ny, 40, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Restablecer"), b -> { Cfg.reset(key); clearAndInit(); })
                .dimensions(cx - 64, ny, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Listo"), b -> close())
                .dimensions(cx + 40, ny, 114, 20).build());
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        int top = Math.max(26, (height - 130) / 2 + 6);
        c.drawCenteredTextWithShadow(textRenderer, title, width / 2, top - 14, 0xFFFFFF);
        c.drawCenteredTextWithShadow(textRenderer, (page + 1) + "/" + pages(), width / 2, top + 4 * 24 + 28, 0xAAAAAA);
    }

    @Override
    public void removed() { Cfg.save(); }

    @Override
    public void close() { client.setScreen(parent); }
}
