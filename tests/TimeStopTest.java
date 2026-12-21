import java.io.*;
import java.nio.file.Files;
import org.braveopendwarves.data.*;

public final class TimeStopTest {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception{
        check(ItemRules.freezeTicks(20)==500&&ItemRules.freezeTicks(19)==0&&ItemRules.score(20)==20,"native freeze pickup duration and score");
        for(int type:new int[]{2,3,4,5,6,8,9,10,11,12}){
            CombatWorld world=new CombatWorld(CombatTest.map());
            CombatWorld.Foe foe=new CombatWorld.Foe(type,200,0);
            foe.y=256-foe.height();world.foes.add(foe);foe.asleep=false;foe.attackCooldown=2;foe.teleportCooldown=3;
            world.foeFreezeTicks=500;world.immunity=10;
            float x=foe.x,y=foe.y;
            world.update(OriginalClock.seconds(1),0,0,false);
            check(foe.x==x&&foe.y==y&&foe.attackTime==0&&foe.animClock==0,"freeze pauses live actor update type="+type);
            if(type==9)check(foe.attackCooldown<2,"absolute worm deadline still ages while frozen");
            else check(foe.attackCooldown==2,"local attack clock freezes type="+type);
        }
        CombatWorld world=new CombatWorld(CombatTest.map());
        CombatWorld.Foe living=new CombatWorld.Foe(2,200,231),dead=new CombatWorld.Foe(2,320,231);
        world.foes.add(living);world.foes.add(dead);dead.hp=0;dead.respawnTime=OriginalClock.seconds(1);world.kills=1;world.immunity=10;world.foeFreezeTicks=2;
        CombatWorld.Bolt shot=new CombatWorld.Bolt(100,100,100,false,1);world.bolts.add(shot);
        world.update(OriginalClock.seconds(1),0,0,false);
        check(world.foeFreezeTicks==1&&living.x==200,"freeze remains active at last positive tick");
        check(dead.hp==dead.maxHealth()&&dead.hiddenTime==OriginalClock.seconds(100),"dead actor returns during freeze");
        check(shot.x>100,"projectiles continue during freeze");
        float hidden=dead.hiddenTime;
        world.foeFreezeTicks=2;world.update(OriginalClock.seconds(1),0,0,false);
        check(dead.hiddenTime==hidden,"returned living actor now freezes its inactive phase");
        world.foeFreezeTicks=1;world.update(OriginalClock.seconds(1),0,0,false);
        check(world.foeFreezeTicks==0&&living.x!=200,"zero tick resumes actor update");
        world.foeFreezeTicks=500;float frozenX=living.x;
        for(int tick=0;tick<499;tick++)world.update(OriginalClock.seconds(1),0,0,false);
        check(world.foeFreezeTicks==1&&living.x==frozenX,"full500 countdown has no early expiry or drift");
        world.update(OriginalClock.seconds(1),0,0,false);
        check(world.foeFreezeTicks==0&&living.x!=frozenX,"full500 countdown resumes exactly at zero");
        world.foeFreezeTicks=500;world.immunity=0;world.health=20;
        world.beginHeroStep(0,(living.center()-16)+16,(living.y+living.height()-1-living.contactHeight()/2-12)+49,false);
        check(world.health==15,"freeze does not disable enemy contact damage");
        File save=File.createTempFile("freeze-session", ".bod");
        try(GogArchive archive=new GogArchive(new File(args[0]))){
            GameSession session=new GameSession(archive,save,SessionTest.HOST);
            int mapIndex=-1,itemIndex=-1;
            for(int m=0;m<session.levels.size()&&mapIndex<0;m++){
                OriginalLevel level=new OriginalLevel(archive.read(session.levels.get(m)));
                for(int n=0;n<level.items.length;n++)if(level.items[n].type==20){mapIndex=m;itemIndex=n;break;}
            }
            check(mapIndex>=0,"original campaign contains freeze item");session.load(mapIndex);
            OriginalLevel.Item item=session.level.items[itemIndex];
            session.heroX=item.x;session.heroFeet=item.y+24;session.vy=0;session.combat.immunity=2;
            float[] positions=new float[session.combat.foes.size()*2];
            for(int n=0;n<session.combat.foes.size();n++){positions[n*2]=session.combat.foes.get(n).x;positions[n*2+1]=session.combat.foes.get(n).y;}
            session.step();check(item.taken&&session.combat.foeFreezeTicks==500,"real pickup freezes in collection step with full500 ticks");
            for(int n=0;n<session.combat.foes.size();n++)check(session.combat.foes.get(n).x==positions[n*2]&&session.combat.foes.get(n).y==positions[n*2+1],"no foe moves in collection step");
            session.step();check(session.combat.foeFreezeTicks==499,"next session step decrements freeze once");
            session.save();session.combat.foeFreezeTicks=0;session.restore();
            check(session.combat.foeFreezeTicks==499,"current disk checkpoint restores remaining freeze");
            byte[] modern=Files.readAllBytes(save.toPath());
            byte[] v25=java.util.Arrays.copyOf(modern,modern.length-46);v25[7]=25;Files.write(save.toPath(),v25);
            session.restore();check(session.combat.foeFreezeTicks==499,"v25 migration retains freeze without retry payload");
            byte[] legacy=java.util.Arrays.copyOf(modern,modern.length-50);legacy[7]=24;Files.write(save.toPath(),legacy);
            session.restore();check(session.combat.foeFreezeTicks==0,"v24 checkpoint defaults to no freeze");
            Files.write(save.toPath(),modern);RunState invalid=RunState.read(save);
            for(float bad:new float[]{Float.NaN,Float.POSITIVE_INFINITY,-1,501}){
                invalid.foeFreezeTicks=bad;boolean rejected=false;
                try{invalid.validate(session.levels.get(mapIndex),RunState.digest(archive.read(session.levels.get(mapIndex))),session.level,session.combat);}catch(IOException expected){rejected=true;}
                check(rejected,"invalid freeze clock rejected: "+bad);
            }
            Files.write(save.toPath(),java.util.Arrays.copyOf(modern,modern.length-1));
            boolean truncated=false;try{RunState.read(save);}catch(IOException expected){truncated=true;}
            check(truncated,"v25 requires complete trailing freeze clock");
            System.out.println("PASS freeze: original mapIndex="+mapIndex+" itemIndex="+itemIndex+", ten actor types, death/return, projectile/contact, expiry, v25 save and v24 migration");
        }finally{save.delete();new File(save.getPath()+".tmp").delete();new File(save.getPath()+".bak").delete();}
    }
}
