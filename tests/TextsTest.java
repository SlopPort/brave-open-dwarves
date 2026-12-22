import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.regex.*;
import org.braveopendwarves.data.*;

/** M-06, M-07: every text of the port has both languages, and a slower game only takes fewer steps. */
public final class TextsTest {
    static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
    public static void main(String[] a)throws Exception{
        Pattern used=Pattern.compile("Texts\\.of\\(\"((?:[^\"\\\\]|\\\\.)*)\"\\)"),any=Pattern.compile("\"((?:[^\"\\\\]|\\\\.)*)\"");int count=0;
        for(File f:new File("android/src/org/braveopendwarves").listFiles()){
            if(!f.getName().endsWith(".java"))continue;
            String s=new String(Files.readAllBytes(f.toPath()),StandardCharsets.UTF_8);Matcher m=used.matcher(s);
            while(m.find()){count++;check(Texts.known(m.group(1).replace("\\n","\n")),f.getName()+": no English for "+m.group(1));}
            m=any.matcher(m.replaceAll(""));while(m.find())check(!m.group(1).matches("(?s).*[\u0105\u0107\u0119\u0142\u0144\u00f3\u015b\u017a\u017c\u0104\u0106\u0118\u0141\u0143\u00d3\u015a\u0179\u017b].*"),f.getName()+": Polish text without a translation: "+m.group(1));
        }
        check(count>60,"texts found: "+count);
        Texts.english=false;check(Texts.of("SKOK").equals("SKOK"),"Polish stays");
        Texts.english=true;check(Texts.of("SKOK").equals("JUMP")&&Texts.error("Nie udalo sie zapisac: x").equals("Saving failed: x"),"English");Texts.english=false;
        TouchControls t=new TouchControls();
        for(boolean mirrored:new boolean[]{false,true}){t.set(TouchControls.MAX_SIZE,100,mirrored);TouchControls.Button[] all=TouchControls.Button.values();
            for(int i=0;i<all.length;i++){float r=t.radius(all[i]);check(t.x(all[i])-r>=0&&t.x(all[i])+r<=960&&t.y(all[i])-r>=0&&t.y(all[i])+r<=540,all[i]+" stays on the screen");
                for(int k=i+1;k<all.length;k++)check(Math.hypot(t.x(all[i])-t.x(all[k]),t.y(all[i])-t.y(all[k]))>=(r+t.radius(all[k]))*.9,all[i]+" and "+all[k]+" do not overlap at the largest size");}}
        File save=File.createTempFile("speed",".bod",new File("build"));
        try(GogArchive archive=new GogArchive(new File(a[0]))){
            float[] walked=new float[2];
            for(int k=0;k<2;k++){GameSession s=new GameSession(archive,save,SessionTest.HOST);s.readOnly=true;s.load(0);s.combat.foes.clear();for(int i=0;i<60;i++)s.tick(1/60f);s.speed=k==0?1:.5f;s.right=true;float from=s.heroX;for(int i=0;i<30;i++)s.tick(1/60f);walked[k]=s.heroX-from;}
            check(Math.abs(walked[0]-2*walked[1])<8,"half speed walks half as far: "+walked[0]+" and "+walked[1]);
        }finally{save.delete();}
        System.out.println("Texts and accessibility tests passed: "+count+" texts");
    }
}
