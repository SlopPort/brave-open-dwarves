import java.io.*;
import java.nio.file.Files;
import org.braveopendwarves.data.*;
public final class RetryTest {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception{
        File file=File.createTempFile("retry-state", ".bod");
        try(GogArchive archive=new GogArchive(new File(args[0]))){
            GameSession s=new GameSession(archive,file,SessionTest.HOST);s.load(0);
            check(s.retryState.lives==3&&!s.retry(),"native three spare lives and no retry while alive");
            s.combat.energy[0]=73;s.combat.abilityLevels[0]=2;s.combat.selectedSpell=4;s.retryState.lives=5;s.bankedScore=1000;
            s.advance();check(s.selected==1&&s.retryState.lives==5,"map transition carries lives");
            s.combat.energy[0]=9;s.combat.abilityLevels[0]=3;s.combat.selectedSpell=0;s.combat.defeatScore=200;s.combat.health=0;s.step();
            check(s.error==null,"death is durably saved");
            GameSession resumed=new GameSession(archive,file,SessionTest.HOST);resumed.restore();
            check(resumed.combat.health==0&&resumed.retryState.lives==5,"reopen retains death screen and spare lives");
            check(resumed.retry()&&resumed.combat.health==20&&resumed.retryState.lives==4,"retry consumes one spare life");
            check(resumed.combat.energy[0]==73&&resumed.combat.abilityLevels[0]==2&&resumed.combat.selectedSpell==4,"retry restores map-entry inventory rather than depleted or newly collected state");
            check(resumed.totalScore()==1200&&resumed.combat.defeatScore==0,"retry retains earned score without double counting");
            check(resumed.keys==0&&resumed.treasure==0&&resumed.combat.bolts.isEmpty(),"retry resets transient world state");
            s=new GameSession(archive,file,SessionTest.HOST);s.restore();check(s.retryState.lives==4,"consumed life survives reopen");
            byte[] modern=Files.readAllBytes(file.toPath());
            byte[] v25=java.util.Arrays.copyOf(modern,modern.length-46);v25[7]=25;Files.write(file.toPath(),v25);
            GameSession legacy=new GameSession(archive,file,SessionTest.HOST);legacy.restore();
            check(legacy.retryState.lives==3,"legacy save starts documented three-life fallback");
            Files.write(file.toPath(),modern);
            for(int expected=3;expected>=0;expected--){s.paused=false;s.combat.health=0;s.step();check(s.retry()&&s.retryState.lives==expected,"successive retry counter "+expected);}
            check(s.combat.health==20,"zero spares still permits the current attempt");
            s.combat.health=0;s.step();GameSession ended=new GameSession(archive,file,SessionTest.HOST);ended.restore();
            CombatWorld unchanged=ended.combat;
            check(ended.combat.health==0&&ended.retryState.lives==0&&!ended.retry()&&ended.combat==unchanged,"terminal death persists and cannot retry");
            // A life collected in the current map changes the current count, not the older entry copy.
            s.load(0);int map=-1,item=-1;
            for(int m=0;m<s.levels.size()&&map<0;m++){OriginalLevel l=new OriginalLevel(archive.read(s.levels.get(m)));for(int n=0;n<l.items.length;n++)if(l.items[n].type==51){map=m;item=n;break;}}
            check(map>=0,"original campaign contains extra-life pickup");s.load(map);
            OriginalLevel.Item pickup=s.level.items[item];for(OriginalLevel.Item other:s.level.items)other.taken=other!=pickup;
            s.heroX=pickup.x;s.heroFeet=pickup.y+24;s.vy=0;s.combat.immunity=2;s.step();
            check(pickup.taken&&s.retryState.lives==4,"original item51 increases current spare lives");
            s.combat.health=0;s.step();check(s.retry()&&s.retryState.lives==2,"death decrements the original entry copy as EXE4156f4");
            RetryState zero=RetryState.capture(s.combat,true,0);zero.lives=1;zero.restoreInventory(s.combat);check(zero.lives==-1&&!zero.canRetry(),"entry-copy underflow follows original decrement after a current-only life");
            byte[] bytes=s.retryState.bytes();check(bytes.length==42,"retry payload layout");bytes[13]=127;boolean bad=false;try{RetryState.read(bytes);}catch(IOException expected){bad=true;}check(bad,"corrupt checkpoint energy rejected");
            System.out.println("PASS retry: native lives, map-entry inventory, score, life pickup, persisted death/game-over, v26 roundtrip and v25 fallback");
        }finally{file.delete();new File(file.getPath()+".tmp").delete();new File(file.getPath()+".bak").delete();}
    }
}
