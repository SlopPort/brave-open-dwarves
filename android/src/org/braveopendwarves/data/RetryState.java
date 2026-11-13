package org.braveopendwarves.data;
import java.io.*;

/** Map-entry inventory copy: EXE412d47/4156f4/415735. Score is retained separately. */
public final class RetryState {
    public static final int BYTES=33;
    public int lives;
    private int checkpointLives,spell;
    public final boolean wizard;
    private final int[] energy=new int[4],abilities=new int[4];
    private RetryState(boolean wizard){this.wizard=wizard;}
    public static RetryState capture(CombatWorld world,boolean wizard,int lives){
        RetryState s=new RetryState(wizard);s.lives=s.checkpointLives=lives;s.spell=world.selectedSpell;
        System.arraycopy(world.energy,0,s.energy,0,4);System.arraycopy(world.abilityLevels,0,s.abilities,0,4);return s;
    }
    public boolean canRetry(){return lives>0;}
    public void restoreInventory(CombatWorld world){
        if(!canRetry())throw new IllegalStateException("No spare lives");
        lives=--checkpointLives;world.selectedSpell=spell;
        System.arraycopy(energy,0,world.energy,0,4);System.arraycopy(abilities,0,world.abilityLevels,0,4);
    }
    public byte[] bytes(){
        try{ByteArrayOutputStream b=new ByteArrayOutputStream();DataOutputStream out=new DataOutputStream(b);
            out.writeInt(lives);out.writeInt(checkpointLives);out.writeInt(spell);out.writeBoolean(wizard);
            for(int value:energy)out.writeInt(value);for(int value:abilities)out.writeByte(value);out.flush();return b.toByteArray();
        }catch(IOException impossible){throw new AssertionError(impossible);}
    }
    public static RetryState read(byte[] bytes)throws IOException{
        if(bytes==null||bytes.length!=BYTES)throw new IOException("Nieprawidlowy punkt powrotu");
        DataInputStream in=new DataInputStream(new ByteArrayInputStream(bytes));int lives=in.readInt(),checkpoint=in.readInt(),spell=in.readInt();
        RetryState s=new RetryState(in.readBoolean());s.lives=lives;s.checkpointLives=checkpoint;s.spell=spell;
        for(int i=0;i<4;i++)s.energy[i]=in.readInt();for(int i=0;i<4;i++)s.abilities[i]=in.readUnsignedByte();
        if(lives< -1||checkpoint< -1||!CombatWorld.spellImplemented(spell)||s.abilities[spell%4]<spell/4+1)throw new IOException("Nieprawidlowe dane powrotu");
        for(int value:s.energy)if(value<0||value>100)throw new IOException("Nieprawidlowa energia punktu powrotu");return s;
    }
}
