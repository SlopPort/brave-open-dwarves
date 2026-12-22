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
            Set<String> files=new TreeSet<String>();for(Sound x:Sound.values()){check(x.limit(t)==1||x.limit(t)==5,"copies of "+x);String n=x.fileIn(a,t);files.add(n);int ms=Sound.length(a.read(n));check(ms>10&&ms<20000,n+" "+ms);}
            check(Sound.WALK.fileIn(a,t).endsWith("walk_r.ogg")&&Sound.WALK_LEFT.fileIn(a,t).endsWith("walk_l.ogg")&&Sound.BOTTLE.fileIn(a,t).endsWith("bottle.ogg"),"names from sound.ini");
            for(int hero=0;hero<2;hero++){
                final List<Sound> heard=new ArrayList<Sound>();File f=File.createTempFile("treasures",".bod");f.deleteOnExit();
                GameSession s=new GameSession(a,f,new GameSession.Host(){public void prepareLevel(OriginalLevel l){}public void sound(Sound x){heard.add(x);}});
                s.startCampaign(hero==0);s.combat.foes.clear();for(OriginalLevel.Item i:s.level.items)i.taken=true;settle(s);
                float home=s.heroX;s.facing=1;s.right=true;heard.clear();for(int i=0;i<96;i++){s.step();s.heroX=home;}
                int turns=0;for(int i=1;i<heard.size();i++)if(heard.get(i)!=heard.get(i-1))turns++;
                check(turns>=2&&turns<=4&&new HashSet<Sound>(heard).equals(new HashSet<Sound>(Arrays.asList(Sound.WALK,Sound.WALK_LEFT))),"right and left foot take turns "+heard);
                s.right=false;heard.clear();s.step();check(heard.isEmpty(),"standing is silent");s.combat.health=0;s.step();s.step();check(heard.contains(Sound.HEART),"death sounds "+heard);
                int[][] want={{1,-1},{8,Sound.CHEST.ordinal()},{45,Sound.BOTTLE.ordinal()},{51,Sound.HEART.ordinal()},{56,Sound.ORB.ordinal()},{25,Sound.COINS.ordinal()},{40,Sound.TELEPORT.ordinal()},{34,-2}};
                for(int[] w:want){s=new GameSession(a,f,new GameSession.Host(){public void prepareLevel(OriginalLevel l){}public void sound(Sound x){heard.add(x);}});OriginalLevel.Item item=null;s.startCampaign(hero==0);
                    for(int n=0;n<s.levels.size()&&item==null;n++){s.load(n);for(OriginalLevel.Item i:s.level.items)if(i.type==w[0]){item=i;break;}}if(item==null)continue;
                    for(OriginalLevel.Item i:s.level.items)i.taken=i!=item;s.combat.foes.clear();s.lifts.lifts.clear();s.heroX=item.x+16;s.heroFeet=item.y+30;heard.clear();s.step();
                    boolean gem=heard.contains(Sound.GEM)||heard.contains(Sound.GEM_PURPLE)||heard.contains(Sound.GEM_GREEN);
                    check(item.taken&&(w[1]==-1?gem:w[1]==-2?!heard.contains(Sound.COINS):heard.contains(Sound.values()[w[1]])),"item "+w[0]+" sounds "+heard);}
            }
            int bosses=0;
            for(int map=20;map<=100;map+=20){GameSession s=fresh(a,true);s.load(s.levels.indexOf(String.format(Locale.ROOT,"Data/Levels/Level%04d.dat",map)));check(s.error==null&&s.combat.bossHealth()>0,"boss on map "+map);bosses++;
                for(CombatWorld.Foe f:s.combat.foes)if(f.type>=8)f.hp=0;s.door.progress=-1;for(int i=0;i<3;i++)s.step();check(s.door.progress>=0,"its death opens the door "+map);}
            {GameSession s=fresh(a,true);s.startCampaign(true);check(s.chapterPicture==1,"the first chapter opens with its picture");
                for(int from=1;from<100;from++){s.load(s.levels.indexOf(String.format("Data/Levels/Level%04d.dat",from)));check(s.chapterPicture==0,"a chosen map shows no picture");s.advance();check(s.chapterPicture==(from%20==0?from/20+1:0),"chapter picture after map "+from+": "+s.chapterPicture);}
                s.startCampaign(true);s.chapterPicture=0;s.load(s.levels.indexOf("Data/Levels/Level0001.dat"));check(s.hintTicks==0,"no hint before an orb");
                OriginalLevel.Item orb=null;for(OriginalLevel.Item i:s.level.items)if(ItemRules.powerOrbChannel(i.type)>=0){orb=i;break;}
                check(orb!=null,"map 1 has an orb");s.combat.foes.clear();s.heroX=orb.x+16;s.heroFeet=orb.y+30;s.step();check(orb.taken&&s.hintTicks>=690,"the first orb shows the hint: "+s.hintTicks);for(int i=0;i<710;i++)s.step();check(s.hintTicks==0,"the hint goes away");}
            {GameSession s=fresh(a,true);s.load(s.levels.indexOf("Data/Levels/Level0050.dat"));s.advance();check(!s.completed&&s.combat.levelNumber==51,"map 51 follows 50");s.load(s.levels.indexOf("Data/Levels/Level0100.dat"));s.advance();check(s.completed,"map 100 is the last");}
            // X-27: both heroes, every weapon of the first rank, from full health of the boss to the open exit
            StringBuilder fights=new StringBuilder();
            for(int map=20;map<=100;map+=20)for(int hero=0;hero<2;hero++)for(int element=0;element<4;element++){
                CombatWorld.seed(map+hero);GameSession s=fresh(a,hero==0);s.load(s.levels.indexOf(String.format(Locale.ROOT,"Data/Levels/Level%04d.dat",map)));CombatWorld w=s.combat;CombatWorld.Foe boss=null;
                for(CombatWorld.Foe f:w.foes)if(f.type>=8){check(boss==null,"one boss on map "+map);boss=f;}
                check(boss.hp==boss.maxHealth()&&s.door.progress<0,"full health and a closed exit");Arrays.fill(w.abilityLevels,3);w.selectedSpell=element;w.immunity=100000;int n=0,blows=0;
                for(;boss.hp>0&&n<60000;n++){Arrays.fill(w.energy,100);int side=n/400%2==0?-1:1;float x=boss.center()-16+side*50,y=boss.y+boss.height()-50;if(w.attack(x,y,-side,hero==0))blows++;w.update(OriginalClock.seconds(1),x,y,false);}
                boolean mute=boss.hp==boss.maxHealth();fights.append(' ').append(map).append(hero==0?"w":"f").append(element).append('=').append(boss.hp<=0?n/75+"s":mute?"immune":"alive "+boss.hp);
                if(element==1&&map!=80||element==0&&map==80)check(boss.hp<=0&&blows>1,"boss "+map+" falls "+boss.hp);
                if(boss.hp<=0){int score=w.defeatScore;check(score>=VitalStats.reward(boss.type),"reward");s.step();check(s.door.progress>=0,"exit opens on map "+map);check(w.defeatScore==score,"one reward only");}
            }
            System.out.println("Bosses:"+fights);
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
