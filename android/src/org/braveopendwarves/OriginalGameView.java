package org.braveopendwarves;
import android.content.Context;
import android.graphics.*;
import android.view.*;
import org.braveopendwarves.data.*;
import java.io.*;
import java.util.*;

/** Original maps with experimental combat; original EXE behavior is not yet reconstructed. */
public final class OriginalGameView extends View {
    final GogArchive archive;
    final GameSession session;
    final MainActivity activity;
    /** Pictures of Back for Treasures; the first game uses the sheets below. */
    private final ScriptSprites sprites;
    final Paint paint=new Paint(3);
    final HashMap<String,Bitmap> images=new HashMap<String,Bitmap>();
    Bitmap particles,explode,blocks,animate,items,skeleton,worm,bat,minoskel,crawler,shots;
    SpriteFrames.Frame boltRight,boltLeft;
    SpriteFrames.Frame enemyBoltRight,enemyBoltLeft;
    SpriteFrames.Frame bossBoltRight,bossBoltLeft;
    Bitmap bossWorm;
    AnmAnimations bossWormAnimations;
    Bitmap bossMino;
    AnmAnimations bossMinoAnimations;
    SpriteFrames.Frame[] stars;SpriteFrames.Frame[] flames=new SpriteFrames.Frame[3],bigBolts=new SpriteFrames.Frame[3],vRocks=new SpriteFrames.Frame[10];SpriteFrames.Frame zelmanRight,zelmanLeft,rockFinger;SpriteFrames.Frame[] flameAxeLeft=new SpriteFrames.Frame[4],flameAxeRight=new SpriteFrames.Frame[4];SpriteFrames.Frame shard;SpriteFrames.Frame[] rocks,tornado,skullRight,skullLeft,fireMissiles,fireballRight,fireballLeft,lightning,earthRight,earthLeft;
    Bitmap lich;AnmAnimations lichAnimations;SpriteFrames.Frame icicle;
    Bitmap fireElemental;AnmAnimations fireElementalAnimations;
    SpriteFrames.Frame webFrame;Bitmap bossSpider;AnmAnimations bossSpiderAnimations;
    float camX,camY,scale=1,ox,oy;long last;boolean background;
    OriginalGameView(MainActivity owner,GogArchive data) throws IOException {
        super(owner);activity=owner;archive=data;
        setFocusableInTouchMode(true);requestFocus();paint.setFilterBitmap(false);
        sprites=new ScriptSprites(data);GameKind kind=GameKind.of(data);
        session=new GameSession(data,new File(owner.getFilesDir(),(kind==null?"":kind.prefix)+"run.bod"),new GameSession.Host(){
            @Override public void prepareLevel(OriginalLevel next)throws IOException{Bitmap nextBlocks=bitmap("Data/Blocks"+next.theme+".pcx"),nextAnimate=bitmap("Data/Animate"+next.theme+".pcx");if(next.game!=GameKind.ONE){boolean[] seen=new boolean[13];for(OriginalLevel.Enemy e:next.enemies)if(e.type>1&&e.type<13&&!seen[e.type]){seen[e.type]=true;sprites.prepare(GameKind.actorFolder(e.type)+"creature.ini");}}blocks=nextBlocks;animate=nextAnimate;}
            @Override public void sound(Sound sound){activity.play(sound);}
        });
        particles=bitmap("Data/Particles.pcx");explode=bitmap("Data/explode.pcx");items=bitmap("Data/Items.pcx");
        if(session.game==GameKind.ONE){skeleton=bitmap("Data/Creatures/SKEL.PCX");
        shots=bitmap("Data/Shots.pcx");SpriteFrames frames=new SpriteFrames(archive.read("Data/SHOTS.FRM"),shots.getWidth(),shots.getHeight());
        worm=bitmap("Data/Creatures/WORM.PCX");bat=bitmap("Data/Creatures/Bat.pcx");
        minoskel=bitmap("Data/Creatures/Minoskel.pcx");crawler=bitmap("Data/Creatures/Crawler.pcx");
        bossWorm=bitmap("Data/Creatures/boss_worm.pcx");bossWormAnimations=new AnmAnimations(archive.read("Data/Creatures/boss_worm.anm"),bossWorm.getWidth(),bossWorm.getHeight());
        lich=bitmap("Data/Creatures/lich.pcx");lichAnimations=new AnmAnimations(archive.read("Data/Creatures/lich.anm"),lich.getWidth(),lich.getHeight());icicle=frames.get("icicle");
        fireElemental=bitmap("Data/Creatures/fire_elemental.pcx");fireElementalAnimations=new AnmAnimations(archive.read("Data/Creatures/fire_elemental.anm"),fireElemental.getWidth(),fireElemental.getHeight());
        bossSpider=bitmap("Data/Creatures/boss_spider.pcx");bossSpiderAnimations=new AnmAnimations(archive.read("Data/Creatures/boss_spider.anm"),bossSpider.getWidth(),bossSpider.getHeight());webFrame=frames.get("Web");
        bossMino=bitmap("Data/Creatures/boss_mino.pcx");bossMinoAnimations=new AnmAnimations(archive.read("Data/Creatures/boss_mino.anm"),bossMino.getWidth(),bossMino.getHeight());
        tornado=new SpriteFrames.Frame[]{frames.get("torn_1"),frames.get("torn_2"),frames.get("torn_3"),frames.get("torn_4")};
        skullRight=new SpriteFrames.Frame[]{frames.get("skull_r1"),frames.get("skull_r2")};skullLeft=new SpriteFrames.Frame[]{frames.get("skull_l1"),frames.get("skull_l2")};
        earthRight=new SpriteFrames.Frame[]{frames.get("bte_right"),frames.get("bte_r2")};earthLeft=new SpriteFrames.Frame[]{frames.get("bte_left"),frames.get("bte_l2")};
        fireballRight=new SpriteFrames.Frame[]{frames.get("fbr_1"),frames.get("fbr_2"),frames.get("fbr_3")};fireballLeft=new SpriteFrames.Frame[]{frames.get("fbl_1"),frames.get("fbl_2"),frames.get("fbl_3")};lightning=new SpriteFrames.Frame[]{frames.get("lightning6_1"),frames.get("lightning6_2"),frames.get("lightning6_3")};
        fireMissiles=new SpriteFrames.Frame[]{frames.get("mis_8"),frames.get("mis_9"),frames.get("mis_6"),frames.get("mis_3"),frames.get("mis_2"),frames.get("mis_1"),frames.get("mis_4"),frames.get("mis_7")};rocks=new SpriteFrames.Frame[]{frames.get("rock_4"),frames.get("rock_3"),frames.get("rock_2"),frames.get("rock_1")};shard=frames.get("l_rock");for(int n=0;n<3;n++){flames[n]=frames.get("fla_"+(n+1)+"r");bigBolts[n]=frames.get("big_bolt"+(n+1));}for(int n=0;n<10;n++)vRocks[n]=frames.get("v_rock"+(10-n));rockFinger=frames.get("rock_finger");for(int n=0;n<4;n++){flameAxeLeft[n]=frames.get("flameaxe"+(n+1)+"_l");flameAxeRight[n]=frames.get("flameaxe"+(n+1)+"_r");}zelmanRight=frames.get("zelman_r");zelmanLeft=frames.get("zelman_l");stars=new SpriteFrames.Frame[]{frames.get("star_1"),frames.get("star_2"),frames.get("star_3"),frames.get("star_4")};
        enemyBoltRight=frames.get("crawler_right");enemyBoltLeft=frames.get("crawler_left");
        bossBoltRight=frames.get("zelman_r");bossBoltLeft=frames.get("zelman_l");
        boltRight=frames.get("bt_right");boltLeft=frames.get("bt_left");}
        else{sprites.prepare(GameKind.actorFolder(1)+"creature.ini");sprites.prepare(GameKind.actorFolder(7)+"creature.ini");for(int shot=1;shot<30;shot++)if(GameKind.shotScript(shot)!=null)sprites.prepare(GameKind.shotScript(shot));}
        hud=new Hud(this);activity.loadControls(controls);session.speed=activity.gameSpeed()/100f;load(0);if(session.level==null)throw new IOException(session.error);
    }
    Bitmap bitmap(String name) throws IOException {
        Bitmap cached=images.get(name);if(cached!=null)return cached;
        PcxImage image=PcxImage.decode(archive.read(name),true);
        Bitmap result=Bitmap.createBitmap(image.argb,image.width,image.height,Bitmap.Config.ARGB_8888);images.put(name,result);return result;
    }
    void load(int index){session.load(index);last=0;invalidate();
    }
    /** Hero whose sheets are loaded, so that no weapon change stops the game to read one. */
    private int sheetsOf;
    private long completedAt;
    private OriginalLevel musicLevel;private boolean musicEnding;
    void suspend(){session.save();background=true;session.paused=true;last=0;session.resetInput();}
    void resume(){background=false;last=0;invalidate();}
    void togglePause(){session.paused=!session.paused;session.resetInput();invalidate();}
    void restore()throws IOException{session.restore();last=0;}
    /** Advances simulated time; used by device tests. */
    void update(float dt){for(int i=Math.max(1,Math.round(dt/GameSession.STEP));i>0;i--)session.step();}
    void txt(Canvas c,String s,float x,float y,int size,int color){paint.setColor(color);paint.setTextSize(size);c.drawText(s,x,y,paint);}
    void fill(Canvas c,float x,float y,float w,float h,int color){paint.setColor(color);c.drawRect(x,y,x+w,y+h,paint);}
    void button(Canvas c,String s,float x,float y,float w,boolean active){paint.setColor(active?0xff427d80:0xff273d50);c.drawRoundRect(x,y,x+w,y+60,10,10,paint);txt(c,s,x+12,y+38,19,0xfff3eddb);}
    void tile(Canvas c,Bitmap image,int index,int size,float x,float y){
        if(index<0||index>=(image.getWidth()/size)*(image.getHeight()/size))return;
        int col=image.getWidth()/size;paint.setColor(Color.WHITE);
        c.drawBitmap(image,cut(index%col*size,index/col*size,index%col*size+size,index/col*size+size),place(x,y,x+size,y+size),paint);
    }
    void world(Canvas c){
        OriginalLevel level=session.level;CombatWorld combat=session.combat;ExitDoor door=session.door;boolean overview=session.overview,left=session.left,right=session.right,up=session.up,down=session.down,ground=session.ground,climbing=session.climbing,wizard=session.wizard;float x=session.left()+session.shiftX(),y=session.top()+session.shiftY(),vy=session.vy,time=session.time;int facing=session.facing;
        int firstX=overview?0:Math.max(0,(int)camX/64),lastX=overview?level.width:Math.min(level.width,(int)(camX+960)/64+2);
        int firstY=overview?0:Math.max(0,(int)camY/64),lastY=overview?level.height:Math.min(level.height,(int)(camY+540)/64+2);
        long ticks=(long)Math.floor(session.time*OriginalClock.HZ),lamp=lamps;int lit=0;
        if(sparkleOf!=level){sparkleOf=level;sparkle=new ItemSparkle(level.items.length,level.items.length);}
        for(int r=firstY;r<lastY;r++)for(int col=firstX;col<lastX;col++){
            int[] cell=level.cell(col,r);
            int background=session.game!=GameKind.ONE&&(cell[5]&0x100)!=0?BlinkTiles.lamp(session.levelType,lamp+lit++):BlinkTiles.background(cell,level.theme,col,r,level.height,(long)Math.floor(session.time*OriginalClock.HZ),blinkRandom.nextInt(2)); // W-10a
            tile(c,blocks,background,64,col*64,r*64); // 0x41f210 draws tile 0 (cave wall) too; only the second layer skips 0
            if(cell[2]!=0)tile(c,blocks,cell[2],64,col*64,r*64);
            if((cell[5]&0x800)!=0)tile(c,animate,door.tile(cell[5],time),64,col*64,r*64);
        }
        if(ticks!=lampTick){lamps+=lit*Math.max(0,Math.min(8,ticks-lampTick));lampTick=ticks;}
        drawLifts(c,false);
        long millis=(long)(session.time*1000);
        for(int i=0;i<level.items.length;i++){ // 0x41fe60
            OriginalLevel.Item item=level.items[i];
            if(item.taken||item.type<1||item.type>100||item.x+32<firstX*64||item.x>lastX*64||item.y+32<firstY*64||item.y-10>lastY*64)continue;
            int cell=ItemRules.sheetIndex(item.type,ticks,blinkRandom.nextInt(3));boolean star=sparkle.frame(i,item.type,millis);
            tile(c,items,star?sparkle.item(item.type,cell):cell,32,item.x,item.y-10);
            if(star)tile(c,items,sparkle.star(i),32,item.x+sparkle.starX(i),item.y-10+sparkle.starY(i));
        }
        for(int i=0;i<combat.foes.size();i++){CombatWorld.Foe f=combat.foes.get(i);c.save();c.translate(session.between(f.shownX,f.x),Float.isNaN(f.shownX)?0:session.between(f.shownY,f.y));drawFoe(c,f);c.restore();}
        for(int i=0;i<combat.bolts.size();i++){CombatWorld.Bolt b=combat.bolts.get(i);c.save();c.translate(session.between(b.shownX,b.x),Float.isNaN(b.shownX)?0:session.between(b.shownY,b.y));drawBolt(c,b);c.restore();}
        if(session.game!=GameKind.ONE){if(HeroFrames.visible(combat.immunity,time))try{sprites.hero(c,session,x+16,y+49);}catch(IOException e){session.error=e.getMessage();}}
        else{
        if(sheetsOf!=(wizard?1:7))try{for(int k=0;k<(wizard?1:4);k++)bitmap("Data/Creatures/"+HeroFrames.sheet(wizard,k,false,false));bitmap("Data/Creatures/"+HeroFrames.sheet(wizard,0,true,false));bitmap("Data/Creatures/"+HeroFrames.sheet(wizard,0,false,true));sheetsOf=wizard?1:7;last=0;}catch(IOException e){session.error=e.getMessage();}
        int state=session.actorState();
        if(!(state==4&&session.frames.dead())&&HeroFrames.visible(combat.immunity,time))try{
            Bitmap sheet=bitmap("Data/Creatures/"+HeroFrames.sheet(wizard,combat.selectedSpell,combat.shield,state==4));int[] f=session.frames.source(wizard,state,facing,combat.selectedSpell);
            float left0=HeroFrames.drawLeft(x,wizard),top0=HeroFrames.drawTop(y,wizard);paint.setColor(Color.WHITE);
            c.drawBitmap(sheet,cut(f[0],f[1],f[0]+f[2],f[1]+f[3]),place(left0,top0,left0+f[2],top0+f[3]),paint);
        }catch(IOException e){session.error=e.getMessage();}
        }
        drawLifts(c,true);
        for(int r=firstY;r<lastY;r++)for(int col=firstX;col<lastX;col++){int front=level.cell(col,r)[3];if(front!=0)tile(c,blocks,front,64,col*64,r*64);} // 0x41f210 with 2: posts and beams stand in front of the actors
        paint.setColor(Color.WHITE); // 0x41f8d0: after every actor and shot
        for(Particles.Particle p:combat.particles.slots){
            int[] s=p.source();if(s==null)continue;
            source.set(s[0],s[1],s[0]+s[2],s[1]+s[2]);int px=(int)p.x,py=(int)p.y;target.set(px,py,px+s[2],py+s[2]);
            c.drawBitmap(p.type>=Particles.PUFF?explode:particles,source,target,paint);
        }
    }
    private final Rect source=new Rect(),target=new Rect();
    private long lamps,lampTick;private ItemSparkle sparkle;private OriginalLevel sparkleOf;
    private final RectF area=new RectF();
    /** R-09: the drawing loop reuses one pair of rectangles. */
    Rect cut(int left,int top,int right,int bottom){source.set(left,top,right,bottom);return source;}
    RectF place(float left,float top,float right,float bottom){area.set(left,top,right,bottom);return area;}
    private void bossLife(Canvas c,CombatWorld.Foe enemy){if(enemy.hp>0){fill(c,enemy.x,enemy.y-12,enemy.width(),5,0xff421f28);fill(c,enemy.x,enemy.y-12,enemy.width()*enemy.hp/enemy.maxHealth(),5,0xffd65c51);}}
    private void drawFoe(Canvas c,CombatWorld.Foe enemy){
        if(session.game!=GameKind.ONE){try{sprites.foe(c,enemy);}catch(IOException e){session.error=e.getMessage();}if(enemy.type>=8)bossLife(c,enemy);return;}
        if(!(enemy.hp>0||enemy.type==4||enemy.type==5||enemy.type==8||enemy.type==9||enemy.type==10||enemy.type==11||enemy.type==12))return;
            if(enemy.type==8||enemy.type==9||enemy.type==10||enemy.type==11||enemy.type==12){
                Bitmap sheet=enemy.type==12?lich:enemy.type==11?fireElemental:enemy.type==8?bossSpider:enemy.type==10?bossMino:bossWorm;
                AnmAnimations.Frame f=enemy.type==12?enemy.lichFrame():enemy.type==11?enemy.fireFrame():enemy.type==10?enemy.minotaurFrame():enemy.type==9?enemy.wormFrame():enemy.spiderFrame();
                if(f!=null){paint.setColor(Color.WHITE);c.drawBitmap(sheet,cut(f.x,f.y,f.x+f.width,f.y+f.height),place(enemy.center()-f.width/2f,enemy.y+enemy.height()-f.height,enemy.center()+f.width/2f,enemy.y+enemy.height()),paint);}
                bossLife(c,enemy);return;
            }
            if(enemy.type==5){
                int[] frame=enemy.bruteFrame();int column=frame[0],row=frame[1];
                paint.setColor(Color.WHITE);c.drawBitmap(minoskel,cut(column*96,row*90,column*96+96,row*90+90),place(enemy.x,enemy.y,enemy.x+96,enemy.y+90),paint);return;
            }
            if(enemy.type==6){
                int[] frame=enemy.crawlFrame();int column=frame[0];paint.setColor(Color.WHITE);
                c.drawBitmap(crawler,cut(column*64,frame[1]*32,column*64+64,frame[1]*32+32),place(enemy.x,enemy.y,enemy.x+64,enemy.y+32),paint);return;
            }
            if(enemy.type==2){
                int[] frame=enemy.crawlFrame();int column=frame[0];paint.setColor(Color.WHITE);
                c.drawBitmap(worm,cut(column*64,frame[1]*25,column*64+64,frame[1]*25+25),place(enemy.x,enemy.y,enemy.x+64,enemy.y+25),paint);return;
            }
            if(enemy.type==3){
                int[] cell=enemy.sheetFrame();paint.setColor(Color.WHITE);
                
                c.drawBitmap(bat,cut(cell[0],cell[1],cell[0]+44,cell[1]+54),place(enemy.x,enemy.y,enemy.x+44,enemy.y+54),paint);return;
            }
            // EXE 0x40e7b0: this sheet has 92x105 cells, unlike the hero's 80x80 sheet.
            int[] cell=enemy.sheetFrame();
            paint.setColor(Color.WHITE);
            c.drawBitmap(skeleton,cut(cell[0],cell[1],cell[0]+92,cell[1]+105),place(enemy.x,enemy.y,enemy.x+92,enemy.y+105),paint);
    }
    private void drawBolt(Canvas c,CombatWorld.Bolt bolt){
            if(session.game!=GameKind.ONE){try{sprites.shot(c,bolt);}catch(IOException e){session.error=e.getMessage();}return;}
            SpriteFrames.Frame f=bolt.hostile?(bolt.speed>0?enemyBoltRight:enemyBoltLeft):(bolt.speed>0?boltRight:boltLeft);paint.setColor(Color.WHITE);
            if(bolt.kind==6)f=(bolt.speed>0?earthRight:earthLeft)[((int)(bolt.age*OriginalClock.HZ)/4)&1];
            if(bolt.kind==5)f=(bolt.speed>0?fireballRight:fireballLeft)[((int)(bolt.age*OriginalClock.HZ)/4)%3];
            if(bolt.kind==8||bolt.kind==7)f=lightning[((int)(bolt.age*OriginalClock.HZ)/4)%3];
            if(bolt.kind==10)f=tornado[((int)(bolt.age*OriginalClock.HZ)/4)%4];
            if(bolt.kind==14)f=icicle;
            if(bolt.kind==9)f=fireMissiles[bolt.variant];
            if(bolt.kind==11){int frame=((int)(bolt.age*OriginalClock.HZ)/2)%4;f=rocks[bolt.variant<0?3-frame:frame];}
            if(bolt.kind==4)return;
            if(bolt.kind==24)f=bolt.speed>0?zelmanRight:zelmanLeft;
            if(bolt.kind==18)f=rockFinger;
            if(bolt.kind==19)f=vRocks[bolt.frame];
            if(bolt.kind==22)f=flames[((int)(bolt.age*OriginalClock.HZ)/4)%3];
            if(bolt.kind==23)f=bigBolts[((int)(bolt.age*OriginalClock.HZ)/4)%3];
            if(bolt.kind==20)f=(bolt.speed>0?flameAxeRight:flameAxeLeft)[Math.min(3,(int)(bolt.age*OriginalClock.HZ)/5)];
            if(bolt.kind==21||bolt.kind==17)f=stars[((int)(bolt.age*OriginalClock.HZ)/4)&3];
            if(bolt.kind==12||bolt.kind==16)f=shard;
            if(bolt.kind==13)f=stars[bolt.frame];
            if(bolt.kind==26)f=webFrame;
            if(bolt.kind==25)f=bolt.speed>0?bossBoltRight:bossBoltLeft;
            if(bolt.kind==27)f=(bolt.speed>0?skullRight:skullLeft)[((int)(bolt.age*OriginalClock.HZ)/16)&1];
            c.drawBitmap(shots,cut(f.x,f.y,f.x+f.width,f.y+f.height),place(bolt.x-f.width/2f,bolt.y-f.height/2f,bolt.x+f.width/2f,bolt.y+f.height/2f),paint);
    }
    void drawLifts(Canvas c,boolean front){
        paint.setColor(Color.WHITE);
        for(LiftWorld.Lift lift:session.lifts.lifts){float liftX=lift.x+session.between(lift.shownX,lift.x),liftY=lift.y+(Float.isNaN(lift.shownX)?0:session.between(lift.shownY,lift.y));
            int sx=lift.type==1?(front?384:480):(front?256:352),sy=lift.type==1?128:256,w=lift.type==1?96:64,h=lift.type==1?128:112;
            if(sx+w>animate.getWidth()||sy+h>animate.getHeight())continue;
            if(!front&&lift.type==2){
                float bottom=liftY-102;
                for(float top=(lift.row+1)*64;top<bottom;top+=64){int height=(int)Math.min(64,bottom-top);if(height>0&&animate.getWidth()>=640&&animate.getHeight()>=196)c.drawBitmap(animate,cut(576,128+lift.phase,640,128+lift.phase+height),place(liftX-32,top,liftX+32,top+height),paint);}
            }
            float top=liftY-(lift.type==1?90:112);
            c.drawBitmap(animate,cut(sx,sy,sx+w,sy+h),place(liftX-w/2f,top,liftX+w/2f,top+h),paint);
        }
    }
    /** PORT: how long the world picture stays; a touch or a key ends it sooner. */
    private static final float CHAPTER_SECONDS=2.5f;
    private float chapterTime;private Bitmap chapter;
    void endChapter(){session.chapterPicture=0;chapterTime=0;if(chapter!=null)chapter.recycle();chapter=null;}
    private boolean broken;
    /** R-10: read by the device test. */
    long framesDrawn,workNanos,worstNanos;
    /** R-07: a defect ends in a readable page with the last checkpoint kept, not in a closed program. */
    @Override protected void onDraw(Canvas c){
        if(broken)return;
        long began=System.nanoTime();
        try{frame(c);long spent=System.nanoTime()-began;framesDrawn++;workNanos+=spent;worstNanos=Math.max(worstNanos,spent);}catch(RuntimeException|OutOfMemoryError e){broken=true;session.readOnly=true;android.util.Log.e("BraveOpenDwarves","Blad gry",e);post(()->activity.showCrash(e));}
    }
    private void frame(Canvas c){
        if(background)return;long now=System.nanoTime();float dt=last==0?0:Math.min(.05f,(now-last)/1e9f);last=now;
        // Substeps avoid skipping thin collision boundaries when the device is busy.
        if(session.chapterPicture==0)session.tick(dt);
        else if((chapterTime+=dt)>=CHAPTER_SECONDS)endChapter();
        if(musicLevel!=session.level||musicEnding!=session.completed){musicLevel=session.level;musicEnding=session.completed;activity.music(musicEnding?MusicRules.ending(session.game):MusicRules.track(session.game,session.combat.levelNumber,session.level.theme));}
        OriginalLevel level=session.level;CombatWorld combat=session.combat;EnvironmentWorld environment=session.environment;ArrayList<String> levels=session.levels;int selected=session.selected;boolean overview=session.overview,paused=session.paused,completed=session.completed,left=session.left,right=session.right,up=session.up,down=session.down,jump=session.jump,fire=session.fire,wizard=session.wizard;float x=session.left()+session.shiftX(),y=session.top()+session.shiftY();String error=session.error;
        scale=Math.min(getWidth()/960f,getHeight()/540f);ox=(getWidth()-960*scale)/2;oy=(getHeight()-540*scale)/2;
        c.drawColor(Color.BLACK);c.save();c.translate(ox,oy);c.scale(scale,scale);fill(c,0,0,960,540,0xff100e17);
        if(session.chapterPicture>0){ // T0x41a310: the EXE loads its pictures meanwhile
            try{Bitmap b=chapter;if(b==null){byte[] jpg=archive.read(String.format(java.util.Locale.ROOT,"Data/Pics/map%02d.jpg",session.chapterPicture));b=chapter=BitmapFactory.decodeByteArray(jpg,0,jpg.length);}
                if(b==null)endChapter();else{paint.setColor(Color.WHITE);c.drawBitmap(b,cut(0,0,b.getWidth(),b.getHeight()),place(120,0,840,540),paint);}}catch(IOException e){endChapter();}
            c.restore();postInvalidateOnAnimation();return;
        }
        if(level!=null){c.save();c.clipRect(0,0,960,540);
            if(overview){float fit=Math.min(960f/(level.width*64),540f/(level.height*64));c.translate((960-level.width*64*fit)/2,(540-level.height*64*fit)/2);c.scale(fit,fit);}
            else{camX=Math.max(0,Math.min(level.width*64-960,x-450));camY=Math.max(0,Math.min(level.height*64-540,y-240));if(combat.shakeTime>0){camX=Math.max(0,Math.min(level.width*64-960,camX+CombatWorld.shakeOffset()));camY=Math.max(0,Math.min(level.height*64-540,camY+CombatWorld.shakeOffset()));}camX=Math.round(camX*scale)/scale;camY=Math.round(camY*scale)/scale;c.translate(-camX,-camY);}
            world(c);c.restore();
        }
        if(overview){txt(c,levels.get(selected).replace("Data/Levels/","")+Texts.of(" — dotknij, aby wrócić"),14,32,19,0xffd8e4da);c.restore();postInvalidateOnAnimation();return;}
        try{hud.draw(c,session);if(session.choosing)hud.drawSpells(c,session);}catch(IOException e){session.error=e.getMessage();}
        if(!session.choosing&&!paused&&!completed&&combat.health>0)drawControls(c);
        if(session.hintTicks>0&&!paused&&!completed){paint.setTextAlign(Paint.Align.CENTER);txt(c,Texts.of("Dotknij kuli w rogu, aby wybrać broń"),481,521,20,0xff000000);txt(c,Texts.of("Dotknij kuli w rogu, aby wybrać broń"),480,520,20,0xffffffff);paint.setTextAlign(Paint.Align.LEFT);} // PORT: the EXE names the TAB key
        if(session.lastPassword>=0)txt(c,String.format(java.util.Locale.ROOT,Texts.of("HASŁO %05d"),session.lastPassword),400,60,22,0xfff0e5ce); // W-04 item 34
        if(paused&&!completed&&combat.health>0){
            if(session.game==GameKind.ONE)picture(c,"Data/pause.pcx",110);else notice(c,Texts.of("PAUZA"));if(error!=null)txt(c,Texts.error(error),200,230,22,0xfff0e5ce);
            button(c,Texts.of("GRAJ DALEJ"),322,250,150,false);button(c,"MENU",488,250,150,false);
            if(explore){button(c,"<",242,330,70,false);button(c,">",322,330,70,false);button(c,Texts.of("MAPA"),402,330,100,false);button(c,wizard?Texts.of("MAG"):Texts.of("WOJOWNIK"),512,330,206,false);}
        }
        if(!completed)completedAt=0;else if(completedAt==0)completedAt=now;else if(now-completedAt>1000000000L){completedAt=now;post(()->{if(session.completed)activity.showEnding(session.totalScore());});}
        if(combat.health<=0&&session.frames.dead()){
            if(session.retryState.canRetry()){fill(c,280,120,400,100,0xcc101c2c);txt(c,Texts.of("UTRATA ŻYCIA"),380,165,30,0xfff0e5ce);txt(c,Texts.of("ZAPASOWE ŻYCIA: ")+Math.max(0,session.retryState.lives),392,200,18,0xffe9cd86);button(c,Texts.of("PONÓW"),300,260,160,false);}
            else if(session.game==GameKind.ONE)picture(c,"Data/GameOver.pcx",130);else notice(c,Texts.of("KONIEC GRY"));
            button(c,"MENU",500,260,160,false);
        }
        c.restore();postInvalidateOnAnimation();
    }
    /** W-20: typed developer codes from a hardware keyboard, EXE 0x417c10. */
    @Override public boolean onKeyDown(int keyCode,android.view.KeyEvent event){
        GameSession s=session;
        if(s.chapterPicture>0&&KeyControls.menu(keyCode)!=null){endChapter();return true;}
        boolean dead=s.combat.health<=0,menu=dead||s.completed||s.overview||s.choosing||s.paused;
        KeyControls.Action action=menu?KeyControls.menu(keyCode):KeyControls.game(keyCode);
        if(menu&&action==null&&KeyControls.game(keyCode)==KeyControls.Action.SPELL&&s.choosing)action=KeyControls.Action.OK;
        if(action!=null){if(event.getRepeatCount()==0||!menu)key(action,true,menu);return true;}
        int ch=event.getUnicodeChar();if(ch>0x1f&&ch<128){s.typeCode((char)ch);invalidate();return true;}
        return super.onKeyDown(keyCode,event);
    }
    @Override public boolean onKeyUp(int keyCode,android.view.KeyEvent event){
        KeyControls.Action action=KeyControls.game(keyCode);if(action==null)return KeyControls.menu(keyCode)!=null||super.onKeyUp(keyCode,event);
        key(action,false,false);return true;
    }
    private void key(KeyControls.Action action,boolean down,boolean menu){
        GameSession s=session;
        if(menu){
            boolean ok=action==KeyControls.Action.OK,cancel=action==KeyControls.Action.CANCEL;
            if(s.completed){if(ok)activity.showEnding(s.totalScore());}
            else if(s.combat.health<=0){
                if(!s.frames.dead())return;
                if(ok&&s.retryState.canRetry()){s.retry();last=0;}else if(ok||cancel){if(s.retryState.terminalDeath)activity.endRun(s.totalScore());else activity.showHome();}
            }
            else if(s.overview)s.overview=false;
            else if(s.choosing){if(ok||cancel)s.choosing=false;else KeyControls.nextSpell(s.combat,action==KeyControls.Action.LEFT||action==KeyControls.Action.UP?-1:1);}
            else if(ok){s.paused=false;last=0;}else if(cancel)activity.showHome();
            s.resetInput();invalidate();return;
        }
        switch(action){
            case LEFT:s.left=down;break;case RIGHT:s.right=down;break;case UP:s.up=down;break;case DOWN:s.down=down;break;case FIRE:s.fire=down;break;
            case JUMP:if(down&&!s.jumpHeld)s.jump=true;s.jumpHeld=down;break;
            case SPELL:if(down){s.resetInput();s.choosing=true;}break;
            case PAUSE:if(down){s.resetInput();s.paused=true;}break;
            default:
        }
    }
    private int stickX,stickY;
    /** The left stick and the hat act like the arrow keys. */
    @Override public boolean onGenericMotionEvent(MotionEvent e){
        if((e.getSource()&InputDevice.SOURCE_JOYSTICK)!=InputDevice.SOURCE_JOYSTICK||e.getAction()!=MotionEvent.ACTION_MOVE)return super.onGenericMotionEvent(e);
        int x=direction(e.getAxisValue(MotionEvent.AXIS_X),e.getAxisValue(MotionEvent.AXIS_HAT_X)),y=direction(e.getAxisValue(MotionEvent.AXIS_Y),e.getAxisValue(MotionEvent.AXIS_HAT_Y));
        if(x!=stickX){stick(stickX<0?21:22,stickX!=0,false);stick(x<0?21:22,x!=0,true);stickX=x;}
        if(y!=stickY){stick(stickY<0?19:20,stickY!=0,false);stick(y<0?19:20,y!=0,true);stickY=y;}
        return true;
    }
    private void stick(int code,boolean used,boolean down){if(used){KeyEvent k=new KeyEvent(down?KeyEvent.ACTION_DOWN:KeyEvent.ACTION_UP,code);if(down)onKeyDown(code,k);else onKeyUp(code,k);}}
    static int direction(float stick,float hat){float v=Math.abs(hat)>.5f?hat:stick;return v>KeyControls.DEAD_ZONE?1:v<-KeyControls.DEAD_ZONE?-1:0;}
    private final java.util.Random blinkRandom=new java.util.Random();
    /** PORT: Back for Treasures draws these words with a system font instead of a picture. */
    private void notice(Canvas c,String s){fill(c,280,120,400,100,0xcc101c2c);paint.setTextAlign(Paint.Align.CENTER);txt(c,s,480,182,34,0xfff0e5ce);paint.setTextAlign(Paint.Align.LEFT);}
    private void picture(Canvas c,String name,float y){try{Bitmap b=bitmap(name);paint.setColor(Color.WHITE);c.drawBitmap(b,(960-b.getWidth())/2,y,paint);}catch(IOException e){session.error=e.getMessage();}}
    final TouchControls controls=new TouchControls();
    /** Level switching, the map view and the hero swap; off in a campaign. */
    boolean explore;
    void explore(){explore=true;session.readOnly=true;}
    private Hud hud;
    private final Path glyph=new Path();
    /** Centre of a button on the 960x540 picture; used by device tests. */
    float[] centre(String name){TouchControls.Button b=TouchControls.Button.valueOf(name);return new float[]{controls.x(b),controls.y(b)};}
    private void drawControls(Canvas c){
        GameSession s=session;int alpha=controls.contrast?255:255*controls.opacity()/100;
        for(TouchControls.Button b:TouchControls.Button.values()){
            if(b==TouchControls.Button.SPELL)continue; // the original spell bubble is the button
            boolean held=b==TouchControls.Button.LEFT&&s.left||b==TouchControls.Button.RIGHT&&s.right||b==TouchControls.Button.UP&&s.up||b==TouchControls.Button.DOWN&&s.down||b==TouchControls.Button.JUMP&&s.jumpHeld||b==TouchControls.Button.FIRE&&s.fire;
            float x=controls.x(b),y=controls.y(b),r=controls.radius(b),g=r*.45f;
            paint.setColor(alpha/(held?1:2)<<24|(held?0x427d80:controls.contrast?0:0x101c2c));c.drawCircle(x,y,r,paint);
            paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(controls.contrast?4:2);paint.setColor(alpha<<24|(controls.contrast?0xffffff:0xf3eddb));c.drawCircle(x,y,r,paint);paint.setStyle(Paint.Style.FILL);
            glyph.reset();
            switch(b){
                case LEFT:glyph.moveTo(x-g,y);glyph.lineTo(x+g*.7f,y-g);glyph.lineTo(x+g*.7f,y+g);break;
                case RIGHT:glyph.moveTo(x+g,y);glyph.lineTo(x-g*.7f,y-g);glyph.lineTo(x-g*.7f,y+g);break;
                case UP:glyph.moveTo(x,y-g);glyph.lineTo(x-g,y+g*.7f);glyph.lineTo(x+g,y+g*.7f);break;
                case DOWN:glyph.moveTo(x,y+g);glyph.lineTo(x-g,y-g*.7f);glyph.lineTo(x+g,y-g*.7f);break;
                case PAUSE:glyph.addRect(x-g,y-g,x-g*.25f,y+g,Path.Direction.CW);glyph.addRect(x+g*.25f,y-g,x+g,y+g,Path.Direction.CW);break;
                default:
            }
            if(glyph.isEmpty()){paint.setTextAlign(Paint.Align.CENTER);txt(c,b==TouchControls.Button.JUMP?Texts.of("SKOK"):Texts.of("ATAK"),x,y+6,(int)(r*.42f),alpha<<24|0xf3eddb);paint.setTextAlign(Paint.Align.LEFT);}
            else{glyph.close();c.drawPath(glyph,paint);}
        }
    }
    @Override public boolean onTouchEvent(MotionEvent event){
        GameSession s=session;int action=event.getActionMasked();float a=(event.getX()-ox)/scale,b=(event.getY()-oy)/scale;
        boolean press=action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_POINTER_DOWN;
        if(action==MotionEvent.ACTION_DOWN){
            menuTouch=true;if(s.chapterPicture>0){endChapter();return true;}
            if(s.completed){activity.showEnding(s.totalScore());return true;}
            if(s.combat.health<=0&&!s.frames.dead())return true;
            if(s.combat.health<=0){if(b>=260&&b<320){if(a>=300&&a<460){s.retry();last=0;invalidate();}else if(a>=500&&a<660){if(s.retryState.terminalDeath)activity.endRun(s.totalScore());else activity.showHome();}}return true;}
            if(s.overview){s.overview=false;return true;}
            if(s.choosing){int spell=session.game==GameKind.ONE?TouchControls.spellAt(a,b):TouchControls.bookSpellAt(a,b);if(spell<0||s.combat.selectSpell(spell))s.choosing=false;return true;}
            if(s.paused){
                if(b>=250&&b<310){if(a>=322&&a<472){s.paused=false;last=0;}else if(a>=488&&a<638)activity.showHome();}
                else if(explore&&b>=330&&b<390){if(a>=242&&a<312&&s.selected>0)load(s.selected-1);else if(a>=322&&a<392&&s.selected+1<s.levels.size())load(s.selected+1);else if(a>=402&&a<502){s.overview=true;s.paused=false;}else if(a>=512&&a<718){s.wizard=!s.wizard;s.combat.health=Math.min(s.combat.health,s.maxHealth());}}
                return true;
            }
            menuTouch=false;
        }
        if(menuTouch)return true; // the finger that worked a menu does not steer the hero
        if(press){
            TouchControls.Button hit=controls.at((event.getX(event.getActionIndex())-ox)/scale,(event.getY(event.getActionIndex())-oy)/scale);
            if(hit==TouchControls.Button.PAUSE||hit==TouchControls.Button.SPELL){s.resetInput();if(hit==TouchControls.Button.PAUSE)s.paused=true;else s.choosing=true;menuTouch=true;return true;}
            if(hit==TouchControls.Button.JUMP)s.jump=true;
        }
        s.left=s.right=s.up=s.down=s.fire=s.jumpHeld=false;
        if(action!=MotionEvent.ACTION_CANCEL)for(int i=0;i<event.getPointerCount();i++){
            if((action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_POINTER_UP)&&i==event.getActionIndex())continue;
            TouchControls.Button hit=controls.at((event.getX(i)-ox)/scale,(event.getY(i)-oy)/scale);if(hit==null)continue;
            switch(hit){case LEFT:s.left=true;break;case RIGHT:s.right=true;break;case UP:s.up=true;break;case DOWN:s.down=true;break;case FIRE:s.fire=true;break;case JUMP:s.jumpHeld=true;break;default:}
        }
        return true;
    }
    private boolean menuTouch;
}
