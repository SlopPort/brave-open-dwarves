import java.io.*;
import org.braveopendwarves.data.*;

/** U-03..U-05, U-16..U-18: touch layout, weapon choice, health of both heroes and the frames the HUD needs. */
public class HudTest {
    static void check(boolean ok, String name) { if (!ok) throw new AssertionError(name); System.out.println("PASS " + name); }
    public static void main(String[] args) throws Exception {
        TouchControls t = new TouchControls();
        for (int size : new int[]{70, 100, 130}) for (boolean mirrored : new boolean[]{false, true}) {
            t.set(size, 45, mirrored);
            for (TouchControls.Button b : TouchControls.Button.values()) {
                float x = t.x(b), y = t.y(b), r = t.radius(b);
                if (t.at(x, y) != b) throw new AssertionError(b + " centre at " + size + " " + mirrored);
                if (x - r < 0 || y - r < 0 || x + r > 960 || y + r > 540) throw new AssertionError(b + " leaves the picture at " + size + " " + mirrored + " " + x + "," + y);
                for (TouchControls.Button o : TouchControls.Button.values()) if (o != b && Math.hypot(x - t.x(o), y - t.y(o)) < r + t.radius(o) - 12) throw new AssertionError(b + " covers " + o + " at " + size + " " + mirrored);
            }
            check(t.x(TouchControls.Button.LEFT) < t.x(TouchControls.Button.RIGHT) && (t.x(TouchControls.Button.LEFT) > 480) == mirrored && t.at(480, 270) == null, "layout " + size + (mirrored ? " mirrored" : ""));
        }
        t.set(500, 0, false); check(t.size() == 130 && t.opacity() == 10, "settings are limited");
        check(TouchControls.spellAt(0, 0) == -1 && TouchControls.spellAt(288 + 51, 127 + 129) == 0 && TouchControls.spellAt(288 + 51 + 3 * 96, 127 + 129 + 120) == 11, "weapon panel cells");

        try (GogArchive a = new GogArchive(new File(args[0]))) {
            PcxImage panel = PcxImage.decode(a.read("Data/Panel.pcx"), true);
            SpriteFrames f = new SpriteFrames(a.read("Data/PANEL.FRM"), panel.width, panel.height);
            for (String n : "h_bubble f_heart w_bubble wf_bubble wa_bubble we_bubble r_stone w_stone g_stone Money Head1 Head2 Boss_Panel Boss_Life".split(" ")) f.get(n);
            new SpriteFrames(a.read("Data/weapanel.frm"), 384, Integer.MAX_VALUE).get("cursor");
            check(new SpriteFrames(a.read("Data/fonts.frm"), 200, 100).get("vikingfont_0").width == 16, "HUD frames exist");
            GameSession s = new GameSession(a, File.createTempFile("hud", ".bod"), new GameSession.Host() {
                @Override public void prepareLevel(OriginalLevel next) {}
                @Override public void sound(Sound sound) {}
            });
            s.startCampaign(true); check(s.combat.health == 20 && s.maxHealth() == 20, "first hero has 20 health");
            s.startCampaign(false); check(s.combat.health == 25 && s.maxHealth() == 25, "second hero has 25 health");
            s.save(); s.combat.health = 1; s.restore(); check(s.combat.health == 25, "25 health survives a save");
            s.paused = false; s.combat.health = 0; s.step(); check(s.retry() && s.combat.health == 25, "and a retry");
            s.paused = false; s.choosing = true; float time = s.time; s.step(); check(s.time == time, "the weapon panel stops the world"); s.choosing = false;
            s.combat.shield = true; check(!s.combat.selectSpell(11) && s.combat.shield, "a locked weapon is refused");
            s.combat.abilityLevels[0] = 1; check(s.combat.selectSpell(0) && !s.combat.shield && s.combat.selectedSpell == 0, "a new weapon ends the shield");
        }
        System.out.println("HUD TESTS PASSED");
    }
}
