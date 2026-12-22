import java.io.*;
import java.util.*;
import org.braveopendwarves.data.*;

/** R-03, R-04: a checkpoint of every version 1..28 on real maps, and every place a write can be interrupted. */
public final class MigrationTest {
    static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
    /** The file as the given version wrote it; field order from the git history of RunState. */
    static byte[] encode(RunState s,int v,CombatWorld world)throws IOException{
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();DataOutputStream o=new DataOutputStream(bytes);
        o.writeInt(0x424f4431);o.writeInt(v);o.writeUTF(s.levelName);o.writeUTF(s.digest);
        o.writeFloat(v<28?s.heroX-16:s.heroX);o.writeFloat(v<28?s.heroFeet-49:s.heroFeet);o.writeInt(v<6?5:s.health);o.writeInt(s.keys);o.writeInt(s.treasure);o.writeInt(s.kills);o.writeInt(s.facing);o.writeBoolean(s.wizard);
        o.writeInt(s.taken.length);for(boolean t:s.taken)o.writeBoolean(t);
        o.writeInt(s.foeX.length);for(int i=0;i<s.foeX.length;i++){o.writeFloat(s.foeX[i]);o.writeFloat(s.foeY[i]);o.writeInt(v<6?Math.min(s.foeHp[i],VitalStats.legacyHealth(world.foes.get(i).type)):s.foeHp[i]);o.writeInt(s.foeDirection[i]);}
        if(v>=2){o.writeInt(s.liftState.length);for(float[] l:s.liftState)for(float f:l)o.writeFloat(f);}
        if(v>=3)o.writeFloat(s.doorProgress);
        if(v>=4)for(int i=0;i<4;i++)o.writeFloat(v<6&&i==3?0:s.environment[i]);
        if(v>=5){o.writeInt(s.bankedScore);o.writeBoolean(s.completed);}
        if(v>=7)o.writeFloat(s.immunity);if(v>=8)o.writeFloat(s.webbed);
        if(v>=9)for(float[] m:s.foeMotion)for(float f:m)o.writeFloat(f);
        if(v>=10)for(int e:s.energy)o.writeInt(e);
        if(v>=11)o.writeFloat(s.energyClock);
        if(v>=12){for(int a:s.abilityLevels)o.writeByte(a);o.writeInt(s.selectedSpell);}
        if(v>=13){o.writeBoolean(s.climbing);o.writeBoolean(s.ground);o.writeFloat(s.rise);o.writeInt(s.hitStun);}
        if(v>=14){o.writeBoolean(s.combatTimers!=null);if(s.combatTimers!=null)for(float f:s.combatTimers)o.writeFloat(f);o.writeInt(s.bolts.length);for(float[] b:s.bolts)for(float f:b)o.writeFloat(f);}
        if(v>=15)for(float[] a:s.foeAi)for(float f:a)o.writeFloat(f);
        if(v>=16)o.writeFloat(s.contactClock);if(v>=17)o.writeInt(s.defeatScore);
        if(v>=18)for(int a:s.foeAnimation)o.writeByte(a);
        if(v>=20)for(int a:s.foeContact)o.writeByte(a);
        if(v>=25)o.writeFloat(s.foeFreezeTicks);
        if(v==26){o.writeInt(RetryState.LEGACY_BYTES);o.write(s.retryState,0,RetryState.LEGACY_BYTES);}
        else if(v>=27){o.writeInt(s.retryState.length);o.write(s.retryState);}
        return bytes.toByteArray();
    }
    static void put(File f,byte[] b)throws IOException{try(OutputStream o=new FileOutputStream(f)){o.write(b);}}
    static byte[] get(File f)throws IOException{return java.nio.file.Files.readAllBytes(f.toPath());}
    public static void main(String[] args)throws Exception{
        File dir=new File("build/migration");dir.mkdirs();for(File f:dir.listFiles())f.delete();File file=new File(dir,"run.bod");int restored=0;
        try(GogArchive archive=new GogArchive(new File(args[0]))){
            for(int map:new int[]{0,3,9,19,29,34,39,49})for(int hero=0;hero<2;hero++){
                GameSession s=new GameSession(archive,file,SessionTest.HOST);s.load(map);s.wizard=hero==0;
                if(hero==1){s.combat.abilityLevels[0]=0;s.combat.abilityLevels[1]=1;s.combat.selectedSpell=1;s.combat.energy[0]=0;s.combat.energy[1]=25;s.retryState=RetryState.capture(s.combat,false,3);}
                for(int i=0;i<40;i++)s.step();
                if(s.combat.health<=0)continue;
                s.save();check(s.error==null,"save "+s.error);byte[] now=get(file);RunState state=RunState.read(file);
                check(Arrays.equals(now,encode(state,28,s.combat)),"the test writer matches the current format on map "+(map+1));
                for(int v=1;v<=28;v++){
                    put(file,encode(state,v,s.combat));GameSession r=new GameSession(archive,file,SessionTest.HOST);
                    try{r.restore();}catch(IOException e){if(v==1&&s.lifts.lifts.size()>0&&e.getMessage().contains("rozpocznij mape ponownie"))continue; /* version 1 kept no lifts: a clear refusal */ throw new AssertionError("version "+v+" map "+(map+1)+": "+e.getMessage());}
                    check(r.selected==map&&Math.abs(r.heroX-s.heroX)<.01f&&Math.abs(r.heroFeet-s.heroFeet)<.01f&&r.wizard==s.wizard,"version "+v+" keeps map, place and hero");
                    for(int i=0;i<200;i++)r.step();check(r.error==null,"version "+v+" plays on: "+r.error);r.save();RunState.read(file);restored++;
                }
                for(int bad:new int[]{0,29,-1}){byte[] b=now.clone();b[4]=(byte)(bad>>24);b[5]=(byte)(bad>>16);b[6]=(byte)(bad>>8);b[7]=(byte)bad;put(file,b);try{RunState.read(file);throw new AssertionError("version "+bad+" accepted");}catch(IOException expected){}}
            }
            // R-04: what a crash or a full disk can leave behind.
            File tmp=new File(dir,"run.bod.tmp"),bak=new File(dir,"run.bod.bak");
            GameSession s=new GameSession(archive,file,SessionTest.HOST);s.load(0);file.delete();s.save();byte[] first=get(file);s.load(1);s.save();byte[] second=get(file);
            check(!tmp.exists()&&!bak.exists(),"a finished write leaves one file");
            put(tmp,Arrays.copyOf(second,50));put(file,first);check(RunState.read(file).levelName.contains("0001"),"half a .tmp is ignored");
            s.save();check(RunState.read(file).levelName.contains("0002")&&!tmp.exists(),"the next write replaces it");
            put(bak,first);file.delete();check(RunState.exists(file)&&RunState.read(file).levelName.contains("0001"),"between the renames the copy is read");
            s.save();check(RunState.read(file).levelName.contains("0002")&&!bak.exists(),"and the next write cleans up");
            put(bak,first);put(file,second);check(RunState.read(file).levelName.contains("0002"),"a leftover copy does not win over a good file");
            for(int n=0;n<second.length;n+=7){put(file,Arrays.copyOf(second,n));check(RunState.read(file).levelName.contains("0001"),"cut file of "+n+" bytes falls back to the copy");}
            bak.delete();try{RunState.read(file);throw new AssertionError("cut file accepted");}catch(IOException expected){}
            put(file,first);check(tmp.mkdir(),"block .tmp");s.error=null;s.save();check(s.error!=null&&Arrays.equals(first,get(file)),"a failed write reports it and keeps the old save");tmp.delete();
            s.readOnly=true;s.error=null;s.save();check(s.error==null&&Arrays.equals(first,get(file)),"exploring never touches the saved run");
        }
        for(File f:dir.listFiles())f.delete();
        System.out.println("Migration tests passed: "+restored+" restored checkpoints");
    }
}
