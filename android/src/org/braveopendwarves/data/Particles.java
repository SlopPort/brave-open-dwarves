package org.braveopendwarves.data;

import java.util.Random;

/** U-14, U-15: the 300 particle slots at 0x4ae108. Purely visual: it owns its random numbers, so rules never depend on it. */
public final class Particles {
    public static final int SLOTS = 300, PUFF = 0xfd, BURST = 0xfe, EXPLOSION = 0xff;
    /** Vertical speed argument 0xff of 0x413d90: the default for the size. */
    static final int DEFAULT = 0xff;

    public static final class Particle {
        /** 0 is a free slot; 1..3 and 6..8 are sparks, 0xfd..0xff are explosions. */
        public int type;
        public int frame;
        public float x, y;
        float vx, vy;
        int mode, life, countdown, period;

        /** Rectangle {left, top, size} in Particles.pcx, or explode.pcx for explosions; null when 0x41f8d0 has nothing to draw. */
        public int[] source() {
            if (type >= PUFF) {
                if (frame < 0) return null;
                return type == EXPLOSION ? new int[]{frame * 64, 0, 64} : type == BURST ? new int[]{384 + frame * 32, 0, 32} : new int[]{384 + frame * 16, 32, 16};
            }
            if (type == 0 || frame < 1) return null;
            if (type == 7) return new int[]{(frame - 1) * 7, 15, 7};
            return new int[]{(frame - 1) * 5, type == 6 ? 27 : type == 8 ? 32 : (type - 1) * 5, 5};
        }
    }

    public final Particle[] slots = new Particle[SLOTS];
    private final Random random = new Random();
    /** EXE 0x4b2438. */
    private int tick;
    /** Per cell time of the next bubble, EXE cell field +0x10. */
    private int[] cellDue;

    public Particles() { for (int i = 0; i < SLOTS; i++) slots[i] = new Particle(); }

    public void seed(long value) { random.setSeed(value); }
    public int count(int type) { int n = 0; for (Particle p : slots) if (p.type == type) n++; return n; }
    /** 0x4061d0: from low to high-1. */
    private int between(int low, int high) { return low + random.nextInt(high - low); }
    /** 0x406210: from -n to n-1. */
    private int around(int n) { return random.nextInt(2 * n) - n; }

    /** 0x413cc0; null when all slots are taken. */
    private Particle create(int x, int y, int type) {
        for (Particle p : slots) if (p.type == 0) {
            p.type = type; p.mode = 0; p.x = x; p.y = y; p.vx = 0; p.vy = -1; p.life = 150; p.countdown = 1; p.period = 1; p.frame = 0;
            return p;
        }
        return null;
    }

    private void spark(int x, int y, int type, int mode, float vx, float vy, int life) {
        Particle p = create(x, y, type);
        if (p != null) { p.mode = mode; p.vx = vx; p.vy = vy; p.life = life; p.frame = 1; }
    }

    /** 0x413d90: an explosion centred on the point; a full table gives up its first spark. */
    void burst(float x, float y, int type, int vy) {
        int half = type == EXPLOSION ? 32 : type == BURST ? 16 : 8;
        for (int attempt = 0; attempt < 2; attempt++) {
            Particle p = create((int) x - half, (int) y - half, type);
            if (p != null) { p.vy = vy == DEFAULT ? (type == EXPLOSION ? -3 : -2) : vy; p.life = 48; return; }
            for (Particle old : slots) if (old.type < 0x80) { old.type = 0; break; }
        }
    }

    /** 0x413f20, once per tick. */
    void update() {
        tick++;
        for (Particle p : slots) {
            if (p.type == 0) continue;
            p.x += p.vx; p.y += p.vy;
            if (p.type >= PUFF) p.frame = 5 - (p.life >> 3);
            else {
                boolean due = --p.countdown == 0, drifts = p.type == 1 || (p.type == 2 || p.type == 8) && p.mode == 0;
                if (drifts) p.vy = !due ? 0 : p.type == 1 ? -3 : -1;
                if (due) {
                    p.frame++;
                    p.countdown = p.type == 1 || p.type == 6 ? 2 : drifts ? 3 : p.type == 7 || p.type == 3 && p.mode > 0 ? p.period : 1;
                    if (p.type == 3 && p.mode == 1) p.vy++;
                    if (p.frame > 20) { p.type = 0; continue; }
                }
            }
            if (--p.life == 0) p.type = 0;
        }
    }

    /** 0x416830: ten sparks where a shot meets a foe. */
    void hit(float x, float y) {
        for (int i = 0; i < 10; i++) {
            Particle p = create((int) x, (int) y, 3);
            if (p == null) return;
            p.x += around(3); p.y += around(3); p.mode = 1; p.vx = around(2); p.vy = -5; p.period = between(1, 3);
        }
    }

    /** The hit methods of the foe types; feet is EXE +0x14. */
    void foeDeath(int type, float x, float feet) {
        if (type == 11 || type == 10) { boom(x - 32, feet); boom(x + 32, feet); boom(x, feet - 64); return; }
        if (type == 12) { boom(x - 32, feet); boom(x + 32, feet); boom(x - 32, feet - 64); boom(x + 32, feet - 64); return; }
        boom(x, feet);
        if (type == 9) { boom(x - 64, feet); boom(x + 64, feet); }
        if (type == 4 || type == 5 || type == 8) boom(x, feet - 48);
    }
    private void boom(float x, float y) { burst(x, y, EXPLOSION, DEFAULT); }

    /** State 12 of 0x407570, 0x407e60 and 0x408820, before the boss moves; 0x40a5d0 and 0x40c430 use the same pair for the hero's death. */
    void vanish(float x, float feet) { boom(x, feet); boom(x, feet - 64); }

    /** 0x405a00: the removal method of the shot type, table 0x49e0fc. */
    void shotEnd(CombatWorld.Bolt b) {
        if (b.kind == 6 || b.kind == 16 || b.kind == 19) burst(b.x, b.y, BURST, DEFAULT);
        else if (b.kind == 11) boom(b.x, b.y);
        else if (b.kind == 22) burst(b.x, b.y, PUFF, -between(1, 3));
    }

    /** 0x403210: dust of boulders and shards; falling tells whether the boulder had no sideways speed. */
    void dust(CombatWorld.Bolt b, boolean falling, boolean grounded) {
        int age = (int) (b.age * OriginalClock.HZ + .5f);
        if (b.kind == 12) { if (age % 8 == 0) burst(b.x, b.y, PUFF, -1); return; }
        if (falling) { if (age % (b.kind == 11 ? 4 : 16) == 0) burst(b.x + around(32), b.y - between(32, 64), PUFF, -1); }
        else if (grounded && age % 8 == 0) burst(b.x, b.y + b.height() / 2 - 10, PUFF, -1);
    }

    /** 0x421140: sparks behind the shots. */
    void trail(CombatWorld.Bolt b) {
        int x = (int) b.x, y = (int) b.y;
        float vx = b.speed / OriginalClock.HZ, vy = b.verticalSpeed / OriginalClock.HZ;
        switch (b.kind) {
            case 1: case 17: case 21: case 24: if (tick % 4 == 0) spark(x, y + around(15), 3, 0, vx / 4, 0, between(16, 48)); break;
            case 3: if (tick % 4 == 0) spark(x, y + around(5), 2, 0, vx / 8, 0, between(16, 48)); break;
            case 5: if (tick % 2 == 0) spark(x, y + around(15), 2, 1, vx / 4, 0, between(16, 64)); break;
            case 9: if (tick % 2 == 0) spark(x, y + around(15), 6, 0, vx / 4, 0, between(16, 64)); break;
            case 10: if (tick % 4 == 0) { Particle p = create(x, y + around(40), 3); if (p != null) { p.mode = 2; p.period = 2; p.life = 64; p.frame = 1; p.vx = vx / 2; p.vy = 0; } } break;
            case 14: if (tick % 4 == 0) { Particle p = create(x + around(6), y - 40, 7); if (p != null) { p.period = 8; p.life = between(48, 64); p.frame = 1; } } break;
            case 20: spark(x, y + around(25), 6, 0, vx / 4, 0, between(16, 64)); break;
            case 22: if (tick % 16 == 0) spark(x + around(32), y - 20, 6, 0, 0, -between(1, 3), between(16, 48)); break;
            case 25: spark(x, y + around(15), 8, 1, vx / 4, -1, between(16, 64)); break;
            case 27: if (tick % 2 == 0) spark(x + around(10), y + around(10), 6, 0, vx / 4, vy / 4, between(16, 64)); break;
            default:
        }
    }

    /** Flames around the fire elemental (0x407570) and the first hero's shield (0x40a360). */
    void aura(float x, float feet) { spark((int) x + around(20), (int) feet - 32 + around(25), 6, 0, 0, -2, between(16, 64)); }
    /** Drops of the second hero's shield, 0x40c170. */
    void waterShield(float x, float feet, int facing, float moved) {
        if (tick % 4 == 0) spark((int) x - facing * 15 + around(20), (int) feet - 5, 1, 0, moved, -1, between(32, 64));
    }
    /** Smoke behind a charging type 5, 0x40def0. */
    void charge(float x, float feet, int direction, int width) {
        if (tick % 8 != 0) return;
        burst(x - direction * (width / 2), feet - 16, BURST, -2); burst(x + direction * (width / 6), feet - 16, PUFF, -1);
    }
    /** 0x40b7b7: ten drops below the feet of a hero entering water. */
    void splash(float x, float feet) { for (int i = 0; i < 10; i++) spark((int) x + around(20), (int) feet + 32 + random.nextInt(32), 1, 0, 0, -2, between(32, 64)); }
    /** 0x414b40: a moving vertical lift on theme 4. */
    void lift(float x, float y) { spark((int) x + around(30), (int) y - 5, 6, 0, 0, between(20, 30) / 10f, between(16, 64)); }

    /** 0x41f5b0: bubbles in water and embers above lava, on the visible cells only. */
    void ambient(OriginalLevel level, float viewX, float viewY, float width, float height) {
        if (cellDue == null) cellDue = new int[level.width * level.height];
        int now = (int) (tick * 1000L / (long) OriginalClock.HZ);
        for (int row = Math.max(0, (int) viewY / 64); row < level.height && row * 64 < viewY + height; row++)
            for (int col = Math.max(0, (int) viewX / 64); col < level.width && col * 64 < viewX + width; col++) {
                int flags = level.cell(col, row)[5], at = row * level.width + col;
                if ((flags & 0x80) != 0 && now > cellDue[at] && random.nextInt(500) < 2) {
                    spark(col * 64 + random.nextInt(64), row * 64 + 64 - between(2, 8), 1, 0, 0, -1, between(32, 64));
                    cellDue[at] = now + between(2000, 2500);
                }
                if ((flags & 0x400) != 0 && row > 0 && (level.cell(col, row - 1)[5] & 0x400) == 0 && now > cellDue[at] && random.nextInt(500) < 100) {
                    spark(col * 64 + random.nextInt(64), row * 64, level.theme == 3 ? 8 : 2, 0, 0, -1, between(500, 1000));
                    cellDue[at] = now + between(50, 500);
                }
            }
    }
}
