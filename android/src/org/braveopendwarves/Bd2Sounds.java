package org.braveopendwarves;

import android.media.SoundPool;
import android.os.SystemClock;
import java.io.*;
import java.util.*;
import org.braveopendwarves.data.*;

/** T-33: plays the OGG samples of Brave Dwarves 2. A sound whose copies are all playing is not started again (B0x4193b0). */
final class Bd2Sounds {
    private static final class Sample { int id; volatile boolean ready; long[] ends; int length; }
    private final Map<String,Sample> samples=new HashMap<String,Sample>();private final SoundPool pool=new SoundPool.Builder().setMaxStreams(16).build();private Bd2SoundTable table;private volatile boolean closed;int played;
    Bd2Sounds(){pool.setOnLoadCompleteListener((p,id,result)->{synchronized(samples){for(Sample s:samples.values())if(s.id==id)s.ready=result==0;}});}
    /** Copies the samples out of the archive; called on a worker thread. */
    void load(GogArchive archive,File cache)throws IOException{
        Bd2SoundTable t=new Bd2SoundTable(archive);
        for(Bd2SoundTable.Entry e:t.entries.values()){
            if(closed)return;byte[] b=archive.read(e.file);Sample s=new Sample();s.ends=new long[e.copies];try{s.length=Sound.length(b);}catch(IOException x){continue;}
            File f=new File(cache,"bd2-"+e.name.toLowerCase(Locale.ROOT)+".ogg");if(f.length()!=b.length)try(OutputStream o=new FileOutputStream(f)){o.write(b);}
            synchronized(samples){if(closed)return;s.id=pool.load(f.getPath(),1);samples.put(e.name.toLowerCase(Locale.ROOT),s);}
        }
        table=t;
    }
    /** Volume 0..1; place 0..1 from the left edge to the right one. */
    void play(String name,float volume,float place){
        if(name==null||closed)return;Sample s;synchronized(samples){s=samples.get(name.toLowerCase(Locale.ROOT));}if(s==null||!s.ready)return;long now=SystemClock.uptimeMillis();
        for(int i=0;i<s.ends.length;i++)if(s.ends[i]<=now){s.ends[i]=now+s.length;place=Math.max(0,Math.min(1,place));pool.play(s.id,volume*Math.min(1,2-2*place),volume*Math.min(1,2*place),1,0,1);played++;return;}
    }
    int loaded(){int n=0;synchronized(samples){for(Sample s:samples.values())if(s.ready)n++;}return n;}
    void pause(){pool.autoPause();}
    void close(){closed=true;synchronized(samples){pool.release();}}
}
