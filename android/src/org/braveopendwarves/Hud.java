package org.braveopendwarves;

import android.graphics.*;
import java.io.IOException;
import org.braveopendwarves.data.*;

/** U-03..U-05, U-16: panel.pcx and weapanel.pcx as 0x4219b0 and 0x422600 draw them. */
final class Hud {
    private static final int W=TouchControls.WIDTH,H=TouchControls.HEIGHT;
    private static final String[] BUBBLES={"w_bubble","wf_bubble","wa_bubble","we_bubble"},STONES={"r_stone","w_stone","g_stone"};
    private final Bitmap panel,weaponPanel,weapons,digits;
    private final SpriteFrames frames,weaponFrames,digitFrames;
    private final Paint paint=new Paint(0);
    private final Rect source=new Rect(),target=new Rect();

    Hud(OriginalGameView view)throws IOException{
        panel=view.bitmap("Data/Panel.pcx");weaponPanel=view.bitmap("Data/weapanel.pcx");weapons=view.bitmap("Data/Weapons.pcx");digits=view.bitmap("Data/Fonts.pcx");
        frames=new SpriteFrames(view.archive.read("Data/PANEL.FRM"),panel.getWidth(),panel.getHeight());
        weaponFrames=new SpriteFrames(view.archive.read("Data/weapanel.frm"),weaponPanel.getWidth(),Integer.MAX_VALUE); // its orb entries lie below the picture
        digitFrames=new SpriteFrames(view.archive.read("Data/fonts.frm"),digits.getWidth(),digits.getHeight());
    }
    private void part(Canvas c,Bitmap sheet,int sx,int sy,int w,int h,int x,int y){source.set(sx,sy,sx+w,sy+h);target.set(x,y,x+w,y+h);c.drawBitmap(sheet,source,target,paint);}
    private void frame(Canvas c,SpriteFrames set,Bitmap sheet,String name,int x,int y)throws IOException{SpriteFrames.Frame f=set.get(name);part(c,sheet,f.x,f.y,f.width,f.height,x,y);}
    /** 0x422240: digits one pixel apart. */
    private void number(Canvas c,int value,int x,int y)throws IOException{
        SpriteFrames.Frame f=digitFrames.get("vikingfont_0");
        for(char d:Integer.toString(Math.max(0,value)).toCharArray()){part(c,digits,f.x+(d-'0')*f.width,f.y,f.width,f.height,x,y);x+=f.width+1;}
    }
    private static int width(int value){return Integer.toString(Math.max(0,value)).length()*16;}

    void draw(Canvas c,GameSession s)throws IOException{
        CombatWorld w=s.combat;int right=W-76,spell=w.selectedSpell,channel=spell%4;
        frame(c,frames,panel,"h_bubble",right,12);
        SpriteFrames.Frame heart=frames.get("f_heart");int full=Math.min(heart.height,heart.height*Math.max(0,w.health)/s.maxHealth()),empty=heart.height-full;
        if(full>0)part(c,panel,heart.x,heart.y+empty,heart.width,full,right,12+11+empty);
        int lives=Math.max(0,s.retryState.lives);number(c,lives,right-10-width(lives),44);
        frame(c,frames,panel,BUBBLES[channel],10,12);
        part(c,weapons,spell*40,s.wizard?0:40,40,40,21,23);
        if(w.abilityLevels[channel]!=0)number(c,w.energy[channel],84,44);
        for(int i=0;i<3;i++)if((s.keys>>i&1)!=0&&(s.door.progress<0||((int)(s.time*OriginalClock.HZ)>>2&1)==0))frame(c,frames,panel,STONES[i],14,84+i*20);
        // PORT: the EXE keeps the purse and the head in the lower corners, where the touch buttons are.
        frame(c,frames,panel,"Money",190,12);number(c,s.totalScore(),264,44);
        int level=w.levelNumber>1000?w.levelNumber-1000:w.levelNumber;
        frame(c,frames,panel,s.wizard?"Head1":"Head2",right-150,12);number(c,level,right-160-width(level),44);
        if(s.game.bossMap(w.levelNumber)){
            SpriteFrames.Frame bar=frames.get("Boss_Panel"),life=frames.get("Boss_Life");int x=(W-bar.width)/2,total=0;
            for(CombatWorld.Foe f:w.foes)if(f.type>=8&&f.type<=12)total+=f.maxHealth();
            frame(c,frames,panel,"Boss_Panel",x,20);
            int length=total==0?0:Math.max(0,Math.min(life.width,(int)((long)life.width*w.bossHealth()/total)));
            if(length>0)part(c,panel,life.x,life.y,length,life.height,x+7,25);
        }
    }
    void drawSpells(Canvas c,GameSession s)throws IOException{
        if(s.game!=GameKind.ONE){ // T0x40e590
            frame(c,weaponFrames,weaponPanel,"panel",TouchControls.BOOK_X,TouchControls.BOOK_Y);
            for(int i=0;i<12;i++)part(c,weapons,i*40,((s.wizard?2:4)+(s.combat.spellUnlocked(i)?1:0))*40,40,40,TouchControls.bookX(i%4),TouchControls.bookY(i/4));
            int chosen=s.combat.selectedSpell;frame(c,weaponFrames,weaponPanel,"cursor",TouchControls.bookX(chosen%4)-20,TouchControls.bookY(chosen/4)-20);return;
        }
        int x=TouchControls.PANEL_X,y=TouchControls.PANEL_Y;
        frame(c,weaponFrames,weaponPanel,"panel",x,y);
        for(int i=0;i<12;i++)part(c,weapons,i*40,((s.wizard?2:4)+(s.combat.spellUnlocked(i)?1:0))*40,40,40,x+31+i%4*96,y+109+i/4*60);
        frame(c,weaponFrames,weaponPanel,"cursor",x+24+s.combat.selectedSpell%4*96,y+101+s.combat.selectedSpell/4*60);
    }
}
