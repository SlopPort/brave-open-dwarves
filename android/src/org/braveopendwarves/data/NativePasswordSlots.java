package org.braveopendwarves.data;

import java.io.IOException;

/** Decoded "slots" resource of dwarves.sav; passwords refer to this local table.
 * EXE417ef0/4180b0/418270. Does not restore a port session or generate universal codes. */
public final class NativePasswordSlots {
    public static final int RECORD_BYTES=20, RECORD_COUNT=9999;
    private final byte[] data;
    public int nextSlot(){return GogArchive.le16(data,16);}
    public static final class Slot {
        public final int index,password,level,lives;
        public final boolean wizard;
        private final int[] energy,abilities;
        private Slot(byte[] data,int index){
            int p=index*RECORD_BYTES,flags=GogArchive.le16(data,p);
            this.index=index;password=GogArchive.le16(data,p+14);
            level=GogArchive.le16(data,p+2);lives=flags&127;wizard=(flags&128)!=0;
            energy=new int[4];abilities=new int[4];
            for(int i=0;i<4;i++){energy[i]=data[p+4+i]&255;abilities[i]=data[p+8+i]&255;}
        }
        /** Validate against the port's real level list before changing a live session. */
        public int levelIndex(java.util.List<String> levels)throws IOException{
            for(int value:energy)if(value>100)throw new IOException("Haslo zawiera nieprawidlowa energie");
            if(abilities[wizard?0:1]<1)throw new IOException("Haslo nie odblokowuje podstawowego ataku postaci");
            String expected=String.format(java.util.Locale.ROOT,"Data/Levels/Level%04d.dat",level);
            if(levels!=null)for(int i=0;i<levels.size();i++){
                String name=levels.get(i);
                if(name!=null&&name.replace('\\','/').equalsIgnoreCase(expected))return i;
            }
            throw new IOException("Brak mapy wymaganej przez haslo");
        }
        public int energy(int channel){return energy[channel];}
        public int ability(int channel){return abilities[channel];}
    }
    public static NativePasswordSlots read(java.io.File source)throws IOException{
        try(GogArchive archive=new GogArchive(source,true)){
            return new NativePasswordSlots(archive.read("slots"));
        }
    }
    public NativePasswordSlots(byte[] slots)throws IOException{
        if(slots==null||slots.length!=RECORD_BYTES*RECORD_COUNT)throw new IOException("Nieprawidlowy rozmiar tabeli oryginalnych hasel");
        if(GogArchive.le16(slots,18)!=RECORD_COUNT)throw new IOException("Nieprawidlowy licznik oryginalnych hasel");
        int nextSlot=GogArchive.le16(slots,16);
        if(nextSlot<1||nextSlot>=RECORD_COUNT)throw new IOException("Nieprawidlowy nastepny slot hasla");
        // Own the bytes: callers cannot change an already checked table.
        data=slots.clone();
    }
    /** Original lookup41812d..418153: first enabled record with matching unsigned word. */
    public Slot find(int password){
        if(password<0||password>65535)return null;
        for(int i=0;i<RECORD_COUNT;i++){
            int p=i*RECORD_BYTES;
            if(GogArchive.le16(data,p+12)!=0&&GogArchive.le16(data,p+14)==password)return new Slot(data,i);
        }
        return null;
    }
    /** W-04, EXE 0x417ef0 (item 34 and code "saveme"): fill slot nextSlot from the map-entry copy, mark it active, keep its stored password,
     * then nextSlot+1 (9999 wraps to 1). Byte fields keep the low 8 bits like the EXE byte stores. */
    public Slot create(int map,RetryState entry){
        int i=GogArchive.le16(data,16),p=i*RECORD_BYTES;
        word(p,(entry.entryLives()&0x7f)+(entry.wizard?0x80:0));word(p+2,map);
        for(int c=0;c<4;c++){data[p+4+c]=(byte)entry.entryEnergy(c);data[p+8+c]=(byte)entry.entryAbility(c);}
        word(p+12,1);
        int next=i+1;if(next==RECORD_COUNT)next=1;word(16,next);
        return new Slot(data,i);
    }
    /** W-04, EXE 0x4184a0: write the table back as a saved-games resource file. Header and directory record come from the
     * original copy; only the end offset, packed size and zlib data change. Written to a temporary file, checked by read(), then renamed. */
    public void write(java.io.File original,java.io.File target)throws IOException{
        read(original);byte[] old=new byte[(int)original.length()];try(java.io.DataInputStream in=new java.io.DataInputStream(new java.io.FileInputStream(original))){in.readFully(old);}
        java.util.zip.Deflater d=new java.util.zip.Deflater();java.io.ByteArrayOutputStream z=new java.io.ByteArrayOutputStream();
        try{d.setInput(data);d.finish();byte[] buf=new byte[8192];while(!d.finished())z.write(buf,0,d.deflate(buf));}finally{d.end();}
        byte[] packed=z.toByteArray();int nameEnd=256+22;while(old[nameEnd]!=0)nameEnd++;nameEnd++;
        byte[] out=new byte[nameEnd+packed.length+1];System.arraycopy(old,0,out,0,nameEnd);System.arraycopy(packed,0,out,nameEnd,packed.length);
        put32(out,256+8,out.length);put32(out,256+12,data.length);put32(out,256+16,packed.length);
        java.io.File tmp=new java.io.File(target.getPath()+".tmp");
        try(java.io.FileOutputStream f=new java.io.FileOutputStream(tmp)){f.write(out);}
        try{read(tmp);}catch(IOException e){tmp.delete();throw e;}
        if(!tmp.renameTo(target)){target.delete();if(!tmp.renameTo(target))throw new IOException("Nie mozna zapisac tabeli hasel");}
    }
    private static void put32(byte[] b,int p,int v){b[p]=(byte)v;b[p+1]=(byte)(v>>8);b[p+2]=(byte)(v>>16);b[p+3]=(byte)(v>>24);}
    private void word(int p,int v){data[p]=(byte)v;data[p+1]=(byte)(v>>8);}
    /** Reserved bytes and inactive slots are retained, including the local code permutation. */
    public byte[] bytes(){return data.clone();}
}
