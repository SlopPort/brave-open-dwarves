package org.braveopendwarves.data;
import java.util.*;

/** Lift geometry and rail tests recovered from Gnomes.exe 414990/414b40.
 * The first wait is random as at 414a17; later waits at rail ends stay two seconds. */
public final class LiftWorld {
    public final ArrayList<Lift> lifts=new ArrayList<Lift>();
    private final OriginalLevel level;
    Sound.Sink sounds=Sound.SILENT;
    private int firstColumn,firstRow,endColumn,endRow;
    /** Visible part of the map in pixels; lifts outside it are silent (0x4174f0, 0x413be0). */
    public void view(float x,float y,float width,float height){firstColumn=Math.floorDiv((int)x,64);firstRow=Math.floorDiv((int)y,64);endColumn=Math.floorDiv((int)(x+width),64);endRow=Math.floorDiv((int)(y+height),64);}
    private void sound(Lift l,Sound sound){int c=Math.floorDiv((int)l.x,64),r=Math.floorDiv((int)l.y,64);if(c>=firstColumn&&c<endColumn&&r>=firstRow&&r<endRow&&(l.type==1||level.theme!=4))sounds.sound(sound);}
    /** 0x414b40: vertical lifts of theme 4 leave a trail while they move on screen. */
    void smoke(Particles particles){if(level.theme==4)for(Lift l:lifts){int c=Math.floorDiv((int)l.x,64),r=Math.floorDiv((int)l.y,64);if(l.type==2&&l.wait<=0&&c>=firstColumn&&c<endColumn&&r>=firstRow&&r<endRow)particles.lift(l.x,l.y);}}
    public static final class Lift {
        public final int type,column,row;
        public float shownX=Float.NaN,shownY,x,y,previousX,previousY,wait=(2000+CombatWorld.randomBelow(8000))/1000f,clock;
        public int direction=1,phase,heroWidth=GameSession.HERO_WIDTH,heroHeight=GameSession.HERO_HEIGHT;
        Lift(OriginalLevel.Marker m){type=m.type;column=m.x;row=m.y;x=column*64+32;y=type==1?(row+1)*64-1:(row+3)*64;previousX=x;previousY=y;}
        public float floor(){return y+(type==1?32:0);}
        public int halfWidth(){return type==1?48:32;}
        /** 0x415f75: either point at centre +/- width/4 inside the cabin. */
        public boolean overlaps(float center){int reach=heroWidth/4;float a=center-reach,b=center+reach;return (a>=x-halfWidth()&&a<x+halfWidth())||(b>=x-halfWidth()&&b<x+halfWidth());}
        /** 0x415fdc: feet within 4 px of the deck. */
        public boolean supports(float center,float feet){return overlaps(center)&&Math.abs(floor()-feet)<4;}
        /** 0x416060: a vertical cabin ahead of the hero blocks sideways movement. */
        public boolean blocksSide(float center,float feet,int facing){return blocksSide(center,feet,facing,heroWidth,heroHeight);}
        public boolean blocksSide(float center,float feet,int facing,int width,int height){float d=(facing>0?x-center:center-x);return type==2&&y>=feet-height&&y<feet-5&&d>=0&&d<width/2+32;}
        /** 0x415fb2: a vertical cabin stops a rising head. */
        public boolean blocksRise(float center,float feet){float d=feet-floor();return type==2&&overlaps(center)&&d>=10&&d<80;}
    }
    public LiftWorld(OriginalLevel map){level=map;for(OriginalLevel.Marker m:map.markers)if((m.type==1||m.type==2)&&lifts.size()<20)lifts.add(new Lift(m));} // W-14/W-15: 0x414990 keeps at most 20 lifts (no map has more)
    public void update(float dt){update(dt,Float.NaN,Float.NaN);}
    /** 0x417aa0: a descending cabin turns back while the hero (centre, feet) is under it, feet 0..69 px below its deck. */
    public void update(float dt,float heroX,float heroFeet){
        if(Float.isNaN(dt)||Float.isInfinite(dt)||dt<0||dt>1)throw new IllegalArgumentException("Invalid lift interval");
        for(Lift l:lifts){
            l.previousX=l.x;l.previousY=l.y;l.clock+=dt;
            while(l.clock>=.01f){l.clock-=.01f;if(l.wait>0){l.wait=Math.max(0,l.wait-.01f);if(l.wait==0)sound(l,Sound.LIFT);continue;}
                int step=l.direction==0?-1:1;boolean allowed;
                if(l.type==1){
                    int c=(int)((l.x+step+(l.direction==0?46:35)*step)/64),r=(int)(l.y/64);
                    int[] cell=level.cell(c,r);allowed=cell!=null&&(cell[5]&0x4000)!=0;
                    if(allowed)l.x+=step;
                }else{
                    int[] cell=level.cell((int)(l.x/64),(int)((l.y+step+(l.direction==0?-128:1))/64));
                    float below=heroFeet-l.y;
                    allowed=cell!=null&&cell[0]==0&&(cell[5]&0x20)==0&&!(step>0&&below>=0&&below<70&&l.overlaps(heroX));
                    if(allowed){l.y+=step;l.phase=(l.phase+(step<0?1:3))&3;}
                }
                if(!allowed){l.direction^=1;l.wait=2;if(l.type==2)sound(l,Sound.LIFT_REVERSE);}
            }
        }
    }
}
