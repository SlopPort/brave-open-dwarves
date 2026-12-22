package org.braveopendwarves.data;

import java.io.IOException;
import java.util.*;

/** episode.ini of one land of Brave Dwarves 2: start, borders, keys and the routes of its lifts. */
public final class Bd2Episode {
    /** A stop of a lift; a few lifts of Castle, Forest and Mines are left over from the authors and name screens that do not exist: screen numbers as in the names of the level files, then pixels on that screen. */
    public static final class Stop { public final int a, b, x, y; Stop(int a, int b, int x, int y) { this.a = a; this.b = b; this.x = x; this.y = y; } }
    public static final class Lift { public final String name; public final Stop[] route; Lift(String n, Stop[] r) { name = n; route = r; } }

    /** Kind 0 waits for the "down" key, 1 takes at once, 2 is a shop, 3 opens with all the main keys. */
    public static final class Teleport { public final int id, a, b, x, y, kind, target; public final boolean disabled; Teleport(int id, int a, int b, int x, int y, int kind, int target, boolean disabled) { this.id = id; this.a = a; this.b = b; this.x = x; this.y = y; this.kind = kind; this.target = target; this.disabled = disabled; } }

    public final String folder, name, liftPicture, background, gateOpened, gateClosed;
    public final int startA, startB, startX, startY, left, top, right, bottom, mainKeys;
    public final boolean checkHead;
    public final List<Lift> lifts = new ArrayList<Lift>();
    public final List<Teleport> teleports = new ArrayList<Teleport>();

    public Bd2Episode(String folder, byte[] bytes) throws IOException {
        this.folder = folder;
        Map<String, Map<String, String>> all = Bd2Script.sections(bytes); Map<String, String> main = all.get("brave dwarves");
        if (main == null) throw new IOException("Brak opisu krainy");
        name = main.get("name"); liftPicture = main.get("lift name"); background = main.get("default background"); gateOpened = main.get("gate opened"); gateClosed = main.get("gate closed");
        int[] w = numbers(main, "world start", 2), p = numbers(main, "player start", 2), b = numbers(main, "border", 4);
        startA = w[0]; startB = w[1]; startX = p[0]; startY = p[1]; left = b[0]; top = b[1]; right = b[2]; bottom = b[3];
        mainKeys = numbers(main, "main keys", 1)[0]; checkHead = numbers(main, "check head", 1)[0] != 0;
        if (name == null || startA < left || startA > right || startB < top || startB > bottom || right > 999 || bottom > 999 || left < 0 || top < 0) throw new IOException("Bledny opis krainy");
        Map<Integer, Stop> stops = new HashMap<Integer, Stop>();
        for (Map.Entry<String, Map<String, String>> e : all.entrySet()) if (e.getKey().startsWith("waypoint ")) {
            Map<String, String> s = e.getValue();
            stops.put(numbers(s, "uin", 1)[0], new Stop(numbers(s, "worldx", 1)[0], numbers(s, "worldy", 1)[0], numbers(s, "positionx", 1)[0], numbers(s, "positiony", 1)[0]));
        }
        for (Map.Entry<String, Map<String, String>> e : all.entrySet()) if (e.getKey().startsWith("lift ")) {
            List<Stop> route = new ArrayList<Stop>(); Map<String, String> s = e.getValue();
            for (int i = 1; s.containsKey("waypoint " + i); i++) { Stop t = stops.get(numbers(s, "waypoint " + i, 1)[0]); if (t == null) throw new IOException("Winda bez przystanku"); route.add(t); }
            lifts.add(new Lift(s.get("name"), route.toArray(new Stop[0])));
        }
        for (Map.Entry<String, Map<String, String>> e : all.entrySet()) if (e.getKey().startsWith("teleport ")) {
            Map<String, String> t = e.getValue(); int kind = number(t, "activation type", 0);
            teleports.add(new Teleport(number(t, "uin", 0), number(t, "worldx", -1), number(t, "worldy", -1), number(t, "positionx", -1), number(t, "positiony", -1), kind, number(t, "dest", 0), kind != 3 && number(t, "disabled", 1) != 0));
        }
    }
    public Teleport teleport(int id) { for (Teleport t : teleports) if (t.id == id) return t; return null; }
    private static int number(Map<String, String> m, String key, int absent) throws IOException { return m.containsKey(key) ? numbers(m, key, 1)[0] : absent; }
    public String room(int a, int b) { return String.format(Locale.ROOT, "Data/Levels/%s/Level_%03d_%03d", folder, a, b); }

    private static int[] numbers(Map<String, String> m, String key, int n) throws IOException {
        String v = m.get(key); if (v == null) throw new IOException("Brak wartosci krainy: " + key);
        String[] p = v.split(","); if (p.length < n) throw new IOException("Za malo liczb krainy: " + key);
        int[] r = new int[n]; try { for (int i = 0; i < n; i++) r[i] = Integer.parseInt(p[i].trim()); } catch (NumberFormatException e) { throw new IOException("Bledna liczba krainy: " + v); }
        return r;
    }
}
