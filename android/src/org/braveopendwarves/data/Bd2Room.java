package org.braveopendwarves.data;

import java.io.IOException;
import java.nio.charset.Charset;

/** One 800x600 screen of Brave Dwarves 2; the layout was read from the 1363 screens of BD2.dat, see analysis/FORMAT-BD2.md. */
public final class Bd2Room {
    public static final int HEADER = 88, LIGHT = 24, ELEMENT = 60, CREATURE = 10, ITEM = 26, SOUND = 78, TAIL = 4;
    public static final class Element { public final String name; public final int x, y, order; Element(String n, int x, int y, int order) { name = n; this.x = x; this.y = y; this.order = order; } }
    /** Low byte: kind; bit 0x100 is set on about half of the creatures, its meaning is not settled. */
    public static final class Creature { public final int type, x, y, c, d; Creature(byte[] b, int p) { type = s16(b, p); x = s16(b, p + 2); y = s16(b, p + 4); c = s16(b, p + 6); d = s16(b, p + 8); } }
    public static final class Item { public final String name; public final int x, y, value; Item(String n, int x, int y, int value) { name = n; this.x = x; this.y = y; this.value = value; } }

    public final String background;
    public final int lights, sounds, tails;
    public final Element[] elements; public final Creature[] creatures; public final Item[] items;

    public Bd2Room(byte[] b) throws IOException {
        if (b.length < HEADER || b[0] != 'L' || b[1] != 'V' || b[2] != 'L' || b[3] != 0) throw new IOException("Nieprawidlowy ekran BD2");
        lights = count(b, 4); creatures = new Creature[count(b, 16)]; elements = new Element[count(b, 20)];
        items = new Item[count(b, 56)]; sounds = count(b, 60); tails = count(b, 64);
        background = text(b, 24, 32);
        long size = HEADER + (long) lights * LIGHT + (long) elements.length * ELEMENT + (long) creatures.length * CREATURE + (long) items.length * ITEM + (long) sounds * SOUND + (long) tails * TAIL;
        if (size != b.length) throw new IOException("Niezgodny rozmiar ekranu BD2");
        int p = HEADER + lights * LIGHT;
        for (int i = 0; i < elements.length; i++, p += ELEMENT) elements[i] = new Element(text(b, p, 32), GogArchive.le32(b, p + 32), GogArchive.le32(b, p + 36), GogArchive.le32(b, p + 44));
        for (int i = 0; i < creatures.length; i++, p += CREATURE) creatures[i] = new Creature(b, p);
        for (int i = 0; i < items.length; i++, p += ITEM) items[i] = new Item(text(b, p, 20), s16(b, p + 20), s16(b, p + 22), s16(b, p + 24));
    }
    private static int count(byte[] b, int p) throws IOException { int n = GogArchive.le32(b, p); if (n < 0 || n > 65535) throw new IOException("Nieprawidlowy licznik ekranu BD2"); return n; }
    private static int s16(byte[] b, int p) { return (short) GogArchive.le16(b, p); }
    private static String text(byte[] b, int p, int max) { int n = 0; while (n < max && b[p + n] != 0) n++; return new String(b, p, n, Charset.forName("windows-1252")); }
}
