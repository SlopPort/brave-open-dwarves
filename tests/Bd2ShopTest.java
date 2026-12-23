import java.io.*;
import java.util.*;
import org.braveopendwarves.data.*;

/** T-25, T-28, T-33, T-36: shop, belt, slot machine, helpers, gems in rock, sounds and saves of Brave Dwarves 2. */
public final class Bd2ShopTest {
    static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
    static Bd2Catalog.Product product(Bd2Catalog c,String name){for(Bd2Catalog.Product p:c.products)if(p.name.equalsIgnoreCase(name))return p;throw new AssertionError("no product "+name);}
    static void rest(Bd2World w)throws IOException{for(int i=0;i<200&&w.state!=Bd2World.IDLE;i++)w.step(false,false,false,false,false);}
    static int place(Bd2World w,String name){for(int i=0;i<6;i++)if(name.equalsIgnoreCase(w.places[i].name))return i;return -1;}
    static byte[] save(Bd2World w)throws IOException{ByteArrayOutputStream b=new ByteArrayOutputStream();w.save(new DataOutputStream(b));return b.toByteArray();}
    static void load(Bd2World w,byte[] b)throws IOException{DataInputStream in=new DataInputStream(new ByteArrayInputStream(b));Bd2World.peek(in);w.load(in);}
    public static void main(String[] a)throws Exception{
        check(Bd2World.prize(new int[]{1,1,1})==5&&Bd2World.prize(new int[]{5,5,5})==20&&Bd2World.prize(new int[]{0,0,0})==4&&Bd2World.prize(new int[]{0,3,0})==2&&Bd2World.prize(new int[]{4,0,2})==1&&Bd2World.prize(new int[]{1,1,2})==0,"prizes of B0x41f970");
        {Bd2Scores s=new Bd2Scores();for(int i=1;i<=15;i++)s.add(i*100,"Forest",1+i%2,i,i%3==0);check(s.rows.size()==10&&s.rows.get(0).score==1500&&s.add(100,"Mines",1,5,true)==-1&&s.add(1450,"Mines",1,5,true)==1&&s.add(0,"Mines",1,5,true)==-1,"ten best results");
            Bd2Scores r=new Bd2Scores(s.bytes());check(Arrays.equals(r.bytes(),s.bytes()),"scores come back");check(new Bd2Scores("x\n5\tA\t1\n7\tB\t1\t2\t1\n".getBytes("UTF-8")).rows.size()==1,"damaged lines are left out");}
        for(String path:a){File file=new File(path);if(!file.isFile()){System.out.println("Brave Dwarves 2 data not present, shop not tested");continue;}
        try(GogArchive archive=new GogArchive(file)){
            final Bd2Catalog c=new Bd2Catalog(archive);Bd2World.Source source=new Bd2World.Source(){public byte[] read(String n)throws IOException{return archive.read(n);}public boolean contains(String n){return archive.contains(n);}};
            String land=c.episodes.contains("Forest")?"Forest":c.episodes.get(0);Bd2Episode e=new Bd2Episode(land,archive.read("Data/Levels/"+land+"/episode.ini"));
            for(int hero=1;hero<=2;hero++){Bd2World w=new Bd2World(e,c,source,hero);rest(w);check(w.lives==1&&w.score==0,"a land starts with one spare life");int shots=0;for(int i=0;i<200;i++){w.step(false,false,false,false,false,true);shots=Math.max(shots,w.life.shots.size());}check(shots>0,"hero "+hero+" strikes");
                for(int n=0;n<40;n++){w.openShop();Set<String> s=new HashSet<String>();for(Bd2Catalog.Product p:w.offers)if(p!=null){check(s.add(p.name),"different goods");check(p.buyer==0||p.buyer==hero,"goods for hero "+hero);}check(s.size()==6,"six goods");}}
            // every product can be bought and does its work
            for(Bd2Catalog.Product p:c.products){Bd2World w=new Bd2World(e,c,source,p.buyer==2?2:1);rest(w);w.openShop();w.offers[0]=p;w.score=p.price-1;check(!w.buy(0)&&w.offers[0]==p,"too poor for "+p.name);w.score=p.price;w.hurt(30);check(w.buy(0)&&w.score==0&&w.offers[0]==null&&w.health==w.mostHealth,"bought "+p.name);
                String icon=null;for(int i=0;i<6;i++){Bd2World.Place q=w.places[i];if(q.name!=null)check(archive.contains(icon=Bd2Catalog.icon(q.thing,q.thing?q.name:q.name.replaceAll("[0-9]$",""))),"icon "+icon);}
                check(archive.contains("Data/Shop/"+p.image+".bmp"),"picture "+p.image);
                if("AddWeapon".equalsIgnoreCase(p.event)){int at=place(w,p.argument+"0");check(at>0&&w.places[at].amount==p.quantity,"shots of "+p.name);check(c.weapons.containsKey(w.places[at].name),"weapon "+w.places[at].name);w.nextWeapon();check(w.slot==at,"next weapon");
                    int most=0,helpers=0;for(int i=0;i<4000&&w.state!=Bd2World.DEAD;i++){w.health=w.mostHealth;w.step(false,false,false,false,false,true);most=Math.max(most,w.life.shots.size());helpers=Math.max(helpers,w.life.beasts.size());w.sounds.clear();}
                    check(most>0||helpers>0,p.name+" does something");System.out.println("  "+p.name+" x"+p.quantity+": most shots "+most+", creatures "+helpers+", left "+(place(w,p.argument+"0")<0?"none, slot "+w.slot:w.places[at].amount+""));if(place(w,p.argument+"0")<0)check(w.slot==0,"back to the first weapon");}
                else if(p.seconds>0){int at=place(w,p.name);check(at>0&&w.places[at].amount==p.seconds*60,"time of "+p.name);w.step(false,false,false,false,false);if(p.name.equalsIgnoreCase("Ring4"))check(w.mostHealth==200,"ring of fitness");
                    for(int i=0;i<p.seconds*60+2;i++){w.health=w.mostHealth;w.step(false,false,false,false,false);}check(place(w,p.name)<0,p.name+" runs out");}}
            {Bd2World w=new Bd2World(e,c,source);Bd2Catalog.Product[] arms=c.products.toArray(new Bd2Catalog.Product[0]);int got=0;for(Bd2Catalog.Product p:arms)if("AddWeapon".equalsIgnoreCase(p.event)&&p.buyer!=2){w.offers[0]=p;w.score=p.price;if(w.buy(0))got++;else check(w.score==p.price&&w.offers[0]==p,"a full belt takes no money");}check(got==5,"five more weapons fit, "+got);}
            {Bd2World w=new Bd2World(e,c,source);w.score=100000;check(w.spin(0)==null,"no stake");int start=w.score;for(int i=0;i<200;i++)check(w.spin(100)!=null,"spin");check(w.score==start-w.bet+w.won&&w.bet==20000,"the machine counts right");w.score=50;check(w.spin(100)==null&&w.score==50,"no credit");}
            // gems fly out of rock and can be collected
            int allGems=0;for(String ground:c.episodes){Bd2Episode g0=new Bd2Episode(ground,archive.read("Data/Levels/"+ground+"/episode.ini"));int gems=0,freed=0,taken=0;for(int p=g0.left;p<=g0.right;p++)for(int q=g0.top;q<=g0.bottom;q++){if(!archive.contains(g0.room(p,q)))continue;Bd2World w=new Bd2World(g0,c,source);Bd2World.Screen s=w.screen(p,q);if(s.gems.isEmpty())continue;gems+=s.gems.size();w.enter(p,q,400,200);
                    Bd2Catalog.Weapon k=c.weapons.get("bt_crescent0");check(k!=null&&k.showsHidden,"crescent shows gems");for(Bd2World.Gem g:new ArrayList<Bd2World.Gem>(s.gems))w.life.launch(k,(int)g.x,(int)g.y,0,0);
                    for(int i=0;i<60&&w.screen==s;i++)w.step(false,false,false,false,false);for(Bd2World.Gem g:s.gems)if(g.free)freed++;for(Bd2World.Gem g:new ArrayList<Bd2World.Gem>(s.gems))if(g.free&&w.screen==s&&w.state!=Bd2World.DEAD){int before=w.score;w.x=(int)g.x;w.y=(int)g.y+20;w.step(false,false,false,false,false);if(w.score>before)taken++;break;}}
                System.out.println("  "+ground+" gems in rock "+gems+", thrown out "+freed+", collected "+taken);if(gems>0)check(freed>0&&taken>0,"gems can be found");allGems+=gems;}check(allGems>0,"there are gems in rock");
            // particles and points fly, and all of them go out
            {Bd2World w=new Bd2World(e,c,source);rest(w);Bd2Dust d=w.dust;Set<Integer> kinds=new TreeSet<Integer>();Random z=new Random(9);boolean l=false,j=false;int most=0,flown=0;
                for(int i=0;i<30000;i++){if(i%50==0){l=z.nextInt(10)<4;j=z.nextInt(3)==0;}w.step(l,!l,j,false,j,i%30<15);if(w.state==Bd2World.DEAD){w.lives=3;w.revive();}if(i%700==0)w.life.launch(c.weapons.get(i%1400==0?"bt_barrel0":"bt_crescent0"),w.x,w.y-40,0,0);
                    most=Math.max(most,d.count());for(int k=0;k<Bd2Dust.SIZE;k++){if(d.type[k]!=0)kinds.add(d.type[k]);check(d.frame[k]>=0&&d.frame[k]<=21,"frame "+d.frame[k]);}for(int v:d.points)if(v!=0)flown++;w.sounds.clear();w.ambient.clear();}
                check(kinds.contains(Bd2Dust.RED)&&kinds.contains(Bd2Dust.STAR)&&kinds.contains(Bd2Dust.LARGE)&&flown>0,"kinds of particles "+kinds);check(w.items>0,"things are counted");System.out.println("  particles "+kinds+", most "+most+", things "+w.items);}
            check(c.episodes.get(0).equals("Forest2")&&c.episodes.get(1).equals("Forest"),"lands in the order of Levels.txt "+c.episodes);
            {int[] all=new int[2];Bd2World w=new Bd2World(e,c,source);for(int p=e.left;p<=e.right;p++)for(int q=e.top;q<=e.bottom;q++)if(archive.contains(e.room(p,q)))w.count(new Bd2Room(archive.read(e.room(p,q))),all);check(all[0]>100,"things in "+land+" "+all[0]);}
            // a save brings back the same land
            {Bd2World w=new Bd2World(e,c,source);Random z=new Random(5);boolean l=false,j=false;for(int i=0;i<20000;i++){if(i%50==0){l=z.nextInt(10)<4;j=z.nextInt(3)==0;}w.step(l,!l,j,false,j,i%30<15);if(w.state==Bd2World.DEAD){w.lives=3;w.revive();}w.sounds.clear();w.ambient.clear();}
                w.openShop();w.offers[0]=product(c,"ItemMap");w.score+=w.offers[0].price;w.buy(0);w.offers[1]=product(c,"Ring2");w.score+=w.offers[1].price;w.buy(1);byte[] b=save(w);check(land.equals(Bd2World.peek(new DataInputStream(new ByteArrayInputStream(b)))[0]),"land of the save");
                Bd2World r=new Bd2World(e,c,source);load(r,b);byte[] again=save(r);int d=0;while(d<b.length&&d<again.length&&b[d]==again[d])d++;check(Arrays.equals(b,again),"the same save after loading, "+b.length+" and "+again.length+" differ at "+d);check(r.map&&r.score==w.score&&r.keys==w.keys&&r.tick==w.tick&&place(r,"Ring2")==place(w,"Ring2"),"belt and score");for(int i=0;i<2000;i++)r.step(false,true,false,false,false,true);
                int bad=0;for(int i=0;i<b.length;i+=Math.max(1,b.length/61)){byte[] cut=Arrays.copyOf(b,i);try{load(new Bd2World(e,c,source),cut);}catch(IOException x){bad++;}}check(bad>=60,"a cut save is refused: "+bad);
                for(int i=0;i<400;i++){byte[] h=b.clone();h[z.nextInt(h.length)]^=1<<z.nextInt(8);try{load(new Bd2World(e,c,source),h);}catch(IOException x){}}System.out.println("  save "+b.length+" bytes");}
            Bd2SoundTable t=new Bd2SoundTable(archive);int longest=0;Set<String> none=new TreeSet<String>();for(Bd2SoundTable.Entry s:t.entries.values())longest=Math.max(longest,Sound.length(archive.read(s.file)));
            for(Bd2Catalog.Weapon k:c.weapons.values())if(k.sound!=null&&t.get(k.sound)==null)none.add(k.sound);for(String s:new String[]{"Shop.Cash","Creatures.Bat","Level.Teleport","Level.BlockShow"})check(t.get(s)!=null,"sound "+s);
            int calls=0;for(int p=e.left;p<=e.right;p++)for(int q=e.top;q<=e.bottom;q++)if(archive.contains(e.room(p,q)))for(Bd2Room.Ambient s:new Bd2Room(archive.read(e.room(p,q))).sounds){calls++;if(t.get(s.name)==null)none.add(s.name);}
            System.out.println("Brave Dwarves 2 shop: "+c.products.size()+" products, "+t.entries.size()+" sounds, longest "+longest+" ms, "+calls+" sounds of places in "+land+", names without a sound "+none);
        }}
    }
}
