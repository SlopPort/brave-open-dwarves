package org.braveopendwarves.data;

/** P-13, PORT: Android key codes of a pad and a keyboard. Letters stay free for the typed codes of 0x417c10. */
public final class KeyControls {
    public enum Action {LEFT,RIGHT,UP,DOWN,JUMP,FIRE,SPELL,PAUSE,OK,CANCEL}
    /** Below this the stick counts as released. */
    public static final float DEAD_ZONE=.4f;
    public static Action game(int code){
        switch(code){
            case 21:return Action.LEFT;case 22:return Action.RIGHT;case 19:return Action.UP;case 20:return Action.DOWN;
            case 96:case 62:return Action.JUMP;                                   // BUTTON_A, SPACE
            case 99:case 103:case 105:case 113:case 114:case 23:return Action.FIRE; // BUTTON_X, R1, R2, CTRL, DPAD_CENTER
            case 100:case 102:case 61:return Action.SPELL;                         // BUTTON_Y, L1, TAB
            case 108:case 111:return Action.PAUSE;                                 // START, ESCAPE
            default:return null;
        }
    }
    public static Action menu(int code){
        switch(code){
            case 21:case 22:case 19:case 20:return game(code);
            case 96:case 99:case 108:case 23:case 62:case 66:case 160:case 113:case 114:return Action.OK; // A, X, START, centre, SPACE, both ENTER keys, CTRL
            case 97:case 111:return Action.CANCEL;                                 // BUTTON_B, ESCAPE
            default:return null;
        }
    }
    /** The next spell the hero owns, going round all twelve in the given direction. */
    public static int nextSpell(CombatWorld world,int step){
        for(int i=1;i<12;i++){int spell=((world.selectedSpell+i*step)%12+12)%12;if(world.selectSpell(spell))return spell;}
        return world.selectedSpell;
    }
}
