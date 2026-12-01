package com.hudforge.screen;

import com.hudforge.Cfg;
import com.hudforge.Gfx;
import com.hudforge.HudElement;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * Modo "mover": arrastra cada elemento, rueda para escalar, flechas para ajustar de a 1 px
 * (con Shift de a 10). El HUD real se ve debajo en vivo.
 */
public class EditHudScreen extends Screen {
    private final Screen parent;
    private HudElement sel;

    public EditHudScreen(Screen parent) {
        super(Text.literal("Mover HUD"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = width / 2, y = height / 2 - 30;
        addDrawableChild(ButtonWidget.builder(Text.literal("Opciones"), b -> client.setScreen(parent instanceof HudMenuScreen ? parent : new HudMenuScreen(null)))
                .dimensions(cx - 102, y, 66, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Reiniciar"), b -> {
            if (sel != null) { Cfg.Element e = sel.cfg(); e.dx = 0; e.dy = 0; e.scale = 1f; }
        }).dimensions(cx - 33, y, 66, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Listo"), b -> close())
                .dimensions(cx + 36, y, 66, 20).build());
    }

    @Override
    public void renderBackground(DrawContext c, int mx, int my, float delta) { /* sin desenfoque: se ve el HUD real */ }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        for (HudElement h : HudElement.values()) {
            float[] b = h.bounds(client, width, height);
            int x = (int) b[0], y = (int) b[1], w = Math.max(6, (int) b[2]), hh = Math.max(6, (int) b[3]);
            boolean s = h == sel;
            Gfx.frame(c, x - 1, y - 1, w + 2, hh + 2, s ? 0xFFFFAA00 : 0x88FFFFFF);
            if (s) c.fill(x, y, x + w, y + hh, 0x22FFAA00);
            c.drawTextWithShadow(textRenderer, h.label, x, Math.max(0, y - 10), s ? 0xFFFFAA00 : 0xFFFFFFFF);
        }
        c.drawCenteredTextWithShadow(textRenderer, "Arrastra · rueda = escala · flechas = ajuste fino", width / 2, height / 2 - 46, 0xFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        HudElement[] all = HudElement.values();
        for (int i = all.length - 1; i >= 0; i--) {
            float[] b = all[i].bounds(client, width, height);
            if (mx >= b[0] - 2 && mx <= b[0] + Math.max(6, b[2]) + 2 && my >= b[1] - 2 && my <= b[1] + Math.max(6, b[3]) + 2) {
                sel = all[i];
                return true;
            }
        }
        sel = null;
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dX, double dY) {
        if (sel != null && button == 0) {
            Cfg.Element e = sel.cfg();
            e.dx += (float) dX;
            e.dy += (float) dY;
            // imán al centro horizontal
            float[] b = sel.bounds(client, width, height);
            float centre = b[0] + b[2] / 2f - width / 2f;
            if (Math.abs(centre) < 3f) e.dx -= centre;
            return true;
        }
        return super.mouseDragged(mx, my, button, dX, dY);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        if (sel != null) {
            Cfg.Element e = sel.cfg();
            e.scale = Math.max(0.5f, Math.min(3f, e.scale + (float) v * 0.05f));
            return true;
        }
        return super.mouseScrolled(mx, my, h, v);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (sel != null) {
            float step = (mods & GLFW.GLFW_MOD_SHIFT) != 0 ? 10f : 1f;
            Cfg.Element e = sel.cfg();
            switch (key) {
                case GLFW.GLFW_KEY_LEFT: e.dx -= step; return true;
                case GLFW.GLFW_KEY_RIGHT: e.dx += step; return true;
                case GLFW.GLFW_KEY_UP: e.dy -= step; return true;
                case GLFW.GLFW_KEY_DOWN: e.dy += step; return true;
                default: break;
            }
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void removed() { Cfg.save(); }

    @Override
    public void close() { client.setScreen(parent); }
}
