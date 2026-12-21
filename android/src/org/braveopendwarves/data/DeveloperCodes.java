package org.braveopendwarves.data;

/** W-20, EXE 0x417c10: typed characters go into a 256 byte ring; after each one the newest characters are compared,
 * case-insensitively, with the codes in table 0x49ec74. The first match is applied through 0x417d80. */
public final class DeveloperCodes {
    public static final String[] CODES={"gameovergamez","sesam","saveme","justonelife"};
    private final char[] ring=new char[256];
    private int length;
    /** Returns the matched code index, or -1. */
    public int type(char c){
        ring[length%ring.length]=c;length++;
        for(int i=0;i<CODES.length;i++){String code=CODES[i];int n=code.length();if(length<n)continue;
            boolean same=true;for(int k=0;k<n&&same;k++)same=Character.toLowerCase(ring[(length-n+k)%ring.length])==code.charAt(k);
            if(same)return i;}
        return -1;
    }
}
