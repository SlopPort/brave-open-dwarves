package org.braveopendwarves;

import android.graphics.*;
import java.io.IOException;
import java.util.HashMap;
import org.braveopendwarves.data.*;

/** X-05, X-14: heroes, creatures and shots of Back for Treasures, drawn from separate BMP files named by animation texts. */
final class ScriptSprites {
    private final GogArchive archive;
    private final HashMap<String,SpriteScript> scripts=new HashMap<String,SpriteScript>();
    private final HashMap<String,Bitmap> pictures=new HashMap<String,Bitmap>();
    private final Paint paint=new Paint(0);
    private final Rect source=new Rect(),target=new Rect();
    ScriptSprites(GogArchive archive){this.archive=archive;}

    private SpriteScript script(String name)throws IOException{SpriteScript s=scripts.get(name);if(s==null)scripts.put(name,s=new SpriteScript(archive.read(name)));return s;}
    private Bitmap picture(String name)throws IOException{
        Bitmap b=pictures.get(name);if(b!=null)return b;
        BmpImage i=BmpImage.decode(archive.read(name),true);b=Bitmap.createBitmap(i.argb,i.width,i.height,Bitmap.Config.ARGB_8888);pictures.put(name,b);return b;
    }
    /** Reads every picture an actor or shot can need, so that the game does not stop for one. */
    void prepare(String text)throws IOException{
        String folder=text.substring(0,text.lastIndexOf('/')+1);
        for(SpriteScript.Animation a:script(text).animations.values())for(SpriteScript.Frame f:a.frames)for(int d=0;d<2;d++)picture(folder+SpriteScript.picture(f,d).file+".bmp");
    }
    /** Draws the frame shown at the given time; anchored by its bottom (feet - 5, T0x40fca0) or by its centre. */
    private void draw(Canvas c,String text,String name,float seconds,boolean loop,boolean right,float x,float y,boolean centred)throws IOException{
        SpriteScript s=script(text);SpriteScript.Animation a=s.animation(name);if(a==null||a.frames.isEmpty())return;
        int at=Math.max(0,(int)(seconds*1000));if(a.length>0&&loop)at%=a.length;
        SpriteScript.Frame frame=a.frames.get(a.frames.size()-1);for(SpriteScript.Frame f:a.frames){if(at<f.delay){frame=f;break;}at-=f.delay;}
        SpriteScript.Picture p=SpriteScript.picture(frame,right?1:0);Bitmap b=picture(text.substring(0,text.lastIndexOf('/')+1)+p.file+".bmp");
        int w=b.getWidth(),h=b.getHeight(),left=Math.round(x)-s.width/2,top=centred?Math.round(y)-s.height/2:Math.round(y)-5-s.height;
        source.set(0,0,w,h);target.set(left,top,left+w,top+h);
        if(p.flipX||p.flipY){c.save();c.scale(p.flipX?-1:1,p.flipY?-1:1,left+s.width/2f,top+s.height/2f);c.drawBitmap(b,source,target,paint);c.restore();}
        else c.drawBitmap(b,source,target,paint);
    }
    void foe(Canvas c,CombatWorld.Foe f)throws IOException{
        boolean boss=f.type>=8;if(f.hp<=0&&!boss)return;
        String text=GameKind.actorFolder(f.type)+"creature.ini",name="GO";float time=f.animClock;boolean loop=true;
        if(f.hp<=0){name="DEAD";loop=false;}
        else if(f.hiddenTime>0){if(boss)name="DEAD";else{name="BORN";time=OriginalClock.seconds(f.game.hiddenTicks(f.type))-f.hiddenTime;}loop=false;}
        else if(f.type==3&&f.asleep)name="Stay";
        else if(f.attackTime>0&&f.type!=5||f.attackTime>0&&f.type==5){name=f.type>=10?"CAST":"FIRE";time=OriginalClock.seconds(f.game.attackTicks(f.type))-f.attackTime;loop=f.type==5;}
        else if(f.pauseTime>0){name="LOOK";time=OriginalClock.seconds(f.game.pauseTicks())-f.pauseTime;}
        else if(f.type>=10&&f.vy>0)name="FALL";
        draw(c,text,name,time,loop,f.direction>0,f.center(),f.y+f.height()-1,false);
    }
    void shot(Canvas c,CombatWorld.Bolt b)throws IOException{
        String text=GameKind.shotScript(b.kind);if(text==null)return;
        boolean right=b.speed>0||b.speed==0&&(b.kind==11||b.kind==16?b.variant>0:b.angle>0);
        draw(c,text,b.kind==9?"GO"+(b.variant+1):b.kind==21?"GO"+heading(b):"GO",b.age,true,right,b.x,b.y,true);
    }
    /** Eighth of a turn of a homing star: 1 is up, then clockwise, as in the direction tables. */
    private static int heading(CombatWorld.Bolt b){return Math.floorMod((int)Math.round(Math.atan2(b.speed,-b.verticalSpeed)*4/Math.PI),8)+1;}
    /** walked is the time spent walking or climbing. */
    void hero(Canvas c,GameSession s,float x,float feet)throws IOException{
        int state=s.actorState();if(state==4)return; // T0x40fca0 leaves out an actor in state 4
        String text=GameKind.actorFolder(s.wizard?1:7)+"creature.ini",name;float time=s.time;boolean loop=true,attack=s.frames.attacking();
        if(state==2){name=s.down?"LADDER_DOWN":"LADDER_UP";if(!s.up&&!s.down)time=0;}
        else if(attack){name=s.wizard&&state==3?"FALL_FIRE":"FIRE";time=OriginalClock.seconds(s.frames.attackClock());loop=false;}
        else name=state==1?"JUMP":state==3||state==5?"FALL":s.left||s.right?"GO":"STAY";
        draw(c,text,name,time,loop,s.facing>0,x,feet,false);
    }
}
