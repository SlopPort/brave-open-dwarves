import java.io.*;
import org.braveopendwarves.data.*;

/** V-02: a hero walking at a constant speed must move evenly on a 60 Hz screen, and drawing must not change the rules. */
public final class SmoothTest {
    static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
    public static void main(String[] a)throws Exception{
        File file=File.createTempFile("smooth",".bod",new File("build"));
        try(GogArchive archive=new GogArchive(new File(a[0]))){
            GameSession s=new GameSession(archive,file,SessionTest.HOST);s.readOnly=true;s.load(0);s.combat.foes.clear();
            for(int i=0;i<60;i++)s.tick(1/60f);
            s.right=true;for(int i=0;i<10;i++)s.tick(1/60f);
            float raw=s.heroX,drawn=s.heroX+s.shiftX(),rawLow=99,rawHigh=0,low=99,high=0;
            for(int i=0;i<30;i++){s.tick(1/60f);float r=s.heroX,d=s.heroX+s.shiftX();rawLow=Math.min(rawLow,r-raw);rawHigh=Math.max(rawHigh,r-raw);low=Math.min(low,d-drawn);high=Math.max(high,d-drawn);raw=r;drawn=d;}
            System.out.printf(java.util.Locale.ROOT,"Hero per 60 Hz frame: steps %.2f..%.2f px, drawn %.2f..%.2f px%n",rawLow,rawHigh,low,high);
            check(rawHigh-rawLow>1&&high-low<.05f,"drawn movement is even");
            s.right=false;s.paused=true;for(int i=0;i<3;i++)s.tick(1/60f);float still=s.heroX+s.shiftX();for(int i=0;i<20;i++){s.tick(1/60f);check(s.heroX+s.shiftX()==still,"a paused hero does not tremble");}
            check(s.between(100,500)==0&&s.between(Float.NaN,5)==0,"jumps are not smoothed");
        }finally{file.delete();}
        System.out.println("Smooth drawing tests passed");
    }
}
