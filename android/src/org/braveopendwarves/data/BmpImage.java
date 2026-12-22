package org.braveopendwarves.data;

import java.io.IOException;

/** Uncompressed 8, 24 and 32 bit Windows bitmaps of the later games; magenta is transparent. */
public final class BmpImage {
    public final int width, height; public final int[] argb;
    private BmpImage(int w, int h, int[] p) { width = w; height = h; argb = p; }
    /** Some ".bmp" files of Brave Dwarves 2 hold a JPEG picture. */
    public static boolean jpeg(byte[] b) { return b.length > 3 && (b[0] & 255) == 0xff && (b[1] & 255) == 0xd8; }
    /** Width and height of a bitmap or of a JPEG under the name of one, without decoding it. */
    public static int[] size(byte[] b) throws IOException {
        if (b.length > 26 && b[0] == 'B' && b[1] == 'M') return new int[]{GogArchive.le32(b, 18), Math.abs(GogArchive.le32(b, 22))};
        if (jpeg(b)) for (int p = 2; p + 9 < b.length && (b[p] & 255) == 0xff; ) {
            int m = b[p + 1] & 255; if (m == 0xff) { p++; continue; }
            if (m >= 0xc0 && m <= 0xcf && m != 0xc4 && m != 0xc8 && m != 0xcc) return new int[]{(b[p + 7] & 255) << 8 | b[p + 8] & 255, (b[p + 5] & 255) << 8 | b[p + 6] & 255};
            p += 2 + ((b[p + 2] & 255) << 8 | b[p + 3] & 255);
        }
        throw new IOException("Nieznany rozmiar obrazu");
    }
    /** The brightness of a second picture of the same size becomes the opacity. */
    public BmpImage withMask(BmpImage mask) throws IOException {
        if (mask.width != width || mask.height != height) throw new IOException("Maska BMP innego rozmiaru");
        int[] p = new int[argb.length]; for (int i = 0; i < p.length; i++) { int m = mask.argb[i]; p[i] = argb[i] & 0xffffff | ((m >> 16 & 255) * 77 + (m >> 8 & 255) * 150 + (m & 255) * 29 >> 8) << 24; }
        return new BmpImage(width, height, p);
    }
    /** Black pixels become transparent. */
    public BmpImage withoutBlack() { int[] p = argb.clone(); for (int i = 0; i < p.length; i++) if ((p[i] & 0xffffff) == 0) p[i] = 0; return new BmpImage(width, height, p); }
    public static BmpImage decode(byte[] b, boolean transparent) throws IOException {
        if (b.length < 54 || b[0] != 'B' || b[1] != 'M') throw new IOException("Nieobslugiwany BMP");
        int data = GogArchive.le32(b, 10), header = GogArchive.le32(b, 14), w = GogArchive.le32(b, 18), h = GogArchive.le32(b, 22), bits = GogArchive.le16(b, 28), colours = GogArchive.le32(b, 46);
        boolean down = h < 0; if (down) h = -h;
        if (header < 40 || header > 124 || w < 1 || h < 1 || w > 4096 || h > 4096 || bits != 8 && bits != 24 && bits != 32 || GogArchive.le32(b, 30) != 0) throw new IOException("Nieobslugiwany BMP");
        int row = (w * bits / 8 + 3) & ~3, table = 14 + header;
        if (colours == 0) colours = 256;
        if (data < table || (long) data + (long) row * h > b.length || bits == 8 && (colours < 0 || colours > 256 || table + colours * 4 > b.length)) throw new IOException("Urwany BMP");
        int[] out = new int[w * h];
        for (int y = 0; y < h; y++) {
            int p = data + (down ? y : h - 1 - y) * row;
            for (int x = 0; x < w; x++) {
                int q;
                if (bits > 8) q = p + x * (bits / 8); else { int index = b[p + x] & 255; if (index >= colours) { out[y * w + x] = 0xff000000; continue; } q = table + index * 4; } // Windows shows colours beyond the palette black
                int blue = b[q] & 255, green = b[q + 1] & 255, red = b[q + 2] & 255;
                boolean key = transparent && red >= 250 && green <= 4 && blue >= 250; // 252,2,252 and 255,0,255 both occur
                out[y * w + x] = key ? 0 : 0xff000000 | red << 16 | green << 8 | blue;
            }
        }
        return new BmpImage(w, h, out);
    }
}
