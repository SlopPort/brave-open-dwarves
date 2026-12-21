import java.io.*;
import org.braveopendwarves.data.*;
public final class PasswordStartTest {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    static void word(byte[] b,int p,int n){b[p]=(byte)n;b[p+1]=(byte)(n>>>8);}
    static NativePasswordSlots.Slot slot(boolean wizard,int level,int lives,int energy,int ability)throws Exception{
        byte[] b=new byte[199980];word(b,16,1);word(b,18,9999);int p=20;
        word(b,p,lives|(wizard?128:0));word(b,p+2,level);word(b,p+12,1);word(b,p+14,12345);
        for(int i=0;i<4;i++){b[p+4+i]=(byte)(energy+i);b[p+8+i]=(byte)ability;}
        return new NativePasswordSlots(b).find(12345);
    }
    public static void main(String[] args)throws Exception{
        File save=File.createTempFile("password-start", ".bod");
        try(GogArchive archive=new GogArchive(new File(args[0]))){
            GameSession s=new GameSession(archive,save,SessionTest.HOST);s.load(0);
            for(boolean wizard:new boolean[]{true,false}){
                // Chapter-start map21 must not reset energies applied after native initialization.
                s.startFromPassword(slot(wizard,21,7,63,3));
                check(s.selected==20&&s.wizard==wizard&&s.retryState.lives==7,"original map, character and saved spares restored");
                for(int i=0;i<4;i++)check(s.combat.energy[i]==63+i&&s.combat.abilityLevels[i]==3,"password inventory applied after chapter reset");
                check(s.combat.selectedSpell==(wizard?0:1)&&s.keys==0&&s.treasure==0&&s.totalScore()==0&&s.combat.health>0,"native new-attempt state and default attack");
                check(s.retryState.nextLifeScore==50000&&!s.retryState.terminalDeath&&!s.paused,"fresh reward/death/input state");
                s.save();s.combat.energy[0]=0;s.restore();check(s.combat.energy[0]==63&&s.retryState.lives==7,"imported attempt persists in port checkpoint");
                s.paused=false;s.combat.health=0;s.step();check(s.retry()&&s.retryState.lives==6&&s.combat.energy[0]==63&&s.wizard==wizard,"imported entry copy supports native retry");
            }
            CombatWorld before=s.combat;int index=s.selected;boolean rejected=false;
            try{s.startFromPassword(slot(true,0,3,25,1));}catch(IOException expected){rejected=true;}
            check(rejected&&s.combat==before&&s.selected==index,"unknown map does not mutate existing session");
            rejected=false;try{s.startFromPassword(slot(true,21,3,255,1));}catch(IOException expected){rejected=true;}
            check(rejected&&s.combat==before,"invalid energy does not mutate existing session");
            rejected=false;try{s.startFromPassword(null);}catch(IOException expected){rejected=true;}check(rejected&&s.combat==before,"missing code does not mutate existing session");
            s.startFromPassword(slot(true,21,0,25,1));check(s.combat.health>0&&!s.retryState.canRetry(),"zero-spare password starts its final attempt");
            if(args.length>1){NativePasswordSlots original=NativePasswordSlots.read(new File(args[1]));byte[] raw=original.bytes();int restored=0;
                for(int i=0;i<9999;i++)if(GogArchive.le16(raw,i*20+12)!=0){NativePasswordSlots.Slot candidate=original.find(GogArchive.le16(raw,i*20+14));try{candidate.levelIndex(s.levels);}catch(IOException unsupported){continue;}
                    s.startFromPassword(candidate);check(s.combat.levelNumber==candidate.level&&s.wizard==candidate.wizard&&s.retryState.lives==candidate.lives,"real native record starts matching attempt");restored++;
                }
                check(restored>0,"real save supplies supported records");System.out.println("PASS real native starts="+restored+", original file opened read-only");
            }
            System.out.println("PASS password start: two characters, chapter initialization order, inventory/lives, port persistence, retry, rejected input and zero-spare attempt");
        }finally{save.delete();new File(save.getPath()+".tmp").delete();new File(save.getPath()+".bak").delete();}
    }
}
