package org.braveopendwarves.data;

import java.io.IOException;
import java.util.*;

/**
 * T-20..T-24: the hero of Brave Dwarves 2 on the screens of one land. Rules read from the program; addresses of that
 * program are written B0x... One tick is 16 ms (B0x429090). A screen is 800x544 for the rules, the rest is the panel.
 */
public final class Bd2World {
    public interface Source { byte[] read(String name) throws IOException; boolean contains(String name); }

    public static final int WIDTH = 800, HEIGHT = 544, CELL = 16, COLUMNS = 50, ROWS = 35, TICK = 16;
    public static final int IDLE = 1, WALK = 2, FALL = 3, JUMP = 4, LADDER = 6, DEAD = 7;
    private static final int SOLID = 1, STAIRS = 2;
    /** B0x416f70, B0x415180: pixels in a tick; the jump starts with 288 and loses 8, a tick lifts by 8*v/288. */
    private static final int WALK_SPEED = 3, CLIMB_SPEED = 2, FALL_SPEED = 5, JUMP_START = 288, JUMP_LOSS = 8, LADDER_REACH = 32;
    /** Body from Dwarf1/Creature.ini; items are caught with the size of the picture (B0x40b210). */
    public static final int BODY_WIDTH = 20, BODY_HEIGHT = 60, REACH_WIDTH = 96, REACH_HEIGHT = 80;
    private static final int LIFT_WIDTH = 128, LIFT_HEIGHT = 32, LIFT_SPEED = 2, TELEPORT = 64;

    /** One screen with what has changed on it. */
    public static final class Screen {
        public final int a, b; public final Bd2Room room; public final boolean[] taken; public final long[] returns;
        /** Hidden elements which have been found, and stones which have been broken. */
        public final boolean[] found, broken; final byte[] blows; public int changes;
        final byte[] cells = new byte[COLUMNS * ROWS], water = new byte[COLUMNS * ROWS]; final int[] hostile = new int[COLUMNS * ROWS];
        Screen(int a, int b, Bd2Room r) { this.a = a; this.b = b; room = r; int n = r == null ? 0 : r.items.length, e = r == null ? 0 : r.elements.length; taken = new boolean[n]; returns = new long[n]; found = new boolean[e]; broken = new boolean[e]; blows = new byte[e]; }
        public boolean present(int element) { int f = room.elements[element].flags; return !broken[element] && ((f & Bd2Room.HIDDEN) == 0 || found[element]); }
    }
    public static final class Lift { public final Bd2Episode.Lift route; public float x, y; int next = 1; Lift(Bd2Episode.Lift r) { route = r; x = worldX(r.route[0]); y = worldY(r.route[0]); if (r.route.length < 2) next = 0; } }

    public final Bd2Episode episode; private final Bd2Catalog catalog; private final Source source;
    private final Map<Integer, Screen> screens = new HashMap<Integer, Screen>(); private final Map<String, int[]> sizes = new java.util.concurrent.ConcurrentHashMap<String, int[]>();
    /** Screens read ahead by another thread, so that crossing an edge does not wait for the file. */
    private final Map<Integer, Bd2Room> read = new java.util.concurrent.ConcurrentHashMap<Integer, Bd2Room>();
    public final List<Lift> lifts = new ArrayList<Lift>();
    /** Names of sounds and events since the last look. */
    public final List<String> sounds = new ArrayList<String>();
    public Screen screen; public int x, y, state = WALK, facing = 1, score, keys, lives = 3; public float health = 100, mostHealth = 100;
    public boolean inWater, shopAsked; public long tick;
    private int safeA, safeB, safeX, safeY, saved = WALK, lastX, lastY, stairsWay = 4, stairsSlope = 4, anchorX, anchorY, offsetX, offsetY, lastOffsetX, lastOffsetY, falling; private float lift; private Lift riding;
    private long teleportReady, safeUntil, slowUntil; private boolean striking, ended;
    public final Bd2Life life; public final Bd2Life.Clip clip; private final Bd2Life.Belt belt; private final long[] next = new long[6]; private int slot;

    public Bd2World(Bd2Episode episode, Bd2Catalog catalog, Source source) throws IOException {
        this.episode = episode; this.catalog = catalog; this.source = source;
        for (Bd2Episode.Lift l : episode.lifts) if (l.route.length > 0) lifts.add(new Lift(l));
        life = new Bd2Life(this, catalog, source); clip = life.creature(1); belt = life.belt(1);
        enter(episode.startA, episode.startB, episode.startX, episode.startY);
    }
    private static float worldX(Bd2Episode.Stop s) { return s.a * WIDTH + s.x; }
    private static float worldY(Bd2Episode.Stop s) { return s.b * HEIGHT + s.y; }
    public Screen screen(int a, int b) throws IOException {
        int k = a * 1000 + b; Screen s = screens.get(k); if (s != null) return s;
        String n = episode.room(a, b); s = new Screen(a, b, a >= 0 && b >= 0 && source.contains(n) ? room(k, n) : null); if (s.room != null) grid(s);
        screens.put(k, s); return s;
    }
    private Bd2Room room(int k, String n) throws IOException { Bd2Room r = read.remove(k); return r != null ? r : new Bd2Room(source.read(n)); }
    /** May be called from another thread. */
    public void prepare(int a, int b) throws IOException {
        String n = episode.room(a, b); if (a < 0 || b < 0 || !source.contains(n)) return; Bd2Room r = new Bd2Room(source.read(n));
        for (Bd2Room.Element e : r.elements) if (catalog.element(e.name) != null) size(e.name); life.prepare(r); read.put(a * 1000 + b, r);
    }
    public void enter(int a, int b, int px, int py) throws IOException { screen = screen(a, b); if (screen.room == null) throw new IOException("Brak ekranu " + a + "," + b); x = px; y = py; anchorX = x; anchorY = y; life.enter(screen); cleared = 0; }

    /** B0x409730: whole pictures of solid, ladder, wet and harmful elements fill cells of 16 pixels; masks play no part. */
    private void grid(Screen s) throws IOException {
        Arrays.fill(s.cells, (byte) 0); Arrays.fill(s.water, (byte) 0); Arrays.fill(s.hostile, 0);
        for (int i = 0; i < s.room.elements.length; i++) {
            Bd2Room.Element e = s.room.elements[i]; Bd2Catalog.Element k = catalog.element(e.name); if (k == null) continue;
            boolean hidden = (e.flags & Bd2Room.HIDDEN) != 0, breakable = (e.flags & Bd2Room.BREAKABLE) != 0;
            boolean solid = hidden ? s.found[i] : breakable ? !s.broken[i] : (e.flags & Bd2Room.SOLID) != 0;
            if (!solid && !k.ladder && k.water == 0) continue; // harm without one of the three is ignored by the game as well
            int[] size = size(e.name); int left = e.x / CELL, top = e.y / CELL;
            for (int r = top; r < top + size[1] / CELL; r++) for (int c = left; c < left + size[0] / CELL; c++) if (r >= 0 && r < ROWS && c >= 0 && c < COLUMNS) {
                int at = r * COLUMNS + c; if (solid) s.cells[at] |= SOLID; if (k.ladder) s.cells[at] |= STAIRS; s.water[at] = (byte) k.water; s.hostile[at] = k.hostile;
            }
        }
    }
    int[] size(String name) throws IOException { int[] r = sizes.get(name); if (r == null) { String p = catalog.picture(name); if (p == null) throw new IOException("Brak obrazu " + name); sizes.put(name, r = BmpImage.size(source.read(p))); } return r; }
    boolean cell(int row, int column, int bit) { return row >= 0 && row < ROWS && column >= 0 && column < COLUMNS && (screen.cells[row * COLUMNS + column] & bit) != 0; }
    private static int column(int v) { return Math.max(0, Math.min(COLUMNS - 1, v)); }

    /** B0x413d80 */
    private boolean grounded() {
        int row = (y + 1) / CELL, end = Math.min(COLUMNS - 1, (x + BODY_WIDTH / 2) / CELL); if (row >= ROWS) return false; row = Math.max(0, row); int above = Math.max(0, row - 1);
        for (int c = Math.max(0, (x - BODY_WIDTH / 2) / CELL); c <= end; c++) if (cell(row, c, SOLID) && !cell(above, c, SOLID)) return true;
        return false;
    }
    /** B0x4141e0: out of the ground, but a falling hero is not pulled up more than 10 pixels. */
    private boolean rise() {
        int from = Math.max(0, (x - BODY_WIDTH / 2) / CELL), to = Math.min(COLUMNS - 1, (x + BODY_WIDTH / 2) / CELL), at = y;
        for (; at >= 0; at--) { boolean hit = false; for (int c = from; c <= to && !hit; c++) hit = cell(at / CELL, c, SOLID); if (!hit) break; }
        if (at < 0) return false; // PORT: the game stops with an error here
        if (state == FALL && y - at > 10) return false;
        y = at; return true;
    }
    /** B0x413e70: the wall is looked for one column further; only lands with "check head" test the body above the feet. */
    private boolean wall() {
        int c = column(facing == 0 ? (x - BODY_WIDTH / 2) / CELL - 1 : (x + BODY_WIDTH / 2) / CELL + 1), bottom = y / CELL; if (state == WALK && riding == null) bottom--;
        int top = Math.max(0, episode.checkHead ? (y - BODY_HEIGHT) / CELL : bottom);
        for (int r = top; r <= Math.min(ROWS - 1, bottom); r++) if (cell(r, c, SOLID)) return true;
        return false;
    }
    /** B0x414140 */
    private boolean ceiling() {
        int r = (y - BODY_HEIGHT) / CELL; if (r < 0 || r > 0 && !episode.checkHead) return false;
        for (int c = Math.max(0, (x - BODY_WIDTH / 2) / CELL); c <= Math.min(COLUMNS - 1, (x + BODY_WIDTH / 2) / CELL); c++) if (cell(r, c, SOLID)) return true;
        return false;
    }
    /** B0x414000: is there a stair underfoot; finds out where it leads and which way it leans. */
    private boolean stairs() {
        int c = x / CELL, r = y / CELL;
        if (!cell((y + 1) / CELL, c, STAIRS) && !cell(r, c, STAIRS)) { stairsWay = 4; return false; }
        if (stairsWay == 4) {
            stairsWay = cell(r, c, STAIRS) ? 2 : 3;
            if (cell(r - 1, c + 1, STAIRS)) stairsSlope = 1; if (cell(r - 1, c - 1, STAIRS)) stairsSlope = 0;
            if (cell(r + 2, c - 1, STAIRS)) stairsSlope = 1; if (cell(r + 2, c + 1, STAIRS)) stairsSlope = 0;
        }
        return true;
    }
    /** B0x4142e0 */
    private void mount() {
        state = LADDER; int c = x / CELL, r = y / CELL; if (!cell(r, c, STAIRS)) r++;
        anchorY = r * CELL; anchorX = c * CELL + 8;
        if (stairsSlope == 1) { if (cell(r, c + 1, STAIRS)) anchorX = c * CELL + 24; } else if (!cell(r, c + 1, STAIRS)) anchorX = c * CELL - 8;
    }
    /** B0x414390: on stairs the height follows from the place. */
    private void follow() {
        if (!cell(y / CELL, x / CELL, STAIRS) && stairsWay == 3 && stairsSlope == 0 && x <= anchorX) return;
        int v = stairsSlope == 0 ? anchorY - anchorX + x : stairsSlope == 1 ? anchorY + anchorX - x : y;
        if ((v <= y || stairsWay != 2) && (y <= v || stairsWay != 3)) y = v;
    }
    /** B0x413f70 */
    private boolean onStairs() {
        if (y + 1 >= HEIGHT) return true;
        for (int c = Math.max(0, (x - LADDER_REACH / 2) / CELL); c <= Math.min(COLUMNS - 1, (x + LADDER_REACH / 2) / CELL); c++) if (cell((y + 1) / CELL, c, STAIRS)) return true;
        return false;
    }
    /** B0x40c2b0: straight to the next stop, two pixels in a tick. */
    private void moveLifts() {
        for (Lift l : lifts) {
            Bd2Episode.Stop s = l.route.route[l.next]; float dx = worldX(s) - l.x, dy = worldY(s) - l.y;
            if (Math.abs((int) dx) < LIFT_SPEED && Math.abs((int) dy) < LIFT_SPEED) { l.x = worldX(s); l.y = worldY(s); l.next = (l.next + 1) % l.route.route.length; }
            else { float k = LIFT_SPEED / (float) Math.sqrt(dx * dx + dy * dy); l.x += dx * k; l.y += dy * k; }
        }
    }
    /** B0x413540 */
    private Lift liftUnder() {
        int wx = screen.a * WIDTH + x, wy = screen.b * HEIGHT + y;
        for (Lift l : lifts) if (wx + BODY_WIDTH / 2 >= (int) (l.x - LIFT_WIDTH / 2f) && wx - BODY_WIDTH / 2 <= (int) (l.x + LIFT_WIDTH / 2f) && wy >= (int) l.y && wy < (int) (l.y + LIFT_HEIGHT)) return l;
        return null;
    }
    public boolean rides() { return riding != null; }

    /** One tick. "up" and "down" take the stairs, "down" also enters a gate. */
    public void step(boolean left, boolean right, boolean up, boolean down, boolean jump) throws IOException { step(left, right, up, down, jump, false); }
    public void step(boolean left, boolean right, boolean up, boolean down, boolean jump, boolean fire) throws IOException {
        tick++; if (ended) return; hero(left, right, up, down, jump, fire); life.step();
        if (screen.room.last && life.cleared()) { if (++cleared >= 600) ended = true; } else cleared = 0; // B0x425db0
    }
    private int cleared;
    /** Milliseconds of play. */
    public long time() { return tick * TICK; }
    /** Ten seconds have passed since the last creature of the last screen died. */
    public boolean ended() { return ended; }
    /** The hero blinks for a second after a blow (B0x417420). */
    public boolean safe() { return tick * TICK < safeUntil; }
    /** B0x411240: a second of slow walking. */
    void slow() { if (tick * TICK >= slowUntil) slowUntil = tick * TICK + 1000; }
    void hit(float v) { if (state == DEAD || safe() || v <= 0) return; safeUntil = tick * TICK + 1000; hurt(v); }
    /** B0x417010: a blow starts when the weapon is ready and lasts as long as its animation. */
    private void strike(boolean fire) throws IOException {
        long now = tick * TICK; Bd2Catalog.Weapon w = belt.slots[slot]; if (w == null) { striking = false; return; } boolean ready = next[slot] < now;
        if (fire && ready) striking = true; if (!striking) return;
        if (ready) { next[slot] = now + w.reload; life.launch(w, x + (facing == 0 ? -belt.x : belt.x), y + belt.y, facing != 0 ? 0 : 180, 0); }
        if (clip.at("StrikeEnd")) striking = false;
    }
    private void hero(boolean left, boolean right, boolean up, boolean down, boolean jump, boolean fire) throws IOException {
        if (state == DEAD) return;
        moveLifts(); collect(); if (teleport(down)) return;
        inWater = screen.water[Math.max(0, Math.min(ROWS - 1, y / CELL)) * COLUMNS + column(x / CELL)] != 0;
        if (riding != null) { x = (int) (riding.x - offsetX) - screen.a * WIDTH; y = (int) (riding.y - offsetY) - screen.b * HEIGHT; }
        if (state == IDLE) state = saved;
        if (striking && (state == WALK || state == LADDER)) { } // he stands while he strikes
        else if (state == WALK) {
            if (jump) { state = JUMP; lift = JUMP_START; riding = null; sounds.add("jump"); }
            if (up && stairs() && stairsWay == 2) mount();
            if (down && stairs() && stairsWay == 3) mount();
            sideways(left, right); // the game goes on to the common part even when it has just mounted
        } else if (state == FALL || state == JUMP) sideways(left, right);
        else if (state == LADDER) climb(left, right, up, down);
        strike(fire); if (state == DEAD) return; body(); for (String n : animation()) if (clip.script.animation(n) != null) { clip.play(n, tick * TICK); break; }
        if (state != DEAD && reveal()) rise(); // B0x416090
    }
    private void sideways(boolean left, boolean right) {
        int v = tick * TICK < slowUntil ? WALK_SPEED / 2 : WALK_SPEED; if (right) { facing = 1; if (!wall()) { x += v; if (riding != null) offsetX -= v; } }
        if (left) { facing = 0; if (!wall()) { x -= v; if (riding != null) offsetX += v; } }
    }
    private void climb(boolean left, boolean right, boolean up, boolean down) {
        if (right) { facing = 1; x += CLIMB_SPEED; stairsWay = stairsSlope == 1 ? 2 : 3; }
        else if (left) { facing = 0; x -= CLIMB_SPEED; stairsWay = stairsSlope == 0 ? 2 : 3; }
        else {
            if (up) { if (stairsSlope == 1) { facing = 1; x += CLIMB_SPEED; } if (stairsSlope == 0) { facing = 0; x -= CLIMB_SPEED; } stairsWay = 2; }
            if (down) { if (stairsSlope == 1) { facing = 0; x -= CLIMB_SPEED; } if (stairsSlope == 0) { facing = 1; x += CLIMB_SPEED; } stairsWay = 3; }
            follow();
        }
    }
    /** B0x415180 */
    private void body() throws IOException {
        Lift under = liftUnder(); harm(); if (state == DEAD) return;
        switch (state) {
            case WALK:
                if (riding == null) rise();
                if (riding == null ? !grounded() : under == null) { state = FALL; riding = null; }
                break;
            case FALL:
                y += FALL_SPEED;
                if (grounded()) {
                    if (rise()) state = WALK;
                    boolean one = wall(); facing ^= 1; boolean two = wall(); facing ^= 1; if (one && two) state = FALL;
                }
                if (under != null) { riding = under; state = WALK; int wy = screen.b * HEIGHT + y, end = (int) (under.y + LIFT_HEIGHT); while (wy >= (int) under.y + 1 && wy < end) wy--; y = wy - screen.b * HEIGHT; hold(); }
                break;
            case JUMP:
                y = (int) (y - JUMP_LOSS * lift / JUMP_START); lift -= JUMP_LOSS;
                if (lift <= 0 || ceiling()) state = FALL;
                break;
            case LADDER:
                follow(); if (!onStairs()) { state = WALK; stairsWay = 4; stairsSlope = 4; }
                break;
        }
        falling = state == FALL ? falling + 5 : 0;
        if (riding != null && offsetX == lastOffsetX && offsetY == lastOffsetY || x == lastX && y == lastY) { saved = state; state = IDLE; }
        if (riding == null && (state == WALK || state == IDLE && saved == WALK) && grounded()) { safeA = screen.a; safeB = screen.b; safeX = x; safeY = y; }
        cross(); lastX = x; lastY = y; lastOffsetX = offsetX; lastOffsetY = offsetY;
    }
    private void hold() { offsetX = (int) (riding.x - (screen.a * WIDTH + x)); offsetY = (int) (riding.y - (screen.b * HEIGHT + y)); }
    /** Harmful cells add up column after column as in the game; ten points take one of health, once in a second. */
    private void harm() {
        int sum = 0, bottom = Math.min(ROWS - 1, y / CELL);
        for (int c = Math.max(0, (x - BODY_WIDTH / 2) / CELL); c < Math.min(COLUMNS - 1, (x + BODY_WIDTH / 2) / CELL); c++) { for (int r = Math.max(0, (y - BODY_HEIGHT) / CELL); r < bottom; r++) sum += screen.hostile[r * COLUMNS + c]; if (sum != 0) hit(sum * .1f); }
    }
    public void hurt(float v) { if (state == DEAD) return; health -= v; if (health <= 0) { health = 0; lives--; striking = false; saved = state; state = DEAD; riding = null; sounds.add("death"); } }
    /** B0x425db0: the hero stands up where he fell. */
    public boolean revive() { if (state != DEAD || lives < 0) return false; health = mostHealth; state = WALK; safeUntil = tick * TICK + 1000; return true; }
    /** B0x413350. PORT: a missing neighbour is a wall, the game makes an empty screen of it. */
    private void cross() throws IOException {
        int a = screen.a, b = screen.b, nx = x, ny = y; if (x < 0) { a--; nx += WIDTH; } else if (x >= WIDTH) { a++; nx -= WIDTH; } if (y < 0) { b--; ny += HEIGHT; } else if (y >= HEIGHT) { b++; ny -= HEIGHT; }
        if (a == screen.a && b == screen.b) return;
        if (screen(a, b).room == null) { x = Math.max(0, Math.min(WIDTH - 1, x)); if (y < 0) { y = 0; if (state == JUMP) state = FALL; } else if (y >= HEIGHT) { riding = null; if (safeA != a || safeB != b - 1) enter(safeA, safeB, safeX, safeY); x = safeX; y = safeY; hurt(mostHealth); } return; } // back to the last ground under his feet, or he would fall for ever
        enter(a, b, nx, ny); if (riding != null) hold();
    }
    /** B0x40a900: a hidden platform appears when the point of the feet gets into its upper half. */
    private boolean reveal() throws IOException {
        for (int i = 0; i < screen.room.elements.length; i++) { Bd2Room.Element e = screen.room.elements[i]; if ((e.flags & Bd2Room.HIDDEN) == 0 || screen.found[i]) continue;
            int[] s = size(e.name); if (x >= e.x && x < e.x + s[0] && y >= e.y && y < e.y + s[1] / 2) { screen.found[i] = true; screen.changes++; grid(screen); sounds.add("Level.BlockShow"); return true; } }
        return false;
    }
    /** Takes a stone out; the weapons will decide when. */
    public void breakStone(int element) throws IOException { if ((screen.room.elements[element].flags & Bd2Room.BREAKABLE) != 0 && !screen.broken[element]) { screen.broken[element] = true; screen.changes++; score += 50; grid(screen); sounds.add("Level.EmptyBlockBlow"); } }
    /** B0x40b210, B0x4084f0 */
    private void collect() throws IOException {
        for (int i = 0; i < screen.room.items.length; i++) {
            if (screen.taken[i]) { if (screen.returns[i] != 0 && screen.returns[i] <= tick) { screen.taken[i] = false; screen.returns[i] = 0; } continue; }
            Bd2Room.Item t = screen.room.items[i]; Bd2Catalog.Item k = catalog.item(t.name); if (k == null || k.untouchable) continue;
            if (t.x < x - REACH_WIDTH / 2 || t.x >= x + REACH_WIDTH / 2 || t.y < y - REACH_HEIGHT || t.y >= y) continue;
            if ("HEALTH".equals(k.effect)) { if (health == mostHealth) continue; health = Math.min(mostHealth, health + k.effectValue); }
            else if ("ADD_EPISODE_KEY".equals(k.effect)) { keys += k.effectValue; sounds.add(keys >= episode.mainKeys ? "all keys" : "key"); }
            screen.taken[i] = true; if (k.respawn != 0) screen.returns[i] = tick + k.respawn * 1000L / TICK; score += t.value; if (k.sound != null) sounds.add(k.sound);
        }
    }
    /** B0x425db0: gates open for five seconds apart; kind 0 waits for "down", 1 takes at once, 2 is a shop, 3 needs all keys. */
    private boolean teleport(boolean down) throws IOException {
        if (tick < teleportReady) return false;
        for (Bd2Episode.Teleport t : episode.teleports) if (t.a == screen.a && t.b == screen.b && x >= t.x && x < t.x + TELEPORT && y >= t.y && y < t.y + TELEPORT) {
            if (t.kind == 2) { if (down && !t.disabled) { shopAsked = true; teleportReady = tick + 5000 / TICK; } return false; }
            Bd2Episode.Teleport to = episode.teleport(t.target); if (to == null || !source.contains(episode.room(to.a, to.b))) return false;
            if (!(t.kind == 0 ? down && !t.disabled : t.kind == 1 ? !t.disabled : t.kind == 3 && down && keys >= episode.mainKeys)) return false;
            teleportReady = tick + 5000 / TICK; riding = null; enter(to.a, to.b, to.x + 32, to.y + 62); sounds.add("Level.Teleport"); return true;
        }
        return false;
    }
    /** Names of the animation, the first which exists counts (B0x415180). */
    public String[] animation() {
        if (state == DEAD) return new String[]{"Death", "Die", "Stay"}; if (striking) return new String[]{"Strike" + (slot + 1), "Strike1"}; if (state == IDLE) return new String[]{"Stay"};
        if (state == FALL) return falling < 33 ? new String[]{"Stay1", "Stay"} : new String[]{"Fall", "Stay"}; if (state == JUMP) return new String[]{"Jump", "Stay"}; return new String[]{"Go1", "Go"};
    }
}
