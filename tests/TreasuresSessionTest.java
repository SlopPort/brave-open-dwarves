import java.io.*;
import java.util.*;
import org.braveopendwarves.data.*;

/** X-13: the rules of Back for Treasures, checked against numbers read from its program, and random play on every map. */
public final class TreasuresSessionTest {
    static int checks;
    static void check(boolean b,String s){checks++;if(!b)throw new AssertionError(s);}
    static final class Silent implements GameSession.Host{public void prepareLevel(OriginalLevel l){}public void sound(Sound s){}}
    static GameSession fresh(GogArchive a,boolean wizard)throws Exception{File f=File.createTempFile("treasures",".bod");f.delete();f.deleteOnExit();GameSession s=new GameSession(a,f,new Silent());s.startCampaign(wizard);s.combat.foes.clear();return s;}
    static void settle(GameSession s){for(int i=0;i<200;i++)s.step();check(s.ground,"the hero stands");}
    public static void main(String[] args)throws Exception{
        GameKind t=GameKind.TREASURES,one=GameKind.ONE;
        check(one.dataFile().equals("Gnomes.dat")&&one.prefix.isEmpty(),"files of the first game keep their names");
        check(t.bossMap(20)&&!t.bossMap(10)&&one.bossMap(10)&&t.chapterStart(21)&&!t.chapterStart(11),"chapters of twenty maps");
        check(t.score(39)==10&&one.score(39)==1&&t.score(143)==0&&t.score(1)==one.score(1),"scores");
        check(CombatWorld.lifeTicks(1)==one.airSpeed(true,false)*8+1,"first game constants");
        File file=new File(args[0]);if(!file.isFile()){System.out.println("Back for Treasures data not present, session not tested");return;}
        try(GogArchive a=new GogArchive(file)){
            check(GameKind.of(a)==t,"the archive is recognised");
            for(int kind=1;kind<=29;kind++){String n=GameKind.shotScript(kind);if(n==null)continue;SpriteScript s=new SpriteScript(a.read(n));int[] size=t.shotSize(kind);check(size[0]==s.width&&size[1]==s.height,"size of shot "+kind);}
            for(int type=1;type<=12;type++)check(a.contains(GameKind.actorFolder(type)+"creature.ini"),"pictures of actor "+type);
            for(int hero=0;hero<2;hero++){
                GameSession s=fresh(a,hero==0);settle(s);check(s.game==t&&s.heroWidth()==40,"narrow hero");
                float feet=s.heroFeet,x=s.heroX;s.facing=1;s.right=true;s.step();check(s.heroX==x+3||s.heroX==x,"walks three pixels");s.right=false;
                s.jump=s.jumpHeld=true;s.step();s.jump=false;s.step();check(s.heroFeet==feet-5,"rises five pixels a step: "+(feet-s.heroFeet));
                for(int i=0;i<200;i++)s.step();s.jumpHeld=false;settle(s);
                s.fire=true;s.step();s.fire=false;check(s.combat.attacks==1&&s.frames.attacking(),"attack begins");
                float at=s.heroX;s.right=true;s.facing=1;for(int i=0;i<10;i++)s.step();check(s.heroX==at,"an attack holds the hero in place");for(int i=0;i<30;i++)s.step();check(s.heroX!=at,"and lets go");
            }
            {GameSession s=fresh(a,true);settle(s);s.combat.health=5;OriginalLevel.Item life=null;for(int n=0;n<s.levels.size()&&life==null;n++){s.load(n);for(OriginalLevel.Item i:s.level.items)if(i.type==51){life=i;break;}}
                check(life!=null,"a life item exists");s.combat.foes.clear();s.combat.health=5;int lives=s.retryState.lives;s.heroX=life.x+16;s.heroFeet=life.y+30;s.step();check(life.taken&&s.retryState.lives==lives+1&&s.combat.health==s.maxHealth(),"a life heals too");}
            int bosses=0;
            for(int map=20;map<=100;map+=20){GameSession s=fresh(a,true);s.load(s.levels.indexOf(String.format(Locale.ROOT,"Data/Levels/Level%04d.dat",map)));check(s.error==null&&s.combat.bossHealth()>0,"boss on map "+map);bosses++;
                for(CombatWorld.Foe f:s.combat.foes)if(f.type>=8)f.hp=0;s.door.progress=-1;for(int i=0;i<3;i++)s.step();check(s.door.progress>=0,"its death opens the door "+map);}
            {GameSession s=fresh(a,true);s.load(s.levels.indexOf("Data/Levels/Level0050.dat"));s.advance();check(!s.completed&&s.combat.levelNumber==51,"map 51 follows 50");s.load(s.levels.indexOf("Data/Levels/Level0100.dat"));s.advance();check(s.completed,"map 100 is the last");}
            File save=File.createTempFile("treasures",".bod");save.deleteOnExit();
            GameSession s=new GameSession(a,save,new Silent());Random r=new Random(7);int steps=0,shots=0,deaths=0;
            for(int map=0;map<s.levels.size();map++){
                s.wizard=map%2==0;s.load(map);check(s.error==null,"loads "+s.levels.get(map)+" "+s.error);s.combat.health=s.maxHealth();
                for(int c=0;c<4;c++){s.combat.abilityLevels[c]=3;s.combat.energy[c]=100;}
                for(int i=0;i<1500;i++){
                    if(i%25==0){int way=r.nextInt(4);s.left=way==0;s.right=way>1;s.up=r.nextInt(3)==0;s.down=r.nextInt(5)==0;s.jump=s.jumpHeld=r.nextInt(2)==0;s.fire=r.nextInt(2)==0;s.combat.selectSpell(r.nextInt(12));}
                    s.step();steps++;shots=Math.max(shots,s.combat.bolts.size());check(!Float.isNaN(s.heroX)&&!Float.isNaN(s.heroFeet),"position stays a number");
                    if(s.combat.health<=0){deaths++;s.combat.health=s.maxHealth();}
                    if(i%500==499){s.save();check(s.error==null,"saves "+s.error);GameSession again=new GameSession(a,save,new Silent());again.restore();check(again.heroX==s.heroX&&again.combat.levelNumber==s.combat.levelNumber,"the save comes back");}
                }
            }
            System.out.println("Back for Treasures session: "+checks+" checks, "+s.levels.size()+" maps, "+steps+" random steps, "+bosses+" bosses, most shots "+shots+", hero deaths "+deaths);
        }
    }
}
