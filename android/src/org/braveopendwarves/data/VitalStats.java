package org.braveopendwarves.data;
/** Original actor health table at EXE49ebd8. */
public final class VitalStats {
    private static final int[] HEALTH={0,20,5,10,50,75,15,25,1000,500,1000,750,800};
    /** EXE0x49ec0c, indexed by actor type. */
    private static final int[] REWARD={0,0,75,50,150,200,100,0,10000,10000,20000,20000,100000};
    public static int reward(int type){return type>=0&&type<REWARD.length?REWARD[type]:0;}
    private VitalStats(){}
    public static int health(int type){return type>0&&type<HEALTH.length?HEALTH[type]:0;}
    public static int legacyHealth(int type){return type==10?40:type==9?20:type==5?4:2;}
}
