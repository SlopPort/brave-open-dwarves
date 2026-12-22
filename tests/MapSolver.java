import java.io.File;
import java.lang.reflect.Field;
import java.util.*;
import org.braveopendwarves.data.*;

/** W-21 / B-01: systematic search on the real GameSession physics, foes removed, health kept full (drowning ignored, lava kills).
 * A node is a resting state (8 px column, feet row in 4 px, ground/ladder, keys, lift ridden). From every node a fixed set of held inputs
 * is played, near lifts also after waiting. "exit" needs all three key colours and the hero inside the door.
 * args: archive part parts [map name] */
public final class MapSolver {
    static final int[][] MOVES = { // dir, vertical, jump ticks, ticks held
        {-1,0,0,6},{1,0,0,6},{-1,0,0,30},{1,0,0,30},{0,-1,0,40},{0,1,0,40},{0,0,31,40},{-1,0,31,60},{1,0,31,60},{-1,0,12,40},{1,0,12,40},{-1,0,20,45},{1,0,20,45},
        {-1,0,62,70},{1,0,62,70},{0,0,0,40}};
    static final int[] LATE = {8, 16, 24}; // vertical jump first, sideways after n ticks
    static final int[] TURN = {6, 12, 20}; // jump sideways, back after n ticks (keys hanging over lava)
    static final class Node { float x, feet; boolean ground, climbing; int facing, keys; float[] lifts; Node from; int move, wait; }

    /** -Dgx, -Dgy: size of a state cell in pixels; -Dcap: seconds per map. */
    static final int GX = Integer.getInteger("gx", 8), GY = Integer.getInteger("gy", 4), CAP = Integer.getInteger("cap", 1500);
    static GameSession s; static Field rise;
    static HashSet<Long> seen; static ArrayDeque<Node>[] queue; static boolean solved; static int maxKeys, current;

    static void restore(Node n) throws Exception {
        s.heroX = n.x; s.heroFeet = n.feet; s.ground = n.ground; s.climbing = n.climbing; s.facing = n.facing; s.keys = n.keys; s.vy = 0; s.hitStun = 0; rise.setFloat(s, 0);
        s.resetInput(); s.combat.health = 20; s.combat.webbed = 0; s.combat.shield = false; s.paused = false;
        s.environment.clock = 0; s.environment.counter = 0; s.environment.interval = 128;
        for (OriginalLevel.Item i : s.level.items) if (i.type >= 41 && i.type <= 43) i.taken = (n.keys >> (i.type - 41) & 1) != 0;
        int k = 0; for (LiftWorld.Lift l : s.lifts.lifts) { l.x = n.lifts[k++]; l.y = n.lifts[k++]; l.wait = n.lifts[k++]; l.clock = n.lifts[k++]; l.direction = (int) n.lifts[k++]; l.previousX = l.x; l.previousY = l.y; }
    }
    static Node snap(Node from, int move, int wait) {
        Node n = new Node(); n.x = s.heroX; n.feet = s.heroFeet; n.ground = s.ground; n.climbing = s.climbing; n.facing = s.facing; n.keys = s.keys; n.from = from; n.move = move; n.wait = wait;
        n.lifts = new float[s.lifts.lifts.size() * 5]; int k = 0; for (LiftWorld.Lift l : s.lifts.lifts) { n.lifts[k++] = l.x; n.lifts[k++] = l.y; n.lifts[k++] = l.wait; n.lifts[k++] = l.clock; n.lifts[k++] = l.direction; }
        return n;
    }
    /** One step; false when this branch ends (death or solved). */
    static boolean tick(Node from, int move, int wait) {
        s.step(); s.combat.foes.clear();
        if (s.error != null) throw new AssertionError(s.error);
        if (s.combat.health <= 0) return false;
        s.combat.health = 20;
        if (s.door.started || s.completed || s.selected != current) { solved = true; return false; }
        if (s.ground || s.climbing) {
            int ride = 0; if (s.ground && s.onLift) for (int i = 0; i < s.lifts.lifts.size(); i++) if (Math.abs(s.lifts.lifts.get(i).floor() - 1 - s.heroFeet) < 2 && s.lifts.lifts.get(i).overlaps(s.heroX)) ride = i + 1;
            long key = ((((((long) (s.heroX / GX)) << 16 | (long) (s.heroFeet / GY)) << 1 | (s.climbing ? 1 : 0)) << 3 | s.keys) << 5) | ride;
            if (seen.add(key)) { queue[Integer.bitCount(s.keys)].add(snap(from, move, wait)); maxKeys = Math.max(maxKeys, Integer.bitCount(s.keys)); }
        }
        return true;
    }
    /** Position the current move starts from: the node itself, or the state after waiting at it. */
    static Node origin;
    /** Plays a move; when it ends in a long fall, also with a direction held down to the landing (side openings of shafts). */
    static void play(Node n, int m, int wait) throws Exception {
        if (fall(n, m, wait, 0) <= 10) return;
        for (int tail = -1; tail <= 1 && !solved; tail += 2) { restore(origin); fall(n, m, wait, tail); }
    }
    /** Returns how many steps the hero kept falling after the move. */
    static int fall(Node n, int m, int wait, int tail) {
        boolean turn = m >= MOVES.length + LATE.length * 2, late = m >= MOVES.length && !turn; int l = turn ? m - MOVES.length - LATE.length * 2 : m - MOVES.length;
        int[] v = late || turn ? new int[]{l % 2 == 0 ? -1 : 1, 0, 31, 60} : MOVES[m]; int delay = late ? LATE[l / 2] : 0, back = turn ? TURN[l / 2] : Integer.MAX_VALUE;
        for (int i = 0; i < v[3] && !solved; i++) {
            int d = i >= back ? -v[0] : v[0]; s.left = d < 0 && i >= delay; s.right = d > 0 && i >= delay; s.up = v[1] < 0; s.down = v[1] > 0; s.jumpHeld = i < v[2];
            if (!tick(n, m, wait)) return 0;
        }
        s.resetInput(); s.left = tail < 0; s.right = tail > 0;
        int i = 0; for (; i < 600 && !solved && !s.ground && !s.climbing; i++) if (!tick(n, m, wait)) return i;
        return i;
    }
    static boolean nearLift(Node n) {
        for (LiftWorld.Lift l : s.lifts.lifts) if (l.type == 1 ? Math.abs(l.floor() - n.feet) < 200 && Math.abs(l.x - n.x) < 1600 : Math.abs(l.x - n.x) < 200) return true;
        return false;
    }
    @SuppressWarnings("unchecked")
    public static void main(String[] a) throws Exception {
        rise = GameSession.class.getDeclaredField("rise"); rise.setAccessible(true);
        int part = Integer.parseInt(a[1]), parts = Integer.parseInt(a[2]), moves = MOVES.length + LATE.length * 2 + TURN.length * 2;
        File save = File.createTempFile("solver", ".sav"); save.deleteOnExit();
        try (GogArchive archive = new GogArchive(new File(a[0]))) {
            s = new GameSession(archive, save, MapBot.HOST);
            for (int map = part; map < s.levels.size(); map += parts) {
                if (a.length > 3 && !s.levels.get(map).contains(a[3])) continue;
                current = map; CombatWorld.seed(map); s.load(map); s.combat.foes.clear(); s.paused = false;
                seen = new HashSet<>(); queue = new ArrayDeque[]{new ArrayDeque<Node>(), new ArrayDeque<Node>(), new ArrayDeque<Node>(), new ArrayDeque<Node>()}; solved = false; maxKeys = 0;
                for (int i = 0; i < 300 && seen.isEmpty(); i++) tick(null, 0, 0);
                long start = System.currentTimeMillis(); int nodes = 0; boolean capped = false;
                while (!solved) {
                    Node n = null; for (int k = 3; k >= 0 && n == null; k--) n = queue[k].poll();
                    if (n == null) break;
                    nodes++;
                    if (System.currentTimeMillis() - start > CAP * 1000L) { capped = true; break; }
                    for (int m = 0; m < moves && !solved; m++) { origin = n; restore(n); play(n, m, 0); }
                    // Lifts: sample a whole cycle of waiting, thinned to every fourth node.
                    if (!solved && n.ground && nearLift(n) && (nodes & 3) == 0) {
                        restore(n); Node w = n; boolean riding = false;
                        for (int t = 1; t <= 60 && !solved; t++) {
                            boolean alive = true; for (int i = 0; i < 50 && alive && !solved; i++) alive = tick(n, moves, t);
                            if (!alive || solved) break;
                            w = snap(n, moves, t * 50);
                            for (int m : new int[]{2, 3, 7, 8, 9, 10}) { if (solved) break; origin = w; restore(w); play(n, m, t * 50); }
                            if (!solved) restore(w);
                        }
                    }
                }
                if (a.length > 3 && !solved) { // cells reached: highest number of keys held there; k marks keys, D the exit
                    int[][] best = new int[s.level.width][s.level.height]; HashMap<Integer, Integer> masks = new HashMap<>();
                    for (long key : seen) { int keys = (int) (key >> 5) & 7, y = (int) (key >> 9) & 0xffff, x = (int) (key >> 25); best[x * GX / 64][y * GY / 64] = Math.max(best[x * GX / 64][y * GY / 64], 1 + Integer.bitCount(keys)); masks.merge(keys, 1, Integer::sum); }
                    System.out.println("nodes per key mask " + masks);
                    for (int r = 0; r < s.level.height; r++) { StringBuilder b = new StringBuilder(String.format("%2d ", r)); for (int c = 0; c < s.level.width; c++) { int[] x = s.level.cell(c, r); char q = best[c][r] > 0 ? (char) ('0' + best[c][r] - 1) : (x[5] & 0x400) != 0 ? 'L' : (x[5] & 0x80) != 0 ? '~' : s.level.ladder(c, r) ? '#' : (x[5] & 0x20) != 0 ? '=' : x[0] != 0 ? 'X' : ' '; for (OriginalLevel.Item i : s.level.items) if (i.type >= 41 && i.type <= 43 && i.x / 64 == c && i.y / 64 == r) q = best[c][r] > 0 ? 'K' : 'k'; if (c >= s.level.exitX && c < s.level.exitX + 2 && r >= s.level.exitY && r < s.level.exitY + 2) q = 'D'; b.append(q); } System.out.println(b); }
                }
                System.out.println(s.levels.get(map).replaceAll(".*/", "") + " exit=" + solved + " keys=" + maxKeys + " nodes=" + nodes + (capped ? " CAPPED" : solved ? "" : " EXHAUSTED") + " " + (System.currentTimeMillis() - start) / 1000 + "s");
            }
        }
    }
}
