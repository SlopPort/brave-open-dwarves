package org.braveopendwarves.data;
import java.io.IOException;

/** U-06, EXE 0x4107b0: 16-bit 555 pixels after an 18-byte header, bottom row first. The EXE checks nothing; the port refuses other kinds. */
public final class TgaImage {
    public final int width,height; public final int[] argb;
    private TgaImage(int w,int h,int[] p){width=w;height=h;argb=p;}
    public static TgaImage decode(byte[] b)throws IOException{
        if(b.length<18||b[0]!=0||b[1]!=0||b[2]!=2||b[16]!=16||(b[17]&0x30)!=0)throw new IOException("Nieobslugiwany TGA");
        int w=GogArchive.le16(b,12),h=GogArchive.le16(b,14);
        if(w<1||h<1||w>4096||h>4096||b.length<18+w*h*2)throw new IOException("Nieprawidlowe wymiary TGA");
        int[] pixels=new int[w*h];
        for(int y=0,at=18;y<h;y++)for(int x=0;x<w;x++,at+=2)pixels[(h-1-y)*w+x]=color(GogArchive.le16(b,at));
        return new TgaImage(w,h,pixels);
    }
    static int color(int v){int r=v>>10&31,g=v>>5&31,b=v&31;return 0xff000000|(r<<3|r>>2)<<16|(g<<3|g>>2)<<8|(b<<3|b>>2);}
}
