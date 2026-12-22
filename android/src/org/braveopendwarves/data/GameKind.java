package org.braveopendwarves.data;

/** X-10, X-13: the numbers in which the supported games differ. Addresses of TREASURES are in its own program, see analysis/ROZNICE-TREASURES.md. */
/* T0x... is an address in the program of Back for Treasures; plain 0x... elsewhere belongs to the first game. */
public final class GameKind {
    /** Brave Dwarves, 50 maps. */
    public static final GameKind ONE = new GameKind("Brave Dwarves", "", 70, 80, 75, 10, 50);
    /** Brave Dwarves: Back for Treasures, 100 maps. */
    public static final GameKind TREASURES = new GameKind("Back for Treasures", "treasures-", 40, 40, 60, 20, 100);

    /** Brave Dwarves 2: another kind of game, only its screens can be viewed so far (Bd2View); the numbers of maps and heroes are not used. */
    public static final GameKind BD2 = new GameKind("Brave Dwarves 2", "bd2-", 40, 40, 60, 0, 0);
    public static final GameKind[] ALL = {ONE, TREASURES, BD2};

    public final String title;
    /** Put before the names of the save files; empty for the first game, whose files keep their old names. */
    public final String prefix;
    public final int wizardWidth, warriorWidth, heroHeight, bossPeriod, lastMap;

    private GameKind(String title, String prefix, int wizardWidth, int warriorWidth, int heroHeight, int bossPeriod, int lastMap) {
        this.title = title; this.prefix = prefix; this.wizardWidth = wizardWidth; this.warriorWidth = warriorWidth;
        this.heroHeight = heroHeight; this.bossPeriod = bossPeriod; this.lastMap = lastMap;
    }

    /** The game an archive belongs to, or null when its files are neither. */
    public static GameKind of(GogArchive archive) {
        if (archive.contains("Data/Items/Items.ini") && archive.contains("Data/Creatures/CreaturesHP.ini")) return BD2;
        if (!archive.contains("Data/Items.pcx")) return null;
        if (archive.contains("Data/Creatures/Gnome1.pcx")) return ONE;
        return archive.contains("Data/Creatures/Gnome1/creature.ini") ? TREASURES : null;
    }

    public String dataFile() { return this == ONE ? "Gnomes.dat" : this == BD2 ? "BD2.dat" : "Treasures.dat"; }
    public int heroWidth(boolean wizard) { return wizard ? wizardWidth : warriorWidth; }
    public boolean bossMap(int number) { return number % bossPeriod == 0; }
    /** T0x40af30: the first map of a chapter takes the powers away. */
    public boolean chapterStart(int number) { return number > 0 && number % bossPeriod == 1; }

    /** Pixels per step up or down. TREASURES: T0x41e030, T0x41e120 (first hero, the same in water), T0x41f220, T0x41f320 (second hero). */
    public int airSpeed(boolean wizard, boolean water) { return this == ONE ? water ? 2 : 4 : water && !wizard ? 3 : 5; }
    /** Sideways pixels per step while rising; the first hero of TREASURES gets one more than its wall probe. */
    public int riseSide(boolean wizard, boolean water) { return (this == ONE && wizard ? 3 : 4) - (water ? 1 : 0); }
    public int riseProbe(boolean wizard, boolean water) { return (wizard ? 3 : 4) - (water ? 1 : 0); }

    // Handler table T0x4b867c, collision width and height by actor type.
    private static final int[] WIDTH = {32, 0, 64, 44, 92, 96, 64, 0, 186, 160, 90, 80, 92}, HEIGHT = {50, 0, 25, 54, 105, 90, 32, 0, 122, 40, 118, 80, 105};
    private static final int[] T_WIDTH = {32, 0, 64, 44, 76, 68, 64, 0, 186, 140, 90, 80, 92}, T_HEIGHT = {50, 0, 25, 54, 105, 110, 32, 0, 122, 130, 118, 80, 105};
    public int foeWidth(int type) { return (this == ONE ? WIDTH : T_WIDTH)[type >= 0 && type <= 12 ? type : 0]; }
    public int foeHeight(int type) { return (this == ONE ? HEIGHT : T_HEIGHT)[type >= 0 && type <= 12 ? type : 0]; }

    /** Steps before a dead creature returns, set by its hit handler; 0 means never. */
    public int respawnTicks(int type, int map) {
        if (type == 8) return 11250000;
        if (type == 9 && this == TREASURES) return 0; // T0x41cad0 sets 10000, but state 4 of T0x41cb60 never counts it
        if (type == 9 || type == 10 || type == 12) return map % 10 == 0 ? 750000 : 750; // T0x41c300: the remainder is of ten here too
        if (type < 2 || type > 6) return 0;
        if (this == ONE) return type == 2 ? 750 : type == 6 ? 600 : 1125;
        return type == 2 ? 900 : type == 6 ? 750 : 1350;
    }
    /** Steps a returned creature spends growing out of the ground. */
    public int hiddenTicks(int type) {
        if (this == ONE) return type == 5 ? 39 : type == 4 || type == 8 ? 40 : type == 3 ? 99 : 100;
        return type == 5 ? 79 : type == 8 ? 40 : type == 3 ? 99 : type == 4 || type == 6 ? 80 : type == 2 ? 80 : 100;
    }
    /** Steps of an attack; the shot leaves on step 1, for bosses 10..12 and for boss 9 of the first game on step 60. */
    public int attackTicks(int type) { return type == 4 || type == 8 ? 29 : type == 5 ? 48 : this == TREASURES && (type == 6 || type == 9) ? 29 : 79; }
    /** Pause of type 5 at walls and ledges. */
    public int pauseTicks() { return this == ONE ? 75 : 150; }
    public int spiderSpeed() { return this == ONE ? 4 : 2; }

    /** T0x4032c0 takes the size of a shot from its picture cell, BITMAP_SIZE of the text named at T0x402560. */
    private static final int[][] SHOT = {null, {24,40}, {32,32}, {32,24}, null, {40,40}, {64,30}, {64,64}, {32,70}, {12,12}, {64,80}, {60,60}, {28,28}, {32,32}, {8,46}, null,
        {60,60}, {64,64}, {32,106}, {28,28}, {80,80}, {40,40}, {32,40}, {64,64}, {12,12}, null, {60,124}, {64,64}, {20,20}, {12,12}, {60,60}, {28,28}};
    /** Null where the size is that of the first game. Type 4 has no picture; its size in TREASURES is not known. */
    public int[] shotSize(int kind) { return this == ONE || kind < 0 || kind >= SHOT.length ? null : SHOT[kind]; }
    private static final String[] SHOT_SCRIPT = {null, "water_arrow", "skelbone", "crawler_fire", null, "fireball", "stake", "lightning", "charge", "firework", "tornado", "bigboulder", "smallboulder", "starshield", "icicle", null,
        "bigboulder", "ball_lightning", "earth_pin", "stone_sheild", "fire_sickle", "seek_star", "liquid_fire", "big_bolt", "wave", null, "web", "skull", "ball_lightning_s", "big_bolt_s", "bigboulder2", "smallsnow"};
    /** Animation text of a shot in TREASURES, or null when nothing is drawn. */
    public static String shotScript(int kind) { return kind < 0 || kind >= SHOT_SCRIPT.length || SHOT_SCRIPT[kind] == null ? null : "Data/Bullets/bt_" + SHOT_SCRIPT[kind] + ".ini"; }
    private static final String[] ACTOR = {null, "Gnome1", "Worm", "Bat", "Skel", "Minoskel", "Crawler", "Gnome2", "boss_spider", "Boss_worm", "boss_mino", "fire_elemental", "lich"};
    public static String actorFolder(int type) { return "Data/Creatures/" + ACTOR[type] + "/"; }

    /** Item 39 gives ten points in TREASURES (T0x4b8c98) and its three stray types give none. */
    public int score(int type) {
        if (this == TREASURES) { if (type == 39) return 10; if (type > 68) return 0; }
        return ItemRules.score(type);
    }
    public boolean itemSupported(int type) { return this == TREASURES ? type > 0 : ItemRules.supported(type); }
}
