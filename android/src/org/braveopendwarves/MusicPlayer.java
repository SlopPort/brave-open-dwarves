package org.braveopendwarves;

import android.media.*;
import java.io.IOException;
import org.braveopendwarves.data.*;

/** S-17: streams the current IT or MO3 track from a background thread. All public calls come from the UI thread. */
final class MusicPlayer {
    static final int RATE=44100;
    private static final int FRAMES=1024;
    private final GogArchive archive;
    private Worker worker;
    /** Place in the list of songs; it goes on while the app lives, only the current worker moves it. */
    private static volatile int turn;
    private String track;
    private boolean paused;
    private float volume=1;

    MusicPlayer(GogArchive archive){this.archive=archive;}

    /** 0x424190: asking for the track that is already playing changes nothing. */
    void play(String name){
        if(name==null||name.equals(track))return;
        stop();track=name;worker=new Worker(name);worker.volume=volume;worker.paused=paused;worker.start();
    }
    void stop(){if(worker!=null){worker.end();worker=null;}track=null;}
    void setPaused(boolean value){paused=value;if(worker!=null)worker.setPaused(value);}
    void setVolume(float value){volume=value;if(worker!=null)worker.volume=value;}
    String track(){return track;}
    /** Frames handed to the device so far; for tests. */
    long framesWritten(){return worker==null?0:worker.written;}

    private final class Worker extends Thread {
        private final String name;
        private boolean ended;
        boolean paused;
        volatile float volume;
        volatile long written;
        Worker(String name){super("Music "+name);this.name=name;}
        synchronized void end(){ended=true;notifyAll();}
        synchronized void setPaused(boolean value){paused=value;notifyAll();}
        /** Waits while paused; false when the track must end. */
        private synchronized boolean ready(AudioTrack out)throws InterruptedException{
            if(paused&&!ended){out.pause();while(paused&&!ended)wait();if(!ended)out.play();}
            return !ended;
        }
        private ItPlayer load(String song)throws IOException{return new ItPlayer(ItModule.read(archive.read(song)),RATE,ItPlayer.ORIGINAL_GAIN);}
        @Override public void run(){
            android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_AUDIO);
            AudioTrack out=null;
            try{
                boolean list=name.equals(MusicRules.LIST);ItPlayer player=load(list?MusicRules.song(++turn):name);
                int bytes=Math.max(AudioTrack.getMinBufferSize(RATE,AudioFormat.CHANNEL_OUT_STEREO,AudioFormat.ENCODING_PCM_16BIT),FRAMES*4*4);
                out=new AudioTrack(AudioManager.STREAM_MUSIC,RATE,AudioFormat.CHANNEL_OUT_STEREO,AudioFormat.ENCODING_PCM_16BIT,bytes,AudioTrack.MODE_STREAM);
                if(out.getState()!=AudioTrack.STATE_INITIALIZED)throw new IOException("AudioTrack");
                out.play();
                short[] block=new short[FRAMES*2];float set=-1;
                while(ready(out)){
                    if(set!=volume)out.setVolume(set=volume);
                    player.render(block,0,FRAMES);if(list&&player.loops>0)player=load(MusicRules.song(++turn));
                    int n=out.write(block,0,block.length);if(n<0)throw new IOException("AudioTrack "+n);
                    written+=n/2;
                }
            }catch(IOException|RuntimeException e){android.util.Log.w("BraveOpenDwarves","Muzyka "+name+": "+e.getMessage()); // the game goes on without music
            }catch(InterruptedException ignored){
            }finally{if(out!=null){try{out.pause();out.flush();}catch(IllegalStateException ignored){}out.release();}}
        }
    }
}
