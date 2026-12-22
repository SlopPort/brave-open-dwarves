package org.braveopendwarves.data;

import java.io.IOException;

/** Uncompressed 8 and 24 bit Windows bitmaps of the later games; magenta is transparent. */
public final class BmpImage {
    public final int width, height; public final int[] argb;
    private BmpImage(int w, int h, int[] p) { width = w; height = h; argb = p; }
    public static BmpImage decode(byte[] b, boolean transparent) throws IOException {
        if (b.length < 54 || b[0] != 'B' || b[1] != 'M') throw new IOException("Nieobslugiwany BMP");
        int data = GogArchive.le32(b, 10), header = GogArchive.le32(b, 14), w = GogArchive.le32(b, 18), h = GogArchive.le32(b, 22), bits = GogArchive.le16(b, 28), colours = GogArchive.le32(b, 46);
        boolean down = h < 0; if (down) h = -h;
        if (header < 40 || header > 124 || w < 1 || h < 1 || w > 4096 || h > 4096 || bits != 8 && bits != 24 || GogArchive.le32(b, 30) != 0) throw new IOException("Nieobslugiwany BMP");
        int row = (w * bits / 8 + 3) & ~3, table = 14 + header;
        if (colours == 0) colours = 256;
        if (data < table || (long) data + (long) row * h > b.length || bits == 8 && (colours < 0 || colours > 256 || table + colours * 4 > b.length)) throw new IOException("Urwany BMP");
        int[] out = new int[w * h];
        for (int y = 0; y < h; y++) {
            int p = data + (down ? y : h - 1 - y) * row;
            for (int x = 0; x < w; x++) {
                int q;
                if (bits == 24) q = p + x * 3; else { int index = b[p + x] & 255; if (index >= colours) throw new IOException("Kolor BMP poza paleta"); q = table + index * 4; }
                int blue = b[q] & 255, green = b[q + 1] & 255, red = b[q + 2] & 255;
                boolean key = transparent && red >= 250 && green <= 4 && blue >= 250; // 252,2,252 and 255,0,255 both occur
                out[y * w + x] = key ? 0 : 0xff000000 | red << 16 | green << 8 | blue;
            }
        }
        return new BmpImage(w, h, out);
    }
}
