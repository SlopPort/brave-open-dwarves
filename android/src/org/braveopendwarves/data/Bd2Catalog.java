package org.braveopendwarves.data;

import java.io.IOException;
import java.util.*;

/** What the texts of BD2.dat say about elements, items, weapons, creatures and the shop, plus where the pictures lie. */
public final class Bd2Catalog {
    public static final class Element { public String name, group, picture; public int order, water, hostile; public boolean obstacle, ladder, gem, frightening; }
    public static final class Item { public String name, animation, sound, effect; public int score, shine, fly, respawn, effectValue; public boolean untouchable; }
    public static final class Weapon {
        public String name, movement, start, sound, moveEffect, hitEffect; public final int[] movementValues = new int[2], startValues = new int[2];
        public int strength, range, speed, reload, light, lightColour; public boolean solid, invisible, throughWalls, unlimited, showsHidden;
    }
    public static final class Product { public String name, image, event, argument; public int price, quantity, buyer, seconds; }

    public final Map<String, Element> elements = new HashMap<String, Element>();
    public final Map<String, Item> items = new HashMap<String, Item>();
    public final Map<String, Weapon> weapons = new TreeMap<String, Weapon>();
    public final Map<String, Integer> health = new HashMap<String, Integer>();
    public final List<Product> products = new ArrayList<Product>();
    /** Creature folders by type: the types on the screens count the lines of Monsters.ini from one. */
    public final List<String> creatures = new ArrayList<String>();
    public final List<String> episodes = new ArrayList<String>();
    /** Files of the songs by the names used in the lists of the lands. */
    private final Map<String, String> songs = new HashMap<String, String>();
    /** Element pictures by lower case name without the ending. */
    private final Map<String, String> pictures = new HashMap<String, String>();

    public Bd2Catalog(GogArchive a) throws IOException {
        List<String> texts = new ArrayList<String>();
        for (GogArchive.Entry e : a.entries()) {
            String n = e.name.toLowerCase(Locale.ROOT);
            if (n.startsWith("data/elements/") && n.endsWith(".bmp")) { String k = n.substring(n.lastIndexOf('/') + 1, n.length() - 4); if (!pictures.containsKey(k)) pictures.put(k, e.name); }
            else if (n.startsWith("data/elements/") && n.endsWith(".ini")) texts.add(e.name);
            else if (n.startsWith("data/weapon/") && n.endsWith(".ini")) { Weapon w = weapon(n.substring(12, n.length() - 4), a.read(e.name)); weapons.put(w.name, w); }
            else if (n.matches("data/levels/[^/]+/episode\\.ini")) episodes.add(e.name.split("/")[2]);
        }
        Collections.sort(episodes);
        if (a.contains("Data/Levels/Levels.txt")) { int at = 0; for (Bd2Script.Block b : new Bd2Script(a.read("Data/Levels/Levels.txt")).all("EPISODE")) for (int i = at; b.has("PATH") && i < episodes.size(); i++) if (episodes.get(i).equalsIgnoreCase(b.text("PATH").trim())) { episodes.add(at++, episodes.remove(i)); break; } } // the order in which lands open
        for (String t : texts) elements(a.read(t));
        for (Bd2Script.Block b : new Bd2Script(a.read("Data/Items/Items.ini")).all("ITEM")) {
            Item i = new Item(); i.name = b.name; i.animation = b.text("ANIMATION_FILE"); i.sound = b.text("SOUND"); i.score = b.number("SCORE", 0); i.shine = b.number("SHINE", 0); i.fly = b.number("FLY", 0); i.respawn = b.number("RESPAWNTIME", 0); i.untouchable = b.has("NOT_TOUCH");
            if (b.has("PICKUP_EFFECT")) { i.effect = b.text("PICKUP_EFFECT").split(",")[0].trim(); i.effectValue = b.number("PICKUP_EFFECT", 1, 0); }
            items.put(key(i.name), i);
        }
        for (Bd2Script.Block b : new Bd2Script(a.read("Data/Shop/Shop.ini")).all("PRODUCT")) {
            Product p = new Product(); p.name = b.name; p.image = b.text("IMAGE"); p.price = b.number("PRICE", 0); p.quantity = b.number("QUANTITY", 1); p.buyer = b.number("WHO_CAN_BUY", 0); p.seconds = b.number("TIME", 0);
            String[] e = (b.has("BUY_EVENT") ? b.text("BUY_EVENT") : "").split(","); p.event = e[0].trim(); p.argument = e.length > 1 ? e[1].trim() : ""; products.add(p);
        }
        for (Map<String, String> s : Bd2Script.sections(a.read("Data/Creatures/CreaturesHP.ini")).values()) for (Map.Entry<String, String> e : s.entrySet()) try { health.put(e.getKey(), Integer.parseInt(e.getValue())); } catch (NumberFormatException x) { throw new IOException("Bledne zdrowie stwora: " + e.getKey()); }
        for (GogArchive.Entry e : a.entries()) if (e.name.toLowerCase(Locale.ROOT).matches("data/music/[^/]+\\.ini")) for (Bd2Script.Block b : new Bd2Script(a.read(e.name)).all("MUSIC")) if (b.has("FILE")) songs.put(key(b.name), "Data/Music/" + b.text("FILE"));
        if (episodes.isEmpty()) throw new IOException("Brak krain BD2");
        for (String land : episodes) { List<String> kinds = new ArrayList<String>(); for (Map<String, String> s : Bd2Script.sections(a.read("Data/Levels/" + land + "/Monsters.ini")).values()) kinds.addAll(s.keySet()); if (kinds.size() > creatures.size()) { creatures.clear(); creatures.addAll(kinds); } } // the same order everywhere, some lists end earlier
    }
    private void elements(byte[] text) throws IOException {
        Bd2Script s = new Bd2Script(text); Map<String, Bd2Script.Block> groups = new HashMap<String, Bd2Script.Block>();
        for (Bd2Script.Block b : s.all("GROUP")) groups.put(key(b.name), b);
        for (Bd2Script.Block b : s.all("ELEMENT")) {
            Bd2Script.Block g = groups.get(key(String.valueOf(b.text("BELONGS_TO_GROUP")))); if (g == null) throw new IOException("Element bez grupy: " + b.name);
            Element e = new Element(); e.name = b.name; e.group = g.name; e.picture = pictures.get(key(b.name)); e.order = b.number("SORT_PRIORITY", g.number("SORT_PRIORITY", 0));
            e.obstacle = g.number("OBTACLE", 0) != 0; e.ladder = g.number("LADDER", 0) != 0; e.gem = g.has("GEM_INSIDE"); e.water = b.number("WATER", 0); e.hostile = b.number("HOSTILE", 0); e.frightening = b.has("TERRIFIC");
            elements.put(key(e.name), e);
        }
    }
    /** One weapon file: "*WEAPON" beside the animation blocks. */
    private static Weapon weapon(String name, byte[] text) throws IOException {
        List<Bd2Script.Block> all = new Bd2Script(text).all("WEAPON"); if (all.size() != 1) throw new IOException("Bledny opis broni " + name);
        Bd2Script.Block b = all.get(0); Weapon w = new Weapon(); w.name = name;
        w.solid = b.number("SOLID", 0) != 0; w.invisible = b.number("INVISIBLE", 0) != 0; w.throughWalls = b.number("IGNORE_OBSTACLES", 0) != 0; w.unlimited = b.has("UNLIMITED"); w.showsHidden = b.has("SHOW_HIDDEN_ITEMS");
        w.strength = b.number("STRENGTH", 0); w.range = b.number("RANGE", 0); w.speed = b.number("SPEED", 0); w.reload = b.number("RELOADTIME", 0); w.light = b.number("DYNAMIC_RADIUS", 0);
        for (int i = 0; i < 3; i++) w.lightColour = w.lightColour << 8 | b.number("DYNAMIC_COLOR", i, 0) & 255;
        w.sound = b.text("SOUND"); w.moveEffect = b.text("MOVE_EFFECT"); w.hitEffect = b.text("HIT_EFFECT");
        w.movement = b.has("MOVEMENT") ? b.text("MOVEMENT").split(",")[0].trim() : "STRAIGHT"; w.start = b.has("MOVE_START") ? b.text("MOVE_START").split(",")[0].trim() : "";
        for (int i = 0; i < 2; i++) { w.movementValues[i] = b.number("MOVEMENT", i + 1, 0); w.startValues[i] = b.number("MOVE_START", i + 1, 0); }
        return w;
    }
    public Element element(String name) { return elements.get(key(name)); }
    public Item item(String name) { return items.get(key(name)); }
    public String picture(String name) { return pictures.get(key(name)); }
    /** Icon of a weapon or a thing in the panel, or null. */
    public static String icon(boolean thing, String name) {
        if (!thing) return "Data/Weapon/Icons/" + name + ".bmp"; String k = key(name); if (k.startsWith("ring")) return "Data/Shop/Icons/" + k.substring(0, 4) + "00" + k.charAt(4) + k.charAt(4) + ".bmp";
        return "Data/Shop/Icons/" + (k.equals("itembowl") ? "bowl" : k.equals("itempin") ? "pin" : "hammer") + ".bmp";
    }
    public String mask(String name) { return pictures.get(key(name) + "a"); }
    /** Health from CreaturesHP.ini. */
    public int life(int type) { String n = creature(type); Integer v = n == null ? null : health.get(key(n)); return v == null ? 100 : v; }
    /** Folder of a creature type, or null. */
    public String creature(int type) { return type >= 1 && type <= creatures.size() ? creatures.get(type - 1) : null; }
    /** Songs of a land in their order; the numbers beside them, probably seconds, are not used yet. */
    public List<String> songs(GogArchive a, String land) throws IOException {
        List<String> r = new ArrayList<String>(); String list = "Data/Levels/" + land + "/music_list.ini"; if (!a.contains(list)) return r;
        for (Bd2Script.Block b : new Bd2Script(a.read(list)).all("TRACK")) { String f = songs.get(key(b.name.split(",")[0].trim())); if (f != null && a.contains(f)) r.add(f); }
        return r;
    }
    static String key(String s) { return s.toLowerCase(Locale.ROOT); }
}
