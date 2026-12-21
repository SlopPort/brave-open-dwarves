import org.braveopendwarves.data.*;
public final class BlinkTilesTest {
    static void check(boolean ok,String m){if(!ok)throw new AssertionError(m);}
    public static void main(String[] a){
        int[] plain={0,5,0,0,0,0},blink={0,5,0,0,0,0x100};
        check(BlinkTiles.background(plain,3,4,2,30,999,1)==5,"no flag keeps cell[1]");
        check(BlinkTiles.background(blink,2,0,0,30,0,0)==7&&BlinkTiles.background(blink,2,0,0,30,0,1)==8,"other themes: 7 + rand%2");
        check(BlinkTiles.background(blink,3,0,0,30,99,0)==7&&BlinkTiles.background(blink,3,0,0,30,100,0)==8&&BlinkTiles.background(blink,3,0,0,30,200,0)==7,"theme 3, cell (0,0): period 100");
        check(BlinkTiles.background(blink,3,5,1,30,102,0)==7&&BlinkTiles.background(blink,3,5,1,30,103,0)==8,"theme 3: period (row*height+col)%32+100 = 103");
        System.out.println("PASS blink tiles: 0x41f210 flag 0x100");
    }
}
