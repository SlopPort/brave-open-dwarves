package org.braveopendwarves.data;

import java.io.IOException;
import java.util.Arrays;

/** X-29: decoder of MPEG-1 and MPEG-2 Layer III with one channel, the form in which the MO3 files keep their samples (ISO 11172-3, 13818-3). */
public final class Mp3Sample {
    /** Code trees 1 2 3 5 6 7 8 9 10 11 12 13 15 16 24 and the first tree of fours: leaves from the 0 side on, each a depth ('0' + length) and a pair in hex. */
    private static final String[] TREES = {
        "311301210100",
        "622602512521520311301310100",
        "622602512521520310211201200",
        "833823732631713703730722612621602620311301310100",
        "733703623632630513531522502412421420301211310300",
        ":55:45:54:53935944925952815851905934850943933824842714741740804823832803713731730722612521602620411301310100",
        ";55;54:45953:35:44925952905815851934943950933824842814741804840823832813831803830622602620412421211301310200",
        "955945835853954905844825852815751734743850804724742733740614641623632513531603630522502412421420311301310300",
        ";77;67;76;57;75;66:47:74:56:65:37:73:46;55;54:63927972:64:07970962:45:35906:53:44817871936926:25:52915951:34:43816861860905950924942933904814841840823832803713731730722612621602620" +
        "411301310100",
        ":77:67:76:75:66:47:74;57;55:56:65937973946:45:54:35:53827872964907771817870836863860944925952905815762826806716761851834850943933824842814841804840723732613631703730622521412502520" +
        "311301310200",
        ":77:67976957975966947974965856837973955827872846864817871907970836863845854844906905726762761816860835853825852715751734743850804724742714633641623632740703630513531522412421502520" +
        "400311301310",
        "CfeCfcBfdAed@ff@ef@df@ee@cf@de@bf@fb@ce@dcAafAe9?ec?dd@fa@cd?be?eb?9f?f9?ea?bd?db?8f?f8?cc@ae@9e?8e@7f@7e>f7>da?ad?bc?cb?f6>6f>e8>5f>9d>d9>f5>e7>ac>bb>4f>f4?ca?e6>f3=3f>8d>d8=2f=f2" +
        ">6e>9c=0f>c9>5e=ab>7d>d7=4e>c8>d6=3e=b9>9b>aa<1f<f1<f0=ba=e5=e4=8c=6d=e3<e2=2e=0e<1e<e1=e0=5d=d5=7c=c7=4d=8b=b8=d4=9a=a9=6c<c6<3d=d3=7b<2d<d2<1d<b7=5c=c5=99=7a<c3=a7=97<4b;d1<0d<d0" +
        "<8a<a8<4c<c4<6b<b6;3c;2c;c2;5b<b5<89;1c;c1<98<0c;c0<b4<6a<a6<79;3b;b3<88<5a;2b<a5<69;a4<78<87;94<77<76:b2:1b:b1;0b;b0;96;4a;3a;a3;59;95:2a:a2:1a:a1;0a;68:a0;86;49:93;39;58;85;67:29" +
        ":92;57;75:38:83;66;47;74;56;65;73919991:09:90:48:84:72;46;64928982918:37:27917971:55:07:70:36:63:45:54:26:62:35881908980916961906960:53:44925952905815851934943950924942933814741804" +
        "840823832713731703730722612621602620411401310100",
        "=ff=ef=fe=df<ee=fd=cf=fc=de=ed=bf<fb=ce=ec<dd<af<fa<be<eb<cd<dc<9f<f9<ea<bd<db<8f<f8<cc<9e<e9<7f<f7<ad<da<bc<6f=ae=0f;cb;f6<8e<e8<5f<9d;f5;7e;e7;ac;ca;bb<d9<8d;4f;f4;3f;f3;d8;e6;2f" +
        ";f2<6e<f0;1f;f1;9c;c9;5e;ab;ba;e5;7d;d7;4e;e4;8c;c8;3e;6d;d6;e3;9b;b9;2e;aa;e2;1e;e1<0e<e0;5d;d5;7c;c7;4d;8b:d4;b8;9a;a9;6c;c6;3d:d3:d2;2d;0d:1d:7b:b7:d1;5c;d0:c5:8a:a8:4c:c4:6b:b6" +
        ";99;0c:3c:c3:7a:a7:a6;c0;0b9c2:2c:5b:b5:1c:89:98:c1:4b:b4:6a:3b:799b3:97:88:2b:5a9b2:a5:1b9b1:b0:69:96:4a:a4:78:87:3a9a395999592a9a291a9a1:0a:a0968986949994939993:77:09958985929967" +
        "976992891919990948984957975938983966947828882818881974908980956965937973946827872864817855871907970836863845854826862816906960835761853844725752715751805850734743724742733641714704" +
        "623632740703613631630522512521502520311401410300",
        ";ef;fe;df;fd;cf;fc;bf;fb:af;fa;9f;f9;f8:8f:7f:f7:6f:f68ff:5f:f594f9f49f39f0:3f@ceAecAdd?de?e9@ea@d9>ee?ed?eb>be>cd?dc?db>ae>cc?ad?da?7e?ac>ca?c9?7d>5e=bd8f292f90f81f8f1=9e>bc>cb>8e" +
        ">e8>9d>e7>bb>8d>d8>6e=e6=9c>ab>ba>e5>d7=4e>e4>8c=c8=3e=6d>d6>9b>b9>aa=e1=d4>b8>a9=7b>b7>d0<e3=0e=e0=5d=d5=7c=c7=4d=8b=9a=6c=c6=3d=5c=c5<0d=8a=a8=99=4c=b6=7a<3c=5b=89<1c<c0=98=79;e2" +
        "<2e<1e<d3<2d<d2<d1<3b=97=88;1d<c4<6b<c3<a7;2c<c2<b5<c1<0c<4b<b4<6a<a6;b3<5a<a5;2b;b2;1b;b1<0b<b0<69<96<4a<a4<78<87;a3<3a<59;2a<95<68;a1<86<77;94<49<57;67:a2:1a;0a;a0;39;93;58;85:29" +
        ":92;76;09:19:91;90;48;84;75;38;83;66;28:82;47;74:18:81:80;08;56:37:73;65;46:27:72;64;55:07917971:70:36:63:45:54:26962916961:06:60953:35:44925952851915905934943950924942933814841904" +
        "940823832713731803830722612621602620411401310100",
        "8ef8fe8df8fd8cf8fc8bf8fb7fa8af89f7f97f888f87f7f776f7f675f7f574f7f473f7f372f7f27f181f8f090f;ee;de;ed;ce;ec;dd;be;eb;cd;dc;ae;ea;bd;db;cc;9e;e9;ad;da;bc;cb;8e;e8;9d;d9;7e;e7;ac4ff;ca" +
        ";bb;8d;d8<0e<e0;0d:e6;6e;9c:c9:5e:ba:e5;ab;7d:d7:e4:8c:c8;4e;2e:3e:6d:d6:e3:9b:b9:aa:e2:1e:e1:5d:d5:7c:c7:4d:8b:b8:d4:9a:a9:6c:c6:3d:d3:2d:d2:1d:7b:b7:d1:5c:c5:8a:a8:99:4c:c4:6b:b6" +
        ";d0;0c:3c:c3:7a:a7:2c:c2:5b:b5:1c:89:98:c1:4b;c0;0b:3b;b0;0a:1a9b4:6a:a6:79:97;a0;09:909b3988:2b:5a9b2:a5:1b:b1:699969a4:4a:7898793a9a395999592a9a29a1968986977949994939993958985929" +
        "967976992919991948984957975938983966928982918947974981:08:80956965917:07:70873937927872846864855871836863845854826862816861906960835853844825852815905950751834843724742733714741804" +
        "840723732613631703730622512521602620411401410400",
        "60b60f60d60e60760550950650350a50c402401404408100"};
    /** Tree of each table number, -1 where none; and the extra bits of value 15. */
    private static final int[] TREE = {-1,0,1,2,-1,3,4,5,6,7,8,9,10,11,-1,12,13,13,13,13,13,13,13,13,14,14,14,14,14,14,14,14}, EXTRA = {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,2,3,4,6,8,10,13,4,5,6,7,8,9,11,13};
    /** First half of the synthesis window, times 65536. */
    private static final String WINDOW =
        "0,-1,-1,-1,-1,-1,-1,-2,-2,-2,-2,-3,-3,-4,-4,-5,-5,-6,-7,-7,-8,-9,-10,-11,-13,-14,-16,-17,-19,-21,-24,-26," +
        "-29,-31,-35,-38,-41,-45,-49,-53,-58,-63,-68,-73,-79,-85,-91,-97,-104,-111,-117,-125,-132,-139,-147,-154,-161,-169,-176,-183,-190,-196,-202,-208," +
        "213,218,222,225,227,228,228,227,224,221,215,208,200,189,177,163,146,127,106,83,57,29,-2,-36,-72,-111,-153,-197,-244,-294,-347,-401," +
        "-459,-519,-581,-645,-711,-779,-848,-919,-991,-1064,-1137,-1210,-1283,-1356,-1428,-1498,-1567,-1634,-1698,-1759,-1817,-1870,-1919,-1962,-2001,-2032,-2057,-2075,-2085,-2087,-2080,-2063," +
        "2037,2000,1952,1893,1822,1739,1644,1535,1414,1280,1131,970,794,605,402,185,-45,-288,-545,-814,-1095,-1388,-1692,-2006,-2330,-2663,-3004,-3351,-3705,-4063,-4425,-4788," +
        "-5153,-5517,-5879,-6237,-6589,-6935,-7271,-7597,-7910,-8209,-8491,-8755,-8998,-9219,-9416,-9585,-9727,-9838,-9916,-9959,-9966,-9935,-9863,-9750,-9592,-9389,-9139,-8840,-8492,-8092,-7640,-7134," +
        "6574,5959,5288,4561,3776,2935,2037,1082,70,-998,-2122,-3300,-4533,-5818,-7154,-8540,-9975,-11455,-12980,-14548,-16155,-17799,-19478,-21189,-22929,-24694,-26482,-28289,-30112,-31947,-33791,-35640," +
        "-37489,-39336,-41176,-43006,-44821,-46617,-48390,-50137,-51853,-53534,-55178,-56778,-58333,-59838,-61289,-62684,-64019,-65290,-66494,-67629,-68692,-69679,-70590,-71420,-72169,-72835,-73415,-73908,-74313,-74630,-74856,-74992," +
        "75038";
    private static final int[] RATE = {44100, 48000, 32000}, BITS1 = {0,32,40,48,56,64,80,96,112,128,160,192,224,256,320}, BITS2 = {0,8,16,24,32,40,48,56,64,80,96,112,128,144,160};
    private static final int[][] LONG = {
        {0,4,8,12,16,20,24,30,36,44,52,62,74,90,110,134,162,196,238,288,342,418,576}, {0,4,8,12,16,20,24,30,36,42,50,60,72,88,106,128,156,190,230,276,330,384,576}, {0,4,8,12,16,20,24,30,36,44,54,66,82,102,126,156,194,240,296,364,448,550,576},
        {0,6,12,18,24,30,36,44,54,66,80,96,116,140,168,200,238,284,336,396,464,522,576}, {0,6,12,18,24,30,36,44,54,66,80,96,114,136,162,194,232,278,332,394,464,540,576}, {0,6,12,18,24,30,36,44,54,66,80,96,116,140,168,200,238,284,336,396,464,522,576}};
    private static final int[][] SHORT = {
        {0,4,8,12,16,22,30,40,52,66,84,106,136,192}, {0,4,8,12,16,22,28,38,50,64,80,100,126,192}, {0,4,8,12,16,22,30,42,58,78,104,138,180,192},
        {0,4,8,12,18,24,32,42,56,74,100,132,174,192}, {0,4,8,12,18,26,36,48,62,80,104,136,180,192}, {0,4,8,12,18,26,36,48,62,80,104,134,174,192}};
    private static final int[] SLEN1 = {0,0,0,0,3,1,1,1,2,2,2,3,3,3,4,4}, SLEN2 = {0,1,2,3,0,1,2,3,1,2,3,1,2,3,2,3}, PRE = {0,0,0,0,0,0,0,0,0,0,0,1,1,1,1,2,2,3,3,3,2,0};
    /** MPEG-2 scale factor counts: [range][long, short, mixed]. */
    private static final int[][][] COUNTS = {{{6,5,5,5},{9,9,9,9},{6,9,9,9}}, {{6,5,7,3},{9,9,12,6},{6,9,12,6}}, {{11,10,0,0},{18,18,0,0},{15,18,0,0}}};

    private static final int[][] NODES = new int[TREES.length][];
    private static final float[] D = new float[512], POWER = new float[8207], CS = new float[8], CA = new float[8];
    private static final float[][] MATRIX = new float[64][32], WINDOWS = new float[4][36], COS36 = new float[36][18], COS12 = new float[12][6];
    static {
        for (int t = 0; t < TREES.length; t++) {
            String s = TREES[t]; int[] n = new int[s.length() / 3 * 2 + 2]; int used = 2; int[] path = new int[32]; int depth = 0; // node pair: value >= 0 next pair, < 0 leaf ~v
            int[] bit = new int[32];
            for (int i = 0; i < s.length(); i += 3) {
                int length = s.charAt(i) - 48, value = Integer.parseInt(s.substring(i + 1, i + 3), 16);
                while (depth < length - 1) { n[path[depth] + bit[depth]] = used; path[++depth] = used; bit[depth] = 0; used += 2; }
                n[path[depth] + bit[depth]] = ~value;
                while (depth > 0 && bit[depth] == 1) depth--;
                bit[depth] = 1;
            }
            NODES[t] = n;
        }
        String[] w = WINDOW.split(",");
        for (int i = 0; i <= 256; i++) { D[i] = Integer.parseInt(w[i]) / 65536f; if (i > 0 && i < 256) D[512 - i] = (i & 63) == 0 ? D[i] : -D[i]; }
        for (int i = 0; i < POWER.length; i++) POWER[i] = (float) StrictMath.pow(i, 4 / 3.0);
        double[] c = {-.6, -.535, -.33, -.185, -.095, -.041, -.0142, -.0037};
        for (int i = 0; i < 8; i++) { CS[i] = (float) (1 / Math.sqrt(1 + c[i] * c[i])); CA[i] = (float) (c[i] / Math.sqrt(1 + c[i] * c[i])); }
        for (int i = 0; i < 64; i++) for (int k = 0; k < 32; k++) MATRIX[i][k] = (float) StrictMath.cos((16 + i) * (2 * k + 1) * Math.PI / 64);
        for (int i = 0; i < 36; i++) for (int k = 0; k < 18; k++) COS36[i][k] = (float) StrictMath.cos(Math.PI / 72 * (2 * i + 19) * (2 * k + 1));
        for (int i = 0; i < 12; i++) for (int k = 0; k < 6; k++) COS12[i][k] = (float) StrictMath.cos(Math.PI / 24 * (2 * i + 7) * (2 * k + 1));
        for (int i = 0; i < 36; i++) {
            double full = StrictMath.sin(Math.PI / 36 * (i + .5));
            WINDOWS[0][i] = (float) full;
            WINDOWS[1][i] = (float) (i < 18 ? full : i < 24 ? 1 : i < 30 ? StrictMath.sin(Math.PI / 12 * (i - 18 + .5)) : 0);
            WINDOWS[3][i] = (float) (i < 6 ? 0 : i < 12 ? StrictMath.sin(Math.PI / 12 * (i - 6 + .5)) : i < 18 ? 1 : full);
            if (i < 12) WINDOWS[2][i] = (float) StrictMath.sin(Math.PI / 12 * (i + .5));
        }
    }

    private final byte[] in, reservoir = new byte[4096];
    private int kept, bit;
    private byte[] main;
    private final float[] lines = new float[576], held = new float[576], bands = new float[576], v = new float[1024], block = new float[36], sorted = new float[576];
    private final int[] scale = new int[39 + 3], packed = new int[576];
    private int turn;
    private short[] out = new short[0];
    private int made;

    private Mp3Sample(byte[] in) { this.in = in; }

    /** All samples of the stream, with the silence that coder and decoder put in front. */
    public static short[] decode(byte[] in) throws IOException {
        Mp3Sample d = new Mp3Sample(in);
        for (int p = 0; p + 4 <= in.length; ) { int size = d.frame(p); if (size == 0) break; p += size; }
        return Arrays.copyOf(d.out, d.made);
    }

    private int bits(byte[] b, int count) {
        int r = 0;
        for (; count > 0; ) { int at = bit >> 3, free = 8 - (bit & 7), take = Math.min(free, count); int x = at < b.length ? b[at] & 255 : 0; r = r << take | x >> free - take & (1 << take) - 1; bit += take; count -= take; }
        return r;
    }

    private int frame(int p) throws IOException {
        int head = (in[p] & 255) << 24 | (in[p + 1] & 255) << 16 | (in[p + 2] & 255) << 8 | in[p + 3] & 255;
        if (head >>> 21 != 0x7ff) return 0;
        int version = head >> 19 & 3, rate = head >> 10 & 3, code = head >> 12 & 15;
        if (version < 2 || (head >> 17 & 3) != 1 || rate == 3 || code == 0 || code == 15 || (head >> 6 & 3) != 3) throw new IOException("Nieobslugiwany MP3");
        boolean half = version == 2;
        int size = (half ? 72 : 144) * (half ? BITS2 : BITS1)[code] * 1000 / (RATE[rate] >> (half ? 1 : 0)) + (head >> 9 & 1);
        int table = rate + (half ? 3 : 0), start = p + 4 + ((head & 0x10000) == 0 ? 2 : 0), side = half ? 9 : 17, end = Math.min(in.length, p + size), granules = half ? 1 : 2;
        if (start + side > end) return 0;
        bit = start * 8;
        int back = bits(in, half ? 8 : 9); bits(in, half ? 1 : 5);
        int share = half ? 0 : bits(in, 4);
        int[][] g = new int[granules][];
        for (int i = 0; i < granules; i++) {
            int[] s = g[i] = new int[16]; // length, pairs, gain, scale code, type, mixed, tables 3, sub gains 3, regions 2, preflag, scale and count table
            s[0] = bits(in, 12); s[1] = bits(in, 9); s[2] = bits(in, 8); s[3] = bits(in, half ? 9 : 4);
            if (bits(in, 1) != 0) {
                s[4] = bits(in, 2); s[5] = bits(in, 1); s[6] = bits(in, 5); s[7] = bits(in, 5); for (int k = 0; k < 3; k++) s[9 + k] = bits(in, 3);
                s[12] = s[4] == 2 ? 36 : LONG[table][8]; s[13] = 576;
            } else {
                for (int k = 0; k < 3; k++) s[6 + k] = bits(in, 5);
                int a = bits(in, 4), b = bits(in, 3); s[12] = LONG[table][Math.min(22, a + 1)]; s[13] = LONG[table][Math.min(22, a + b + 2)];
            }
            s[14] = half ? 0 : bits(in, 1); s[15] = bits(in, 2);
        }
        int data = start + side;
        main = new byte[Math.min(back, kept) + end - data];
        int from = Math.min(back, kept);
        System.arraycopy(reservoir, kept - from, main, 0, from); System.arraycopy(in, data, main, from, end - data);
        boolean whole = back <= kept;
        int keep = Math.min(511, kept + end - data), old = Math.max(0, keep - (end - data));
        System.arraycopy(reservoir, kept - old, reservoir, 0, old); System.arraycopy(in, end - (keep - old), reservoir, old, keep - old); kept = keep;
        bit = 0;
        for (int i = 0; i < granules; i++) {
            int stop = bit + g[i][0];
            Arrays.fill(lines, 0);
            if (whole && stop <= main.length * 8) { factors(g[i], half, i == 1 ? share : 0); spectrum(g[i], stop, table); }
            bit = stop;
            transform(g[i]);
        }
        return size;
    }

    private void factors(int[] s, boolean half, int share) {
        boolean small = s[4] == 2, mixed = small && s[5] != 0; int at = 0;
        if (!half) {
            int a = SLEN1[s[3]], b = SLEN2[s[3]];
            if (small) { int first = mixed ? 17 : 18; for (; at < first; at++) scale[at] = bits(main, a); for (int k = 0; k < 18; k++) scale[at++] = bits(main, b); }
            else for (int k = 0; k < 21; k++) { int group = k < 6 ? 8 : k < 11 ? 4 : k < 16 ? 2 : 1; if ((share & group) == 0) scale[k] = bits(main, k < 11 ? a : b); at = 21; }
        } else {
            int c = s[3], kind; int[] size = new int[4];
            if (c < 400) { size[0] = (c >> 4) / 5; size[1] = (c >> 4) % 5; size[2] = c >> 2 & 3; size[3] = c & 3; kind = 0; }
            else if (c < 500) { c -= 400; size[0] = (c >> 2) / 5; size[1] = (c >> 2) % 5; size[2] = c & 3; kind = 1; }
            else { c -= 500; size[0] = c / 3; size[1] = c % 3; kind = 2; s[14] = 1; }
            int[] count = COUNTS[kind][small ? mixed ? 2 : 1 : 0];
            for (int i = 0; i < 4; i++) for (int k = 0; k < count[i]; k++) scale[at++] = bits(main, size[i]);
        }
        while (at < scale.length) scale[at++] = 0;
    }

    private int leaf(int tree) { int[] n = NODES[tree]; int at = 0; do at = n[at + bits(main, 1)]; while (at > 0); return ~at; }

    private void spectrum(int[] s, int stop, int table) {
        Arrays.fill(packed, 0);
        int n = 0, large = Math.min(576, s[1] * 2);
        for (; n < large; n += 2) {
            int t = s[n < s[12] ? 6 : n < s[13] ? 7 : 8], tree = TREE[t];
            if (tree < 0) continue;
            int pair = leaf(tree), x = pair >> 4, y = pair & 15;
            if (x == 15 && EXTRA[t] > 0) x += bits(main, EXTRA[t]);
            if (x != 0 && bits(main, 1) != 0) x = -x;
            if (y == 15 && EXTRA[t] > 0) y += bits(main, EXTRA[t]);
            if (y != 0 && bits(main, 1) != 0) y = -y;
            packed[n] = x; packed[n + 1] = y;
        }
        while (n + 4 <= 576 && bit < stop) {
            int four = (s[15] & 1) != 0 ? 15 - bits(main, 4) : leaf(15);
            for (int k = 0; k < 4; k++) packed[n + k] = (four >> 3 - k & 1) == 0 ? 0 : bits(main, 1) != 0 ? -1 : 1;
            if (bit > stop) { for (int k = 0; k < 4; k++) packed[n + k] = 0; break; }
            n += 4;
        }
        double step = (s[15] & 2) != 0 ? 1 : .5; boolean small = s[4] == 2; int limit = small ? s[5] != 0 ? 36 : 0 : 576, used = 0;
        for (int b = 0; b < 22 && LONG[table][b] < limit; b++, used++)
            level(LONG[table][b], LONG[table][b + 1], 1, LONG[table][b], (s[2] - 210) / 4.0 - step * ((b < 21 ? scale[b] : 0) + (s[14] != 0 ? PRE[b] : 0)));
        if (!small) return;
        int first = limit == 0 ? 0 : 3; int[] edge = SHORT[table];
        for (int b = first; b < 13; b++) for (int w = 0; w < 3; w++) {
            int width = edge[b + 1] - edge[b], from = edge[b] * 3 + w * width;
            level(from, from + width, 3, edge[b] * 3 + w, (s[2] - 210 - 8 * s[9 + w]) / 4.0 - step * (b < 12 ? scale[used + (b - first) * 3 + w] : 0));
        }
    }
    /** Values to amplitudes; a step of 3 weaves the three short windows together. */
    private void level(int from, int to, int stride, int target, double exponent) {
        float gain = (float) (StrictMath.pow(2, exponent) * 32768);
        for (int i = from; i < to; i++, target += stride) { int x = packed[i]; if (x != 0) lines[target] = x > 0 ? POWER[x] * gain : -POWER[-x] * gain; }
    }

    private void transform(int[] s) {
        int type = s[4], plain = type == 2 ? s[5] != 0 ? 2 : 0 : 32;
        for (int b = 1; b < plain; b++) for (int i = 0; i < 8; i++) { int u = b * 18 - 1 - i, d = b * 18 + i; float a = lines[u], c = lines[d]; lines[u] = a * CS[i] - c * CA[i]; lines[d] = c * CS[i] + a * CA[i]; }
        for (int b = 0; b < 32; b++) {
            int at = b * 18; Arrays.fill(block, 0);
            boolean silent = true; for (int i = 0; i < 18 && silent; i++) silent = lines[at + i] == 0;
            if (silent) {
            } else if (type == 2 && b >= plain) {
                for (int w = 0; w < 3; w++) for (int i = 0; i < 12; i++) { float sum = 0; for (int k = 0; k < 6; k++) sum += lines[at + k * 3 + w] * COS12[i][k]; block[6 + w * 6 + i] += sum * WINDOWS[2][i]; }
            } else {
                float[] window = WINDOWS[type == 2 || b < 2 && s[5] != 0 ? 0 : type];
                for (int i = 0; i < 36; i++) { float sum = 0; float[] c = COS36[i]; for (int k = 0; k < 18; k++) sum += lines[at + k] * c[k]; block[i] = sum * window[i]; }
            }
            for (int i = 0; i < 18; i++) { float x = block[i] + held[at + i]; bands[i * 32 + b] = (b & i & 1) != 0 ? -x : x; held[at + i] = block[18 + i]; }
        }
        if (made + 576 > out.length) out = Arrays.copyOf(out, Math.max(4608, out.length * 2));
        for (int slot = 0; slot < 18; slot++) {
            turn = turn - 64 & 1023;
            for (int i = 0; i < 64; i++) { float sum = 0; float[] m = MATRIX[i]; for (int k = 0; k < 32; k++) sum += m[k] * bands[slot * 32 + k]; v[turn + i] = sum; }
            for (int j = 0; j < 32; j++) {
                float sum = 0;
                for (int i = 0; i < 8; i++) sum += v[turn + i * 128 + j & 1023] * D[i * 64 + j] + v[turn + i * 128 + 96 + j & 1023] * D[i * 64 + 32 + j];
                int r = Math.round(sum); out[made++] = (short) (r > 32767 ? 32767 : r < -32768 ? -32768 : r);
            }
        }
    }
}
