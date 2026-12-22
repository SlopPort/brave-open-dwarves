import java.util.*;
import java.io.File;
import java.util.Random;
import java.util.TreeMap;
import org.braveopendwarves.data.*;

/** Random play on every map, archive media checks and an inventory of unhandled map content. */
public final class FuzzTest {
    static final GameSession.Host HOST = new GameSession.Host() {
        @Override public void prepareLevel(OriginalLevel next) {}
        @Override public void sound(Sound sound) {}
    };

    static void valid(GameSession s, String where) {
        check(s.error == null, where + " error " + s.error);
        check(!Float.isNaN(s.left()) && !Float.isInfinite(s.left()) && !Float.isNaN(s.top()) && !Float.isInfinite(s.top()) && !Float.isNaN(s.vy), where + " non-finite position");
        check(s.left() >= 0 && s.left() <= s.level.width * 64 - 32 && s.top() >= 0 && s.top() <= s.level.height * 64 - 50, where + " outside map " + s.left() + "," + s.top());
        check(s.combat.health <= s.maxHealth(), where + " health above maximum " + s.combat.health);
        for (int e : s.combat.energy) check(e >= 0, where + " negative energy");
        check(s.combat.bolts.size() <= CombatWorld.MAX_SAVED_BOLTS, where + " too many bolts " + s.combat.bolts.size());
        check(CombatWorld.validTimers(s.combat.saveTimers()), where + " invalid attack timers");
        for (float[] b : s.combat.saveBolts()) { check(CombatWorld.validBolt(b), where + " invalid bolt kind " + b[15]); kindsSeen.add((int) b[15]); }
        for (CombatWorld.Foe f : s.combat.foes) check(!Float.isNaN(f.x) && !Float.isNaN(f.y), where + " non-finite foe");
    }
    static final TreeSet<Integer> kindsSeen = new TreeSet<Integer>();
    static void check(boolean ok, String message) { if (!ok) throw new AssertionError(message); }

    static void input(GameSession s, Random r) {
        s.left = r.nextInt(4) == 0;
        s.right = r.nextInt(2) == 0;
        s.up = r.nextInt(5) == 0;
        s.down = r.nextInt(5) == 0;
        s.fire = r.nextBoolean();
        s.jumpHeld = r.nextBoolean();
        s.jump = s.jumpHeld;
        if (r.nextInt(8) == 0) { s.wizard = !s.wizard; s.combat.health = Math.min(s.combat.health, s.maxHealth()); }
        if (r.nextInt(6) == 0) s.combat.cycleSpell();
        if (r.nextInt(3) == 0) { Arrays.fill(s.combat.abilityLevels, 3); Arrays.fill(s.combat.energy, 100); s.combat.selectedSpell = r.nextInt(12); s.combat.cooldown = 0; s.fire = true; }
        if (r.nextInt(30) == 0) { int channel = r.nextInt(4); s.combat.abilityLevels[channel] = Math.max(s.combat.abilityLevels[channel], 1 + r.nextInt(3)); s.combat.energy[r.nextInt(4)] = 100; }
    }

    static int fuzz(GogArchive archive, File save, int map, long seed) throws Exception {
        Random r = new Random(seed);
        CombatWorld.seed(seed);
        GameSession s = new GameSession(archive, save, HOST);
        s.load(map);
        int steps = 0;
        for (int i = 0; i < 4000; i++) {
            if (i % 15 == 0) input(s, r);
            // P-08: now and then put the hero 100 px from a shooter (type 6) on its feet row, so its type 3 bolt is generated.
            if (i % 15 == 0 && r.nextInt(40) == 0) for (CombatWorld.Foe f : s.combat.foes) if (f.type == 6 && f.hp > 0) { float x = f.center() + f.direction * 100; if (x >= 16 && x <= s.level.width * 64 - 16) { s.heroX = x; s.heroFeet = f.y + f.height() - 1; s.vy = 0; } break; }
            String where = "map " + map + " seed " + seed + " step " + i;
            try { s.step(); } catch (RuntimeException e) { throw new AssertionError(where + " crashed", e); }
            steps++;
            valid(s, where);
            if (s.combat.health <= 0) s.load(s.selected);
            if (s.completed) return steps;
            if (i % 700 == 699) {
                s.save();
                GameSession restored = new GameSession(archive, save, HOST);
                try { restored.restore(); } catch (Exception e) { throw new AssertionError(where + " restore failed: " + e.getMessage() + " spell=" + s.combat.selectedSpell, e); }
                check(restored.left() == s.left() && restored.top() == s.top() && restored.combat.health == s.combat.health && restored.combat.bolts.size() == s.combat.bolts.size() && restored.combat.shield == s.combat.shield, where + " checkpoint mismatch");
                restored.paused = false;
                s = restored;
            }
        }
        return steps;
    }

    public static void main(String[] args) throws Exception {
        File save = File.createTempFile("fuzz", ".bod");
        long total = 0;
        try (GogArchive archive = new GogArchive(new File(args[0]))) {
            int waves = 0, tracks = 0;
            for (GogArchive.Entry e : archive.entries()) {
                String n = e.name.toLowerCase();
                byte[] b = n.endsWith(".wav") || n.endsWith(".it") ? archive.read(e.name) : null;
                if (n.endsWith(".wav")) { check(new String(b, 0, 4, "ISO-8859-1").equals("RIFF") && new String(b, 8, 4, "ISO-8859-1").equals("WAVE"), e.name + " not WAV"); waves++; }
                if (n.endsWith(".it")) { check(new String(b, 0, 4, "ISO-8859-1").equals("IMPM"), e.name + " not IT"); tracks++; }
            }
            check(waves == 30, "sample count " + waves);
            check(tracks == 7, "module count " + tracks);

            GameSession probe = new GameSession(archive, save, HOST);
            int maps = probe.levels.size();
            TreeMap<Integer, Integer> items = new TreeMap<Integer, Integer>(), foes = new TreeMap<Integer, Integer>();
            for (String name : probe.levels) {
                OriginalLevel l = new OriginalLevel(archive.read(name));
                for (OriginalLevel.Item i : l.items) if (!ItemRules.supported(i.type)) items.merge(i.type, 1, Integer::sum);
                for (OriginalLevel.Enemy e : l.enemies) foes.merge(e.type, 1, Integer::sum);
            }
            System.out.println("unsupported item types (id=count): " + items);
            System.out.println("enemy types on maps (id=count): " + foes);
            for (int map = 0; map < maps; map++) for (long seed = 1; seed <= 4; seed++) total += fuzz(archive, save, map, seed * 1000 + map);
            for (int kind : new int[]{1, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 16, 17, 18, 19, 20, 21, 22, 23, 24}) check(kindsSeen.contains(kind), "fuzz never produced projectile type " + kind);
            System.out.println("projectile types seen: " + kindsSeen);
        } finally {
            save.delete();
        }
        System.out.println("PASS fuzz: " + total + " random steps on 55 maps, media headers, checkpoints");
    }
}
