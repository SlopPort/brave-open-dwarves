package org.braveopendwarves.data;
import java.util.Random;

/** U-10: the ending picture 0x427b90 on its 640x480 area: dwarves walking home, fireworks and the rolling text. */
public final class HappyEnd {
    public static final int GNOMES=30,TEXT_X=140,TEXT_TOP=20,TEXT_BOTTOM=250;
    public static final class Gnome{
        public int x,y,frame,picture;public boolean active;
        int last,interval;
    }
    public static final class Spark{
        public int type,frame,life;public float x,y;float vx,vy;
        /** Rows of Particles.pcx from 0x49ef60; {left, top} or null past the sheet. */
        public int[] source(){int left=(frame-1)*5;return type==0||left+5>100?null:new int[]{left,ROWS[type]};}
    }
    private static final int[] ROWS={0,11,27,32,5},KINDS={1,2,3,4};
    public final Gnome[] gnomes=new Gnome[GNOMES];
    public final Spark[] sparks=new Spark[Particles.SLOTS];
    private final Random random;
    private int spawned,scroll=-100;
    public int tick;
    public HappyEnd(long seed){random=new Random(seed);for(int i=0;i<GNOMES;i++)gnomes[i]=new Gnome();for(int i=0;i<sparks.length;i++)sparks[i]=new Spark();}

    public int textY(){return 100-scroll;}
    /** 0x428b40. */
    private void send(Gnome g){g.active=true;g.last=tick;g.x=-40;g.y=375-random.nextInt(10);g.interval=random.nextInt(5)+3;g.frame=0;g.picture=random.nextInt(10);}
    public void step(){
        if(tick%50==0&&spawned<GNOMES)send(gnomes[spawned++]);
        // The EXE sorts the slots by height, so a later start can take over a dwarf already on its way.
        for(boolean swapped=true;swapped;){swapped=false;for(int i=0;i+1<GNOMES;i++)if(gnomes[i+1].y<gnomes[i].y){Gnome g=gnomes[i];gnomes[i]=gnomes[i+1];gnomes[i+1]=g;swapped=true;}}
        for(Gnome g:gnomes){
            if(g.active&&tick-g.last>g.interval){g.x+=8;g.frame=g.frame+1&3;g.last=tick;}
            if(g.active&&g.x>560)send(g);
        }
        for(Spark p:sparks)if(p.type!=0){
            p.x+=p.vx;p.y+=p.vy;if(--p.life==0){p.type=0;continue;}
            p.vy+=.1f;if(tick%8==0)p.frame++;
        }
        if(tick%16==0){
            int x=random.nextInt(640),y=random.nextInt(120),type=KINDS[random.nextInt(4)],made=0;
            for(Spark p:sparks)if(p.type==0){p.type=type;p.x=x;p.y=y;p.vx=(random.nextInt(100)-50)/10f;p.vy=(random.nextInt(100)-50)/10f;p.life=150;p.frame=1+random.nextInt(2);if(++made==60)break;}
        }
        if(tick%12==0)scroll++;
        tick++;
    }
}
