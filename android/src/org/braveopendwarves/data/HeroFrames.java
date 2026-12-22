package org.braveopendwarves.data;

/** U-12, U-13: frames of both heroes, EXE 0x40aff0 (80x80 cells) and 0x40cdc0 (120x120 cells). Only for drawing; the rules never read it. */
public final class HeroFrames {
    private static final int[] WALK={0,1,2,3},CLIMB={0,1,2,1}; // 0x49e4b8, 0x49e4a8 and copies at 0x49e580, 0x49e570
    private static final int RESTED=0x309;
    /** +0x2c, +0x30 and +0x32 of the actor. */
    private int clock,index,attackClock=RESTED;
    /** 20 in 0x40d680; the later game holds a blow longer. */
    public int warriorPose=20;
    private boolean attacking,moving;
    /** +0x28 in state 4: 39 or 59 steps of dying. */
    private int dying=-1;

    public static int size(boolean wizard){return wizard?80:120;}
    /** 0x420930: left = centre - half the frame, top = feet - 5 - frame. */
    public static float drawLeft(float x,boolean wizard){return x+16-size(wizard)/2;}
    public static float drawTop(float y,boolean wizard){return y+49-5-size(wizard);}
    /** 0x420930: with protection left, the hero is drawn for two steps and missing for the next two. */
    public static boolean visible(float immunity,float time){return immunity<=0||((int)(time*OriginalClock.HZ)/2&1)==0;}

    /** True while the pose of the last spell or blow holds. */
    public boolean attacking(){return attacking;}
    /** Steps since that spell or blow began. */
    public int attackClock(){return attackClock;}
    /** One step of a living hero; started is true when a new spell or blow began in it. */
    public void step(boolean wizard,boolean moved,boolean started){
        dying=-1;clock++;attackClock++;moving=moved;
        if(started){attacking=true;attackClock=0;}
        else if(attacking&&attackClock>(wizard?15:warriorPose)){attacking=false;attackClock=RESTED;} // 0x40af10, 0x40d680
    }
    /** One step of death; true while the pictures of it last. */
    public boolean die(boolean wizard){attacking=false;if(dying<0)dying=wizard?39:59;else if(dying>0)dying--;return dying>0;}
    public boolean dead(){return dying==0;}

    /** Sheet in Data/Creatures. The second hero carries the weapon of the chosen element (0x422380); a shield has its own sheet. */
    public static String sheet(boolean wizard,int spell,boolean shield,boolean dead){
        if(dead)return wizard?"Gnome1Die.pcx":"Gnome2Die.pcx";
        if(shield)return wizard?"Gnome1Fire.pcx":"Gnome2Water.pcx";
        return wizard?"Gnome1.pcx":new String[]{"Gnome2_whip.pcx","Gnome2_axe.pcx","Gnome2_MS.pcx","Gnome2_HM.pcx"}[spell&3];
    }

    private int advance(boolean run,int[] order){
        if(run&&clock>7){clock=0;index=index+1&3;}
        return order[index];
    }
    /** {x, y, width, height} in the sheet for the actor state 0 ground, 1 rise, 2 ladder, 3 fall, 4 death, 5 hit. */
    public int[] source(boolean wizard,int state,int facing,int spell){
        boolean left=facing<0;
        if(state==4){int d=Math.max(0,dying);return new int[]{(3-d*4/(wizard?40:60))*74,0,74,wizard?74:120};}
        if(wizard){
            int base=left?320:0,column,row;
            if(state==5){column=0;row=5;}
            else if(state==2)return new int[]{80*advance(moving,CLIMB),160,80,80};
            else if(state==0&&moving){int f=advance(true,WALK);column=left?3-f:f;row=attacking?4:1;}
            else if(state==0){column=left?3:0;row=attacking?3:0;}
            else if(state==1){column=left?2:1;row=attacking?3:0;}
            else{column=attacking?2:(clock>>3)%2+2;if(left)column=3-column;row=attacking?3:0;}
            return new int[]{base+column*80,row*80,80,80};
        }
        int base=left?600:0,top=left?480:0,column,row; // the left half is laid out from the right edge
        if(state==5){column=3;row=2;}
        else if(state==2)return new int[]{120*advance(moving,CLIMB),240,120,120};
        else if(state==0&&moving){column=advance(true,WALK);row=1;}
        else if(attacking){
            // PORT: in the air the EXE starts one cell too far right when facing left, outside the sheet; the port keeps the ground cells.
            column=Math.min(3,attackClock*4/20);row=3;if(left&&(spell&3)==0)base=640;
        }
        else{column=state==0?0:state==1?1:(clock>>3)%2+2;row=0;}
        return new int[]{base+(left?-1-column:column)*120,top+row*120,120,120};
    }
}
