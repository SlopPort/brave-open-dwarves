import java.io.IOException;
import java.util.Arrays;
import org.braveopendwarves.data.*;

public final class NativePasswordTest {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    static void word(byte[] b,int p,int value){b[p]=(byte)value;b[p+1]=(byte)(value>>>8);}
    static void reject(byte[] b)throws Exception{boolean rejected=false;try{new NativePasswordSlots(b);}catch(IOException expected){rejected=true;}check(rejected,"malformed slot table rejected");}
    public static void main(String[] args)throws Exception{
        byte[] table=new byte[199980];word(table,16,1);word(table,18,9999);
        // Literal record layout from417f33..417fc4, deliberately not produced by the reader.
        byte[] record={(byte)0x85,0,30,0,25,50,75,100,1,2,3,4,1,0,0x39,0x30,11,22,33,44};
        System.arraycopy(record,0,table,40,20);
        NativePasswordSlots slots=new NativePasswordSlots(table);
        NativePasswordSlots.Slot slot=slots.find(12345);
        check(slot!=null&&slot.index==2&&slot.level==30&&slot.wizard&&slot.lives==5,"record offsets, character flag and lives");
        for(int i=0;i<4;i++)check(slot.energy(i)==25*(i+1)&&slot.ability(i)==i+1,"four native energy and ability fields");
        check(slot.levelIndex(Arrays.asList("Data/Levels/Level0001.dat","data\\levels\\level0030.dat"))==1,"validated start resolves map by number rather than assuming list index");
        boolean noMap=false;try{slot.levelIndex(java.util.Collections.<String>emptyList());}catch(IOException expected){noMap=true;}check(noMap,"unknown map rejected before session mutation");
        check(slots.nextSlot()==1&&slots.find(0)==null&&slots.find(-1)==null&&slots.find(65536)==null,"header and missing/invalid codes");
        check(Arrays.equals(slots.bytes(),table),"all reserved and disabled bytes preserved");
        table[40]=0;check(slots.find(12345).lives==5,"input mutation does not change parsed table");
        byte[] exported=slots.bytes();exported[40]=0;check(slots.find(12345).lives==5,"export mutation does not change parsed table");
        // Disabled duplicate is skipped; enabled duplicate follows native first-match ordering.
        byte[] duplicates=slots.bytes();System.arraycopy(record,0,duplicates,20,20);word(duplicates,32,0);
        check(new NativePasswordSlots(duplicates).find(12345).index==2,"inactive matching password skipped");
        word(duplicates,32,1);duplicates[20]=7;duplicates[24]=(byte)255;duplicates[28]=(byte)254;
        slot=new NativePasswordSlots(duplicates).find(12345);
        check(slot.index==1&&!slot.wizard&&slot.lives==7&&slot.energy(0)==255&&slot.ability(0)==254,"first match, warrior and unsigned bytes");
        boolean badEnergy=false;try{slot.levelIndex(Arrays.asList("Data/Levels/Level0030.dat"));}catch(IOException expected){badEnergy=true;}
        check(badEnergy,"raw unsigned energy above100 cannot become a playable start");
        byte[] locked=slots.bytes();locked[48]=0;NativePasswordSlots.Slot lockedSlot=new NativePasswordSlots(locked).find(12345);
        boolean badBase=false;try{lockedSlot.levelIndex(Arrays.asList("Data/Levels/Level0030.dat"));}catch(IOException expected){badBase=true;}
        check(badBase,"missing base ability rejected before session mutation");
        // Same number can denote a different checkpoint in another locally shuffled table.
        word(duplicates,22,40);check(new NativePasswordSlots(duplicates).find(12345).level==40&&slots.find(12345).level==30,"password meaning depends on its local slots table");
        reject(null);reject(new byte[0]);reject(Arrays.copyOf(table,table.length-1));reject(Arrays.copyOf(table,table.length+1));
        byte[] invalid=slots.bytes();word(invalid,18,9998);reject(invalid);
        invalid=slots.bytes();word(invalid,16,0);reject(invalid);word(invalid,16,9999);reject(invalid);
        if(args.length>0){
            java.io.File originalFile=new java.io.File(args[0]);byte[] before=java.nio.file.Files.readAllBytes(originalFile.toPath());
            NativePasswordSlots original=NativePasswordSlots.read(originalFile);
            byte[] originalBytes=original.bytes();int active=0,playable=0;
            java.util.ArrayList<String> campaignLevels=new java.util.ArrayList<String>();for(int n=1;n<=50;n++)campaignLevels.add(String.format(java.util.Locale.ROOT,"Data/Levels/Level%04d.dat",n));
            for(int i=0;i<9999;i++)if(GogArchive.le16(originalBytes,i*20+12)!=0){
                active++;int code=GogArchive.le16(originalBytes,i*20+14);
                NativePasswordSlots.Slot found=original.find(code);check(found!=null,"each enabled original code resolves");
                try{found.levelIndex(campaignLevels);playable++;}catch(IOException expected){ }
            }
            check(active>0&&playable>0,"local original save contains playable checkpoints");
            {java.io.File wcopy=java.io.File.createTempFile("bod-passwords",".sav");try{NativePasswordSlots wt=NativePasswordSlots.read(originalFile);int wslot=wt.nextSlot();int wcode=GogArchive.le16(wt.bytes(),wslot*20+14);CombatWorld ww=new CombatWorld(CombatTest.map());ww.energy[1]=40;RetryState wentry=RetryState.capture(ww,false,4);wt.create(17,wentry);wt.write(originalFile,wcopy);NativePasswordSlots wback=NativePasswordSlots.read(wcopy);NativePasswordSlots.Slot wr=wback.find(wcode);check(java.util.Arrays.equals(wback.bytes(),wt.bytes())&&wback.nextSlot()==(wslot+1==9999?1:wslot+1)&&wr!=null&&wr.index<=wslot&&GogArchive.le16(wback.bytes(),wslot*20+2)==17,"W-04 0x4184a0 write-wback round trip keeps every byte and the new record");byte[] wwrote=java.nio.file.Files.readAllBytes(wcopy.toPath());byte[] whead=java.util.Arrays.copyOf(before,256+20);check(java.util.Arrays.equals(java.util.Arrays.copyOf(wwrote,256+4),java.util.Arrays.copyOf(whead,256+4)),"header copied from the original");}finally{wcopy.delete();}}
            check(Arrays.equals(before,java.nio.file.Files.readAllBytes(originalFile.toPath())),"original save bytes unchanged");
            boolean dataProfileRejected=false;try(GogArchive wrong=new GogArchive(new java.io.File(args[0]))){ }catch(IOException expected){dataProfileRejected=true;}
            check(dataProfileRejected,"save profile does not loosen original game-data import");
            System.out.println("PASS local dwarves.sav: decoded slots="+9999+" enabled="+active+" playable="+playable+" next="+original.nextSlot()+", original left unchanged");
        }
        System.out.println("PASS native passwords: record offsets, local lookup, disabled/duplicate order, unsigned fields, byte preservation, corrupt headers and bounds");
    }
}
