package org.braveopendwarves.data;

import java.io.IOException;
import java.nio.charset.Charset;

/** One 800x600 screen of Brave Dwarves 2; the layout was read from the 1363 screens of BD2.dat, see analysis/FORMAT-BD2.md. */
public final class Bd2Room {
    public static final int HEADER = 88, LIGHT = 24, ELEMENT = 60, CREATURE = 10, ITEM = 26, SOUND = 78, TAIL = 4;
    /** Bits of an element. 4 is never set; TOP_STEP marks the highest step of a staircase, HIDDEN platforms appear on a jump. */
    public static final int SOLID = 1, DRAWN = 2, TOP_STEP = 8, MIRRORED = 16, BREAKABLE = 32, HIDDEN = 64;
    /** Screens are changed whole: the first number grows to the right, the second downwards. */
    public static final int WIDTH = 800, HEIGHT = 600;
    public static final class Element { public final String name; public final int x, y, flags, order; Element(String n, int x, int y, int flags, int order) { name = n; this.x = x; this.y = y; this.flags = flags; this.order = order; } }
    /** kind picks the way it flickers, corona is 0 or -1; both are not settled. */
    public static final class Light { public final int colour, x, y, radius, kind, corona; Light(byte[] b, int p) { colour = GogArchive.le32(b, p); x = GogArchive.le32(b, p + 4); y = GogArchive.le32(b, p + 8); radius = GogArchive.le32(b, p + 12); kind = GogArchive.le32(b, p + 16); corona = GogArchive.le32(b, p + 20); } }
    /** A sound of the place, repeated after a random time between two numbers of milliseconds. */
    public static final class Ambient { public final String name; public final int x, y, volume, least, most; Ambient(byte[] b, int p) { name = text(b, p, 64); x = s16(b, p + 64); y = s16(b, p + 66); volume = s16(b, p + 68); least = GogArchive.le32(b, p + 70); most = GogArchive.le32(b, p + 74); } }
    /** kind counts the lines of Monsters.ini from one; c is the health. Bit 0x100, set on about half of them, and d are not settled. */
    public static final class Creature { public final int type, kind, x, y, c, d; public final boolean marked; Creature(byte[] b, int p) { type = s16(b, p); kind = type & 255; marked = (type & 256) != 0; x = s16(b, p + 2); y = s16(b, p + 4); c = s16(b, p + 6); d = s16(b, p + 8); } }
    public static final class Item { public final String name; public final int x, y, value; Item(String n, int x, int y, int value) { name = n; this.x = x; this.y = y; this.value = value; } }

    public final String background;
    /** Colour of the darkness, 0xAARRGGBB. */
    public final int ambient;
    /** The land ends ten seconds after the last creature of this screen has died (B0x425db0). */
    public final boolean last;
    public final Light[] lights; public final Ambient[] sounds; public final int[] tails;
    public final Element[] elements; public final Creature[] creatures; public final Item[] items;

    public Bd2Room(byte[] b) throws IOException {
        if (b.length < HEADER || b[0] != 'L' || b[1] != 'V' || b[2] != 'L' || b[3] != 0) throw new IOException("Nieprawidlowy ekran BD2");
        lights = new Light[count(b, 4)]; ambient = GogArchive.le32(b, 8); last = GogArchive.le16(b, 68) == 1; creatures = new Creature[count(b, 16)]; elements = new Element[count(b, 20)];
        items = new Item[count(b, 56)]; sounds = new Ambient[count(b, 60)]; tails = new int[count(b, 64)];
        background = text(b, 24, 32);
        long size = HEADER + (long) lights.length * LIGHT + (long) elements.length * ELEMENT + (long) creatures.length * CREATURE + (long) items.length * ITEM + (long) sounds.length * SOUND + (long) tails.length * TAIL;
        if (size != b.length) throw new IOException("Niezgodny rozmiar ekranu BD2");
        int p = HEADER;
        for (int i = 0; i < lights.length; i++, p += LIGHT) lights[i] = new Light(b, p);
        for (int i = 0; i < elements.length; i++, p += ELEMENT) elements[i] = new Element(text(b, p, 32), GogArchive.le32(b, p + 32), GogArchive.le32(b, p + 36), GogArchive.le32(b, p + 40), GogArchive.le32(b, p + 44));
        for (int i = 0; i < creatures.length; i++, p += CREATURE) creatures[i] = new Creature(b, p);
        for (int i = 0; i < items.length; i++, p += ITEM) items[i] = new Item(text(b, p, 20), s16(b, p + 20), s16(b, p + 22), s16(b, p + 24));
        for (int i = 0; i < sounds.length; i++, p += SOUND) sounds[i] = new Ambient(b, p);
        for (int i = 0; i < tails.length; i++, p += TAIL) tails[i] = GogArchive.le32(b, p);
    }
    private static int count(byte[] b, int p) throws IOException { int n = GogArchive.le32(b, p); if (n < 0 || n > 65535) throw new IOException("Nieprawidlowy licznik ekranu BD2"); return n; }
    private static int s16(byte[] b, int p) { return (short) GogArchive.le16(b, p); }
    private static String text(byte[] b, int p, int max) { int n = 0; while (n < max && b[p + n] != 0) n++; return new String(b, p, n, Charset.forName("windows-1252")); }
}
