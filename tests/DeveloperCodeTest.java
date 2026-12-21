import java.io.*;import org.braveopendwarves.data.*;
public final class DeveloperCodeTest {
    static void check(boolean ok,String m){if(!ok)throw new AssertionError(m);}
    static int type(GameSession s,String t){int r=-1;for(char c:t.toCharArray())r=s.typeCode(c);return r;}
    public static void main(String[] args)throws Exception{
        DeveloperCodes d=new DeveloperCodes();int r=-1;for(char c:"xxSeSaM".toCharArray())r=d.type(c);check(r==1,"case-insensitive suffix match");
        check(d.type('x')==-1,"no match after another key");
        try(GogArchive archive=new GogArchive(new File(args[0]))){
            GameSession s=new GameSession(archive,File.createTempFile("codes",".bod"),SessionTest.HOST);s.startCampaign(true);
            check(type(s,"gameovergamez")==0,"code 0");for(int i=0;i<4;i++)check(s.combat.abilityLevels[i]==3&&s.combat.energy[i]==100,"0x417d80 case 0: level 3, energy 100");
            int lives=s.retryState.lives;check(type(s,"JustOneLife")==3&&s.retryState.lives==lives+1&&s.retryState.entryLives()==lives+1,"case 3: one more life in both copies");
            int before=s.selected;check(type(s,"sesam")==1&&s.selected==before+1,"case 1: next map");
            check(type(s,"saveme")==2&&s.lastPassword==-1,"case 2 without a table does nothing");
        }
        System.out.println("PASS developer codes: 0x417c10 ring match, 0x417d80 effects");
    }
}
