package org.braveopendwarves;
import java.io.*;
import org.braveopendwarves.data.*;

/** R-11: runs the rule checks of the phone on the PC. */
public final class GameRulesTest {
    /** Stands in for the game view. */
    static final class Game {
        final GameSession session;
        Game(GameSession s){session=s;}
        void load(int index){session.load(index);}
        void update(float dt){for(int i=Math.max(1,Math.round(dt/GameSession.STEP));i>0;i--)session.step();}
    }
    public static void main(String[] a)throws Exception{
        File folder=java.nio.file.Files.createTempDirectory(new File("build").toPath(),"rules").toFile(),save=new File(folder,"run.bod");
        try(GogArchive archive=new GogArchive(new File(a[0]))){
            GameSession session=new GameSession(archive,save,new GameSession.Host(){public void prepareLevel(OriginalLevel next){}public void sound(Sound sound){}});
            session.load(0);
            GameRuleChecks rules=new GameRuleChecks(){void renderFrame(String name){}File fixtures(){return folder;}};rules.game=new Game(session);
            try{rules.run();}catch(Throwable t){String r=rules.report.toString();System.err.println("After: "+r.substring(Math.max(0,r.length()-400)));throw t;}
            System.out.println("Game rule checks shared with the phone: "+(rules.report.toString().split("PASS ").length-1)+" passed");
        }finally{File[] left=folder.listFiles();if(left!=null)for(File f:left)f.delete();folder.delete();}
    }
}
