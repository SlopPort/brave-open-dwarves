package org.braveopendwarves.data;

import java.io.IOException;
import java.util.*;

/**
 * T-27..T-31: creatures and shots of Brave Dwarves 2 on the hero's screen. Rules read from the program, addresses B0x...
 * PORT: the game also moves creatures of the screens seen just before; here they wait, heal and come back by the clock.
 */
public final class Bd2Life {
    private static final int IDLE = 1, GROUND = 2, FALL = 3, HOP = 4, LEAP = 5, STAIRS = 6, DEAD = 7, FLY = 8, SWIM = 9, RISE = 10, SINK = 11, THREAD = 12, EYE_RISE = 13, EYE_LOOK = 14, EYE_AWAY = 15, EYE_DOWN = 16, BLOCK = 18, HIDDEN = 0;
    private static final int WIDTH = Bd2World.WIDTH, HEIGHT = Bd2World.HEIGHT, CELL = Bd2World.CELL, COLUMNS = Bd2World.COLUMNS, ROWS = Bd2World.ROWS, NEVER = 0x7fffffff, SHOTS = 100, MOST = 32;

    /** B0x401be0: the animation goes on by at most one frame in a tick; an unknown name gives the first animation. */
    public static final class Clip {
        public final SpriteScript script; public final String folder; private SpriteScript.Animation now; private int index; private long since;
        Clip(SpriteScript s, String folder) { script = s; this.folder = folder; now = s.animations.isEmpty() ? new SpriteScript.Animation("") : s.animations.values().iterator().next(); }
        void play(String name, long time) {
            if (script.animations.isEmpty()) return; SpriteScript.Animation a = script.animation(name); if (a == null) a = script.animations.values().iterator().next();
            if (a != now) { now = a; index = 0; since = time; return; }
            if (now.frames.isEmpty() || time - since < now.frames.get(index).delay) return;
            since = time; if (++index < now.frames.size()) return; index = 0; SpriteScript.Animation n = now.next == null ? null : script.animation(now.next); if (n != null) now = n;
        }
        /** The event of the frame which is on now. */
        boolean at(String event) { return !now.frames.isEmpty() && event.equalsIgnoreCase(now.frames.get(index).event); }
        public SpriteScript.Frame frame() { return now.frames.isEmpty() ? null : now.frames.get(index); }
    }
    /** DEFAULT_WEAPON of a creature: the muzzle and up to six weapons. */
    static final class Belt { int x, y; final Bd2Catalog.Weapon[] slots = new Bd2Catalog.Weapon[6]; }

    public static final class Shot {
        public final Bd2Catalog.Weapon weapon; public final Clip clip; public float x, y; public boolean invisible;
        final int side, width, height; boolean solid, through; float angle, speed, range, strength, vx, vy, base, first; int count, life, turn, state, mode, kind, way; long hit = -1; String effect; Shot core; boolean caught;
        Shot(Bd2Catalog.Weapon w, Clip c, int side, float x, float y, int angle) {
            weapon = w; clip = c; this.side = side; this.x = x; this.y = y; this.angle = (angle % 360 + 360) % 360; width = c.script.width; height = c.script.height; solid = w.solid; through = w.throughWalls; invisible = w.invisible;
            speed = (w.speed == 0 ? 1 : w.speed) * .5f; range = w.range; strength = w.strength; turn = w.movementValues[0]; life = (int) (range / (speed + speed)); effect = w.hitEffect == null ? "" : w.hitEffect.split(",")[0].trim();
        }
    }
    public static final class Beast {
        public final int type; public int x, y, facing; public float health; public final Clip clip; final Belt belt; public boolean gone; int side = 1;
        final int width, height, startX, startY, startFacing; final float most; final boolean boss, summoned; long until, back, toggle, lastTurn = -1000000;
        int state, saved, home, slot, reach, falling, alert, tx, ty, fx, fy, lastX, lastY, stairsWay = 4, stairsSlope = 4, anchorX, anchorY; float speed = 2, kept, fast, base = 2, lift; final float jump = 160;
        boolean alive = true, go = true, striking, ready = true;
        boolean hops, leaps, stairs, drops, attacks, moving, shoots, aims, walks = true, pack, perches, awake, own;
        final long[] next = new long[6], trailTime = new long[20]; final int[] trailX = new int[20], trailY = new int[20]; int choice, limit; long away;
        Beast(int type, Clip c, Belt b, int x, int y, int facing, float health, boolean boss, boolean summoned) {
            this.type = type; clip = c; belt = b; this.x = startX = x; this.y = startY = y; this.facing = startFacing = facing; this.health = most = health; this.boss = boss; this.summoned = summoned;
            width = c.script.bodyWidth > 0 ? c.script.bodyWidth : 16; height = c.script.bodyHeight > 0 ? c.script.bodyHeight : c.script.height; Arrays.fill(trailTime, -1);
        }
        public boolean dead() { return state == DEAD; }
        public boolean alive() { return alive; }
        /** Beginning of the bar of a boss, 0..1. */
        public float share() { return Math.max(0, health / most); }
        public boolean boss() { return boss; }
    }

    private final Bd2World world; private final Bd2Catalog catalog; private final Bd2World.Source source; private final Random dice = new Random(1);
    private final Map<Integer, List<Beast>> all = new HashMap<Integer, List<Beast>>(); private final Map<String, SpriteScript> scripts = new java.util.concurrent.ConcurrentHashMap<String, SpriteScript>(); private final Map<Integer, Belt> belts = new HashMap<Integer, Belt>();
    public List<Beast> beasts = new ArrayList<Beast>(); public final List<Shot> shots = new ArrayList<Shot>();

    Bd2Life(Bd2World w, Bd2Catalog c, Bd2World.Source s) { world = w; catalog = c; source = s; }
    private long now() { return world.tick * Bd2World.TICK; }
    private int roll(int n) { return dice.nextInt(n); }
    Clip clip(String text) throws IOException { SpriteScript s = scripts.get(text); if (s == null) scripts.put(text, s = new SpriteScript(source.read(text), true)); return new Clip(s, text.substring(0, text.lastIndexOf('/') + 1)); }
    private String folder(int type) { String n = catalog.creature(type); return n == null ? null : "Data/Creatures/" + n.replace('\\', '/') + "/"; }
    Clip creature(int type) throws IOException { return clip(folder(type) + "Creature.ini"); }
    private Clip picture(Bd2Catalog.Weapon w) throws IOException { return clip("Data/Weapon/Images/" + w.name.replaceAll("[0-9]$", "") + ".anm"); }
    /** Everything the creatures of a room will need; may be called from another thread. */
    void prepare(Bd2Room r) throws IOException { for (Bd2Room.Creature k : r.creatures) if (catalog.creature(k.kind) != null) creature(k.kind); }
    /** B0x414760 */
    Belt belt(int type) throws IOException {
        Belt b = belts.get(type); if (b != null) return b; b = new Belt(); String n = folder(type) + "Defweapon.ini";
        if (source.contains(n)) for (Bd2Script.Block k : new Bd2Script(source.read(n)).all("DEFAULT_WEAPON")) {
            b.x = k.number("OFFSETX", 0); b.y = k.number("OFFSETY", 0);
            for (int i = 0; i < 6; i++) { String s = k.text("SLOT" + (i + 1)); if (s == null) continue; b.slots[i] = catalog.weapons.get(s.split(",")[0].trim().toLowerCase(Locale.ROOT) + (Math.max(0, k.number("SLOT" + (i + 1), 1, 1) - 1))); }
        }
        belts.put(type, b); return b;
    }

    /** The hero comes to a screen: shots are gone, creatures which waited long enough are back. */
    void enter(Bd2World.Screen s) throws IOException {
        for (Beast b : beasts) b.away = world.tick; shots.clear(); int k = s.a * 1000 + s.b; List<Beast> l = all.get(k);
        if (l == null) { all.put(k, l = new ArrayList<Beast>()); for (Bd2Room.Creature c : s.room.creatures) if (l.size() < MOST && c.kind > 2 && c.kind <= 23 && catalog.creature(c.kind) != null) l.add(make(c.kind, c.x, c.y, c.marked ? 1 : 0, c.c, (c.d & 1) != 0, false)); }
        beasts = l;
        for (Iterator<Beast> i = l.iterator(); i.hasNext();) { Beast b = i.next(); if (b.summoned) { i.remove(); continue; }
            if (b.state == DEAD) { if (b.back <= now()) { b.state = b.home; b.alive = true; b.speed = b.base; b.health = b.most; b.x = b.startX; b.y = b.startY; b.fx = b.fy = 0; if (b.pack) { b.alert = 1; b.speed = b.fast; } } } // B0x417610
            else b.health = Math.min(b.most, b.health + world.tick - b.away);
            b.striking = false; }
    }
    /** Places a creature by hand, for tests. */
    public Beast put(int type, int x, int y, int facing, int health, boolean boss) throws IOException { beasts.clear(); shots.clear(); Beast b = make(type, x, y, facing, health, boss, false); beasts.add(b); return b; }
    /** The constructors behind B0x414c10. */
    private Beast make(int type, int x, int y, int facing, int health, boolean boss, boolean summoned) throws IOException {
        Beast b = new Beast(type, creature(type), belt(type), x, y, facing, health, boss, summoned); b.state = GROUND; b.reach = b.width / 4;
        switch (type) {
            case 3: b.hops = b.stairs = b.drops = b.attacks = b.aims = b.leaps = true; break;
            case 4: b.attacks = true; break;
            case 5: b.hops = b.stairs = b.drops = b.attacks = true; b.speed = 3; break;
            case 6: b.state = FLY; b.aims = b.pack = b.perches = true; b.fast = 4 + roll(2); b.alert = 1; break;
            case 7: b.state = SWIM; b.attacks = true; b.base = b.speed = 2 + roll(2); break;
            case 8: b.base = b.speed = b.kept = 0; b.state = HIDDEN; b.alive = false; b.shoots = true; break;
            case 10: b.state = SWIM; b.shoots = b.aims = true; break;
            case 11: b.state = THREAD; b.walks = false; b.base = b.speed = 4; b.facing = 3; b.anchorX = x; b.anchorY = y; break;
            case 12: b.attacks = true; b.base = b.speed = 0; break;
            case 13: b.moving = true; break;
            case 14: b.state = SWIM; b.shoots = b.aims = true; b.base = b.speed = b.kept = 0; break;
            case 15: b.base = b.speed = 0; b.shoots = true; break;
            case 16: b.state = FLY; b.aims = b.pack = true; b.fast = b.base + 3; b.alert = 1; b.speed = 0; break;
            case 17: b.alive = false; b.state = HIDDEN; b.speed = 0; b.moving = true; b.base = 3; b.own = true; break;
            case 18: b.state = FLY; b.alive = false; b.alert = 1; b.slot = roll(2); break;
            case 19: b.shoots = b.awake = b.own = true; b.reach = 800; b.walks = false; b.speed = 0; b.health = 100000; b.limit = roll(5) + 3; break;
            case 20: b.state = FLY; b.shoots = b.aims = b.moving = true; b.facing = 1; b.base = 3; break;
            case 21: case 23: b.walks = false; b.speed = 0; b.reach = 800; b.shoots = b.awake = true; break;
            case 22: b.speed = 0; b.reach = 800; b.shoots = true; break;
            default:
        }
        b.home = b.state; if (type == 19) b.health = health; return b;
    }

    // ---- the ground, the same rules as for the hero but with the size of the creature ----
    private boolean solid(int x, int y) { return world.cell(Math.max(0, Math.min(ROWS - 1, y / CELL)), Math.max(0, Math.min(COLUMNS - 1, x / CELL)), 1); }
    private boolean wet(int x, int y) { return world.screen.water[Math.max(0, Math.min(ROWS - 1, y / CELL)) * COLUMNS + Math.max(0, Math.min(COLUMNS - 1, x / CELL))] != 0; }
    private boolean columns(int row, int x, int w, int bit) { for (int c = Math.max(0, (x - w / 2) / CELL); c <= Math.min(COLUMNS - 1, (x + w / 2) / CELL); c++) if (world.cell(row, c, bit)) return true; return false; }
    private boolean grounded(Beast b, int below) {
        int r = Math.max(0, (b.y + below + 1) / CELL); if (r >= ROWS) return false; int above = Math.max(0, r - 1);
        for (int c = Math.max(0, (b.x - b.width / 2) / CELL); c <= Math.min(COLUMNS - 1, (b.x + b.width / 2) / CELL); c++) if (world.cell(r, c, 1) && !world.cell(above, c, 1)) return true;
        return false;
    }
    private boolean rise(Beast b) { int at = b.y; while (at >= 0 && columns(at / CELL, b.x, b.width, 1)) at--; if (at < 0 || b.state == FALL && b.y - at > 10) return false; b.y = at; return true; }
    private boolean wall(Beast b) {
        if (b.facing > 1) return false; int c = Math.max(0, Math.min(COLUMNS - 1, b.facing == 0 ? (b.x - b.width / 2) / CELL - 1 : (b.x + b.width / 2) / CELL + 1)), bottom = Math.min(ROWS - 1, b.y / CELL - (b.state == GROUND ? 1 : 0));
        for (int r = Math.max(0, (b.y - b.height) / CELL); r <= bottom; r++) if (world.cell(r, c, 1)) return true; return false;
    }
    private boolean ceiling(Beast b) { int r = (b.y - b.height) / CELL; return r >= 0 && columns(r, b.x, b.width, 1); }
    private boolean onStairs(Beast b) { return b.y + 1 >= HEIGHT || columns((b.y + 1) / CELL, b.x, 32, 2); }
    private boolean stairs(Beast b) {
        int c = b.x / CELL, r = b.y / CELL; if (!world.cell((b.y + 1) / CELL, c, 2) && !world.cell(r, c, 2)) { b.stairsWay = 4; return false; }
        if (b.stairsWay == 4) { b.stairsWay = world.cell(r, c, 2) ? 2 : 3; if (world.cell(r - 1, c + 1, 2)) b.stairsSlope = 1; if (world.cell(r - 1, c - 1, 2)) b.stairsSlope = 0; if (world.cell(r + 2, c - 1, 2)) b.stairsSlope = 1; if (world.cell(r + 2, c + 1, 2)) b.stairsSlope = 0; }
        return true;
    }
    private void mount(Beast b) {
        b.state = STAIRS; int c = b.x / CELL, r = b.y / CELL; if (!world.cell(r, c, 2)) r++; b.anchorY = r * CELL; b.anchorX = c * CELL + 8;
        if (b.stairsSlope == 1) { if (world.cell(r, c + 1, 2)) b.anchorX = c * CELL + 24; } else if (!world.cell(r, c + 1, 2)) b.anchorX = c * CELL - 8;
    }
    private void follow(Beast b) {
        if (!world.cell(b.y / CELL, b.x / CELL, 2) && b.stairsWay == 3 && b.stairsSlope == 0 && b.x <= b.anchorX) return;
        int v = b.stairsSlope == 0 ? b.anchorY - b.anchorX + b.x : b.stairsSlope == 1 ? b.anchorY + b.anchorX - b.x : b.y; if ((v <= b.y || b.stairsWay != 2) && (b.y <= v || b.stairsWay != 3)) b.y = v;
    }
    /** B0x413c10: is there room to jump onto the wall ahead. */
    private boolean headroom(Beast b) {
        int c = Math.max(0, Math.min(COLUMNS - 1, b.facing == 0 ? (b.x - b.width / 2) / CELL - 1 : (b.x + b.width / 2) / CELL + 1));
        for (int r = Math.max(0, (b.y - b.height) / CELL - 4); r <= Math.min(ROWS - 1, b.y / CELL - 4); r++) if (world.cell(r, c, 1)) return false; return true;
    }
    /** B0x413d10: how far down is the ground; NEVER over water or an abyss. */
    private int drop(Beast b) { for (int y = b.y; y < HEIGHT && !wet(b.x, y); y += CELL) if (grounded(b, y - b.y)) return y - b.y; return NEVER; }
    /** B0x413a90: a gap of at most five cells with free air above it. */
    private boolean gap(Beast b) {
        int way = b.facing == 0 ? -1 : 1, c = b.x / CELL, n = 0; if (c < 0) return false; while (c >= 0 && c < COLUMNS && !world.cell((b.y + 1) / CELL, c, 1)) { c += way; n++; }
        if (c <= 0 || c > 48 || n >= 6) return false; int from = Math.max(0, Math.min(49, Math.min(b.x / CELL, b.x / CELL + way * 5))), to = Math.max(0, Math.min(49, Math.max(b.x / CELL, b.x / CELL + way * 5)));
        for (int k = from; k < to; k++) for (int r = Math.max(0, (b.y - b.height - 64) / CELL); r < b.y / CELL; r++) if (world.cell(r, k, 1)) return false; return true;
    }
    /** B0x413480: true when it wants to go on, or has been at this place within three seconds. */
    private boolean trail(Beast b) {
        if (b.go) return true; int free = -1; for (int i = 0; i < 20; i++) { if (b.trailTime[i] >= 0 && b.trailTime[i] + 3000 < now()) b.trailTime[i] = -1; if (b.trailTime[i] < 0) { if (free < 0) free = i; } else if (b.trailX[i] - 8 <= b.x && b.x < b.trailX[i] + 8 && b.trailY[i] - 8 <= b.y && b.y < b.trailY[i] + 8) return true; }
        if (free >= 0) { b.trailTime[free] = now(); b.trailX[free] = b.x; b.trailY[free] = b.y; } return false;
    }
    private void turn(Beast b) { if (b.lastTurn + 500 < now() && b.facing < 2) { b.facing ^= 1; b.lastTurn = now(); } }
    /** B0x413800 */
    private boolean blocked(int x, int y, int tx, int ty) { int n = (int) Math.sqrt((tx - x) * (tx - x) + (ty - y) * (ty - y)); for (int i = 0; i < n; i += 4) { int py = y + (ty - y) * i / n; if (py < 0 || solid(x + (tx - x) * i / n, py)) return true; } return false; }
    private int distance(Beast b) { int dx = px - b.x, dy = py - b.y; return (int) Math.sqrt(dx * dx + dy * dy); }
    /** B0x4138c0, B0x416ae0 */
    private boolean sees(Beast b) {
        if (!seen) return false; int middle = py - ph / 2;
        if (b.type == 20) { b.moving = b.go; int a = angle(b, 0, -b.height / 2, 0, -b.height); if (!(b.facing == 1 ? a >= 15 && a < 45 : a >= 135 && a < 165)) return distance(b) < 50; }
        if (b.aims) return !blocked(b.x, Math.max(0, b.y - b.height / 2), px, Math.max(0, middle));
        int top = b.y - b.height, bottom = b.y, left = b.x, right = b.x; if (b.facing == 0) left -= WIDTH; else if (b.facing == 1) right += WIDTH; else if (b.facing == 3) { top = b.y; bottom = b.y + HEIGHT; left -= b.width; right += b.width; } else return false;
        if (Math.min(right, px + pw / 2) < Math.max(left, px - pw / 2) || Math.min(bottom, py) < Math.max(top, py - ph)) return false;
        return !b.walks || !blocked(b.x, b.y - b.height / 2, px, middle) && !blocked(b.x, b.y, px, middle);
    }
    private int angle(Beast b, int fx, int fy, int tx, int ty) { return ((int) Math.toDegrees(Math.atan2(py + ty - b.y - fy, px + tx - b.x - fx)) + 360) % 360; }
    private int toward(Beast b) { return b.x < px ? 1 : 0; }

    // ---- creatures ----
    /** B0x409c30, B0x409f30: whom the creature is after; the hero's helpers and the others hunt each other. */
    private int px, py, ph, pw; private boolean seen;
    private void look(Beast b) {
        Beast best = null; float d = 1e12f; seen = b.side != 0 && world.state != Bd2World.DEAD; px = world.x; py = world.y; ph = Bd2World.BODY_HEIGHT; pw = Bd2World.BODY_WIDTH; if (seen) d = square(world.x - b.x, world.y - b.y);
        for (Beast o : beasts) if (o.alive && o.side != b.side && square(o.x - b.x, o.y - b.y) < d) { d = square(o.x - b.x, o.y - b.y); best = o; }
        if (best != null) { seen = true; px = best.x; py = best.y; ph = best.height; pw = best.width; }
    }
    private static float square(float x, float y) { return x * x + y * y; }
    private boolean alarmed(int type, int side) { if (world.silence) return false; for (Beast b : beasts) if (b.alive && b.side == side && b.type == type && b.alert == 2) return true; return false; }
    /** B0x412d90: one which has seen the hero wakes the others of its kind. */
    private void alarm(Beast by) { if (world.silence) return; for (Beast b : beasts) if (b.alive && b.side == by.side && b.type == by.type && b != by && b.alert < 1) { b.alert = 1; b.speed = by.fast; aim(b); } }
    /** B0x412df0: the next point of a flight; near the hero when somebody of the kind sees the hero. */
    private void aim(Beast b) {
        boolean hunt = b.alert > 0 && seen && alarmed(b.type, b.side); int left = 1000;
        while (left-- > 0) {
            if (hunt) { b.tx = Math.max(50, Math.min(750, px - 100 + roll(200))); b.ty = Math.max(50, Math.min(494, py - ph / 2 - 100 + roll(200))); if (b.tx != b.x && b.ty != b.y && !wet(b.tx, b.ty) && !solid(b.tx, b.ty)) break; continue; }
            b.tx = roll(700) + 50; b.ty = roll(444) + 50; if (solid(b.tx, b.ty) || wet(b.tx, b.ty)) continue; if (b.tx == b.x || b.ty == b.y) continue;
            if (!b.perches || b.alert == 0) break; // bats look for a ceiling to hang from
            while (b.ty >= 0 && !solid(b.tx, b.ty)) b.ty -= CELL; if (b.ty < 0) continue; while (b.ty < HEIGHT && solid(b.tx, b.ty)) b.ty++; if (b.ty < HEIGHT) { b.ty += b.height; break; }
        }
        if (b.walks) b.facing = b.x <= b.tx ? 1 : 0; b.fx = b.x; b.fy = b.y;
    }
    private boolean arrived(Beast b) { return b.fx == 0 && b.fy == 0 || b.x <= Math.min(b.fx, b.tx) || b.x >= Math.max(b.fx, b.tx) || b.y <= Math.min(b.fy, b.ty) || b.y >= Math.max(b.fy, b.ty); }
    private void straight(Beast b) throws IOException { if (b.alive) fire(b, b.facing != 0 ? 0 : 180); }

    void step() throws IOException {
        for (int i = 0; i < beasts.size(); i++) { Beast b = beasts.get(i); if (!b.gone) before(b); }
        for (Iterator<Beast> i = beasts.iterator(); i.hasNext();) if (i.next().gone) i.remove();
        for (int pass = 0; pass < 2; pass++) flight(pass);
    }
    /** What each kind does before the common part. */
    private void before(Beast b) throws IOException {
        if (b.state == DEAD) return; look(b); boolean hero = seen;
        switch (b.type) {
            case 6: // B0x415be0
                if (b.alive) {
                    boolean alarm = alarmed(6, b.side);
                    if (b.alert > 0 && arrived(b)) { aim(b); if (!alarm && (b.y <= b.height || solid(b.x, b.y - b.height) || solid(b.x, b.y - b.height - 1))) { b.alert = -1; b.speed = 0; } }
                    if (hero && distance(b) < 200) { if (b.alert < 1) world.sounds.add("Creatures.Bat"); if (b.alert < 2) { b.alert = 2; aim(b); } b.speed = b.fast; b.alert = 2; alarm(b); } else if (b.alert == 2) b.alert = 1;
                }
                straight(b); break;
            case 8: // B0x415920
                b.own = true; if (b.state == IDLE) b.state = b.saved;
                if (b.state == HIDDEN) { b.alive = b.shoots = false; if (hero && b.go) { b.facing = toward(b); b.state = RISE; world.sounds.add("Creatures.Skel_Archer"); } b.clip.play("Wait", now()); }
                else if (b.state == GROUND) { b.own = false; b.shoots = true; if (!b.striking && !b.go) { b.state = SINK; world.sounds.add("Creatures.Skel_Down"); } }
                else if (b.state == RISE) { b.shoots = false; if (b.clip.at("RiseEnd")) { b.state = GROUND; b.shoots = true; } b.clip.play("RISE", now()); b.alive = b.ready = true; }
                else if (b.state == SINK) { b.shoots = false; if (b.clip.at("DownEnd")) { b.state = HIDDEN; b.alive = false; } b.clip.play("DOWN", now()); }
                break;
            case 9: straight(b); break;
            case 11: // B0x418120
                if (b.state == IDLE) b.state = b.saved;
                if (b.state == GROUND) { if (grounded(b, 0) || b.y >= HEIGHT - 1) b.facing = 2; if (b.y < b.anchorY) { b.y = b.anchorY; b.state = THREAD; b.facing = 3; } }
                else if (b.state == THREAD) { b.anchorX = b.x; b.anchorY = b.y; b.facing = 3; if (hero && sees(b) && !blocked(b.x, b.y, px, py - ph / 2)) { b.state = GROUND; world.sounds.add("Creatures.Spider"); } }
                straight(b); break;
            case 12: if (hero) b.speed = b.go && !b.striking ? 2 : 0; break; // B0x418070
            case 13: // B0x4163b0
                if (b.state == IDLE) { if (b.go) b.speed = b.base; } else if (b.state == GROUND && b.clip.at("GoBegin") && !b.go && !b.striking) { if (b.speed != 0) world.sounds.add("Creatures.Frog"); b.speed = 0; }
                straight(b); break;
            case 14: // B0x4174e0
                if (b.fy == 0) { b.fy = b.y - 20; b.ty = b.y + 20; }
                if (!b.striking && b.state == IDLE) { if ((world.tick & 1) != 0) b.y += b.ty < b.fy ? -1 : 1; b.lastY = b.y; if (b.y == b.ty) { int t = b.ty; b.ty = b.fy; b.fy = t; } b.facing = hero ? toward(b) : b.go ? 0 : 1; }
                break;
            case 15: if (hero && b.facing != toward(b) && !b.striking) turn(b); break; // B0x416130
            case 16: // B0x415e40
                if (b.alive) {
                    boolean alarm = alarmed(16, b.side);
                    if (b.alert > 0 && arrived(b)) { aim(b); if (alarm) b.speed = b.fast; else { if (b.speed != 0) b.go = false; b.speed = b.go ? b.base : 0; } }
                    if (hero && distance(b) < 200) { if (b.alert < 2) { b.alert = 2; aim(b); } b.speed = b.fast; alarm(b); } else if (b.alert == 2) b.alert = 1;
                }
                if (hero && b.speed == 0) b.facing = b.x <= px ? 1 : 0; straight(b); break;
            case 17: ghost(b, hero); return;
            case 18: if (arrived(b)) { aim(b); if (b.speed != 0) b.go = false; b.speed = b.go ? b.base : 0; } break; // B0x4162a0
            case 19: gribarus(b, hero); return;
            case 20: // B0x416cd0
                if (!sees(b)) b.ready = false; if (hero && b.speed == 0) b.facing = b.x <= px ? 1 : 0;
                if (arrived(b) && b.side == 0) { // follows the hero
                    b.fx = b.x; b.fy = b.y; for (int n = 0; n < 1000; n++) { b.tx = Math.max(12, Math.min(788, world.x - 25 + roll(50))); b.ty = Math.max(12, Math.min(532, 25 + roll(494))); if (!wet(b.tx, b.ty) && !solid(b.tx, b.ty) && b.tx != b.fx && b.ty != b.fy) break; } b.speed = b.base;
                } else if (arrived(b)) { b.fx = b.x; b.fy = b.y; for (int n = 0; n < 1000; n++) { b.tx = roll(700) + 50; b.ty = roll(444) + 50; if (!wet(b.tx, b.ty) && !solid(b.tx, b.ty) && b.tx != b.fx && b.ty != b.fy) break; } b.speed = 0; b.go = false; }
                if (b.go) b.speed = b.base; if (b.speed != 0) b.facing = b.x <= b.tx ? 1 : 0; break;
            case 22: knight(b, hero); break;
            default:
        }
        common(b, hero);
    }
    /** B0x416570: an eye opens somewhere, looks round, and when it sees the hero the ghost comes out and flies through once. */
    private void ghost(Beast b, boolean hero) throws IOException {
        if (!hero) { b.state = HIDDEN; return; } if (b.toggle < now()) { b.go = !b.go; b.toggle = now() + roll(10000); }
        switch (b.state) {
            case HIDDEN: b.clip.play("EMPTY", now()); if (b.go) b.state = EYE_RISE; break;
            case FLY: common(b, true); fire(b, b.facing != 0 ? 0 : 180); if (arrived(b)) { b.state = SINK; b.speed = 0; } break;
            case RISE: b.clip.play("RISE", now());
                if (b.clip.at("END_RISE")) { world.sounds.add("Creatures.Ghost"); b.fx = b.x; b.fy = b.y; b.tx = Math.max(1, Math.min(799, px - 5 + roll(10))); b.ty = Math.max(1, Math.min(543, py - 5 + roll(10))); if (b.fx != b.tx && b.fy != b.ty) { b.state = FLY; b.speed = b.base; } b.facing = b.x <= b.tx ? 1 : 0; } break;
            case SINK: b.clip.play("DOWN", now()); if (b.clip.at("END_DOWN")) hide(b); break;
            case EYE_RISE: b.clip.play("EYE_RISE", now()); if (b.clip.at("END_EYE_RISE")) { b.ready = false; b.facing = roll(2); b.state = EYE_LOOK; } break;
            case EYE_LOOK: b.clip.play("EYE_LOOK", now()); if (b.clip.at("END_EYE_LOOK")) b.ready = true; if (b.clip.at("BEGIN_EYE_LOOK") && b.ready) { b.state = EYE_AWAY; turn(b); }
                if (b.clip.at("SEEK") && !world.silence && !blocked(b.x, b.y + b.belt.y, px, py - ph / 2)) b.state = RISE; break;
            case EYE_AWAY: b.clip.play("EYE_LOOK", now()); if (b.clip.at("END_EYE_LOOK")) b.state = EYE_DOWN; break;
            case EYE_DOWN: b.clip.play("EYE_DOWN", now()); if (b.clip.at("END_EYE_DOWN")) { hide(b); b.go = false; } break;
            default: b.state = HIDDEN;
        }
    }
    private void hide(Beast b) { b.state = HIDDEN; b.speed = 0; b.x = roll(700) + 50; b.y = roll(444) + 50; }
    /** B0x412050: the great plant holds its shots around itself and lets them go together. */
    private void gribarus(Beast b, boolean hero) throws IOException {
        if (hero) {
            if (b.clip.at("End")) b.choice = roll(3); int held = 0; if (b.choice == 2) for (Shot s : shots) if (s.weapon.name.startsWith("bt_gribarus") && s.mode == 100) held++;
            if (b.choice == 2 && held >= b.limit) {
                int what = roll(4); for (Iterator<Shot> i = shots.iterator(); i.hasNext();) { Shot s = i.next(); if (!s.weapon.name.startsWith("bt_gribarus") || s.mode != 100) continue; s.mode = 101 + what; if (what == 0) s.turn = roll(3) + 1; else if (what != 2) { i.remove(); summon(what == 1 ? 16 : 6, (int) s.x, (int) s.y, 1); } }
                b.limit = roll(5) + 3;
            }
        }
        common(b, hero); b.clip.play(b.choice == 0 ? "Stay1" : b.choice == 1 ? "Stay2" : "Explode", now());
    }
    /** B0x40f6d0: helpers stay for a short time. */
    void summon(int type, int x, int y, int side) throws IOException {
        if (beasts.size() >= MOST || catalog.creature(type) == null) return; Beast s = make(type, Math.max(0, Math.min(799, x)), Math.max(0, Math.min(543, y)), 0, catalog.life(type), false, true); s.side = side;
        if (type == 20) { s.until = now() + 25000 + roll(10000); s.speed = s.base; } else { s.until = now() + 5000 + roll(10000); s.speed = s.fast; world.sounds.add("Creatures.Bat"); } beasts.add(s);
    }
    /** B0x4123d0: the knight jumps at the hero and blocks when it has landed. */
    private void knight(Beast b, boolean hero) throws IOException {
        if (b.state == IDLE) b.state = b.saved;
        if (b.state == GROUND) {
            b.own = false; b.slot = 0; b.speed = 0; if (!b.go || !hero || b.striking) return; b.facing = toward(b); int d = distance(b); if (d <= 55) return; b.go = false; b.state = HOP;
            b.lift = d < 120 ? (d * 5 - 250) * 10 / 65 + 50 : d < 210 ? (d * 5 - 575) * 10 / 90 + 100 : d < 310 ? (d * 5 - 1025) * 10 / 100 + 150 : d < 450 ? (d * 5 - 1525) * 10 / 140 + 200 : 251;
        } else if (b.state == FALL || b.state == HOP) {
            if (b.state == FALL && !wall(b)) b.x += b.facing != 0 ? (int) b.speed : -(int) b.speed;
            b.own = true; if (b.speed != 0 && grounded(b, 5)) { b.toggle = now() + 1000; b.y += 5; b.state = BLOCK; b.slot = 0; straight(b); }
            b.speed = 6; if (b.state == BLOCK) return; boolean high = b.lift >= 150; if (b.state == HOP || !high) { b.slot = 1; straight(b); }
            b.clip.play(b.state == HOP ? high ? "Jump0" : "Jump1" : high ? "Jump3" : "Jump2", now());
        } else if (b.state == BLOCK) {
            b.own = true; b.slot = 1; b.speed = 0; straight(b); if (hero) { b.facing = toward(b); b.slot = 0; if (sees(b) && distance(b) < b.reach || b.go && roll(100) < 5) b.state = GROUND; } if (b.toggle < now()) b.state = GROUND; b.clip.play("Block", now());
        }
    }
    /** B0x417610 */
    private void common(Beast b, boolean hero) throws IOException {
        int v = (int) b.speed; if (b.summoned && (!hero || b.until < now())) { die(b); return; } if (!hero && b.health < b.most) b.health++;
        if (b.state == IDLE) b.state = b.saved;
        if (b.toggle < now()) { b.go = !b.go; b.toggle = now() + (roll(5) + 3) * 1000; for (int i = 1; i <= 6; i++) if (b.belt.slots[(b.slot + i) % 6] != null) { b.slot = (b.slot + i) % 6; break; } if (b.type == 18) b.slot = roll(2); }
        int side = b.facing == 0 ? -1 : 1;
        switch (b.state) {
            case GROUND: ground(b, v, hero); break;
            case HOP: case LEAP: if (!wall(b)) b.x += side * v; break;
            case STAIRS: b.x += side * v; follow(b); break;
            case FLY:
                if (b.ty != b.fy && b.tx != b.fx && b.speed != 0) { int dx = b.tx - b.fx, dy = b.ty - b.fy;
                    if (Math.abs(dx) > Math.abs(dy)) { b.x += dx > 0 ? v : -v; b.y = (int) ((float) ((b.x - b.fx) * dy) / dx + b.fy); } else { b.y += dy > 0 ? v : -v; b.x = (int) ((float) ((b.y - b.fy) * dx) / dy + b.fx); } }
                break;
            case SWIM: if (b.facing < 2 && !wall(b)) b.x += side * v; if (wall(b)) turn(b); break;
            default:
        }
        if (b.x + b.width / 2 > WIDTH) { b.facing = 0; b.stairsWay = b.stairsWay == 2 ? 3 : 2; } if (b.x - b.width / 2 < 0) { b.facing = 1; b.stairsWay = b.stairsWay == 2 ? 3 : 2; }
        strike(b, hero && (b.state == GROUND || b.state == SWIM || b.state == FLY)); if (b.gone) return;
        if ((b.attacks || b.shoots) && b.next[b.slot] < now()) b.ready = true;
        body(b);
    }
    private void ground(Beast b, int v, boolean hero) {
        if (b.facing == 2) b.y -= v; else if (b.facing == 3) b.y += v; else if (!wall(b)) b.x += b.facing == 0 ? -v : v;
        if (!b.walks) return; int side = b.facing == 0 ? -1 : 1;
        if (wall(b)) {
            if (!b.hops || !headroom(b) || !trail(b) && (!b.aims || !hero || !sees(b))) { for (int i = 0; i < WIDTH && wall(b); i++) b.x -= side; turn(b); return; }
            b.state = HOP; b.lift = b.jump;
        }
        b.x += side * 16; boolean back = false; int d = drop(b);
        if (d > 16) { if (!b.drops || d == NEVER || !trail(b)) back = true; if (b.leaps && gap(b) && (trail(b) || b.aims && hero && sees(b))) { b.state = LEAP; b.lift = b.jump; back = false; } }
        b.x -= side * 16; if (back) turn(b);
        if (b.stairs && stairs(b) && !b.striking && (b.stairsWay == 2 && b.facing == b.stairsSlope || b.stairsWay == 3 && b.facing != b.stairsSlope) && trail(b) && (!b.aims || !hero || !sees(b))) mount(b);
    }
    private void strike(Beast b, boolean may) throws IOException {
        if (!may) { if (b.striking) { b.striking = false; restore(b); } return; } if (!b.attacks && !b.shoots) return;
        Bd2Catalog.Weapon w = b.belt.slots[b.slot]; if (w != null) b.reach = w.range * 80 / 100;
        if (b.ready && !b.striking) {
            if (!(sees(b) && distance(b) < b.reach) && !b.awake) restore(b);
            else { if (!b.moving && b.speed != 0) { b.kept = b.speed; b.speed = 0; } if (b.walks && b.facing != toward(b)) turn(b); b.striking = true; }
        }
        if (!b.striking) return;
        if (b.ready && b.clip.at("StrikeHit")) { fire(b, b.aims ? angle(b, 0, 0, 0, 0) : b.facing != 0 ? 0 : 180); b.ready = false; }
        if (b.clip.at("StrikeEnd")) { b.striking = false; restore(b); if (b.walks && b.facing != toward(b)) turn(b); }
    }
    private static void restore(Beast b) { if (!b.moving && b.speed == 0) b.speed = b.kept; }
    /** B0x415180 */
    private void body(Beast b) {
        switch (b.state) {
            case GROUND: if (b.walks) { rise(b); if (!grounded(b, 0)) b.state = FALL; } break;
            case FALL: b.y += 5; b.lift += 8; if (grounded(b, 0) && rise(b)) b.state = GROUND; break;
            case HOP: b.y = (int) (b.y - 8 * b.lift / b.jump); b.lift -= 8; if (b.lift <= 0 || ceiling(b)) b.state = FALL; break;
            case LEAP: if (b.lift == 0) { b.y += 5; if (grounded(b, 0)) { rise(b); b.state = GROUND; } } else { b.y = (int) (b.y - 8 * b.lift / b.jump); b.lift -= 8; } break;
            case STAIRS: follow(b); if (!onStairs(b)) { b.state = GROUND; b.stairsWay = b.stairsSlope = 4; } break;
            default:
        }
        b.falling = b.state == FALL ? b.falling + 5 : 0; if (b.x == b.lastX && b.y == b.lastY) { b.saved = b.state; b.state = IDLE; }
        if (!b.own) b.clip.play((b.striking ? "Strike" : b.state == IDLE || b.state == FALL && b.falling < 33 ? "Stay" : b.state == FALL ? "Fall" : b.state == HOP ? "Jump" : "Go") + (b.striking || b.state != HOP && (b.state != FALL || b.falling < 33) ? String.valueOf(b.slot + 1) : ""), now());
        b.lastX = b.x; b.lastY = b.y; if (b.x < 0 || b.x > WIDTH || b.y < 0 || b.y > HEIGHT) { b.x = Math.max(0, Math.min(WIDTH, b.x)); b.y = Math.max(0, Math.min(HEIGHT, b.y)); die(b); }
    }
    /** B0x415880 */
    private void hurt(Beast b, float v) { if (!b.alive) return; b.health -= v; if (b.health <= 0) die(b); else if (b.pack) alarm(b); }
    /** B0x4157b0: half of the health is the score; they come back after three minutes when the hero is elsewhere. */
    private void die(Beast b) { b.state = DEAD; b.back = now() + 180000; b.striking = b.alive = false; if (b.summoned) b.gone = true; world.dust.smoke(Bd2Dust.LARGE, b.x, b.y); if (!b.summoned) { world.score += (int) (b.most * .5f); world.dust.points(b.x, b.y, (int) (b.most * .5f)); } }
    /** Anything left that the end of the land waits for. */
    boolean cleared() { for (Beast b : beasts) if (b.state != DEAD && !b.summoned) return false; return true; }

    // ---- shots ----
    /** B0x411810 */
    private void fire(Beast b, int angle) throws IOException { Bd2Catalog.Weapon w = b.belt.slots[b.slot]; if (w == null || b.next[b.slot] > now()) return; b.next[b.slot] = now() + w.reload; launch(w, b.x + (b.facing == 0 ? -b.belt.x : b.belt.x), b.y + b.belt.y, angle, b.side); }
    private Shot add(Bd2Catalog.Weapon w, int x, int y, int angle, int side) throws IOException { if (shots.size() >= SHOTS) return null; Shot s = new Shot(w, picture(w), side, x, y, angle); s.way = angle < 90 || angle > 270 ? 1 : 0; shots.add(s); return s; }
    public void launch(Bd2Catalog.Weapon w, int x, int y, int angle, int side) throws IOException {
        if (w.sound != null) world.sounds.add(w.sound); String k = w.start.toUpperCase(Locale.ROOT); int p = w.startValues[0], q = w.startValues[1]; boolean left = angle >= 90 && angle < 270; Shot s;
        if (k.equals("MULTI")) for (int i = 0; i < p; i++) add(w, x, y, angle - (p - 1) * q / 2 + i * q, side);
        else if (k.equals("BALLISTIC")) { if (p == 0) p = roll(10); s = add(w, x, y, left ? 180 + p : 360 - p, side); if (s != null) { s.state = 2; s.way = left ? 0 : 1; } }
        else if (k.equals("BALLISTIC_SL")) { // B0x40f890: the throw is worked out to land at the hero
            if (side == 0 || world.state == Bd2World.DEAD) return; s = add(w, x, y, angle, side); if (s == null) return; float n = Math.abs(x - world.x) / (float) q, twice = n + n, sum = 0; for (int i = 1; i < twice; i++) sum += p * i * .25f;
            s.vx = world.x < x ? -q : q; s.vy = n == 0 ? 0 : (world.y - y - sum) / n;
        }
        else if (k.equals("ROLLER") || k.equals("GOLEM")) { s = add(w, x, y, angle, side); if (s != null) { if (k.equals("GOLEM")) { s.state = 3; s.mode = 1; } raise(s); } }
        else if (k.equals("GRIBARUS")) { s = add(w, x, y, angle, side); if (s != null) { s.mode = 100; s.angle = p; s.base = s.first = y; } }
        else if (k.equals("HELICOPTER")) { int a = roll(q * 2) + p - q; if (a == 0) a = roll(10); add(w, x, y, left ? 180 - a : a, side); }
        else if (k.equals("SUMMON")) { summon(p, x, y, side); }
        else if (k.equals("RAIN")) for (int i = 0; i < p; i++) add(w, roll(1200) - 200, -10, 90 + (angle == 0 ? -q : q), side);
        else if (k.equals("STONE_RAIN")) for (int i = 1; i <= p; i++) { s = add(w, 800 * i / p, -roll(100), 90 + (angle == 0 ? -q : q), side); if (s != null) { s.kind = -1; s.through = s.invisible = true; } }
        else if (k.equals("ICE")) for (int i = 0; i < 20; i++) { boolean hangs = false; for (Shot o : shots) hangs |= o.weapon == w && (int) o.x / 40 == i; if (hangs || roll(100) >= p * i * 2 / 20) continue;
            s = add(w, i * 40 + 20, -50, 90, side); if (s != null) { s.kind = s.life; s.life = 1000000; s.mode = 1; s.solid = s.through = true; s.strength = 0; } }
        else if (k.startsWith("STORM")) storm(w, x, y, angle, side);
        else add(w, x, y, angle, side);
    }
    /** B0x40fe30, B0x40fc90: an unseen core and thirty pieces which circle over it; a new storm ends the one before. */
    private void storm(Bd2Catalog.Weapon w, int x, int y, int angle, int side) throws IOException {
        for (Iterator<Shot> i = shots.iterator(); i.hasNext();) { Shot o = i.next(); if (o.weapon == w && o.core == null || o.core != null && o.core.weapon == w) i.remove(); }
        Shot core = add(w, x, y, angle, side); if (core == null) return; core.solid = core.through = core.invisible = true; boolean own = w.start.equalsIgnoreCase("STORM");
        for (int i = 0; i < 30; i++) {
            Bd2Catalog.Weapon piece = own ? catalog.weapons.get("bt_storm" + (1 + roll(3)) + "0") : w; Shot s = add(piece == null ? w : piece, x, y, 0, side); if (s == null) return;
            s.core = core; if (!own) s.solid = s.through = true; s.base = s.first = s.y - 5 * i; s.vx = 14 - i * .2f; s.speed = 6 + i / 6f; for (int n = roll(300); n > 0; n--) circling(s);
        }
    }
    private void circling(Shot s) { s.angle = circle(s.angle + s.vx); s.y = s.base; forward(s); s.base = s.y; s.y = s.first - (s.first - s.y) * .5f; }
    /** B0x40ec20 */
    private void storm(Shot s) {
        if (s.core != null) { circling(s); return; } float x = s.x, y = s.y; if (s.side == 0 || world.state != Bd2World.DEAD) seek(s);
        for (Shot o : shots) if (o.core == s) { o.x += s.x - x; o.base += s.y - y; o.first += s.y - y; }
    }
    /** B0x40ed60: flies to a wall and comes back to the hand; there is no other throw before that. */
    private void hammer(Shot s) {
        world.hold(s.weapon); if (s.state == 0) { forward(s); if (s.x <= 0 || s.x >= WIDTH || ahead(s)) s.state = 1; return; }
        double a = Math.toRadians(s.angle); float tx = world.x, ty = world.y - world.reachHeight / 2; s.angle = (int) circle(s.angle + (Math.cos(a) * (ty - s.y) - Math.sin(a) * (tx - s.x) > 0 ? 10 : -10)) % 360; forward(s);
        if (s.x >= world.x - Bd2World.BODY_WIDTH / 2 && s.x < world.x + Bd2World.BODY_WIDTH / 2 && s.y >= world.y - Bd2World.BODY_HEIGHT && s.y < world.y) s.caught = true;
    }
    /** B0x411ba0 */
    private boolean under(Shot s) { int r = Math.max(0, Math.min(ROWS - 1, (int) ((s.y + s.height / 2 + 1) * .0625f))); return columns(r, (int) s.x, s.width, 1); }
    /** B0x411d80 */
    private boolean ahead(Shot s) {
        int c = Math.max(0, Math.min(COLUMNS - 1, (int) (s.way == 0 ? (s.x - s.width / 2) * .0625f - 1 : (s.x + s.width / 2) * .0625f + 1)));
        for (int r = Math.max(0, (int) ((s.y - s.height / 2) * .0625f)); r <= Math.min(ROWS - 1, (int) ((s.y + s.height / 2) * .0625f)); r++) if (world.cell(r, c, 1)) return true; return false;
    }
    /** B0x411c80 */
    private void raise(Shot s) { int y = (int) s.y + s.height / 2; while (y >= 0 && columns(Math.min(ROWS - 1, y / CELL), (int) s.x, s.width, 1)) y--; s.y = y < 0 ? -1 : y - s.height / 2; }
    private void forward(Shot s) { double a = Math.toRadians(s.angle); s.x += Math.cos(a) * s.speed; s.y += Math.sin(a) * s.speed; }
    private static float circle(float a) { return a < 0 ? a + 360 : a >= 360 ? a - 360 : a; }
    /** B0x40e440 */
    private void seek(Shot s) {
        float tx, ty;
        if (s.side != 0) { if (world.state == Bd2World.DEAD) { forward(s); return; } tx = world.x; ty = world.y - world.reachHeight / 2; }
        else { Beast best = nearest(s.x, s.y); if (best == null) { forward(s); return; } tx = best.x; ty = best.y - best.clip.script.height / 2; }
        double a = Math.toRadians(s.angle); int turn = s.turn == 0 ? 10 : s.turn; s.angle = (int) circle(s.angle + (Math.cos(a) * (ty - s.y) - Math.sin(a) * (tx - s.x) > 0 ? turn : -turn)) % 360; forward(s);
    }
    private Beast nearest(float x, float y) { Beast r = null; float d = 1e12f; for (Beast b : beasts) if (b.alive && b.side != 0) { float k = (b.x - x) * (b.x - x) + (b.y - y) * (b.y - y); if (k < d) { d = k; r = b; } } return r; }
    /** B0x40e5a0 */
    private void ballistic(Shot s) {
        boolean left = s.angle >= 90 && s.angle < 270; if (s.count == 0) s.angle = circle(s.angle + (left ? 1 : -1) * (roll(5) + 5));
        if (left) { s.angle -= s.turn; if (s.angle < 95) s.angle = 95; } else { s.angle = circle(s.angle + s.turn); if (s.angle > 85 && s.angle < 180) s.angle = 85; }
        forward(s);
    }
    /** B0x40e710: bounces from the ground with two thirds of the slope. */
    private void ball(Shot s) { if (under(s) && !ahead(s)) { if (s.angle >= 0 && s.angle < 90) s.angle = 360 - s.angle * .666667f; if (s.angle >= 90 && s.angle < 180) s.angle = (180 - s.angle) * .666667f + 180; } ballistic(s); }
    /** B0x40e840 */
    private void roller(Shot s) {
        if (s.state == 1) { s.y += (int) s.speed; if (under(s)) { s.state = s.mode != 0 ? 3 : 0; raise(s); } return; }
        if (s.state == 2) { ballistic(s); if (under(s)) { s.state = 0; s.angle = 0; } return; }
        if (s.state == 3 && ahead(s)) { s.angle = s.angle == 180 ? 0 : 180; s.way ^= 1; }
        if (!under(s)) { s.state = 1; return; } s.x += s.way == 0 ? -s.speed : s.speed; if (!ahead(s)) raise(s);
    }
    private void move(Shot s) {
        String k = s.weapon.movement.toUpperCase(Locale.ROOT);
        if (k.equals("SEEK")) seek(s); else if (k.equals("BALLISTIC")) ballistic(s); else if (k.equals("BALL")) ball(s); else if (k.equals("ROLLER")) roller(s);
        else if (k.equals("BALLISTIC_SL")) { s.x += s.vx * .5f; s.y += s.vy * .5f; s.vy += s.turn * .5f; }
        else if (k.equals("AROUND")) { s.angle += s.turn; double a = Math.toRadians(s.angle); float r = Math.min(150, (s.count + 10) * 5); s.x = (float) (r * Math.cos(a) + world.x); s.y = (float) (world.y - 20 - r * Math.sin(a)); }
        else if (k.equals("GRIBARUS")) { if (s.mode == 100) { s.angle = circle(s.angle + s.turn); s.y = s.base; forward(s); s.base = s.y; s.y = s.first - (s.first - s.y) * .5f; } else if (s.mode == 101) ball(s); else if (s.mode == 103) seek(s); }
        else if (k.equals("ICE")) { if (s.mode == 1) { s.y += .25f; if (s.y > 10) { s.solid = s.through = false; s.mode = 0; s.life = s.kind + s.count; s.strength = 30; } } else forward(s); }
        else if (k.startsWith("STORM")) storm(s); else if (k.equals("HAMMER")) hammer(s); else if (k.equals("STONE_RAIN")) stoneRain(s); else forward(s);
    }
    /** B0x40ef80: a stone which lands lies, bursts, rolls or bounces. */
    private void stoneRain(Shot s) {
        if (s.kind == -1) { forward(s); forward(s); if (!under(s) && !ahead(s)) { s.kind = 0; s.through = s.invisible = false; } }
        else if (s.kind == 0) { forward(s); if (under(s) || ahead(s)) { int n = roll(4); s.kind = n + 1; if (n == 1) s.effect = "explode"; else if (n == 2) { s.state = s.mode = 0; raise(s); } else if (n == 3) s.turn = 1; } }
        else if (s.kind == 3) roller(s); else if (s.kind == 4) ball(s); else forward(s);
    }
    /** B0x410e10: two half steps in a tick. */
    private void flight(int pass) throws IOException {
        for (int i = 0; i < shots.size();) { if (strikes(shots.get(i))) burst(i); else i++; }
        for (int i = 0; i < shots.size();) {
            Shot s = shots.get(i); if (!s.invisible) picture(s); if (s.speed * 2 != s.range) move(s); boolean end = false; if (s.weapon.showsHidden) world.free(s.x, s.y, Math.max(s.width, s.height));
            if (s.side == 0 && stone(s)) end = !s.through; else if (!s.through && s.x >= 0 && s.x < WIDTH && s.y >= 0 && s.y < HEIGHT && solid((int) s.x, (int) s.y)) end = true;
            if (!end) if (pass == 1) end = s.through ? s.x < -800 || s.x >= 1600 || s.y < -600 || s.y >= 1200 : s.x < 0 || s.x >= 800 || s.y < 0 || s.y >= 600;
            else { if (s.count != 0) { s.range -= Math.max(1, (int) s.speed); end = s.life <= s.count; } if (!end) { s.count++; if (s.weapon.moveEffect != null) world.dust.trail(s.weapon.moveEffect, s.x, s.y, s.angle, s.speed, s.count); } }
            if (end || s.caught) burst(i); else i++;
        }
    }
    private void picture(Shot s) { int n = s.clip.script.animations.size(); s.clip.play("GO" + (n < 1 ? 0 : (360 / n / 2 + (int) s.angle) % 360 * n / 360), now()); }
    /** B0x411760: the shot at this place goes out, with its effect. */
    private void burst(int i) throws IOException {
        Shot s = shots.remove(i); if (s.effect.equalsIgnoreCase("explode")) { Bd2Catalog.Weapon w = catalog.weapons.get("bt_explode0"); if (w != null) { if (w.sound != null) world.sounds.add(w.sound); add(w, (int) s.x, (int) s.y, 0, s.side); world.dust.explosion(s.x, s.y); } }
        else if (s.effect.equalsIgnoreCase("drainGold") && world.state != Bd2World.DEAD && Math.hypot(world.x - s.x, world.y - Bd2World.BODY_HEIGHT / 2 - s.y) < 50) world.score = Math.max(0, world.score - 1 - roll(4)); // B0x410340
    }
    private static boolean touch(float l, float t, float r, float b, float x, float y) { return l <= x && x < r && t <= y && y < b; }
    private static boolean touch(Shot s, float x, float y, int w, int h) {
        float hw = w / 2 * 80 / 100, hh = h / 2 * 80 / 100, l = (int) s.x - s.width / 2, r = l + s.width / 2 * 2, t = (int) s.y - s.height / 2, b = t + s.height / 2 * 2; y -= h / 2;
        for (int i = 0; i < 4; i++) if (touch(x - hw, y - hh, x + hw, y + hh, (i & 1) == 0 ? l : r, (i & 2) == 0 ? t : b) || touch(l, t, r, b, (i & 1) == 0 ? x - hw : x + hw, (i & 2) == 0 ? y - hh : y + hh)) return true;
        return false;
    }
    /** B0x411240: true when the shot is used up. */
    private boolean strikes(Shot s) throws IOException {
        if (s.count <= 1 && !s.invisible) return false;
        if (s.side != 0) {
            float hw = Bd2World.REACH_WIDTH / 2 * 80 / 100, hh = world.reachHeight / 2 * 80 / 100, x = world.x, y = world.y - world.reachHeight / 2; boolean hit = world.state != Bd2World.DEAD && touch(x - hw, y - hh, x + hw, y + hh, (int) s.x, (int) s.y);
            for (int i = 0; i < 4 && !hit && world.state != Bd2World.DEAD; i++) hit = touch(x - hw, y - hh, x + hw, y + hh, (int) s.x + ((i & 1) == 0 ? -1 : 1) * (s.width / 2), (int) s.y + ((i & 2) == 0 ? -1 : 1) * (s.height / 2));
            if (hit) { world.hit(s.strength); if (s.effect.equalsIgnoreCase("SLOW")) world.slow(); if (!s.solid) return true; }
        }
        for (Beast b : beasts) if (b.alive && (b.side == 0) != (s.side == 0) && s.hit != world.tick && touch(s, b.x, b.y, b.clip.script.width, b.clip.script.height)) { s.hit = world.tick; hurt(b, s.strength); if (!s.solid) return true; }
        return false;
    }
    /** B0x40a080: a stone takes five blows. PORT: the corners are tested once, the game also tries points nearer the middle. */
    private boolean stone(Shot s) throws IOException {
        Bd2World.Screen w = world.screen; for (int i = 0; i < w.room.elements.length; i++) { Bd2Room.Element e = w.room.elements[i]; if ((e.flags & Bd2Room.BREAKABLE) == 0 || w.broken[i]) continue; int[] z = world.size(e.name); float r = e.x + z[0], b = e.y + z[1]; boolean hit = false;
            for (int k = 0; k < 5 && !hit; k++) hit = touch(e.x, e.y, r, b, s.x + (k == 1 ? 16 : k == 2 ? -16 : 0), s.y + (k == 3 ? 16 : k == 4 ? -16 : 0));
            for (int d = 2; d <= 8 && !hit; d *= 2) for (int k = 0; k < 4 && !hit; k++) hit = touch(e.x, e.y, r, b, s.x + ((k & 1) == 0 ? -1 : 1) * (s.width / d), s.y + ((k & 2) == 0 ? -1 : 1) * (s.height / d));
            if (hit) { if (++w.blows[i] >= 5) world.breakStone(i); else { world.dust.smoke(Bd2Dust.MIDDLE, s.x, s.y); world.sounds.add("Level.EmptyBlockHit"); } return true; } }
        return false;
    }
}
