package pugoffical;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

final class Show {
    static final String[] LABEL = {"PAYMENT", "NICE!", "HUGE!", "INSANE!!", "GODLIKE!!!"};
    static final int[] COLOR = {0xA64BFF, 0x2AD4FF, 0xE08BFF, 0x6F8CFF, 0xFFD36B};
    static final Style FONT = Style.EMPTY.withFont(new FontDescription.Resource(Identifier.fromNamespaceAndPath("pugoffical", "bold")));

    static int tier(double a) { return a >= 1e9 ? 4 : a >= 1e8 ? 3 : a >= 1e7 ? 2 : a > 500 ? 1 : 0; }
    static long length(double a) { return new long[] {4000, 5000, 6000, 8000, 12000}[tier(a)]; }

    // Right hand parts: x1, y1, x2, y2, radius, kind (0 gold, 1 silver cuff, 2 dark sleeve). The left hand mirrors the arm.
    static final float[][] LEFT = {
        {-165, 30, -82, 10, 24, 2}, {-78, -10, -68, 28, 8, 1}, {-50, 5, -14, 0, 23, 0},
        {14, -16, 34, -4, 7, 0}, {18, -4, 38, 8, 7, 0}};
    static final float[][] RIGHT = {
        {165, 30, 82, 10, 24, 2}, {78, -10, 68, 28, 8, 1}, {50, 5, 8, 4, 22, 0},
        {-24, 8, -12, 24, 6.5f, 0}, {-10, 12, 2, 28, 6.5f, 0}, {4, 14, 16, 29, 6.5f, 0}, {18, 14, 28, 26, 6.5f, 0},
        {30, -20, -12, -10, 9, 0}, {36, -20, 46, -4, 6.5f, 0}, {49, -17, 56, -2, 6.5f, 0}};

    static void draw(GuiGraphicsExtractor g, PugPay.Payment p, float t) {
        int w = g.guiWidth(), h = g.guiHeight(), tier = tier(p.amount()), color = COLOR[tier];
        float total = length(p.amount()) / 1000f;
        float fade = clamp(Math.min(t * 3, (total - t) * 2));
        float s = Math.min(w / 380f, h / 280f);
        float hit = t - 0.8f; // moment the hands meet

        g.fill(0, 0, w, h, argb(fade * (0.25f + tier * 0.08f), 0x05030C));
        g.pose().pushMatrix();
        g.pose().translate(w / 2f, h / 2f);
        if (tier >= 3 && hit > 0 && hit < 1.2f)
            g.pose().translate((float) Math.sin(t * 70) * 6 * (1.2f - hit), (float) Math.cos(t * 55) * 4 * (1.2f - hit));
        g.pose().scale(s * 0.5f, s * 0.5f); // draw at half units for smooth edges

        // Rotating light rays
        for (int i = 0; i < 8 + tier * 3; i++) {
            float a = t * 0.35f + i * 6.2832f / (8 + tier * 3);
            for (int k = 0; k < 3; k++) {
                g.pose().pushMatrix();
                g.pose().rotate(a);
                g.fill(90 + k * 90, -3 - k * 4, 180 + k * 90, 3 + k * 4, argb(fade * (0.16f - k * 0.045f), color));
                g.pose().popMatrix();
            }
        }
        // Portal of orbiting sparks
        for (int ring = 0; ring < 2 + tier / 2; ring++) {
            int n = 40 + ring * 14;
            for (int i = 0; i < n; i++) {
                float a = i * 6.2832f / n + t * (ring % 2 == 0 ? 0.9f : -0.7f);
                float r = 170 + ring * 38 + (float) Math.sin(a * 6 + t * 3) * 6;
                dot(g, (float) Math.cos(a) * r, (float) Math.sin(a) * r * 0.55f, 2 + (i % 5 == 0 ? 2 : 0), argb(fade * 0.9f, ring % 2 == 0 ? color : 0xFFD36B));
            }
        }
        // Golden hands slide in, meet, then shake
        float in = clamp(t / 0.8f);
        float slide = (1 - in * in * (3 - 2 * in)) * 320;
        float shake = hit > 0 && hit < 2 ? (float) Math.sin(hit * 16) * 9 * (1 - hit / 2) : 0;
        hand(g, LEFT, -slide, shake, fade);
        hand(g, RIGHT, slide, shake, fade);

        if (hit > 0) {
            // Shockwaves
            for (int k = 0; k <= tier; k++) {
                float q = hit - k * 0.22f;
                if (q < 0 || q > 1.3f) continue;
                for (int i = 0; i < 90; i++) {
                    float a = i * 6.2832f / 90;
                    dot(g, (float) Math.cos(a) * q * 420, (float) Math.sin(a) * q * 260, 3, argb(fade * (1 - q / 1.3f), 0xFFE9A8));
                }
            }
            // Burst of sparks
            for (int i = 0; i < 40 + tier * 45; i++) {
                float a = rnd(i) * 6.2832f, v = 90 + rnd(i + 500) * 330, q = hit % 2.5f;
                dot(g, (float) Math.cos(a) * v * q, (float) Math.sin(a) * v * q + 90 * q * q, 1.5f + rnd(i + 900) * 3,
                    argb(fade * (1 - q / 2.5f), i % 3 == 0 ? color : 0xFFD36B));
            }
            // Spinning gold coins rain
            for (int i = 0; i < tier * 16 + 6; i++) {
                float x = rnd(i + 30) * 800 - 400;
                float y = -340 + ((hit * (130 + rnd(i + 70) * 170) + rnd(i + 110) * 600) % 680);
                float wide = Math.abs((float) Math.cos(t * 5 + i)) * 10 + 1;
                oval(g, x, y, wide, 11, argb(fade, 0x9C6B12));
                oval(g, x, y, wide * 0.7f, 8, argb(fade, 0xFFD34D));
            }
            // Lightning
            if (tier >= 3 && (t % 0.6f) < 0.12f) {
                int seed = (int) (t / 0.6f);
                for (int side = -1; side <= 1; side += 2) {
                    float x = side * 250, y = -300;
                    for (int i = 0; i < 14; i++) {
                        float nx = x + rnd(seed * 31 + i + side) * 60 - 30;
                        capsule(g, x, y, nx, y + 34, 2, argb(fade, 0xCFF3FF));
                        x = nx; y += 34;
                    }
                }
            }
            // Crown for 1B and up
            if (tier == 4) {
                float y = -92 + (float) Math.sin(t * 3) * 4;
                for (int i = -2; i <= 2; i++) {
                    capsule(g, i * 11, y + 18, i * 19, y - (i % 2 == 0 ? 14 : 0), 5, argb(fade, 0xFFD34D));
                    dot(g, i * 19, y - (i % 2 == 0 ? 18 : 4), 6, argb(fade, 0xFFF4C2));
                }
                capsule(g, -26, y + 22, 26, y + 22, 7, argb(fade, 0xE0A526));
            }
        }
        g.pose().popMatrix();

        // Words
        float pop = 1 + Math.max(0, 0.35f - Math.abs(hit)) * 2;
        double shown = p.amount() * clamp(t / 1.6f);
        text(g, LABEL[tier], w / 2f, h / 2f - 108 * s, 3.2f * s * pop, argb(fade, color));
        text(g, p.name(), w / 2f, h / 2f - 74 * s, 2.0f * s, argb(fade, 0xFFFFFF));
        text(g, "PAID YOU", w / 2f, h / 2f + 38 * s, 1.1f * s, argb(fade, 0xCFD6E6));
        text(g, "$" + money(shown), w / 2f, h / 2f + 54 * s, 3.4f * s, argb(fade, 0xFFD36B));
        if (tier == 4) text(g, "1B CLUB ACHIEVEMENT", w / 2f, h / 2f + 100 * s, 1.2f * s, argb(fade, 0xFFF4C2));
    }

    static void hand(GuiGraphicsExtractor g, float[][] parts, float dx, float dy, float fade) {
        for (float[] c : parts) {
            boolean cuff = c[5] == 1;
            float x1 = c[0] + dx, y1 = c[1] + dy, x2 = c[2] + dx, y2 = c[3] + dy, r = c[4];
            capsule(g, x1, y1, x2, y2, r + 2, argb(fade, 0x4A2C05));
            capsule(g, x1, y1, x2, y2, r, argb(fade, cuff ? 0x8D96AD : c[5] == 2 ? 0x17112E : 0xC98A14));
            capsule(g, x1, y1 - r * 0.18f, x2, y2 - r * 0.18f, r * 0.7f, argb(fade, cuff ? 0xCFD6E6 : c[5] == 2 ? 0x2B1F55 : 0xF5BE3A));
            capsule(g, x1, y1 - r * 0.45f, x2, y2 - r * 0.45f, r * 0.22f, argb(fade, cuff ? 0xFFFFFF : c[5] == 2 ? 0x6F52C9 : 0xFFF0B0));
        }
    }

    // Thick line with round ends, filled one row at a time
    static void capsule(GuiGraphicsExtractor g, float x1, float y1, float x2, float y2, float r, int color) {
        float len = (float) Math.hypot(x2 - x1, y2 - y1);
        float nx = len == 0 ? 0 : -(y2 - y1) / len * r, ny = len == 0 ? 0 : (x2 - x1) / len * r;
        float[][] q = {{x1 + nx, y1 + ny}, {x2 + nx, y2 + ny}, {x2 - nx, y2 - ny}, {x1 - nx, y1 - ny}};
        for (int y = (int) Math.floor(Math.min(y1, y2) - r); y <= Math.max(y1, y2) + r; y++) {
            float lo = 1e9f, hi = -1e9f, cy = y + 0.5f;
            float[][] ends = {{x1, y1}, {x2, y2}};
            for (float[] e : ends) {
                float d = r * r - (cy - e[1]) * (cy - e[1]);
                if (d > 0) {
                    lo = Math.min(lo, e[0] - (float) Math.sqrt(d));
                    hi = Math.max(hi, e[0] + (float) Math.sqrt(d));
                }
            }
            for (int i = 0; i < 4; i++) {
                float[] a = q[i], b = q[(i + 1) % 4];
                if ((a[1] <= cy) != (b[1] <= cy)) {
                    float x = a[0] + (cy - a[1]) / (b[1] - a[1]) * (b[0] - a[0]);
                    lo = Math.min(lo, x);
                    hi = Math.max(hi, x);
                }
            }
            if (hi > lo) g.fill(Math.round(lo), y, Math.round(hi), y + 1, color);
        }
    }

    static void oval(GuiGraphicsExtractor g, float x, float y, float rx, float ry, int color) {
        for (int row = (int) -ry; row < ry; row++) {
            float half = rx * (float) Math.sqrt(1 - (row + 0.5f) * (row + 0.5f) / (ry * ry));
            g.fill(Math.round(x - half), Math.round(y) + row, Math.round(x + half), Math.round(y) + row + 1, color);
        }
    }

    static void dot(GuiGraphicsExtractor g, float x, float y, float r, int color) {
        g.fill(Math.round(x - r), Math.round(y - r * 0.5f), Math.round(x + r), Math.round(y + r * 0.5f), color);
        g.fill(Math.round(x - r * 0.5f), Math.round(y - r), Math.round(x + r * 0.5f), Math.round(y + r), color);
    }

    static void text(GuiGraphicsExtractor g, String words, float x, float y, float scale, int color) {
        if ((color >>> 24) < 8) return;
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.centeredText(Minecraft.getInstance().font, Component.literal(words).setStyle(FONT), 0, 0, color);
        g.pose().popMatrix();
    }

    static String money(double v) {
        String[] unit = {"", "K", "M", "B", "T"};
        int i = 0;
        while (v >= 1000 && i < 4) { v /= 1000; i++; }
        String n = String.format(java.util.Locale.US, "%.2f", v).replaceAll("\\.?0+$", "");
        return n + unit[i];
    }

    static float clamp(float v) { return Math.max(0, Math.min(1, v)); }
    static float rnd(int i) { double v = Math.sin(i * 12.9898) * 43758.5453; return (float) (v - Math.floor(v)); }
    static int argb(float alpha, int rgb) { return ((int) (clamp(alpha) * 255) << 24) | rgb; }
}
