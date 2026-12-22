import org.braveopendwarves.data.*;
public final class BlinkTilesTest {
    static void check(boolean ok,String m){if(!ok)throw new AssertionError(m);}
    public static void main(String[] a){
        int[] plain={0,5,0,0,0,0},blink={0,5,0,0,0,0x100};
        check(BlinkTiles.background(plain,3,4,2,30,999,1)==5,"no flag keeps cell[1]");
        check(BlinkTiles.background(blink,2,0,0,30,0,0)==7&&BlinkTiles.background(blink,2,0,0,30,0,1)==8,"other themes: 7 + rand%2");
        check(BlinkTiles.background(blink,3,0,0,30,99,0)==7&&BlinkTiles.background(blink,3,0,0,30,100,0)==8&&BlinkTiles.background(blink,3,0,0,30,200,0)==7,"theme 3, cell (0,0): period 100");
        check(BlinkTiles.background(blink,3,5,1,30,102,0)==7&&BlinkTiles.background(blink,3,5,1,30,103,0)==8,"theme 3: period (row*height+col)%32+100 = 103");
        LevelType lamps=LevelType.parse("[Level type]\r\nLight freq = 30,50\r\n");check(lamps.lampLow==30&&lamps.lampHigh==50,"Light freq is read");
        int low=0;for(int i=0;i<81;i++)if(BlinkTiles.lamp(lamps,i)==8)low++;check(low==31&&BlinkTiles.lamp(lamps,81)==8&&BlinkTiles.lamp(lamps,31)==7,"lamps of Back for Treasures: 31 low, 50 high");
        ItemSparkle s=new ItemSparkle(1,1);int began=0,shown=0;boolean was=false;for(int i=0;i<100000;i++){boolean star=s.frame(0,1,i*13L);if(star&&!was)began++;if(star){shown++;check(s.star(0)>=20&&s.star(0)<26&&s.starX(0)>=-18&&s.starX(0)<0,"star cell");int cell=s.item(1,0);check(cell==83||cell==68,"bright gem");}was=star;}
        check(began>800&&began<1200&&shown/began>=18&&shown/began<=27,"glints begin in 15 of 1000 frames and last 0.3 s: "+began+" "+shown);
        check(!new ItemSparkle(1,1).frame(0,9,0),"bread does not glint");
        System.out.println("PASS blink tiles: 0x41f210 flag 0x100");
    }
}
