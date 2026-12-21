package org.braveopendwarves.data;
import java.io.*;

/** Map-entry inventory copy: EXE412d47/4156f4/415735. Score is retained separately. */
public final class RetryState {
    public static final int BYTES=42, LEGACY_BYTES=33;
    public int lives;
    public int nextLifeScore=50000;
    private int checkpointLifeScore=50000;
    public boolean terminalDeath;
    private int checkpointLives,spell;
    public final boolean wizard;
    private final int[] energy=new int[4],abilities=new int[4];
    private RetryState(boolean wizard){this.wizard=wizard;}
    public static RetryState capture(CombatWorld world,boolean wizard,int lives){
        return capture(world,wizard,lives,50000);
    }
    public static RetryState capture(CombatWorld world,boolean wizard,int lives,int threshold){
        RetryState s=new RetryState(wizard);s.nextLifeScore=s.checkpointLifeScore=threshold;s.lives=s.checkpointLives=lives;s.spell=world.selectedSpell;
        System.arraycopy(world.energy,0,s.energy,0,4);System.arraycopy(world.abilityLevels,0,s.abilities,0,4);return s;
    }
    /** Map-entry copy used by 0x417ef0 when it writes a password record. */
    /** 0x417d80 code 3: DAT_004a6a78 and DAT_004a89f8 both +1. */
    public void addLife(){lives++;checkpointLives++;}
    public int entryLives(){return checkpointLives;}
    public int entryEnergy(int channel){return energy[channel];}
    public int entryAbility(int channel){return abilities[channel];}
    public boolean canRetry(){return lives>0&&!terminalDeath;}
    /** EXE4157e8..415824: at most one award per global update. */
    public boolean awardScoreLife(int score){
        if(score<nextLifeScore)return false;
        if(lives<Integer.MAX_VALUE)lives++;
        nextLifeScore=nextLifeScore<100000?100000:nextLifeScore+100000;return true;
    }
    public void migrateRewardThreshold(int score){
        nextLifeScore=checkpointLifeScore=score<50000?50000:(score/100000+1)*100000;
    }
    private static boolean validThreshold(int value){return value==50000||value>=100000&&value<=100100000&&value%100000==0;}
    public void restoreInventory(CombatWorld world){
        if(!canRetry())throw new IllegalStateException("No spare lives");
        lives=--checkpointLives;nextLifeScore=checkpointLifeScore;terminalDeath=false;world.selectedSpell=spell;
        System.arraycopy(energy,0,world.energy,0,4);System.arraycopy(abilities,0,world.abilityLevels,0,4);
    }
    public byte[] bytes(){
        try{ByteArrayOutputStream b=new ByteArrayOutputStream();DataOutputStream out=new DataOutputStream(b);
            out.writeInt(lives);out.writeInt(checkpointLives);out.writeInt(spell);out.writeBoolean(wizard);
            for(int value:energy)out.writeInt(value);for(int value:abilities)out.writeByte(value);out.writeInt(nextLifeScore);out.writeInt(checkpointLifeScore);out.writeBoolean(terminalDeath);out.flush();return b.toByteArray();
        }catch(IOException impossible){throw new AssertionError(impossible);}
    }
    public static RetryState read(byte[] bytes)throws IOException{
        if(bytes==null||bytes.length!=BYTES&&bytes.length!=LEGACY_BYTES)throw new IOException("Nieprawidlowy punkt powrotu");
        DataInputStream in=new DataInputStream(new ByteArrayInputStream(bytes));int lives=in.readInt(),checkpoint=in.readInt(),spell=in.readInt();
        RetryState s=new RetryState(in.readBoolean());s.lives=lives;s.checkpointLives=checkpoint;s.spell=spell;
        for(int i=0;i<4;i++)s.energy[i]=in.readInt();for(int i=0;i<4;i++)s.abilities[i]=in.readUnsignedByte();
        if(bytes.length==BYTES){s.nextLifeScore=in.readInt();s.checkpointLifeScore=in.readInt();s.terminalDeath=in.readBoolean();}
        if(!validThreshold(s.nextLifeScore)||!validThreshold(s.checkpointLifeScore))throw new IOException("Nieprawidlowy prog dodatkowego zycia");
        if(lives< -1||checkpoint< -1||!CombatWorld.spellImplemented(spell)||s.abilities[spell%4]<spell/4+1)throw new IOException("Nieprawidlowe dane powrotu");
        for(int value:s.energy)if(value<0||value>100)throw new IOException("Nieprawidlowa energia punktu powrotu");return s;
    }
}
