package org.braveopendwarves;
import android.app.*;
import android.content.*;
import android.os.*;
import android.view.*;
import java.io.*;
import java.lang.reflect.*;
import java.util.*;

/** Device integration checks. Original private checkpoint files are restored afterward. */
public final class DeviceTestRunner extends Instrumentation {
    Activity activity;View game;
    /** R-11: rule checks and field access shared with the PC. */
    final GameRuleChecks rules=new GameRuleChecks(){
        @Override void renderFrame(String name)throws Exception{DeviceTestRunner.this.renderFrame(name);}
        @Override File fixtures(){return pictures();}
    };
    final StringBuilder report=rules.report;
    Object get(Object o,String name)throws Exception{return rules.get(o,name);}
    void set(Object o,String name,Object value)throws Exception{rules.set(o,name,value);}
    void call(Object o,String name)throws Exception{rules.call(o,name);}
    void check(boolean b,String message){rules.check(b,message);}
    interface Work{void run()throws Exception;}
    void main(Work w)throws Exception{final Throwable[] error={null};runOnMainSync(new Runnable(){public void run(){try{w.run();}catch(Throwable e){error[0]=e;}}});if(error[0]!=null)throw new Exception(error[0]);}
    byte[] read(File f)throws IOException{return rules.read(f);}
    void restore(File f,byte[] b)throws IOException{if(b==null){if(f.exists()&&!f.delete())throw new IOException("Cannot remove test checkpoint");}else try(OutputStream out=new FileOutputStream(f)){out.write(b);}}
    /** Uses the real device View/Canvas with a zero simulation interval, without a pause overlay. */
    void renderFrame(String name)throws Exception{
        set(game,"paused",false);set(game,"last",0L);android.graphics.Bitmap frame=android.graphics.Bitmap.createBitmap(game.getWidth(),game.getHeight(),android.graphics.Bitmap.Config.ARGB_8888);
        try{game.draw(new android.graphics.Canvas(frame));try(OutputStream output=new FileOutputStream(new File(pictures(),name))){check(frame.compress(android.graphics.Bitmap.CompressFormat.PNG,100,output),"saved controlled renderer frame "+name);}}
        finally{set(game,"paused",true);frame.recycle();}
    }
    @Override public void onCreate(Bundle args){String minutes=args==null?null:args.getString("soak");if(minutes!=null)soak=Integer.parseInt(minutes);only=args!=null&&"treasures".equals(args.getString("game"));lands=args!=null&&"bd2".equals(args.getString("game"));super.onCreate(args);start();}
    float[] point(float x,float y){int[] loc=new int[2];game.getLocationOnScreen(loc);float scale=Math.min(game.getWidth()/960f,game.getHeight()/540f);return new float[]{loc[0]+(game.getWidth()-960*scale)/2+x*scale,loc[1]+(game.getHeight()-540*scale)/2+y*scale};}
    void pointer(long start,int action,float[][] positions){
        MotionEvent.PointerProperties[] props=new MotionEvent.PointerProperties[positions.length];MotionEvent.PointerCoords[] coords=new MotionEvent.PointerCoords[positions.length];
        for(int i=0;i<positions.length;i++){props[i]=new MotionEvent.PointerProperties();props[i].id=i;props[i].toolType=MotionEvent.TOOL_TYPE_FINGER;coords[i]=new MotionEvent.PointerCoords();coords[i].x=positions[i][0];coords[i].y=positions[i][1];coords[i].pressure=1;coords[i].size=1;}
        MotionEvent event=MotionEvent.obtain(start,SystemClock.uptimeMillis(),action,positions.length,props,coords,0,0,1,1,0,0,InputDevice.SOURCE_TOUCHSCREEN,0);
        try{sendPointerSync(event);}finally{event.recycle();}
    }
    void stick(int axis,float value){
        MotionEvent.PointerProperties p=new MotionEvent.PointerProperties();MotionEvent.PointerCoords c=new MotionEvent.PointerCoords();c.setAxisValue(axis,value);long now=SystemClock.uptimeMillis();
        MotionEvent e=MotionEvent.obtain(now,now,MotionEvent.ACTION_MOVE,1,new MotionEvent.PointerProperties[]{p},new MotionEvent.PointerCoords[]{c},0,0,1,1,0,0,InputDevice.SOURCE_JOYSTICK,0);
        try{game.dispatchGenericMotionEvent(e);}finally{e.recycle();}
    }
    float[] key(String name)throws Exception{Method m=game.getClass().getDeclaredMethod("centre",String.class);m.setAccessible(true);float[] at=(float[])m.invoke(game,name);return point(at[0],at[1]);}
    File pictures(){File f=getTargetContext().getExternalFilesDir(null);return f!=null?f:getTargetContext().getCacheDir();} // no card on a bare emulator
    void screenshot(String name)throws Exception{Thread.sleep(150);android.graphics.Bitmap b=getUiAutomation().takeScreenshot();if(b!=null)try(OutputStream o=new FileOutputStream(new File(pictures(),name))){b.compress(android.graphics.Bitmap.CompressFormat.PNG,100,o);}finally{b.recycle();}}
    void tap(float x,float y)throws Exception{float[] p=point(x,y);long time=SystemClock.uptimeMillis();pointer(time,MotionEvent.ACTION_DOWN,new float[][]{p});pointer(time,MotionEvent.ACTION_UP,new float[][]{p});Thread.sleep(100);}
    int soak;
    /** "-e game treasures" runs only the checks of the second game. */
    boolean only;
    /** "-e game bd2" runs only the viewer of Brave Dwarves 2. */
    boolean lands;
    /** T-16..T-19: the first screen of every land, then a walk over many screens of three lands. */
    void bd2()throws Exception{
        Class<?> kinds=activity.getClassLoader().loadClass("org.braveopendwarves.data.GameKind");final Object third=kinds.getField("BD2").get(null);
        final Method play=activity.getClass().getDeclaredMethod("playGame",kinds),show=activity.getClass().getDeclaredMethod("showLand",String.class);play.setAccessible(true);show.setAccessible(true);
        main(()->play.invoke(activity,third));Thread.sleep(700);screenshot("bd2-lands.png");List<?> names=(List<?>)get(get(activity,"catalog"),"episodes");check(names.size()>=7,"lands are listed: "+names.size());
        int seen=0;
        for(Object land:names){main(()->show.invoke(activity,land));Object view=get(activity,"lands");waitFor(view);Thread.sleep(250);screenshot("bd2-"+land+".png");seen++;
            if(seen%4!=1)continue;
            final Method go=view.getClass().getDeclaredMethod("show",int.class,int.class),exists=view.getClass().getDeclaredMethod("exists",int.class,int.class);go.setAccessible(true);exists.setAccessible(true);int rooms=0;
            for(int a=0;a<80&&rooms<40;a++)for(int b=0;b<40&&rooms<40;b+=2){if(!(Boolean)exists.invoke(view,a,b))continue;final int x=a,y=b;main(()->go.invoke(view,x,y));waitFor(view);rooms++;if(rooms%13==0)screenshot("bd2-"+land+"-"+rooms+".png");}
            main(()->set(view,"framesDrawn",0L));long began=System.nanoTime();Thread.sleep(2000);final int n=rooms;
            main(()->report.append(String.format(Locale.ROOT,"MEASURE bd2 %s: %d screens, slowest to compose %d ms, %.1f fps, java %d kB, native %d kB%n",land,n,(Integer)get(view,"worstCompose"),(Long)get(view,"framesDrawn")/((System.nanoTime()-began)/1e9),(Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory())>>10,Debug.getNativeHeapAllocatedSize()>>10)));
        }
        Object view=get(activity,"lands");final int a=(Integer)get(view,"a"),b=(Integer)get(view,"b");main(()->{((View)view).dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN,KeyEvent.KEYCODE_DPAD_LEFT));((View)view).dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN,KeyEvent.KEYCODE_DPAD_RIGHT));});waitFor(view);
        check(Math.abs((Integer)get(view,"a")-a)<=1&&(Integer)get(view,"b")==b,"arrows go to neighbouring screens");
        final File runs=new File(activity.getFilesDir(),"bd2-run.bod");byte[] kept=null;if(runs.isFile()){kept=new byte[(int)runs.length()];try(DataInputStream in=new DataInputStream(new FileInputStream(runs))){in.readFully(kept);}}
        final File results=new File(activity.getFilesDir(),"bd2-scores.txt");byte[] table=null;if(results.isFile()){table=new byte[(int)results.length()];try(DataInputStream in=new DataInputStream(new FileInputStream(results))){in.readFully(table);}}
        final SharedPreferences progress=activity.getSharedPreferences("bd2",Context.MODE_PRIVATE);final Set<String> done=new HashSet<String>(progress.getStringSet("done",new HashSet<String>()));
        try{ // the player's own save, scores and progress are put back at the end
        // T-21, T-22: the hero walks, jumps and crosses screens in every land
        final Method start=activity.getClass().getDeclaredMethod("playLand",String.class);start.setAccessible(true);
        if(soak>0){landSoak(names,start);return;}
        for(Object land:names){
            main(()->start.invoke(activity,land));final Object game=get(activity,"lands");long since=System.currentTimeMillis();while(get(game,"world")==null&&System.currentTimeMillis()-since<20000)Thread.sleep(30);waitFor(game);Thread.sleep(1500);
            final Object world=get(game,"world");check(world!=null,"the hero stands in "+land);if(world==null)continue;screenshot("bd2-hero-"+land+".png");
            final int x=(Integer)get(world,"x");final Object before=get(world,"screen");boolean moved=false;main(()->set(game,"framesDrawn",0L));long began=System.nanoTime();
            final Object life=get(world,"life");int fired=0;main(()->((View)game).dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN,KeyEvent.KEYCODE_CTRL_LEFT)));
            for(int leg=0;leg<4;leg++){final int code=leg%2==0?KeyEvent.KEYCODE_DPAD_RIGHT:KeyEvent.KEYCODE_DPAD_LEFT;
                main(()->((View)game).dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN,code)));Thread.sleep(300);main(()->((View)game).dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN,KeyEvent.KEYCODE_SPACE)));Thread.sleep(200);
                if(leg==0)screenshot("bd2-jump-"+land+".png");if((Integer)get(world,"x")!=x||get(world,"screen")!=before)moved=true;for(int i=0;i<18;i++){Thread.sleep(50);fired=Math.max(fired,((List<?>)get(life,"shots")).size());}if(leg==1)screenshot("bd2-fight-"+land+".png");
                main(()->{((View)game).dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP,KeyEvent.KEYCODE_SPACE));((View)game).dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP,code));});}
            main(()->((View)game).dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP,KeyEvent.KEYCODE_CTRL_LEFT)));check(fired>0,"the hero shoots in "+land+": "+fired);
            check(moved,"the hero moves in "+land);final double rate=(Long)get(game,"framesDrawn")/((System.nanoTime()-began)/1e9);main(()->report.append(String.format(Locale.ROOT,"MEASURE bd2 hero %s: %.1f fps%n",land,rate)));
        }
        shop(names.get(0));
        } finally { final Method list=activity.getClass().getDeclaredMethod("showLands");list.setAccessible(true);main(()->list.invoke(activity));runs.delete();new File(runs.getPath()+".bak").delete();if(kept!=null)try(OutputStream o=new FileOutputStream(runs)){o.write(kept);}results.delete();new File(results.getPath()+".bak").delete();if(table!=null)try(OutputStream o=new FileOutputStream(results)){o.write(table);}progress.edit().putStringSet("done",done).commit(); }
    }
    /** T-42: "-e game bd2 -e soak 120" plays random input, another land every minute, and reports memory and frame rate. */
    private void landSoak(List<?> names,final Method start)throws Exception{
        final Random random=new Random(7);final int[] keys={KeyEvent.KEYCODE_DPAD_LEFT,KeyEvent.KEYCODE_DPAD_RIGHT,KeyEvent.KEYCODE_DPAD_UP,KeyEvent.KEYCODE_DPAD_DOWN,KeyEvent.KEYCODE_SPACE,KeyEvent.KEYCODE_CTRL_LEFT};
        for(int minute=0;minute<soak;minute++){
            final Object land=names.get(minute%names.size());main(()->start.invoke(activity,land));final Object view=get(activity,"lands");long since=System.currentTimeMillis();while(get(view,"world")==null&&System.currentTimeMillis()-since<20000)Thread.sleep(30);waitFor(view);
            final Object world=get(view,"world"),pages=get(view,"pages");check(world!=null,"soak: "+land+" opens");if(world==null)continue;final long first=(Long)get(world,"tick");final Set<Object> rooms=new HashSet<Object>();main(()->set(view,"framesDrawn",0L));long began=System.nanoTime();
            for(int i=0;i<200;i++){main(()->{set(world,"health",100);rooms.add(get(world,"screen"));if(!"NONE".equals(String.valueOf(get(pages,"page"))))activity.onBackPressed();
                int way=random.nextInt(5);boolean[] held={way==0||way==1,way>1,random.nextInt(4)==0,random.nextInt(6)==0,random.nextInt(2)==0,random.nextInt(3)==0};
                for(int k=0;k<keys.length;k++)((View)view).dispatchKeyEvent(new KeyEvent(held[k]?KeyEvent.ACTION_DOWN:KeyEvent.ACTION_UP,keys[k]));});Thread.sleep(280);if(get(activity,"lands")!=view)break;}
            Runtime.getRuntime().gc();double seconds=(System.nanoTime()-began)/1e9;String line=String.format(Locale.ROOT,"SOAK bd2 %d min, %s: %.1f fps, %d screens, java %d kB, native %d kB%n",minute+1,land,(Long)get(view,"framesDrawn")/seconds,rooms.size(),(Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory())>>10,Debug.getNativeHeapAllocatedSize()>>10);
            report.append(line);android.util.Log.i("BodSoak",line.trim());check((Long)get(world,"tick")>first+1000,"soak: the game of "+land+" runs: "+((Long)get(world,"tick")-first));waitFor(view);
        }
    }
    private void press(final Object view,final int code)throws Exception{main(()->{((View)view).dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN,code));((View)view).dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP,code));});}
    private void tap(final Object view,final float x,final float y)throws Exception{final float s=((Number)get(view,"scale")).floatValue(),ox=((Number)get(view,"ox")).floatValue(),oy=((Number)get(view,"oy")).floatValue();main(()->{long t=SystemClock.uptimeMillis();for(int action=0;action<2;action++){MotionEvent e=MotionEvent.obtain(t,t,action,ox+x*s,oy+y*s,0);((View)view).dispatchTouchEvent(e);e.recycle();}});}
    /** T-25, T-26, T-33, T-36: sounds, the shop, the slot machine, the map and a save after leaving the land. */
    private void shop(final Object land)throws Exception{
        final Method start=activity.getClass().getDeclaredMethod("playLand",String.class);start.setAccessible(true);main(()->start.invoke(activity,land));final Object game=get(activity,"lands");
        long since=System.currentTimeMillis();while(get(game,"world")==null&&System.currentTimeMillis()-since<20000)Thread.sleep(30);waitFor(game);final Object world=get(game,"world"),pages=get(game,"pages");Thread.sleep(1200);
        final Object sounds=get(activity,"landSounds");final Method loaded=sounds.getClass().getDeclaredMethod("loaded");loaded.setAccessible(true);final int[] n={0};since=System.currentTimeMillis();while(n[0]<61&&System.currentTimeMillis()-since<30000){main(()->n[0]=(Integer)loaded.invoke(sounds));Thread.sleep(100);}check(n[0]>=61,"sounds of the lands are loaded: "+n[0]);check((Integer)get(sounds,"played")>0,"sounds were played: "+get(sounds,"played"));
        main(()->{set(world,"score",100000);set(world,"shopAsked",true);});Thread.sleep(500);check("SHOP".equals(String.valueOf(get(pages,"page"))),"the shop opens");screenshot("bd2-shop.png");
        for(int i=0;i<6;i++){tap(game,70+i%3*225+100,95+i/3*190+60);Thread.sleep(120);}screenshot("bd2-shop-bought.png");check((Integer)get(world,"score")<100000,"goods are paid for: "+get(world,"score"));
        tap(game,260,545);Thread.sleep(200);check("SLOTS".equals(String.valueOf(get(pages,"page"))),"the slot machine opens");for(int i=0;i<8;i++)tap(game,260,545);Thread.sleep(200);check((Integer)get(world,"bet")==800,"eight stakes: "+get(world,"bet"));screenshot("bd2-slots.png");
        main(()->activity.onBackPressed());Thread.sleep(150);check("SHOP".equals(String.valueOf(get(pages,"page"))),"back to the shop");main(()->activity.onBackPressed());Thread.sleep(700);check("NONE".equals(String.valueOf(get(pages,"page"))),"back to the game");screenshot("bd2-panel.png");
        main(()->{set(world,"map",true);set(world,"compass",true);set(world,"pendant",true);});main(()->activity.onBackPressed());Thread.sleep(400);check("PAUSE".equals(String.valueOf(get(pages,"page"))),"the pause opens");screenshot("bd2-map.png");
        final long t=(Long)get(world,"tick");Thread.sleep(500);check(t==(Long)get(world,"tick"),"the game waits in the pause");final int money=(Integer)get(world,"score");
        tap(game,540,545);Thread.sleep(400);check(get(activity,"lands")==null,"back to the list of lands");screenshot("bd2-continue.png");
        final Method read=activity.getClass().getDeclaredMethod("landSave"),open=activity.getClass().getDeclaredMethod("openLand",String.class,boolean.class,int.class,byte[].class);read.setAccessible(true);open.setAccessible(true);final Object save=read.invoke(activity);check(save!=null,"the land is saved");
        main(()->open.invoke(activity,land,true,1,save));final Object again=get(activity,"lands");since=System.currentTimeMillis();while(get(again,"world")==null&&System.currentTimeMillis()-since<20000)Thread.sleep(30);waitFor(again);Thread.sleep(500);
        check((Integer)get(get(again,"world"),"score")>=money&&(Boolean)get(get(again,"world"),"map"),"the save brings back the score and the map");
        final Object live=get(again,"world"),sheet=get(again,"pages"),dust=get(live,"dust");final Method blast=dust.getClass().getDeclaredMethod("explosion",float.class,float.class);blast.setAccessible(true);main(()->blast.invoke(dust,400f,250f));Thread.sleep(200);screenshot("bd2-dust.png");
        main(()->set(live,"ended",true));Thread.sleep(500);check("DONE".equals(String.valueOf(get(sheet,"page"))),"the page of a finished land");screenshot("bd2-done.png");tap(again,400,545);Thread.sleep(400);check("SCORES".equals(String.valueOf(get(sheet,"page"))),"the scores follow");screenshot("bd2-scores.png");check(!new File(activity.getFilesDir(),"bd2-run.bod").exists(),"a finished land leaves no save");
        final Object pageNames=sheet.getClass().getDeclaredClasses();for(Class<?> k:(Class<?>[])pageNames)if(k.isEnum()){final Object happy=k.getEnumConstants()[5];final Method show=sheet.getClass().getDeclaredMethod("show",k);show.setAccessible(true);main(()->show.invoke(sheet,happy));Thread.sleep(400);screenshot("bd2-happy.png");}
        tap(again,400,560);Thread.sleep(200);tap(again,400,545);Thread.sleep(400);check(get(activity,"lands")==null,"back to the lands after the scores");
        for(String page:new String[]{"showLandHelp","showLandScores","showLandCredits"}){final Method m=activity.getClass().getDeclaredMethod(page);m.setAccessible(true);main(()->m.invoke(activity));Thread.sleep(400);screenshot("bd2-"+page+".png");}
        main(()->activity.onBackPressed());Thread.sleep(200);
    }
    private void waitFor(Object view)throws Exception{
        final Method ready=view.getClass().getDeclaredMethod("ready"),error=view.getClass().getDeclaredMethod("error");ready.setAccessible(true);error.setAccessible(true);long since=System.currentTimeMillis();final boolean[] done={false};
        while(!done[0]&&System.currentTimeMillis()-since<20000){main(()->done[0]=(Boolean)ready.invoke(view));if(!done[0])Thread.sleep(20);}
        final Object[] e={null};main(()->e[0]=error.invoke(view));if(!done[0]||e[0]!=null)check(false,"screen "+get(view,"a")+","+get(view,"b")+": "+e[0]);
    }
    SharedPreferences library;String chosen="";
    /** X-14: Back for Treasures in the live view: menu, both heroes, every boss, frame rate. */
    void treasures()throws Exception{
        Class<?> kinds=activity.getClassLoader().loadClass("org.braveopendwarves.data.GameKind");final Object second=kinds.getField("TREASURES").get(null);
        screenshot("treasures-choice.png");
        final Method play=activity.getClass().getDeclaredMethod("playGame",kinds);play.setAccessible(true);main(()->play.invoke(activity,second));Thread.sleep(700);screenshot("treasures-title.png");
        Object menu=get(activity,"menu");final Method show=menu.getClass().getDeclaredMethod("show",menu.getClass().getClassLoader().loadClass("org.braveopendwarves.MenuView$Screen"));show.setAccessible(true);
        for(Object page:menu.getClass().getClassLoader().loadClass("org.braveopendwarves.MenuView$Screen").getEnumConstants()){String n=page.toString();if(n.equals("TITLE")||n.equals("SCORES")||n.equals("ENDING"))continue;main(()->{show.invoke(menu,page);((View)menu).invalidate();});Thread.sleep(300);screenshot("treasures-"+n.toLowerCase(Locale.ROOT)+".png");main(()->check(get(menu,"error")==null,"page "+page+" loads: "+get(menu,"error")));}
        {final Method hiscores=activity.getClass().getDeclaredMethod("showHiscores",int.class),ending=activity.getClass().getDeclaredMethod("showEnding",int.class);hiscores.setAccessible(true);ending.setAccessible(true);
            main(()->hiscores.invoke(activity,-1));Thread.sleep(500);screenshot("treasures-scores.png");main(()->{Object m=get(activity,"menu");check(get(m,"error")==null,"scores load: "+get(m,"error"));ending.invoke(activity,1234);});Thread.sleep(9000);screenshot("treasures-ending.png");main(()->{Object m=get(activity,"menu");check(get(m,"error")==null&&(Integer)get(get(m,"ending"),"tick")>300,"the ending rolls: "+get(m,"error"));play.invoke(activity,second);});Thread.sleep(300);}
        Object music=get(activity,"musicPlayer");Method playMusic=activity.getClass().getDeclaredMethod("music",String.class),frames=music.getClass().getDeclaredMethod("framesWritten");playMusic.setAccessible(true);frames.setAccessible(true);
        for(String track:new String[]{"Data/Music/B_DSTRM.mo3","Data/Music/B_HIGHW.mo3","Data/Music/3DGNOM16.mo3","list"}){
            main(()->playMusic.invoke(activity,track));long since=System.currentTimeMillis();while((Long)frames.invoke(music)<88200&&System.currentTimeMillis()-since<12000)Thread.sleep(20);
            check((Long)frames.invoke(music)>=88200,"MO3 music plays "+track+", two seconds after "+(System.currentTimeMillis()-since)+" ms");}
        int silent=0;int[] ids=(int[])get(activity,"soundIds");for(int id:ids)if(id==0)silent++;check(silent==0,"every sample loads, silent: "+silent);Thread.sleep(1500);check(((Set<?>)get(activity,"loadedSounds")).size()==ids.length,"every OGG is decoded: "+((Set<?>)get(activity,"loadedSounds")).size()+" of "+ids.length);
        final Method start=activity.getClass().getDeclaredMethod("startCampaign",boolean.class);start.setAccessible(true);
        if(soak>0){main(()->{start.invoke(activity,true);game=(View)get(activity,"original");rules.game=game;});Thread.sleep(900);soak(get(game,"session"));return;}
        for(int hero=0;hero<2;hero++){final boolean wizard=hero==0;main(()->{start.invoke(activity,wizard);game=(View)get(activity,"original");});Thread.sleep(900);
            {Object run=get(game,"session");main(()->check((Integer)get(run,"chapterPicture")==1,"the world picture opens the chapter"));screenshot("treasures-chapter.png");tap(480,300);Thread.sleep(400);main(()->check((Integer)get(run,"chapterPicture")==0,"a touch closes it"));}
            screenshot("treasures-map1-"+(wizard?"wizard":"warrior")+".png");Object s=get(game,"session");
            main(()->{((List<?>)get(get(s,"combat"),"foes")).clear();set(s,"right",true);});Thread.sleep(500);screenshot("treasures-walk-"+hero+".png");main(()->{set(s,"right",false);set(s,"jumpHeld",true);set(s,"jump",true);});Thread.sleep(220);main(()->set(get(get(game,"session"),"combat"),"immunity",0f));screenshot("treasures-jump-"+hero+".png");
            main(()->{set(s,"jumpHeld",false);set(s,"fire",true);});Thread.sleep(700);main(()->set(get(get(game,"session"),"combat"),"immunity",0f));screenshot("treasures-fire-"+hero+".png");main(()->{set(s,"fire",false);int[] powers=(int[])get(get(s,"combat"),"abilityLevels");for(int i=0;i<4;i++)powers[i]=i;set(s,"choosing",true);});Thread.sleep(200);screenshot("treasures-book-"+hero+".png");main(()->{set(s,"choosing",false);check(get(s,"error")==null,"no error: "+get(s,"error"));check(!(Boolean)get(game,"broken"),"the view works");});}
        Object s=get(game,"session");set(s,"readOnly",true);final Method load=s.getClass().getMethod("load",int.class);
        for(int map:new int[]{4,20,29,45,62,20,40,60,80,100}){final int m=map-1;main(()->{load.invoke(s,m);Object w=get(s,"combat");set(w,"immunity",60f);if((m+1)%20==0)for(Object f:(List<?>)get(w,"foes"))if((Integer)get(f,"type")>=8){float width=((Number)f.getClass().getMethod("width").invoke(f)).floatValue();set(s,"heroX",Math.max(60f,(Float)get(f,"x")-160));set(s,"heroFeet",(Float)get(f,"y")+((Number)f.getClass().getMethod("height").invoke(f)).floatValue()-1);}
                set(game,"framesDrawn",0L);set(game,"workNanos",0L);game.invalidate();});long began=System.nanoTime();Thread.sleep(2500);
            screenshot("treasures-map"+map+".png");main(()->{long drawn=(Long)get(game,"framesDrawn");report.append(String.format(Locale.ROOT,"MEASURE treasures map %d: %.1f fps, work %.1f ms%n",m+1,drawn/((System.nanoTime()-began)/1e9),(Long)get(game,"workNanos")/1e6/Math.max(1,drawn)));check(get(s,"error")==null&&!(Boolean)get(game,"broken"),"map "+(m+1)+" plays: "+get(s,"error"));});}
        final Method back=activity.getClass().getDeclaredMethod("playGame",kinds);back.setAccessible(true);main(()->back.invoke(activity,kinds.getField("ONE").get(null)));check(new File(getTargetContext().getFilesDir(),"treasures-run.bod").isFile(),"the second game has its own save");
    }
    /** P-19: "-e soak 60" plays random input on changing maps in the live view and reports memory and frame rate every minute. */
    void soak(Object session)throws Exception{
        Method load=session.getClass().getMethod("load",int.class);Random random=new Random(5);int maps=((List<?>)get(session,"levels")).size();set(session,"readOnly",true);
        for(int minute=0;minute<soak;minute++){
            final int m=minute%maps;main(()->{set(session,"wizard",random.nextBoolean());load.invoke(session,m);set(game,"overview",false);set(game,"paused",false);set(game,"framesDrawn",0L);set(game,"worstNanos",0L);game.invalidate();});long began=System.nanoTime();
            for(int i=0;i<200;i++){main(()->{int way=random.nextInt(4);set(game,"left",way==0);set(game,"right",way==1||way==2);set(game,"up",random.nextInt(3)==0);set(game,"down",random.nextInt(5)==0);set(game,"jump",random.nextInt(3)==0);set(game,"fire",random.nextInt(3)==0);set(get(game,"combat"),"health",20);});Thread.sleep(290);}
            Runtime.getRuntime().gc();long java=(Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory())>>10,nativeKb=Debug.getNativeHeapAllocatedSize()>>10;double seconds=(System.nanoTime()-began)/1e9;
            String line=String.format(Locale.ROOT,"SOAK %d min, map %d: %.1f fps, worst %.0f ms, java %d kB, native %d kB%n",minute+1,m+1,(Long)get(game,"framesDrawn")/seconds,(Long)get(game,"worstNanos")/1e6,java,nativeKb);report.append(line);android.util.Log.i("BodSoak",line.trim());
            main(()->{check(!(Boolean)get(game,"broken"),"soak minute without a defect");});
        }
    }
    @Override public void onStart(){
        Bundle result=new Bundle();File folder=getTargetContext().getFilesDir();File[] files={new File(folder,"run.bod"),new File(folder,"run.bod.bak"),new File(folder,"run.bod.tmp")};byte[][] backup=new byte[files.length][];boolean backed=false;int code=Activity.RESULT_OK;
        try{
            for(int i=0;i<files.length;i++)backup[i]=read(files[i]);backed=true;
            Intent intent=new Intent().setClassName("org.braveopendwarves","org.braveopendwarves.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            library=getTargetContext().getSharedPreferences("library",Context.MODE_PRIVATE);chosen=library.getString("game","");library.edit().putString("game","").commit();
            File handed=new File(pictures(),"Treasures.dat"),second=new File(folder,"Treasures.dat"); // put there by adb; the app keeps its copy
            if(handed.isFile()&&!second.isFile()){try(InputStream in=new FileInputStream(handed);OutputStream out=new FileOutputStream(second)){byte[] part=new byte[65536];int n;while((n=in.read(part))>0)out.write(part,0,n);}}
            File handed2=new File(pictures(),"BD2.dat"),third=new File(folder,"BD2.dat");
            if(lands&&handed2.isFile()&&!third.isFile())try(InputStream in=new FileInputStream(handed2);OutputStream out=new FileOutputStream(third)){byte[] part=new byte[65536];int n;while((n=in.read(part))>0)out.write(part,0,n);}
            activity=startActivitySync(intent);
            if(lands&&third.isFile()){bd2();throw new InterruptedIOException("bd2 done");}
            if(only&&second.isFile()){treasures();throw new InterruptedIOException("treasures done");}
            main(()->{
                Object archive=get(activity,"archive");check(archive!=null,"original archive remains imported");
                Class<?> cls=activity.getClassLoader().loadClass("org.braveopendwarves.OriginalGameView");Constructor<?> constructor=cls.getDeclaredConstructors()[0];constructor.setAccessible(true);
                game=(View)constructor.newInstance(activity,archive);rules.game=game;set(activity,"original",game);activity.setContentView(game);
                Object combat=get(game,"combat");((List<?>)get(combat,"foes")).clear();
            });
            Thread.sleep(200);
            if(soak>0){soak(get(game,"session"));throw new InterruptedIOException("soak done");}
            final float[] before={0};main(()->{before[0]=(Float)get(game,"x");});
            final float[][] keys=new float[2][];main(()->{keys[0]=key("RIGHT");keys[1]=key("FIRE");});float[] right=keys[0],attack=keys[1];long start=SystemClock.uptimeMillis();
            pointer(start,MotionEvent.ACTION_DOWN,new float[][]{right});pointer(start,MotionEvent.ACTION_POINTER_DOWN|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),new float[][]{right,attack});Thread.sleep(400);
            main(()->{check((Float)get(game,"x")>before[0]+25,"two-finger movement advances hero");check((Boolean)get(game,"fire"),"second pointer holds attack");check((Float)get(get(game,"combat"),"cooldown")>0,"attack fires while moving");});
            pointer(start,MotionEvent.ACTION_POINTER_UP|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),new float[][]{right,attack});pointer(start,MotionEvent.ACTION_UP,new float[][]{right});
            main(()->{check(!(Boolean)get(game,"right")&&!(Boolean)get(game,"fire"),"releasing fingers clears movement and attack");});
            main(()->{Object combat=get(game,"combat");set(combat,"health",0);game.invalidate();});Thread.sleep(1500);tap(380,290);
            main(()->{check((Integer)get(get(game,"combat"),"health")==20,"retry restores health after death");set(game,"paused",true);});
            main(()->{set(game,"x",128f);set(get(game,"combat"),"health",3);call(game,"save");set(game,"x",256f);set(get(game,"combat"),"health",1);call(game,"restore");check(Math.abs((Float)get(game,"x")-128)<.1f,"checkpoint restores position");check((Integer)get(get(game,"combat"),"health")==3,"checkpoint restores health");check((Boolean)get(game,"paused"),"restored game starts paused");});
            main(()->{rules.run();game.invalidate();});
            main(()->{set(game,"paused",false);game.invalidate();});Thread.sleep(100);screenshot("controls.png");tap(42,44);main(()->check((Boolean)get(get(game,"session"),"choosing"),"touching the spell opens the weapon panel"));screenshot("spell-panel.png");tap(288+31+96+20,127+109+20);main(()->{check((Integer)get(get(game,"combat"),"selectedSpell")==1&&!(Boolean)get(get(game,"session"),"choosing"),"touching a picture chooses the unlocked spell");set(game,"paused",true);game.invalidate();});
            android.graphics.Bitmap spellScreen=getUiAutomation().takeScreenshot();if(spellScreen!=null){try(OutputStream output=new FileOutputStream(new File(pictures(),"spell-ui.png"))){spellScreen.compress(android.graphics.Bitmap.CompressFormat.PNG,100,output);}finally{spellScreen.recycle();}}
            main(()->{Method renderLoad=game.getClass().getDeclaredMethod("load",int.class);renderLoad.setAccessible(true);renderLoad.invoke(game,29);Object renderCombat=get(game,"combat"),renderSpider=null;for(Object foe:(List<?>)get(renderCombat,"foes"))if((Integer)get(foe,"type")==8)renderSpider=foe;if(renderSpider==null)throw new AssertionError("Spider render fixture missing");set(game,"overview",false);set(game,"x",(Float)get(renderSpider,"x")-150);set(game,"y",(Float)get(renderSpider,"y")+20);set(renderSpider,"direction",1);set(renderSpider,"minotaurAnimation",1);set(renderSpider,"animClock",5f/75);renderFrame("spider-walk-render.png");set(renderSpider,"attackTime",29f/75);set(renderSpider,"minotaurAnimation",3);set(renderSpider,"animClock",0f);renderFrame("spider-shot-render.png");set(renderSpider,"hp",0);set(renderSpider,"attackTime",0f);set(renderSpider,"respawnTime",150000f);set(renderSpider,"minotaurAnimation",7);set(renderSpider,"animClock",0f);renderFrame("spider-dead-render.png");});
            main(()->{Method fireRenderLoad=game.getClass().getDeclaredMethod("load",int.class);fireRenderLoad.setAccessible(true);fireRenderLoad.invoke(game,39);Object renderFire=((List<?>)get(get(game,"combat"),"foes")).get(0);set(game,"overview",false);set(game,"x",(Float)get(renderFire,"x")-150);set(game,"y",(Float)get(renderFire,"y")+20);set(renderFire,"direction",1);set(renderFire,"minotaurAnimation",1);set(renderFire,"animClock",7f/75);renderFrame("fire-walk-render.png");set(renderFire,"attackTime",79f/75);set(renderFire,"minotaurAnimation",3);set(renderFire,"animClock",0f);renderFrame("fire-cast-render.png");set(renderFire,"hp",0);set(renderFire,"attackTime",0f);set(renderFire,"minotaurAnimation",7);set(renderFire,"animClock",0f);renderFrame("fire-dead-render.png");});
            main(()->{Method lichRenderLoad=game.getClass().getDeclaredMethod("load",int.class);lichRenderLoad.setAccessible(true);lichRenderLoad.invoke(game,49);Object renderReturningLich=((List<?>)get(get(game,"combat"),"foes")).get(0);set(game,"overview",false);set(game,"x",(Float)get(renderReturningLich,"x")-150);set(game,"y",(Float)get(renderReturningLich,"y")+20);set(renderReturningLich,"minotaurAnimation",2);set(renderReturningLich,"animClock",0f);set(renderReturningLich,"hiddenTime",100f/75);set(renderReturningLich,"contactActive",false);renderFrame("lich-return-render.png");});
            main(()->{Method lichAnmRenderLoad=game.getClass().getDeclaredMethod("load",int.class);lichAnmRenderLoad.setAccessible(true);lichAnmRenderLoad.invoke(game,49);Object renderAnimatedLich=((List<?>)get(get(game,"combat"),"foes")).get(0);set(game,"overview",false);set(game,"x",(Float)get(renderAnimatedLich,"x")-150);set(game,"y",(Float)get(renderAnimatedLich,"y")+20);set(renderAnimatedLich,"direction",1);set(renderAnimatedLich,"minotaurAnimation",1);set(renderAnimatedLich,"animClock",17f/75);renderFrame("lich-walk-render.png");set(renderAnimatedLich,"direction",-1);set(renderAnimatedLich,"attackTime",.5f);set(renderAnimatedLich,"minotaurAnimation",4);set(renderAnimatedLich,"animClock",0f);renderFrame("lich-cast-render.png");set(renderAnimatedLich,"direction",1);set(renderAnimatedLich,"attackTime",0f);set(renderAnimatedLich,"vy",300f);set(renderAnimatedLich,"minotaurAnimation",129);set(renderAnimatedLich,"animClock",17f/75);renderFrame("lich-fall-render.png");});
            main(()->{Method wormRenderLoad=game.getClass().getDeclaredMethod("load",int.class);wormRenderLoad.setAccessible(true);wormRenderLoad.invoke(game,9);Object renderWorm=((List<?>)get(get(game,"combat"),"foes")).get(0);set(game,"overview",false);set(game,"x",(Float)get(renderWorm,"x")-150);set(game,"y",(Float)get(renderWorm,"y")+20);set(renderWorm,"direction",1);set(renderWorm,"minotaurAnimation",1);set(renderWorm,"animClock",34f/75);renderFrame("worm-walk-render.png");set(renderWorm,"attackTime",79f/75);set(renderWorm,"minotaurAnimation",3);set(renderWorm,"animClock",17f/75);renderFrame("worm-attack-render.png");set(renderWorm,"hp",0);set(renderWorm,"attackTime",0f);set(renderWorm,"direction",-1);set(renderWorm,"minotaurAnimation",8);set(renderWorm,"animClock",0f);renderFrame("worm-dead-render.png");});
            // W-10a: flag 0x100 cells, theme 3 at counter 0 and 132 (periods 100..131), theme 1 for comparison.
            main(()->{Method l=game.getClass().getDeclaredMethod("load",int.class);l.setAccessible(true);l.invoke(game,0);set(game,"overview",false);Object fx=get(get(game,"combat"),"particles");float hx=(Float)get(game,"x"),hy=(Float)get(game,"y");
                Method burst=fx.getClass().getDeclaredMethod("burst",float.class,float.class,int.class,int.class),hit=fx.getClass().getDeclaredMethod("hit",float.class,float.class);burst.setAccessible(true);hit.setAccessible(true);
                burst.invoke(fx,hx+80,hy+20,255,0);burst.invoke(fx,hx+150,hy+20,254,0);burst.invoke(fx,hx+190,hy+20,253,0);for(int i=0;i<5;i++)hit.invoke(fx,hx+240,hy+20);
                Method tick=fx.getClass().getDeclaredMethod("update");tick.setAccessible(true);
                android.view.View view=(android.view.View)game;for(int i=0;i<12;i++)tick.invoke(fx);
                android.graphics.Bitmap full=android.graphics.Bitmap.createBitmap(view.getWidth(),view.getHeight(),android.graphics.Bitmap.Config.ARGB_8888);set(game,"paused",true);view.draw(new android.graphics.Canvas(full));
                try(OutputStream o=new FileOutputStream(new File(pictures(),"particles.png"))){full.compress(android.graphics.Bitmap.CompressFormat.PNG,100,o);}
                int drawn=0;for(Object p:(Object[])get(fx,"slots")){Method src=p.getClass().getDeclaredMethod("source");src.setAccessible(true);if(src.invoke(p)!=null)drawn++;}check(drawn>=40,"particles drawn on device: "+drawn);});
            main(()->{Method l=game.getClass().getDeclaredMethod("load",int.class);l.setAccessible(true);l.invoke(game,20);set(game,"overview",false);set(game,"x",2*64f);set(game,"y",2*64f);set(get(game,"session"),"time",0f);renderFrame("blink-theme3-a.png");});
            main(()->{Method l=game.getClass().getDeclaredMethod("load",int.class);l.setAccessible(true);l.invoke(game,20);set(game,"overview",false);set(game,"x",2*64f);set(game,"y",2*64f);set(get(game,"session"),"time",132f/75);renderFrame("blink-theme3-b.png");});
            main(()->{Method l=game.getClass().getDeclaredMethod("load",int.class);l.setAccessible(true);l.invoke(game,0);set(game,"overview",false);set(game,"x",1*64f);set(game,"y",1*64f);set(get(game,"session"),"time",0f);renderFrame("blink-theme1.png");});main(()->{Method l=game.getClass().getDeclaredMethod("load",int.class);l.setAccessible(true);l.invoke(game,2);set(game,"overview",false);set(game,"x",128f);set(game,"y",846f);renderFrame("items-map3.png");});for(int wait=0;wait<100&&((Set<?>)get(activity,"loadedSounds")).size()<30;wait++)Thread.sleep(100);check(((Set<?>)get(activity,"loadedSounds")).size()==30,"all thirty samples load on device");
            Object music=get(activity,"musicPlayer");Method playMusic=activity.getClass().getDeclaredMethod("music",String.class),frames=music.getClass().getDeclaredMethod("framesWritten"),pauseMusic=music.getClass().getDeclaredMethod("setPaused",boolean.class);
            playMusic.setAccessible(true);frames.setAccessible(true);pauseMusic.setAccessible(true);
            for(String track:new String[]{"boss_theme.it","GNOM2.IT","GNOM3.IT","GNOM7.IT","GNOM8.IT","GNOM9.IT","happy_end.it"}){
                main(()->playMusic.invoke(activity,"Data/Music/"+track));long since=System.currentTimeMillis();
                while((Long)frames.invoke(music)<44100&&System.currentTimeMillis()-since<8000)Thread.sleep(20);
                check((Long)frames.invoke(music)>=44100,"music plays "+track+" on device");
            }
            Object worker=get(music,"worker");main(()->playMusic.invoke(activity,"Data/Music/happy_end.it"));check(get(music,"worker")==worker,"the same track does not restart");
            main(()->pauseMusic.invoke(music,true));Thread.sleep(400);long held=(Long)frames.invoke(music);Thread.sleep(400);check((Long)frames.invoke(music)==held,"paused music stands still");
            main(()->pauseMusic.invoke(music,false));Thread.sleep(600);check((Long)frames.invoke(music)>held,"music resumes");
            // Hero pictures: warrior blows with every weapon, the shield sheet and death, stepped by hand on map 1.
            Object pose=get(game,"session");Method step=pose.getClass().getMethod("step"),loadMap=pose.getClass().getMethod("load",int.class);
            main(()->{loadMap.invoke(pose,0);set(game,"wizard",false);Object w=get(game,"combat");int[] levels=(int[])get(w,"abilityLevels"),energy=(int[])get(w,"energy");for(int k=0;k<4;k++){levels[k]=3;energy[k]=50;}game.invalidate();});
            for(int k=0;k<4;k++){final int weapon=k;main(()->{set(get(game,"combat"),"selectedSpell",weapon);set(game,"paused",false);set(game,"fire",true);for(int i=0;i<14;i++)step.invoke(pose);set(game,"fire",false);set(game,"paused",true);game.invalidate();});screenshot("warrior-"+k+".png");main(()->{set(game,"paused",false);for(int i=0;i<60;i++)step.invoke(pose);set(game,"paused",true);});}
            main(()->{set(get(game,"combat"),"health",0);set(game,"paused",false);for(int i=0;i<30;i++)step.invoke(pose);set(game,"paused",true);game.invalidate();});screenshot("warrior-death.png");
            main(()->check(get(pose,"error")==null,"hero sheets load on device"));
            // V-03: a real finger on JUMP; holding it longer lifts the hero higher.
            final float[] jumpAt=new float[2],highest=new float[2];
            for(int k=0;k<2;k++){final int hold=k==0?40:600,n=k;
                main(()->{loadMap.invoke(pose,0);((List<?>)get(get(game,"combat"),"foes")).clear();set(game,"overview",false);set(game,"paused",false);float[] at=key("JUMP");jumpAt[0]=at[0];jumpAt[1]=at[1];game.invalidate();});Thread.sleep(500);
                final float[] from={0};main(()->{from[0]=(Float)get(game,"y");highest[n]=0;});float[][] finger={{jumpAt[0],jumpAt[1]}};long touch=SystemClock.uptimeMillis();pointer(touch,MotionEvent.ACTION_DOWN,finger);boolean down=true;
                while(SystemClock.uptimeMillis()-touch<1500){if(down&&SystemClock.uptimeMillis()-touch>=hold){pointer(touch,MotionEvent.ACTION_UP,finger);down=false;}main(()->{highest[n]=Math.max(highest[n],from[0]-(Float)get(game,"y"));});Thread.sleep(8);}
            }
            report.append(String.format(Locale.ROOT,"MEASURE jump: short press %.0f px, long press %.0f px%n",highest[0],highest[1]));check(highest[1]>highest[0]+30, /* a 40 ms tap can end before the first step when a frame is late: 0 to 8 px */ "holding the jump button gives a higher jump");
            // P-13: pad keys through the real input queue, and the stick.
            main(()->{loadMap.invoke(pose,0);((List<?>)get(get(game,"combat"),"foes")).clear();set(game,"overview",false);set(game,"paused",false);((android.view.View)game).requestFocus();game.invalidate();});Thread.sleep(300);
            final float[] padX={0};main(()->{check(((android.view.View)game).hasFocus(),"the game view has the key focus");padX[0]=(Float)get(game,"x");});
            sendKeySync(new android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN,22));Thread.sleep(400);main(()->check((Boolean)get(game,"right"),"pad right is held"));sendKeySync(new android.view.KeyEvent(android.view.KeyEvent.ACTION_UP,22));
            main(()->check(!(Boolean)get(game,"right")&&(Float)get(game,"x")>padX[0]+20,"pad moves the hero and lets go"));
            sendKeySync(new android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN,96));main(()->check((Boolean)get(game,"jumpHeld"),"pad A jumps"));sendKeySync(new android.view.KeyEvent(android.view.KeyEvent.ACTION_UP,96));
            sendKeyDownUpSync(108);main(()->check((Boolean)get(game,"paused"),"pad START pauses"));sendKeyDownUpSync(96);main(()->check(!(Boolean)get(game,"paused"),"pad A leaves the pause"));
            // The left stick and the hat, as a pad reports them.
            for(int axis:new int[]{MotionEvent.AXIS_X,MotionEvent.AXIS_HAT_X})main(()->{
                stick(axis,1);check((Boolean)get(game,"right")&&!(Boolean)get(game,"left"),"stick right, axis "+axis);
                stick(axis,-1);check((Boolean)get(game,"left")&&!(Boolean)get(game,"right"),"stick left, axis "+axis);
                stick(axis,.2f);check(!(Boolean)get(game,"left")&&!(Boolean)get(game,"right"),"stick at rest, axis "+axis);
            });
            // M-06, M-07: English pictures of the game, the options and the control settings; the player's language comes back afterwards.
            Field english=activity.getClassLoader().loadClass("org.braveopendwarves.data.Texts").getField("english");boolean language=english.getBoolean(null);
            try{main(()->{english.setBoolean(null,true);set(get(game,"controls"),"contrast",true);set(game,"paused",false);game.invalidate();});screenshot("english-game.png");
                main(()->{set(get(game,"controls"),"contrast",false);Method settings=activity.getClass().getDeclaredMethod("showControlSettings");settings.setAccessible(true);settings.invoke(activity);});Thread.sleep(500);screenshot("english-controls.png");sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK);Thread.sleep(400);
            }finally{main(()->english.setBoolean(null,language));}
            main(()->game.requestFocus());
            // P-17: going to the background with a button held.
            sendKeySync(new android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN,22));
            main(()->{callActivityOnPause(activity);check((Boolean)get(game,"paused")&&!(Boolean)get(game,"right"),"the background pauses and lets go of keys");callActivityOnResume(activity);});
            sendKeySync(new android.view.KeyEvent(android.view.KeyEvent.ACTION_UP,22));
            main(()->{android.content.res.Configuration k=new android.content.res.Configuration(activity.getResources().getConfiguration());k.keyboard=android.content.res.Configuration.KEYBOARD_QWERTY;activity.onConfigurationChanged(k);check(get(activity,"original")==game,"a connected keyboard keeps the game");});
            // V-04..V-07: pictures of what no other check shows.
            Object shots=get(game,"combat");Class<?> boltClass=null;for(Class<?> k:shots.getClass().getDeclaredClasses())if(k.getSimpleName().equals("Bolt"))boltClass=k;final Constructor<?> bolt=boltClass.getDeclaredConstructor(float.class,float.class,float.class,boolean.class,int.class);bolt.setAccessible(true);
            main(()->{loadMap.invoke(pose,0);Object w=get(game,"combat");float hx=(Float)get(game,"x"),hy=(Float)get(game,"y");List<Object> all=(List<Object>)get(w,"bolts");
                for(int k=0;k<4;k++){Object b=bolt.newInstance(hx+110+k*70,hy,1f,false,10);set(b,"age",k*4/75f+.01f);all.add(b);}for(int k=0;k<3;k++)all.add(bolt.newInstance(hx+420+k*40,hy-20,0f,true,14));set(game,"overview",false);set(game,"paused",true);renderFrame("tornado-icicle.png");});
            for(int m:new int[]{3,7,34}){main(()->{loadMap.invoke(pose,m);set(game,"overview",true);renderFrame("map-"+(m+1)+".png");set(game,"overview",false);});}
            // R-08, R-10: live frame rate and work on the maps with the most foes; the hero stands protected.
            Object names=get(pose,"levels");final int[] counts=new int[((List<?>)names).size()];main(()->{for(int m=0;m<counts.length;m++){loadMap.invoke(pose,m);counts[m]=((List<?>)get(get(game,"combat"),"foes")).size();}});
            for(int n=0;n<4;n++){int best=0;for(int m=0;m<counts.length;m++)if(counts[m]>counts[best])best=m;final int m=best,foes=counts[best];counts[best]=-1;
                main(()->{loadMap.invoke(pose,m);set(get(game,"combat"),"immunity",6.5f);set(game,"overview",false);set(game,"paused",false);game.invalidate();});Thread.sleep(700);
                main(()->{set(game,"framesDrawn",0L);set(game,"workNanos",0L);set(game,"worstNanos",0L);});long began=System.nanoTime();Thread.sleep(5000);
                main(()->{long drawn=(Long)get(game,"framesDrawn");double seconds=(System.nanoTime()-began)/1e9;report.append(String.format(Locale.ROOT,"MEASURE map %d, %d foes: %.1f fps, work %.1f ms, worst %.1f ms%n",m+1,foes,drawn/seconds,(Long)get(game,"workNanos")/1e6/Math.max(1,drawn),(Long)get(game,"worstNanos")/1e6));
                    Method frame=game.getClass().getDeclaredMethod("frame",android.graphics.Canvas.class);frame.setAccessible(true);android.graphics.Bitmap target=android.graphics.Bitmap.createBitmap(1920,1080,android.graphics.Bitmap.Config.ARGB_8888);android.graphics.Canvas canvas=new android.graphics.Canvas(target);set(game,"paused",true);frame.invoke(game,canvas);
                    android.os.Debug.startAllocCounting();android.os.Debug.resetThreadAllocCount();android.os.Debug.resetThreadAllocSize();for(int i=0;i<30;i++)frame.invoke(game,canvas);int objects=android.os.Debug.getThreadAllocCount(),bytes=android.os.Debug.getThreadAllocSize();android.os.Debug.stopAllocCounting();target.recycle();
                    report.append("MEASURE drawing map "+(m+1)+": "+objects/30+" objects, "+bytes/30+" B per frame\n");});}
            // R-07: a defect while drawing ends on a page, and the checkpoint is not rewritten.
            main(()->{set(pose,"level",null);game.invalidate();});Thread.sleep(600);main(()->{check((Boolean)get(game,"broken")&&get(activity,"original")==null,"a defect while drawing leads to the options page");});screenshot("crash.png");
            Method showEnding=activity.getClass().getDeclaredMethod("showEnding",int.class);showEnding.setAccessible(true);main(()->showEnding.invoke(activity,1234));Thread.sleep(9000);screenshot("ending.png");
            Object menuView=get(activity,"menu");main(()->{check((Integer)get(get(menuView,"ending"),"tick")>300,"the ending runs on device");check(get(menuView,"error")==null,"ending pictures and text load");});
        }catch(InterruptedIOException done){report.append(done.getMessage()==null?"SOAK PASS\n":done.getMessage()+"\n");
        }catch(Throwable failure){code=Activity.RESULT_CANCELED;report.append("FAIL ").append(failure.toString()).append('\n');StringWriter s=new StringWriter();failure.printStackTrace(new PrintWriter(s));report.append(s);}
        finally{
            try{if(activity!=null)main(()->call(activity,"showHome"));}catch(Exception e){code=Activity.RESULT_CANCELED;report.append(e);}
            if(library!=null)library.edit().putString("game",chosen).commit();
            if(backed)try{for(int i=0;i<files.length;i++)restore(files[i],backup[i]);}catch(IOException e){code=Activity.RESULT_CANCELED;report.append("Checkpoint restore failed: ").append(e);}
        }
        result.putString("stream",report.toString());result.putString("result",code==Activity.RESULT_OK?"PASS":"FAIL");finish(code,result);
    }
}

