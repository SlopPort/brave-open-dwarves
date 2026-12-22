import java.io.*;
import java.util.*;
import org.braveopendwarves.data.*;

/** S-01..S-08, S-23: which samples the rules start, in what order, and the per-sample limit of 0x4447d0. */
public class SoundTest {
    static final ArrayList<Sound> heard = new ArrayList<Sound>();
    static final GameSession.Host HOST = new GameSession.Host() {
        @Override public void prepareLevel(OriginalLevel next) {}
        @Override public void sound(Sound sound) { heard.add(sound); }
    };
    static void check(boolean ok, String name) { if (!ok) throw new AssertionError(name + " heard " + heard); System.out.println("PASS " + name); }
    static void expect(String name, Sound... sounds) { check(heard.equals(Arrays.asList(sounds)), name); heard.clear(); }

    static GameSession open(GogArchive archive, int map) throws Exception {
        GameSession s = new GameSession(archive, File.createTempFile("sound", ".bod"), HOST);
        for (int i = 0; i < s.levels.size(); i++) if (s.levels.get(i).endsWith(String.format("%04d.dat", map))) s.load(i);
        s.combat.foes.clear(); s.lifts.lifts.clear();
        for (OriginalLevel.Item i : s.level.items) i.taken = true;
        s.paused = false; heard.clear();
        return s;
    }

    public static void main(String[] args) throws Exception {
        int first = 0; for (Sound s : Sound.values()) if (s.limit(GameKind.ONE) > 0) first++;
        check(first == 30, "thirty samples");
        Sound.Limiter limiter = new Sound.Limiter();
        limiter.setLength(Sound.WALK, 300); limiter.setLength(Sound.GEM, 300);
        check(limiter.start(Sound.WALK, 0) && !limiter.start(Sound.WALK, 299) && limiter.start(Sound.WALK, 300), "one copy of Walk repeats when it ends");
        for (int i = 0; i < 16; i++) check(limiter.start(Sound.GEM, 0), "gem copy " + i);
        check(!limiter.start(Sound.GEM, 299) && limiter.start(Sound.GEM, 300), "seventeenth copy waits");
        try { Sound.millis(new byte[64]); throw new AssertionError("bad WAV accepted"); } catch (IOException expected) {}

        try (GogArchive archive = new GogArchive(new File(args[0]))) {
            for (Sound s : Sound.values()) if (s.limit(GameKind.ONE) > 0) { int ms = Sound.millis(archive.read(s.file)); check(ms > 10 && ms < 20000, s.file + " " + ms + " ms"); }

            GameSession s = open(archive, 1);
            for (int i = 0; i < 200 && !s.ground; i++) s.step();
            check(s.ground && heard.isEmpty(), "falling and landing are silent");
            s.facing = 1; s.right = true; s.step(); expect("one walk step", Sound.WALK);
            s.right = false; s.left = true; s.step(); expect("turning is silent"); s.step(); expect("walk after the turn", Sound.WALK);
            s.left = false; s.step(); expect("standing is silent");
            s.jump = s.jumpHeld = true; s.step(); s.step(); expect("jump has no sample"); s.jumpHeld = false;
            for (int i = 0; i < 200 && !s.ground; i++) s.step();
            heard.clear();

            Sound[] spells = {Sound.WATER_ARROW, Sound.FIREBALL, Sound.CHARGE, Sound.MAGIC, Sound.TORNADO, Sound.FIREBALL, Sound.CHARGE, Sound.BOULDER_START, Sound.ICICLE, null, Sound.STAR_SHIELD, Sound.BOULDER_BLOW};
            for (int spell = 0; spell < 12; spell++) {
                Arrays.fill(s.combat.abilityLevels, 3); Arrays.fill(s.combat.energy, 100); s.combat.cooldown = 0; s.combat.selectedSpell = spell;
                check(s.combat.attack(s.left(), s.top(), 1, true), "spell " + spell + " starts");
                if (spells[spell] == null) { expect("raising the shield is silent"); s.combat.cooldown = 0; check(s.combat.attack(s.left(), s.top(), 1, true), "shielded spell 9"); expect("shielded spell 9", Sound.FIREBALL); }
                else expect("spell " + spell, spells[spell]);
            }
            Sound[][] blows = {{Sound.WHIP}, {Sound.AXE}, {Sound.SEEK_STAR}, {Sound.HAMMER}, {Sound.WHIP}, {Sound.FIRE_SICKLE}, {Sound.CHARGE}, {Sound.HAMMER}, {}, {Sound.BURN}, {Sound.THUNDER}, {Sound.HAMMER}};
            for (int blow = 0; blow < 12; blow++) {
                s = open(archive, 1); s.wizard = false;
                Arrays.fill(s.combat.abilityLevels, 3); Arrays.fill(s.combat.energy, 100); s.combat.selectedSpell = blow;
                check(s.combat.attack(s.left(), s.top(), 1, false), "blow " + blow + " starts");
                for (int i = 0; i < 25; i++) s.combat.updateWorld(GameSession.STEP, s.heroX, s.heroFeet);
                expect("blow " + blow, blows[blow]);
            }

            s = open(archive, 1);
            int gem = -1, silent = -1;
            for (int i = 0; i < s.level.items.length; i++) { int t = s.level.items[i].type; if (t >= 1 && t <= 6) gem = i; else if (Sound.item(t) == null && t != 0) silent = i; }
            for (int pick : new int[]{gem, silent}) if (pick >= 0) {
                OriginalLevel.Item item = s.level.items[pick]; item.taken = false;
                s.heroX = item.x + 16; s.heroFeet = item.y + 40; s.step();
                check(item.taken, "item " + item.type + " taken");
                if (pick == gem) expect("gem", Sound.GEM); else expect("item " + item.type + " is silent");
            }
            check(Sound.item(41) == Sound.KEY && Sound.item(20) == Sound.CLOCK && Sound.item(60) == Sound.CHEST && Sound.item(45) == null && Sound.item(31) == null, "item table");

            s.keys = 7; s.heroX = s.level.exitX * 64 + 64; s.heroFeet = s.level.exitY * 64 + 100; s.step();
            expect("door opens once", Sound.DOOR);

            int lifts = 0;
            for (int map = 1; map <= 50; map++) {
                s = new GameSession(archive, File.createTempFile("sound", ".bod"), HOST); s.load(map - 1);
                if (s.level.theme == 4 || s.lifts.lifts.isEmpty()) continue;
                LiftWorld.Lift lift = s.lifts.lifts.get(0);
                s.lifts.lifts.clear(); s.lifts.lifts.add(lift); heard.clear();
                s.lifts.view(lift.x - 480, lift.y - 200, 960, 420); lift.wait = .01f; lift.clock = 0;
                s.lifts.update(.0101f); check(heard.equals(Arrays.asList(Sound.LIFT)), "map " + map + " lift type " + lift.type + " starts"); heard.clear();
                s.lifts.view(lift.x + 2000, lift.y, 960, 420); lift.wait = .01f;
                s.lifts.update(.0101f); expect("off screen lift is silent");
                lifts++;
            }
            check(lifts > 0, lifts + " lifts checked");
        }
        System.out.println("SOUND TESTS PASSED");
    }
}
