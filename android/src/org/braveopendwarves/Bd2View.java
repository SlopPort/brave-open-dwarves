package org.braveopendwarves;

import android.graphics.*;
import android.os.SystemClock;
import android.view.*;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
import org.braveopendwarves.data.*;

/** T-16..T-19: walks over the screens of a land of Brave Dwarves 2; there are no game rules here yet. */
final class Bd2View extends View {
    /** PORT: share of the ambient colour; the lamps are added to it. The real blend is not settled. */
    private static final float AMBIENT=.75f;
    private static final int LIGHT_STEP=8,KEPT=6;
    /** One composed screen. */
    private static final class Screen {
        final int a,b;Bitmap still,light;Bd2Room room;String error;
        Screen(int a,int b){this.a=a;this.b=b;}
    }
    private final MainActivity owner;private final GogArchive archive;private final Bd2Catalog catalog;final Bd2Episode episode;
    private final ExecutorService worker=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"BD2 screens");t.setPriority(Thread.NORM_PRIORITY-1);return t;});
    /** Composed screens, least recently used first. Touched by the UI thread only. */
    private final LinkedHashMap<Integer,Screen> screens=new LinkedHashMap<Integer,Screen>(16,.75f,true);
    private final Set<Integer> asked=new HashSet<Integer>();
    /** Element pictures of the worker thread. */
    private final HashMap<String,Bitmap> elements=new HashMap<String,Bitmap>();private int elementBytes;
    private final ConcurrentHashMap<String,Actor> actors=new ConcurrentHashMap<String,Actor>();
    private final Paint paint=new Paint(Paint.FILTER_BITMAP_FLAG),multiply=new Paint(Paint.FILTER_BITMAP_FLAG),ink=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Rect source=new Rect(),target=new Rect();
    int a,b;private float scale=1,ox,oy,downX,downY;private boolean suspended;
    long framesDrawn;int composed,worstCompose;
    /** The moving picture of a creature or an item. */
    private static final class Actor{SpriteScript script;SpriteScript.Animation animation;final HashMap<String,Bitmap> frames=new HashMap<String,Bitmap>();}

    Bd2View(MainActivity owner,GogArchive archive,Bd2Catalog catalog,String land)throws IOException{
        super(owner);this.owner=owner;this.archive=archive;this.catalog=catalog;episode=new Bd2Episode(land,archive.read("Data/Levels/"+land+"/episode.ini"));
        a=episode.startA;b=episode.startB;multiply.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.MULTIPLY));setFocusable(true);setFocusableInTouchMode(true);ask(a,b);
    }
    void suspend(){suspended=true;}
    void resume(){suspended=false;invalidate();}
    void close(){suspended=true;worker.shutdownNow();}
    boolean ready(){Screen s=screens.get(key(a,b));return s!=null;}
    String error(){Screen s=screens.get(key(a,b));return s==null?null:s.error;}
    private static int key(int a,int b){return a*1000+b;}
    boolean exists(int a,int b){return archive.contains(episode.room(a,b));}
    /** Goes to a neighbouring screen when there is one. */
    boolean go(int da,int db){if(!exists(a+da,b+db))return false;a+=da;b+=db;ask(a,b);invalidate();return true;}
    void show(int a,int b){if(exists(a,b)){this.a=a;this.b=b;ask(a,b);invalidate();}}

    private void ask(final int a,final int b){
        final int k=key(a,b);if(!exists(a,b)||screens.containsKey(k)||!asked.add(k))return;
        worker.execute(()->{
            long start=SystemClock.uptimeMillis();final Screen s=new Screen(a,b);
            try{compose(s);}catch(IOException|RuntimeException e){s.error=String.valueOf(e.getMessage());}catch(OutOfMemoryError e){elements.clear();elementBytes=0;s.error="OutOfMemoryError";}
            final int took=(int)(SystemClock.uptimeMillis()-start);
            post(()->{asked.remove(k);screens.put(k,s);composed++;worstCompose=Math.max(worstCompose,took);
                for(Iterator<Screen> i=screens.values().iterator();screens.size()>KEPT&&i.hasNext();){Screen old=i.next();if(old.a!=this.a||old.b!=this.b)i.remove();}
                invalidate();});
        });
    }
    private Bitmap decode(String name,boolean key)throws IOException{
        byte[] bytes=archive.read(name);
        if(BmpImage.jpeg(bytes)){Bitmap b=BitmapFactory.decodeByteArray(bytes,0,bytes.length);if(b==null)throw new IOException("JPEG "+name);return b;}
        return bitmap(BmpImage.decode(bytes,key));
    }
    private static Bitmap bitmap(BmpImage i){return Bitmap.createBitmap(i.argb,i.width,i.height,Bitmap.Config.ARGB_8888);}
    private Bitmap element(String name)throws IOException{
        Bitmap b=elements.get(name);if(b!=null)return b;
        String picture=catalog.picture(name),mask=catalog.mask(name);if(picture==null)throw new IOException("Brak obrazu elementu "+name);
        byte[] bytes=mask==null?null:archive.read(picture);
        if(bytes!=null&&!BmpImage.jpeg(bytes)){b=bitmap(BmpImage.decode(bytes,false).withMask(BmpImage.decode(archive.read(mask),false)));}
        else b=decode(picture,true);
        if(elementBytes>24<<20){elements.clear();elementBytes=0;} // T-19
        elements.put(name,b);elementBytes+=b.getByteCount();return b;
    }
    private void compose(Screen s)throws IOException{
        Bd2Room room=new Bd2Room(archive.read(episode.room(s.a,s.b)));
        Bitmap still=Bitmap.createBitmap(Bd2Room.WIDTH,Bd2Room.HEIGHT,Bitmap.Config.RGB_565);Canvas c=new Canvas(still);Paint p=new Paint(Paint.DITHER_FLAG);
        String ground=room.background.isEmpty()?episode.background:room.background;
        if(ground!=null&&catalog.picture(ground)!=null){Bitmap g=element(ground);for(int y=0;y<Bd2Room.HEIGHT;y+=g.getHeight())for(int x=0;x<Bd2Room.WIDTH;x+=g.getWidth())c.drawBitmap(g,x,y,p);}
        List<Bd2Room.Element> order=new ArrayList<Bd2Room.Element>();for(Bd2Room.Element e:room.elements)if((e.flags&Bd2Room.DRAWN)!=0)order.add(e);
        Collections.sort(order,(x,y)->Integer.compare(y.order,x.order)); // 100 is the furthest
        for(Bd2Room.Element e:order){
            Bitmap g=element(e.name);
            if((e.flags&Bd2Room.MIRRORED)!=0){c.save();c.scale(-1,1,e.x+g.getWidth()/2f,0);c.drawBitmap(g,e.x,e.y,p);c.restore();}else c.drawBitmap(g,e.x,e.y,p);
        }
        for(Bd2Room.Item i:room.items){Bd2Catalog.Item d=catalog.item(i.name);if(d!=null)actor("Data/Items/"+d.animation+".anm","GO");}
        for(Bd2Room.Creature k:room.creatures){String n=creature(k.kind);if(n!=null)actor(n,"Go1","Go","Stay1","Stay");}
        s.light=light(room);s.still=still;s.room=room;
    }
    private String creature(int kind){String n=catalog.creature(kind);return n==null?null:"Data/Creatures/"+n.replace('\\','/')+"/Creature.ini";}
    /** The ambient colour and the lamps, on a coarse grid which is stretched over the screen. */
    private static Bitmap light(Bd2Room r){
        int w=Bd2Room.WIDTH/LIGHT_STEP,h=Bd2Room.HEIGHT/LIGHT_STEP;float[] v=new float[w*h*3];
        for(int i=0;i<v.length;i++)v[i]=(r.ambient>>16-8*(i%3)&255)*AMBIENT;
        for(Bd2Room.Light l:r.lights)if(l.radius>0)for(int y=Math.max(0,(l.y-l.radius)/LIGHT_STEP);y<Math.min(h,(l.y+l.radius)/LIGHT_STEP+1);y++)for(int x=Math.max(0,(l.x-l.radius)/LIGHT_STEP);x<Math.min(w,(l.x+l.radius)/LIGHT_STEP+1);x++){
            float dx=(x+.5f)*LIGHT_STEP-l.x,dy=(y+.5f)*LIGHT_STEP-l.y,k=1-(float)Math.sqrt(dx*dx+dy*dy)/l.radius;
            if(k>0)for(int i=0;i<3;i++)v[(y*w+x)*3+i]+=(l.colour>>16-8*i&255)*k;
        }
        int[] p=new int[w*h];for(int i=0;i<p.length;i++)p[i]=0xff000000|Math.min(255,(int)v[i*3])<<16|Math.min(255,(int)v[i*3+1])<<8|Math.min(255,(int)v[i*3+2]);
        return Bitmap.createBitmap(p,w,h,Bitmap.Config.ARGB_8888);
    }
    /** Reads the first of the animations the text has. A missing picture leaves the actor out instead of stopping the screen. */
    private void actor(String text,String... names){
        if(actors.containsKey(text))return;Actor x=new Actor();
        try{
            x.script=new SpriteScript(archive.read(text),true);for(String n:names)if(x.animation==null){SpriteScript.Animation f=x.script.animation(n);if(f!=null&&!f.frames.isEmpty())x.animation=f;}
            if(x.animation==null)for(SpriteScript.Animation f:x.script.animations.values())if(x.animation==null&&!f.frames.isEmpty())x.animation=f;
            String folder=text.substring(0,text.lastIndexOf('/')+1);
            if(x.animation!=null)for(SpriteScript.Frame f:x.animation.frames){SpriteScript.Picture p=SpriteScript.picture(f,0);if(!x.frames.containsKey(p.file)&&archive.contains(folder+p.file+".bmp"))x.frames.put(p.file,f.surface.blackKey?bitmap(BmpImage.decode(archive.read(folder+p.file+".bmp"),true).withoutBlack()):decode(folder+p.file+".bmp",true));}
        }catch(IOException e){x.animation=null;}
        actors.put(text,x);
    }
    /** Creatures stand on their point, items have it in the middle. */
    private void draw(Canvas c,String text,int x,int y,boolean stands,boolean mirrored,long ms){
        Actor q=text==null?null:actors.get(text);if(q==null||q.animation==null)return;
        int at=q.animation.length>0?(int)(ms%q.animation.length):0;SpriteScript.Frame f=q.animation.frames.get(q.animation.frames.size()-1);for(SpriteScript.Frame t:q.animation.frames){if(at<t.delay){f=t;break;}at-=t.delay;}
        SpriteScript.Picture p=SpriteScript.picture(f,0);Bitmap g=q.frames.get(p.file);if(g==null)return;
        int left=x-g.getWidth()/2,top=stands?y-g.getHeight():y-g.getHeight()/2;
        if(p.flipX!=mirrored){c.save();c.scale(-1,1,x,0);c.drawBitmap(g,left,top,paint);c.restore();}else c.drawBitmap(g,left,top,paint);
    }
    @Override protected void onDraw(Canvas c){
        scale=Math.min(getWidth()/(float)Bd2Room.WIDTH,getHeight()/(float)Bd2Room.HEIGHT);ox=(getWidth()-Bd2Room.WIDTH*scale)/2;oy=(getHeight()-Bd2Room.HEIGHT*scale)/2;
        c.drawColor(0xff000000);Screen s=screens.get(key(a,b));long now=SystemClock.uptimeMillis();
        c.save();c.translate(ox,oy);c.scale(scale,scale);c.clipRect(0,0,Bd2Room.WIDTH,Bd2Room.HEIGHT);
        if(s==null)text(c,Texts.of("Wczytywanie…"),330,300);
        else if(s.error!=null)text(c,s.error,60,300);
        else{
            c.drawBitmap(s.still,0,0,paint);
            for(Bd2Room.Item i:s.room.items){Bd2Catalog.Item d=catalog.item(i.name);if(d!=null)draw(c,"Data/Items/"+d.animation+".anm",i.x,i.y,false,false,now);}
            for(Bd2Room.Creature k:s.room.creatures)draw(c,creature(k.kind),k.x,k.y,true,k.marked,now);
            source.set(0,0,s.light.getWidth(),s.light.getHeight());target.set(0,0,Bd2Room.WIDTH,Bd2Room.HEIGHT);c.drawBitmap(s.light,source,target,multiply);
            framesDrawn++;ask(a+1,b);ask(a-1,b);ask(a,b+1);ask(a,b-1);
        }
        arrow(c,exists(a-1,b),18,300,180);arrow(c,exists(a+1,b),782,300,0);arrow(c,exists(a,b-1),400,18,270);arrow(c,exists(a,b+1),400,582,90);
        text(c,episode.name+"  "+a+","+b,40,30);c.restore();
        if(!suspended)postInvalidateOnAnimation();
    }
    private void text(Canvas c,String s,float x,float y){ink.setTextSize(20);ink.setColor(0xff000000);c.drawText(s,x+1,y+1,ink);ink.setColor(0xffffffff);c.drawText(s,x,y,ink);}
    private final Path head=new Path();
    private void arrow(Canvas c,boolean open,float x,float y,float turn){
        if(!open)return;head.rewind();head.moveTo(12,0);head.lineTo(-8,-12);head.lineTo(-8,12);head.close();c.save();c.translate(x,y);c.rotate(turn);ink.setColor(0xb0ffffff);c.drawPath(head,ink);c.restore();
    }
    /** A swipe drags the neighbouring screen in; a tap near an edge goes that way. */
    @Override public boolean onTouchEvent(MotionEvent e){
        if(e.getActionMasked()==MotionEvent.ACTION_DOWN){downX=e.getX();downY=e.getY();return true;}
        if(e.getActionMasked()!=MotionEvent.ACTION_UP)return true;
        float dx=e.getX()-downX,dy=e.getY()-downY,far=getHeight()/10f;
        if(Math.max(Math.abs(dx),Math.abs(dy))>far){if(Math.abs(dx)>Math.abs(dy))go(dx<0?1:-1,0);else go(0,dy<0?1:-1);return true;}
        float x=(e.getX()-ox)/scale,y=(e.getY()-oy)/scale;
        if(x<130)go(-1,0);else if(x>Bd2Room.WIDTH-130)go(1,0);else if(y<130)go(0,-1);else if(y>Bd2Room.HEIGHT-130)go(0,1);
        return true;
    }
    @Override public boolean onKeyDown(int code,KeyEvent e){
        if(code==KeyEvent.KEYCODE_DPAD_LEFT)go(-1,0);else if(code==KeyEvent.KEYCODE_DPAD_RIGHT)go(1,0);else if(code==KeyEvent.KEYCODE_DPAD_UP)go(0,-1);else if(code==KeyEvent.KEYCODE_DPAD_DOWN)go(0,1);else return super.onKeyDown(code,e);
        return true;
    }
}
