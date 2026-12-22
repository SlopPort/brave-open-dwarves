package org.braveopendwarves.data;

/** Plays an ItModule into 16-bit stereo. Commands A B C D G M O T V W X, set volume and set pan are the ones the game's tracks use (S-14).
 * Compared with the game's own mpp.dll in analysis/MUSIC-S14-2026-12-22.md. */
public final class ItPlayer {
    /** Level of mpp.dll relative to this mixer, measured on all seven tracks. */
    public static final float ORIGINAL_GAIN = .4f;
    private static final int VOICES = 96, RAMP = 128;

    private static final class Voice {
        ItModule.Sample sample; ItModule.Instrument instrument;
        double position; double step;
        float left, right, targetLeft, targetRight; int ramp;
        int note, volume, pan, channelVolume, fade, envelope, side; boolean released, fading, dying; int next = -1;
        void copy(Voice o) {
            sample = o.sample; instrument = o.instrument; position = o.position; step = o.step; left = o.left; right = o.right; targetLeft = o.targetLeft; targetRight = o.targetRight; ramp = o.ramp;
            note = o.note; volume = o.volume; pan = o.pan; channelVolume = o.channelVolume; fade = o.fade; envelope = o.envelope; side = o.side; released = o.released; fading = o.fading; dying = o.dying;
        }
    }
    private static final class Channel {
        final Voice voice = new Voice();
        int volume, pan, instrument, note = -1, slide, portamento, offset, globalSlide, tempoSlide, bend, wobble, wobbleAt, panSlide, sway, swayAt, trackSlide;
        /** Pitch in 1/64 semitones, and the target of G. */
        double pitch; int target;
        /** Vibrato of this step in 1/64 semitones; swing of the side in 1/64. */
        double shake; int lean;
    }

    private final ItModule module;
    private final int rate;
    private final float gain;
    private final Channel[] channels = new Channel[ItModule.CHANNELS];
    private final Voice[] tails = new Voice[VOICES];
    private int globalVolume, speed, tempo, order, row, tick, nextOrder, nextRow, framesLeft;
    private float[] mix = new float[0];
    /** How many times the song reached its end and started again. */
    public int loops;

    /** gain scales the mix; 1 is the module's own mixing volume with full scale 16-bit samples. */
    public ItPlayer(ItModule module, int rate, float gain) {
        this.module = module; this.rate = rate; this.gain = gain;
        for (int i = 0; i < channels.length; i++) { channels[i] = new Channel(); channels[i].volume = module.channelVolume[i]; int pan = module.channelPan[i] & 127; channels[i].pan = pan > 64 ? 32 : pan; }
        for (int i = 0; i < tails.length; i++) tails[i] = new Voice();
        globalVolume = module.globalVolume; speed = module.speed; tempo = module.tempo;
        order = -1; advanceOrder(0); row = 0; tick = 0;
    }

    /** Moves to the next playable order; marker 254 is skipped, 255 or the end of the list restarts the song. */
    private void advanceOrder(int from) {
        order = from;
        for (int guard = 0; guard <= module.orders.length + 1; guard++) {
            if (order >= module.orders.length || module.orders[order] == 255) { order = 0; loops++; if (guard > 0 && from == 0) return; continue; }
            if (module.orders[order] < module.patterns.length) return;
            order++;
        }
    }

    public int order() { return order; }

    /** Fills frames*2 values, left and right interleaved. */
    public void render(short[] out, int offset, int frames) {
        if (mix.length < frames * 2) mix = new float[frames * 2];
        java.util.Arrays.fill(mix, 0, frames * 2, 0);
        for (int done = 0; done < frames; ) {
            if (framesLeft == 0) { step(); framesLeft = rate * 5 / (tempo * 2); } // mpp.dll drops the fraction of a frame
            int count = Math.min(framesLeft, frames - done);
            for (Channel c : channels) if (c.voice.sample != null) add(c.voice, done, count);
            for (Voice v : tails) if (v.sample != null) add(v, done, count);
            done += count; framesLeft -= count;
        }
        for (int i = 0; i < frames * 2; i++) { float v = mix[i] * gain; out[offset + i] = (short) (v > 32767 ? 32767 : v < -32768 ? -32768 : v); }
    }

    private void add(Voice v, int start, int count) {
        ItModule.Sample s = v.sample; short[] data = s.data; int length = s.length; double position = v.position, step = v.step;
        float left = v.left, right = v.right;
        for (int i = start * 2, end = (start + count) * 2; i < end; i += 2) {
            if (position >= length) {
                if (!s.loop) { v.sample = null; return; }
                position = s.loopStart + (position - s.loopStart) % (s.loopEnd - s.loopStart);
            }
            if (v.ramp > 0) { left += (v.targetLeft - left) / v.ramp; right += (v.targetRight - right) / v.ramp; if (--v.ramp == 0 && v.dying) { v.sample = null; return; } }
            int at = (int) position; float a = data[at], value = a + (data[at + 1] - a) * (float) (position - at);
            mix[i] += value * left; mix[i + 1] += value * right;
            position += step;
        }
        v.position = position; v.left = left; v.right = right;
    }

    /** One tick of the song. */
    private void step() {
        if (tick == 0) { nextOrder = -1; nextRow = -1; }
        ItModule.Pattern pattern = module.patterns[module.orders[order]];
        if (tick == 0) for (int i = 0; i < channels.length; i++) startRow(channels[i], pattern, i);
        for (int i = 0; i < channels.length; i++) { channels[i].shake = 0; channels[i].lean = 0; column(channels[i], pattern.get(row, i, 2) - 1, tick == 0); effect(channels[i], pattern.get(row, i, 3), pattern.get(row, i, 4), tick == 0); }
        for (Channel c : channels) if (c.voice.sample != null) { c.voice.channelVolume = c.volume; c.voice.pan = c.lean == 0 ? c.pan : Math.max(0, Math.min(64, c.pan + c.lean)); c.voice.step = frequency(c) / rate; update(c.voice); }
        for (Voice v : tails) if (v.sample != null && !v.dying) update(v);
        if (++tick < speed) return;
        tick = 0;
        if (nextOrder >= 0 || nextRow >= 0) {
            int was = order; advanceOrder(nextOrder >= 0 ? nextOrder : order + 1); if (nextOrder >= 0 && nextOrder <= was) loops++;
            row = Math.max(0, nextRow); if (row >= module.patterns[module.orders[order]].rows) row = 0;
        } else if (++row >= pattern.rows) { row = 0; advanceOrder(order + 1); }
    }

    private double frequency(Channel c) { return c.voice.sample.c5speed * StrictMath.pow(2, ((c.pitch + c.shake) / 64.0 - 60) / 12); }

    private void startRow(Channel c, ItModule.Pattern p, int index) {
        int note = p.get(row, index, 0), instrument = p.get(row, index, 1), column = p.get(row, index, 2) - 1, command = p.get(row, index, 3), parameter = p.get(row, index, 4);
        Voice v = c.voice;
        if (instrument > 0 && instrument <= module.instruments.length) c.instrument = instrument;
        if (note == ItModule.CUT) stop(c);
        else if (note == ItModule.OFF) release(v);
        else if (note == 253) v.fading = true;
        else if (note > 0) {
            c.note = note - 1;
            if (c.instrument > 0) {
                ItModule.Instrument in = module.instruments[c.instrument - 1]; int number = in.sample[c.note];
                ItModule.Sample s = number > 0 && number <= module.samples.length ? module.samples[number - 1] : null;
                boolean slide = (command == 7 || command == 12 || column >= 193 && column <= 202) && v.sample != null && s == v.sample;
                c.target = in.note[c.note] * 64;
                if (!slide) play(c, in, s, command == 15 ? (parameter != 0 ? (c.offset = parameter) : c.offset) * 256 : 0);
                if (instrument > 0 && s != null) defaults(c, in, s);
            }
        } else if (instrument > 0 && v.sample != null) defaults(c, module.instruments[c.instrument - 1], v.sample);
        if (column >= 0 && column <= 64) v.volume = column;
        else if (column >= 128 && column <= 192) c.pan = column - 128;
    }

    private void defaults(Channel c, ItModule.Instrument in, ItModule.Sample s) {
        c.voice.volume = s.volume; c.voice.fade = 1024; c.voice.envelope = c.voice.side = 0; c.voice.fading = c.voice.released = false;
        if (s.pan >= 0) c.pan = s.pan; else if (in.pan >= 0) c.pan = in.pan;
    }

    private void play(Channel c, ItModule.Instrument in, ItModule.Sample s, int offset) {
        Voice v = c.voice; int volume = v.volume; ItModule.Instrument before = v.instrument;
        if (v.sample != null) {
            Voice t = tail(); t.copy(v);
            int nna = before == null ? 0 : v.next >= 0 ? v.next : before.nna;
            if (nna == 1) t.dying = false;
            else if (nna == 2) release(t);
            else if (nna == 3) t.fading = true;
            else kill(t);
        }
        v.sample = null; v.next = -1;
        if (s == null || s.length == 0) return;
        v.sample = s; v.instrument = in; v.note = c.note; v.volume = volume; v.fade = 1024; v.envelope = v.side = 0; v.released = v.fading = v.dying = false; if (in.dct != 0) repeated(in, s, c.note);
        v.position = offset < s.length ? offset : module.oldEffects ? s.length - 1 : 0;
        v.left = v.right = 0; v.ramp = 0; c.pitch = c.target;
    }

    /** Duplicate check: older notes of the instrument stop, end or fade. The tails do not know their channel, which matters only when two channels share an instrument (PORT). */
    private void repeated(ItModule.Instrument in, ItModule.Sample s, int note) {
        for (Voice t : tails) if (t.sample != null && !t.dying && t.instrument == in && (in.dct == 1 ? t.note == note : in.dct != 2 || t.sample == s)) { if (in.dca == 1) release(t); else if (in.dca == 2) t.fading = true; else kill(t); }
    }
    /** S73..S76 change what the instrument does with the note when the next one comes; S70..S72 touch the older notes. */
    private void past(Channel c, int what) {
        for (Voice t : tails) if (what < 3 && t.sample != null && !t.dying && t.instrument == c.voice.instrument) { if (what == 0) kill(t); else if (what == 1) release(t); else t.fading = true; }
        if (what >= 3 && what <= 6) c.voice.next = what - 3;
    }
    private Voice tail() {
        Voice quiet = tails[0];
        for (Voice v : tails) { if (v.sample == null) return v; if (v.left + v.right < quiet.left + quiet.right) quiet = v; }
        return quiet;
    }
    private void kill(Voice v) { v.dying = true; v.targetLeft = v.targetRight = 0; v.ramp = RAMP; }
    private void stop(Channel c) { if (c.voice.sample == null) return; Voice t = tail(); t.copy(c.voice); kill(t); c.voice.sample = null; }
    private void release(Voice v) {
        v.released = true;
        if (v.instrument != null && (!v.instrument.envelope || v.instrument.envelopeLoop)) v.fading = true;
    }

    /** Envelope, fade-out and the final volume of one voice. */
    private void update(Voice v) {
        ItModule.Instrument in = v.instrument; float envelope = 1; boolean over = false;
        if (in.envelope) {
            int[] at = in.envelopeTick, value = in.envelopeValue; int last = at.length - 1, k = 0;
            while (k < last && at[k + 1] <= v.envelope) k++;
            envelope = (k >= last ? value[last] : value[k] + (value[k + 1] - value[k]) * (float) (v.envelope - at[k]) / (at[k + 1] - at[k])) / 64f;
            if (in.envelopeSustain && !v.released) { if (++v.envelope > at[in.sustainEnd]) v.envelope = at[in.sustainBegin]; }
            else if (in.envelopeLoop) { if (++v.envelope > at[in.loopEnd]) v.envelope = at[in.loopBegin]; }
            else if (v.envelope >= at[last]) { v.fading = true; over = value[last] == 0; }
            else v.envelope++;
        }
        float volume = v.volume / 64f * v.sample.globalVolume / 64f * in.globalVolume / 128f * v.channelVolume / 64f * globalVolume / 128f * envelope * v.fade / 1024f * module.mixVolume / 128f;
        int pan = v.pan;
        if (in.panTick != null) {
            int[] at = in.panTick, value = in.panValue; int last = at.length - 1, k = 0;
            while (k < last && at[k + 1] <= v.side) k++;
            float lean = k >= last ? value[last] : value[k] + (value[k + 1] - value[k]) * (float) (v.side - at[k]) / (at[k + 1] - at[k]);
            pan = Math.max(0, Math.min(64, Math.round(pan + (lean - 32) * (32 - Math.abs(pan - 32)) / 32)));
            if (in.panSustain && !v.released) { if (++v.side > at[in.panSustainEnd]) v.side = at[in.panSustainBegin]; }
            else if (in.panLoop) { if (++v.side > at[in.panLoopEnd]) v.side = at[in.panLoopBegin]; }
            else if (v.side < at[last]) v.side++;
        }
        if (in.pps != 0) pan = Math.max(0, Math.min(64, pan + (v.note - in.ppc) * in.pps / 8));
        float side = (pan - 32) / 32f * module.separation / 128f;
        v.targetLeft = volume * (1 - side) / 2; v.targetRight = volume * (1 + side) / 2; v.ramp = RAMP;
        if (v.fading) { v.fade -= in.fadeout; if (v.fade <= 0) { v.fade = 0; over = true; } }
        if (over) kill(v);
    }

    /** Dxy and Wxy: change of the value in this tick. */
    private static int slide(int parameter, boolean first) {
        int up = parameter >> 4, down = parameter & 15;
        if (down == 0) return !first || up == 15 ? up : 0;
        if (up == 0) return !first || down == 15 ? -down : 0;
        if (down == 15) return first ? up : 0;
        if (up == 15) return first ? -down : 0;
        return 0;
    }

    private static final int[] PORTA = {0, 1, 4, 8, 16, 32, 64, 96, 128, 255};
    /** Moves the pitch by steps of 1/64 semitone, or for older songs by the same steps of the period. */
    private void bend(Channel c, double step) {
        if (c.voice.sample == null || step == 0) return;
        if (module.linearSlides) { c.pitch += step; return; }
        double period = 14317056 / (c.voice.sample.c5speed * StrictMath.pow(2, (c.pitch / 64 - 60) / 12)) - step;
        if (period < 1) period = 1;
        c.pitch = (StrictMath.log(14317056 / period / c.voice.sample.c5speed) / StrictMath.log(2) * 12 + 60) * 64;
    }
    private void glide(Channel c, int parameter, boolean first) {
        if (parameter != 0) c.portamento = parameter;
        if (first || c.voice.sample == null) return;
        if (module.linearSlides) { double d = c.target - c.pitch, step = c.portamento * 4; c.pitch += Math.max(-step, Math.min(step, d)); return; }
        boolean up = c.target > c.pitch; bend(c, up ? c.portamento * 4 : -c.portamento * 4); if (up ? c.pitch > c.target : c.pitch < c.target) c.pitch = c.target;
    }
    /** H and the vibrato of the volume column: a sine of 64 places; depth 15 swings by 60/64 of a semitone. */
    private void vibrato(Channel c, int parameter) {
        if ((parameter & 15) != 0) c.wobble = c.wobble & 240 | parameter & 15;
        if ((parameter & 240) != 0) c.wobble = c.wobble & 15 | parameter & 240;
        c.shake = Math.sin(c.wobbleAt * Math.PI / 32) * (c.wobble & 15) * (module.oldEffects ? 8 : 4); c.wobbleAt = c.wobbleAt + (c.wobble >> 4) & 63;
    }
    private void column(Channel c, int column, boolean first) {
        if (column >= 193 && column <= 202) glide(c, PORTA[column - 193], first);
        else if (column >= 203 && column <= 212 && !(first && module.oldEffects)) vibrato(c, column - 203);
    }
    /** E and F: 16 steps a tick, F0 and up once per row, E0 and up a quarter of that. */
    private void slidePitch(Channel c, int parameter, boolean first, int way) {
        if (parameter != 0) c.bend = parameter; int x = c.bend;
        if (x >= 240) { if (first) bend(c, way * (x & 15) * 4); } else if (x >= 224) { if (first) bend(c, way * (x & 15)); } else if (!first) bend(c, way * x * 4);
    }

    private void effect(Channel c, int command, int parameter, boolean first) {
        switch (command) {
            case 1: if (first && parameter > 0) speed = parameter; break;
            case 2: if (first) nextOrder = parameter; break;
            case 3: if (first) nextRow = parameter; break;
            case 4: if (parameter != 0) c.slide = parameter; c.voice.volume = Math.max(0, Math.min(64, c.voice.volume + slide(c.slide, first))); break;
            case 5: slidePitch(c, parameter, first, -1); break;
            case 6: slidePitch(c, parameter, first, 1); break;
            case 7: glide(c, parameter, first); break;
            case 8: if (!(first && module.oldEffects)) vibrato(c, parameter); break;
            case 11: if (!(first && module.oldEffects)) vibrato(c, 0); effect(c, 4, parameter, first); break;
            case 12: glide(c, 0, first); effect(c, 4, parameter, first); break;
            case 14: if (parameter != 0) c.trackSlide = parameter; c.volume = Math.max(0, Math.min(64, c.volume + slide(c.trackSlide, first))); break;
            case 16: if (parameter != 0) c.panSlide = parameter; c.pan = Math.max(0, Math.min(64, c.pan - slide(c.panSlide, first))); break;
            case 19:
                if (first && parameter == 0x91) c.pan = 32; // PORT: surround is played in the middle
                else if (first && parameter >> 4 == 7) past(c, parameter & 15);
                break;
            case 25:
                if ((parameter & 15) != 0) c.sway = c.sway & 240 | parameter & 15;
                if ((parameter & 240) != 0) c.sway = c.sway & 15 | parameter & 240;
                c.lean = (int) (Math.sin(c.swayAt * Math.PI / 128) * (c.sway & 15) * 2); c.swayAt = c.swayAt + (c.sway >> 4) & 255; break;
            case 13: if (first && parameter <= 64) c.volume = parameter; break;
            case 20:
                if (parameter != 0) c.tempoSlide = parameter;
                if (c.tempoSlide >= 32) { if (first) tempo = c.tempoSlide; }
                else if (!first) tempo = Math.max(32, Math.min(255, tempo + (c.tempoSlide >= 16 ? c.tempoSlide - 16 : -c.tempoSlide)));
                break;
            case 22: if (first && parameter <= 128) globalVolume = parameter; break;
            case 23: if (parameter != 0) c.globalSlide = parameter; globalVolume = Math.max(0, Math.min(128, globalVolume + slide(c.globalSlide, first))); break;
            case 24: if (first) c.pan = (parameter + 2) / 4; break;
            default: break;
        }
    }
}
