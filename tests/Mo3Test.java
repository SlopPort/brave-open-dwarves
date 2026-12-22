import java.io.*;
import java.nio.file.*;
import java.util.*;
import org.braveopendwarves.data.*;

/** X-29, T-32: every MO3 song of the later games parses, sounds and ends; GNOM7 exists as IT and MO3 and must sound the same in both. */
public class Mo3Test {
    static void check(boolean ok, String name) { if (!ok) throw new AssertionError(name); }
    static short[] render(byte[] file, int seconds) throws IOException { short[] out = new short[44100 * 2 * seconds]; new ItPlayer(ItModule.read(file), 44100, ItPlayer.ORIGINAL_GAIN).render(out, 0, 44100 * seconds); return out; }

    public static void main(String[] args) throws Exception {
        List<File> songs = new ArrayList<File>();
        for (String game : new String[]{"treasures", "gold"}) { File[] all = new File(args[0], game + "/files/Data/Music").listFiles(); if (all != null) { Arrays.sort(all); for (File f : all) if (f.getName().endsWith(".mo3")) songs.add(f); } }
        if (songs.isEmpty()) { System.out.println("MO3 songs not present, not tested"); return; }
        short[] block = new short[8820]; Random random = new Random(3); int rejected = 0, played = 0;
        for (File f : songs) {
            byte[] file = Files.readAllBytes(f.toPath());
            ItPlayer player = new ItPlayer(ItModule.read(file), 44100, ItPlayer.ORIGINAL_GAIN); int peak = 0, tenths = 0; double power = 0;
            for (; player.loops == 0; tenths++) { check(tenths < 6000, f + " ends"); player.render(block, 0, 4410); for (short v : block) { peak = Math.max(peak, Math.abs(v)); power += v * (double) v; } }
            power = Math.sqrt(power / tenths / 8820);
            check(peak > 2000 && peak < 32767 && power > 300, f + " sounds and does not clip: " + peak + ", " + power);
            for (int cut = 0; cut < 12; cut++) try { ItModule.read(Arrays.copyOf(file, file.length * cut / 12)); check(false, "cut short is rejected " + cut); } catch (IOException e) { rejected++; }
            for (int k = 0; k < 12; k++) {
                byte[] bad = file.clone(); for (int j = 0; j < 6; j++) bad[4 + random.nextInt(k % 2 == 0 ? 3000 : bad.length - 4)] = (byte) random.nextInt();
                try { ItPlayer p = new ItPlayer(ItModule.read(bad), 44100, 1); for (int j = 0; j < 10; j++) p.render(block, 0, 4410); played++; } catch (IOException e) { rejected++; }
            }
        }
        String twin = args[0] + "/gold/files/Data/Music/GNOM7.mo3";
        if (new File(twin).isFile()) try (GogArchive one = new GogArchive(new File(args[1]))) {
            short[] a = render(one.read("Data/Music/GNOM7.IT"), 60), b = render(Files.readAllBytes(Paths.get(twin)), 60); double ab = 0, aa = 0, bb = 0;
            for (int i = 0; i < a.length; i++) { ab += a[i] * (double) b[i]; aa += a[i] * (double) a[i]; bb += b[i] * (double) b[i]; }
            double same = ab / Math.sqrt(aa * bb); check(same > .98 && Math.abs(Math.sqrt(bb / aa) - 1) < .03, "GNOM7 is the same song: " + same);
            System.out.printf(Locale.ROOT, "GNOM7 as IT and MO3: correlation %.4f%n", same);
        }
        for (int i = 0; i < 5; i++) check(songs.toString().contains(new File(MusicRules.song(i)).getName()), "song " + i);
        System.out.println("MO3 music: " + songs.size() + " songs, " + rejected + " damaged files rejected, " + played + " still play");
    }
}
