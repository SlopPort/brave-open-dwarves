package org.braveopendwarves.data;

/** Scores from EXE 49f258; effects from dispatch 4162b0.
 * Healing uses original health units. */
public final class ItemRules {
    private ItemRules(){}
    private static final int[] SCORE={0,70,75,80,85,90,95,50,60,300,300,300,500,600,700,800,900,900,1000,15,20,0,0,0,0,0,0,30,1000,1100,1200,1300,1400,1500,200,200,5,10,15,1,10,150,150,150,10,10,10,150,25,10,10,50,400,450,500,50,50,50,50,700,70,0,0,0,0,0,0,500,600};
    /** W-07: maps 15 (type 182) and 19 (type 162) hold types past every table; 0x4161b0 still picks them up, 0x4162b0 has no case for them
     * and 0x42eba0 reads the dwords 0x49f258+4*type, which lie in the data after the 69-entry table. */
    public static final int STRAY_162_SCORE=4128911, STRAY_182_SCORE=983183;
    /** W-06: types 70, 71, 79, 88 are also past the dispatch (case 1..68); 0x42eba0 reads 0x49f258+4*type: 0, 0, 1347374669, 2054781047. */
    public static int score(int type){switch(type){case 70:case 71:return 0;case 79:return 1347374669;case 88:return 2054781047;case 162:return STRAY_162_SCORE;case 182:return STRAY_182_SCORE;default:return type>0&&type<SCORE.length?SCORE[type]:0;}}
    /** W-02/W-05: 0x4162b0 stores types 9..11 as a byte at 0x4a89f8+0x1b and 52..54 at +0x1a; no game code reads either byte
     * (only the 51 byte map-entry copy moves them), so these pickups give score and vanish with no other effect. */
    public static int equipmentSlot(int type){return type>=9&&type<=11?0x1b:type>=52&&type<=54?0x1a:-1;}
    public static boolean supported(int type){
        return type>=9&&type<=11||type>=52&&type<=54||type==34||type==70||type==71||type==79||type==88||type==162||type==182||type>=1&&type<=8||type>=12&&type<=20||type>=21&&type<=33||type>=35&&type<=51||type>=55&&type<=68;
    }
    public static int powerOrbChannel(int type){return type>=55&&type<=58?type-55:-1;}
    public static int energyGain(int type,int channel){
        if(channel<0||channel>3)return 0;
        if(type==6&&channel==0||type==3&&channel==1||type==1&&channel==2||type==5&&channel==3)return 5;
        if(type==4&&(channel==0||channel==2)||type==2&&(channel==1||channel==3))return 3;
        return 0;
    }
    public static int healing(int type){return type==40?20:type==44?5:type==45?10:type==46?2:0;}
    public static int freezeTicks(int type){return type==20?500:0;}
    public static int protectionTicks(int type){return type==40?500:0;}
    public static boolean chest(int type){return type==7||type==8||type==59||type==60||type==67||type==68;}
    public static int score(OriginalLevel level){long total=0;for(OriginalLevel.Item item:level.items)if(item.taken)total+=score(item.type);return (int)Math.min(Integer.MAX_VALUE,total);} // W-06: saturate, stray scores can exceed int
}
