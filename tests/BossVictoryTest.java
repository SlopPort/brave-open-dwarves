import java.io.File;
import org.braveopendwarves.data.*;

/** Combat integration, not a navigation/survival bot: scripted hero follows the target. */
public final class BossVictoryTest {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception{
        File save=File.createTempFile("boss-victory", ".bod");
        try(GogArchive archive=new GogArchive(new File(args[0]))){
            int[] maps={10,20,30,40,50}, types={9,10,8,11,12};
            for(int i=0;i<maps.length;i++){
                CombatWorld.seed(1900+maps[i]);
                GameSession session=new GameSession(archive,save,SessionTest.HOST);
                session.load(maps[i]-1);
                check(session.error==null,"load original boss map "+maps[i]);
                CombatWorld world=session.combat;
                CombatWorld.Foe target=null;
                for(CombatWorld.Foe foe:world.foes)if(foe.type==types[i]){check(target==null,"one boss per original map");target=foe;}
                check(target!=null&&target.hp==target.maxHealth(),"boss starts at full native health");
                check(session.door.progress<0,"exit initially closed");
                world.selectedSpell=1;
                // Isolate attack/AI/death integration: immunity is a fixture, hero positioning is scripted.
                world.immunity=1000;
                int steps=0,attacks=0;
                while(target.hp>0&&steps<30000){
                    float heroX=target.center()-16;
                    float heroY=target.y+target.height()-50;
                    if(world.attack(heroX,heroY,1,false))attacks++;
                    world.update(OriginalClock.seconds(1),heroX,heroY,false);
                    steps++;
                }
                check(target.hp<=0,"full-health boss defeated through attack pipeline on map "+maps[i]);
                check(attacks>1&&world.kills>=1,"multiple accepted attacks and recorded defeat");
                check(world.defeatScore>=VitalStats.reward(types[i]),"native boss reward credited");
                int score=world.defeatScore;
                // Resume the original session at its untouched spawn to exercise its exit rule.
                session.step();
                check(session.door.progress>=0,"victory unlocks original map exit "+maps[i]);
                check(world.defeatScore==score,"dead boss does not award a duplicate reward");
                System.out.println("PASS scripted full-health boss map="+maps[i]+" type="+types[i]+" steps="+steps+" attacks="+attacks+" hp="+target.hp+" score="+score+" exit="+session.door.progress);
            }
        }finally{save.delete();new File(save.getPath()+".tmp").delete();new File(save.getPath()+".bak").delete();}
    }
}
