package org.braveopendwarves;

import android.graphics.*;
import java.util.*;
import org.braveopendwarves.data.*;

/** T-25, T-26, T-35: pages over the game of Brave Dwarves 2: pause with the map, the shop and the slot machine. */
final class Bd2Pages {
    enum Page{NONE,PAUSE,SHOP,SLOTS,DONE,HAPPY,SCORES}
    private static final class Choice{final RectF at;final String label;final Runnable act;Choice(float l,float t,float r,float b,String s,Runnable a){at=new RectF(l,t,r,b);label=s;act=a;}}
    private static final int[] STAKES={100,500,1000,5000,10000};
    private final Bd2View view;private final List<Choice> choices=new ArrayList<Choice>();private final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    Page page=Page.NONE;int selected,place=-1;private int stake=100;private int[] reels;private String note="";
    Bd2Pages(Bd2View v){view=v;}
    boolean open(){return page!=Page.NONE;}

    /** The game keeps the names of lands in its texts, by the name of the folder. */
    static String land(String folder,String other){
        switch(folder.toLowerCase(Locale.ROOT)){
            case "forest2":return Texts.of("Księżycowy spacer");
            case "forest":return Texts.of("Magiczny las");
            case "mines2":return Texts.of("Diamentowa jaskinia");
            case "mines":return Texts.of("Stara kopalnia");
            case "castle2":return Texts.of("Wieża kamiennych rycerzy");
            case "castle":return Texts.of("Zły zamek");
            case "winter2":return Texts.of("Śnieżne wzgórza");
            case "winter":return Texts.of("Zima");
            case "dark1":return Texts.of("Mroczne ruiny");
            case "dark2":return Texts.of("Srebrna ścieżka");
            case "last1":return Texts.of("Leśne jeziora");
            case "last2":return Texts.of("Lodowe rzeki");
            default:return other;
        }
    }
    private static String[] goods(String name){
        switch(name.toLowerCase(Locale.ROOT)){
            case "weaponcrescent":return new String[]{Texts.of("Półksiężyc"),Texts.of("osiem ostrzy, odkrywa klejnoty w skale")};case "weaponfireball":return new String[]{Texts.of("Ognista kula"),Texts.of("sama szuka wroga")};
            case "weaponrain":return new String[]{Texts.of("Deszcz gwiazd"),Texts.of("spada na wrogów z nieba")};case "weaponstorm":return new String[]{Texts.of("Magiczny wir"),Texts.of("krąży i goni wrogów")};
            case "weaponboulder":return new String[]{Texts.of("Głaz"),Texts.of("toczy się i odbija od ziemi")};case "weaponbarrel":return new String[]{Texts.of("Beczka z prochem"),Texts.of("wybucha, odkrywa klejnoty w skale")};
            case "weapongolem":return new String[]{Texts.of("Mosiężny przyjaciel"),Texts.of("chodzi i wybucha przy wrogu")};case "weaponchopper":return new String[]{Texts.of("Latająca maszyna"),Texts.of("przez pół minuty strzela za ciebie")};
            case "weaponcircular":return new String[]{Texts.of("Stalowa piła"),Texts.of("sama szuka wroga")};case "weaponhammer":return new String[]{Texts.of("Młot ducha"),Texts.of("wraca do ręki")};
            case "ring1":return new String[]{Texts.of("Pierścień odwagi"),Texts.of("minuta bez ran")};case "ring2":return new String[]{Texts.of("Pierścień chciwości"),Texts.of("skarby warte o 20% więcej")};
            case "ring3":return new String[]{Texts.of("Pierścień wody"),Texts.of("woda i kolce nie ranią")};case "ring4":return new String[]{Texts.of("Pierścień krzepy"),Texts.of("zdrowie do 200")};
            case "ring5":return new String[]{Texts.of("Pierścień ognia"),Texts.of("gwiazdy krążą wokół ciebie")};case "itembowl":return new String[]{Texts.of("Misa zdrowia"),Texts.of("powoli leczy")};
            case "itempin":return new String[]{Texts.of("Szpila ciszy"),Texts.of("stwory się nie nawołują")};case "itempendant":return new String[]{Texts.of("Młot dróg"),Texts.of("pokazuje przejścia na mapie")};
            case "itemlife":return new String[]{Texts.of("Życie"),Texts.of("jedno życie więcej")};case "itemmap":return new String[]{Texts.of("Mapa"),Texts.of("pokazuje całą krainę")};
            case "itemcompass":return new String[]{Texts.of("Kompas"),Texts.of("pokazuje klucze na mapie")};default:return new String[]{name,""};
        }
    }
    void show(Page p){
        page=p;selected=0;note="";choices.clear();final Bd2World w=view.world;if(w==null){page=Page.NONE;return;}
        switch(p){
            case PAUSE:
                choices.add(new Choice(130,520,390,570,Texts.of("GRAJ DALEJ"),()->show(Page.NONE)));choices.add(new Choice(410,520,670,570,Texts.of("DO KRAIN"),()->view.leave()));break;
            case SHOP:
                for(int i=0;i<6;i++){final int n=i;choices.add(new Choice(70+i%3*225,95+i/3*190,70+i%3*225+210,95+i/3*190+180,null,()->buy(n)));}
                choices.add(new Choice(130,520,390,570,Texts.of("AUTOMAT DO GRY"),()->show(Page.SLOTS)));choices.add(new Choice(410,520,670,570,Texts.of("WYJDŹ ZE SKLEPU"),()->show(Page.NONE)));break;
            case SLOTS:
                reels=null;for(int i=0;i<STAKES.length;i++){final int v=STAKES[i];choices.add(new Choice(90+i*125,390,205+i*125,440,String.valueOf(v),()->{stake=v;note="";}));}
                choices.add(new Choice(130,520,390,570,Texts.of("ZAKRĘĆ"),this::spin));choices.add(new Choice(410,520,670,570,Texts.of("DO SKLEPU"),()->show(Page.SHOP)));selected=STAKES.length;break;
            case DONE:choices.add(new Choice(270,520,530,570,Texts.of("DALEJ"),this::next));break;
            case HAPPY:choices.add(new Choice(270,540,530,588,Texts.of("DALEJ"),this::next));break;
            case SCORES:choices.add(new Choice(270,520,530,570,Texts.of("DO KRAIN"),()->view.leave()));break;
            default:view.save();
        }
        view.invalidate();
    }
    /** B0x41aa90: after a land comes its page, after the last one the happy end, then the scores. PORT: the game shows the end after a sixteenth land, which it does not have. */
    private void next(){if(page==Page.DONE&&view.lastLand())show(Page.HAPPY);else if(page==Page.SCORES)view.leave();else show(Page.SCORES);}
    static String time(int s){return s/3600+":"+(s/60%60<10?"0":"")+s/60%60+":"+(s%60<10?"0":"")+s%60;}
    private void buy(int n){
        Bd2World w=view.world;Bd2Catalog.Product p=w.offers[n];if(p==null)return;
        note=w.score<p.price?Texts.of("Za mało pieniędzy."):w.buy(n)?Texts.of("Kupione: ")+goods(p.name)[0]:Texts.of("Pas jest pełny.");view.sounds();
    }
    private void spin(){
        int before=view.world.won;int[] r=view.world.spin(stake);if(r==null){note=Texts.of("Za mało pieniędzy.");return;}reels=r;int gain=view.world.won-before;note=gain>0?Texts.of("Wygrana: ")+gain:Texts.of("Nic tym razem.");
    }
    boolean back(){if(page==Page.NONE)return false;if(page==Page.DONE||page==Page.HAPPY||page==Page.SCORES){next();return true;}show(page==Page.SLOTS?Page.SHOP:Page.NONE);return true;}
    void tap(float x,float y){for(int i=0;i<choices.size();i++)if(choices.get(i).at.contains(x,y)){selected=i;choices.get(i).act.run();break;}view.invalidate();}
    void key(KeyControls.Action a){
        if(a==KeyControls.Action.CANCEL||a==KeyControls.Action.PAUSE){back();return;}if(choices.isEmpty())return;
        if(a==KeyControls.Action.OK){choices.get(selected).act.run();view.invalidate();return;}
        RectF from=choices.get(selected).at;float best=1e9f;int found=-1;
        for(int i=0;i<choices.size();i++){RectF r=choices.get(i).at;float dx=r.centerX()-from.centerX(),dy=r.centerY()-from.centerY(),along=a==KeyControls.Action.LEFT?-dx:a==KeyControls.Action.RIGHT?dx:a==KeyControls.Action.UP?-dy:dy,aside=a==KeyControls.Action.LEFT||a==KeyControls.Action.RIGHT?Math.abs(dy):Math.abs(dx);
            if(along>5&&along+aside*2<best){best=along+aside*2;found=i;}}
        if(found>=0)selected=found;view.invalidate();
    }
    private void text(Canvas c,String s,float x,float y,int size,int colour,Paint.Align align){ink.setStyle(Paint.Style.FILL);ink.setTextAlign(align);ink.setTextSize(size);ink.setColor(colour);while(ink.measureText(s)>780&&size>8)ink.setTextSize(--size);c.drawText(s,x,y,ink);ink.setTextAlign(Paint.Align.LEFT);}
    private void fit(Canvas c,String s,float x,float y,int size,int width){ink.setTextSize(size);while(ink.measureText(s)>width&&size>8)ink.setTextSize(--size);ink.setStyle(Paint.Style.FILL);ink.setTextAlign(Paint.Align.CENTER);ink.setColor(0xff30200c);c.drawText(s,x,y,ink);ink.setTextAlign(Paint.Align.LEFT);}
    void draw(Canvas c){
        Bd2World w=view.world;if(w==null)return;c.drawColor(0xb0000000);Bitmap scroll=view.picture("Data/Map/gamemap");if(page==Page.HAPPY){Bitmap end=view.scene("Data/Pics/TheEnd.jpg");if(end!=null)c.drawBitmap(end,0,0,ink);}else if(scroll!=null)c.drawBitmap(scroll,0,10,ink);else{ink.setStyle(Paint.Style.FILL);ink.setColor(0xffe8d8a0);c.drawRect(40,20,760,500,ink);}
        switch(page){
            case PAUSE:
                text(c,view.landName(view.episode.folder),400,62,28,0xff30200c,Paint.Align.CENTER);map(c,w);
                text(c,Texts.of("Klucze ")+w.keys+"/"+view.episode.mainKeys+"    "+Texts.of("Wynik ")+w.score+"    "+Texts.of("Życia ")+w.lives,400,480,20,0xff30200c,Paint.Align.CENTER);break;
            case SHOP:
                text(c,Texts.of("Sklep. Pieniądze: ")+w.score,400,62,24,0xff30200c,Paint.Align.CENTER);
                for(int i=0;i<6;i++){RectF r=choices.get(i).at;Bd2Catalog.Product p=w.offers[i];Bitmap g=view.picture(p==null?"Data/Shop/Shelf":"Data/Shop/"+p.image);if(g!=null)c.drawBitmap(g,r.centerX()-g.getWidth()/2f,r.top+2,ink);
                    if(p!=null){String[] s=goods(p.name);boolean poor=w.score<p.price;fit(c,s[0],r.centerX(),r.top+122,17,200);fit(c,s[1],r.centerX(),r.top+141,13,206);text(c,p.price+(p.quantity>1?"  (x"+p.quantity+")":p.seconds>0?"  ("+p.seconds+" s)":""),r.centerX(),r.top+164,17,poor?0xffa02010:0xff105010,Paint.Align.CENTER);}}
                text(c,note,400,86,18,0xff30200c,Paint.Align.CENTER);break;
            case SLOTS:
                text(c,Texts.of("Automat do gry. Pieniądze: ")+w.score,400,62,24,0xff30200c,Paint.Align.CENTER);
                for(int i=0;i<3;i++){float x=235+i*115;ink.setStyle(Paint.Style.FILL);ink.setColor(0xff201408);c.drawRect(x-3,137,x+103,243,ink);if(reels==null)continue;Bitmap g=view.picture("Data/Shop/SlotMachine/pic0"+(reels[i]+1));if(g!=null)c.drawBitmap(g,x+50-g.getWidth()/2f,190-g.getHeight()/2f,ink);}
                text(c,note,400,300,22,0xff30200c,Paint.Align.CENTER);text(c,Texts.of("Stawka: ")+stake+"    "+Texts.of("tylko za pieniądze z gry"),400,350,18,0xff30200c,Paint.Align.CENTER);break;
            case DONE:
                text(c,Texts.of("Kraina ukończona!"),400,62,28,0xff30200c,Paint.Align.CENTER);text(c,view.landName(view.episode.folder),400,130,26,0xff30200c,Paint.Align.CENTER);
                text(c,Texts.of("Czas podróży: ")+time((int)(w.time()/1000)),400,190,20,0xff30200c,Paint.Align.CENTER);
                if(view.total!=null){text(c,Texts.of("Zebrane skarby: ")+w.items+" / "+view.total[0],400,230,20,0xff30200c,Paint.Align.CENTER);if(view.total[1]>0)text(c,Texts.of("Ukryte klejnoty: ")+w.gems+" / "+view.total[1],400,270,20,0xff30200c,Paint.Align.CENTER);}
                if(w.bet+w.won>0)text(c,Texts.of("Automat, postawione i wygrane: ")+w.bet+" / "+w.won,400,310,20,0xff30200c,Paint.Align.CENTER);
                text(c,Texts.of("Wynik ")+w.score,400,370,26,0xff105010,Paint.Align.CENTER);break;
            case HAPPY:
                text(c,Texts.of("Znakomicie!"),400,60,34,0xff802000,Paint.Align.CENTER);text(c,Texts.of("Pokonujesz Mrocznego Rycerza i wszystkie jego sługi."),400,100,22,0xff20140c,Paint.Align.CENTER);text(c,Texts.of("Twoi przyjaciele świętują!"),400,132,22,0xff20140c,Paint.Align.CENTER);break;
            case SCORES:
                text(c,w.ended()?Texts.of("Najlepsze wyniki"):Texts.of("Koniec gry. Najlepsze wyniki"),400,62,26,0xff30200c,Paint.Align.CENTER);Bd2Scores all=view.scores();
                for(int i=0;i<all.rows.size();i++){Bd2Scores.Row r=all.rows.get(i);int colour=i==place?0xffa02010:0xff30200c,y=112+i*33;text(c,(i+1)+".",110,y,19,colour,Paint.Align.RIGHT);text(c,view.landName(r.land)+(r.done?" *":""),130,y,19,colour,Paint.Align.LEFT);text(c,time(r.seconds),540,y,19,colour,Paint.Align.RIGHT);text(c,String.valueOf(r.score),690,y,19,colour,Paint.Align.RIGHT);}
                text(c,Texts.of("* kraina ukończona")+(place<0?"      "+Texts.of("Twój wynik: ")+w.score:""),400,462,16,0xff30200c,Paint.Align.CENTER);break;
            default:
        }
        for(int i=0;i<choices.size();i++){Choice q=choices.get(i);if(q.label!=null){ink.setStyle(Paint.Style.FILL);ink.setColor(0xff4a3016);c.drawRoundRect(q.at,8,8,ink);text(c,q.label,q.at.centerX(),q.at.centerY()+7,20,0xfff3eddb,Paint.Align.CENTER);}
            if(i==selected){ink.setStyle(Paint.Style.STROKE);ink.setStrokeWidth(3);ink.setColor(0xffffc040);c.drawRoundRect(q.at,8,8,ink);ink.setStyle(Paint.Style.FILL);}}
    }
    /** B0x41cdf0: seen screens, all of them with the map, keys with the compass, gates with the hammer of paths. */
    private void map(Canvas c,Bd2World w){
        Bd2Episode e=view.episode;int a0=999,a1=0,b0=999,b1=0;for(int k:view.rooms){a0=Math.min(a0,k/1000);a1=Math.max(a1,k/1000);b0=Math.min(b0,k%1000);b1=Math.max(b1,k%1000);}if(a0>a1)return;
        float s=Math.min(28,Math.min(620f/(a1-a0+1),370f/(b1-b0+1)));cells(c,w,a0,b0,a1,b1,400-s*(a1-a0+1)/2,265-s*(b1-b0+1)/2,s);
    }
    void cells(Canvas c,Bd2World w,int a0,int b0,int a1,int b1,float x,float y,float s){
        ink.setStyle(Paint.Style.FILL);
        for(int b=b0;b<=b1;b++)for(int a=a0;a<=a1;a++){int k=a*1000+b;if(!view.rooms.contains(k))continue;boolean seen=w.visited(a,b);if(!seen&&!w.map)continue;float l=x+(a-a0)*s,t=y+(b-b0)*s;
            ink.setColor(a==w.screen.a&&b==w.screen.b?0xffc02818:seen?0xff9a7440:0xffc4ab78);c.drawRect(l+.5f,t+.5f,l+s-.5f,t+s-.5f,ink);
            if(w.pendant)for(Bd2Episode.Teleport q:view.episode.teleports)if(q.a==a&&q.b==b&&q.kind!=3){ink.setColor(0xff1080a8);c.drawRect(l+s*.55f,t+s*.55f,l+s*.9f,t+s*.9f,ink);break;}
            Bd2Room r=w.compass?view.keyRooms.get(k):null;if(r!=null&&w.hasKey(a,b,r)){ink.setColor(0xffffe020);c.drawRect(l+s*.1f,t+s*.1f,l+s*.5f,t+s*.5f,ink);}}
    }
}
