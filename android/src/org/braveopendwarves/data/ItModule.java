package org.braveopendwarves.data;

import java.io.IOException;

/** Reader of Impulse Tracker 2.14 modules, limited to what the seven tracks of the game use (S-09..S-12). */
public final class ItModule {
    public static final int CHANNELS = 64, OFF = 255, CUT = 254;

    public static final class Sample {
        public int globalVolume, volume, pan = -1, c5speed, loopStart, loopEnd;
        /** Loop end is exclusive; a ping-pong loop is unrolled, so every loop runs forwards. One guard value follows the data. */
        public boolean loop;
        public short[] data = new short[1];
        public int length;
        /** Takes over the values; a ping-pong loop is unrolled. */
        void fill(short[] raw, boolean loops, boolean bounce, int begin, int end) {
            int size = loops ? end : raw.length; bounce &= loops;
            data = new short[(bounce ? end + end - begin : size) + 1];
            System.arraycopy(raw, 0, data, 0, size);
            if (bounce) for (int i = 0; i < end - begin; i++) data[end + i] = raw[end - 1 - i];
            length = data.length - 1; loop = loops; loopStart = begin; loopEnd = length;
            if (loops) data[length] = data[begin];
        }
    }
    public static final class Instrument {
        public int nna, fadeout, pps, ppc, globalVolume, pan = -1;
        public final int[] sample = new int[120], note = new int[120];
        public boolean envelope, envelopeLoop, envelopeSustain;
        public int[] envelopeTick, envelopeValue;
        public int loopBegin, loopEnd, sustainBegin, sustainEnd;
        /** What a repeated note does to the older ones, and the envelope of the side; only read from MO3, the first game uses neither. */
        public int dct, dca, panLoopBegin, panLoopEnd, panSustainBegin, panSustainEnd;
        public boolean panLoop, panSustain;
        public int[] panTick, panValue;
    }
    public static final class Pattern {
        public int rows;
        /** Per row and channel: note+1 (0 none), instrument, volume column+1 (0 none), command, parameter. */
        public byte[] cells;
        public int get(int row, int channel, int field) { return cells[(row * CHANNELS + channel) * 5 + field] & 255; }
    }

    public final boolean linearSlides, oldEffects;
    public final int globalVolume, mixVolume, speed, tempo, separation;
    public final int[] orders, channelPan = new int[CHANNELS], channelVolume = new int[CHANNELS];
    public final Instrument[] instruments;
    public final Sample[] samples;
    public final Pattern[] patterns;

    private static int u8(byte[] b, int p) throws IOException { if (p < 0 || p >= b.length) throw new IOException("Uszkodzony plik IT"); return b[p] & 255; }
    private static int u16(byte[] b, int p) throws IOException { return u8(b, p) | u8(b, p + 1) << 8; }
    private static int s32(byte[] b, int p) throws IOException { return u16(b, p) | u16(b, p + 2) << 16; }
    private static void magic(byte[] b, int p, String text) throws IOException { for (int i = 0; i < 4; i++) if (u8(b, p + i) != text.charAt(i)) throw new IOException("Uszkodzony plik IT: brak " + text); }

    /** An IT file, or the packed MO3 form of the later games. */
    public static ItModule read(byte[] b) throws IOException { return Mo3Module.is(b) ? Mo3Module.read(b) : new ItModule(b); }

    ItModule(boolean linearSlides, boolean oldEffects, int globalVolume, int mixVolume, int speed, int tempo, int separation, int orderCount, int instrumentCount, int sampleCount, int patternCount) {
        this.linearSlides = linearSlides; this.oldEffects = oldEffects; this.globalVolume = globalVolume; this.mixVolume = mixVolume; this.speed = speed; this.tempo = tempo; this.separation = separation;
        orders = new int[orderCount]; instruments = new Instrument[instrumentCount]; samples = new Sample[sampleCount]; patterns = new Pattern[patternCount];
    }

    public ItModule(byte[] b) throws IOException {
        magic(b, 0, "IMPM");
        int orderCount = u16(b, 32), instrumentCount = u16(b, 34), sampleCount = u16(b, 36), patternCount = u16(b, 38), flags = u16(b, 44);
        if (u16(b, 42) < 0x200 || (flags & 4) == 0) throw new IOException("Nieobslugiwana odmiana IT");
        if (orderCount > 256 || instrumentCount > 255 || sampleCount > 255 || patternCount > 255) throw new IOException("Uszkodzony plik IT");
        linearSlides = (flags & 8) != 0; oldEffects = (flags & 16) != 0;
        globalVolume = Math.min(128, u8(b, 48)); mixVolume = Math.min(128, u8(b, 49)); speed = Math.max(1, u8(b, 50)); tempo = Math.max(32, u8(b, 51)); separation = Math.min(128, u8(b, 52));
        for (int i = 0; i < CHANNELS; i++) { channelPan[i] = u8(b, 64 + i); channelVolume[i] = Math.min(64, u8(b, 128 + i)); }
        orders = new int[orderCount];
        for (int i = 0; i < orderCount; i++) orders[i] = u8(b, 192 + i);
        int p = 192 + orderCount;
        instruments = new Instrument[instrumentCount]; for (int i = 0; i < instrumentCount; i++, p += 4) instruments[i] = instrument(b, s32(b, p));
        samples = new Sample[sampleCount]; for (int i = 0; i < sampleCount; i++, p += 4) samples[i] = sample(b, s32(b, p));
        patterns = new Pattern[patternCount]; for (int i = 0; i < patternCount; i++, p += 4) patterns[i] = pattern(b, s32(b, p));
    }

    private static Instrument instrument(byte[] b, int p) throws IOException {
        magic(b, p, "IMPI");
        Instrument r = new Instrument();
        r.nna = u8(b, p + 17); r.fadeout = u16(b, p + 20); r.pps = (byte) u8(b, p + 22); r.ppc = u8(b, p + 23); r.globalVolume = Math.min(128, u8(b, p + 24));
        int pan = u8(b, p + 25); if ((pan & 128) == 0) r.pan = Math.min(64, pan);
        for (int i = 0; i < 120; i++) { r.note[i] = Math.min(119, u8(b, p + 64 + i * 2)); r.sample[i] = u8(b, p + 65 + i * 2); }
        int e = p + 0x130, flags = u8(b, e), count = Math.min(25, u8(b, e + 1));
        r.envelope = (flags & 1) != 0 && count > 0; r.envelopeLoop = (flags & 2) != 0; r.envelopeSustain = (flags & 4) != 0;
        r.loopBegin = Math.min(Math.max(0, count - 1), u8(b, e + 2)); r.loopEnd = Math.min(Math.max(0, count - 1), u8(b, e + 3));
        r.sustainBegin = Math.min(Math.max(0, count - 1), u8(b, e + 4)); r.sustainEnd = Math.min(Math.max(0, count - 1), u8(b, e + 5));
        r.envelopeTick = new int[count]; r.envelopeValue = new int[count];
        for (int i = 0; i < count; i++) { r.envelopeValue[i] = Math.min(64, u8(b, e + 6 + i * 3)); r.envelopeTick[i] = u16(b, e + 7 + i * 3); if (i > 0 && r.envelopeTick[i] <= r.envelopeTick[i - 1]) throw new IOException("Uszkodzona obwiednia IT"); }
        return r;
    }

    private static Sample sample(byte[] b, int p) throws IOException {
        magic(b, p, "IMPS");
        Sample r = new Sample();
        int flags = u8(b, p + 18), convert = u8(b, p + 46), length = s32(b, p + 48), start = s32(b, p + 72);
        r.globalVolume = Math.min(64, u8(b, p + 17)); r.volume = Math.min(64, u8(b, p + 19));
        int pan = u8(b, p + 47); if ((pan & 128) != 0) r.pan = Math.min(64, pan & 127);
        r.c5speed = s32(b, p + 60);
        if ((flags & 1) == 0 || length == 0) return r;
        if (length < 0 || length > 1 << 24 || (flags & 4) != 0 || r.c5speed <= 0) throw new IOException("Nieobslugiwana probka IT");
        boolean wide = (flags & 2) != 0;
        int begin = s32(b, p + 52), end = s32(b, p + 56);
        boolean loop = (flags & 16) != 0 && begin >= 0 && end > begin && end <= length, bounce = loop && (flags & 64) != 0;
        short[] raw = (flags & 8) != 0 ? unpack(b, start, length, wide, (convert & 4) != 0) : plain(b, start, length, wide, (convert & 1) != 0);
        r.fill(raw, loop, bounce, begin, end);
        return r;
    }

    private static short[] plain(byte[] b, int p, int length, boolean wide, boolean signed) throws IOException {
        short[] out = new short[length];
        for (int i = 0; i < length; i++) out[i] = (short) ((wide ? u16(b, p + i * 2) : u8(b, p + i) << 8) ^ (signed ? 0 : 0x8000));
        return out;
    }

    /** IT214 / IT215 packing: blocks of 0x8000 bytes of output, variable width delta values. */
    static short[] unpack(byte[] b, int p, int length, boolean wide, boolean twice) throws IOException {
        short[] out = new short[length];
        int full = wide ? 17 : 9, block = wide ? 0x4000 : 0x8000, field = wide ? 4 : 3, span = wide ? 16 : 8;
        for (int done = 0; done < length; ) {
            int size = u16(b, p), end = p + 2 + size; p += 2;
            if (end > b.length) throw new IOException("Uszkodzona probka IT");
            int width = full, first = 0, second = 0, bits = 0, have = 0;
            for (int left = Math.min(block, length - done); left > 0; ) {
                while (have < width) { if (p >= end) throw new IOException("Uszkodzona probka IT"); bits |= (b[p++] & 255) << have; have += 8; }
                int value = bits & (1 << width) - 1; bits >>>= width; have -= width;
                if (width < 7) {
                    if (value == 1 << width - 1) {
                        while (have < field) { if (p >= end) throw new IOException("Uszkodzona probka IT"); bits |= (b[p++] & 255) << have; have += 8; }
                        int next = (bits & (1 << field) - 1) + 1; bits >>>= field; have -= field;
                        width = next < width ? next : next + 1; continue;
                    }
                } else if (width < full) {
                    int border = ((1 << span) - 1 >> full - width) - span / 2;
                    if (value > border && value <= border + span) { value -= border; width = value < width ? value : value + 1; continue; }
                } else if ((value & 1 << span) != 0) {
                    width = value + 1 & 255;
                    if (width == 0 || width > full) throw new IOException("Uszkodzona probka IT");
                    continue;
                }
                int shift = 32 - Math.min(width, span), delta = value << shift >> shift;
                first += delta; second += first;
                int sample = twice ? second : first;
                out[done++] = (short) (wide ? sample : sample << 8); left--;
            }
            p = end;
        }
        return out;
    }

    private static Pattern pattern(byte[] b, int p) throws IOException {
        Pattern r = new Pattern(); r.rows = 64;
        if (p != 0) { r.rows = u16(b, p + 2); if (r.rows < 1 || r.rows > 256) throw new IOException("Uszkodzony wzorzec IT"); }
        r.cells = new byte[r.rows * CHANNELS * 5];
        if (p == 0) return r;
        int end = p + 8 + u16(b, p); p += 8;
        int[] masks = new int[CHANNELS]; byte[] last = new byte[CHANNELS * 5];
        for (int row = 0; row < r.rows; ) {
            if (p >= end) throw new IOException("Uszkodzony wzorzec IT");
            int head = u8(b, p++);
            if (head == 0) { row++; continue; }
            int channel = head - 1 & 63, cell = (row * CHANNELS + channel) * 5, old = channel * 5;
            if ((head & 128) != 0) masks[channel] = u8(b, p++);
            int mask = masks[channel];
            if ((mask & 1) != 0) { int note = u8(b, p++); last[old] = (byte) (note < 120 ? note + 1 : note == OFF ? OFF : note == CUT ? CUT : 253); }
            if ((mask & 2) != 0) last[old + 1] = (byte) u8(b, p++);
            if ((mask & 4) != 0) last[old + 2] = (byte) (u8(b, p++) + 1);
            if ((mask & 8) != 0) { last[old + 3] = (byte) u8(b, p++); last[old + 4] = (byte) u8(b, p++); }
            if ((mask & 0x11) != 0) r.cells[cell] = last[old];
            if ((mask & 0x22) != 0) r.cells[cell + 1] = last[old + 1];
            if ((mask & 0x44) != 0) r.cells[cell + 2] = last[old + 2];
            if ((mask & 0x88) != 0) { r.cells[cell + 3] = last[old + 3]; r.cells[cell + 4] = last[old + 4]; }
        }
        return r;
    }
}
