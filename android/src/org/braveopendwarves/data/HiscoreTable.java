package org.braveopendwarves.data;

/** W-17: hiscore.dat from EXE 0x429730 (load, insert) and 0x429ed0 (name entry, save).
 * Exactly 240 bytes: 10 records of 0x18 bytes, name NUL-terminated at +0 (typed names stop at 10 chars), score int32 LE at +0x14.
 * Any other size is replaced by 10 x "Noname" with scores 100, 90, ..., 10. */
public final class HiscoreTable {
    public static final int ENTRIES=10, RECORD=0x18, SIZE=ENTRIES*RECORD, NAME_LIMIT=10, SCORE_OFFSET=0x14;
    private final byte[] data=new byte[SIZE];

    public HiscoreTable(byte[] file){
        if(file!=null&&file.length==SIZE)System.arraycopy(file,0,data,0,SIZE);
        else for(int i=0;i<ENTRIES;i++){setName(i,"Noname");setScore(i,100-10*i);}
    }
    public String name(int i){int p=i*RECORD,n=0;while(n<SCORE_OFFSET&&data[p+n]!=0)n++;return new String(data,p,n,java.nio.charset.StandardCharsets.ISO_8859_1);}
    public int score(int i){int p=i*RECORD+SCORE_OFFSET;return (data[p]&255)|(data[p+1]&255)<<8|(data[p+2]&255)<<16|data[p+3]<<24;}
    private void setScore(int i,int v){int p=i*RECORD+SCORE_OFFSET;data[p]=(byte)v;data[p+1]=(byte)(v>>8);data[p+2]=(byte)(v>>16);data[p+3]=(byte)(v>>24);}
    /** Like 0x429ed0: printable characters only, at most 10. */
    public void setName(int i,String name){int p=i*RECORD;for(int k=0;k<SCORE_OFFSET;k++)data[p+k]=0;int n=0;for(char c:name.toCharArray()){if(n>=NAME_LIMIT)break;if(c>0x1f&&c<256)data[p+n++]=(byte)c;}}
    /** 0x429730: the first record whose score is lower than the new one takes it with an empty name; later records move down and the last drops. Returns the rank or -1. */
    public int insert(int score){
        int rank=0;while(rank<ENTRIES&&score(rank)>=score)rank++;
        if(rank==ENTRIES)return -1;
        System.arraycopy(data,rank*RECORD,data,(rank+1)*RECORD,(ENTRIES-1-rank)*RECORD);
        for(int k=0;k<RECORD;k++)data[rank*RECORD+k]=0;
        setScore(rank,score);return rank;
    }
    public byte[] bytes(){return data.clone();}
}
