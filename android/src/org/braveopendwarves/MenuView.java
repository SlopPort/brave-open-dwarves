package org.braveopendwarves;

import android.graphics.*;
import android.view.*;
import java.io.*;
import java.util.*;
import org.braveopendwarves.data.*;

/** U-07..U-10, W-18: MenuScreen, HelpScreen, HiscoreScreen and HappyEnd of the original, 640x480 in the middle of the screen. */
final class MenuView extends View {
    enum Screen{TITLE,MENU,HERO,HELP,SCORES,ENDING}
    private static final int W=640,H=480,WHITE=0xffffffff,BLACK=0xff000000,RED=0xffff0000,GREEN=0xff00ff00,YELLOW=0xffffff00;
    private final MainActivity activity;
    private final GogArchive archive;
    private final GameKind kind;
    private final HashMap<String,Bitmap> images=new HashMap<String,Bitmap>();
    private final Paint paint=new Paint(Paint.FILTER_BITMAP_FLAG|Paint.ANTI_ALIAS_FLAG);
    private final Rect source=new Rect(),target=new Rect();
    private final boolean canContinue;
    private Typeface viking,plain;
    private Screen screen;
    private int item,hero=1,page,rank=-1,endScore;
    private HiscoreTable table;
    private HappyEnd ending;
    private Bitmap endingText;
    private long last;private float rest,scale=1,ox,oy;
    private String error;

    MenuView(MainActivity activity,GogArchive archive,Screen start,boolean canContinue){
        super(activity);setFocusableInTouchMode(true);this.activity=activity;this.archive=archive;this.canContinue=canContinue;setFocusable(true);setBackgroundColor(BLACK);
        kind=GameKind.of(archive);boolean first=kind==GameKind.ONE;viking=font(first?"Data/VIKINGN.TTF":"Data/Fonts/zepplin.ttf",Typeface.SERIF);plain=font(first?"Data/AVGARDM.TTF":"Data/Fonts/tahoma.ttf",Typeface.SANS_SERIF);show(start);
    }
    /** The fonts come from the player's own archive; Android reads them only from a file. */
    private Typeface font(String name,Typeface spare){
        File copy=new File(activity.getCacheDir(),name.substring(name.lastIndexOf('/')+1).toLowerCase(Locale.ROOT));
        try{byte[] bytes=archive.read(name);if(copy.length()!=bytes.length)try(OutputStream out=new FileOutputStream(copy)){out.write(bytes);}return Typeface.createFromFile(copy);}
        catch(IOException|RuntimeException e){return spare;}
    }
    Screen screen(){return screen;}
    void show(Screen next){
        if(next!=screen){for(Bitmap b:images.values())b.recycle();images.clear();}
        screen=next;last=0;invalidate();
    }
    void scores(HiscoreTable table,int rank){this.table=table;this.rank=rank;show(Screen.SCORES);}
    void ending(int score){
        endScore=score;if(kind!=GameKind.ONE){show(Screen.ENDING);return;}ending=new HappyEnd(System.nanoTime());
        try{
            byte[] text=archive.read("Data/HappyEnd/HAPPYT.TXT");int lines=1;for(byte b:text)if(b==10)lines++;
            BitmapFont cool=new BitmapFont(archive.read("Data/cool.fnt"),false,1,0);int w=W-HappyEnd.TEXT_X,h=lines*cool.lineHeight()+2;
            int[] pixels=new int[w*h];cool.draw(pixels,w,0,0,text,WHITE,BLACK);endingText=Bitmap.createBitmap(pixels,w,h,Bitmap.Config.ARGB_8888);
        }catch(IOException e){error=e.getMessage();}
        show(Screen.ENDING);
    }
    /** False when the activity should close. */
    boolean back(){
        if(screen==Screen.ENDING){activity.endRun(endScore);return true;}
        if(screen==Screen.TITLE||screen==Screen.MENU)return false;
        show(Screen.MENU);return true;
    }

    private Bitmap image(String name)throws IOException{
        Bitmap b=images.get(name);if(b!=null)return b;
        byte[] bytes=archive.read(name);int w,h;int[] pixels;
        if(name.endsWith(".jpg")){b=BitmapFactory.decodeByteArray(bytes,0,bytes.length);if(b==null)throw new IOException("Nieobslugiwany JPG");images.put(name,b);return b;}
        if(name.endsWith(".tga")){TgaImage t=TgaImage.decode(bytes);w=t.width;h=t.height;pixels=t.argb;}
        else if(name.endsWith(".bmp")){BmpImage m=BmpImage.decode(bytes,true);w=m.width;h=m.height;pixels=m.argb;}
        else{PcxImage p=PcxImage.decode(bytes,true);w=p.width;h=p.height;pixels=p.argb;}
        b=Bitmap.createBitmap(pixels,w,h,Bitmap.Config.ARGB_8888);images.put(name,b);return b;
    }
    private void put(Canvas c,String name,int x,int y)throws IOException{Bitmap b=image(name);part(c,b,0,0,b.getWidth(),b.getHeight(),x,y);}
    private void part(Canvas c,Bitmap b,int sx,int sy,int w,int h,int x,int y){paint.setColor(WHITE);source.set(sx,sy,sx+w,sy+h);target.set(x,y,x+w,y+h);c.drawBitmap(b,source,target,paint);}
    /** 0x446310: y is the base line, the next line is size+2 lower. */
    private void text(Canvas c,Typeface face,int size,int x,int y,int color,String s){
        paint.setTypeface(face);paint.setTextSize(size);paint.setColor(color);
        for(String line:s.replace("\r","").split("\n",-1)){c.drawText(line,x,y,paint);y+=size+2;}
    }

    @Override protected void onDraw(Canvas c){
        super.onDraw(c);scale=Math.min(getWidth()/(float)W,getHeight()/(float)H);ox=(getWidth()-W*scale)/2;oy=(getHeight()-H*scale)/2;
        c.save();c.translate(ox,oy);c.scale(scale,scale);c.clipRect(0,0,W,H);
        try{picture(c);}catch(IOException e){error=e.getMessage();}
        if(error!=null)text(c,Typeface.DEFAULT,16,10,470,RED,error);
        c.restore();
        if(screen==Screen.MENU&&canContinue){ // PORT: the original has no saved run
            float w=continueWidth(),left=continueLeft();paint.setColor(item<0?0xff427d80:0xff273d50);c.drawRoundRect(left,getHeight()/2f-w*.35f,left+w,getHeight()/2f+w*.35f,16,16,paint);
            paint.setTypeface(viking);paint.setTextSize(w*.17f);paint.setColor(YELLOW);paint.setTextAlign(Paint.Align.CENTER);c.drawText(Texts.of("Graj"),left+w/2,getHeight()/2f-w*.03f,paint);c.drawText(Texts.of("dalej"),left+w/2,getHeight()/2f+w*.17f,paint);paint.setTextAlign(Paint.Align.LEFT);
        }
        if(screen==Screen.ENDING)postInvalidateOnAnimation();
    }
    private float continueWidth(){return Math.max(getHeight()*.17f,ox-8-continueLeft());}
    /** P-14: the button stays clear of a camera hole. */
    private float continueLeft(){
        if(android.os.Build.VERSION.SDK_INT<28||getRootWindowInsets()==null)return 8;
        android.view.DisplayCutout hole=getRootWindowInsets().getDisplayCutout();return hole==null?8:8+hole.getSafeInsetLeft();
    }
    /** Whole picture stretched to a rectangle of the 640x480 page. */
    private void fit(Canvas c,String name,int x,int y,int w,int h)throws IOException{Bitmap b=image(name);paint.setColor(WHITE);source.set(0,0,b.getWidth(),b.getHeight());target.set(x,y,x+w,y+h);c.drawBitmap(b,source,target,paint);}
    private void middle(Canvas c,int size,int y,int color,String s){paint.setTextAlign(Paint.Align.CENTER);text(c,viking,size,W/2,y,color,s);paint.setTextAlign(Paint.Align.LEFT);}
    private static final String[] LINES={"New game","Password","Options","High scores","Help","Exit"};
    private static final int INK=0xff4a2a10,CHOSEN=0xffb01818;
    /** X-30, PORT: the pictures are those of Back for Treasures, the places follow the menu of the first game until its own menu code is read. */
    private void treasures(Canvas c)throws IOException{
        switch(screen){
            case TITLE:fit(c,"Data/Pics/title.jpg",0,0,W,480);break;
            case MENU:
                fit(c,"Data/Pics/menu.jpg",0,0,W,480);fit(c,"Data/Pics/helpscroll.bmp",150,50,350,390);
                for(int i=0;i<LINES.length;i++)middle(c,28,MenuLayout.MENU_Y+i*MenuLayout.ROW+34,i==item?CHOSEN:INK,LINES[i]);break;
            case HERO:
                fit(c,"Data/Pics/menu.jpg",0,0,W,480);fit(c,hero==1?"Data/Pics/select1.bmp":"Data/Pics/select2.bmp",70,90,500,375);middle(c,28,70,YELLOW,"Choose your dwarf");break;
            case HELP:
                fit(c,"Data/Pics/menu.jpg",0,0,W,480);fit(c,"Data/Pics/helpscroll.bmp",40,0,560,480);
                text(c,plain,14,105,70,INK,new String(archive.read("Data/Help/help"+page+".txt"),"UTF-16"));middle(c,14,462,CHOSEN,"Page "+(page+1)+"/"+helpPages());break;
            case SCORES:
                fit(c,"Data/Pics/menu.jpg",0,0,W,480);fit(c,"Data/Pics/Scores.jpg",120,90,400,300);middle(c,20,120,INK,"High scores");
                for(int i=0;i<HiscoreTable.ENTRIES;i++){int y=150+i*24,color=i==rank?CHOSEN:BLACK;text(c,viking,14,170,y,color,(i+1)+".");text(c,viking,14,194,y,color,table.name(i));text(c,viking,14,370,y,color,Integer.toString(table.score(i)));}break;
            case ENDING:fit(c,"Data/Pics/end1.jpg",0,0,W,480);break;
        }
    }
    private int helpPages(){return kind==GameKind.ONE?MenuLayout.HELP_PAGES:5;}
    private void picture(Canvas c)throws IOException{
        if(kind!=GameKind.ONE){treasures(c);return;}
        switch(screen){
            case TITLE:put(c,"Data/Front.tga",0,0);break;
            case MENU:case HERO:
                put(c,"Data/Menu/Menu.pcx",0,0);put(c,"Data/Menu/leftdwarf.pcx",MenuLayout.LEFT_X,MenuLayout.LEFT_Y);put(c,"Data/Menu/rightdwarf.pcx",MenuLayout.RIGHT_X,MenuLayout.RIGHT_Y);
                if(screen==Screen.MENU){
                    put(c,"Data/Menu/mainmenu.pcx",MenuLayout.MENU_X,MenuLayout.MENU_Y);
                    if(item>=0)part(c,image("Data/Menu/menuitem.pcx"),0,item*50,250,50,MenuLayout.MENU_X,MenuLayout.MENU_Y+item*50);
                }else{
                    put(c,"Data/Menu/selectdwarf.tga",MenuLayout.SELECT_X,MenuLayout.SELECT_Y);
                    if(hero==1)put(c,"Data/Menu/ldwarfsel.pcx",MenuLayout.LEFT_GLOW_X,MenuLayout.LEFT_GLOW_Y);else put(c,"Data/Menu/rdwarfsel.pcx",MenuLayout.RIGHT_GLOW_X,MenuLayout.RIGHT_GLOW_Y);
                }
                break;
            case HELP:
                put(c,"Data/Menu/Menu.pcx",0,0);put(c,"Data/Help/help"+page+".pcx",0,0);
                text(c,viking,20,10,22,YELLOW,"Brave Dwarves");text(c,viking,12,10,466,GREEN,"Help page "+(page+1)+"/"+MenuLayout.HELP_PAGES);
                if(page!=0)text(c,viking,12,550,14,YELLOW,"Page Up");if(page!=3)text(c,viking,12,530,466,YELLOW,"Page Down");
                String help=new String(archive.read("Data/Help/help"+page+".txt"),"windows-1252");
                text(c,plain,20,11,61,BLACK,help);text(c,plain,20,10,60,WHITE,help);break;
            case SCORES:
                put(c,"Data/Menu/Proceed5.pcx",0,0);put(c,"Data/Scores.pcx",120,90);text(c,viking,20,250,120,WHITE,"High scores");
                for(int i=0;i<HiscoreTable.ENTRIES;i++){
                    int y=150+i*24,color=i==rank?RED:WHITE;String place=(i+1)+".",score=Integer.toString(table.score(i));
                    text(c,viking,14,171,y+1,BLACK,place);text(c,viking,14,195,y+1,BLACK,table.name(i));text(c,viking,14,170,y,color,place);text(c,viking,14,194,y,color,table.name(i));
                    text(c,viking,14,371,y+1,BLACK,score);text(c,viking,14,370,y,WHITE,score);
                }
                text(c,viking,14,220,475,WHITE,"Push FIRE to continue");break;
            case ENDING:
                long now=System.nanoTime();if(last!=0&&!activity.paused()){rest=Math.min(20,rest+(now-last)*OriginalClock.HZ/1e9f);while(rest>=1){ending.step();rest--;}}last=now;
                put(c,"Data/HappyEnd/enter.pcx",0,0);
                for(HappyEnd.Gnome g:ending.gnomes)if(g.active)part(c,image("Data/HappyEnd/Gnome"+(g.picture+1)+".pcx"),g.frame*80,0,80,80,g.x,g.y);
                put(c,"Data/HappyEnd/Podporka.pcx",460,340);
                for(HappyEnd.Spark p:ending.sparks){int[] at=p.source();if(at!=null)part(c,image("Data/Particles.pcx"),at[0],at[1],5,5,(int)p.x,(int)p.y);}
                if(endingText!=null){c.save();c.clipRect(0,HappyEnd.TEXT_TOP,W,HappyEnd.TEXT_BOTTOM);paint.setColor(WHITE);c.drawBitmap(endingText,HappyEnd.TEXT_X,ending.textY(),paint);c.restore();}
        }
    }

    /** Touch chooses on contact and acts on release, so a finger can still move to another line. */
    @Override public boolean onTouchEvent(MotionEvent e){
        int action=e.getActionMasked();float x=(e.getX()-ox)/scale,y=(e.getY()-oy)/scale;boolean up=action==MotionEvent.ACTION_UP;
        if(action!=MotionEvent.ACTION_DOWN&&action!=MotionEvent.ACTION_MOVE&&!up)return true;
        if(screen==Screen.MENU){
            if(up&&canContinue&&e.getX()<continueLeft()+continueWidth()&&Math.abs(e.getY()-getHeight()/2f)<continueWidth()*.35f){activity.continueRun();return true;}
            int line=MenuLayout.item(x,y);if(line<0)return true;item=line;invalidate();if(up)choose();
        }else if(screen==Screen.HERO){
            int side=MenuLayout.hero(x,y);if(side!=0)hero=side;invalidate();if(up&&side!=0)activity.startCampaign(wizard(side));
        }else if(up)press(x<W/2f?-1:1);
        return true;
    }
    /** P-13: pad and keyboard; one line above NEW GAME stands for the saved run. */
    @Override public boolean onKeyDown(int code,android.view.KeyEvent event){
        KeyControls.Action a=KeyControls.menu(code);if(a==null)return super.onKeyDown(code,event);
        if(event.getRepeatCount()>0)return true;
        int step=a==KeyControls.Action.LEFT||a==KeyControls.Action.UP?-1:1;boolean ok=a==KeyControls.Action.OK;
        if(a==KeyControls.Action.CANCEL){activity.onBackPressed();return true;}
        if(screen==Screen.MENU){
            if(ok){if(item<0)activity.continueRun();else choose();}
            else{int first=canContinue?-1:0,count=MenuLayout.EXIT-first+1;item=first+((item-first+step)%count+count)%count;}
        }else if(screen==Screen.HERO){if(ok)activity.startCampaign(wizard(hero));else hero=step<0?1:2;}
        else press(ok?1:step);
        invalidate();return true;
    }
    private int stickX,stickY;
    @Override public boolean onGenericMotionEvent(MotionEvent e){
        if((e.getSource()&android.view.InputDevice.SOURCE_JOYSTICK)!=android.view.InputDevice.SOURCE_JOYSTICK||e.getAction()!=MotionEvent.ACTION_MOVE)return super.onGenericMotionEvent(e);
        int x=OriginalGameView.direction(e.getAxisValue(MotionEvent.AXIS_X),e.getAxisValue(MotionEvent.AXIS_HAT_X)),y=OriginalGameView.direction(e.getAxisValue(MotionEvent.AXIS_Y),e.getAxisValue(MotionEvent.AXIS_HAT_Y));
        int code=x!=stickX&&x!=0?x<0?21:22:y!=stickY&&y!=0?y<0?19:20:0;stickX=x;stickY=y;
        if(code!=0)onKeyDown(code,new android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN,code));return true;
    }
    private void press(int side){
        switch(screen){
            case TITLE:show(Screen.MENU);break;
            case HELP:if(page+side<0||page+side>=helpPages())show(Screen.MENU);else{page+=side;for(Bitmap b:images.values())b.recycle();images.clear();invalidate();}break;
            case SCORES:show(Screen.MENU);break;
            case ENDING:if(ending==null||ending.tick>20)activity.endRun(endScore);break;
            default:
        }
    }
    /** The wizard stands on the left in the first game and on the right in Back for Treasures. */
    private boolean wizard(int side){return side==(kind==GameKind.ONE?1:2);}
    private void choose(){
        switch(item){
            case MenuLayout.NEW_GAME:show(Screen.HERO);break;
            case MenuLayout.PASSWORD:activity.openNativePassword();break;
            case MenuLayout.OPTIONS:activity.showOptions();break;
            case MenuLayout.HISCORE:activity.showHiscores(-1);break;
            case MenuLayout.HELP:page=0;show(Screen.HELP);break;
            default:activity.finish();
        }
    }
}
