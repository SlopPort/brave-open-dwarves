import org.braveopendwarves.data.*;
public final class HiscoreTest {
    static void check(boolean ok,String m){if(!ok)throw new AssertionError(m);}
    public static void main(String[] args){
        HiscoreTable t=new HiscoreTable(new byte[239]);
        for(int i=0;i<10;i++)check(t.name(i).equals("Noname")&&t.score(i)==100-10*i,"default table from 0x429730");
        check(t.bytes().length==240&&t.bytes()[0x14]==100,"240 bytes, score at +0x14");
        check(t.insert(10)==-1,"equal to the last score does not enter");
        int r=t.insert(95);check(r==1&&t.score(1)==95&&t.name(1).isEmpty()&&t.score(2)==90&&t.score(9)==20,"insert before first lower score, last drops");
        check(t.insert(95)==2,"tie goes after the existing score");
        t.setName(1,"Abcdefghijklm\u0007");check(t.name(1).equals("Abcdefghij"),"name limited to 10 printable characters");
        HiscoreTable copy=new HiscoreTable(t.bytes());check(copy.name(1).equals("Abcdefghij")&&copy.score(1)==95,"round trip");
        check(new HiscoreTable(null).score(0)==100,"missing file gives defaults");
        System.out.println("PASS hiscore: hiscore.dat 10x24 bytes, defaults, insert order, names");
    }
}
