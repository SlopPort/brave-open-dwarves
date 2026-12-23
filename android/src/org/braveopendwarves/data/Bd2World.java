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
    public static final int BODY_WIDTH = 20, BODY_HEIGHT = 60, REACH_WIDTH = 96;
    private static final int LIFT_WIDTH = 128, LIFT_HEIGHT = 32, LIFT_SPEED = 2, TELEPORT = 64;

    /** One screen with what has changed on it. */
    public static final class Screen {
        public final int a, b; public final Bd2Room room; public final boolean[] taken; final boolean[] picked; int[] wet; public final long[] returns;
        /** Hidden elements which have been found, and stones which have been broken. */
        public final boolean[] found, broken; final byte[] blows; public int changes; public final List<Gem> gems = new ArrayList<Gem>(); public boolean visited; long[] calls;
        final byte[] cells = new byte[COLUMNS * ROWS], water = new byte[COLUMNS * ROWS]; final int[] hostile = new int[COLUMNS * ROWS];
        Screen(int a, int b, Bd2Room r) { this.a = a; this.b = b; room = r; int n = r == null ? 0 : r.items.length, e = r == null ? 0 : r.elements.length; taken = new boolean[n]; picked = new boolean[n]; returns = new long[n]; found = new boolean[e]; broken = new boolean[e]; blows = new byte[e]; }
        public boolean present(int element) { int f = room.elements[element].flags; return !broken[element] && ((f & Bd2Room.HIDDEN) == 0 || found[element]); }
    }
    /** A gem inside a rock (B0x40ad00); a shot which shows hidden things throws it out for half a minute (B0x40bbf0, B0x4086a0). */
    public static final class Gem { public final String name; public float x, y; public boolean free; int vx, vy; long until; boolean moves, inside; Gem(String n, float x, float y) { name = n; this.x = x; this.y = y; } }
    /** One of the six places of the belt. A thing counts down its time, a weapon its shots. */
    public static final class Place { public String name; public boolean thing; public int amount; }
    public static final class Lift { public final Bd2Episode.Lift route; public float x, y; int next = 1; Lift(Bd2Episode.Lift r) { route = r; x = worldX(r.route[0]); y = worldY(r.route[0]); if (r.route.length < 2) next = 0; } }

    public final Bd2Episode episode; private final Bd2Catalog catalog; private final Source source;
    private final Map<Integer, Screen> screens = new TreeMap<Integer, Screen>(); private final Map<String, int[]> sizes = new java.util.concurrent.ConcurrentHashMap<String, int[]>();
    /** Screens read ahead by another thread, so that crossing an edge does not wait for the file. */
    private final Map<Integer, Bd2Room> read = new java.util.concurrent.ConcurrentHashMap<Integer, Bd2Room>();
    public final List<Lift> lifts = new ArrayList<Lift>();
    /** Names of sounds and events since the last look. */
    public final List<String> sounds = new ArrayList<String>();
    public Screen screen; public int x, y, state = WALK, facing = 1, score, keys, lives = 1; public float health = 100, mostHealth = 100;
    public boolean inWater, shopAsked; public long tick;
    private int safeA, safeB, safeX, safeY, saved = WALK, lastX, lastY, stairsWay = 4, stairsSlope = 4, anchorX, anchorY, offsetX, offsetY, lastOffsetX, lastOffsetY, falling; private float lift; private Lift riding;
    private long teleportReady, safeUntil, slowUntil; private boolean striking, ended;
    public final Bd2Life life; public final Bd2Life.Clip clip; private final Bd2Life.Belt belt; private final long[] next = new long[7]; public int slot;
    public final int hero, reachHeight; public final Place[] places = new Place[6]; public final Bd2Catalog.Product[] offers = new Bd2Catalog.Product[6]; public boolean compass, pendant, map; public int bet, won;
    /** Things worn now: pin, greed, brave, water and fire rings (B0x425db0). */
    boolean silence, greed, brave, dry, fiery; private final Random dice = new Random(); private int gemKind = dice.nextInt(5);
    private static final String[] GEMS = {"GemWhite", "GemRed", "GemGreen", "GemBlue", "GemPurple"};
    public final Bd2Dust dust = new Bd2Dust();
    /** Things picked up for the first time and gems out of rock, for the page after a land (B0x40b210). */
    public int items, gems;
    /** Sounds of the place which are due. */
    public final List<Bd2Room.Ambient> ambient = new ArrayList<Bd2Room.Ambient>();

    public Bd2World(Bd2Episode episode, Bd2Catalog catalog, Source source) throws IOException { this(episode, catalog, source, 1); }
    /** Hero 1 has the staff, 2 the axe. */
    public Bd2World(Bd2Episode episode, Bd2Catalog catalog, Source source, int hero) throws IOException {
        this.episode = episode; this.catalog = catalog; this.source = source;
        for (Bd2Episode.Lift l : episode.lifts) if (l.route.length > 0) lifts.add(new Lift(l));
        life = new Bd2Life(this, catalog, source); this.hero = hero; clip = life.creature(hero); reachHeight = clip.script.height; belt = life.belt(hero);
        for (int i = 0; i < 6; i++) places[i] = new Place(); if (belt.slots[0] == null) throw new IOException("Brak broni krasnala"); places[0].name = belt.slots[0].name; places[0].amount = 500; // B0x416f70
        enter(episode.startA, episode.startB, episode.startX, episode.startY); safeA = screen.a; safeB = screen.b; safeX = x; safeY = y;
    }
    private static float worldX(Bd2Episode.Stop s) { return s.a * WIDTH + s.x; }
    private static float worldY(Bd2Episode.Stop s) { return s.b * HEIGHT + s.y; }
    public Screen screen(int a, int b) throws IOException {
        int k = a * 1000 + b; Screen s = screens.get(k); if (s != null) return s;
        String n = episode.room(a, b); s = new Screen(a, b, a >= 0 && b >= 0 && source.contains(n) ? room(k, n) : null); if (s.room != null) { grid(s); gems(s); }
        screens.put(k, s); return s;
    }
    private Bd2Room room(int k, String n) throws IOException { Bd2Room r = read.remove(k); return r != null ? r : new Bd2Room(source.read(n)); }
    /** May be called from another thread. */
    public void prepare(int a, int b) throws IOException {
        String n = episode.room(a, b); if (a < 0 || b < 0 || !source.contains(n)) return; Bd2Room r = new Bd2Room(source.read(n));
        for (Bd2Room.Element e : r.elements) if (catalog.element(e.name) != null) size(e.name); life.prepare(r); read.put(a * 1000 + b, r);
    }
    public void enter(int a, int b, int px, int py) throws IOException { screen = screen(a, b); if (screen.room == null) throw new IOException("Brak ekranu " + a + "," + b); x = px; y = py; anchorX = x; anchorY = y; life.enter(screen); dust.clear(); cleared = 0; screen.visited = true; }

    /** For the search of ways in the tests: the hero stands here, as after a rest; the screen keeps what has changed. */
    void stand(int a, int b, int px, int py) throws IOException {
        if (screen.a != a || screen.b != b) enter(a, b, px, py); x = px; y = py; state = WALK; saved = WALK; anchorX = x; anchorY = y; stairsWay = stairsSlope = 4; lift = 0; falling = 0; riding = null; striking = ended = false; teleportReady = 0; safeUntil = slowUntil = 0; lastX = lastY = -1; health = mostHealth; lives = 3; safeA = a; safeB = b; safeX = px; safeY = py;
    }
    Lift ridden() { return riding; }
    /** B0x409730: whole pictures of solid, ladder, wet and harmful elements fill cells of 16 pixels; masks play no part. */
    private void grid(Screen s) throws IOException {
        Arrays.fill(s.cells, (byte) 0); Arrays.fill(s.water, (byte) 0); Arrays.fill(s.hostile, 0); s.wet = null;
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
    /** B0x408d90 */
    private void gems(Screen s) throws IOException {
        for (Bd2Room.Element e : s.room.elements) { Bd2Catalog.Element k = catalog.element(e.name); if (k == null || !k.gem || s.gems.size() >= 256) continue; int[] z = size(e.name); if (z[0] <= CELL || z[1] <= CELL) continue;
            s.gems.add(new Gem(GEMS[gemKind++ % 5], e.x + 8 + dice.nextInt(Math.max(1, z[0] - 24)), e.y + 8 + dice.nextInt(Math.max(1, z[1] - 24)))); }
    }
    /** B0x40bbf0: a gem comes out only over a floor with air above it, otherwise it is lost. */
    void free(float x, float y, int radius) {
        for (Iterator<Gem> i = screen.gems.iterator(); i.hasNext();) { Gem g = i.next(); if (g.free || (int) Math.hypot(g.x - x, g.y - y) > radius) continue;
            int c = (int) g.x / CELL; boolean rock = true, out = false; for (int r = Math.max(0, (int) g.y / CELL); r < ROWS && !out; r++) if (!cell(r, c, SOLID)) rock = false; else if (!rock) out = true;
            if (!out) { i.remove(); continue; } g.free = g.moves = g.inside = true; g.until = tick + 30000 / TICK; g.vy = -10 - dice.nextInt(5); g.vx = (g.x > 400 ? -1 : 1) * (1 + dice.nextInt(5)); Bd2Catalog.Item k = catalog.item(g.name); if (k != null && k.sound != null) sounds.add(k.sound); }
    }
    /** B0x4086a0 */
    private void moveGems() {
        for (Iterator<Gem> i = screen.gems.iterator(); i.hasNext();) { Gem g = i.next(); if (!g.free) continue; if (g.until <= tick || g.x < 0 || g.x >= WIDTH || g.y >= HEIGHT) { i.remove(); continue; } if (!g.moves) continue;
            int v = g.vy; g.vy = Math.min(15, v + 1); g.x += g.vx; g.y += v; if (g.vy <= 10) continue; int c = (int) g.x / CELL, r = (int) g.y / CELL; if (r < 0 || r >= ROWS || c < 0 || c >= COLUMNS) continue;
            if (!cell(r, c, SOLID)) g.inside = false; else if (!g.inside) { g.moves = false; g.y = r * CELL - CELL; } }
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
        tick++; if (ended) return; places(); moveGems(); ambient(); hero(left, right, up, down, jump, fire); life.step(); sparkle();
        if (screen.room.last && life.cleared()) { if (++cleared >= 600) ended = true; } else cleared = 0; // B0x425db0
    }
    private int cleared;
    /** B0x425db0: things of the belt work and run out. */
    private void places() {
        silence = greed = brave = dry = fiery = false; mostHealth = 100; if (state == DEAD) return;
        for (int i = 0; i < 6; i++) { Place p = places[i]; if (p.name == null) continue;
            if (p.thing) {
                p.amount--; String n = p.name.toLowerCase(Locale.ROOT);
                if (n.equals("itembowl")) { if ((tick & 63) == 0 && health < 100) { health = Math.min(100, health + 1); p.amount--; } } else if (n.equals("itempin")) silence = true; else if (n.equals("ring1")) brave = true;
                else if (n.equals("ring2")) greed = true; else if (n.equals("ring3")) dry = true; else if (n.equals("ring4")) mostHealth = 200; else if (n.equals("ring5")) fiery = true;
            }
            if (p.amount <= 0) { if (slot == i) slot = 0; p.name = null; p.thing = false; p.amount = 0; } }
        health = Math.min(health, mostHealth);
    }
    /** B0x40ad80: a star on every thing now and then. */
    private void sparkle() throws IOException {
        for (int i = 0; i < screen.room.items.length; i++) { if (screen.taken[i]) continue; Bd2Room.Item t = screen.room.items[i]; Bd2Catalog.Item k = catalog.item(t.name); if (k == null || k.shine <= 0 || (tick + i) % k.shine != 0) continue; int[] z = shape(k.animation); dust.star(t.x, t.y, z[0], z[1]); }
        if (screen.wet == null) { int n = 0; for (byte w : screen.water) if (w != 0) n++; screen.wet = new int[n]; n = 0; for (int c = 0; c < screen.water.length; c++) if (screen.water[c] != 0) screen.wet[n++] = c; }
        dust.step(tick, screen.cells, screen.water, screen.wet);
    }
    private int[] shape(String animation) throws IOException {
        String n = "Data/Items/" + animation + ".anm"; int[] r = sizes.get(n); if (r == null) { r = new int[]{32, 32}; if (source.contains(n)) { SpriteScript s = new SpriteScript(source.read(n), true); r = new int[]{s.width, s.height}; } sizes.put(n, r); } return r;
    }
    /** What a land has: things without keys, and gems in rock (B0x408d90). */
    public void count(Bd2Room r, int[] into) throws IOException {
        for (Bd2Room.Item t : r.items) { Bd2Catalog.Item k = catalog.item(t.name); if (k != null && !k.untouchable && !"ADD_EPISODE_KEY".equals(k.effect)) into[0]++; }
        int n = 0; for (Bd2Room.Element e : r.elements) { Bd2Catalog.Element k = catalog.element(e.name); if (k == null || !k.gem || n >= 256) continue; int[] z = size(e.name); if (z[0] > CELL && z[1] > CELL) n++; } into[1] += n;
    }
    private void ambient() {
        Bd2Room.Ambient[] all = screen.room.sounds; if (screen.calls == null) { screen.calls = new long[all.length]; for (int i = 0; i < all.length; i++) screen.calls[i] = due(all[i]); }
        for (int i = 0; i < all.length; i++) if (screen.calls[i] <= tick) { if (tick - screen.calls[i] < 1000 / TICK) ambient.add(all[i]); screen.calls[i] = due(all[i]); }
    }
    private long due(Bd2Room.Ambient s) { return tick + (Math.max(0, s.least) + dice.nextInt(Math.max(1, s.most - s.least + 1))) / TICK + 1; }
    private Bd2Catalog.Weapon weapon() { Place p = places[slot]; return p.name == null || p.thing ? null : catalog.weapons.get(p.name); }
    /** B0x413440 */
    public void nextWeapon() { for (int i = 1; i <= 6; i++) { Place p = places[(slot + i) % 6]; if (p.name != null && !p.thing) { slot = (slot + i) % 6; return; } } }
    /** A hammer in the air keeps the hand empty. */
    void hold(Bd2Catalog.Weapon w) { for (int i = 0; i < 6; i++) if (w.name.equals(places[i].name)) next[i] = tick * TICK + 100; }
    /** B0x423d80: six different goods for this hero. */
    public void openShop() {
        List<Bd2Catalog.Product> all = new ArrayList<Bd2Catalog.Product>(); for (Bd2Catalog.Product p : catalog.products) { String n = p.name.toLowerCase(Locale.ROOT); if ((p.buyer == 0 || p.buyer == hero) && !(map && n.equals("itemmap")) && !(compass && n.equals("itemcompass")) && !(pendant && n.equals("itempendant"))) all.add(p); }
        Collections.shuffle(all, dice); for (int i = 0; i < 6; i++) offers[i] = i < all.size() ? all.get(i) : null; shopAsked = false;
    }
    /** B0x4245c0: the score is the money. Health is made full even when the belt has no place left. */
    public boolean buy(int offer) {
        Bd2Catalog.Product p = offers[offer]; if (p == null || score < p.price) return false; String n = p.name.toLowerCase(Locale.ROOT); boolean done = true;
        if ("AddWeapon".equalsIgnoreCase(p.event)) done = put(p.argument.toLowerCase(Locale.ROOT) + "0", false, p.quantity);
        else if (n.equals("itemlife")) lives++; else if (n.equals("itemcompass")) compass = true; else if (n.equals("itemmap")) map = true; else if (n.equals("itempendant")) pendant = true; else done = put(p.name, true, p.seconds * 60);
        health = mostHealth; if (done) { offers[offer] = null; score -= p.price; sounds.add("Shop.Cash"); } return done;
    }
    private boolean put(String name, boolean thing, int amount) {
        Place free = null; for (Place p : places) { if (name.equalsIgnoreCase(p.name)) { p.amount = thing ? amount : p.amount + amount; return true; } if (p.name == null && free == null) free = p; }
        if (free == null) return false; free.name = name; free.thing = thing; free.amount = amount; return true;
    }
    /** B0x41f970: three reels of six pictures. PORT: every picture is equally likely. Null without the money. */
    public int[] spin(int stake) {
        if (stake <= 0 || score < stake) return null; bet += stake; score -= stake; int[] r = {dice.nextInt(6), dice.nextInt(6), dice.nextInt(6)}; int gain = prize(r) * stake; won += gain; score += gain; return r;
    }
    public static int prize(int[] r) {
        int zeros = 0; for (int v : r) if (v == 0) zeros++; if (zeros > 0) return zeros == 3 ? 4 : zeros; return r[0] == r[1] && r[1] == r[2] ? new int[]{0, 5, 8, 10, 12, 20}[r[0]] : 0;
    }

    private static final int SAVE = 0x42443253;
    /** T-36. As in the game the creatures are not kept (B0x427770); PORT: broken stones and found platforms are. */
    public void save(java.io.DataOutputStream o) throws IOException {
        o.writeInt(SAVE); o.writeInt(2); o.writeUTF(episode.folder); o.writeInt(hero); o.writeInt(screen.a); o.writeInt(screen.b); o.writeInt(safeA); o.writeInt(safeB); o.writeInt(safeX); o.writeInt(safeY); o.writeInt(facing);
        o.writeInt(score); o.writeInt(lives); o.writeFloat(health); o.writeInt(keys); o.writeBoolean(compass); o.writeBoolean(pendant); o.writeBoolean(map); o.writeInt(bet); o.writeInt(won); o.writeInt(items); o.writeInt(gems); o.writeLong(tick); o.writeInt(slot);
        for (Place p : places) { o.writeUTF(p.name == null ? "" : p.name); o.writeBoolean(p.thing); o.writeInt(p.amount); }
        o.writeInt(lifts.size()); for (Lift l : lifts) { o.writeFloat(l.x); o.writeFloat(l.y); o.writeInt(l.next); }
        int n = 0; for (Screen s : screens.values()) if (s.room != null) n++; o.writeInt(n);
        for (Screen s : screens.values()) if (s.room != null) { o.writeInt(s.a); o.writeInt(s.b); o.writeBoolean(s.visited); o.writeInt(s.taken.length); for (int i = 0; i < s.taken.length; i++) { o.writeByte((s.taken[i] ? 1 : 0) | (s.picked[i] ? 2 : 0)); o.writeLong(s.returns[i]); } o.writeInt(s.found.length); for (int i = 0; i < s.found.length; i++) o.writeByte((s.found[i] ? 1 : 0) | (s.broken[i] ? 2 : 0) | s.blows[i] << 2); }
        o.writeInt(SAVE);
    }
    /** Land and hero of a save, without the rest. */
    public static String[] peek(java.io.DataInputStream i) throws IOException { if (i.readInt() != SAVE || i.readInt() != 2) throw new IOException("Nieznany zapis"); return new String[]{i.readUTF(), String.valueOf(i.readInt())}; }
    /** Continues after peek() on a fresh world of the same land and hero. */
    public void load(java.io.DataInputStream i) throws IOException {
        int a = i.readInt(), b = i.readInt(), sa = i.readInt(), sb = i.readInt(), sx = i.readInt(), sy = i.readInt(); facing = i.readInt() == 0 ? 0 : 1; score = i.readInt(); lives = i.readInt(); float h = i.readFloat(); keys = i.readInt();
        compass = i.readBoolean(); pendant = i.readBoolean(); map = i.readBoolean(); bet = i.readInt(); won = i.readInt(); items = i.readInt(); gems = i.readInt(); tick = i.readLong(); int s = i.readInt(); if (s < 0 || s > 5 || tick < 0 || lives < 0 || lives > 9999 || !(h >= 0 && h <= 200)) throw new IOException("Uszkodzony zapis"); slot = s;
        for (Place p : places) { String n = i.readUTF(); p.thing = i.readBoolean(); p.amount = i.readInt(); p.name = n.isEmpty() ? null : n; if (p.name != null && !p.thing && !catalog.weapons.containsKey(n)) throw new IOException("Uszkodzony zapis"); }
        if (i.readInt() != lifts.size()) throw new IOException("Uszkodzony zapis"); for (Lift l : lifts) { l.x = i.readFloat(); l.y = i.readFloat(); l.next = i.readInt(); if (l.next < 0 || l.next >= l.route.route.length) throw new IOException("Uszkodzony zapis"); }
        for (int n = i.readInt(); n > 0; n--) { Screen q = screen(i.readInt(), i.readInt()); if (q.room == null) throw new IOException("Uszkodzony zapis"); q.visited = i.readBoolean(); if (i.readInt() != q.taken.length) throw new IOException("Uszkodzony zapis");
            for (int k = 0; k < q.taken.length; k++) { int v = i.readUnsignedByte(); q.taken[k] = (v & 1) != 0; q.picked[k] = (v & 2) != 0; q.returns[k] = i.readLong(); } if (i.readInt() != q.found.length) throw new IOException("Uszkodzony zapis"); for (int k = 0; k < q.found.length; k++) { int v = i.readUnsignedByte(); q.found[k] = (v & 1) != 0; q.broken[k] = (v & 2) != 0; q.blows[k] = (byte) (v >> 2); } q.changes++; grid(q); }
        if (i.readInt() != SAVE || screen(sa, sb).room == null || sx < 0 || sx >= WIDTH || sy < 0 || sy >= HEIGHT) throw new IOException("Uszkodzony zapis");
        enter(safeA = sa, safeB = sb, safeX = sx, safeY = sy); state = WALK; health = h > 0 ? h : 100; lastX = lastY = -1;
    }
    public boolean visited(int a, int b) { Screen s = screens.get(a * 1000 + b); return s != null && s.visited; }
    /** Main keys of a room which are still there. */
    public boolean hasKey(int a, int b, Bd2Room r) {
        Screen s = screens.get(a * 1000 + b); for (int i = 0; i < r.items.length; i++) { Bd2Catalog.Item k = catalog.item(r.items[i].name); if (k != null && "ADD_EPISODE_KEY".equals(k.effect) && (s == null || !s.taken[i])) return true; } return false;
    }
    /** Milliseconds of play. */
    public long time() { return tick * TICK; }
    /** Ten seconds have passed since the last creature of the last screen died. */
    public boolean ended() { return ended; }
    /** The hero blinks for a second after a blow (B0x417420). */
    public boolean safe() { return tick * TICK < safeUntil; }
    /** B0x411240: a second of slow walking. */
    void slow() { if (tick * TICK >= slowUntil) slowUntil = tick * TICK + 1000; }
    void hit(float v) { if (state == DEAD || safe() || brave || v <= 0) return; safeUntil = tick * TICK + 1000; hurt(v); }
    /** B0x417010: a blow starts when the weapon is ready and lasts as long as its animation. */
    private void strike(boolean fire) throws IOException {
        long now = tick * TICK; if (fiery && next[6] <= now) { Bd2Catalog.Weapon f = catalog.weapons.get("bt_stardance0"); if (f != null) { next[6] = now + f.reload; life.launch(f, x + (facing == 0 ? -belt.x : belt.x), y + belt.y, 0, 0); } }
        Bd2Catalog.Weapon w = weapon(); if (w == null) { striking = false; return; } boolean ready = next[slot] < now;
        if (fire && ready) striking = true; if (!striking) return;
        if (ready) { next[slot] = now + w.reload; if (!w.unlimited) places[slot].amount--; life.launch(w, x + (facing == 0 ? -belt.x : belt.x), y + belt.y, facing != 0 ? 0 : 180, 0); }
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
        if (dry) return;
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
            int[] s = size(e.name); if (x >= e.x && x < e.x + s[0] && y >= e.y && y < e.y + s[1] / 2) { screen.found[i] = true; screen.changes++; grid(screen); dust.block(e.x, e.y, s); sounds.add("Level.BlockShow"); return true; } }
        return false;
    }
    /** Takes a stone out; the weapons will decide when. */
    public void breakStone(int element) throws IOException { if ((screen.room.elements[element].flags & Bd2Room.BREAKABLE) != 0 && !screen.broken[element]) { screen.broken[element] = true; screen.changes++; score += 50; grid(screen); Bd2Room.Element e = screen.room.elements[element]; dust.block(e.x, e.y, size(e.name)); dust.points(e.x, e.y, 50); sounds.add("Level.EmptyBlockBlow"); } }
    /** B0x40b210, B0x4084f0 */
    private void collect() throws IOException {
        for (int i = 0; i < screen.room.items.length; i++) {
            if (screen.taken[i]) { if (screen.returns[i] != 0 && screen.returns[i] <= tick) { screen.taken[i] = false; screen.returns[i] = 0; } continue; }
            Bd2Room.Item t = screen.room.items[i]; Bd2Catalog.Item k = catalog.item(t.name); if (k == null || k.untouchable) continue;
            if (t.x < x - REACH_WIDTH / 2 || t.x >= x + REACH_WIDTH / 2 || t.y < y - reachHeight || t.y >= y) continue;
            if ("HEALTH".equals(k.effect)) { if (health == mostHealth) continue; health = Math.min(mostHealth, health + k.effectValue); }
            else if ("ADD_EPISODE_KEY".equals(k.effect)) { keys += k.effectValue; sounds.add(keys >= episode.mainKeys ? "all keys" : "key"); }
            else if ("SURPRISE".equals(k.effect)) for (int n = 1 + dice.nextInt(4); n > 0; n--) life.summon(6, t.x, t.y, 1); // bats
            if (!screen.picked[i] && !"ADD_EPISODE_KEY".equals(k.effect)) items++; screen.picked[i] = true; dust.points(t.x, t.y, t.value); if (greed) dust.points(t.x, t.y, t.value * 20 / 100);
            screen.taken[i] = true; if (k.respawn != 0) screen.returns[i] = tick + k.respawn * 1000L / TICK; score += t.value + (greed ? t.value * 20 / 100 : 0); if (k.sound != null) sounds.add(k.sound);
        }
        for (Iterator<Gem> i = screen.gems.iterator(); i.hasNext();) { Gem g = i.next(); if (!g.free || g.x < x - REACH_WIDTH / 2 || g.x >= x + REACH_WIDTH / 2 || g.y < y - reachHeight || g.y >= y) continue; Bd2Catalog.Item k = catalog.item(g.name); if (k != null) { gems++; dust.points(g.x, g.y, k.score); if (greed) dust.points(g.x, g.y, k.score * 20 / 100); score += k.score + (greed ? k.score * 20 / 100 : 0); if (k.sound != null) sounds.add(k.sound); } i.remove(); }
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
