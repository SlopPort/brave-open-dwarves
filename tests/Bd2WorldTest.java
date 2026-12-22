import java.io.*;
import java.util.*;
import org.braveopendwarves.data.*;

/** T-20..T-24: walking, jumping, stairs, lifts and gates of Brave Dwarves 2 in the player's own lands. */
public final class Bd2WorldTest {
    static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
    public static void main(String[] a)throws Exception{
        for(String path:a){File file=new File(path);if(!file.isFile()){System.out.println("Brave Dwarves 2 data not present, world not tested");continue;}
        try(GogArchive archive=new GogArchive(file)){
            Bd2Catalog c=new Bd2Catalog(archive);Bd2World.Source source=new Bd2World.Source(){public byte[] read(String n)throws IOException{return archive.read(n);}public boolean contains(String n){return archive.contains(n);}};
            int last=0,gates=0,lost=0,rode=0,climbed=0,fights=0,killed=0;
            for(String land:c.episodes){
                Bd2Episode e=new Bd2Episode(land,archive.read("Data/Levels/"+land+"/episode.ini"));Bd2World w=new Bd2World(e,c,source);
                for(int i=0;i<200&&w.state!=Bd2World.IDLE;i++)w.step(false,false,false,false,false);
                check(w.state==Bd2World.IDLE,land+": the hero comes to rest, state "+w.state+" at "+w.x+","+w.y);
                int x=w.x,y=w.y;w.step(false,true,false,false,false);boolean r=w.x==x+3;w.step(true,false,false,false,false);check(r||w.x==x-3,land+": three pixels in a tick, "+x+" "+w.x);
                Bd2World j=new Bd2World(e,c,source);for(int i=0;i<200&&j.state!=Bd2World.IDLE;i++)j.step(false,false,false,false,false);
                y=j.y;int top=y,a0=j.screen.b;j.step(false,false,false,false,true);for(int i=0;i<200&&j.state==Bd2World.JUMP;i++){j.step(false,false,false,false,false);if(j.screen.b==a0)top=Math.min(top,j.y);}
                System.out.println("  "+land+": start "+e.startA+","+e.startB+" rest at "+w.x+","+w.y+", jump "+(y-top)+" px, gates "+e.teleports.size()+", check head "+e.checkHead);
                for(Bd2Episode.Teleport t:e.teleports){gates++;if(t.kind!=2&&e.teleport(t.target)==null)lost++;}
                for(int p=e.left;p<=e.right;p++)for(int q=e.top;q<=e.bottom;q++)if(archive.contains(e.room(p,q))&&new Bd2Room(archive.read(e.room(p,q))).last)last++;
                Set<Integer> seen=new HashSet<Integer>();Random dice=new Random(7);Bd2World b=new Bd2World(e,c,source);boolean l=false,rr=true,u=false,d=false,jump=false;
                for(int i=0;i<150000;i++){if(i%40==0){int k=dice.nextInt(10);rr=k<5;l=k>=5&&k<9;u=dice.nextInt(3)==0;d=!u&&dice.nextInt(3)==0;jump=dice.nextInt(2)==0;}
                    b.step(l,rr,u,d,jump);if(b.state==Bd2World.DEAD){b.lives=3;b.revive();}if(b.rides())rode++;if(b.state==Bd2World.LADDER)climbed++;
                    seen.add(b.screen.a*1000+b.screen.b);check(b.x>=0&&b.x<800&&b.y>=0&&b.y<544,land+" inside the screen");b.sounds.clear();}
                {Bd2World f=new Bd2World(e,c,source);Random z=new Random(3);int blows=0,shots=0,kills=0,deaths=0,moved=0;float before=f.health;Set<String> used=new TreeSet<String>();boolean fl=false,fj=false;Map<Integer,Integer> died=new TreeMap<Integer,Integer>(),met=new TreeMap<Integer,Integer>();Set<Bd2Life.Beast> known=Collections.newSetFromMap(new IdentityHashMap<Bd2Life.Beast,Boolean>()),fallen=Collections.newSetFromMap(new IdentityHashMap<Bd2Life.Beast,Boolean>());
                    for(int i=0;i<60000;i++){if(i%50==0){fl=z.nextInt(10)<4;fj=z.nextInt(3)==0;}f.step(fl,!fl,fj,false,fj,i%30<15);if(f.health<before)blows++;before=f.health;
                        shots=Math.max(shots,f.life.shots.size());for(Bd2Life.Shot s:f.life.shots)used.add(s.weapon.name);check(f.life.shots.size()<=100,"shots are limited");
                        for(Bd2Life.Beast q:f.life.beasts){check(q.x>=0&&q.x<=800&&q.y>=0&&q.y<=544,land+" creature "+q.type+" inside the screen");if(known.add(q))met.merge(q.type,1,Integer::sum);if(q.dead()&&fallen.add(q))died.merge(q.type,1,Integer::sum);}
                        if(f.state==Bd2World.DEAD){deaths++;f.lives=3;f.revive();before=f.health;}f.sounds.clear();f.life.bursts.clear();}
                    fights+=blows;killed+=fallen.size();System.out.println("    fight: met "+met+" fell "+died+", blows taken "+blows+", deaths "+deaths+", most shots "+shots+", weapons "+used);}
                if(land.equals(c.episodes.get(0)))for(int type=3;type<=23;type++){ // every kind with the hero beside it
                    if(c.creature(type)==null)continue;Bd2World f=new Bd2World(e,c,source);for(int i=0;i<150;i++)f.step(false,false,false,false,false);Set<String> used=new TreeSet<String>();int blows=0,most=0;float before=f.health;Bd2Life.Beast q=f.life.put(type,Math.min(700,f.x+150),f.y-5,0,500,true);
                    for(int i=0;i<8000;i++){f.step(false,false,false,false,false);for(Bd2Life.Shot s:f.life.shots)used.add(s.weapon.name);most=Math.max(most,f.life.shots.size());if(f.health<before)blows++;f.health=before=f.mostHealth;f.sounds.clear();}
                    System.out.println("    kind "+type+" "+c.creature(type)+": blows "+blows+", most shots "+most+" "+used+(q.dead()?" dead":" at "+q.x+","+q.y));}
                System.out.println("    blind walk: "+seen.size()+" screens, score "+b.score+", keys "+b.keys+" of "+e.mainKeys);
            }
            System.out.println("Brave Dwarves 2 world: "+last+" last screens, "+gates+" gates ("+lost+" lead nowhere), lift ticks "+rode+", stair ticks "+climbed+", blows taken "+fights+", creatures killed "+killed);check(fights>20&&killed>20,"creatures and the hero hurt each other");
        }}
    }
}
