package org.braveopendwarves.data;

import java.io.IOException;

/** W-13, EXE 0x4172c0: Data/LevelType<theme>.ini, [Level type] keys read with GetPrivateProfile defaults.
 * Blocks/Animate/Palette name the graphics, "Optimizer index" defaults to 1, "Lifts" 0 removes every lift (0x414750),
 * "Jump in lift" (default 0) lets the hero jump while standing on a lift (0x40a5d0, 0x40c430). */
public final class LevelType {
    public final String blocks, animate, palette;
    public final int optimizerIndex, lifts;
    public final boolean jumpInLift;
    private LevelType(String text){
        blocks=value(text,"Blocks file","");animate=value(text,"Animate file","");palette=value(text,"Palette","");
        optimizerIndex=number(text,"Optimizer index",1);lifts=number(text,"Lifts",0);jumpInLift=number(text,"Jump in lift",0)!=0;
    }
    public static LevelType parse(String text){return new LevelType(text==null?"":text);}
    public static LevelType read(GogArchive archive,int theme){
        try{return parse(new String(archive.read("Data/LevelType"+theme+".ini"),"ISO-8859-1"));}catch(IOException e){return parse("");}
    }
    private static String value(String text,String key,String fallback){
        boolean section=false;
        for(String raw:text.replace("\r","").split("\n")){String line=raw.trim();
            if(line.startsWith("[")){section=line.equalsIgnoreCase("[Level type]");continue;}
            int eq=line.indexOf('=');if(section&&eq>0&&line.substring(0,eq).trim().equalsIgnoreCase(key))return line.substring(eq+1).trim();}
        return fallback;
    }
    /** GetPrivateProfileInt: leading decimal digits, otherwise the default. */
    private static int number(String text,String key,int fallback){
        String v=value(text,key,null);if(v==null)return fallback;int n=0,i=0;boolean neg=v.startsWith("-");if(neg)i=1;
        if(i>=v.length()||!Character.isDigit(v.charAt(i)))return v.isEmpty()?fallback:0;
        while(i<v.length()&&Character.isDigit(v.charAt(i)))n=n*10+(v.charAt(i++)-'0');return neg?-n:n;
    }
}
