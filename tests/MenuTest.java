import java.io.*;
import java.util.*;
import org.braveopendwarves.data.*;

/** U-01, U-02, U-06..U-10: original fonts, TGA pictures, menu areas, help files and the ending. */
public class MenuTest {
    static void check(boolean ok, String name) { if (!ok) throw new AssertionError(name); System.out.println("PASS " + name); }
    static void refused(byte[] file, String name) { try { TgaImage.decode(file); } catch (IOException e) { System.out.println("PASS " + name); return; } throw new AssertionError(name); }
    public static void main(String[] args) throws Exception {
        byte[] tga = new byte[18 + 8]; tga[2] = 2; tga[12] = 2; tga[14] = 2; tga[16] = 16;
        tga[18] = 0x1f; tga[24] = 0; tga[25] = 0x7c; // bottom left blue, top right red
        TgaImage t = TgaImage.decode(tga);
        check(t.argb[2] == 0xff0000ff && t.argb[1] == 0xffff0000 && t.argb[0] == 0xff000000, "TGA 555 pixels, bottom row first");
        refused(Arrays.copyOf(tga, 25), "a cut TGA is refused"); byte[] deep = tga.clone(); deep[16] = 32; refused(deep, "another depth is refused");

        byte[] font = new byte[34 + 4096]; font[34 + 'A' * 16] = 0x60; font[34 + 'A' * 16 + 15] = 0x10;
        BitmapFont f = new BitmapFont(font, true, 1, -4), fixed = new BitmapFont(font, false, 1, 0);
        check(f.advance('A') == 4 && f.advance(' ') == 3 && fixed.advance('A') == 9 && f.lineHeight() == 12 && fixed.lineHeight() == 16, "glyph widths");
        int[] picture = new int[40 * 40];
        fixed.draw(picture, 40, 2, 3, "A\r\n<0xff0000>A".getBytes("US-ASCII"), 0xffffffff, 0xff000000);
        check(picture[3 * 40 + 3] == 0xffffffff && picture[4 * 40 + 5] == 0xff000000 && picture[19 * 40 + 3] == 0xffff0000 && picture[19 * 40 + 11] == 0, "text, shadow, new line and colour tag");

        check(MenuLayout.item(199, 100) == -1 && MenuLayout.item(200, 90) == 0 && MenuLayout.item(449, 389) == 5 && MenuLayout.item(300, 390) == -1, "menu lines");
check(MenuLayout.item(400, 130, GameKind.TREASURES) == 0 && MenuLayout.item(400, 311, GameKind.TREASURES) == 5 && MenuLayout.item(400, 313, GameKind.TREASURES) == -1 && MenuLayout.item(200, 90, GameKind.ONE) == 0, "menu lines of Back for Treasures");
        check(MenuLayout.hero(200, 300) == 1 && MenuLayout.hero(420, 300) == 2 && MenuLayout.hero(200, 100) == 0, "hero areas");

        HappyEnd e = new HappyEnd(5); int most = 0, sparks = 0; boolean ordered = true, faded = false;
        for (int i = 0; i < 6000; i++) {
            e.step(); int n = 0;
            for (HappyEnd.Gnome g : e.gnomes) if (g.active) { n++; if (g.x < -40 || g.x > 568 || g.y < 366 || g.y > 375 || g.frame > 3 || g.picture > 9) throw new AssertionError("gnome " + g.x + "," + g.y); }
            most = Math.max(most, n);
            int s = 0; for (HappyEnd.Spark p : e.sparks) if (p.type != 0) { s++; if (p.source() == null) faded = true; else if (p.source()[0] > 95) throw new AssertionError("spark column"); }
            sparks = Math.max(sparks, s);
        }
        check(most >= 15 && most <= 30 && sparks == 300, "dwarves and fireworks fill the ending: " + most);
        check(new HappyEnd(1).textY() == 200 && e.textY() == 200 - 500, "ending text rises one pixel in 12 ticks");

        try (GogArchive a = new GogArchive(new File(args[0]))) {
            check(TgaImage.decode(a.read("Data/Front.tga")).width == 640 && TgaImage.decode(a.read("Data/Menu/selectdwarf.tga")).height == 51, "original TGA pictures");
            for (String n : "cool standart small sign".split(" ")) new BitmapFont(a.read("Data/" + n + ".fnt"), true, 1, 0);
            for (int i = 0; i < 4; i++) if (a.read("Data/Help/help" + i + ".txt").length == 0 || PcxImage.decode(a.read("Data/Help/help" + i + ".pcx"), true).width > 640) throw new AssertionError("help " + i);
            for (int i = 1; i <= 10; i++) if (PcxImage.decode(a.read("Data/HappyEnd/Gnome" + i + ".pcx"), true).width != 320) throw new AssertionError("gnome " + i);
            check(a.read("Data/HappyEnd/HAPPYT.TXT").length > 100, "original fonts, help and ending files load");
        }
        System.out.println("MENU TESTS PASSED");
    }
}
