package org.braveopendwarves.data;

/** Level music choice from the original at VA 0x413367..0x413402. */
public final class MusicRules {
    private static final String[] THEMES = {"GNOM3.IT", "GNOM2.IT", "GNOM7.IT", "GNOM9.IT", "GNOM8.IT"};

    /** 0x42eca0 and 0x427b20. */
    public static final String MENU = "Data/Music/GNOM2.IT", ENDING = "Data/Music/happy_end.it";

    private MusicRules() {}

    /** T0x411920: ordinary maps of Back for Treasures share a list of five songs that goes on from map to map; a stopped or finished song gives way to the next. */
    public static final String LIST = "list";
    private static final String[] SONGS = {"3DGNOM12", "B_halo", "B_INVSBL", "B_STRGHT", "FL4"};
    /** T0x411330 with the table T0x4b899c; the counter goes up before the first song, so the game opens with the second. */
    public static String song(int turn) { return "Data/Music/" + SONGS[turn % SONGS.length] + ".mo3"; }
    public static String track(GameKind game, int levelNumber, int theme) { return game == GameKind.ONE ? track(levelNumber, theme) : game.bossMap(levelNumber) ? "Data/Music/B_HIGHW.mo3" : LIST; }
    /** T0x418240 and T0x411fdd. */
    public static String menu(GameKind game) { return game == GameKind.ONE ? MENU : "Data/Music/B_DSTRM.mo3"; }
    public static String ending(GameKind game) { return game == GameKind.ONE ? ENDING : "Data/Music/3DGNOM16.mo3"; }

    /** Every tenth map uses the boss theme; other maps select by level theme 1..5. */
    public static String track(int levelNumber, int theme) {
        if (levelNumber % 10 == 0) return "Data/Music/boss_theme.it";
        if (theme < 1 || theme > THEMES.length) return null;
        return "Data/Music/" + THEMES[theme - 1];
    }
}
