package org.braveopendwarves.data;

import java.io.IOException;
import java.util.Arrays;

/** X-29: MO3 files of version 0, the packed IT and S3M songs of the later games. Format facts: the loader of OpenMPT, checked on all 24 files of both games. */
final class Mo3Module {
    private static final int NOTE_SHIFT = 12;
    private static final int[] PORTA = {0,1,4,8,16,32,64,96,128,255};
    private final byte[] file;
    private byte[] b;
    private int p;
    /** Commands that found no place in the pattern cell; for tests. */
    static int dropped;

    private Mo3Module(byte[] file) { this.file = file; }
    static boolean is(byte[] b) { return b.length > 8 && b[0] == 'M' && b[1] == 'O' && b[2] == '3'; }
    private static IOException broken() { return new IOException("Uszkodzony plik MO3"); }

    private int u8() throws IOException { if (p < 0 || p >= b.length) throw broken(); return b[p++] & 255; }
    private int u16() throws IOException { return u8() | u8() << 8; }
    private int s32() throws IOException { return u16() | u16() << 16; }
    private void text() throws IOException { while (u8() != 0) { } }

    private int source, control;
    private int bit() throws IOException {
        int d = control << 1, carry = d >> 8; d &= 255;
        if (d == 0) { if (source >= file.length) throw broken(); d = (file[source++] & 255) << 1 | 1; carry = d >> 8; d &= 255; }
        control = d; return carry;
    }
    private int number(int x) throws IOException { x++; do { if (x > 1 << 24) throw broken(); x = x << 1 | bit(); } while (bit() != 0); return x; }

    private void unpack() throws IOException {
        int size = GogArchive.le32(file, 4);
        if (file[3] != 0 || size < 424 || size > 1 << 22) throw new IOException("Nieobslugiwana odmiana MO3");
        b = new byte[size]; source = 9; b[0] = file[8]; int previous = 0;
        for (int at = 1; at < size; ) {
            if (bit() == 0) { if (source >= file.length) throw broken(); b[at++] = file[source++]; continue; }
            int length = number(0) - 3, back, extra = 0;
            if (length < 0) { back = previous; length++; }
            else { if (source >= file.length) throw broken(); back = ~(length << 8 | file[source++] & 255); length = 0; extra = 1 + (back < -1280 ? 1 : 0) + (back < -32000 ? 1 : 0); previous = back; }
            length = length << 1 | bit(); length = length << 1 | bit();
            if (length == 0) length = number(0) + 2;
            length += extra;
            if (length <= 0 || length > size - at || back >= 0 || at + back < 0) throw broken();
            for (; length > 0; length--, at++) b[at] = b[at + back];
        }
    }

    static ItModule read(byte[] file) throws IOException { return new Mo3Module(file).module(); }

    private ItModule module() throws IOException {
        unpack(); text(); text();
        int channels = u8(), orderCount = u16(); u16();
        int patternCount = u16(), trackCount = u16(), instrumentCount = u16(), sampleCount = u16(), speed = u8(), tempo = u8(), flags = s32(), global = u8(), separation = u8(), mixing = (byte) u8();
        boolean it = (flags & 0x100) != 0, own = (flags & 0x200) != 0;
        if (!it && (flags & 2) == 0 || channels < 1 || channels > ItModule.CHANNELS || orderCount > 256 || patternCount > 255 || instrumentCount > 255 || sampleCount > 255) throw new IOException("Nieobslugiwana odmiana MO3");
        ItModule m = new ItModule((flags & 1) != 0, (flags & 0x800) == 0, it ? Math.min(128, global) : Math.min(64, global) * 2, Math.max(1, Math.min(128, mixing < 0 ? mixing + 52 : (int) Math.exp(mixing * 3.1 / 20) + 51)),
            speed == 0 ? 6 : speed, tempo == 0 ? 125 : Math.max(32, tempo), separation == 0 ? 128 : Math.min(128, separation), orderCount, own ? instrumentCount : sampleCount, sampleCount, patternCount);
        for (int i = 0; i < 64; i++) { int volume = u8(); m.channelVolume[i] = it ? Math.min(64, volume) : 64; } // S3M has none and leaves zeros
        for (int i = 0; i < 64; i++) { int pan = u8(); m.channelPan[i] = pan == 127 ? 32 : pan == 255 ? 64 : pan / 4; }
        p += 16 + 256;
        for (int i = 0; i < orderCount; i++) m.orders[i] = u8();
        int[] track = new int[patternCount * channels], rows = new int[patternCount];
        for (int i = 0; i < track.length; i++) track[i] = u16();
        for (int i = 0; i < patternCount; i++) { rows[i] = u16(); if (rows[i] < 1 || rows[i] > 1024) throw broken(); }
        int[] at = new int[trackCount];
        for (int i = 0; i < trackCount; i++) { int length = s32(); at[i] = p; if (length < 0 || length > b.length - p) throw broken(); p += length; }
        int after = p;
        for (int i = 0; i < patternCount; i++) {
            ItModule.Pattern pattern = m.patterns[i] = new ItModule.Pattern(); pattern.rows = rows[i]; pattern.cells = new byte[rows[i] * ItModule.CHANNELS * 5];
            for (int c = 0; c < channels; c++) if (track[i * channels + c] < trackCount) { p = at[track[i * channels + c]]; track(pattern, c, it); }
        }
        p = after;
        for (int i = 0; i < instrumentCount; i++) { text(); int start = p; if (own) m.instruments[i] = instrument(start); p = start + 826; if (p > b.length) throw broken(); }
        int data = source;
        for (int i = 0; i < sampleCount; i++) {
            text(); int start = p; p += 35; int size = s32(); p = start;
            if (size < 0 || size > file.length - data) throw broken();
            m.samples[i] = sample(start, data, size, (flags & 1) != 0, it); data += size; p = start + 41;
            if (!own) { ItModule.Instrument one = m.instruments[i] = new ItModule.Instrument(); one.globalVolume = 128; one.envelopeTick = one.envelopeValue = new int[0]; for (int n = 0; n < 120; n++) { one.note[n] = n; one.sample[n] = i + 1; } }
        }
        return m;
    }

    private void track(ItModule.Pattern pattern, int channel, boolean it) throws IOException {
        for (int row = 0; ; ) {
            int head = u8(); if (head == 0) return;
            int note = 0, instrument = 0, column = 0, command = 0, parameter = 0;
            for (int k = head & 15; k > 0; k--) {
                int code = u8(), value = u8(), effect = 0, fits = -1;
                switch (code) {
                    case 0x01: note = value < 120 ? Math.min(120, value + 1 + (it ? 0 : NOTE_SHIFT)) : value == 255 ? ItModule.OFF : value == 254 ? ItModule.CUT : 253; continue;
                    case 0x02: instrument = value + 1; continue;
                    case 0x03: effect = 10; break;
                    case 0x06: effect = 7; for (int i = 0; i < PORTA.length; i++) if (PORTA[i] == value) fits = 193 + i; break;
                    case 0x07: effect = 8; if (value < 10) fits = 203 + value; break;
                    case 0x0A: effect = 18; break;
                    case 0x0B: effect = 24; if ((value & 3) == 0) fits = 128 + value / 4; else if (value == 255) fits = 192; break;
                    case 0x0C: effect = 15; break;
                    case 0x0E: effect = 2; break;
                    case 0x0F: fits = Math.min(64, value); break;
                    case 0x10: effect = 3; if (!it) value = (value >> 4) * 10 + (value & 15); break;
                    case 0x12: effect = value < 32 ? 1 : 20; break;
                    case 0x16: effect = 22; if (!it) value *= 2; break;
                    case 0x21: effect = 1; break;
                    case 0x22: effect = command == 7 ? 12 : command == 8 ? 11 : 4; if (command == 7 || command == 8) command = 0; break;
                    case 0x23: effect = 5; break;
                    case 0x24: effect = 6; break;
                    case 0x25: effect = 9; break;
                    case 0x26: effect = 17; break;
                    case 0x27: effect = 21; break;
                    case 0x28: effect = 13; break;
                    case 0x29: effect = 14; break;
                    case 0x2A: effect = 16; break;
                    case 0x2B: effect = 19; break;
                    case 0x2C: effect = 20; break;
                    case 0x2D: effect = 23; break;
                    case 0x2E: effect = 25; break;
                    default: throw new IOException("Nieobslugiwany efekt MO3 " + Integer.toHexString(code));
                }
                if (fits >= 0 && column == 0) column = fits + 1;
                else if (effect != 0 && command == 0) { command = effect; parameter = value; }
                else dropped++;
            }
            for (int n = head >> 4; n > 0; n--, row++) {
                if (row >= pattern.rows) continue;
                int cell = (row * ItModule.CHANNELS + channel) * 5;
                pattern.cells[cell] = (byte) note; pattern.cells[cell + 1] = (byte) instrument; pattern.cells[cell + 2] = (byte) column; pattern.cells[cell + 3] = (byte) command; pattern.cells[cell + 4] = (byte) parameter;
            }
        }
    }

    private ItModule.Instrument instrument(int start) throws IOException {
        ItModule.Instrument r = new ItModule.Instrument();
        p = start + 4;
        for (int i = 0; i < 120; i++) { r.note[i] = Math.min(119, u16()); r.sample[i] = u16() + 1 & 0xffff; }
        r.envelope = (b[start + 484] & 1) != 0; r.envelopeSustain = (b[start + 484] & 2) != 0; r.envelopeLoop = (b[start + 484] & 4) != 0;
        int[][] nodes = envelope(start + 484, false); r.envelopeTick = nodes[0]; r.envelopeValue = nodes[1]; int last = Math.max(0, nodes[0].length - 1); if (nodes[0].length == 0) r.envelope = false;
        r.sustainBegin = Math.min(last, b[start + 486] & 255); r.sustainEnd = Math.min(last, b[start + 487] & 255); r.loopBegin = Math.min(last, b[start + 488] & 255); r.loopEnd = Math.min(last, b[start + 489] & 255);
        nodes = envelope(start + 590, true);
        if ((b[start + 590] & 1) != 0 && nodes[0].length > 0) {
            r.panTick = nodes[0]; r.panValue = nodes[1]; last = nodes[0].length - 1;
            r.panSustain = (b[start + 590] & 2) != 0; r.panLoop = (b[start + 590] & 4) != 0;
            r.panSustainBegin = Math.min(last, b[start + 592] & 255); r.panSustainEnd = Math.min(last, b[start + 593] & 255); r.panLoopBegin = Math.min(last, b[start + 594] & 255); r.panLoopEnd = Math.min(last, b[start + 595] & 255);
        }
        p = start + 806; r.fadeout = u16(); p = start + 812; r.globalVolume = Math.min(128, u8()); int pan = u16(); if (pan <= 256) r.pan = pan / 4;
        r.nna = u8(); r.pps = (byte) u8(); r.ppc = u8(); r.dct = u8(); r.dca = u8();
        return r;
    }
    private int[][] envelope(int start, boolean pan) throws IOException {
        p = start + 1; int count = Math.min(25, u8()); p = start + 6; int[] tick = new int[count], value = new int[count];
        for (int i = 0; i < count; i++) { tick[i] = (short) u16(); value[i] = Math.max(0, Math.min(64, (short) u16())); if (i > 0 && tick[i] <= tick[i - 1]) tick[i] = tick[i - 1] + 1; }
        return new int[][]{tick, value};
    }

    private ItModule.Sample sample(int start, int data, int size, boolean linear, boolean it) throws IOException {
        ItModule.Sample r = new ItModule.Sample();
        int pitch = s32(); u8(); r.volume = Math.min(64, u8()); int pan = u16(); if (pan <= 256) r.pan = pan / 4;
        int length = s32(), begin = s32(), end = s32(), flags = u16(); p += 4; r.globalVolume = it ? Math.min(64, u8()) : 64; p = start + 39; int delay = u16();
        r.c5speed = linear ? (int) Math.round(8363 * Math.pow(2, (pitch + 1408) / 1536.0)) : pitch;
        if (length == 0 || size == 0) return r;
        if (length < 0 || length > 1 << 24 || length > size * 64L + 4608 || r.c5speed <= 0 || (flags & 0x400) != 0) throw new IOException("Nieobslugiwana probka MO3");
        short[] raw = new short[length]; byte[] packed = Arrays.copyOfRange(file, data, data + size);
        switch (flags & 0xf000) {
            case 0x0000: for (int i = 0; i < length; i++) raw[i] = (flags & 1) != 0 ? 2 * i + 1 < size ? (short) (packed[2 * i] & 255 | packed[2 * i + 1] << 8) : 0 : i < size ? (short) (packed[i] << 8) : 0; break;
            case 0x1000: { short[] all = Mp3Sample.decode(packed); int skip = delay / 2; if (skip < all.length) System.arraycopy(all, skip, raw, 0, Math.min(length, all.length - skip)); break; }
            case 0x2000: case 0x4000: delta(packed, raw, (flags & 1) != 0, (flags & 0x4000) != 0); break;
            default: throw new IOException("Nieobslugiwana probka MO3");
        }
        r.fill(raw, (flags & 0x30) != 0 && begin >= 0 && end > begin && end <= length, (flags & 0x20) != 0, begin, end);
        return r;
    }

    /** Lossless samples: differences of changing width, or differences from a straight-line guess. */
    private static void delta(byte[] in, short[] out, boolean wide, boolean guess) throws IOException {
        int width = wide ? 8 : 4, most = wide ? 32767 : 127, previous = 0, expected = 0, at = 0, total = in.length * 8;
        for (int n = 0; n < out.length; n++) {
            int value = 0, more;
            do {
                int count = wide && width < 5 ? 2 : 1;
                if (at + count + 1 > total) return; // the rest stays silent
                for (; count > 0; count--, at++) value = value << 1 | in[at >> 3] >> 7 - (at & 7) & 1;
                more = in[at >> 3] >> 7 - (at & 7) & 1; at++;
            } while (more != 0);
            if (at + width > total) return;
            for (int i = 0; i < width; i++, at++) value = value << 1 | in[at >> 3] >> 7 - (at & 7) & 1;
            int top = value < 4 ? 1 : Math.min(wide ? 15 : 7, 31 - Integer.numberOfLeadingZeros(value));
            width = width + top >> 1;
            int change = (value & 1) != 0 ? value >> 1 : ~(value >> 1);
            int sample = (guess ? expected : previous) + change; sample = wide ? (short) sample : (byte) sample;
            if (guess) expected = Math.max(-most - 1, Math.min(most, 2 * sample + (change >> 1) - previous));
            previous = sample; out[n] = (short) (wide ? sample : sample << 8);
        }
    }
}
