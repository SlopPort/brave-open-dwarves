package org.braveopendwarves.data;

import java.io.IOException;
import java.util.*;

/** T-33: the sounds of Brave Dwarves 2 by the names used in its texts, "Creatures.Bat" for *SOUND Bat of Sound/Creatures.ini. */
public final class Bd2SoundTable {
    public static final class Entry { public final String name, file; public final int copies; Entry(String n, String f, int c) { name = n; file = f; copies = c; } }
    public final Map<String, Entry> entries = new TreeMap<String, Entry>();
    public Bd2SoundTable(GogArchive a) throws IOException {
        for (GogArchive.Entry e : a.entries()) { String n = e.name.replace('\\', '/'); if (!n.toLowerCase(Locale.ROOT).matches("data/sound/[^/]+\\.ini")) continue; String group = n.substring(n.lastIndexOf('/') + 1, n.length() - 4);
            for (Bd2Script.Block b : new Bd2Script(a.read(e.name)).all("SOUND")) { if (!b.has("FILE")) continue; String f = "Data/Sound/" + b.text("FILE").trim().replace('\\', '/'); if (a.contains(f)) entries.put(Bd2Catalog.key(group + "." + b.name), new Entry(group + "." + b.name, f, Math.max(1, Math.min(8, b.number("MAX_SOURCES", 1))))); } }
    }
    public Entry get(String name) { return name == null ? null : entries.get(Bd2Catalog.key(name)); }
}
