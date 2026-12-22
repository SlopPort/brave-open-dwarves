package org.braveopendwarves.data;
import java.io.IOException;

/** U-01, U-02: the *.fnt files (34-byte header, 256 glyphs of 8x16 bits) and the text loop 0x43ee40. */
public final class BitmapFont {
    public static final int HEADER=34,GLYPH=16;
    private final byte[] data;
    private final int gap,line;
    private final int[] advance=new int[256];
    /** gap and extra are the values of 0x43edf0; a proportional font measures its glyphs like 0x43eb60. */
    public BitmapFont(byte[] file,boolean proportional,int gap,int extra)throws IOException{
        if(file.length!=HEADER+256*GLYPH)throw new IOException("Nieprawidlowy font");
        data=file.clone();this.gap=gap;line=16+extra;
        for(int c=0;c<256;c++){
            int first=8,end=0;
            for(int y=0;y<GLYPH;y++)for(int x=0;x<8;x++)if(bit(c,x,y)){first=Math.min(first,x);end=Math.max(end,x+1);}
            advance[c]=proportional?(end<=first?2:end-first):8;
        }
    }
    public boolean bit(int glyph,int x,int y){return (data[HEADER+glyph*GLYPH+y]>>(7-x)&1)!=0;}
    public int advance(int glyph){return advance[glyph]+gap;}
    public int lineHeight(){return line;}

    /** Draws into a w-wide ARGB picture, one line under another; "&lt;0xRRGGBB&gt;" changes the colour. */
    public void draw(int[] picture,int w,int x,int y,byte[] text,int color,int shadow){
        int h=picture.length/w,at=x;
        for(int i=0;i<text.length;i++){
            int c=text[i]&255;
            if(c==10){at=x;y+=line;continue;}
            if(c==13)continue;
            if(c=='<'&&i+2<text.length&&text[i+1]=='0'&&text[i+2]=='x'){
                int j=i+3,value=0;while(j<text.length&&Character.digit(text[j],16)>=0)value=value*16+Character.digit(text[j++],16);
                color=0xff000000|value&0xffffff;i=j;continue; // the closing bracket goes too
            }
            glyph(picture,w,h,at+1,y+1,c,shadow);glyph(picture,w,h,at,y,c,color);
            at+=advance(c);
        }
    }
    private void glyph(int[] picture,int w,int h,int x,int y,int c,int color){
        for(int r=0;r<GLYPH;r++)for(int k=0;k<8;k++)if(bit(c,k,r)&&x+k>=0&&x+k<w&&y+r>=0&&y+r<h)picture[(y+r)*w+x+k]=color;
    }
}
