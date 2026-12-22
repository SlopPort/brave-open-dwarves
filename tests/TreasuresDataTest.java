import java.io.*;
import java.util.*;
import org.braveopendwarves.data.*;

/** X-03: every map, picture and animation text of the player's own Back for Treasures archive can be read. */
public final class TreasuresDataTest {
    static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
    public static void main(String[] a)throws Exception{
        File file=new File(a[0]);if(!file.isFile()){System.out.println("Back for Treasures data not present, not tested");return;}
        try(GogArchive archive=new GogArchive(file)){
            int maps=0,bitmaps=0,pcx=0,scripts=0,frames=0,unused=0; // the program names neither bt_boss_worm.ini nor bt_flamethrower.ini
            List<String> odd=new ArrayList<String>();byte[] cut=null;
            for(GogArchive.Entry e:archive.entries()){
                String n=e.name.toLowerCase(Locale.ROOT);byte[] b=archive.read(e.name);
                if(n.matches("data/levels/level\\d{4}\\.dat")){new OriginalLevel(b);maps++;}
                else if(n.endsWith(".bmp")){BmpImage.decode(b,true);bitmaps++;cut=b;}
                else if(n.endsWith(".pcx")){PcxImage.decode(b,true);pcx++;}
                else if(n.endsWith("/creature.ini")||n.startsWith("data/bullets/")&&n.endsWith(".ini")||n.startsWith("data/items/")&&n.endsWith(".anm")){
                    SpriteScript s;try{s=new SpriteScript(b);}catch(IOException x){odd.add(e.name+": "+x.getMessage());continue;}
                    scripts++;String folder=e.name.substring(0,e.name.lastIndexOf('/')+1);
                    for(SpriteScript.Animation m:s.animations.values())for(SpriteScript.Frame f:m.frames)for(int d=0;d<2;d++){frames++;String p=folder+SpriteScript.picture(f,d).file+".bmp";if(!archive.contains(p)){if(n.endsWith("/bt_boss_worm.ini")||n.endsWith("/bt_flamethrower.ini"))unused++;else if(!odd.contains(p))odd.add(p);}}
                }
            }
            System.out.println("Back for Treasures: "+maps+" maps, "+bitmaps+" BMP, "+pcx+" PCX, "+scripts+" animation texts, "+frames+" frames, "+unused+" without a picture in the two unused texts; odd "+odd);
            check(maps==105&&odd.isEmpty(),"all data is readable");
            try{BmpImage.decode(Arrays.copyOf(cut,cut.length/2),true);check(false,"a cut picture is rejected");}catch(IOException expected){}
        }
    }
}
