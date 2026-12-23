package org.braveopendwarves;

import android.graphics.*;
import android.os.SystemClock;
import android.view.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import org.braveopendwarves.data.*;

/** T-16..T-24: a land of Brave Dwarves 2, either only its screens or with the hero walking in it. */
final class Bd2View extends View {
    /** PORT: share of the ambient colour; the lamps are added to it. The real blend is not settled. */
    private static final float AMBIENT=.75f;
    private static final int LIGHT_STEP=8,KEPT=6;
    /** One composed screen. */
    private static final class Screen {
        final int a,b;Bitmap still,light;Bd2Room room;String error;int changes;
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

    private final boolean play;volatile Bd2World world;private long last;private float rest;private boolean left,right,up,down,jump,fire,touched;
    private final TouchControls controls=new TouchControls();private final Path glyph=new Path();private int height=Bd2Room.HEIGHT;
    private SpriteScript heroScript;private final HashMap<String,Bitmap> heroFrames=new HashMap<String,Bitmap>();
    /** Pictures of creatures and shots by path. A missing one stays null and leaves its frame out. */
    private final HashMap<String,Bitmap> sprites=new HashMap<String,Bitmap>();private int spriteBytes;
    private final String heroFolder;private final int hero;final Bd2Pages pages=new Bd2Pages(this);final Set<Integer> rooms=new HashSet<Integer>();volatile Map<Integer,Bd2Room> keyRooms=new HashMap<Integer,Bd2Room>();private long savedAt;private Bitmap panelSprites;
    Bd2View(MainActivity owner,GogArchive archive,Bd2Catalog catalog,String land)throws IOException{this(owner,archive,catalog,land,false,1,null);}
    /** Hero 1 has the staff, 2 the axe; a save continues where it was written. */
    Bd2View(MainActivity owner,GogArchive archive,Bd2Catalog catalog,String land,boolean play,int hero,final byte[] save)throws IOException{
        super(owner);this.owner=owner;this.archive=archive;this.catalog=catalog;episode=new Bd2Episode(land,archive.read("Data/Levels/"+land+"/episode.ini"));
        a=episode.startA;b=episode.startB;multiply.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.MULTIPLY));setFocusable(true);setFocusableInTouchMode(true);this.play=play;this.hero=hero;heroFolder="Data/Creatures/"+catalog.creature(hero).replace('\\','/')+"/";
        for(int p=episode.left;p<=episode.right;p++)for(int q=episode.top;q<=episode.bottom;q++)if(exists(p,q))rooms.add(p*1000+q);
        if(play){owner.loadControls(controls);heroScript=new SpriteScript(archive.read(heroFolder+"Creature.ini"),true);
            worker.execute(()->{try{final Bd2World w=new Bd2World(episode,catalog,new Bd2World.Source(){public byte[] read(String n)throws IOException{return archive.read(n);}public boolean contains(String n){return archive.contains(n);}},hero);if(save!=null){DataInputStream in=new DataInputStream(new ByteArrayInputStream(save));Bd2World.peek(in);w.load(in);}
                for(SpriteScript.Surface s:heroScript.surfaces.values())if(!s.name.equalsIgnoreCase("ATTACK"))for(SpriteScript.Picture p:s.pictures)heroPicture(p.file);
                for(Bd2Catalog.Weapon q:catalog.weapons.values()){String n="Data/Weapon/Images/"+q.name.replaceAll("[0-9]$","")+".anm";if(archive.contains(n))sprites(n);}
                for(String n:new String[]{"Data/Panel/Panel","Data/Map/gamemap","Data/Shop/Shelf"})picture(n);
                BmpImage p=BmpImage.decode(archive.read("Data/Panel/PanelSprites.bmp"),false);int empty=p.argb[p.width*p.height-1];for(int i=0;i<p.argb.length;i++)if(p.argb[i]==empty)p.argb[i]=0;panelSprites=bitmap(p);
                PcxImage q1=PcxImage.decode(archive.read("Data/particles.pcx"),true),q2=PcxImage.decode(archive.read("Data/Explode.pcx"),true),q3=PcxImage.decode(archive.read("Data/Fonts/Digits.pcx"),true);small=bitmap(q1);smoke=bitmap(q2);digits=bitmap(q3);stars=decode("Data/Stars.bmp",true);
                post(()->{world=w;invalidate();});
                final int[] sum=new int[2];Map<Integer,Bd2Room> found=new HashMap<Integer,Bd2Room>();for(int k:rooms){if(Thread.currentThread().isInterrupted())return;Bd2Room r=new Bd2Room(archive.read(episode.room(k/1000,k%1000)));w.count(r,sum);for(Bd2Room.Item i:r.items){Bd2Catalog.Item d=catalog.item(i.name);if(d!=null&&"ADD_EPISODE_KEY".equals(d.effect)){found.put(k,r);break;}}}keyRooms=found;post(()->total=sum);}catch(IOException|RuntimeException e){final String m=String.valueOf(e.getMessage());post(()->{failure=m;invalidate();});}});}
        ask(a,b);
    }
    private String failure;
    private Bitmap heroPicture(String file)throws IOException{synchronized(heroFrames){Bitmap b=heroFrames.get(file);if(b==null&&archive.contains(heroFolder+file+".bmp"))heroFrames.put(file,b=decode(heroFolder+file+".bmp",true));return b;}}
    private Bitmap sprite(String path,boolean blackKey){synchronized(sprites){
        if(sprites.containsKey(path))return sprites.get(path);Bitmap b=null;
        try{if(archive.contains(path+".bmp"))b=blackKey?bitmap(BmpImage.decode(archive.read(path+".bmp"),true).withoutBlack()):decode(path+".bmp",true);}catch(IOException e){b=null;}
        if(b!=null){if(spriteBytes>32<<20){sprites.clear();spriteBytes=0;}spriteBytes+=b.getByteCount();}
        sprites.put(path,b);return b;}}
    /** Reads all pictures of one description ahead, on the worker thread. */
    private void sprites(String text)throws IOException{
        SpriteScript s=new SpriteScript(archive.read(text),true);String folder=text.substring(0,text.lastIndexOf('/')+1);
        for(SpriteScript.Surface f:s.surfaces.values())for(SpriteScript.Picture p:f.pictures)sprite(folder+p.file,f.blackKey);
    }
    private Bitmap scene;private String sceneName;private Bd2Scores table;private final Map<String,String> names=new HashMap<String,String>();
    /** A picture of the whole screen, only one at a time. */
    Bitmap scene(String name){if(!name.equals(sceneName)){sceneName=name;scene=null;try{if(archive.contains(name))scene=decode(name,false);}catch(IOException e){android.util.Log.w("BraveOpenDwarves",name+": "+e.getMessage());}}return scene;}
    Bd2Scores scores(){if(table==null)table=owner.landScores();return table;}
    String landName(String land){String n=names.get(land);if(n==null){n=Bd2Pages.land(land,land);names.put(land,n);}return n;}
    Bitmap picture(String path){return sprite(path,false);}
    /** Back to the list of lands; the game waits in its save. */
    void leave(){owner.showLands();}
    /** What there is to find in the land: things, gems in rock; null until it is counted. */
    int[] total;private boolean finished;private long lostAt;
    /** The land has ended, one way or the other: the result is written once, the save goes away. */
    private void finish(boolean done){
        if(finished)return;finished=true;left=right=up=down=jump=fire=false;save();pages.place=owner.landResult(episode.folder,world.score,hero,(int)(world.time()/1000),done);pages.show(done?Bd2Pages.Page.DONE:Bd2Pages.Page.SCORES);
    }
    boolean lastLand(){return catalog.episodes.get(catalog.episodes.size()-1).equals(episode.folder);}
    /** T-36: the save is written before the application goes to the background and now and then on the way. */
    void save(){
        Bd2World w=world;if(!play||w==null)return;File f=owner.landFile();savedAt=SystemClock.uptimeMillis();
        if(w.ended()||w.state==Bd2World.DEAD&&w.lives<0){f.delete();new File(f.getPath()+".bak").delete();return;}
        try{ByteArrayOutputStream b=new ByteArrayOutputStream();w.save(new DataOutputStream(b));RunState.store(f,b.toByteArray());}catch(IOException e){android.util.Log.w("BraveOpenDwarves","Zapis Dwojki: "+e.getMessage());}
    }
    /** Plays what has happened since the last look. */
    void sounds(){
        Bd2World w=world;if(w==null)return;for(String n:w.sounds)owner.play(n,1,.5f);w.sounds.clear();
        for(Bd2Room.Ambient s:w.ambient)owner.play(s.name,s.volume/100f,s.x/800f);w.ambient.clear();
    }
    /** The back key: closes a page, or opens the pause. */
    boolean back(){if(pages.open())return pages.back();if(!play||world==null||world.ended()||world.state==Bd2World.DEAD)return false;if(!pages.back())pages.show(Bd2Pages.Page.PAUSE);return true;}
    void suspend(){if(!suspended)save();suspended=true;last=0;left=right=up=down=jump=fire=false;}
    void resume(){suspended=false;last=0;invalidate();}
    void close(){if(!suspended)save();suspended=true;worker.shutdownNow();}
    boolean ready(){Screen s=screens.get(key(a,b));return s!=null;}
    String error(){Screen s=screens.get(key(a,b));return s==null?null:s.error;}
    private static int key(int a,int b){return a*1000+b;}
    boolean exists(int a,int b){return archive.contains(episode.room(a,b));}
    /** Goes to a neighbouring screen when there is one. */
    boolean go(int da,int db){if(!exists(a+da,b+db))return false;a+=da;b+=db;ask(a,b);invalidate();return true;}
    void show(int a,int b){if(exists(a,b)){this.a=a;this.b=b;ask(a,b);invalidate();}}

    private void ask(int a,int b){if(!screens.containsKey(key(a,b)))compose(a,b,null);}
    private void compose(final int a,final int b,final Bd2World.Screen now){
        final int k=key(a,b);if(!exists(a,b)||!asked.add(k))return;final int changes=now==null?0:now.changes;
        worker.execute(()->{
            long start=SystemClock.uptimeMillis();final Screen s=new Screen(a,b);s.changes=changes;
            try{Bd2World w=world;if(w!=null&&now==null)w.prepare(a,b);compose(s,now);}catch(IOException|RuntimeException e){s.error=String.valueOf(e.getMessage());}catch(OutOfMemoryError e){elements.clear();elementBytes=0;s.error="OutOfMemoryError";}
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
    private static Bitmap bitmap(PcxImage i){return Bitmap.createBitmap(i.argb,i.width,i.height,Bitmap.Config.ARGB_8888);}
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
    private void compose(Screen s,Bd2World.Screen now)throws IOException{
        Bd2Room room=new Bd2Room(archive.read(episode.room(s.a,s.b)));
        Bitmap still=Bitmap.createBitmap(Bd2Room.WIDTH,Bd2Room.HEIGHT,Bitmap.Config.RGB_565);Canvas c=new Canvas(still);Paint p=new Paint(Paint.DITHER_FLAG);
        String ground=room.background.isEmpty()?episode.background:room.background;
        if(ground!=null&&catalog.picture(ground)!=null){Bitmap g=element(ground);for(int y=0;y<Bd2Room.HEIGHT;y+=g.getHeight())for(int x=0;x<Bd2Room.WIDTH;x+=g.getWidth())c.drawBitmap(g,x,y,p);}
        List<Bd2Room.Element> order=new ArrayList<Bd2Room.Element>();for(int i=0;i<room.elements.length;i++){Bd2Room.Element e=room.elements[i];if(now!=null?now.present(i)&&((e.flags&Bd2Room.DRAWN)!=0||now.found[i]):(e.flags&Bd2Room.DRAWN)!=0&&(!play||(e.flags&Bd2Room.HIDDEN)==0))order.add(e);}
        Collections.sort(order,(x,y)->Integer.compare(y.order,x.order)); // 100 is the furthest
        for(Bd2Room.Element e:order){
            Bitmap g=element(e.name);
            if((e.flags&Bd2Room.MIRRORED)!=0){c.save();c.scale(-1,1,e.x+g.getWidth()/2f,0);c.drawBitmap(g,e.x,e.y,p);c.restore();}else c.drawBitmap(g,e.x,e.y,p);
        }
        for(Bd2Room.Item i:room.items){Bd2Catalog.Item d=catalog.item(i.name);if(d!=null)actor("Data/Items/"+d.animation+".anm","GO");}
        for(Bd2Room.Creature k:room.creatures){String n=creature(k.kind);if(n!=null)actor(n,"Go1","Go","Stay1","Stay");}
        if(play)for(Bd2Room.Creature k:room.creatures){String n=creature(k.kind);if(n!=null&&archive.contains(n))sprites(n);}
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
        scale=Math.min(getWidth()/(float)Bd2Room.WIDTH,getHeight()/(float)height);ox=(getWidth()-Bd2Room.WIDTH*scale)/2;oy=(getHeight()-height*scale)/2;
        c.drawColor(0xff000000);advance();Bd2World w=world;if(w!=null){a=w.screen.a;b=w.screen.b;}Screen s=screens.get(key(a,b));long now=SystemClock.uptimeMillis();
        if(w!=null&&s!=null&&s.changes!=w.screen.changes)compose(a,b,w.screen);
        c.save();c.translate(ox,oy);c.scale(scale,scale);c.clipRect(0,0,Bd2Room.WIDTH,height);
        if(s==null)text(c,Texts.of("Wczytywanie…"),330,300);
        else if(s.error!=null||failure!=null)text(c,s.error!=null?s.error:failure,60,300);
        else{
            c.drawBitmap(s.still,0,0,paint);
            for(int t=0;t<s.room.items.length;t++){if(w!=null&&w.screen.taken[t])continue;Bd2Room.Item i=s.room.items[t];Bd2Catalog.Item d=catalog.item(i.name);if(d!=null)draw(c,"Data/Items/"+d.animation+".anm",i.x,i.y,false,false,now);}
            if(!play)for(Bd2Room.Creature k:s.room.creatures)draw(c,creature(k.kind),k.x,k.y,true,k.marked,now);
            if(w!=null){for(Bd2World.Gem g:w.screen.gems)if(g.free){Bd2Catalog.Item d=catalog.item(g.name);if(d!=null){actor("Data/Items/"+d.animation+".anm","GO");draw(c,"Data/Items/"+d.animation+".anm",(int)g.x,(int)g.y,false,false,now);}}beasts(c,w);hero(c,w);shots(c,w);}
            source.set(0,0,s.light.getWidth(),s.light.getHeight());target.set(0,0,Bd2Room.WIDTH,Bd2Room.HEIGHT);c.drawBitmap(s.light,source,target,multiply);if(w!=null)dust(c,w.dust);
            framesDrawn++;ask(a+1,b);ask(a-1,b);ask(a,b+1);ask(a,b-1);
        }
        if(play){
            if(w!=null)panel(c,w);
            if(w!=null&&w.state==Bd2World.DEAD)text(c,w.lives<0?Texts.of("Koniec gry."):Texts.of("Dotknij, aby spróbować ponownie."),260,270);
            if(pages.open()){pages.draw(c);c.restore();}else{c.restore();buttons(c);}if(!suspended)postInvalidateOnAnimation();return;
        }
        arrow(c,exists(a-1,b),18,300,180);arrow(c,exists(a+1,b),782,300,0);arrow(c,exists(a,b-1),400,18,270);arrow(c,exists(a,b+1),400,582,90);
        text(c,landName(episode.folder)+"  "+a+","+b,40,30);c.restore();
        if(!suspended)postInvalidateOnAnimation();
    }
    private void advance(){
        Bd2World w=world;if(w==null||suspended||pages.open()){last=0;return;}Bd2World.Screen before=w.screen;long n=System.nanoTime();if(last!=0)rest+=Math.min(.08f,(n-last)/1e9f)*owner.gameSpeed()/100f;last=n;
        try{while(rest>=Bd2World.TICK/1000f){rest-=Bd2World.TICK/1000f;w.step(left,right,up,down,jump,fire);}}catch(IOException e){failure=e.getMessage();suspended=true;}
        sounds();if(w.ended()){finish(true);return;}if(w.state!=Bd2World.DEAD||w.lives>=0)lostAt=w.time();else if(w.time()-lostAt>2000){finish(false);return;}if(w.shopAsked){left=right=up=down=jump=fire=false;w.openShop();pages.show(Bd2Pages.Page.SHOP);}else if(w.screen!=before&&SystemClock.uptimeMillis()-savedAt>30000)save();
    }
    /** T-35, B0x426b60: health, lives, the way around, the belt and the score. */
    private void panel(Canvas c,Bd2World w){
        Bitmap g=picture("Data/Panel/Panel");if(g!=null)c.drawBitmap(g,0,486,paint);
        if(panelSprites!=null){int full=41,part=Math.max(0,Math.min(full,(int)Math.ceil(full*w.health/w.mostHealth)));source.set(0,full-part,50,full);target.set(90,550+full-part,140,550+full);c.drawBitmap(panelSprites,source,target,paint);}
        ink.setTextAlign(Paint.Align.CENTER);text(c,String.valueOf(Math.max(0,w.lives)),115,578);
        pages.cells(c,w,w.screen.a-5,w.screen.b-2,w.screen.a+5,w.screen.b+2,165,547,9);text(c,w.keys+"/"+episode.mainKeys,214,537);
        for(int i=0;i<6;i++){Bd2World.Place p=w.places[i];if(p.name==null)continue;int x=276+55*i;String n=p.thing?p.name:p.name.replaceAll("[0-9]$","");Bitmap k=picture(Bd2Catalog.icon(p.thing,n).replace(".bmp",""));if(k!=null)c.drawBitmap(k,x,546,paint);
            if(i==w.slot&&panelSprites!=null){source.set(130,0,180,48);target.set(x-3,543,x+47,591);c.drawBitmap(panelSprites,source,target,paint);}
            Bd2Catalog.Weapon q=p.thing?null:catalog.weapons.get(p.name);if(p.thing||q!=null&&!q.unlimited)text(c,String.valueOf(p.thing?p.amount/60:p.amount),x+22,588);}
        text(c,String.valueOf(w.score),656,574);ink.setTextAlign(Paint.Align.LEFT);
    }
    private void clip(Canvas c,Bd2Life.Clip q,int direction,float x,float y,boolean stands){
        SpriteScript.Frame f=q.frame();if(f==null)return;SpriteScript.Picture p=SpriteScript.picture(f,direction);Bitmap g=sprite(q.folder+p.file,f.surface.blackKey);if(g==null)return;
        float left=x-g.getWidth()/2f,top=stands?y-g.getHeight()+1:y-g.getHeight()/2f;if(p.flipX||p.flipY){c.save();c.scale(p.flipX?-1:1,p.flipY?-1:1,x,top+g.getHeight()/2f);c.drawBitmap(g,left,top,paint);c.restore();}else c.drawBitmap(g,left,top,paint);
    }
    private void beasts(Canvas c,Bd2World w){
        for(Bd2Life.Beast b:w.life.beasts){if(b.dead())continue;clip(c,b.clip,b.facing,b.x,b.y,true);
            if(b.boss()&&b.alive()){ink.setColor(0xa0000000);c.drawRect(250,40,550,50,ink);ink.setColor(0xffd03020);c.drawRect(251,41,251+298*b.share(),49,ink);}} // PORT
    }
    private void shots(Canvas c,Bd2World w){for(Bd2Life.Shot s:w.life.shots)if(!s.invisible)clip(c,s.clip,0,s.x,s.y,false);}
    private Bitmap small,smoke,stars,digits;
    private void piece(Canvas c,Bitmap g,int l,int t,int size,float x,float y){if(g==null||l+size>g.getWidth()+size/2)return;source.set(l,t,Math.min(g.getWidth(),l+size),t+size);target.set((int)x,(int)y,(int)x+source.width(),(int)y+size);c.drawBitmap(g,source,target,paint);}
    /** T-31, B0x41cb00, B0x40df50: small dots and smoke, then the points which fly up. */
    private void dust(Canvas c,Bd2Dust d){
        for(int i=0;i<Bd2Dust.SIZE;i++){int t=d.type[i],f=d.frame[i];float x=(int)d.x[i],y=(int)d.y[i];if(t==0)continue;
            if(t<=6){if(f>0)piece(c,small,f*5-5,t*5-5,5,x,y);}else if(t==Bd2Dust.STAR){if(f<6)piece(c,stars,f*12,0,12,x,y);}
            else if(t==Bd2Dust.SMALL)piece(c,smoke,(f+24)*16,32,16,x,y);else if(t==Bd2Dust.MIDDLE)piece(c,smoke,(f+12)*32,0,32,x,y);else piece(c,smoke,f*64,0,64,x,y);}
        for(int i=0;i<Bd2Dust.FLOATS;i++){int v=d.points[i];if(v!=0)number(c,Math.abs(v),d.px[i],d.py[i],v<0?40:0);}
    }
    /** Digits.frm: ten by twenty, yellow on top and red forty pixels lower. */
    private void number(Canvas c,int v,int x,int y,int row){int n=1;for(int t=v;t>9;t/=10)n++;for(int i=n-1;i>=0;i--,v/=10){int q=v%10;if(digits!=null){source.set(q*10,row,q*10+10,row+20);target.set(x+i*10,y,x+i*10+10,y+20);c.drawBitmap(digits,source,target,paint);}}}
    private void hero(Canvas c,Bd2World w){
        for(Bd2World.Lift l:w.lifts){float x=l.x-w.screen.a*Bd2World.WIDTH,y=l.y-w.screen.b*Bd2World.HEIGHT;if(x<-80||x>880||y<-40||y>Bd2World.HEIGHT)continue;
            Bitmap g=null;try{synchronized(heroFrames){g=heroFrames.get("lift");if(g==null)heroFrames.put("lift",g=decode("Data/Lifts/"+episode.liftPicture+".bmp",true));}}catch(IOException e){failure=e.getMessage();}
            if(g!=null)c.drawBitmap(g,x-g.getWidth()/2f,y,paint);}
        if(w.state!=Bd2World.DEAD&&w.safe()&&w.tick/3%2==0)return; // PORT: he blinks while nothing can hurt him
        SpriteScript.Frame q=w.clip.frame();if(q==null)return;
        SpriteScript.Picture p=SpriteScript.picture(q,w.facing);Bitmap g;try{g=heroPicture(p.file);}catch(IOException e){return;}if(g==null)return;
        c.save();if(p.flipX)c.scale(-1,1,w.x,0);c.drawBitmap(g,w.x-g.getWidth()/2f,w.y-g.getHeight()+1,paint);c.restore();
    }
    private float padScale(){return Math.min(getWidth()/(float)TouchControls.WIDTH,getHeight()/(float)TouchControls.HEIGHT);}
    private float padX(){return (getWidth()-TouchControls.WIDTH*padScale())/2;}
    private float padY(){return (getHeight()-TouchControls.HEIGHT*padScale())/2;}
    private boolean used(TouchControls.Button q){return q!=TouchControls.Button.SPELL||world!=null&&many(world);}
    private static boolean many(Bd2World w){int n=0;for(Bd2World.Place p:w.places)if(p.name!=null&&!p.thing)n++;return n>1;}
    private void buttons(Canvas c){
        if(!touched&&getResources().getConfiguration().touchscreen==android.content.res.Configuration.TOUCHSCREEN_NOTOUCH)return;
        int alpha=controls.contrast?255:255*controls.opacity()/100;c.save();c.translate(padX(),padY());c.scale(padScale(),padScale());
        for(TouchControls.Button q:TouchControls.Button.values()){if(!used(q))continue;float x=controls.x(q),y=controls.y(q),r=controls.radius(q),g=r*.45f;
            ink.setColor(alpha/2<<24|0x101c2c);c.drawCircle(x,y,r,ink);ink.setStyle(Paint.Style.STROKE);ink.setStrokeWidth(controls.contrast?4:2);ink.setColor(alpha<<24|0xf3eddb);c.drawCircle(x,y,r,ink);ink.setStyle(Paint.Style.FILL);glyph.rewind();
            switch(q){
                case LEFT:glyph.moveTo(x-g,y);glyph.lineTo(x+g*.7f,y-g);glyph.lineTo(x+g*.7f,y+g);break;
                case RIGHT:glyph.moveTo(x+g,y);glyph.lineTo(x-g*.7f,y-g);glyph.lineTo(x-g*.7f,y+g);break;
                case UP:glyph.moveTo(x,y-g);glyph.lineTo(x-g,y+g*.7f);glyph.lineTo(x+g,y+g*.7f);break;
                case DOWN:glyph.moveTo(x,y+g);glyph.lineTo(x-g,y-g*.7f);glyph.lineTo(x+g,y-g*.7f);break;
                case PAUSE:glyph.addRect(x-g,y-g,x-g*.25f,y+g,Path.Direction.CW);glyph.addRect(x+g*.25f,y-g,x+g,y+g,Path.Direction.CW);break;
                default:ink.setTextAlign(Paint.Align.CENTER);ink.setTextSize(r*.42f);c.drawText(q==TouchControls.Button.JUMP?Texts.of("SKOK"):q==TouchControls.Button.SPELL?Texts.of("BROŃ"):Texts.of("ATAK"),x,y+6,ink);ink.setTextAlign(Paint.Align.LEFT);continue;
            }
            glyph.close();c.drawPath(glyph,ink);}
        c.restore();
    }
    private boolean playTouch(MotionEvent e){
        touched=true;int action=e.getActionMasked();Bd2World w=world;
        if(pages.open()){if(action==MotionEvent.ACTION_DOWN)pages.tap((e.getX()-ox)/scale,(e.getY()-oy)/scale);return true;}
        if(action==MotionEvent.ACTION_DOWN&&w!=null&&w.state==Bd2World.DEAD){if(!w.revive())finish(false);return true;}
        if(action==MotionEvent.ACTION_DOWN&&w!=null&&w.ended()){owner.showLands();return true;}
        left=right=up=down=jump=fire=false;
        if(action!=MotionEvent.ACTION_CANCEL)for(int i=0;i<e.getPointerCount();i++){
            if((action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_POINTER_UP)&&i==e.getActionIndex())continue;
            TouchControls.Button q=controls.at((e.getX(i)-padX())/padScale(),(e.getY(i)-padY())/padScale());if(q==null||!used(q))continue;
            switch(q){case LEFT:left=true;break;case RIGHT:right=true;break;case UP:up=true;break;case DOWN:down=true;break;case JUMP:jump=true;break;case FIRE:fire=true;break;case PAUSE:if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_POINTER_DOWN){pages.show(Bd2Pages.Page.PAUSE);return true;}break;case SPELL:if((action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_POINTER_DOWN)&&i==e.getActionIndex()&&w!=null)w.nextWeapon();break;default:}
        }
        return true;
    }
    private boolean playKey(int code,boolean held){
        if(pages.open()){KeyControls.Action m=KeyControls.menu(code);if(m==null)m=KeyControls.game(code);if(m==null)return false;if(held)pages.key(m);return true;}
        KeyControls.Action k=KeyControls.game(code);if(k==null)return false;Bd2World w=world;if(held&&w!=null&&w.state==Bd2World.DEAD){if(!w.revive())finish(false);return true;}
        if(held&&w!=null&&w.ended()){owner.showLands();return true;}
        switch(k){case LEFT:left=held;break;case RIGHT:right=held;break;case UP:up=held;break;case DOWN:down=held;break;case JUMP:jump=held;break;case FIRE:fire=held;break;case SPELL:if(held&&w!=null)w.nextWeapon();break;case PAUSE:if(held&&w!=null)pages.show(Bd2Pages.Page.PAUSE);break;default:return false;}
        return true;
    }
    @Override public boolean onKeyUp(int code,KeyEvent e){return play&&playKey(code,false)||super.onKeyUp(code,e);}
    private void text(Canvas c,String s,float x,float y){ink.setTextSize(20);ink.setColor(0xff000000);c.drawText(s,x+1,y+1,ink);ink.setColor(0xffffffff);c.drawText(s,x,y,ink);}
    private final Path head=new Path();
    private void arrow(Canvas c,boolean open,float x,float y,float turn){
        if(!open)return;head.rewind();head.moveTo(12,0);head.lineTo(-8,-12);head.lineTo(-8,12);head.close();c.save();c.translate(x,y);c.rotate(turn);ink.setColor(0xb0ffffff);c.drawPath(head,ink);c.restore();
    }
    /** A swipe drags the neighbouring screen in; a tap near an edge goes that way. */
    @Override public boolean onTouchEvent(MotionEvent e){
        if(play)return playTouch(e);
        if(e.getActionMasked()==MotionEvent.ACTION_DOWN){downX=e.getX();downY=e.getY();return true;}
        if(e.getActionMasked()!=MotionEvent.ACTION_UP)return true;
        float dx=e.getX()-downX,dy=e.getY()-downY,far=getHeight()/10f;
        if(Math.max(Math.abs(dx),Math.abs(dy))>far){if(Math.abs(dx)>Math.abs(dy))go(dx<0?1:-1,0);else go(0,dy<0?1:-1);return true;}
        float x=(e.getX()-ox)/scale,y=(e.getY()-oy)/scale;
        if(x<130)go(-1,0);else if(x>Bd2Room.WIDTH-130)go(1,0);else if(y<130)go(0,-1);else if(y>Bd2Room.HEIGHT-130)go(0,1);
        return true;
    }
    @Override public boolean onKeyDown(int code,KeyEvent e){
        if(play)return playKey(code,true)||super.onKeyDown(code,e);
        if(code==KeyEvent.KEYCODE_DPAD_LEFT)go(-1,0);else if(code==KeyEvent.KEYCODE_DPAD_RIGHT)go(1,0);else if(code==KeyEvent.KEYCODE_DPAD_UP)go(0,-1);else if(code==KeyEvent.KEYCODE_DPAD_DOWN)go(0,1);else return super.onKeyDown(code,e);
        return true;
    }
}
