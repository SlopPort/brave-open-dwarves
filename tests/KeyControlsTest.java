import org.braveopendwarves.data.*;
public final class KeyControlsTest {
    static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
    public static void main(String[] a)throws Exception{
        check(KeyControls.game(21)==KeyControls.Action.LEFT&&KeyControls.game(96)==KeyControls.Action.JUMP&&KeyControls.game(99)==KeyControls.Action.FIRE&&KeyControls.game(108)==KeyControls.Action.PAUSE,"pad keys");
        for(int letter=29;letter<=54;letter++)check(KeyControls.game(letter)==null&&KeyControls.menu(letter)==null,"letters stay free for typed codes");
        check(KeyControls.game(4)==null&&KeyControls.menu(4)==null,"the BACK key keeps its Android meaning");
        CombatWorld w=new CombatWorld(CombatTest.map());for(int i=0;i<4;i++)w.abilityLevels[i]=0;w.abilityLevels[0]=1;w.selectedSpell=0;
        check(KeyControls.nextSpell(w,1)==0,"a single spell stays");
        w.abilityLevels[2]=2;check(KeyControls.nextSpell(w,1)==2&&KeyControls.nextSpell(w,1)==6&&KeyControls.nextSpell(w,1)==0&&KeyControls.nextSpell(w,-1)==6,"only owned spells, both ways");
        System.out.println("Key control tests passed");
    }
}
