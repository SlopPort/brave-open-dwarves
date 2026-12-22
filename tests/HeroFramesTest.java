import java.io.*;
import java.util.*;
import org.braveopendwarves.data.*;

/** U-12, U-13: cells of 0x40aff0 and 0x40cdc0. */
public final class HeroFramesTest {
    static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
    static void at(int[] f,int x,int y,String s){check(f[0]==x&&f[1]==y,s+" "+Arrays.toString(f));}
    public static void main(String[] args)throws Exception{
        HeroFrames f=new HeroFrames();
        f.step(true,false,false);at(f.source(true,0,1,0),0,0,"wizard idle right");at(f.source(true,0,-1,0),560,0,"wizard idle left");
        at(f.source(true,1,1,0),80,0,"rise right");at(f.source(true,1,-1,0),480,0,"rise left");at(f.source(true,5,-1,0),320,400,"hit left");
        at(f.source(false,0,1,1),0,0,"warrior idle right");at(f.source(false,0,-1,1),480,480,"warrior idle left");at(f.source(false,5,1,1),360,240,"warrior hit");
        Set<Integer> seen=new TreeSet<Integer>();for(int i=0;i<64;i++){f.step(true,true,false);seen.add(f.source(true,0,1,0)[0]);}
        check(seen.equals(new TreeSet<Integer>(Arrays.asList(0,80,160,240))),"walk uses four cells "+seen);
        f.step(false,false,true);at(f.source(false,0,1,1),0,360,"blow starts");at(f.source(false,0,-1,0),520,840,"whip to the left has its own origin");
        for(int i=0;i<15;i++)f.step(false,false,false);at(f.source(false,0,1,1),360,360,"blow ends on the last cell");
        for(int i=0;i<6;i++)f.step(false,false,false);at(f.source(false,0,1,1),0,0,"pose returns after 20 steps");
        int steps=1;while(f.die(true))steps++;check(steps==40&&f.dead(),"wizard dies in 39 steps "+steps);
        check(HeroFrames.drawLeft(100,true)==76&&HeroFrames.drawTop(654,true)==618&&HeroFrames.drawLeft(100,false)==56&&HeroFrames.drawTop(654,false)==578,"sprite offsets");
        check(HeroFrames.sheet(false,6,false,false).equals("Gnome2_MS.pcx")&&HeroFrames.sheet(true,9,true,false).equals("Gnome1Fire.pcx"),"sheets");
        if(args.length>0)try(GogArchive a=new GogArchive(new File(args[0]))){
            Random r=new Random(3);f=new HeroFrames();
            for(int i=0;i<200000;i++){
                boolean wizard=i<100000;int state=r.nextInt(6),spell=r.nextInt(12);
                if(state==4)f.die(wizard);else f.step(wizard,r.nextBoolean(),r.nextInt(30)==0);
                int[] c=f.source(wizard,state,r.nextBoolean()?1:-1,spell);int h=state==4?(wizard?74:120):wizard?480:960;
                check(c[0]>=0&&c[1]>=0&&c[0]+c[2]<=640&&c[1]+c[3]<=h,"cell inside the sheet "+state+Arrays.toString(c));
            }
            for(int k=0;k<4;k++)PcxImage.decode(a.read("Data/Creatures/"+HeroFrames.sheet(false,k,false,false)),true);
            for(boolean w:new boolean[]{true,false})for(int k=0;k<2;k++)PcxImage.decode(a.read("Data/Creatures/"+HeroFrames.sheet(w,0,k==0,k==1)),true);
        }
        System.out.println("Hero frame tests passed");
    }
}
