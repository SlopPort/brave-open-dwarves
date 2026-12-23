package org.braveopendwarves.data;

import java.util.Random;

/**
 * T-31: the 300 particles of Brave Dwarves 2 (B0x402f40, B0x403090) and the points flying up (B0x40de30, B0x40dee0).
 * Purely visual: it owns its random numbers, so the rules never depend on it.
 */
public final class Bd2Dust {
    public static final int SIZE = 300, FLOATS = 32;
    /** 1..3 bubbles of water, 4 red, 5 blue, 6 green dots, 100 a star, 253..255 smoke of 16, 32 and 64 pixels. */
    public static final int RED = 4, BLUE = 5, GREEN = 6, STAR = 100, SMALL = 253, MIDDLE = 254, LARGE = 255;
    public final int[] type = new int[SIZE], frame = new int[SIZE]; private final int[] life = new int[SIZE], wait = new int[SIZE];
    public final float[] x = new float[SIZE], y = new float[SIZE]; private final float[] vx = new float[SIZE], vy = new float[SIZE];
    public final int[] points = new int[FLOATS], px = new int[FLOATS], py = new int[FLOATS]; private final int[] pvx = new int[FLOATS], pvy = new int[FLOATS], age = new int[FLOATS];
    private final Random dice = new Random();

    public void clear() { java.util.Arrays.fill(type, 0); java.util.Arrays.fill(points, 0); }
    public int count() { int n = 0; for (int t : type) if (t != 0) n++; return n; }
    /** B0x402f40 */
    int add(int kind, int px, int py, int first) {
        for (int i = 0; i < SIZE; i++) if (type[i] == 0) { type[i] = kind; x[i] = px; y[i] = py; vx[i] = 0; vy[i] = -1; frame[i] = first; life[i] = 150; wait[i] = 1; return i; }
        return -1;
    }
    /** B0x402fa0: smoke always finds a place, a small particle goes out for it. */
    void smoke(int kind, float px, float py, int rise) {
        for (int i = 0; i < SIZE; i++) if (type[i] < 128) { type[i] = 0; break; }
        int half = kind == SMALL ? 8 : kind == MIDDLE ? 16 : 32, i = add(kind, (int) px - half, (int) py - half, 0); if (i >= 0) { vy[i] = rise; life[i] = 48; }
    }
    void smoke(int kind, float px, float py) { smoke(kind, px, py, kind == LARGE ? -3 : -2); }
    /** Four clouds anywhere in a block (B0x40a900, B0x40a080). */
    void block(int left, int top, int[] size) { for (int i = 0; i < 4; i++) smoke(LARGE, left + dice.nextInt(Math.max(1, size[0])), top + dice.nextInt(Math.max(1, size[1]))); }
    /** B0x403050: a star in the middle half of a picture. */
    void star(int cx, int cy, int width, int height) { int i = add(STAR, cx - width / 4 + dice.nextInt(Math.max(1, width / 2)), cy - height / 4 + dice.nextInt(Math.max(1, height / 2)), 0); if (i >= 0) { vy[i] = 0; life[i] = 72; } }
    /** B0x410260: an explosion throws 170 red dots around. */
    void explosion(float px, float py) {
        for (int n = 0; n < 170; n++) { int i = add(RED, (int) px, (int) py, 3); if (i < 0) return; double a = Math.toRadians(dice.nextInt(360)); float v = (dice.nextInt(700) + 100) * .005f; vx[i] = (float) (v * Math.cos(a)); vy[i] = (float) (v * Math.sin(a)); }
    }
    /** B0x40f110, B0x40f1d0, B0x40f2a0, B0x40f370: what a flying shot leaves behind. */
    void trail(String effect, float sx, float sy, float angle, float speed, int count) {
        String[] p = effect.toUpperCase(java.util.Locale.ROOT).split(","); String kind = p[0].trim(); int many = 1, w = 16, h = 16;
        try { if (p.length > 1) many = Integer.parseInt(p[1].trim()); if (p.length > 2) w = Integer.parseInt(p[2].trim()); if (p.length > 3) h = Integer.parseInt(p[3].trim()); } catch (NumberFormatException e) { return; }
        double a = Math.toRadians(angle); float fx = (float) (speed * Math.cos(a)), fy = (float) (speed * Math.sin(a)); int t = kind.equals("RED_PARTICLES") ? RED : kind.equals("BLUE_PARTICLES") ? BLUE : kind.equals("GREEN_PARTICLES") ? GREEN : 0;
        if (t != 0) for (int n = 0; n < Math.min(many, 20); n++) { int i = add(t, (int) sx + dice.nextInt(16), (int) sy + dice.nextInt(16), 3); if (i >= 0) { vx[i] = fx * .125f; vy[i] = fy * .125f; } }
        else if (kind.equals("WHITE_PARTICLES") && (count & 3) == 0) { w = Math.max(1, w); h = Math.max(1, h); for (int n = 0; n < Math.min(many, 20); n++) smoke(SMALL, sx + dice.nextInt(2 * w) - w, sy + dice.nextInt(2 * h) - h, 0); }
    }
    /** B0x40de30 */
    void points(float at, float above, int v) {
        if (v == 0) return; for (int i = 0; i < FLOATS; i++) if (points[i] == 0) { points[i] = v; px[i] = (int) at; py[i] = (int) above; pvx[i] = dice.nextInt(6) - 3; pvy[i] = (i & 1) != 0 ? -2 : -3; age[i] = 0; return; }
    }
    /** One tick; "wet" has the kind of water of every cell, "solid" bit 1 of the rocks. */
    void step(long tick, byte[] cells, byte[] water, int[] wet) {
        if ((tick & 3) == 0 && wet.length > 0) { int c = wet[dice.nextInt(wet.length)], k = water[c]; if (k >= 1 && k <= 3) add(k, c % Bd2World.COLUMNS * 16, c / Bd2World.COLUMNS * 16, 0); }
        for (int i = 0; i < SIZE; i++) { int t = type[i]; if (t == 0) continue; x[i] += vx[i]; y[i] += vy[i]; boolean end = false;
            if (t <= 3) { int at = Math.max(0, Math.min(34, (int) y[i] / 16)) * Bd2World.COLUMNS + Math.max(0, Math.min(49, (int) x[i] / 16)); if ((cells[at] & 1) != 0 || water[at] == 0) end = true; else if (--wait[i] == 0) { wait[i] = 2; vy[i] = -3; end = ++frame[i] > 20; } else vy[i] = 0; }
            else if (t <= 6) { if (--wait[i] == 0) { wait[i] = 2; end = ++frame[i] > 20; } }
            else { frame[i] = Math.max(0, t == STAR ? 6 - life[i] / 12 : 5 - (life[i] >> 3)); if (life[i] != 0) life[i]--; }
            if (--life[i] <= 0 || end) type[i] = 0; }
        for (int i = 0; i < FLOATS; i++) { if (points[i] == 0) continue; px[i] += pvx[i]; py[i] += pvy[i]; if (++age[i] > 10) { pvy[i]++; age[i] = 0; } if (px[i] < 0 || px[i] > 799 || py[i] < 0 || py[i] > 599) points[i] = 0; }
    }
}
