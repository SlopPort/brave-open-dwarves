package org.braveopendwarves.data;

/** W-10a, EXE 0x41f210: a cell with flag 0x100 draws background tile 7 or 8 (0x49ed60 = 7, 0x49ed64 = 2) instead of its own.
 * Theme 3: tile 8, but 7 while (counter / ((row*height + column) % 32 + 100)) is even, so each cell blinks with its own period.
 * Other themes: 7 + rand % 2 on every frame. The EXE counter is the renderer field +4; its unit is not established,
 * the port uses the 75 Hz game tick (unresolved). */
public final class BlinkTiles {
    private BlinkTiles(){}
    /** T0x40ee90: one counter runs over all lamps in drawing order, from -low+1 to high; above zero the first picture shows. */
    public static int lamp(LevelType type,long drawn){return Math.floorMod(drawn,(long)type.lampLow+type.lampHigh+1)>type.lampLow?7:8;}
    public static int background(int[] cell,int theme,int column,int row,int height,long counter,int random){
        if((cell[5]&0x100)==0)return cell[1];
        if(theme!=3)return 7+Math.floorMod(random,2);
        int period=Math.floorMod(row*height+column,32)+100;
        return (counter/period&1)==0?7:8;
    }
}
