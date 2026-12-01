package com.hudforge.ui;

import com.hudforge.Cfg;
import com.hudforge.Gfx;
import com.hudforge.Sounds;
import net.minecraft.client.gui.DrawContext;

import java.util.Random;

/** Burbujas de fondo del menú: suben, ondulan y se pueden reventar con un clic (con sonido). */
public final class Bubbles {
    private static final int MAX = 80;
    private final float[] x0 = new float[MAX], y = new float[MAX], r = new float[MAX], vy = new float[MAX];
    private final float[] ph = new float[MAX], amp = new float[MAX], pop = new float[MAX];
    private final Random rnd = new Random();
    private int w = 0, h = 0;

    public void resize(int width, int height) {
        w = Math.max(1, width);
        h = Math.max(1, height);
        for (int i = 0; i < MAX; i++) spawn(i, true);
    }

    private void spawn(int i, boolean anywhere) {
        Cfg.MenuCfg m = Cfg.get().menu;
        r[i] = (2.5f + rnd.nextFloat() * 7f) * m.bubbleSize;
        vy[i] = 10f + rnd.nextFloat() * 28f;
        x0[i] = rnd.nextFloat() * w;
        y[i] = anywhere ? rnd.nextFloat() * (h + 20) : h + r[i] + rnd.nextFloat() * 30f;
        ph[i] = rnd.nextFloat() * 6.28f;
        amp[i] = 2f + rnd.nextFloat() * 7f;
        pop[i] = 0f;
    }

    private float px(int i) { return x0[i] + (float) Math.sin(ph[i]) * amp[i]; }

    public void update(float dt, Cfg.MenuCfg m) {
        if (w == 0) return;
        int n = Math.min(MAX, m.bubbles);
        for (int i = 0; i < n; i++) {
            if (pop[i] > 0f) {
                pop[i] += dt * 3.2f;
                if (pop[i] >= 1f) spawn(i, false);
                continue;
            }
            y[i] -= vy[i] * m.bubbleSpeed * dt;
            ph[i] += dt * (0.8f + (i % 5) * 0.25f) * m.bubbleSpeed;
            if (y[i] < -r[i] - 4f) spawn(i, false);
        }
    }

    public void draw(DrawContext c, Skin s, Cfg.MenuCfg m) {
        int n = Math.min(MAX, m.bubbles);
        int col = Gfx.lerp(0xFFFFFF, s.accent, 0.55f);
        for (int i = 0; i < n; i++) {
            int cx = Math.round(px(i)), cy = Math.round(y[i]), rr = Math.max(2, Math.round(r[i]));
            if (pop[i] > 0f) {
                float p = pop[i];
                int pr = Math.round(rr * (1f + 1.3f * p));
                float al = (1f - p) * 0.9f;
                if (s.t.pixel) Gfx.frame(c, cx - pr, cy - pr, 2 * pr + 1, 2 * pr + 1, Gfx.a(col, al));
                else {
                    Gfx.ring(c, cx, cy, pr, 1, Gfx.a(col, al));
                    int d = Math.round(rr * (0.6f + 1.8f * p));
                    int dr = 1;
                    c.fill(cx - d, cy, cx - d + dr + 1, cy + dr + 1, Gfx.a(0xFFFFFF, al));
                    c.fill(cx + d, cy, cx + d + dr + 1, cy + dr + 1, Gfx.a(0xFFFFFF, al));
                    c.fill(cx, cy - d, cx + dr + 1, cy - d + dr + 1, Gfx.a(0xFFFFFF, al));
                    c.fill(cx, cy + d, cx + dr + 1, cy + d + dr + 1, Gfx.a(0xFFFFFF, al));
                }
                continue;
            }
            if (s.t.pixel) {
                Gfx.frame(c, cx - rr, cy - rr, 2 * rr + 1, 2 * rr + 1, Gfx.a(col, 0.45f));
            } else {
                Gfx.bubble(c, cx, cy, rr, col, 0.65f);
            }
        }
    }

    /** Revienta la burbuja que esté bajo el cursor (la de más arriba). @return true si reventó una. */
    public boolean click(double mx, double my, Cfg.MenuCfg m) {
        int n = Math.min(MAX, m.bubbles);
        for (int i = n - 1; i >= 0; i--) {
            if (pop[i] > 0f) continue;
            double dx = mx - px(i), dy = my - y[i];
            double rr = Math.max(4.0, r[i] + 2.0);
            if (dx * dx + dy * dy <= rr * rr) {
                pop[i] = 0.001f;
                Sounds.pop();
                return true;
            }
        }
        return false;
    }
}
