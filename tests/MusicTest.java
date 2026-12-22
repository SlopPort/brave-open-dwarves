import java.io.*;
import java.util.zip.CRC32;
import org.braveopendwarves.data.*;

/** S-09..S-16: every track parses, renders the same samples each time and repeats where the game's own mpp.dll repeats it. */
public class MusicTest {
    static void check(boolean ok, String name) { if (!ok) throw new AssertionError(name); System.out.println("PASS " + name); }
    /** Track, song length in tenths of a second, checksum of the first 20 s at 44100 Hz. */
    static final Object[][] TRACKS = {
        {"boss_theme.it", 921, 0x30be0965L}, {"GNOM2.IT", 1036, 0x72bb0605L}, {"GNOM3.IT", 950, 0x970d5a95L}, {"GNOM7.IT", 1049, 0xa0f07826L}, {"GNOM8.IT", 870, 0xce9cd8faL}, {"GNOM9.IT", 1766, 0xc1feeabaL}, {"happy_end.it", 1163, 0x2b3a39c1L}};

    public static void main(String[] args) throws Exception {
        try (GogArchive archive = new GogArchive(new File(args[0]))) {
            for (Object[] t : TRACKS) {
                byte[] file = archive.read("Data/Music/" + t[0]);
                ItPlayer player = new ItPlayer(new ItModule(file), 44100, ItPlayer.ORIGINAL_GAIN);
                short[] block = new short[8820]; CRC32 crc = new CRC32(); int loop = -1, peak = 0;
                for (int i = 0; loop < 0 && i < 2000; i++) {
                    player.render(block, 0, 4410);
                    for (short v : block) { peak = Math.max(peak, Math.abs(v)); if (i < 200) { crc.update(v & 255); crc.update(v >> 8 & 255); } }
                    if (player.loops > 0) loop = i;
                }
                System.out.println(t[0] + " crc 0x" + Long.toHexString(crc.getValue()) + " peak " + peak);
                check(loop == (Integer) t[1], t[0] + " repeats after " + loop / 10f + " s");
                check(peak > 4000 && peak < 32767, t[0] + " is audible and does not clip");
                check(crc.getValue() == (Long) t[2], t[0] + " checksum");
                ItPlayer split = new ItPlayer(new ItModule(file), 44100, ItPlayer.ORIGINAL_GAIN), whole = new ItPlayer(new ItModule(file), 44100, ItPlayer.ORIGINAL_GAIN);
                short[] a = new short[20000], b = new short[20000]; whole.render(a, 0, 10000);
                for (int at = 0, n = 1; at < 10000; at += n, n = Math.min(10000 - at, n * 3 % 1000 + 1)) split.render(b, at * 2, Math.min(n, 10000 - at));
                check(java.util.Arrays.equals(a, b), t[0] + " does not depend on the block size");
                int rejected = 0;
                for (int cut = 0; cut < file.length; cut += file.length / 40) try { new ItModule(java.util.Arrays.copyOf(file, cut)); } catch (IOException e) { rejected++; }
                check(rejected == 40 || rejected == 41, t[0] + " cut short is rejected");
                java.util.Random random = new java.util.Random(7);
                for (int k = 0; k < 60; k++) {
                    byte[] bad = file.clone(); for (int j = 0; j < 20; j++) bad[random.nextInt(k % 2 == 0 ? 4000 : bad.length)] = (byte) random.nextInt();
                    try { ItPlayer p = new ItPlayer(new ItModule(bad), 44100, 1); for (int j = 0; j < 20; j++) p.render(block, 0, 4410); } catch (IOException expected) {}
                }
                System.out.println("PASS " + t[0] + " damaged files end in IOException or play");
            }
        }
        System.out.println("MUSIC TESTS PASSED");
    }
}
