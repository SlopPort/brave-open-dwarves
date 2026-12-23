package org.braveopendwarves;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.media.SoundPool;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import android.graphics.Color;
import java.io.*;
import java.util.*;
import org.braveopendwarves.data.*;

public final class MainActivity extends Activity {
    private OriginalGameView original;
    private AnimationPreviewView preview;
    private MenuView menu;
    private boolean titleShown,stopped;
    boolean paused(){return stopped;}
    private GogArchive archive;
    private SoundPool sounds;
    private final Set<Integer> loadedSounds=new HashSet<Integer>();
    private TextView status;
    private boolean importing;
    private AlertDialog passwordDialog;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        Texts.english=getSharedPreferences("texts",MODE_PRIVATE).getBoolean("english",!"pl".equals(Locale.getDefault().getLanguage()));
        getWindow().getDecorView().setSystemUiVisibility(4102);
        getWindow().addFlags(128);
        new File(getFilesDir(),"Gnomes.importing").delete();new File(getFilesDir(),"native-passwords.importing").delete(); // left by an import that was cut off
        String last=getSharedPreferences("library",MODE_PRIVATE).getString("game","");kind=null;for(GameKind g:GameKind.ALL)if(saved(g.dataFile()).isFile()&&(kind==null||g.prefix.equals(last)))kind=g;if(kind==null)kind=GameKind.ONE;
        openArchive();
        if(archive!=null&&other()!=null)showGames();else showHome();
    }
    /** X-10..X-12: the game being played; each has its own data, save, passwords and scores. */
    private GameKind kind=GameKind.ONE;
    private File saved(String name){return new File(getFilesDir(),name);}
    /** Another imported game, or null. */
    private GameKind other(){for(GameKind g:GameKind.ALL)if(g!=kind&&saved(g.dataFile()).isFile())return g;return null;}
    private void openArchive(){
        archive=null;File data=dataFile();
        if(data.isFile())try{archive=new GogArchive(data);prepareSound();}catch(IOException e){archive=null;}
    }
    private void closeArchive(){
        leaveGame();menu=null;catalog=null;if(landSounds!=null){landSounds.close();landSounds=null;}if(musicPlayer!=null){musicPlayer.stop();musicPlayer=null;}if(sounds!=null){sounds.release();sounds=null;}loadedSounds.clear();
        if(archive!=null)try{archive.close();}catch(IOException ignored){}archive=null;titleShown=false;
    }
    void playGame(GameKind next){
        if(next!=kind||archive==null){closeArchive();kind=next;getSharedPreferences("library",MODE_PRIVATE).edit().putString("game",kind.prefix).apply();openArchive();}
        showHome();
    }
    /** X-12: shown at the start when the player has imported more than one game. */
    void showGames(){
        leaveGame();menu=null;LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(0xff111e2e);root.setPadding(60,30,60,30);root.setGravity(android.view.Gravity.CENTER);
        TextView title=label(Texts.of("Wybierz grę"),25);title.setGravity(android.view.Gravity.CENTER);root.addView(title);
        for(final GameKind game:GameKind.ALL)if(saved(game.dataFile()).isFile())button(root,game.title,v->playGame(game));
        button(root,Texts.of("OPCJE"),v->showOptions());setContentView(root);
    }
    private TextView label(String text,int size){TextView t=new TextView(this);t.setText(text);t.setTextSize(size);t.setTextColor(0xffe1e9e6);t.setPadding(12,7,12,7);return t;}
    private void button(LinearLayout parent,String text,View.OnClickListener click){Button b=new Button(this);b.setText(text);b.setOnClickListener(click);parent.addView(b,new LinearLayout.LayoutParams(-1,-2));}
    private void leaveGame(){if(lands!=null){lands.close();lands=null;}if(preview!=null){preview.suspend();preview=null;}if(original!=null){original.suspend();original=null;}}
    private File runFile(){return saved(kind.prefix+"run.bod");}
    /** The original menu; without the player's archive only the import page can be shown. */
    void showHome(){
        if(archive==null){showOptions();return;}
        if(kind==GameKind.BD2){showLands();return;}
        leaveGame();menu=new MenuView(this,archive,titleShown?MenuView.Screen.MENU:MenuView.Screen.TITLE,RunState.exists(runFile()));titleShown=true;setContentView(menu);menu.requestFocus();music(MusicRules.menu(kind));
    }
    /** T-15: the lands of Brave Dwarves 2; the hero walks and fights in them. */
    private Bd2View lands;
    private Bd2Catalog catalog;
    void showLands(){showLands(true);}
    private void showLands(final boolean play){
        landPage=false;leaveGame();menu=null;ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(0xff111e2e);LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(60,20,60,20);scroll.addView(root);
        root.addView(label(GameKind.BD2.title,25));root.addView(label(play?Texts.of("Wersja próbna. Nikt nie przeszedł jeszcze tej gry w całości."):Texts.of("Na razie podgląd ekranów gry. Dotknij krawędzi albo przesuń palcem, aby iść dalej."),15));
        try{
            if(catalog==null)catalog=new Bd2Catalog(archive);
            if(play){
                final byte[] save=landSave();if(save!=null)try{final String[] s=Bd2World.peek(new DataInputStream(new ByteArrayInputStream(save)));final int with=Integer.parseInt(s[1]);if(catalog.episodes.contains(s[0])&&(with==1||with==2))button(root,Texts.of("GRAJ DALEJ")+": "+Bd2Pages.land(s[0],s[0]),v->openLand(s[0],true,with,save));}catch(IOException e){android.util.Log.w("BraveOpenDwarves","Zapis Dwojki: "+e.getMessage());}
                button(root,Texts.of("KRASNAL: ")+(landHero()==1?Texts.of("Z KOSTUREM"):Texts.of("Z TOPOREM")),v->{getSharedPreferences("bd2",MODE_PRIVATE).edit().putInt("hero",3-landHero()).apply();showLands(true);});
            }
            // B0x41bcb0: a land opens when the one before it has been finished
            final android.content.SharedPreferences bd2=getSharedPreferences("bd2",MODE_PRIVATE);final boolean all=bd2.getBoolean("open",false);Set<String> done=bd2.getStringSet("done",new HashSet<String>());boolean open=true;
            for(final String land:catalog.episodes){
                boolean finished=done.contains(land);button(root,Bd2Pages.land(land,land)+(finished?"  \u2713":play&&!open&&!all?"  ("+Texts.of("najpierw ukończ poprzednią")+")":""),v->{if(play)playLand(land);else showLand(land);});
                if(play)root.getChildAt(root.getChildCount()-1).setEnabled(open||all||finished);open=finished;}
            if(play){button(root,all?Texts.of("KRAINY: WSZYSTKIE OTWARTE"):Texts.of("KRAINY: PO KOLEI"),v->{bd2.edit().putBoolean("open",!all).apply();showLands(true);});
                button(root,Texts.of("NAJLEPSZE WYNIKI"),v->showLandScores());button(root,Texts.of("JAK GRAĆ"),v->showLandHelp());button(root,Texts.of("TWÓRCY ORYGINAŁU"),v->showLandCredits());}
        }catch(IOException e){root.addView(label(Texts.error(e.getMessage()),17));}
        button(root,play?Texts.of("PRZEGLĄDAJ EKRANY"):Texts.of("GRAJ"),v->showLands(!play));button(root,Texts.of("OPCJE"),v->showOptions());setContentView(scroll);
    }
    void showLand(String land){openLand(land,false,1,null);}
    void playLand(String land){openLand(land,true,landHero(),null);}
    private File scoreFile(){return saved("bd2-scores.txt");}
    private static byte[] bytes(File f){if(!f.isFile())f=new File(f.getPath()+".bak");if(!f.isFile()||f.length()>8<<20)return null;byte[] b=new byte[(int)f.length()];try(DataInputStream in=new DataInputStream(new FileInputStream(f))){in.readFully(b);return b;}catch(IOException e){return null;}}
    Bd2Scores landScores(){byte[] b=bytes(scoreFile());return b==null?new Bd2Scores():new Bd2Scores(b);}
    /** Writes a result and opens the next land; gives the place in the table or -1. */
    int landResult(String land,int score,int hero,int seconds,boolean done){
        if(done){android.content.SharedPreferences p=getSharedPreferences("bd2",MODE_PRIVATE);Set<String> all=new HashSet<String>(p.getStringSet("done",new HashSet<String>()));all.add(land);p.edit().putStringSet("done",all).apply();}
        Bd2Scores s=landScores();int at=s.add(score,land,hero,seconds,done);if(at>=0)try{RunState.store(scoreFile(),s.bytes());}catch(IOException e){android.util.Log.w("BraveOpenDwarves","Wyniki Dwojki: "+e.getMessage());}return at;
    }
    private boolean landPage;
    private LinearLayout landPage(String title){
        landPage=true;ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(0xff111e2e);LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(60,20,60,20);scroll.addView(root);root.addView(label(title,25));button(root,Texts.of("WRÓĆ"),v->showLands());setContentView(scroll);return root;
    }
    private void landPicture(LinearLayout root,String name){
        try{byte[] b=archive.read(name);android.graphics.Bitmap g;if(BmpImage.jpeg(b))g=android.graphics.BitmapFactory.decodeByteArray(b,0,b.length);else{BmpImage i=BmpImage.decode(b,true);g=android.graphics.Bitmap.createBitmap(i.argb,i.width,i.height,android.graphics.Bitmap.Config.ARGB_8888);}
            ImageView v=new ImageView(this);v.setImageBitmap(g);v.setAdjustViewBounds(true);v.setPadding(12,7,12,7);root.addView(v,new LinearLayout.LayoutParams(-2,-2));}catch(IOException|RuntimeException e){android.util.Log.w("BraveOpenDwarves",name+": "+e.getMessage());}
    }
    /** T-34: the port's own words with pictures from the player's file. */
    private void showLandHelp(){
        LinearLayout root=landPage(Texts.of("JAK GRAĆ"));
        root.addView(label(Texts.of("Są dwaj krasnale. Czarodziej z kosturem korzysta z czarów, a wojownik z toporem z maszyn. Każdy znajdzie w sklepie coś innego."),16));landPicture(root,"Data/Pics/Help1.bmp");
        root.addView(label(Texts.of("W każdej krainie zbierz tyle złotych kluczy, ile pokazuje licznik przy mapie. Wtedy otworzą się główne drzwi. Za nimi czeka strażnik, którego trzeba pokonać."),16));landPicture(root,"Data/Pics/Help9.bmp");
        root.addView(label(Texts.of("Strzałki prowadzą krasnala, a w górę i w dół chodzi się po schodach. Strzałka w dół otwiera też drzwi, przejścia i sklep."),16));landPicture(root,"Data/Pics/help8.jpg");
        root.addView(label(Texts.of("Pieniędzmi w sklepie jest wynik. Zakup zawsze leczy. Na pasie jest sześć miejsc, a przycisk BROŃ wybiera następną broń."),16));
        root.addView(label(Texts.of("Pęknięte kamienie można rozbić strzałami. Niektóre pociski wyrzucają ze skał ukryte klejnoty."),16));
        root.addView(label(Texts.of("Gra zapisuje się sama przy wyjściu i co jakiś czas po drodze."),16));
    }
    private void showLandScores(){
        LinearLayout root=landPage(Texts.of("NAJLEPSZE WYNIKI"));Bd2Scores all=landScores();if(all.rows.isEmpty())root.addView(label(Texts.of("Nie ma jeszcze żadnego wyniku."),17));int n=0;
        for(Bd2Scores.Row r:all.rows){String name=Bd2Pages.land(r.land,r.land);root.addView(label(++n+".  "+r.score+"   "+name+(r.done?"  \u2713":"")+"   "+Bd2Pages.time(r.seconds),17));}
    }
    /** The names of the authors as their own file gives them. */
    private void showLandCredits(){
        LinearLayout root=landPage(Texts.of("TWÓRCY ORYGINAŁU"));landPicture(root,"Data/Pics/credits.jpg");String shown="";
        try{for(GogArchive.Entry e:archive.entries())if(e.name.toLowerCase(Locale.ROOT).matches("data/texts/.*credits.*\\.txt")){byte[] b=archive.read(e.name);boolean wide=b.length>1&&(b[0]&255)==0xff&&(b[1]&255)==0xfe;shown=new String(b,wide?"UTF-16":"windows-1252").replaceAll("<0x[0-9a-fA-F]+>","").replace("\r","");break;}}catch(IOException e){shown=e.getMessage();}
        root.addView(label(shown,16));
    }
    File landFile(){return saved("bd2-run.bod");}
    private int landHero(){return getSharedPreferences("bd2",MODE_PRIVATE).getInt("hero",1)==2?2:1;}
    private byte[] landSave(){
        return bytes(landFile());
    }
    private Bd2Sounds landSounds;
    /** Sounds of Brave Dwarves 2 by name. */
    void play(String name,float volume,float place){if(landSounds!=null)landSounds.play(name,volume*effectVolume,place);}
    private void openLand(String land,boolean play,int hero,byte[] save){
        if(play&&landSounds==null){final Bd2Sounds s=landSounds=new Bd2Sounds();final GogArchive from=archive;new Thread(()->{try{s.load(from,getCacheDir());}catch(IOException|RuntimeException e){android.util.Log.w("BraveOpenDwarves","Dzwieki Dwojki: "+e.getMessage());}},"BD2 sounds").start();}
        try{Bd2View next=new Bd2View(this,archive,catalog,land,play,hero,save);leaveGame();menu=null;lands=next;setContentView(next);next.requestFocus();List<String> songs=catalog.songs(archive,land);if(!songs.isEmpty())music(songs.get(0));}catch(IOException e){showError(e.getMessage());}
    }
    void continueRun(){
        try{OriginalGameView restored=new OriginalGameView(this,archive);restored.restore();original=restored;menu=null;setContentView(original);original.requestFocus();}catch(IOException e){showError(e.getMessage());}
    }
    /** PORT: everything the original menu has no line for. */
    void showOptions(){
        leaveGame();menu=null;
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(0xff111e2e);
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(30,12,30,12);scroll.addView(root);
        String version="";try{version=getPackageManager().getPackageInfo(getPackageName(),0).versionName;}catch(Exception ignored){}
        root.addView(label("BRAVE OPEN DWARVES  /  "+version,25));
        status=label(archive==null?Texts.of("Wybierz własny plik Gnomes.dat z Brave Dwarves albo Back for Treasures, albo BD2.dat z Brave Dwarves 2."):archive.title+" — "+archive.entries().size()+Texts.of(" zasoby"),17);root.addView(status);
        root.addView(label(Texts.of("Pliki gry są przechowywane osobno. APK zawiera tylko nowy kod silnika."),14));
        button(root,Texts.of("WYBIERZ PLIK GRY"),v->{if(importing)return;Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT);intent.setType("*/*");intent.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(intent,10);});
        button(root,Texts.of("JĘZYK: POLSKI"),v->{if(importing)return;Texts.english=!Texts.english;getSharedPreferences("texts",MODE_PRIVATE).edit().putBoolean("english",Texts.english).apply();showOptions();});
        if(archive!=null){
            button(root,Texts.of("MENU GŁÓWNE"),v->showHome());
            if(other()!=null)button(root,Texts.of("ZMIEŃ GRĘ")+": "+kind.title,v->showGames());
            button(root,Texts.of("DŹWIĘK"),v->showSoundSettings());
            button(root,Texts.of("STEROWANIE"),v->showControlSettings());
            if(kind!=GameKind.BD2)button(root,Texts.of("EKSPLORUJ ORYGINALNE POZIOMY"),v->{try{original=new OriginalGameView(this,archive);original.explore();setContentView(original);original.requestFocus();}catch(IOException e){showError(e.getMessage());}});
            if(kind!=GameKind.BD2)button(root,Texts.of("PRZEGLĄDAJ ORYGINALNE GRAFIKI"),v->browseImages());
            if(kind!=GameKind.BD2)button(root,Texts.of("PRZEGLĄDAJ ORYGINALNE ANIMACJE"),v->browseAnimations());
            button(root,Texts.of("USUŃ ZAIMPORTOWANE PLIKI GRY"),v->confirmRemoveData());
        }
        root.addView(label(Texts.of("Etap: oryginalne mapy i walka, dźwięk i muzyka odtworzone z gry. Prace trwają."),14));
        if(android.os.Build.VERSION.SDK_INT>=28)root.setOnApplyWindowInsetsListener((v,insets)->{ // P-14: text stays clear of a camera hole
            android.view.DisplayCutout hole=insets.getDisplayCutout();v.setPadding(30+(hole==null?0:hole.getSafeInsetLeft()),12+(hole==null?0:hole.getSafeInsetTop()),30+(hole==null?0:hole.getSafeInsetRight()),12);return insets;});
        setContentView(scroll);if(kind!=GameKind.BD2)music(MusicRules.menu(kind));
    }
    /** R-07: shown instead of a crash; the checkpoint from before the defect stays. */
    void showCrash(Throwable e){
        if(isFinishing()||isDestroyed())return;
        showOptions();showError(Texts.of("Gra zatrzymała się przez błąd. Ostatni zapis został zachowany.\n\n")+e.getClass().getSimpleName()+(e.getMessage()==null?"":": "+e.getMessage()));
    }
    private void confirmRemoveData(){
        if(importing)return;
        new AlertDialog.Builder(this).setTitle(Texts.of("Usunąć pliki gry?")).setMessage(Texts.of("Aplikacja usunie swoją kopię pliku tej gry. Zapis gry i wyniki zostaną. Aby grać dalej, trzeba będzie ponownie wybrać plik."))
            .setPositiveButton(Texts.of("USUŃ"),(dialog,which)->removeData()).setNegativeButton(Texts.of("ANULUJ"),null).show();
    }
    /** R-06: the copied archive and everything unpacked from it; the player's saves stay. */
    void removeData(){
        closeArchive();
        boolean gone=!dataFile().exists()||dataFile().delete();
        File[] cached=getCacheDir().listFiles();if(cached!=null)for(File f:cached)if(f.isFile())f.delete();
        if(gone&&other()!=null){kind=other();openArchive();}
        showOptions();if(!gone)showError(Texts.of("Nie można usunąć pliku gry"));
    }
    private File dataFile(){return saved(kind.dataFile());}
    private String importError(Exception e){
        if(getFilesDir().getUsableSpace()<1<<20)return Texts.of("Za mało wolnego miejsca w telefonie. Zwolnij miejsce i spróbuj ponownie.");
        return Texts.of("Nie można zaimportować tego pliku: ")+(e.getMessage()==null?Texts.of("plik jest uszkodzony"):Texts.error(e.getMessage()));
    }
    private MusicPlayer musicPlayer;
    void music(String track){if(musicPlayer!=null)musicPlayer.play(track);}
    /** S-20: percentages kept in the app preferences; the EXE starts with 99 for both (0x4a0b04, 0x4a0b08). */
    private int volumeOf(String key){return Math.max(0,Math.min(100,getSharedPreferences("audio",MODE_PRIVATE).getInt(key,99)));}
    private void applyVolume(){effectVolume=volumeOf("effects")/100f;if(musicPlayer!=null)musicPlayer.setVolume(volumeOf("music")/100f);}
    private void volumeBar(LinearLayout parent,String text,String key,Runnable changed){
        TextView title=label(text+": "+volumeOf(key),17);parent.addView(title);
        SeekBar bar=new SeekBar(this);bar.setMax(100);bar.setProgress(volumeOf(key));bar.setPadding(40,20,40,20);parent.addView(bar);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            @Override public void onProgressChanged(SeekBar b,int value,boolean user){getSharedPreferences("audio",MODE_PRIVATE).edit().putInt(key,value).apply();title.setText(text+": "+value);applyVolume();}
            @Override public void onStartTrackingTouch(SeekBar b){}
            @Override public void onStopTrackingTouch(SeekBar b){changed.run();}
        });
    }
    /** U-18: size, visibility and side of the touch buttons. */
    void loadControls(TouchControls controls){android.content.SharedPreferences p=getSharedPreferences("controls",MODE_PRIVATE);controls.set(p.getInt("size",100),p.getInt("opacity",45),p.getBoolean("mirrored",false));controls.contrast=p.getBoolean("contrast",false);}
    /** M-06: 100 is the speed of the EXE. */
    int gameSpeed(){return Math.max(50,Math.min(100,getSharedPreferences("controls",MODE_PRIVATE).getInt("speed",100)));}
    private ScrollView scrolled(View v){ScrollView s=new ScrollView(this);s.addView(v);return s;}
    private void showControlSettings(){
        final TouchControls now=new TouchControls();loadControls(now);
        LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setBackgroundColor(0xff111e2e);
        final TextView sizeText=label("",17),opacityText=label("",17);final SeekBar size=new SeekBar(this),opacity=new SeekBar(this);final CheckBox swap=new CheckBox(this),contrast=new CheckBox(this);final TextView speedText=label("",17);final SeekBar speed=new SeekBar(this);speed.setMax(5);speed.setProgress((gameSpeed()-50)/10);
        contrast.setText(Texts.of("Mocny kontrast"));contrast.setTextColor(0xffe1e9e6);contrast.setTextSize(17);contrast.setChecked(now.contrast);
        size.setMax(TouchControls.MAX_SIZE-70);size.setProgress(now.size()-70);opacity.setMax(90);opacity.setProgress(now.opacity()-10);swap.setText(Texts.of("Zamień strony"));swap.setTextColor(0xffe1e9e6);swap.setTextSize(17);swap.setChecked(now.mirrored());
        final Runnable store=()->{int pace=50+speed.getProgress()*10;speedText.setText(Texts.of("Tempo gry: ")+pace+"%"+(pace==100?Texts.of(" (jak w oryginale)"):""));now.set(size.getProgress()+70,opacity.getProgress()+10,swap.isChecked());sizeText.setText(Texts.of("Rozmiar: ")+now.size()+"%");opacityText.setText(Texts.of("Widoczność: ")+now.opacity()+"%");getSharedPreferences("controls",MODE_PRIVATE).edit().putInt("size",now.size()).putInt("opacity",now.opacity()).putBoolean("mirrored",now.mirrored()).putBoolean("contrast",contrast.isChecked()).putInt("speed",pace).apply();};
        SeekBar.OnSeekBarChangeListener change=new SeekBar.OnSeekBarChangeListener(){
            @Override public void onProgressChanged(SeekBar b,int value,boolean user){store.run();}
            @Override public void onStartTrackingTouch(SeekBar b){}
            @Override public void onStopTrackingTouch(SeekBar b){}
        };
        size.setOnSeekBarChangeListener(change);opacity.setOnSeekBarChangeListener(change);speed.setOnSeekBarChangeListener(change);swap.setOnCheckedChangeListener((b,on)->store.run());contrast.setOnCheckedChangeListener((b,on)->store.run());store.run();
        for(android.view.View v:new android.view.View[]{sizeText,size,opacityText,opacity,swap,contrast,speedText,speed}){v.setPadding(40,14,40,14);box.addView(v);}
        new AlertDialog.Builder(this).setTitle(Texts.of("Sterowanie")).setView(scrolled(box)).setPositiveButton("OK",null).show();
    }
    private void showSoundSettings(){
        LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setBackgroundColor(0xff111e2e);
        volumeBar(box,Texts.of("Muzyka"),"music",()->{});volumeBar(box,Texts.of("Efekty"),"effects",()->play(Sound.GEM));
        new AlertDialog.Builder(this).setTitle(Texts.of("Dźwięk")).setView(box).setPositiveButton("OK",null).show();
    }
    private void chooseNativeSave(){
        if(importing)return;
        Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT);intent.setType("*/*");intent.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(intent,11);
    }
    void openNativePassword(){
        if(importing)return;File saved=saved(kind.prefix+"native-passwords.sav");
        if(!saved.isFile()){chooseNativeSave();return;}
        try{showPasswordPrompt(NativePasswordSlots.read(saved));}catch(IOException e){
            new AlertDialog.Builder(this).setTitle(Texts.of("Wybierz zapis oryginalnej gry")).setMessage(e.getMessage()).setPositiveButton(Texts.of("WYBIERZ PLIK"),(d,w)->chooseNativeSave()).setNegativeButton(Texts.of("ANULUJ"),null).show();
        }
    }
    private void showPasswordPrompt(NativePasswordSlots slots){
        EditText input=new EditText(this);input.setId(android.R.id.edit);input.setSingleLine(true);input.setHint(Texts.of("Pięciocyfrowe hasło"));
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(5)});
        AlertDialog prompt=new AlertDialog.Builder(this).setTitle(Texts.of("Oryginalne hasło")).setMessage(Texts.of("Wpisz hasło zapisane w wybranym pliku dwarves.sav.")).setView(input).setPositiveButton(Texts.of("WCZYTAJ"),null).setNeutralButton(Texts.of("ZMIEŃ PLIK"),(d,w)->chooseNativeSave()).setNegativeButton(Texts.of("ANULUJ"),null).create();
        passwordDialog=prompt;prompt.setOnDismissListener(d->{if(passwordDialog==prompt)passwordDialog=null;});prompt.show();
        prompt.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            String code=input.getText().toString().trim();
            if(!code.matches("[0-9]{5}")){input.setError(Texts.of("Wpisz pięć cyfr"));return;}
            try{startNativeGame(slots,Integer.parseInt(code));prompt.dismiss();}catch(IOException e){input.setError(e.getMessage());}
        });
        input.requestFocus();prompt.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
    }
    /** W-04: item 34 writes into the imported copy of the original password table, when there is one. */
    private void attachPasswords(GameSession session){File f=saved(kind.prefix+"native-passwords.sav");if(f.isFile())try{session.passwords=NativePasswordSlots.read(f);session.passwordFile=f;}catch(IOException ignored){}}
    void startCampaign(boolean wizard){try{OriginalGameView view=new OriginalGameView(this,archive);view.session.startCampaign(wizard);attachPasswords(view.session);if(original!=null)original.suspend();original=view;menu=null;setContentView(original);original.requestFocus();}catch(IOException e){showError(e.getMessage());}}
    private void startNativeGame(NativePasswordSlots slots,int code)throws IOException{
        NativePasswordSlots.Slot slot=slots.find(code);if(slot==null)throw new IOException(Texts.of("Nie ma takiego hasła w tym pliku"));
        OriginalGameView candidate=new OriginalGameView(this,archive);candidate.session.startFromPassword(slot);candidate.session.passwords=slots;candidate.session.passwordFile=saved(kind.prefix+"native-passwords.sav");
        if(original!=null)original.suspend();original=candidate;menu=null;setContentView(original);original.requestFocus();
    }
    private void importNativeSave(Uri uri){
        if(importing)return;importing=true;if(status!=null)status.setText(Texts.of("Sprawdzanie zapisu oryginalnej gry…"));
        new Thread(()->{
            File incoming=new File(getFilesDir(),"native-passwords.importing");
            try{
                try(InputStream source=getContentResolver().openInputStream(uri);OutputStream out=new FileOutputStream(incoming)){
                    if(source==null)throw new IOException(Texts.of("Nie można otworzyć wybranego pliku"));
                    byte[] buffer=new byte[32768];int n;long total=0;while((n=source.read(buffer))!=-1){total+=n;if(total>GogArchive.MAX_FILE)throw new IOException(Texts.of("Plik jest za duży"));out.write(buffer,0,n);}
                }
                NativePasswordSlots slots=NativePasswordSlots.read(incoming);
                runOnUiThread(()->{
                    if(isFinishing()||isDestroyed()){incoming.delete();return;}
                    if(!incoming.renameTo(saved(kind.prefix+"native-passwords.sav"))){incoming.delete();importing=false;showHome();showError(Texts.of("Nie można zapisać kopii pliku"));return;}
                    importing=false;showHome();showPasswordPrompt(slots);
                });
            }catch(Exception e){incoming.delete();runOnUiThread(()->{if(isFinishing()||isDestroyed())return;importing=false;showHome();showError(e.getMessage());});}
        },"Native save import").start();
    }
    /** W-18: hiscore.dat in app storage, same layout as the original (HiscoreTable, EXE 0x429730/0x429ed0). */
    private File hiscoreFile(){return saved(kind.prefix+"hiscore.dat");}
    private HiscoreTable loadHiscores(){File f=hiscoreFile();try{if(!f.isFile()||f.length()!=HiscoreTable.SIZE)return new HiscoreTable(null);byte[] b=new byte[HiscoreTable.SIZE];try(DataInputStream in=new DataInputStream(new FileInputStream(f))){in.readFully(b);}return new HiscoreTable(b);}catch(IOException e){return new HiscoreTable(null);}}
    private void saveHiscores(HiscoreTable t){File tmp=new File(getFilesDir(),"hiscore.tmp");try(OutputStream out=new FileOutputStream(tmp)){out.write(t.bytes());}catch(IOException e){tmp.delete();return;}if(!tmp.renameTo(hiscoreFile())){hiscoreFile().delete();tmp.renameTo(hiscoreFile());}}
    /** Called when a run ends (no lives left or campaign finished). */
    void endRun(int score){
        leaveGame();runFile().delete();new File(runFile().getPath()+".bak").delete(); // a finished run cannot be continued
        HiscoreTable table=loadHiscores();int rank=table.insert(score);
        if(rank<0){showHiscores(-1);return;}
        EditText input=new EditText(this);input.setSingleLine(true);input.setHint(Texts.of("Imię"));input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(HiscoreTable.NAME_LIMIT)});
        AlertDialog prompt=new AlertDialog.Builder(this).setTitle(Texts.of("Nowy wynik: ")+score).setMessage(Texts.of("Miejsce ")+(rank+1)+Texts.of(". Wpisz imię.")).setView(input).setCancelable(false)
            .setPositiveButton(Texts.of("ZAPISZ"),(d,w)->{table.setName(rank,input.getText().toString());saveHiscores(table);showHiscores(rank);}).create();
        prompt.show();
    }
    void showHiscores(int highlight){
        leaveGame();if(menu==null){menu=new MenuView(this,archive,MenuView.Screen.MENU,RunState.exists(runFile()));setContentView(menu);menu.requestFocus();music(MusicRules.menu(kind));}
        menu.scores(loadHiscores(),highlight);
    }
    /** U-10: the last map leads to the ending, which leads to the scores. */
    void showEnding(int score){leaveGame();menu=new MenuView(this,archive,MenuView.Screen.MENU,false);setContentView(menu);menu.requestFocus();menu.ending(score);music(MusicRules.ending(kind));}
    private void showError(String message){new AlertDialog.Builder(this).setTitle(Texts.of("Nie udało się odczytać danych")).setMessage(Texts.error(message)).setPositiveButton("OK",null).show();}
    private void browseImages(){
        ArrayList<String> names=new ArrayList<String>();for(GogArchive.Entry e:archive.entries())if(e.name.toLowerCase(Locale.ROOT).endsWith(".pcx"))names.add(e.name);
        new AlertDialog.Builder(this).setTitle(Texts.of("Grafiki z Twojego Gnomes.dat")).setItems(names.toArray(new String[0]),(dialog,which)->{
            try{PcxImage pcx=PcxImage.decode(archive.read(names.get(which)),false);ImageView image=new ImageView(this);image.setAdjustViewBounds(true);image.setImageBitmap(Bitmap.createBitmap(pcx.argb,pcx.width,pcx.height,Bitmap.Config.ARGB_8888));ScrollView scroll=new ScrollView(this);scroll.addView(image);new AlertDialog.Builder(this).setTitle(names.get(which)).setView(scroll).setPositiveButton(Texts.of("ZAMKNIJ"),null).show();}catch(IOException e){showError(e.getMessage());}
        }).setNegativeButton(Texts.of("WRÓĆ"),null).show();
    }
    private void browseAnimations(){
        ArrayList<String> names=new ArrayList<String>();for(GogArchive.Entry e:archive.entries())if(e.name.toLowerCase(Locale.ROOT).endsWith(".anm"))names.add(e.name);
        new AlertDialog.Builder(this).setTitle(Texts.of("Animacje z Twojego Gnomes.dat")).setItems(names.toArray(new String[0]),(dialog,which)->{
            try{preview=new AnimationPreviewView(this,archive,names.get(which));setContentView(preview);}catch(IOException e){showError(e.getMessage());}
        }).setNegativeButton(Texts.of("WRÓĆ"),null).show();
    }
    @Override protected void onActivityResult(int request,int result,Intent intent){
        super.onActivityResult(request,result,intent);getWindow().getDecorView().setSystemUiVisibility(4102);
        if(request==11&&result==RESULT_OK&&intent!=null&&intent.getData()!=null){importNativeSave(intent.getData());return;}
        if(request!=10||result!=RESULT_OK||intent==null||intent.getData()==null)return;
        final Uri uri=intent.getData();importing=true;status.setText(Texts.of("Sprawdzanie archiwum, obrazów i poziomów…"));
        new Thread(()->{
            File incoming=new File(getFilesDir(),"Gnomes.importing");final GameKind[] imported=new GameKind[1];
            try{
                try(InputStream source=getContentResolver().openInputStream(uri);OutputStream out=new FileOutputStream(incoming)){
                    if(source==null)throw new IOException(Texts.of("Nie można otworzyć wybranego pliku"));
                    byte[] buffer=new byte[32768];long total=0;int n;
                    while((n=source.read(buffer))!=-1){total+=n;if(total>GogArchive.MAX_FILE)throw new IOException(Texts.of("Plik jest za duży"));out.write(buffer,0,n);}
                }
                try(GogArchive candidate=new GogArchive(incoming)){
                    imported[0]=GameKind.of(candidate);if(imported[0]==null)throw new IOException(Texts.of("Brak wymaganych zasobów Brave Dwarves"));
                    if(imported[0]==GameKind.BD2)new Bd2Catalog(candidate);
                    for(GogArchive.Entry e:candidate.entries()){
                        byte[] bytes=candidate.read(e.name);String lower=e.name.toLowerCase(Locale.ROOT);
                        if(lower.endsWith(".pcx"))PcxImage.decode(bytes,true);
                        if(lower.endsWith(".bmp")&&!BmpImage.jpeg(bytes))BmpImage.decode(bytes,true);
                        if(lower.matches("data/levels/[^/]+/level_[0-9]{3}_[0-9]{3}"))new Bd2Room(bytes);
                        if(lower.matches("data/levels/level[0-9]{4}\\.dat"))new OriginalLevel(bytes);
                    }
                }
                runOnUiThread(()->{
                    if(isFinishing()||isDestroyed()){incoming.delete();return;}
                    try{
                        closeArchive();kind=imported[0];getSharedPreferences("library",MODE_PRIVATE).edit().putString("game",kind.prefix).apply();
                        File target=dataFile();
                        if(!incoming.renameTo(target))throw new IOException(Texts.of("Nie można zapisać zaimportowanego pliku"));
                        archive=new GogArchive(target);prepareSound();importing=false;showHome();
                    }catch(IOException e){incoming.delete();if(archive==null&&dataFile().isFile())try{archive=new GogArchive(dataFile());}catch(IOException ignored){}importing=false;showOptions();showError(e.getMessage());}
                });
            }catch(Exception e){String reason=importError(e);incoming.delete();runOnUiThread(()->{if(isFinishing()||isDestroyed())return;importing=false;showOptions();showError(reason);});}
        },"Gnomes import").start();
    }
    /** PORT: total streams for all samples; the EXE has a limit per sample only. */
    private static final int SOUND_STREAMS=24;
    private Sound.Limiter soundLimiter;
    private final int[] soundIds=new int[Sound.values().length];
    private void prepareSound(){
        if(sounds!=null)sounds.release();loadedSounds.clear();java.util.Arrays.fill(soundIds,0);soundLimiter=new Sound.Limiter(kind);
        sounds=new SoundPool.Builder().setMaxStreams(SOUND_STREAMS).build();
        sounds.setOnLoadCompleteListener((pool,id,result)->{if(result==0)loadedSounds.add(id);});
        if(kind!=GameKind.BD2)for(Sound sound:Sound.values())if(sound.limit(kind)>0)try{ // a missing or broken sample stays silent, the others still play
            String file=sound.fileIn(archive,kind);byte[] wav=archive.read(file);soundLimiter.setLength(sound,Sound.length(wav));
            File copy=new File(getCacheDir(),"sound-"+sound.ordinal()+file.substring(file.length()-4));try(OutputStream out=new FileOutputStream(copy)){out.write(wav);}
            soundIds[sound.ordinal()]=sounds.load(copy.getPath(),1);
        }catch(IOException e){android.util.Log.w("BraveOpenDwarves","Brak probki "+sound+": "+e.getMessage());}
        if(musicPlayer!=null)musicPlayer.stop();musicPlayer=new MusicPlayer(archive);applyVolume();
    }
    private float effectVolume=.99f;
    void play(Sound sound){
        int id=soundIds[sound.ordinal()];
        if(sounds!=null&&id!=0&&loadedSounds.contains(id)&&soundLimiter.start(sound,android.os.SystemClock.uptimeMillis()))sounds.play(id,effectVolume,effectVolume,1,0,1);
    }
    void playPickup(boolean key){play(key?Sound.KEY:Sound.GEM);}
    @Override protected void onPause(){super.onPause();stopped=true;if(musicPlayer!=null)musicPlayer.setPaused(true);if(original!=null)original.suspend();if(preview!=null)preview.suspend();if(lands!=null)lands.suspend();}
    @Override public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(focus)getWindow().getDecorView().setSystemUiVisibility(4102);}
    @Override protected void onResume(){super.onResume();stopped=false;if(musicPlayer!=null)musicPlayer.setPaused(false);getWindow().getDecorView().setSystemUiVisibility(4102);if(original!=null)original.resume();if(preview!=null)preview.resume();if(lands!=null)lands.resume();}
    @Override public void onBackPressed(){
        if(menu!=null){if(!menu.back())super.onBackPressed();}
        else if(landPage)showLands();
        else if(lands!=null&&lands.back())return;
        else if(archive!=null)showHome();else super.onBackPressed();
    }
    @Override protected void onDestroy(){if(musicPlayer!=null)musicPlayer.stop();if(sounds!=null)sounds.release();if(landSounds!=null)landSounds.close();if(archive!=null)try{archive.close();}catch(IOException ignored){}super.onDestroy();}
}



















