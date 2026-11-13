package org.braveopendwarves.data;

import java.io.IOException;

/** Decoded "slots" resource of dwarves.sav; passwords refer to this local table.
 * EXE417ef0/4180b0/418270. Does not restore a port session or generate universal codes. */
public final class NativePasswordSlots {
    public static final int RECORD_BYTES=20, RECORD_COUNT=9999;
    private final byte[] data;
    public final int nextSlot;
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
        nextSlot=GogArchive.le16(slots,16);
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
    /** Reserved bytes and inactive slots are retained, including the local code permutation. */
    public byte[] bytes(){return data.clone();}
}
