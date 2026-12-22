package org.braveopendwarves.data;

/** The first 30 are the samples loaded at 0x422ad0 and how many copies of each may play at once (second argument of 0x424120; 0 means 16 at 0x444320).
 * Every call of 0x4447d0 in the EXE passes volume 100 and pan 50, the centre. */
public enum Sound {
    CLOCK("Clock",1,"clock",1),WHIP("Whip",16,"whip",1),TELEPORT("Teleport",16,"boss 3 teleport",5),THUNDER("Thunder",16,"thunder",5),GEM("DiamodPickup",16,"diamond 1",5),
    CHEST("GoldChest",16,"gold chest",5),SEEK_STAR("SeekStar",16,"seek star",5),BURN("Burn",16,"burn",1),SPLASH("WaterSplash",16,"water splash",1),STAR_SHIELD("StarShield",16,"star shield",1),
    FIRE_SICKLE("FireSickle",16,"fire sickle",1),LIFT_REVERSE("LiftCreakRev",16,"lift creak rev",5),LIFT("LiftCreak",16,"lift creak",5),DOOR("ExitDoor",16,"open exit door",1),KEY("KeyPickup",16,"key pickup",1),
    HAMMER("Hammer",16,"hammer",5),ICICLE("Icicle",16,"icicle",5),TORNADO("Tornado",16,"tornado",5),BOULDER_BLOW("Boulder_blow",16,"boulder blow",5),BOULDER_START("Boulder_start",16,"boulder fire",5),
    CLIMB("Climb",1,"climb",1),WALK("Walk",1,"walk one",1),CHARGE("charge",16,"charge",5),WATER_ARROW("waterarrow",16,"water arrow",5),FIREBALL("fireball",16,"fire ball",5),AXE("axe",16,"axe",5),
    MAGIC("bt_magic",16,"btmagic",5),CRAWLER_FIRE("crawler_fire",16,"boss 1 fire",5),BORN("skel_born",16,"skel born",1),THROW("skel_throw",16,"skel throw",1),
    // T0x411330: only in Back for Treasures
    WALK_LEFT("walk two",1),GEM_PURPLE("diamond 2",5),GEM_GREEN("diamond 3",5),BOTTLE("health",5),COINS("score item",5),ORB("orb",1),HEART("heart",1),BAT("bat launch",5),WORM_BORN("worm born",5),
    MENU_MOVE("menu move",5),MENU_CLICK("menu click",5);

    /** WAV of the first game, null for a sound of the later game only. */
    public final String file;
    /** Name in [Sound] of sound.ini in Back for Treasures. */
    public final String key;
    private final int first,later;
    Sound(String name,int limit,String key,int later){file="Data/Sound/"+name+".wav";this.key=key;first=limit;this.later=later;}
    Sound(String key,int later){file=null;this.key=key;first=0;this.later=later;}
    /** Copies that may play at once; 0 when the game does not have this sound. */
    public int limit(GameKind game){return game==GameKind.ONE?first:later;}

    /** Receives sounds in the order the rules start them. */
    public interface Sink {void sound(Sound sound);}
    static final Sink SILENT=new Sink(){@Override public void sound(Sound sound){}};

    /** 0x4162b0: gems, chests, the time stop and keys are the only items with a sound; null for the rest. */
    public static Sound item(int type){return type>=1&&type<=6?GEM:ItemRules.chest(type)?CHEST:type==20?CLOCK:type>=41&&type<=43?KEY:null;}
    /** T0x40ba60 with the table T0x40bdb8: here every item but the scroll 34 sounds; a gem has one of three samples at random. */
    static Sound item(GameKind game,int type,int random){
        if(game==GameKind.ONE)return item(type);
        if(type>=1&&type<=6)return random==0?GEM:random==1?GEM_PURPLE:GEM_GREEN;
        if(type==7||type==8||type==59||type==60||type==67||type==68)return CHEST;
        if(type>=44&&type<=46)return BOTTLE;
        if(type>=55&&type<=58)return ORB;
        switch(type){case 20:return CLOCK;case 34:return null;case 40:return TELEPORT;case 41:case 42:case 43:return KEY;case 51:return HEART;default:return COINS;}
    }
    private static final Sound[] SPELL={WATER_ARROW,FIREBALL,CHARGE,MAGIC,TORNADO,FIREBALL,CHARGE,BOULDER_START,ICICLE,FIREBALL,STAR_SHIELD,BOULDER_BLOW};
    /** 0x40b940; spell 9 is silent when it raises the shield. */
    static Sound spell(int spell){return SPELL[spell];}
    /** 0x40d760: sounds at the start of a blow. */
    static Sound windUp(int attack){return attack==1?AXE:attack==5?FIRE_SICKLE:attack==10?THUNDER:null;}
    /** 0x40dbc0: sounds when the wind-up ends. */
    static Sound blow(int attack){switch(attack){case 0:case 4:return WHIP;case 2:return SEEK_STAR;case 3:case 7:case 11:return HAMMER;case 6:return CHARGE;case 9:return BURN;default:return null;}}

    /** Length of a PCM WAV file in milliseconds. */
    public static int millis(byte[] wav)throws java.io.IOException{
        if(wav.length<12||wav[0]!='R'||wav[1]!='I'||wav[2]!='F'||wav[3]!='F')throw new java.io.IOException("Nieprawidlowy plik WAV");
        int rate=0;
        for(int p=12;p+8<=wav.length;){
            int size=GogArchive.le32(wav,p+4);
            if(size<0)break;
            if(wav[p]=='f'&&wav[p+1]=='m'&&p+20<=wav.length)rate=GogArchive.le32(wav,p+16);
            if(wav[p]=='d'&&wav[p+1]=='a'&&wav[p+2]=='t'&&rate>0)return (int)(Math.min(size,wav.length-p-8)*1000L/rate);
            if(size>wav.length-p-8)break;
            p+=8+size+(size&1);
        }
        throw new java.io.IOException("Nieprawidlowy plik WAV");
    }

    /** File of this sample: a WAV in the first game; Back for Treasures names its OGG files in sound.ini (T0x411280). */
    public String fileIn(GogArchive archive,GameKind game)throws java.io.IOException{
        if(game==GameKind.ONE)return file;
        boolean section=false;
        for(String raw:new String(archive.read("Data/Sound/sound.ini"),"ISO-8859-1").split("\r\n|\n|\r")){
            String line=raw.trim();if(line.startsWith("[")){section=line.equalsIgnoreCase("[Sound]");continue;}
            int eq=line.indexOf('=');if(section&&eq>0&&line.substring(0,eq).trim().equalsIgnoreCase(key))return "Data/"+line.substring(eq+1).trim().replace('\\','/');
        }
        throw new java.io.FileNotFoundException("sound.ini: "+key);
    }
    /** Length of a WAV or OGG Vorbis file in milliseconds: the last page counts all samples of the stream. */
    public static int length(byte[] b)throws java.io.IOException{
        if(b.length<4||b[0]!='O'||b[1]!='g'||b[2]!='g'||b[3]!='S')return millis(b);
        int rate=0;for(int p=28;p+16<=b.length&&p<400;p++)if(b[p]==1&&b[p+1]=='v'&&b[p+2]=='o'&&b[p+3]=='r'&&b[p+4]=='b'&&b[p+5]=='i'&&b[p+6]=='s'){rate=GogArchive.le32(b,p+12);break;}
        for(int p=b.length-14;p>=0&&rate>0;p--)if(b[p]=='O'&&b[p+1]=='g'&&b[p+2]=='g'&&b[p+3]=='S'){
            long samples=(GogArchive.le32(b,p+6)&0xffffffffL)|(long)GogArchive.le32(b,p+10)<<32;if(samples>0&&samples<rate*600L)return (int)(samples*1000/rate);break;}
        throw new java.io.IOException("Nieprawidlowy plik OGG");
    }

    /** 0x4447d0: a sample whose copies are all still playing is not started again; this alone makes Walk and Climb loop. */
    public static final class Limiter {
        private final long[][] ends=new long[Sound.values().length][];
        private final int[] length=new int[Sound.values().length];
        public Limiter(){this(GameKind.ONE);}
        public Limiter(GameKind game){for(Sound s:Sound.values())ends[s.ordinal()]=new long[s.limit(game)];}
        public void setLength(Sound sound,int millis){length[sound.ordinal()]=millis;}
        /** True when a copy may start at this time. */
        public boolean start(Sound sound,long now){
            long[] slots=ends[sound.ordinal()];
            for(int i=0;i<slots.length;i++)if(slots[i]<=now){slots[i]=now+length[sound.ordinal()];return true;}
            return false;
        }
    }
}
