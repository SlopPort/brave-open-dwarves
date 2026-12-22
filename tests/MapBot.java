import java.io.File;
import java.nio.file.Files;
import java.util.*;
import org.braveopendwarves.data.*;

/** W-21: Go-Explore bot on the real GameSession physics, foes removed and health kept full.
 * The archive holds, per (column,row,keys), the input sequence that reached it; each round replays
 * one from the map start (same seed, so deterministic) and adds random held inputs. A report, not proof: a map the bot does not finish may still be passable. */
public final class MapBot {
    static final GameSession.Host HOST = new GameSession.Host() {
        @Override public void prepareLevel(OriginalLevel next) {}
        @Override public void itemCollected(int type) {}
        @Override public void doorSound() {}
    };
    static void calm(GameSession s){s.combat.foes.clear();s.combat.health=20;}
    public static void main(String[] a) throws Exception {
        File save = File.createTempFile("bot", ".sav"); save.deleteOnExit();
        int rounds = a.length > 1 ? Integer.parseInt(a[1]) : 400;
        int done = 0, total = 0;
        try (GogArchive archive = new GogArchive(new File(a[0]))) {
            GameSession s = new GameSession(archive, save, HOST);
            int part = a.length > 2 ? Integer.parseInt(a[2]) : 0, parts = a.length > 3 ? Integer.parseInt(a[3]) : 1; // args: archive rounds part parts
            for (int map = part; map < s.levels.size(); map += parts) {
                Random r = new Random(map * 7919L); CombatWorld.seed(map);
                current = map; s.load(map); calm(s); s.paused = false;
                LinkedHashMap<Long, int[]> cells = new LinkedHashMap<>(); HashMap<Long,Integer> tries = new HashMap<>();
                long key0 = key(s); cells.put(key0, new int[0]);
                boolean exit = false; int maxKeys = 0; long steps = 0;
                for (int round = 0; round < rounds && !exit; round++) {
                    // prefer rarely chosen cells
                    long pick = key0; int best = Integer.MAX_VALUE; List<Long> ks = new ArrayList<>(cells.keySet());
                    for (int t = 0; t < 6; t++) { long k = ks.get(r.nextInt(ks.size())); int n = tries.getOrDefault(k, 0); if (n < best) { best = n; pick = k; } }
                    tries.merge(pick, 1, Integer::sum);
                    int[] path = cells.get(pick); CombatWorld.seed(map); s.load(map); calm(s); s.paused = false;
                    for (int q = 0; q < path.length && !exit; q += 2) exit = play(s, path[q], path[q + 1]);
                    ArrayList<Integer> mine = new ArrayList<>(); for (int v : path) mine.add(v);
                    for (int m = 0; m < 6 && !exit; m++) {
                        int c = r.nextInt(12) | (r.nextInt(4) == 0 ? 16 : 0), hold = 8 + r.nextInt(60);
                        if (r.nextInt(8) == 0) { c = 0; hold = 60 + r.nextInt(540); } // wait for or ride a lift
                        mine.add(c); mine.add(hold); steps += hold;
                        exit = play(s, c, hold);
                        if (exit) break;
                        maxKeys = Math.max(maxKeys, Integer.bitCount(s.keys));
                        long k = key(s);
                        if (!cells.containsKey(k)) { int[] np = new int[mine.size()]; for (int q = 0; q < np.length; q++) np[q] = mine.get(q); cells.put(k, np); }
                    }
                }
                total++; if (exit) done++;
                System.out.println(s.levels.get(map).replaceAll(".*/", "") + " exit=" + exit + " keys=" + maxKeys + " cells=" + cells.size() + " steps=" + steps);
            }
        }
        System.out.println("bot finished " + done + "/" + total);
    }
    static int current;
    static boolean play(GameSession s, int c, int hold) {
        s.left = c % 3 == 1; s.right = c % 3 == 2; int d = c & 15; s.up = d >= 3 && d < 6; s.down = d >= 6 && d < 9; s.jump = s.jumpHeld = d >= 9 || (c & 16) != 0;
        for (int i = 0; i < hold; i++) {
            s.step(); s.combat.foes.clear(); s.combat.health = 20;
            if (s.error != null) throw new AssertionError(s.error);
            if (s.completed || s.selected != current) return true;
        }
        return false;
    }
    static long key(GameSession s){return ((long)(int)(s.centerX()/64) << 40) | ((long)(int)(s.feetY()/64) << 8) | s.keys;}
}
