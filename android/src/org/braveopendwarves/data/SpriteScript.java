package org.braveopendwarves.data;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.*;

/** X-06: creature.ini, bullet .ini and .anm texts of the later games: parameters, surfaces made of picture files, animations. */
public final class SpriteScript {
    public static final class Picture { public final String file; public final boolean flipX, flipY; Picture(String f, boolean x, boolean y) { file = f; flipX = x; flipY = y; } }
    public static final class Surface { public final String name; public int columns, rows, directionOffset; /** The transparent colour is black, not magenta. */ public boolean blackKey; public final List<Picture> pictures = new ArrayList<Picture>(); Surface(String n) { name = n; } }
    /** delay in milliseconds; event is raised after this frame, or null. */
    public static final class Frame { public final Surface surface; public final int index, delay; public String event; Frame(Surface s, int i, int d) { surface = s; index = i; delay = d; } }
    public static final class Animation { public final String name; public final List<Frame> frames = new ArrayList<Frame>(); public int length; /** Animation that follows, or null. */ public String next; Animation(String n) { name = n; } }

    public int width, height, walkSpeed, stepWidth, bodyWidth, bodyHeight;
    public final Map<String, Surface> surfaces = new LinkedHashMap<String, Surface>();
    public final Map<String, Animation> animations = new LinkedHashMap<String, Animation>();

    public SpriteScript(byte[] bytes) throws IOException { this(bytes, false); }
    /** lenient: Brave Dwarves 2 passes over commands it does not know; its authors switched frames off by writing FAME. */
    public SpriteScript(byte[] bytes, boolean lenient) throws IOException {
        if (bytes.length > 1 << 20) throw new IOException("Opis animacji jest za duzy");
        String[] lines = new String(bytes, Charset.forName("windows-1252")).split("\r\n|\n|\r");
        Surface surface = null; Animation animation = null; int delay = 0; boolean flipX = false, flipY = false, params = false;
        for (String raw : lines) {
            int comment = raw.indexOf("//"); String line = (comment < 0 ? raw : raw.substring(0, comment)).trim();
            if (line.isEmpty() || line.equals("{") || line.equals("}")) continue;
            if (!line.startsWith("*") && lenient) continue;
            if (!line.startsWith("*")) throw new IOException("Nieznany wiersz opisu animacji: " + line);
            String[] part = line.substring(1).split("\\s+", 2); String word = part[0].toUpperCase(Locale.ROOT), rest = part.length > 1 ? part[1].trim() : "";
            if (word.equals("PARAMS")) { params = true; surface = null; animation = null; }
            else if (word.equals("SURFACE")) { params = false; animation = null; surface = new Surface(rest); flipX = flipY = false; if (rest.isEmpty() || surfaces.put(key(rest), surface) != null) throw new IOException("Bledna powierzchnia animacji"); }
            else if (word.equals("ANIMATION")) { params = false; surface = null; delay = 0; animation = new Animation(rest); if (rest.isEmpty() || animations.put(key(rest), animation) != null) throw new IOException("Bledna nazwa animacji: " + rest); }
            else if (params && word.equals("BITMAP_SIZE")) { int[] n = numbers(rest, 2); width = n[0]; height = n[1]; }
            else if (params && word.equals("WIDTH")) bodyWidth = numbers(rest, 1)[0];
            else if (params && word.equals("WALK_SPEED")) walkSpeed = numbers(rest, 1)[0];
            else if (params && word.equals("STEP_WIDTH")) stepWidth = numbers(rest, 1)[0];
            else if (params && word.equals("HEIGHT")) bodyHeight = numbers(rest, 1)[0];
            else if (surface != null && word.equals("SIZE")) { int[] n = numbers(rest, 2); surface.columns = n[0]; surface.rows = n[1]; }
            else if (surface != null && word.equals("DIRECTION_OFFSET")) surface.directionOffset = numbers(rest, 1)[0];
            else if (surface != null && word.equals("FLIP_X")) flipX = true;
            else if (surface != null && word.equals("FLIP_Y")) flipY = true;
            else if (surface != null && word.equals("FLIP_NONE")) flipX = flipY = false;
            else if (surface != null && word.equals("FILES")) { for (String f : rest.split(",")) if (!f.trim().isEmpty()) surface.pictures.add(new Picture(f.trim(), flipX, flipY)); }
            else if (animation != null && word.equals("DELAY")) delay = numbers(rest, 1)[0];
            else if (animation != null && word.equals("EVENT")) { if (animation.frames.isEmpty()) { if (lenient) continue; throw new IOException("Zdarzenie przed klatka"); } animation.frames.get(animation.frames.size() - 1).event = rest; }
            else if (animation != null && word.equals("FRAME")) {
                String[] f = rest.split(","); Surface s = surfaces.get(key(f[0].trim())); if (s == null || f.length < 2) throw new IOException("Klatka bez powierzchni: " + rest);
                int own = f.length > 2 && !f[2].trim().isEmpty() ? number(f[2]) : delay; Frame frame = new Frame(s, number(f[1]), own);
                if (own < 0 || frame.index < 0 || frame.index >= s.pictures.size()) throw new IOException("Klatka poza powierzchnia: " + rest);
                animation.frames.add(frame); animation.length += own;
            }
            else if (lenient) { if (word.equals("COLORKEY") && surface != null) surface.blackKey = rest.equals("0"); else if (word.equals("GOTO") && animation != null) animation.next = rest; else if (word.equals("WEAPON")) { params = false; surface = null; animation = null; } }
            else throw new IOException("Nieznane polecenie opisu animacji: " + line);
        }
        if (width < 1 || height < 1 || animations.isEmpty() && !lenient) // invisible weapons have a size and nothing else
            throw new IOException("Niepelny opis animacji");
    }
    public Animation animation(String name) { return animations.get(key(name)); }
    /** Picture of a frame for one of two directions; surfaces without a second direction have offset 0. */
    public static Picture picture(Frame f, int direction) { int i = f.index + direction * f.surface.directionOffset; return f.surface.pictures.get(i < f.surface.pictures.size() ? i : f.index); }
    private static String key(String s) { return s.toUpperCase(Locale.ROOT); }
    private static int number(String s) throws IOException { try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { throw new IOException("Bledna liczba opisu animacji: " + s); } }
    private static int[] numbers(String s, int n) throws IOException { String[] p = s.split(","); if (p.length < n) throw new IOException("Za malo liczb: " + s); int[] r = new int[n]; for (int i = 0; i < n; i++) r[i] = number(p[i]); return r; }
}
