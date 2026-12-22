import java.io.*;
import java.util.*;
import org.braveopendwarves.data.*;

/** Every screen of the player's own BD2.dat is explained to the last byte and names only existing pictures. */
public final class Bd2RoomTest {
    static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
    public static void main(String[] a)throws Exception{
        File file=new File(a[0]);if(!file.isFile()){System.out.println("Brave Dwarves 2 data not present, screens not tested");return;}
        try(GogArchive archive=new GogArchive(file)){
            Set<String> pictures=new HashSet<String>();int rooms=0,elements=0,creatures=0,items=0;byte[] last=null;
            for(GogArchive.Entry e:archive.entries()){String n=e.name.toLowerCase(Locale.ROOT);if(n.startsWith("data/elements/")&&n.endsWith(".bmp"))pictures.add(n.replaceAll(".*/|\\.bmp$",""));}
            for(GogArchive.Entry e:archive.entries())if(e.name.toLowerCase(Locale.ROOT).matches("data/levels/[^/]+/level_\\d{3}_\\d{3}")){
                last=archive.read(e.name);Bd2Room r=new Bd2Room(last);rooms++;elements+=r.elements.length;creatures+=r.creatures.length;items+=r.items.length;
                for(Bd2Room.Element x:r.elements)check(pictures.contains(x.name.toLowerCase(Locale.ROOT)),e.name+" names a missing picture "+x.name);
            }
            check(rooms>0,"screens found");
            try{new Bd2Room(Arrays.copyOf(last,last.length-1));check(false,"a cut screen is rejected");}catch(IOException expected){}
            System.out.println("Brave Dwarves 2: "+rooms+" screens, "+elements+" elements, "+creatures+" creatures, "+items+" items");
        }
    }
}
