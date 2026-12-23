package org.braveopendwarves.data;

import java.io.*;
import java.util.*;

/**
 * T-38: looks for a way from the start of a land to its last screen with the real rules of the hero. Creatures are left
 * out and stones count as broken, because the hero can shoot them. Lifts are taken at any moment of their round.
 */
public final class Bd2Reach {
    static final int L = 1, R = 2, U = 4, D = 8, J = 16;
    final Bd2World w; final Bd2Episode e; final GogArchive archive; final Bd2Catalog catalog;
    final Set<Long> seen = new HashSet<Long>(); final Map<Integer, ArrayDeque<int[]>> open = new LinkedHashMap<Integer, ArrayDeque<int[]>>(); final Map<Integer, List<int[]>> nodes = new HashMap<Integer, List<int[]>>();
    final Set<Integer> rooms = new TreeSet<Integer>(); final Map<Bd2World.Lift, List<float[]>> rides = new IdentityHashMap<Bd2World.Lift, List<float[]>>(); final Map<Bd2World.Lift, List<float[]>> stops = new IdentityHashMap<Bd2World.Lift, List<float[]>>();
    final Set<Bd2World.Lift> boarded = Collections.newSetFromMap(new IdentityHashMap<Bd2World.Lift, Boolean>()); long ticks; boolean last, gates; int keyRooms; int changes; final long until;

    Bd2Reach(final GogArchive archive, Bd2Catalog c, String land, int seconds) throws IOException {
        this.archive = archive; catalog = c; e = new Bd2Episode(land, archive.read("Data/Levels/" + land + "/episode.ini"));
        w = new Bd2World(e, c, new Bd2World.Source() { public byte[] read(String n) throws IOException { return archive.read(n); } public boolean contains(String n) { return archive.contains(n); } }); until = System.currentTimeMillis() + seconds * 1000L;
        for (Bd2World.Lift l : w.lifts) { // every 24 pixels of the round
            List<float[]> s = new ArrayList<float[]>(); int n = l.route.route.length; for (int i = 0; i < n && n > 1; i++) { Bd2Episode.Stop p = l.route.route[i], q = l.route.route[(i + 1) % n]; float ax = p.a * 800 + p.x, ay = p.b * 544 + p.y, bx = q.a * 800 + q.x, by = q.b * 544 + q.y, d = (float) Math.hypot(bx - ax, by - ay); for (float t = 0; t < d; t += 24) s.add(new float[]{ax + (bx - ax) * t / d, ay + (by - ay) * t / d, (i + 1) % n}); }
            if (s.isEmpty()) s.add(new float[]{l.x, l.y, l.next}); stops.put(l, s); }
    }
    void add(int a, int b, int x, int y) {
        long k = ((long) a << 40) | ((long) b << 32) | ((long) (x >> 3) << 16) | y; if (!seen.add(k)) return; int room = a * 1000 + b; int[] n = {a, b, x, y};
        ArrayDeque<int[]> q = open.get(room); if (q == null) open.put(room, q = new ArrayDeque<int[]>()); q.add(n); List<int[]> all = nodes.get(room); if (all == null) nodes.put(room, all = new ArrayList<int[]>()); all.add(n);
    }
    void again(int room) { List<int[]> all = nodes.get(room); if (all != null) { ArrayDeque<int[]> q = open.get(room); if (q == null) open.put(room, q = new ArrayDeque<int[]>()); q.clear(); q.addAll(all); } }
    int lastChanges = -1; Bd2World.Screen lastScreen;
    void arrive() throws IOException {
        Bd2World.Screen s = w.screen; if (rooms.add(s.a * 1000 + s.b)) { if (s.room.last) last = true; for (int i = 0; i < s.room.elements.length; i++) if ((s.room.elements[i].flags & Bd2Room.BREAKABLE) != 0) w.breakStone(i); }
        lastScreen = s; lastChanges = s.changes;
    }
    /** Runs one way of holding keys; everything stood on is kept. */
    void run(int keys, int hold, int most) throws IOException {
        arrive(); boolean air = false;
        for (int t = 0; t < most; t++) {
            int k = t < hold ? keys : keys & ~J; w.step((k & L) != 0, (k & R) != 0, (k & U) != 0, (k & D) != 0, (k & J) != 0); ticks++; w.life.beasts.clear(); w.life.shots.clear(); w.sounds.clear(); w.ambient.clear(); if (w.state == Bd2World.DEAD) return; w.health = w.mostHealth;
            if (w.screen != lastScreen) arrive(); else if (w.screen.changes != lastChanges) { lastChanges = w.screen.changes; again(w.screen.a * 1000 + w.screen.b); }
            Bd2World.Lift on = w.ridden(); if (on != null) { if (boarded.add(on)) { ride(on); return; } if (t > 20) return; continue; }
            boolean ground = w.state == Bd2World.WALK || w.state == Bd2World.IDLE; if (ground && w.y < 544 && w.x >= 0 && w.x < 800) { add(w.screen.a, w.screen.b, w.x, w.y); if (air) return; } else if (w.state != Bd2World.LADDER) air = true;
        }
    }
    /** He stays on the lift for a whole round and gets off wherever it goes. */
    void ride(Bd2World.Lift l) throws IOException {
        List<float[]> at = new ArrayList<float[]>(); int longest = stops.get(l).size() * 12 + 200, a = w.screen.a, b = w.screen.b, y = w.y; float lx = l.x, ly = l.y; int next = l.next;
        for (int off = -96; off <= 48; off += 48) { // as he got on, then after a walk along it
        if (off > -96) { int x = (int) (lx - a * 800) + off; if (x < 0 || x > 799) continue; w.stand(a, b, x, Math.max(0, y - 3)); l.x = lx; l.y = ly; l.next = next; for (int t = 0; t < 20 && w.ridden() != l; t++) { w.step(false, false, false, false, false); w.life.beasts.clear(); } if (w.ridden() != l) continue; if (w.screen != lastScreen) arrive(); }
        for (int t = 0; t < longest; t++) { if (t % 8 == 0) at.add(new float[]{w.screen.a, w.screen.b, w.x, w.y, l.x, l.y, l.next}); w.step(false, false, false, false, false); ticks++; w.life.beasts.clear(); w.life.shots.clear(); w.sounds.clear(); w.ambient.clear(); w.health = w.mostHealth; if (w.state == Bd2World.DEAD || w.ridden() != l) break; if (w.screen != lastScreen) arrive(); } }
        rides.put(l, at);
    }
    void leave(Bd2World.Lift l) throws IOException {
        List<float[]> at = rides.remove(l); if (at == null) return; int[] ways = {L, R, J, J | L, J | R, U | L, U | R, D | L, D | R};
        for (float[] p : at) for (int k : ways) for (int hold : (k & J) != 0 && (k & (L | R)) != 0 ? new int[]{1, 60} : new int[]{60}) { w.stand((int) p[0], (int) p[1], (int) p[2], (int) p[3]); l.x = p[4]; l.y = p[5]; l.next = (int) p[6]; run2(l, k, hold); }
        // from one lift to another, each at any moment of its round
        for (float[] p : at) { float wx = p[0] * 800 + p[2], wy = p[1] * 544 + p[3]; for (Bd2World.Lift m : w.lifts) { if (boarded.contains(m)) continue; for (float[] q : stops.get(m)) { if (Math.abs(q[0] - wx) > 260 || q[1] - wy > 300 || q[1] - wy < -175) continue;
            for (int k : new int[]{J | L, J | R, J, L, R}) { if ((k & 3) == (q[0] > wx ? L : R)) continue; w.stand((int) p[0], (int) p[1], (int) p[2], (int) p[3]); l.x = p[4]; l.y = p[5]; l.next = (int) p[6]; m.x = q[0]; m.y = q[1]; m.next = (int) q[2]; run2(l, k, 60); if (boarded.contains(m)) break; } if (boarded.contains(m)) break; } } }
    }
    private void run2(Bd2World.Lift l, int k, int hold) throws IOException {
        arrive(); boolean air = false; for (int t = 0; t < 130; t++) { boolean j = (k & J) != 0 && t < hold; w.step((k & L) != 0, (k & R) != 0, (k & U) != 0, (k & D) != 0, j); ticks++; w.life.beasts.clear(); w.life.shots.clear(); w.sounds.clear(); w.ambient.clear(); if (w.state == Bd2World.DEAD) return; w.health = w.mostHealth; if (w.screen != lastScreen) arrive(); else if (w.screen.changes != lastChanges) { lastChanges = w.screen.changes; again(w.screen.a * 1000 + w.screen.b); }
            Bd2World.Lift on = w.ridden(); if (on != null) { if (boarded.add(on)) { ride(on); return; } if (on != l && t > 10) return; continue; } boolean ground = w.state == Bd2World.WALK || w.state == Bd2World.IDLE; if (ground) { add(w.screen.a, w.screen.b, w.x, w.y); if (air) return; } else if (w.state != Bd2World.LADDER) air = true; }
    }
    static final int[][] WAYS = {{0, 0, 3}, {L, 0, 40}, {R, 0, 40}, {J | L, 200, 200}, {J | R, 200, 200}, {J, 1, 200}, {U | L, 0, 400}, {U | R, 0, 400}, {D | L, 0, 400}, {D | R, 0, 400}, {D, 0, 4}};
    /** Jumps which turn in the air. */
    void turn(int[] n) throws IOException { for (int first : new int[]{0, L, R}) for (int then : new int[]{0, L, R}) if (first != then) for (int at : new int[]{12, 24, 36}) { w.stand(n[0], n[1], n[2], n[3]); arrive(); boolean air = false; for (int t = 0; t < 200; t++) { int k = t < at ? first : then; w.step((k & L) != 0, (k & R) != 0, false, false, t == 0); ticks++; w.life.beasts.clear(); w.sounds.clear(); w.ambient.clear(); if (w.state == Bd2World.DEAD || w.ridden() != null) break; w.health = w.mostHealth; if (w.screen != lastScreen) arrive(); if (w.state == Bd2World.WALK || w.state == Bd2World.IDLE) { add(w.screen.a, w.screen.b, w.x, w.y); if (air) break; } else air = true; } } }
    String search() throws IOException {
        for (int i = 0; i < 300 && w.state != Bd2World.IDLE; i++) w.step(false, false, false, false, false); w.life.beasts.clear(); arrive(); add(w.screen.a, w.screen.b, w.x, w.y); boolean turned = false;
        while (System.currentTimeMillis() < until && !(last && w.keys >= e.mainKeys)) {
            if (w.keys >= e.mainKeys && !gates) { gates = true; for (Bd2Episode.Teleport g : e.teleports) if (g.kind == 3) again(g.a * 1000 + g.b); }
            if (!rides.isEmpty()) { leave(rides.keySet().iterator().next()); continue; }
            int room = -1; for (Map.Entry<Integer, ArrayDeque<int[]>> q : open.entrySet()) if (!q.getValue().isEmpty()) { room = q.getKey(); break; }
            if (room < 0) { if (turned) break; turned = true; for (List<int[]> all : new ArrayList<List<int[]>>(nodes.values())) for (int[] n : new ArrayList<int[]>(all)) { if (System.currentTimeMillis() > until) break; turn(n); } int more = 0; for (ArrayDeque<int[]> q : open.values()) more += q.size(); if (more > 0) turned = false; continue; }
            ArrayDeque<int[]> q = open.remove(room); open.put(room, q); int limit = 400;
            while (!q.isEmpty() && limit-- > 0 && System.currentTimeMillis() < until) { int[] n = q.poll(); for (int[] way : WAYS) { w.stand(n[0], n[1], n[2], n[3]); run(way[0], way[1], way[2]); } board(n); }
        }
        StringBuilder missed = new StringBuilder(); int all = 0, keys = 0; for (int p = e.left; p <= e.right; p++) for (int r = e.top; r <= e.bottom; r++) if (archive.contains(e.room(p, r))) { all++; if (!rooms.contains(p * 1000 + r)) missed.append(' ').append(p).append(',').append(r); }
        if (!last) for (Bd2World.Lift l : w.lifts) if (!boarded.contains(l)) { missed.append("\n  lift not taken:"); for (Bd2Episode.Stop p : l.route.route) missed.append(' ').append(p.a).append(',').append(p.b).append('@').append(p.x).append(',').append(p.y); }
        if (false) { missed.append("\n  highest place by screen:"); for (Map.Entry<Integer, List<int[]>> n : new TreeMap<Integer, List<int[]>>(nodes).entrySet()) { int top = 999, l = 999, right = 0; for (int[] v : n.getValue()) { top = Math.min(top, v[3]); l = Math.min(l, v[2]); right = Math.max(right, v[2]); } missed.append(' ').append(n.getKey() / 1000).append(',').append(n.getKey() % 1000).append(":y").append(top).append(" x").append(l).append("-").append(right); } }
        return e.folder + ": " + (last ? "END REACHED" : "end not reached") + ", keys " + w.keys + " of " + e.mainKeys + ", screens " + rooms.size() + " of " + all + ", lifts " + boarded.size() + " of " + w.lifts.size() + ", places " + seen.size() + ", ticks " + ticks + (System.currentTimeMillis() >= until ? ", OUT OF TIME" : "") + "\n  not seen:" + missed;
    }
    void board(int[] n) throws IOException {
        float wx = n[0] * 800 + n[2], wy = n[1] * 544 + n[3];
        for (Bd2World.Lift l : w.lifts) { if (boarded.contains(l)) continue; for (float[] s : stops.get(l)) { if (Math.abs(s[0] - wx) > 230 || s[1] - wy > 300 || s[1] - wy < -175) continue; boolean near = Math.abs(s[0] - wx) < 90; for (int k : new int[]{near ? 0 : -1, L, R, J, J | L, J | R}) { if (k < 0 || (k & 3) == (s[0] > wx ? L : R) && !near) continue; w.stand(n[0], n[1], n[2], n[3]); l.x = s[0]; l.y = s[1]; l.next = (int) s[2]; run(k, 1, (k & J) != 0 ? 120 : k == 0 ? 5 : 60); if (boarded.contains(l)) break; } if (boarded.contains(l)) break; } }
    }
    public static void main(String[] a) throws Exception {
        GogArchive g = new GogArchive(new File(a[0])); Bd2Catalog c = new Bd2Catalog(g); int seconds = Integer.parseInt(a[1]); for (String land : a.length > 2 ? Arrays.asList(a).subList(2, a.length) : c.episodes) System.out.println(new Bd2Reach(g, c, land, seconds).search());
    }
}
