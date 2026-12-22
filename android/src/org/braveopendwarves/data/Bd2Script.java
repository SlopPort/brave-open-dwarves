package org.braveopendwarves.data;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.*;

/**
 * The "*COMMAND value" texts of Brave Dwarves 2: element groups, items, weapons, shop, music, sounds and hints.
 * A command outside braces opens a block when "{" follows; commands the authors switched off by a wrong letter
 * (OVE_EFFECT, FAME) are kept under that name and nobody asks for them.
 */
public final class Bd2Script {
    public static final class Block {
        public final String kind, name;
        private final Map<String, String> values = new LinkedHashMap<String, String>();
        Block(String kind, String name) { this.kind = kind; this.name = name; }
        public boolean has(String word) { return values.containsKey(word); }
        /** The value, "" for a command without one, or null. */
        public String text(String word) { return values.get(word); }
        public int number(String word, int absent) throws IOException { return number(word, 0, absent); }
        /** One of the numbers separated by commas. */
        public int number(String word, int index, int absent) throws IOException {
            String v = values.get(word); if (v == null) return absent;
            String[] p = v.split(","); if (index >= p.length || p[index].trim().isEmpty()) return absent;
            try { return Integer.parseInt(p[index].trim()); } catch (NumberFormatException e) { throw new IOException("Bledna liczba " + word + ": " + v); }
        }
    }
    public final List<Block> blocks = new ArrayList<Block>();

    public Bd2Script(byte[] bytes) throws IOException {
        if (bytes.length > 1 << 20) throw new IOException("Plik opisu jest za duzy");
        Block open = null, last = null; int closed = 0;
        for (String raw : new String(bytes, Charset.forName("windows-1252")).split("\r\n|\n|\r")) {
            int comment = raw.indexOf("//"); String line = (comment < 0 ? raw : raw.substring(0, comment)).trim();
            if (line.isEmpty()) continue;
            if (line.equals("{")) { if (last == null || open != null) throw new IOException("Nieoczekiwany nawias opisu"); open = last; }
            else if (line.equals("}")) { 
                if (open == null) { // element m-4 of "Winter machineries.ini" has lost its "{"
                    if (closed + 1 >= blocks.size()) throw new IOException("Nieoczekiwany nawias opisu");
                    while (blocks.size() > closed + 1) { Block b = blocks.remove(closed + 1); blocks.get(closed).values.put(b.kind, b.name); }
                }
                open = null; last = null; closed = blocks.size();
            }
            else if (line.startsWith("*")) {
                String[] p = line.substring(1).split("\\s+", 2); String word = p[0].toUpperCase(Locale.ROOT), value = p.length > 1 ? p[1].trim() : "";
                if (open != null) open.values.put(word, value); else blocks.add(last = new Block(word, value));
            } else throw new IOException("Nieznany wiersz opisu: " + line);
        }
        if (open != null) throw new IOException("Niezamkniety blok opisu");
    }
    public List<Block> all(String kind) { List<Block> r = new ArrayList<Block>(); for (Block b : blocks) if (b.kind.equals(kind)) r.add(b); return r; }

    /** The "[section]" and "name = value" texts: episode.ini, CreaturesHP.ini, Monsters.ini, sprite tables. Keys are lower case. */
    public static Map<String, Map<String, String>> sections(byte[] bytes) throws IOException {
        if (bytes.length > 1 << 20) throw new IOException("Plik ustawien jest za duzy");
        Map<String, Map<String, String>> all = new LinkedHashMap<String, Map<String, String>>(); Map<String, String> now = null;
        for (String raw : new String(bytes, Charset.forName("windows-1252")).split("\r\n|\n|\r")) {
            String line = raw.trim(); if (line.isEmpty() || line.startsWith("//") || line.startsWith(";")) continue;
            if (line.startsWith("[") && line.endsWith("]")) { String k = line.substring(1, line.length() - 1).trim().toLowerCase(Locale.ROOT); now = all.get(k); if (now == null) all.put(k, now = new LinkedHashMap<String, String>()); continue; }
            int eq = line.indexOf('='); if (eq < 1 || now == null) throw new IOException("Nieznany wiersz ustawien: " + line);
            now.put(line.substring(0, eq).trim().toLowerCase(Locale.ROOT), line.substring(eq + 1).trim());
        }
        return all;
    }
}
