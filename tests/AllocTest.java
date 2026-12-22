import java.io.*;
import java.lang.management.ManagementFactory;
import org.braveopendwarves.data.*;

/** R-08: bytes allocated by one simulation step on every map, measured on the PC. */
public final class AllocTest {
    public static void main(String[] args)throws Exception{
        com.sun.management.ThreadMXBean bean=(com.sun.management.ThreadMXBean)ManagementFactory.getThreadMXBean();long id=Thread.currentThread().getId();
        File file=File.createTempFile("alloc",".bod",new File("build"));double worst=0,sum=0;String where="";
        try(GogArchive archive=new GogArchive(new File(args[0]))){
            GameSession s=new GameSession(archive,file,SessionTest.HOST);s.readOnly=true;
            for(int map=0;map<s.levels.size();map++){
                s.load(map);for(int i=0;i<300;i++){s.combat.health=20;s.step();}
                long before=bean.getThreadAllocatedBytes(id);int n=0;for(;n<600&&!s.completed;n++){s.combat.health=20;s.step();}
                double each=(bean.getThreadAllocatedBytes(id)-before)/(double)n;sum+=each;if(each>worst){worst=each;where=s.levels.get(s.selected);}
            }
            System.out.printf(java.util.Locale.ROOT,"Allocation per step: mean %.0f B, worst %.0f B (%s)%n",sum/s.levels.size(),worst,where);
            if(worst>8192)throw new AssertionError("a step allocates too much");
        }finally{file.delete();}
    }
}
