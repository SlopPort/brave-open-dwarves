package org.braveopendwarves.data;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.*;

/** T-34: the ten best results of Brave Dwarves 2, kept only on the device. PORT: the game sends them to its site instead. */
public final class Bd2Scores {
    public static final int MOST = 10;
    public static final class Row { public final int score, hero, seconds; public final String land; public final boolean done; Row(int s, String l, int h, int t, boolean d) { score = s; land = l; hero = h; seconds = t; done = d; } }
    public final List<Row> rows = new ArrayList<Row>();
    public Bd2Scores() { }
    /** Damaged lines are left out. */
    public Bd2Scores(byte[] b) {
        for (String l : new String(b, Charset.forName("UTF-8")).split("\n")) { String[] p = l.split("\t"); if (p.length != 5) continue; try { add(Integer.parseInt(p[0]), p[1], Integer.parseInt(p[2]), Integer.parseInt(p[3]), p[4].equals("1")); } catch (NumberFormatException e) { } }
    }
    /** The place from 0, or -1 when the result is too low. */
    public int add(int score, String land, int hero, int seconds, boolean done) {
        if (score <= 0) return -1; int at = 0; while (at < rows.size() && rows.get(at).score >= score) at++; if (at >= MOST) return -1;
        rows.add(at, new Row(score, land, hero, seconds, done)); if (rows.size() > MOST) rows.remove(MOST); return at;
    }
    public byte[] bytes() throws IOException { StringBuilder s = new StringBuilder(); for (Row r : rows) s.append(r.score).append('\t').append(r.land).append('\t').append(r.hero).append('\t').append(r.seconds).append('\t').append(r.done ? 1 : 0).append('\n'); return s.toString().getBytes("UTF-8"); }
}
