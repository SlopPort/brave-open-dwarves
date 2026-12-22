package org.braveopendwarves.data;

import java.io.*;
import java.util.*;

/** U-14, U-15: life of each particle kind (0x413f20), their places on the sheets (0x41f8d0) and the events that make them. */
public class ParticlesTest {
    static void check(boolean ok, String name) { if (!ok) throw new AssertionError(name); System.out.println("PASS " + name); }
    static int total(Particles p) { return Particles.SLOTS - p.count(0); }
    static Particles.Particle only(Particles p) { Particles.Particle found = null; for (Particles.Particle s : p.slots) if (s.type != 0) { check(found == null, "one particle"); found = s; } return found; }
    static int explosions(Particles p) { return p.count(0xff); }

    static GameSession open(GogArchive archive, int map) throws Exception {
        GameSession s = new GameSession(archive, File.createTempFile("particles", ".bod"), new GameSession.Host() {
            @Override public void prepareLevel(OriginalLevel next) {}
            @Override public void sound(Sound sound) {}
        });
        for (int i = 0; i < s.levels.size(); i++) if (s.levels.get(i).endsWith(String.format("%04d.dat", map))) s.load(i);
        s.paused = false;
        return s;
    }

    public static void main(String[] args) throws Exception {
        Particles p = new Particles();
        p.burst(100, 200, 0xff, 0xff);
        Particles.Particle e = only(p);
        check(e.x == 68 && e.y == 168 && Arrays.equals(e.source(), new int[]{0, 0, 64}), "explosion is centred and starts on its first picture");
        p.update(); check(e.source() == null && e.y == 165, "picture -1 is not drawn, the explosion rises 3 px");
        p.update(); check(Arrays.equals(e.source(), new int[]{0, 0, 64}), "then picture 0");
        for (int i = 0; i < 40; i++) p.update();
        check(Arrays.equals(e.source(), new int[]{5 * 64, 0, 64}), "last picture");
        for (int i = 0; i < 5; i++) p.update(); check(total(p) == 1, "47 ticks alive"); p.update(); check(total(p) == 0, "48 ticks dead");
        p.burst(100, 200, 0xfe, 0xff); check(only(p).y == 184 && Arrays.equals(only(p).source(), new int[]{384, 0, 32}), "middle explosion");
        p = new Particles(); p.burst(100, 200, 0xfd, -1); check(only(p).x == 92 && Arrays.equals(only(p).source(), new int[]{384, 32, 16}), "small explosion");

        p = new Particles(); p.hit(50, 60);
        check(p.count(3) == 10, "ten sparks per hit");
        for (int i = 0; i < 100; i++) p.update(); check(total(p) == 0, "sparks end after twenty pictures");

        p = new Particles(); for (int i = 0; i < 31; i++) p.hit(0, 0);
        check(total(p) == 300, "300 slots");
        p.burst(0, 0, 0xff, 0xff); check(explosions(p) == 1 && total(p) == 300, "an explosion replaces a spark");
        p = new Particles(); for (int i = 0; i < 305; i++) p.burst(0, 0, 0xff, 0xff);
        check(explosions(p) == 300, "a table full of explosions stays as it is");

        int[][] deaths = {{2, 1}, {3, 1}, {4, 2}, {5, 2}, {6, 1}, {8, 2}, {9, 3}, {10, 3}, {11, 3}, {12, 4}};
        for (int[] d : deaths) { p = new Particles(); p.foeDeath(d[0], 500, 300); check(explosions(p) == d[1], "explosions of dying type " + d[0]); }

        for (int kind = 0; kind < 28; kind++) {
            p = new Particles(); CombatWorld.Bolt b = new CombatWorld.Bolt(100, 100, 300, false, kind);
            for (int i = 0; i < 64; i++) { p.trail(b); p.update(); for (Particles.Particle s : p.slots) if (s.type != 0) { int[] r = s.source(); if (r != null && (r[0] < 0 || r[0] + r[2] > 100)) throw new AssertionError("sheet cell of shot type " + kind); } }
            boolean trails = " 1 3 5 9 10 14 17 20 21 22 24 25 27 ".contains(" " + kind + " ");
            check(trails == total(p) > 0, "trail of shot type " + kind);
            p = new Particles(); p.shotEnd(b);
            check(total(p) == (kind == 6 || kind == 16 || kind == 19 || kind == 11 || kind == 22 ? 1 : 0), "end of shot type " + kind);
        }

        try (GogArchive archive = new GogArchive(new File(args[0]))) {
            PcxImage small = PcxImage.decode(archive.read("Data/Particles.pcx"), true), large = PcxImage.decode(archive.read("Data/explode.pcx"), true);
            check(small.width >= 100 && small.height >= 37 && large.width >= 576 && large.height >= 64, "sheets hold every picture: " + small.width + "x" + small.height + ", " + large.width + "x" + large.height);

            GameSession s = open(archive, 1);
            CombatWorld.Foe foe = s.combat.foes.get(0); foe.hp = 1; foe.hiddenTime = 0; foe.asleep = false;
            s.combat.bolts.add(new CombatWorld.Bolt(foe.center(), foe.y + foe.height() / 2, 0, false, 1));
            s.step();
            check(foe.hp <= 0 && s.combat.particles.count(3) >= 10 && explosions(s.combat.particles) >= 1, "a killing shot makes sparks and an explosion");
            s.combat.health = 0; int before = explosions(s.combat.particles); s.step();
            check(explosions(s.combat.particles) == before + 2, "the hero's death makes two explosions");
            s.step(); check(explosions(s.combat.particles) == before + 2, "once");

            int water = 0, lava = 0;
            for (int map = 1; map <= 50; map++) {
                s = open(archive, map); boolean hasWater = false, hasLava = false;
                for (int r = 0; r < s.level.height; r++) for (int c = 0; c < s.level.width; c++) { int f = s.level.cell(c, r)[5]; hasWater |= (f & 0x80) != 0; hasLava |= (f & 0x400) != 0 && r > 0 && (s.level.cell(c, r - 1)[5] & 0x400) == 0; }
                if (!hasWater && !hasLava) continue;
                p = new Particles(); p.seed(map); int drops = 0, embers = 0;
                for (int i = 0; i < 400; i++) { p.update(); p.ambient(s.level, 0, 0, s.level.width * 64, s.level.height * 64); drops += p.count(1); embers += p.count(2) + p.count(8); }
                if (hasWater != drops > 0 || hasLava != embers > 0) throw new AssertionError("ambient particles on map " + map + " water " + hasWater + " " + drops + " lava " + hasLava + " " + embers);
                if (hasWater) water++; if (hasLava) lava++;
            }
            check(water > 0 && lava > 0, "bubbles on " + water + " maps, embers on " + lava + " maps");

            CombatWorld.seed(5); GameSession a = open(archive, 10); CombatWorld.seed(5); GameSession b = open(archive, 10);
            CombatWorld.seed(9); for (int i = 0; i < 600; i++) { a.fire = true; a.step(); }
            CombatWorld.seed(9); b.combat.particles.seed(77); for (int i = 0; i < 600; i++) { b.fire = true; b.step(); }
            check(Arrays.deepEquals(a.combat.saveBolts(), b.combat.saveBolts()) && a.combat.health == b.combat.health && a.heroX == b.heroX, "particles do not change the game");
        }
        System.out.println("PARTICLE TESTS PASSED");
    }
}
