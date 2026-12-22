package org.braveopendwarves.data;

import java.util.Random;

/** 0x41fe60 with the table 0x49f078, the same in Back for Treasures (T0x40f6a0, T0x4b8ab8): in 15 of 1000 frames a visible item begins to glint.
 * The star has six pictures of 50 ms each, and gems flicker between two brighter pictures meanwhile. */
public final class ItemSparkle {
    private static final int[] BRIGHT = {83, 68}; // 0x49ee60
    private final int[] picture, x, y; private final long[] until;
    private final Random random;

    public ItemSparkle(int items, long seed) { picture = new int[items]; x = new int[items]; y = new int[items]; until = new long[items]; java.util.Arrays.fill(picture, -1); random = new Random(seed); }

    /** Corners of the area in which the star may appear, or null. */
    private static int[] area(int type) {
        if (type >= 1 && type <= 6) return new int[]{8, 15, 26, 26};
        if (type == 7 || type == 8 || type == 60) return new int[]{1, 3, 26, 12};
        if (type == 52 || type == 53) return new int[]{13, 14, 14, 15};
        if (type == 54) return new int[]{12, 7, 14, 9};
        if (type >= 41 && type <= 43) return new int[]{8, 8, 24, 24};
        if (type >= 12 && type <= 17) return new int[]{24, 24, 26, 26};
        return type == 59 || type == 67 || type == 68 ? new int[]{12, 16, 24, 20} : null;
    }

    /** One drawn frame of a visible item at the given time; true while its star shows. */
    public boolean frame(int item, int type, long millis) {
        if (picture[item] >= 0) {
            if (until[item] < millis && ++picture[item] == 6) picture[item] = -1; else if (until[item] < millis) until[item] = millis + 50;
            return picture[item] >= 0;
        }
        if (random.nextInt(1000) >= 15) return false;
        int[] a = area(type); if (a == null) return false;
        x[item] = a[0] + random.nextInt(a[2] - a[0]) - 26; y[item] = a[1] + random.nextInt(a[3] - a[1]) - 26; picture[item] = 0; until[item] = millis + 50;
        return true;
    }
    /** Cell of the item sheet for a glinting item. */
    public int item(int type, int plain) { return type >= 1 && type <= 6 ? plain + BRIGHT[random.nextInt(2)] : plain; }
    public int star(int item) { return 20 + picture[item]; }
    public int starX(int item) { return x[item]; }
    public int starY(int item) { return y[item]; }
}
