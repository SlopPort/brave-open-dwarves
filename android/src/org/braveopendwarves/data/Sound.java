package org.braveopendwarves.data;

/** The 30 samples loaded at 0x422ad0 and how many copies of each may play at once (second argument of 0x424120; 0 means 16 at 0x444320).
 * Every call of 0x4447d0 in the EXE passes volume 100 and pan 50, the centre. */
public enum Sound {
    CLOCK("Clock",1),WHIP("Whip"),TELEPORT("Teleport"),THUNDER("Thunder"),GEM("DiamodPickup"),CHEST("GoldChest"),SEEK_STAR("SeekStar"),BURN("Burn"),
    SPLASH("WaterSplash"),STAR_SHIELD("StarShield"),FIRE_SICKLE("FireSickle"),LIFT_REVERSE("LiftCreakRev"),LIFT("LiftCreak"),DOOR("ExitDoor"),KEY("KeyPickup"),
    HAMMER("Hammer"),ICICLE("Icicle"),TORNADO("Tornado"),BOULDER_BLOW("Boulder_blow"),BOULDER_START("Boulder_start"),CLIMB("Climb",1),WALK("Walk",1),
    CHARGE("charge"),WATER_ARROW("waterarrow"),FIREBALL("fireball"),AXE("axe"),MAGIC("bt_magic"),CRAWLER_FIRE("crawler_fire"),BORN("skel_born"),THROW("skel_throw");

    public final String file;
    public final int limit;
    Sound(String name){this(name,16);}
    Sound(String name,int limit){file="Data/Sound/"+name+".wav";this.limit=limit;}

    /** Receives sounds in the order the rules start them. */
    public interface Sink {void sound(Sound sound);}
    static final Sink SILENT=new Sink(){@Override public void sound(Sound sound){}};

    /** 0x4162b0: gems, chests, the time stop and keys are the only items with a sound; null for the rest. */
    public static Sound item(int type){return type>=1&&type<=6?GEM:ItemRules.chest(type)?CHEST:type==20?CLOCK:type>=41&&type<=43?KEY:null;}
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

    /** File of this sample in an archive: WAV in the first game, OGG in Back for Treasures, where the gems have other names. */
    public String fileIn(GogArchive archive){
        if(archive.contains(file))return file;
        return this==GEM?"Data/Sound/BlueGem.ogg":file.substring(0,file.length()-3)+"ogg";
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
        public Limiter(){for(Sound s:Sound.values())ends[s.ordinal()]=new long[s.limit];}
        public void setLength(Sound sound,int millis){length[sound.ordinal()]=millis;}
        /** True when a copy may start at this time. */
        public boolean start(Sound sound,long now){
            long[] slots=ends[sound.ordinal()];
            for(int i=0;i<slots.length;i++)if(slots[i]<=now){slots[i]=now+length[sound.ordinal()];return true;}
            return false;
        }
    }
}
