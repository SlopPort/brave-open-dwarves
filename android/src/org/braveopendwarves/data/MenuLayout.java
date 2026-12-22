package org.braveopendwarves.data;

/** U-07..U-09: places of 0x42f090 on the 640x480 menu picture and the port's touch areas on them. */
public final class MenuLayout {
    public static final int NEW_GAME=0,PASSWORD=1,OPTIONS=2,HISCORE=3,HELP=4,EXIT=5;
    public static final int LEFT_X=110,LEFT_Y=221,RIGHT_X=286,RIGHT_Y=226,MENU_X=200,MENU_Y=90,ROW=50,ROW_WIDTH=250;
    public static final int SELECT_X=180,SELECT_Y=55,LEFT_GLOW_X=85,LEFT_GLOW_Y=190,RIGHT_GLOW_X=350,RIGHT_GLOW_Y=200;
    public static final int HELP_PAGES=4;
    private MenuLayout(){}
    /** Menu line under the finger or -1. */
    public static int item(float x,float y){if(x<MENU_X||x>=MENU_X+ROW_WIDTH||y<MENU_Y||y>=MENU_Y+6*ROW)return -1;return (int)((y-MENU_Y)/ROW);}
    /** T0x417280: base lines 180, 220.. of 600 around x 500 of 800. */
    public static int item(float x,float y,GameKind game){if(game==GameKind.ONE)return item(x,y);return x<224||x>=584||y<120||y>=312?-1:(int)((y-120)/32);}
    /** 1 the wizard on the left, 2 the warrior on the right, 0 none. */
    public static int hero(float x,float y){if(y<LEFT_GLOW_Y||x<60||x>=600)return 0;return x<320?1:2;}
}
