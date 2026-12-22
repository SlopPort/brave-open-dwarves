package org.braveopendwarves.data;

/** Scores from EXE 49f258; effects from dispatch 4162b0.
 * Healing uses original health units. */
public final class ItemRules {
    private ItemRules(){}
    private static final int[] SCORE={0,70,75,80,85,90,95,50,60,300,300,300,500,600,700,800,900,900,1000,15,20,0,0,0,0,0,0,30,1000,1100,1200,1300,1400,1500,200,200,5,10,15,1,10,150,150,150,10,10,10,150,25,10,10,50,400,450,500,50,50,50,50,700,70,0,0,0,0,0,0,500,600};
    /** Map loader 0x412c70 renames items before creating them: 69..74 and 84..89 are 1..6, 75..78 and 95..98 are 55..58, 27 creates nothing (0 here). */
    public static int loadedType(int type){
        if(type>=69&&type<=74)return type-68;if(type>=84&&type<=89)return type-83;
        if(type>=75&&type<=78)return type-20;if(type>=95&&type<=98)return type-40;
        return type==27?0:type;
    }
    private static final int[] ORB_ROWS={0,1,2,1}; // 0x49ee68
    /** 0x41fe60: orbs 55..58 change row every 8 counter units, keys 41..43 at random every frame; a row has 20 cells. */
    public static int sheetIndex(int type,long counter,int random){
        int row=type>=55&&type<=58?ORB_ROWS[(int)(counter/8&3)]:type>=41&&type<=43?Math.floorMod(random,3):0;
        return type-1+row*20;
    }
    /** 0x4161b0: x,y is the top left corner; the hero centre lies within width/2-4 of x+16 and the feet 0..height+5 below y+16. */
    public static boolean inReach(int x,int y,float heroX,float heroFeet,int heroWidth){return inReach(x,y,heroX,heroFeet,heroWidth,GameSession.HERO_HEIGHT);}
    public static boolean inReach(int x,int y,float heroX,float heroFeet,int heroWidth,int heroHeight){
        float dy=heroFeet-(y+16);return Math.abs(heroX-(x+16))<heroWidth/2-4&&dy>=0&&dy<heroHeight+6;
    }
    /** W-07: maps 15 (type 182) and 19 (type 162) hold types past every table; 0x4161b0 still picks them up, 0x4162b0 has no case for them
     * and 0x42eba0 reads the dwords 0x49f258+4*type, which lie in the data after the 69-entry table. */
    public static final int STRAY_162_SCORE=4128911, STRAY_182_SCORE=983183;
    /** W-06: type 79 (map 45) is not renamed by the loader and past the dispatch; 0x42eba0 reads 0x49f258+4*79 = 1347374669. */
    public static int score(int type){switch(type){case 79:return 1347374669;case 162:return STRAY_162_SCORE;case 182:return STRAY_182_SCORE;default:return type>0&&type<SCORE.length?SCORE[type]:0;}}
    /** W-02/W-05: 0x4162b0 stores types 9..11 as a byte at 0x4a89f8+0x1b and 52..54 at +0x1a; no game code reads either byte
     * (only the 51 byte map-entry copy moves them), so these pickups give score and vanish with no other effect. */
    public static int equipmentSlot(int type){return type>=9&&type<=11?0x1b:type>=52&&type<=54?0x1a:-1;}
    public static boolean supported(int type){
        return type>=9&&type<=11||type>=52&&type<=54||type==34||type==79||type==162||type==182||type>=1&&type<=8||type>=12&&type<=20||type>=21&&type<=33||type>=35&&type<=51||type>=55&&type<=68;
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
    public static int score(OriginalLevel level){long total=0;for(OriginalLevel.Item item:level.items)if(item.taken)total+=level.game.score(item.type);return (int)Math.min(Integer.MAX_VALUE,total);} // W-06: saturate, stray scores can exceed int
}
