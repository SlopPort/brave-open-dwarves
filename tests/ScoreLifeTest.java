import java.io.*;
import java.nio.file.Files;
import org.braveopendwarves.data.*;
public final class ScoreLifeTest {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception{
        CombatWorld world=new CombatWorld(CombatTest.map());RetryState r=RetryState.capture(world,true,3);
        check(!r.awardScoreLife(49999)&&r.lives==3,"no award below first native threshold");
        check(r.awardScoreLife(50000)&&r.lives==4&&r.nextLifeScore==100000,"first life exactly at50000");
        check(!r.awardScoreLife(99999),"no second award below100000");
        check(r.awardScoreLife(100000)&&r.lives==5&&r.nextLifeScore==200000,"second life at100000 then100000 increments");
        r=RetryState.capture(world,true,3);for(int expected=4;expected<=7;expected++)check(r.awardScoreLife(350000)&&r.lives==expected,"one award per update after large score jump");
        check(r.nextLifeScore==400000&&!r.awardScoreLife(350000),"catchup stops above score");
        byte[] invalid=r.bytes();java.nio.ByteBuffer.wrap(invalid).putInt(invalid.length-9,123456);boolean bad=false;try{RetryState.read(invalid);}catch(IOException expected){bad=true;}check(bad,"invalid reward threshold rejected");
        File file=File.createTempFile("score-life", ".bod");
        try(GogArchive archive=new GogArchive(new File(args[0]))){
            GameSession s=new GameSession(archive,file,SessionTest.HOST);s.load(0);s.combat.immunity=2;s.bankedScore=50000;s.step();
            check(s.retryState.lives==4&&s.retryState.nextLifeScore==100000,"session applies score life after update");
            s.save();s.restore();check(s.retryState.lives==4&&s.retryState.nextLifeScore==100000,"v27 retains consumed reward threshold");
            s.paused=false;s.step();check(s.retryState.lives==4,"restore does not award same threshold twice");
            s.bankedScore=350000;for(int expected=5;expected<=7;expected++){s.step();check(s.retryState.lives==expected,"session catches up one life per step");}
            s.advance();check(s.retryState.nextLifeScore==400000,"map transition carries current threshold");
            s.combat.health=0;s.step();check(s.retry()&&s.retryState.lives==6&&s.retryState.nextLifeScore==400000,"new map entry copy retains carried reward threshold");
            s.save();byte[] modern=Files.readAllBytes(file.toPath());
            byte[] v26=java.util.Arrays.copyOf(modern,modern.length-9);v26[7]=26;java.nio.ByteBuffer.wrap(v26).putInt(v26.length-37,33);Files.write(file.toPath(),v26);
            GameSession legacy=new GameSession(archive,file,SessionTest.HOST);legacy.restore();check(legacy.retryState.nextLifeScore==400000,"v26 migration does not retroactively award old score");
            s.load(0);s.combat.immunity=2;s.bankedScore=50000;s.step();s.combat.health=0;s.step();check(s.retry()&&s.retryState.nextLifeScore==50000,"death restores older map-entry threshold");
            s.step();check(s.retryState.lives==3&&s.retryState.nextLifeScore==100000,"retained score re-crosses restored checkpoint threshold as original");
            s.load(0);s.retryState.lives=0;s.bankedScore=50000;s.combat.health=0;s.step();
            check(s.retryState.lives==1&&s.retryState.terminalDeath&&!s.retry(),"fatal zero-spare attempt remains terminal despite same-step score award");
            s.restore();check(s.combat.health==0&&s.retryState.terminalDeath&&!s.retry(),"terminal flag survives disk checkpoint");
            GameSession failedSave=new GameSession(archive,new File(file,"unwritable.bod"),SessionTest.HOST);failedSave.load(0);failedSave.retryState.lives=0;failedSave.bankedScore=350000;failedSave.combat.health=0;failedSave.step();
            check(failedSave.error!=null&&failedSave.retryState.lives==1&&failedSave.retryState.terminalDeath,"failed death save reports error after one reward");
            failedSave.step();check(failedSave.retryState.lives==1&&failedSave.retryState.terminalDeath&&!failedSave.retry(),"failed autosave cannot repeat reward or erase terminal death");
            System.out.println("PASS score lives: exact thresholds, one award per tick, entry-copy reset, map carry, v27 persistence, v26 fallback, terminal death flag");
        }finally{file.delete();new File(file.getPath()+".tmp").delete();new File(file.getPath()+".bak").delete();}
    }
}
