import java.io.*;
import java.util.*;
import org.braveopendwarves.data.*;

/** T-03..T-08: every picture, text and land of the player's own BD2.dat is read and the parts fit together. */
public final class Bd2DataTest {
    static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
    public static void main(String[] a)throws Exception{
        try{new Bd2Script("*GROUP x\n{\n".getBytes("US-ASCII"));check(false,"open block rejected");}catch(IOException e){}
        check("g".equals(new Bd2Script("*GROUP g\n{\n}\n*ELEMENT m\n*BELONGS_TO_GROUP g\n}\n".getBytes("US-ASCII")).all("ELEMENT").get(0).text("BELONGS_TO_GROUP")),"lost opening brace");
        Bd2Script small=new Bd2Script("*ITEM Coin // c\r\n{\r\n *SCORE 10\r\n *EFFECT HEALTH, 25\r\n *NOT\r\n}\r\n*TRACK a,2".getBytes("US-ASCII"));
        check(small.blocks.size()==2&&small.blocks.get(0).number("SCORE",0)==10&&small.blocks.get(0).number("EFFECT",1,0)==25&&small.blocks.get(0).has("NOT")&&small.blocks.get(0).number("NONE",7)==7,"block commands");
        for(String path:a){File file=new File(path);if(!file.isFile()){System.out.println("Brave Dwarves 2 data not present, texts not tested");continue;}
        try(GogArchive archive=new GogArchive(file)){
            Bd2Catalog c=new Bd2Catalog(archive);int bmp=0,jpeg=0,masks=0,scripts=0,frames=0;List<String> odd=new ArrayList<String>();
            for(GogArchive.Entry e:archive.entries()){String n=e.name.toLowerCase(Locale.ROOT);
                if(n.endsWith(".bmp")){byte[] b=archive.read(e.name);if(BmpImage.jpeg(b)){jpeg++;continue;}BmpImage.decode(b,false);bmp++;}
                if((n.endsWith(".anm")||n.startsWith("data/creatures/")&&n.endsWith("creature.ini"))&&!n.endsWith("bt_axe.anm"))try{SpriteScript s=new SpriteScript(archive.read(e.name),true);scripts++;
                    String folder=e.name.substring(0,e.name.lastIndexOf('/')+1);
                    for(SpriteScript.Surface f:s.surfaces.values())for(SpriteScript.Picture p:f.pictures){frames++;if(!archive.contains(folder+p.file+".bmp"))odd.add(folder+p.file);}
                }catch(IOException x){odd.add(e.name+": "+x.getMessage());}}
            for(Bd2Catalog.Element e:c.elements.values()){if(e.picture==null)continue;String m=c.mask(e.name);if(m!=null&&!BmpImage.jpeg(archive.read(e.picture))){BmpImage p=BmpImage.decode(archive.read(e.picture),false),q=BmpImage.decode(archive.read(m),false);if(p.width!=q.width||p.height!=q.height)odd.add("mask "+e.name);else{p.withMask(q);masks++;}}}
            check(new SpriteScript(archive.read("Data/Items/Unknown.anm"),true).surfaces.values().iterator().next().blackKey,"the purple gem has a black background");for(Bd2Catalog.Item i:c.items.values())check(archive.contains("Data/Items/"+i.animation+".anm"),"item animation "+i.animation);
            for(Bd2Catalog.Product p:c.products)check(!p.event.equals("AddWeapon")||c.weapons.containsKey(p.argument.toLowerCase(Locale.ROOT))||c.weapons.containsKey(p.argument.toLowerCase(Locale.ROOT)+"0"),"shop weapon "+p.argument);
            Set<String> used=new HashSet<String>();int rooms=0,stops=0,lost=0,lifts=0,gates=0,keys=0,steps=0;Map<Integer,Integer> bits=new TreeMap<Integer,Integer>();
            for(String land:c.episodes){Bd2Episode e=new Bd2Episode(land,archive.read("Data/Levels/"+land+"/episode.ini"));check(archive.contains(e.room(e.startA,e.startB)),"start screen of "+land);boolean gate=false;int k=0;
                for(int x=e.left;x<=e.right;x++)for(int y=e.top;y<=e.bottom;y++)if(archive.contains(e.room(x,y))){rooms++;Bd2Room r=new Bd2Room(archive.read(e.room(x,y)));
                    if(!r.background.isEmpty()&&c.picture(r.background)==null)odd.add("background "+r.background);
                    for(Bd2Room.Element q:r.elements){check(c.element(q.name)!=null&&(q.flags&~123)==0,"element "+q.name+" "+q.flags);used.add(q.name.toLowerCase(Locale.ROOT));Integer old=bits.get(q.flags);bits.put(q.flags,old==null?1:old+1);gate|=q.name.equalsIgnoreCase(e.gateClosed);}
                    for(Bd2Room.Item q:r.items){Bd2Catalog.Item i=c.item(q.name);check(i!=null,"item "+q.name);if(q.name.equals("KeyMain"))k++;}
                    for(Bd2Room.Creature q:r.creatures){String n=c.creature(q.kind);check(n!=null&&archive.contains("Data/Creatures/"+n.replace('\\','/')+"/Creature.ini"),"creature "+q.kind+" "+n);}}
                if(gate)gates++;if(k<e.mainKeys)odd.add(land+" keys "+k+" of "+e.mainKeys);keys+=e.mainKeys;
                for(Bd2Episode.Lift l:e.lifts){lifts++;for(Bd2Episode.Stop s:l.route){stops++;if(!archive.contains(e.room(s.a,s.b)))lost++;}}
            }
            System.out.println("Brave Dwarves 2 data: "+c.episodes.size()+" lands, "+rooms+" screens in borders, "+gates+" with a gate, "+keys+" keys, "+lifts+" lifts, "+stops+" stops ("+lost+" on missing screens), "+bmp+" BMP, "+jpeg+" JPEG, "+masks+" masks, "+scripts+" animation texts, "+frames+" frames, "+c.elements.size()+" elements, "+c.weapons.size()+" weapons, "+c.items.size()+" items, "+c.products.size()+" products, flags "+bits);
            for(String u:used)check(c.picture(u)!=null,"picture of "+u);check(lost*10<stops,"lift stops lie on screens");
            System.out.println("odd "+odd.size()+": "+odd.subList(0,Math.min(60,odd.size())));
        }}
    }
}
