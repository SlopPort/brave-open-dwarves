package org.braveopendwarves.data;

/** U-17, U-18: on-screen buttons over the 960x540 picture. Nothing here comes from the EXE. */
public final class TouchControls {
    public static final int WIDTH = 960, HEIGHT = 540;
    public enum Button { LEFT, RIGHT, UP, DOWN, JUMP, FIRE, PAUSE, SPELL }
    /** Centre x, centre y and radius at size 100; x of the movement keys counts from the left edge, of the action keys from the right. */
    private static final int[][] PLACE = {{58, 412, 46}, {222, 412, 46}, {140, 352, 46}, {140, 476, 46}, {186, 462, 52}, {66, 402, 56}, {42, 104, 26}, {42, 44, 32}};
    private int size = 100, opacity = 45;
    private boolean mirrored;
    /** M-06: solid white outlines instead of the chosen visibility. */
    public boolean contrast;
    public static final int MAX_SIZE = 150;

    public int size() { return size; }
    public int opacity() { return opacity; }
    public boolean mirrored() { return mirrored; }
    public void set(int size, int opacity, boolean mirrored) {
        this.size = Math.max(70, Math.min(MAX_SIZE, size)); this.opacity = Math.max(10, Math.min(100, opacity)); this.mirrored = mirrored;
    }

    private static boolean fixed(Button b) { return b == Button.PAUSE || b == Button.SPELL; }
    public float radius(Button b) { return PLACE[b.ordinal()][2] * (fixed(b) ? 1 : size / 100f); }
    public float x(Button b) {
        if (b == Button.SPELL) return PLACE[b.ordinal()][0];
        if (b == Button.PAUSE) return WIDTH - PLACE[b.ordinal()][0];
        float inset = PLACE[b.ordinal()][0] * size / 100f;
        return b.ordinal() <= Button.DOWN.ordinal() != mirrored ? inset : WIDTH - (mirrored ? mirrorInset(b) : inset);
    }
    /** With swapped sides the cross keeps left on the left and the action keys keep fire at the edge. */
    private float mirrorInset(Button b) { return (b == Button.LEFT ? PLACE[Button.RIGHT.ordinal()][0] : b == Button.RIGHT ? PLACE[Button.LEFT.ordinal()][0] : PLACE[b.ordinal()][0]) * size / 100f; }
    public float y(Button b) { return fixed(b) ? PLACE[b.ordinal()][1] : HEIGHT - (HEIGHT - PLACE[b.ordinal()][1]) * size / 100f; }

    /** The nearest button whose circle, widened a little for fingers, holds the point; null for none. */
    public Button at(float x, float y) {
        Button found = null; float best = Float.MAX_VALUE;
        for (Button b : Button.values()) {
            float dx = x - x(b), dy = y - y(b), reach = radius(b) * 1.2f, d = dx * dx + dy * dy;
            if (d <= reach * reach && d < best) { best = d; found = b; }
        }
        return found;
    }

    public static final int PANEL_X = (WIDTH - 384) / 2, PANEL_Y = (HEIGHT - 285) / 2;
    /** The book of Back for Treasures, T0x40e590: its picture is 508x372, the columns are 89, 137 and 92 px apart. */
    public static final int BOOK_X = (WIDTH - 508) / 2, BOOK_Y = (HEIGHT - 372) / 2;
    public static int bookX(int column) { return BOOK_X + 71 + column * 89 + (column > 1 ? 48 : 0) + (column > 2 ? 3 : 0); }
    public static int bookY(int row) { return BOOK_Y + 97 + row * 57; }
    public static int bookSpellAt(float x, float y) {
        for (int i = 0; i < 12; i++) if (Math.abs(x - bookX(i % 4) - 20) < 40 && Math.abs(y - bookY(i / 4) - 20) < 28) return i;
        return -1;
    }
    /** 0x422600: twelve 40 px pictures, 96 px and 60 px apart, from (31, 109) of the panel; -1 outside. */
    public static int spellAt(float x, float y) {
        float left = x - PANEL_X - 31 + 28, top = y - PANEL_Y - 109 + 10;
        if (left < 0 || top < 0) return -1;
        int column = (int) (left / 96), row = (int) (top / 60);
        return column < 4 && row < 3 ? row * 4 + column : -1;
    }
}
