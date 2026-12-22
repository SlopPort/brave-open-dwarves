package org.braveopendwarves.data;
import java.util.*;

/** First playable combat model; not a reconstruction of original EXE behavior. */
public final class CombatWorld {
    private static final Random random=new Random();
    /** Makes headless runs repeatable. */
    public static void seed(long value){random.setSeed(value);}
    static int randomBelow(int bound){return random.nextInt(bound);}
    private static float fireDelay(){return OriginalClock.seconds(100+random.nextInt(400));}
    public static final class Foe {
        /** Place before the last step, for drawing only. */
        public float shownX=Float.NaN,shownY;
        public float x,y,vy,turnCooldown,attackCooldown,attackTime,teleportCooldown;
        public boolean teleportPending;
        /** EXE actor +0x4c bit2: retained independently of the state timer boundary. */
        public boolean contactActive=true;
        /** EXE states 4 and 6 of type 2: seconds until it returns, and hidden time after returning. */
        public float respawnTime,hiddenTime,spawnX,spawnY;
        /** EXE type 3: state 7 hanging, flag +0x4c bit 3 climbing, and the 20 tick flap counter. */
        public boolean asleep,hung,climbing;
        /** Types8/9/10/12 also use this saved field for sub-ULP residual of their long death timers. */
        public float flapClock;
        private boolean returnedThisStep;
        /** EXE state 11 of type 5: seconds left of the pause before it turns round. */
        public float pauseTime;
        /** Drives the 6 tick walk cycle of type 5; EXE counter +0x2c. */
        public float animClock;
        private static final int[] CRAWL_WALK={0,1,2,1},SHOOT_AIM={4,3,0,1};
        /** EXE 0x40f160 (type 2) and 0x40a020 (type 6): column and row of the 64 px wide cell. */
        public int[] crawlFrame(){
            if(hiddenTime>0){int left=(int)Math.ceil(hiddenTime*OriginalClock.HZ-.001f);return new int[]{5-left*5/100,1};}
            int t;
            if(type==6&&attackTime>0){int left=(int)Math.ceil(attackTime*OriginalClock.HZ-.001f);t=SHOOT_AIM[Math.min(3,left*3/80)];}
            else t=CRAWL_WALK[(int)(animClock*OriginalClock.HZ/(type==2?8:6)+.001f)%4];
            return new int[]{direction>0?t:9-t,0};
        }
        private static final int[] BAT_FLY={0,2,0,2},TROLL_WALK={0,1,2,3},TROLL_THROW={5,4,5};
        /** EXE 0x407170 (type 3, 44x54) and 0x40ebe0 (type 4, 92x105): left and top pixel of the cell. */
        public int[] sheetFrame(){
            int w=width(),h=height(),left=(int)Math.ceil(hiddenTime*OriginalClock.HZ-.001f);
            if(type==3){
                if(hiddenTime>0){int n=5-left*5/100;return new int[]{n*w,n<4?h:0};}
                if(asleep)return new int[]{3*w,0};
                int t=BAT_FLY[(int)(animClock*OriginalClock.HZ/5+.001f)%4];
                return new int[]{direction>0?t*w:452-(t+1)*w,0};
            }
            if(hp<=0)return new int[]{0,3*h};
            if(hiddenTime>0)return new int[]{(4-left*3/40)*w,3*h};
            int t;
            if(attackTime>0){int ticks=(int)Math.ceil(attackTime*OriginalClock.HZ-.001f);t=TROLL_THROW[Math.min(2,ticks*3/30)];}
            else t=TROLL_WALK[(int)(animClock*OriginalClock.HZ/8+.001f)%4];
            return new int[]{(direction>0?5-t:t)*w,direction>0?0:h};
        }
        private static final int[] RISE_FRAMES={0,1,0,1,0,1,2,3,3};
        /** EXE 0x40e440: column and row of the 96x90 type 5 cell for the current state. */
        public int[] bruteFrame(){
            if(hp<=0)return new int[]{0,3};
            if(hiddenTime>0){int left=(int)Math.ceil(hiddenTime*OriginalClock.HZ-.001f);return new int[]{RISE_FRAMES[Math.max(0,Math.min(8,8-left*8/40))],3};}
            boolean right=direction>0;
            if(pauseTime>0){int left=(int)Math.ceil(pauseTime*OriginalClock.HZ-.001f),t=((left>>5)&1)==0?3:2;return new int[]{right?3-t:t,2};}
            if(attackTime>0)return new int[]{right?0:5,right?0:1};
            int t=(int)(animClock*OriginalClock.HZ/6+.001f)%4;return new int[]{right?5-t:t,right?0:1};
        }
        private AnmAnimations minotaurAnimations,spiderAnimations,fireAnimations,lichAnimations,wormAnimations;
        /** Selected ANM for types8/9/10/11/12; legacy public field name retained.0 is legacy/unselected. */
        public int minotaurAnimation;
        private static final String[] MINO_ANIM={"","WalkRight","WalkLeft","KickRight","KickLeft","FallRight","FallLeft","Dead"};
        private int wantedMinotaurAnimation(){return hp<=0||hiddenTime>0?7:attackTime>0?(direction>0?3:4):vy>0?(direction>0?5:6):(direction>0?1:2);}
        public String minotaurSequence(){return MINO_ANIM[minotaurAnimation==0?wantedMinotaurAnimation():minotaurAnimation];}
        private void advanceBossAnimation(float dt,int desired){
            if(minotaurAnimation==0){minotaurAnimation=desired;if(desired==3||desired==4)animClock=Math.max(0,OriginalClock.seconds(type==8?29:79)-attackTime);}
            else if(minotaurAnimation!=desired){minotaurAnimation=desired;animClock=0;}
            else animClock+=dt;
        }
        public AnmAnimations.Frame minotaurFrame(){float clock=minotaurAnimation==0&&attackTime>0?OriginalClock.seconds(79)-attackTime:animClock;return minotaurAnimations==null?null:minotaurAnimations.sampleNative(minotaurSequence(),clock*OriginalClock.HZ);}
        private static final String[] SPIDER_ANIM={"","WalkRight","WalkLeft","AttackRight","AttackLeft","","","DeadSpider"};
        private int wantedSpiderAnimation(){return hp<=0||hiddenTime>0?7:attackTime>0?(direction>0?3:4):(direction>0?1:2);}
        public String spiderSequence(){return SPIDER_ANIM[minotaurAnimation==0?wantedSpiderAnimation():minotaurAnimation];}
        public AnmAnimations.Frame spiderFrame(){float clock=minotaurAnimation==0&&attackTime>0?OriginalClock.seconds(29)-attackTime:animClock;return spiderAnimations==null?null:spiderAnimations.sampleNative(spiderSequence(),clock*OriginalClock.HZ);}
        private static final String[] FIRE_ANIM={"","WalkRight","WalkLeft","CastRight","CastLeft","FallRight","FallLeft","Dead"};
        public String fireSequence(){return FIRE_ANIM[minotaurAnimation==0?wantedMinotaurAnimation():minotaurAnimation];}
        public AnmAnimations.Frame fireFrame(){float clock=minotaurAnimation==0&&attackTime>0?OriginalClock.seconds(79)-attackTime:animClock;return fireAnimations==null?null:fireAnimations.sampleNative(fireSequence(),clock*OriginalClock.HZ);}
        private static final String[] LICH_ANIM={"","WalkRight","WalkLeft","CastRight","CastLeft","FallRight","FallLeft","Dead"};
        /** Bit128 retains the last frame source after an unavailable sequence (EXE401daf). */
        private void advanceLichAnimation(float dt){
            int desired=wantedMinotaurAnimation();
            if(lichAnimations!=null&&lichAnimations.sampleNative(LICH_ANIM[desired],0)==null){
                if(minotaurAnimation==0)minotaurAnimation=direction>0?1:2;
                minotaurAnimation|=128;return;
            }
            advanceBossAnimation(dt,desired);
        }
        public String lichSequence(){return LICH_ANIM[minotaurAnimation==0?wantedMinotaurAnimation():minotaurAnimation&127];}
        public boolean lichFrameFrozen(){return (minotaurAnimation&128)!=0;}
        public AnmAnimations.Frame lichFrame(){
            if(lichAnimations==null)return null;
            float clock=minotaurAnimation==0&&attackTime>0?OriginalClock.seconds(79)-attackTime:animClock;
            AnmAnimations.Frame frame=lichAnimations.sampleNative(lichSequence(),clock*OriginalClock.HZ);
            // Older saves never recorded the last selected frame before falling.
            return frame==null&&minotaurAnimation==0?lichAnimations.sampleNative(direction>0?"WalkRight":"WalkLeft",clock*OriginalClock.HZ):frame;
        }
        private static final String[] WORM_ANIM={"","WalkRight","WalkLeft","AttackRight","AttackLeft","","","DeadRight","DeadLeft"};
        private int wantedWormAnimation(){return hp<=0||hiddenTime>0?(direction>0?7:8):attackTime>0?(direction>0?3:4):(direction>0?1:2);}
        public String wormSequence(){return WORM_ANIM[minotaurAnimation==0?wantedWormAnimation():minotaurAnimation];}
        public AnmAnimations.Frame wormFrame(){float clock=minotaurAnimation==0&&attackTime>0?OriginalClock.seconds(79)-attackTime:animClock;return wormAnimations==null?null:wormAnimations.sampleNative(wormSequence(),clock*OriginalClock.HZ);}
        public int bodyWidth(){AnmAnimations.Frame frame=type==10?minotaurFrame():type==8?spiderFrame():type==11?fireFrame():type==12?lichFrame():type==9?wormFrame():null;return frame==null?width():frame.width;}
        public int bodyHeight(){AnmAnimations.Frame frame=type==10?minotaurFrame():type==8?spiderFrame():type==11?fireFrame():type==12?lichFrame():type==9?wormFrame():null;return frame==null?height():frame.height;}
        /** EXE contact calls width(arg0): types10/11/12 return106; bound actors use ANM height. */
        public int contactWidth(){return game==GameKind.TREASURES?width():type==10||type==11||type==12?106:type==8||type==9?bodyWidth():width();}
        public int contactHeight(){return type==10||type==8||type==9||type==11||type==12?bodyHeight():height();}
        public int direction=1,hp=2;
        public final int type;
        public final GameKind game;
        public int height(){return game.foeHeight(type);}
        public int width(){return game.foeWidth(type);}
        public float center(){return x+width()/2f;}
        public int maxHealth(){return VitalStats.health(type);}
        public Foe(int type,float x,float y){this(type,x,y,GameKind.ONE);}
        public Foe(int type,float x,float y,GameKind game){this.type=type;this.game=game;this.x=x;this.y=y;spawnX=x;spawnY=y;hp=maxHealth();asleep=type==3;attackCooldown=(type==10||type==11||type==12)?fireDelay():type==4||type==5||type==6||type==9?0:.8f;if(type==10||type==11||type==12)teleportCooldown=OriginalClock.seconds(100+random.nextInt(200));}
    }
    /** EXE table 0x49e0e8, index = projectile type: damage, range budget, speed per tick. */
    public static final int[][] BOLT_TABLE={{0,0,0},{10,256,8},{5,512,4},{4,512,10},{35,16,0},{13,384,8},{7,448,10},{2,32,4},{12,384,8},{5,512,4},{1,1920,6},{3,960,5},{10,320,5},{1,3200,5},{15,640,7},{2,64,2},{5,960,5},{1,384,8},{1,256,8},{1,6400,5},{1,512,8},{10,512,5},{1,256,1},{3,128,4},{5,512,8},{5,512,10},{1,1280,10},{3,512,4},{12,384,8},{12,384,8},{3,960,5},{10,320,5}}; // 28..31 only in the later game, T0x4b8368
    /** EXE 0x40330a..0x403380: each tick budget -= speed (1 if speed is 0); the shot expires once budget < 0. */
    public static int lifeTicks(int kind){int speed=Math.max(1,BOLT_TABLE[kind][2]);return BOLT_TABLE[kind][1]/speed+1;}
    /** Table field +0x10: the shot keeps its damage when it intercepts (EXE 0x405609). */
    public static boolean piercing(int kind){return kind>=0&&kind<32&&(PIERCING>>kind&1)!=0;}
    private static final int PIERCING=1<<7|1<<10|1<<11|1<<13|1<<15|1<<17|1<<18|1<<19|1<<20|1<<22|1<<23|1<<26;
    /** EXE table 0x49e400 field +8, per spell. */
    private static final int[] SPELL_DELAY={8,8,8,1,8,10,8,10,8,8,8,2};
    /** EXE 0x40af10: 16 ticks of shot pose, then counter must exceed the delay. */
    public static int castTicks(int spell){return 16+SPELL_DELAY[spell]+1;}
    /** EXE table 0x49e4c8 per warrior attack: cost, channel (id%4 implied), delay +8, flag +0xa. */
    public static final int[][] WARRIOR_TABLE={{2,8,1},{2,8,1},{2,8,1},{2,10,0},{5,8,1},{5,8,1},{5,8,1},{5,10,0},{9,8,1},{9,8,1},{9,8,1},{9,10,1}};
    /** EXE 0x40d8ff..0x40db66: projectile type, y offset from feet, wind-up ticks +0x38; type -1 acts at once. */
    public static final int[][] WARRIOR_ATTACK={{24,-25,19},{4,-32,10},{21,-30,20},{12,0,20},{24,-25,19},{20,-35,19},{17,-30,20},{18,-3,19},{-1,-25,19},{22,-18,19},{23,0,19},{19,0,19}};
    /** EXE direction tables 0x49e388 and 0x49e3a8, multiplied by the shot speed. */
    public static final float[] DIR_X={0,1,1.4f,1,0,-1,-1.4f,-1},DIR_Y={-1.4f,-1,0,1,1.4f,1,0,-1.4f};
    /** Sizes of mis_8,9,6,3,2,1,4,7 (frame cache 0x4a614c, indexed by direction). */
    static final int[] MISSILE_W={12,25,30,25,12,24,30,25},MISSILE_H={30,23,12,23,30,23,12,23};
    private boolean spellFiveFlip;
    /** Half of the hero's height in the tick of a shot: 80 of 0x40a330, 60 of T0x4080f0. */
    private int bodyMiddle(){return game==GameKind.ONE?40:30;}
    /** EXE 0x404401: orbits the hero, radius grows for 64 ticks of budget, spirals out for the last 256. */
    private void orbit(Bolt b,float heroCenter,float heroFeet){
        b.budget-=BOLT_TABLE[13][2];b.frame=(b.angle>>3)&3;b.angle+=3;double a=2*Math.PI*b.angle/360;
        b.x=heroCenter+(float)(b.radius*Math.cos(a));b.y=heroFeet-bodyMiddle()+(float)(b.radius*Math.sin(a));
        if(b.budget<256){b.radius+=5;b.angle-=2;}
        else if(b.budget>BOLT_TABLE[13][1]-64)b.radius=BOLT_TABLE[13][1]-b.budget;
        else b.radius=64;
    }
    /** EXE 0x40be17: eight type 16 rocks, each under a solid or off-map cell near the screen centre. */
    private void castRockfall(float heroFeet){
        int baseCol=Math.floorDiv((int)(viewportX+viewportWidth/2),64),baseRow=Math.floorDiv((int)heroFeet,64);
        for(int i=0;i<8;i++){
            int col=baseCol,row=baseRow;boolean found=false;
            for(int tries=0;tries<100&&!found;tries++){
                col=baseCol+randomBelow(12)-6;row=baseRow+randomBelow(8)-4;
                int[] top=level.cell(col,row);if(top!=null&&top[0]!=1)continue;
                row++;int[] below=level.cell(col,row);found=below!=null&&below[0]!=1;
            }
            int dir=randomBelow(10)<5?-1:1;Bolt b=new Bolt(col*64,row*64,dir*OriginalClock.speed(5),false,16);b.variant=dir;bolts.add(b);
        }
    }
    /** EXE 0x40dc15: creates the projectile of the attack whose wind-up just ended. */
    private void releaseBlow(float heroCx,float heroFeet){
        int[] a=WARRIOR_ATTACK[pendingAttack];int kind=a[0];
        float x=heroCx+(kind==4?0:pendingDirection*(game.heroWidth(false)/2)),y=heroFeet+a[1];
        if(kind==23){x=heroCx+pendingSkyX;y=heroFeet+pendingSkyY;}
        Bolt b=new Bolt(x,y,pendingDirection*OriginalClock.speed(BOLT_TABLE[kind][2]),false,kind);
        if(kind==19||kind==22||kind==23){b.speed=0;b.angle=pendingDirection;b.budget=BOLT_TABLE[kind][1];b.variant=kind==22?12:kind==23?(game==GameKind.ONE?5:13):0;}
        if(kind==24){b.angle=pendingDirection;b.radius=BOLT_TABLE[24][2];b.generation=pendingAttack==4?7:pendingAttack==0?2:0;} // 0x40dbf0, T0x41ebc0
        if(kind==21)b.variant=pendingDirection>0?2:6;
        if(kind==18){b.speed=0;b.variant=7;b.budget=BOLT_TABLE[18][1];b.angle=pendingDirection;}
        if(kind==12){b.speed=pendingDirection*OriginalClock.speed(15);b.verticalSpeed=-OriginalClock.speed(8);}
        bolts.add(b);
        if(pendingAttack==3||pendingAttack==7||pendingAttack==11)particles.burst(x,y-5,Particles.BURST,-1); // 0x40dbc0
        if(Sound.blow(pendingAttack)!=null)sounds.sound(Sound.blow(pendingAttack));
        if(pendingAttack==3||pendingAttack==7)shakeTime=OriginalClock.seconds(5); // C-19: 0x4b0444 = 5
    }
    /** EXE 0x403b19 and 0x4058e0: after 64/speed ticks, re-aims at the nearest foe within the table range. */
    private void homeBlow(Bolt b){
        if(b.age*OriginalClock.HZ<=64f/BOLT_TABLE[21][2])return;
        Foe best=nearestFoe(b);if(best==null)return;
        if(game==GameKind.TREASURES){steer(b,best.center(),best.y+best.height()/2,5);return;}
        float dx=best.center()-b.x,dy=best.y+best.height()/2-b.y,len=(float)Math.sqrt(dx*dx+dy*dy);if(len==0)return;
        b.speed=dx/len*OriginalClock.speed(5);b.verticalSpeed=dy/len*OriginalClock.speed(5);
    }
    /** EXE 0x4058e0 and T0x403080. */
    private Foe nearestFoe(Bolt b){
        Foe best=null;float bestDist=BOLT_TABLE[b.kind][1]*BOLT_TABLE[b.kind][1];
        for(Foe f:foes)if(f.hp>0&&f.hiddenTime<=0){float dx=f.center()-b.x,dy=f.y+f.height()-b.y,d=dx*dx+dy*dy;if(d<bestDist){best=f;bestDist=d;}}
        return best;
    }
    /**
     * One eighth of a turn towards the target when it is more than 15 degrees off. T0x4038b9 multiplies the cosine by the
     * speed before acos, so a star of the later game turns only when the target is nearly square to its path.
     */
    private static void steer(Bolt b,float targetX,float targetY,float factor){
        double dx=targetX-b.x,dy=targetY-b.y,len=Math.sqrt(dx*dx+dy*dy),v=Math.sqrt((double)b.speed*b.speed+(double)b.verticalSpeed*b.verticalSpeed);if(len==0||v==0)return;
        double cos=factor*(dx*b.speed+dy*b.verticalSpeed)/(len*v);if(cos>1.000001*factor||factor>1&&Math.abs(cos)>1)return;
        int degrees=(int)Math.toDegrees(Math.acos(Math.max(-1,Math.min(1,cos))));if(degrees<=15)return;
        b.variant=(b.variant+(dx*b.verticalSpeed-dy*b.speed<0?1:7))&7;float pace=OriginalClock.speed(BOLT_TABLE[b.kind][2]);b.speed=DIR_X[b.variant]*pace;b.verticalSpeed=DIR_Y[b.variant]*pace;
    }
    /** EXE 0x403210 case 8 and T0x403fa0: a fire missile looks for its target on every eighth tick; those of the foes follow the hero. */
    private void homeMissile(Bolt b,float heroCx,float heroFeet){
        if((ticks(b)&7)!=0)return;
        if(b.hostile){steer(b,heroCx,heroFeet-game.heroHeight/2,1);return;}
        Foe best=nearestFoe(b);if(best!=null)steer(b,best.center(),best.y+best.height()/2,1);
    }
    private static int ticks(Bolt b){return (int)(b.age*OriginalClock.HZ+.5f);}
    /** EXE 0x40347e and T0x403456: a wave with charges left starts the next one above it, slower and rising; all within one tick. */
    private static void fanWave(Bolt b,java.util.List<Bolt> born){
        for(Bolt p=b;p.generation>0;){
            Bolt n=new Bolt(p.x,p.y-p.height(),p.angle*OriginalClock.speed(p.radius),p.hostile,24);n.game=p.game;n.damage=p.damage;n.angle=p.angle;n.age=p.age+1/OriginalClock.HZ;
            n.radius=p.radius-1;n.generation=p.generation-1;p.generation=0;n.verticalSpeed=p.verticalSpeed-OriginalClock.speed(1);
            n.life=(BOLT_TABLE[24][1]/Math.max(1,n.radius)-.25f)/OriginalClock.HZ;n.x+=n.speed/OriginalClock.HZ;n.y+=n.verticalSpeed/OriginalClock.HZ;n.verticalSpeed+=.1f*OriginalClock.HZ;born.add(n);p=n;
        }
    }
    /** EXE 0x416830 for the warrior projectiles: the real frame size instead of the port's old margins. */
    private static boolean exactHit(int kind){return kind==4||kind==17||kind==18||kind==19||kind==20||kind==21||kind==22||kind==23||kind==24;}
    private static final int[] SPRAY_X={0,21,30,21,0,-21,-30,-21},SPRAY_Y={-30,-21,0,21,30,21,0,-21};
    /** EXE 0x40408b: on even ticks emits a piercing type 8 shot in one of eight random directions. */
    private void sprayStars(Bolt b,java.util.List<Bolt> born){
        if(((int)(b.age*OriginalClock.HZ+.5f)&1)!=0)return;
        spray(b,randomBelow(8),game==GameKind.ONE?8:28,born);
    }
    private void spray(Bolt b,int d,int kind,java.util.List<Bolt> born){
        Bolt s=new Bolt(b.x+SPRAY_X[d],b.y+SPRAY_Y[d],b.speed+SPRAY_X[d]/2f*OriginalClock.HZ,false,kind);
        s.verticalSpeed=b.verticalSpeed+SPRAY_Y[d]/2f*OriginalClock.HZ;s.damage=b.damage;s.pierce=true;s.life=(64/BOLT_TABLE[8][2]+1-.25f)/OriginalClock.HZ;born.add(s);
    }
    /** EXE 0x403e2d: at budget 0xb0 a finger with charges left starts the next one, 1.5 widths ahead, on solid ground only. */
    private void growFinger(Bolt b,java.util.List<Bolt> born){
        b.budget-=BOLT_TABLE[18][2];
        if(b.variant==0||b.budget!=0xb0)return;
        Bolt next=new Bolt(b.x+b.angle*(b.width()*3/2),b.y,0,false,18);next.damage=b.damage;next.variant=b.variant-1;next.angle=b.angle;next.budget=BOLT_TABLE[18][1];b.variant=0;
        int[] cell=level.cell((int)(next.x/64),(int)((next.y+32)/64));
        if(cell!=null&&(cell[0]==1||(cell[5]&0x20)!=0))born.add(next);
    }
    /** EXE 0x40dadc: remembers where attack 10 strikes, relative to the hero at cast time. */
    private void aimFromSky(float x,float y){
        float targetX=viewportX+viewportWidth/2,best=768*768,hx=x+16,hy=y+49;
        for(Foe f:foes)if(f.hp>0){float dx=f.center()-hx,dy=f.y+f.height()-hy,d=dx*dx+dy*dy;if(d<best){best=d;targetX=f.center();}}
        pendingSkyX=targetX-hx;pendingSkyY=viewportY-hy;
    }
    /** EXE 0x403ce1: bounces 0..40 px above the feet, 64 px ahead of the hero. */
    private void orbitRock(Bolt b,float heroCx,float heroFeet){
        b.budget-=BOLT_TABLE[19][2];b.frame=Math.max(0,Math.min(9,b.budget*9/BOLT_TABLE[19][1]));
        int half=bodyMiddle(),a=ticks(b)*7,r=a%half,v=(a/half&1)!=0?r:half-r;
        b.x=heroCx+b.angle*64;b.y=heroFeet-(half-v);
    }
    /** EXE 0x40387e: dies on a ceiling or flag 0x80, falls over open cells, otherwise spreads along the ground. */
    private void spreadFlame(Bolt b,java.util.List<Bolt> born){
        b.budget-=BOLT_TABLE[22][2];int col=(int)(b.x/64);
        int up=game==GameKind.ONE?14-1:40/5-1,down=game==GameKind.ONE?14+1:40/2+1;int[] above=level.cell(col,(int)((b.y+up)/64));
        if(above!=null&&(above[0]==1||(above[5]&0x80)!=0)){b.life=0;return;}
        int[] below=level.cell(col,(int)((b.y+down)/64));
        if(below!=null&&below[0]==0&&(below[5]&0x20)==0){b.y+=4;return;}
        if(b.variant==0||b.budget>=250)return;
        Bolt next=new Bolt(b.x+(b.angle>0?30:-31),b.y,0,false,22);next.damage=b.damage;next.variant=b.variant-1;next.angle=b.angle;next.budget=BOLT_TABLE[22][1];b.variant=0;born.add(next);
    }
    /** EXE 0x4035f8: at budget 120 a column adds the next one below it and emits a piercing type 8 sideways. */
    private void chainLightning(Bolt b,java.util.List<Bolt> born){
        b.budget-=BOLT_TABLE[23][2];
        if(b.variant==0||b.budget>(game==GameKind.ONE?120:150))return; // T0x403563: the whole column stands in one tick
        Bolt next=new Bolt(b.x,b.y+(game==GameKind.ONE?122:124),0,false,23);next.damage=b.damage;next.variant=b.variant-1;next.angle=b.angle;next.budget=BOLT_TABLE[23][1];next.age=b.age;b.variant=0;born.add(next);
        spray(b,randomBelow(4)<2?3:5,game==GameKind.ONE?8:29,born);
        if(game!=GameKind.ONE)chainLightning(next,born);
    }
    public static final int TIMER_FIELDS=10,BOLT_FIELDS=16,MAX_SAVED_BOLTS=2000;
    /** Port checkpoint of the attack timers; not an EXE structure. */
    public float[] saveTimers(){return new float[]{cooldown,swing,meleeWindup,shieldClock,pendingSkyX,pendingSkyY,shield?1:0,pendingAttack,pendingDirection,spellFiveFlip?1:0};}
    public void loadTimers(float[] t){cooldown=t[0];swing=t[1];meleeWindup=t[2];shieldClock=t[3];pendingSkyX=t[4];pendingSkyY=t[5];shield=t[6]==1;pendingAttack=(int)t[7];pendingDirection=(int)t[8];spellFiveFlip=t[9]==1;}
    public static boolean validTimers(float[] t){
        if(t==null||t.length!=TIMER_FIELDS)return false;
        for(float v:t)if(Float.isNaN(v)||Float.isInfinite(v))return false;
        float max=OriginalClock.seconds(500);
        if(t[0]<0||t[0]>max||t[1]<0||t[1]>max||t[2]<0||t[2]>max||t[3]<0||t[3]>max||Math.abs(t[4])>100000||Math.abs(t[5])>100000)return false;
        if((t[6]!=0&&t[6]!=1)||(t[9]!=0&&t[9]!=1)||(t[8]!=1&&t[8]!=-1)||t[7]!=(int)t[7]||t[7]<0||t[7]>11)return false;
        return t[2]==0||WARRIOR_ATTACK[(int)t[7]][0]>=0;
    }
    public float[][] saveBolts(){
        int n=Math.min(bolts.size(),MAX_SAVED_BOLTS);float[][] out=new float[n][];
        for(int i=0;i<n;i++){Bolt b=bolts.get(i);out[i]=new float[]{b.x,b.y,b.life,b.verticalSpeed,b.age,b.speed,b.damage,b.variant,b.generation,b.angle,b.radius,b.budget,b.frame,b.pierce?1:0,b.hostile?1:0,b.kind};}
        return out;
    }
    public void loadBolts(float[][] saved){
        bolts.clear();
        for(float[] s:saved){Bolt b=new Bolt(s[0],s[1],s[5],s[14]==1,(int)s[15]);b.life=s[2];b.verticalSpeed=s[3];b.age=s[4];b.damage=(int)s[6];b.variant=(int)s[7];b.generation=(int)s[8];b.angle=(int)s[9];b.radius=(int)s[10];b.budget=(int)s[11];b.frame=(int)s[12];b.pierce=s[13]==1;bolts.add(b);}
    }
    /** Rejects values that could index outside the frame tables when a damaged checkpoint is drawn. */
    public static boolean validBolt(float[] s){
        if(s==null||s.length!=BOLT_FIELDS)return false;
        for(float v:s)if(Float.isNaN(v)||Float.isInfinite(v))return false;
        for(int i=0;i<6;i++)if(Math.abs(s[i])>1000000)return false;
        for(int i=6;i<13;i++)if(s[i]!=(int)s[i]||Math.abs(s[i])>16000000)return false;
        if(s[4]<0||(s[13]!=0&&s[13]!=1)||(s[14]!=0&&s[14]!=1)||s[15]!=(int)s[15]||s[15]<0||s[15]>=BOLT_TABLE.length)return false;
        int kind=(int)s[15];
        if(kind==9&&(s[7]<0||s[7]>7))return false;
        if(kind==13&&(s[12]<0||s[12]>3))return false;
        return kind!=19||(s[12]>=0&&s[12]<=9);
    }
    /** EXE 0x40f0c1 with probes 0x415980, 0x415ae0, 0x415ce0: one pixel per tick, turns at walls and ledges. */
    private void crawlWorm(Foe f,float dt){f.animClock+=dt;
        int cx=(int)f.center(),feet=(int)f.y+f.height()-1,ahead=cx+f.direction*25,ground=cx+f.direction*32;
        boolean open=true;
        for(int row:new int[]{feet,feet-25,feet-12}){int[] cell=level.cell(Math.floorDiv(ahead,64),Math.floorDiv(row,64));if(cell==null||cell[0]!=0)open=false;}
        if(open&&ground(ground,8,feet))f.x+=f.direction*OriginalClock.speed(1)*dt;
        else f.direction=-f.direction;
    }
    /** EXE 0x4073f0 and state 7 of 0x406ec0: hangs at the top of its cell until the hero is near and level with it. */
    private void hangBat(Foe f,float heroCx,float heroFeet){
        if(!f.hung){f.hung=true;int feet=Math.floorDiv((int)f.y+f.height()-1,64)*64+f.height();f.y=feet-f.height()+1;}
        int feet=(int)f.y+f.height()-1,low=feet-64,high=feet+1,bottom=(int)heroFeet,top=bottom-game.heroHeight,mid=bottom-game.heroHeight/2;
        boolean level=(top>=low&&top<high)||(mid>=low&&mid<high)||(bottom>=low&&bottom<high);
        if(!level||Math.abs(f.center()-heroCx)>=256)return;
        if(game==GameKind.TREASURES)sounds.sound(Sound.BAT); // T0x41b6bc
        f.asleep=false;f.direction=randomBelow(2)==0?1:-1;f.y+=32;f.flapClock=OriginalClock.seconds(20);f.climbing=false;
    }
    /** EXE state 0 of 0x406ec0: 2 px up or down, swapping every 20 ticks, and 4 px sideways until a wall 64 px ahead. */
    private void flyBat(Foe f,float dt){f.animClock+=dt;
        f.flapClock-=dt;if(f.flapClock<=.0001f){f.flapClock=OriginalClock.seconds(20);f.climbing=!f.climbing;}
        f.y+=(f.climbing?-1:1)*OriginalClock.speed(2)*dt;
        int cx=(int)f.center(),feet=(int)f.y+f.height()-1,ahead=cx+f.direction*80;
        boolean open=true;
        for(int row:new int[]{feet,feet-54,feet-27}){int[] cell=level.cell(Math.floorDiv(ahead,64),Math.floorDiv(row,64));if(cell==null||cell[0]!=0)open=false;}
        if(open)f.x+=f.direction*OriginalClock.speed(4)*dt;else f.direction=-f.direction;
    }
    /** Shards of a dying type 4; hitFoe can run while the shot list is being walked. */
    private final java.util.ArrayList<Bolt> foeShards=new java.util.ArrayList<Bolt>();
    /** EXE state 0 and 9 of 0x40e810: one pixel per tick, then a 29 tick throw at a hero 64..319 px ahead on its level. */
    private void walkTroll(Foe f,float dt,float heroCx,float heroFeet){f.animClock+=dt;
        int cx=(int)f.center(),feet=(int)f.y+f.height()-1;
        if(f.attackTime>0){
            float before=f.attackTime,one=OriginalClock.seconds(1);f.attackTime=Math.max(0,f.attackTime-dt);
            if(before>one+.0001f&&f.attackTime<=one+.0001f){bolts.add(new Bolt(cx+f.direction*(f.width()/4),feet-52,f.direction*OriginalClock.speed(4),true,2));sounds.sound(Sound.THROW);}
            if(f.attackTime<=.0001f){f.attackTime=0;f.attackCooldown=OriginalClock.seconds(100+randomBelow(40)-20);}
            return;
        }
        int ahead=cx+f.direction*(1+f.width()*3/8),ground=cx+f.direction*32;
        boolean open=true;
        for(int row:new int[]{feet,feet-105,feet-52}){int[] cell=level.cell(Math.floorDiv(ahead,64),Math.floorDiv(row,64));if(cell==null||cell[0]!=0)open=false;}
        if(!open||!ground(ground,f.width()/8,feet)){f.direction=-f.direction;return;}
        f.x+=f.direction*OriginalClock.speed(1)*dt;
        float distance=(heroCx-f.center())*f.direction;
        int low=feet-64,high=feet+1,bottom=(int)heroFeet,top=bottom-game.heroHeight,mid=bottom-game.heroHeight/2;
        boolean sameLevel=(top>=low&&top<high)||(mid>=low&&mid<high)||(bottom>=low&&bottom<high);
        if(f.attackCooldown<=0&&sameLevel&&distance>=64&&distance<320)f.attackTime=OriginalClock.seconds(29);
    }
    /** EXE 0x40ee10: five type 2 shots from 32 px above the feet; speed/2 = 2 scales tables 0x49e600 and 0x49e5ec. */
    private void burstTroll(Foe f){
        int[] across={-2,-1,0,1,2},up={0,-1,-2,-1,0};
        for(int i=0;i<5;i++){Bolt b=new Bolt((int)f.center(),(int)f.y+f.height()-1-32,across[i]*OriginalClock.speed(2),true,2);b.verticalSpeed=up[i]*OriginalClock.speed(2);foeShards.add(b);}
    }
    /** EXE 0x40def0: 2 px walk, a 48 tick charge at 4 px towards a hero 64..255 px ahead, and a 75 tick pause at walls and ledges. */
    private void chargeBrute(Foe f,float dt,float heroCx,float heroFeet){f.animClock+=dt;
        if(f.pauseTime>0){f.pauseTime-=dt;if(f.pauseTime<=.0001f){f.pauseTime=0;f.direction=-f.direction;}return;}
        if(f.attackTime>0){
            f.attackTime-=dt;
            if(f.attackTime<=.0001f){f.attackTime=0;f.attackCooldown=OriginalClock.seconds(35);return;}
            particles.charge(f.center(),f.y+f.height()-1,f.direction,f.width());
            if(bruteCanStep(f,4))f.x+=f.direction*OriginalClock.speed(4)*dt;else{f.direction=-f.direction;f.attackTime=OriginalClock.seconds(.5f);}
            return;
        }
        if(!bruteCanStep(f,2)){f.pauseTime=OriginalClock.seconds(game.pauseTicks());return;}
        f.x+=f.direction*OriginalClock.speed(2)*dt;
        int feet=(int)f.y+f.height()-1,low=feet-64,high=feet+1,bottom=(int)heroFeet,top=bottom-game.heroHeight,mid=bottom-game.heroHeight/2;
        boolean sameLevel=(top>=low&&top<high)||(mid>=low&&mid<high)||(bottom>=low&&bottom<high);
        float distance=(heroCx-f.center())*f.direction;
        if(f.attackCooldown<=0&&sameLevel&&distance>=64&&distance<256)f.attackTime=OriginalClock.seconds(48);
    }
    private boolean bruteCanStep(Foe f,int step){
        int half=f.height()/2,cx=(int)f.center(),feet=(int)f.y+f.height()-1,ahead=cx+f.direction*(step+f.width()*3/8),ground=cx+f.direction*32;
        for(int row:new int[]{feet,feet-f.height(),feet-half}){int[] cell=level.cell(Math.floorDiv(ahead,64),Math.floorDiv(row,64));if(cell==null||cell[0]!=0)return false;}
        return ground(ground,f.width()/8,feet);
    }
    /** EXE 0x409cc0: one pixel per tick, then a 79 tick shot at a hero 64..255 px ahead on its level. */
    private void walkShooter(Foe f,float dt,float heroCx,float heroFeet){f.animClock+=dt;
        int cx=(int)f.center(),feet=(int)f.y+f.height()-1;
        if(f.attackTime>0){
            float before=f.attackTime,one=OriginalClock.seconds(1);f.attackTime=Math.max(0,f.attackTime-dt);
            if(before>one+.0001f&&f.attackTime<=one+.0001f){bolts.add(new Bolt(cx+f.direction*16,feet-8,f.direction*OriginalClock.speed(10),true,3));sounds.sound(Sound.CRAWLER_FIRE);}
            if(f.attackTime<=.0001f){f.attackTime=0;f.attackCooldown=OriginalClock.seconds(50+randomBelow(40)-20);}
            return;
        }
        int ahead=cx+f.direction*25,ground=cx+f.direction*32;
        boolean open=true;
        for(int row:new int[]{feet,feet-32,feet-16}){int[] cell=level.cell(Math.floorDiv(ahead,64),Math.floorDiv(row,64));if(cell==null||cell[0]!=0)open=false;}
        if(!open||!ground(ground,8,feet)){f.direction=-f.direction;return;}
        f.x+=f.direction*OriginalClock.speed(1)*dt;
        float distance=(heroCx-f.center())*f.direction;
        int low=feet-64,high=feet+1,bottom=(int)heroFeet,top=bottom-game.heroHeight,mid=bottom-game.heroHeight/2;
        boolean sameLevel=(top>=low&&top<high)||(mid>=low&&mid<high)||(bottom>=low&&bottom<high);
        if(f.attackCooldown<=0&&sameLevel&&distance>=64&&distance<256)f.attackTime=OriginalClock.seconds(game.attackTicks(6));
    }
    /** EXE 0x415ce0: row (feet+1)/64 at x±width/8; ground when either point is off the map, solid or bit 0x20. */
    private boolean ground(int x,int half,int feet){return footing(x+half,feet+1)||footing(x-half,feet+1);}
    /** Death timers of regular foes set on the killing hit: type 2 750, types 3..5 1125, type 6 600 ticks. */
    public static float respawnTime(int type){return OriginalClock.seconds(GameKind.ONE.respawnTicks(type,1));}
    private boolean footing(int x,int y){int[] cell=level.cell(Math.floorDiv(x,64),Math.floorDiv(y,64));return cell==null||cell[0]==1||(cell[5]&0x20)!=0;}
    /** EXE 0x405700: ground probe at both frame edges; returns true and snaps on solid ground. */
    private boolean boulderGrounded(Bolt b){
        int halfW=b.width()/2,halfH=b.height()/2,cx=(int)b.x,row=(int)Math.floor((b.y+halfH)/64);int[] a=level.cell(Math.floorDiv(cx+halfW,64),row),o=level.cell(Math.floorDiv(cx-halfW,64),row);
        if(a==null&&o==null)return true;
        if((a!=null&&(a[0]==1||(a[5]&0x20)!=0))||(o!=null&&(o[0]==1||(o[5]&0x20)!=0))){b.y=(int)Math.floor((b.y+halfH+1)/64)*64-halfH;return true;}
        return false;
    }
    /** EXE 0x404ae1: rolls on ground, drops straight off ledges, explodes at obstacles (0x405830). */
    private void rollBoulder(Bolt b){
        boolean ground=boulderGrounded(b);float v=OriginalClock.speed(5);particles.dust(b,b.speed==0,ground);
        if(b.speed!=0){
            if(ground){b.verticalSpeed=0;int[] next=level.cell(Math.floorDiv((int)(b.x+b.speed/OriginalClock.HZ*5),64),(int)Math.floor(b.y/64));if(next==null||next[0]!=0)b.life=0;}
            else{b.speed=0;b.verticalSpeed=v;}
        }else if(ground){b.verticalSpeed=0;b.speed=b.variant*v;}
    }
    /** EXE 0x405a70: five type 12 shards around the boulder. */
    private void shatter(Bolt b){
        sounds.sound(Sound.BOULDER_BLOW);
        for(int i=0;i<5;i++){int r=randomBelow(16)-8;Bolt s=new Bolt(b.x+r,b.y+r,(randomBelow(10)-5)*OriginalClock.speed(3),false,12);s.verticalSpeed=-(2+randomBelow(4))*OriginalClock.speed(3);bolts.add(s);}
    }
    public static final class Bolt {
        /** Place before the last step, for drawing only. */
        public float shownX=Float.NaN,shownY;
        public float x,y,life=1.5f;
        public float verticalSpeed,age;
        public int damage,variant,generation,angle,radius,budget,frame;
        /** EXE flag +0x46 bit 2 set on one shot, independent of the type table. */
        public boolean pierce;
        /** The game whose picture sizes apply; set when the shot joins a world. */
        GameKind game=GameKind.ONE;
        public int width(){int[] own=game.shotSize(kind);return own!=null?own[0]:kind==23?new int[]{23,35,29}[((int)(age*OriginalClock.HZ)/4)%3]:kind==22?32:kind==19?27:kind==20?99:kind==18?34:kind==17||kind==21?31:kind==4?100:kind==16?27:kind==13?31:kind==11?57:kind==12?27:kind==6?((((int)(age*OriginalClock.HZ)/4)&1)==0?63:64):kind==5?(speed>0&&((int)(age*OriginalClock.HZ)/4)%3==2?57:58):kind==8||kind==7?62:kind==14?15:kind==9?MISSILE_W[variant]:kind==26?120:kind==3?30:kind==27?38:65;}
        public int height(){int[] own=game.shotSize(kind);return own!=null?own[1]:kind==23?122:kind==22?29:kind==19?25:kind==20?65:kind==18?62*(budget>128?256-budget:budget)/128:kind==24?34:kind==17||kind==21?31:kind==4?90:kind==16?25:kind==13?31:kind==11?59:kind==12?25:kind==6?(speed<0&&(((int)(age*OriginalClock.HZ)/4)&1)==1?16:17):kind==5?56:kind==8||kind==7?30:kind==14?36:kind==9?MISSILE_H[variant]:kind==26?106:kind==3?12:kind==27?((((int)(age*OriginalClock.HZ)/16)&1)==0?31:33):34;}
        public float speed;
        public final boolean hostile;
        public final int kind;
        Bolt(float x,float y,float speed){this(x,y,speed,false);}
        Bolt(float x,float y,float speed,boolean hostile){this(x,y,speed,hostile,0);}
        public Bolt(float x,float y,float speed,boolean hostile,int kind){this.x=x;this.y=y;this.speed=speed;this.hostile=hostile;this.kind=kind;if(kind>=1&&kind<BOLT_TABLE.length){damage=BOLT_TABLE[kind][0];life=(lifeTicks(kind)-.25f)/OriginalClock.HZ;}else{damage=hostile?4:10;if(!hostile)life=256f/OriginalClock.speed(8);}}
    }
    public final ArrayList<Foe> foes=new ArrayList<Foe>();
    public final ArrayList<Bolt> bolts=new ArrayList<Bolt>();
    public int health=20,kills;
    /** Earned on this map; unlike kills, respawning never subtracts it. */
    public int defeatScore;
    /** Hero field +0x3c: non-zero while the spell 9 shield is up. */
    public boolean shield;
    private float shieldClock;
    /** Modulo-four simulation ticks for original contact shield parity/sound cadence. */
    public float contactClock;
    public final int[] energy={25,0,0,0};
    public final int[] abilityLevels={1,0,0,0};
    public int selectedSpell;
    public void collectPowerOrb(int type){int channel=ItemRules.powerOrbChannel(type);if(channel>=0)abilityLevels[channel]=(abilityLevels[channel]+1)&255;}
    /** Spell id is channel+tier*4; costs from 0x49e400. */
    public static final int SPELL_COUNT=12;
    public static boolean spellImplemented(int id){return id>=0&&id<12;}
    private static final int[] SPELL_COST={1,2,2,1,5,3,5,5,7,3,7,7};
    /** Unlock rule from 0x417768: channel level must reach tier+1. */
    public boolean spellUnlocked(int id){return spellImplemented(id)&&abilityLevels[id%4]>=id/4+1;}
    /** 0x417a10: any choice ends the shield. */
    public boolean selectSpell(int id){if(!spellUnlocked(id))return false;selectedSpell=id;shield=false;return true;}
    public void cycleSpell(){for(int step=1;step<=SPELL_COUNT;step++){int next=(selectedSpell+step)%SPELL_COUNT;if(spellUnlocked(next)){selectSpell(next);return;}}}

    public float energyClock;
    public void regenerateEnergy(float dt,boolean wizard){
        if(health<=0)return;
        energyClock+=dt*OriginalClock.HZ;
        while(energyClock+.0001f>=128){energyClock=Math.max(0,energyClock-128);int channel=wizard?0:1;if(energy[channel]<25)energy[channel]++;}
    }
    public void resetChapterEnergy(int levelNumber,boolean wizard){
        if(game.chapterStart(levelNumber)){Arrays.fill(energy,0);Arrays.fill(abilityLevels,0);selectedSpell=wizard?0:1;energy[selectedSpell]=25;abilityLevels[selectedSpell]=1;}
    }
    public void replenishEnergy(int itemType){for(int i=0;i<4;i++)energy[i]=Math.min(100,energy[i]+ItemRules.energyGain(itemType,i));}
    /** EXE actor +0x38: seconds until the pending type 4 blow appears. */
    public float meleeWindup;
    private int pendingAttack=1,pendingDirection=1;
    private float pendingSkyX,pendingSkyY;
    /** Attacks begun so far; the hero picture follows it. Not saved. */
    public int attacks;
    public float immunity,cooldown,swing,webbed;
    /** Half of 0x40a300 or 0x40c110. */
    private int heroHalfWidth=35;
    /** EXE 0x4b0444: screen shake ticks; spell 11 (0x40b940 case 0xb) sets 30, 0x415510 counts down per tick. */
    public float shakeTime;
    Sound.Sink sounds=Sound.SILENT;
    /** Visual only; never read by the rules. */
    public final Particles particles=new Particles();
    /** 0x417210: the actor box touches the screen; bosses and foes outside it return silently. */
    private boolean visible(Foe f){float w=f.bodyWidth()/2,h=f.bodyHeight()/2,x=f.center()-viewportX,y=f.y+f.height()-1-viewportY;return x>=-w&&x<viewportWidth+w&&y>=-h&&y<viewportHeight+h;}
    /** EXE 0x420d70: camera offset per axis while shaking, (rand()%6-3)*2 via 0x406210(3). */
    public static int shakeOffset(){return (randomBelow(6)-3)*2;}
    /** EXE4b0d74: item20, remaining global ticks; dead actors still update. */
    public float foeFreezeTicks;
    public float viewportX,viewportY,viewportWidth=960,viewportHeight=540;
    private final OriginalLevel level;
    private LiftWorld lifts;
    public void setLifts(LiftWorld world){lifts=world;}
    /** EXE417e50 sums signed HP of boss types8..12, ignoring ordinary enemies. */
    public int bossHealth(){int total=0;for(Foe f:foes)if(f.type>=8&&f.type<=12)total+=f.hp;return total;}
    public final int levelNumber;
    public final GameKind game;
    public CombatWorld(OriginalLevel level){this(level,1);}
    public CombatWorld(OriginalLevel level,int levelNumber){
        this.levelNumber=levelNumber;
        game=level.game;
        this.level=level;
        for(OriginalLevel.Enemy e:level.enemies)if(e.type>=2&&e.type<=6||e.type==8||e.type==9||e.type==10||e.type==11||e.type==12){Foe f=new Foe(e.type,e.x,e.y,game);f.x-=f.width()/2;f.y-=f.height()-1; /* P-08: map y is the EXE feet +0x14 (always y%64==63 for walkers), so feet=f.y+height-1 equals it and 0x415ce0 probes row (feet+1)/64 */f.spawnX=f.x;f.spawnY=f.y;f.direction=e.flags==6?-1:1;foes.add(f);}
        Foe last=null;for(Foe f:foes)if(f.type==10)last=f;
        if(last!=null){Foe owner=minotaurClocks();owner.attackCooldown=last.attackCooldown;owner.teleportCooldown=last.teleportCooldown;mirrorMinotaurClocks();}
        last=null;for(Foe f:foes)if(f.type==11)last=f;
        if(last!=null){Foe owner=fireClocks();owner.attackCooldown=last.attackCooldown;owner.teleportCooldown=last.teleportCooldown;mirrorFireClocks();}
        last=null;for(Foe f:foes)if(f.type==12)last=f;
        if(last!=null){Foe owner=lichClocks();owner.attackCooldown=last.attackCooldown;owner.teleportCooldown=last.teleportCooldown;mirrorLichClocks();}
    }
    /** EXE 0x4a624c / 0x49e3e0 are shared by all minotaurs. The first actor stores the
     * canonical pair in checkpoint v15; the other actor fields are compatibility mirrors. */
    private Foe minotaurClocks(){for(Foe f:foes)if(f.type==10)return f;return null;}
    private void mirrorMinotaurClocks(){Foe owner=minotaurClocks();if(owner!=null)for(Foe f:foes)if(f.type==10&&f!=owner){f.attackCooldown=owner.attackCooldown;f.teleportCooldown=owner.teleportCooldown;}}
    // EXE4a6244/49e3d8: independent global pair for all fire elementals, including a dead owner.
    private Foe fireClocks(){for(Foe f:foes)if(f.type==11)return f;return null;}
    private void mirrorFireClocks(){Foe owner=fireClocks();if(owner!=null)for(Foe f:foes)if(f.type==11&&f!=owner){f.attackCooldown=owner.attackCooldown;f.teleportCooldown=owner.teleportCooldown;}}
    // EXE4a6248/49e3dc: shared lich attack/special pair, independent of other boss types.
    private Foe lichClocks(){for(Foe f:foes)if(f.type==12)return f;return null;}
    private void mirrorLichClocks(){Foe owner=lichClocks();if(owner!=null)for(Foe f:foes)if(f.type==12&&f!=owner){f.attackCooldown=owner.attackCooldown;f.teleportCooldown=owner.teleportCooldown;}}
    /** EXE415460 ->4150b0 calls the type initializer before choosing the return direction. */
    private void initializeReturnedBoss(Foe f){
        if(f.type!=9&&f.type!=10&&f.type!=12)return;
        f.minotaurAnimation=2;f.animClock=0;
        if(f.type==10||f.type==12){Foe owner=f.type==10?minotaurClocks():lichClocks();owner.teleportCooldown=OriginalClock.seconds(100+random.nextInt(200));owner.attackCooldown=fireDelay();if(f.type==10)mirrorMinotaurClocks();else mirrorLichClocks();}
    }
    private void teleport(Foe f){
        if(f.type==10||f.type==12||game==GameKind.TREASURES)sounds.sound(Sound.TELEPORT); // 0x408820, 0x407e60; 0x407570 is silent, T0x41c4ed, T0x41ba8a and T0x41bfa0 are not
        particles.vanish(f.center(),f.y+f.height()-1);
        // Rejection sampling in 0x407c80 is uniform over these eligible cells.
        // Reservoir selection also terminates on custom maps with no valid floor.
        int count=0,targetX=0,targetY=0;
        for(int row=2;row<level.height-1;row++)for(int col=1;col<level.width-1;col++)
            if(level.cell(col,row)[0]==1&&level.cell(col,row-1)[0]==0&&random.nextInt(++count)==0){targetX=col;targetY=row;}
        if(count>0){f.x=targetX*64+32-f.width()/2f;f.y=(targetY-1)*64+63-f.height();f.vy=0;}
        f.teleportPending=false;f.teleportCooldown=OriginalClock.seconds(100+random.nextInt(1200));
        // State12 sets five, then calls the cast helper once before returning to patrol.
        f.attackCooldown=OriginalClock.seconds(4);
        if(f.type==10){Foe owner=minotaurClocks();owner.attackCooldown=f.attackCooldown;owner.teleportCooldown=f.teleportCooldown;mirrorMinotaurClocks();}
        if(f.type==11){Foe owner=fireClocks();owner.attackCooldown=f.attackCooldown;owner.teleportCooldown=f.teleportCooldown;mirrorFireClocks();}
        if(f.type==12){Foe owner=lichClocks();owner.attackCooldown=f.attackCooldown;owner.teleportCooldown=f.teleportCooldown;mirrorLichClocks();}
    }
    private void fireMissiles(Foe f){
        // Original indices 0,1,2 remain world directions when facing left.
        float[] horizontal={0,1,1.4f},vertical={-1.4f,-1,0};
        for(int ray=0;ray<3;ray++){
            Bolt shot=new Bolt(f.center(),f.y+f.height()-1-25,horizontal[ray]*OriginalClock.speed(4),true,9);
            shot.variant=ray;shot.damage=2;shot.verticalSpeed=vertical[ray]*OriginalClock.speed(4);bolts.add(shot);
        }
    }
    private void radialSkulls(Foe f){
        for(int ray=0;ray<8;ray++){
            double angle=Math.toRadians(12+45*ray);Bolt shot=new Bolt(f.center()+f.direction*f.width()/2f,f.y+f.height()-1-15,(float)Math.cos(angle)*OriginalClock.speed(4),true,27);
            shot.verticalSpeed=(float)Math.sin(angle)*OriginalClock.speed(4);bolts.add(shot);
        }
    }
    private void hitFoe(Foe f,int damage,int kind){
        if(f.hp<=0||damage<0)return;
        // Fire elemental hit handler 0x407a80 rejects four projectile types.
        if(f.type==11&&(kind==9||kind==22||kind==5||kind==20))return;
        if(f.type==11&&kind==24)damage*=2;
        f.hp-=damage;
        // Only the lich shortens its teleport delay when hit (0x40846f).
        if(f.type==12){Foe clocks=lichClocks();clocks.teleportCooldown=Math.min(clocks.teleportCooldown,OriginalClock.seconds(5));mirrorLichClocks();}
        if(f.hp<=0){particles.foeDeath(f.type,f.center(),f.y+f.height()-1);f.contactActive=false;if(f.type>=2&&f.type<=6){f.attackTime=0;f.pauseTime=0;}if(f.type==8){f.respawnTime=OriginalClock.seconds(11250000);f.flapClock=0;f.attackTime=0;}kills++;defeatScore=Math.min(100000000,defeatScore+VitalStats.reward(f.type));if(f.type>=2&&f.type<=6)f.respawnTime=OriginalClock.seconds(game.respawnTicks(f.type,levelNumber));if(f.type==9||f.type==10||f.type==12){f.flapClock=0;f.respawnTime=OriginalClock.seconds(game.respawnTicks(f.type,levelNumber));f.attackTime=0;f.teleportPending=false;}if(f.type==4)burstTroll(f);}
    }
    public boolean attack(float x,float y,int direction,boolean wizard){
        if(game==GameKind.TREASURES)return attackTreasures(x+16,y+49,direction,wizard);
        if(wizard)return cast(x+16,y+49,direction);
        int attackId=selectedSpell>=0&&selectedSpell<=11?selectedSpell:1,warriorCost=attackId==1?0:WARRIOR_TABLE[attackId][0];
        if(cooldown>0||health<=0||webbed>0||meleeWindup>0||energy[attackId%4]<warriorCost)return false;
        energy[attackId%4]-=warriorCost;attacks++;cooldown=OriginalClock.seconds(10);
        Sound start=Sound.windUp(attackId);if(start!=null)sounds.sound(start);
        {
            swing=.16f;
            pendingAttack=attackId;pendingDirection=direction;
            if(attackId==8){if(!shield){shield=true;immunity=0;}else bolts.add(new Bolt(x+16,y+24,direction*OriginalClock.speed(BOLT_TABLE[1][2]),false,1));}
            else if(attackId==5)releaseBlow(x+16,y+49);else{if(attackId==10)aimFromSky(x,y);meleeWindup=OriginalClock.seconds(WARRIOR_ATTACK[attackId][2]);}
        }
        return true;
    }
    /** Steps an attack holds the hero in place: T0x41db90 clears flag 2 after 15, T0x41eb20 after 25. */
    public static int poseTicks(boolean wizard){return wizard?16:26;}
    /** Heights of T0x41d630 above the feet by spell; spells 0 and 3 add a random part, 8 and 11 fall from above. */
    private static final int[] CAST_HEIGHT={-30,-25,-25,-20,-45,-25,-25,-35,0,-25,-35,0},CAST_KIND={1,5,8,6,10,9,7,11,14,9,13,16};
    /** T0x41d630 and T0x41e7b0: the same spells and blows as in the first game from the hand of a hero 40 px wide. */
    private boolean attackTreasures(float cx,float feet,int direction,boolean wizard){
        int id=selectedSpell>=0&&selectedSpell<12?selectedSpell:wizard?0:1;
        if(cooldown>0||health<=0||webbed>0)return false;
        if(!wizard){
            int price=id==1?0:WARRIOR_TABLE[id][0];if(meleeWindup>0||energy[id%4]<price)return false;
            energy[id%4]-=price;attacks++;swing=.16f;pendingAttack=id;pendingDirection=direction;
            cooldown=OriginalClock.seconds(poseTicks(false)+WARRIOR_TABLE[id][1]+1);
            if(Sound.windUp(id)!=null)sounds.sound(Sound.windUp(id));
            if(id==8){if(!shield){shield=true;immunity=0;}else bolts.add(new Bolt(cx,feet-25,direction*OriginalClock.speed(BOLT_TABLE[1][2]),false,1));}
            else if(id==5)releaseBlow(cx,feet);
            else{if(id==10)aimFromSky(cx-16,feet-49);meleeWindup=OriginalClock.seconds(WARRIOR_ATTACK[id][2]==19?24:WARRIOR_ATTACK[id][2]);} // 0x18 replaces 0x13
            return true;
        }
        return cast(cx,feet,direction);
    }
    /** EXE 0x40b940 and T0x41d630. */
    private boolean cast(float cx,float feet,int direction){
        int id=selectedSpell>=0&&selectedSpell<12?selectedSpell:0;
        if(cooldown>0||health<=0||webbed>0||!spellUnlocked(id)||energy[id%4]<SPELL_COST[id])return false;
        energy[id%4]-=SPELL_COST[id];attacks++;cooldown=OriginalClock.seconds(castTicks(id));
        Sound start=id==9&&!shield?null:Sound.spell(id);if(start!=null)sounds.sound(start);
        int kind=CAST_KIND[id];float hand=cx+direction*(game.heroWidth(true)/2),height=feet+CAST_HEIGHT[id]+(id==0?randomBelow(10):id==3?-randomBelow(20):0);
        if(id==8){for(int i=0;i<7;i++){Bolt b=new Bolt(viewportX+10+random.nextInt(Math.max(1,(int)viewportWidth-20)),viewportY,0,false,14);b.damage=15;b.verticalSpeed=OriginalClock.speed(7+random.nextInt(4));bolts.add(b);}}
        else if(id==11){castRockfall(feet);shakeTime=OriginalClock.seconds(30);}
        else if(id==10)for(int i=0;i<5;i++){Bolt b=new Bolt(cx,height,0,false,13);b.angle=i*360/5;b.budget=BOLT_TABLE[13][1];bolts.add(b);}
        else if(id==5){spellFiveFlip=!spellFiveFlip;for(int ray:spellFiveFlip?new int[]{0,3,5}:new int[]{1,4,7})ray(cx,height,ray);}
        else if(id==9){if(!shield){shield=true;immunity=0;}else ray(cx,height,direction>0?2:6);}
        else{Bolt b=new Bolt(hand,height,direction*OriginalClock.speed(BOLT_TABLE[kind][2]),false,kind);if(kind==7)b.generation=7;if(kind==11||kind==10)b.variant=direction;bolts.add(b);}
        return true;
    }
    private void ray(float x,float y,int ray){Bolt b=new Bolt(x,y,DIR_X[ray]*OriginalClock.speed(4),false,9);b.variant=ray;b.verticalSpeed=DIR_Y[ray]*OriginalClock.speed(4);bolts.add(b);}
    /** Bind user-owned animation data without changing the fixed coordinate anchor or checkpoint layout. */
    public void setSpiderAnimations(AnmAnimations animations){for(Foe f:foes)if(f.type==8)f.spiderAnimations=animations;}
    public void setFireAnimations(AnmAnimations animations){for(Foe f:foes)if(f.type==11)f.fireAnimations=animations;}
    public void setLichAnimations(AnmAnimations animations){for(Foe f:foes)if(f.type==12)f.lichAnimations=animations;}
    public void setWormAnimations(AnmAnimations animations){for(Foe f:foes)if(f.type==9)f.wormAnimations=animations;}
    public void setMinotaurAnimations(AnmAnimations animations){for(Foe f:foes)if(f.type==10)f.minotaurAnimations=animations;}
    /** EXE 0x415980/0x415ae0: side points at feet, head and half-height, followed by cabin obstruction0x416060. */
    private boolean bossWall(Foe f,int step){int cx=(int)f.center()+f.direction*(step+f.contactWidth()*3/8),feet=(int)f.y+f.height()-1,h=f.bodyHeight();for(int y:new int[]{feet,feet-h,feet-h/2}){int[] cell=level.cell(Math.floorDiv(cx,64),Math.floorDiv(y,64));if(cell==null||cell[0]!=0)return true;}if(lifts!=null)for(LiftWorld.Lift lift:lifts.lifts)if(lift.blocksSide(f.center(),feet,f.direction,f.contactWidth(),f.contactHeight()))return true;return false;}
    /** EXE 0x415ce0: paired floor probes using the current ANM frame width. */
    private boolean bossFooting(Foe f){return bossFooting(f,0,f.bodyWidth());}
    private boolean bossFooting(Foe f,int offset,int width){
        // EXE415d09 uses width mode0;415d98..415dc8 accepts either supporting probe.
        int cx=(int)f.center()+offset,y=(int)f.y+f.height(),spread=(f.type==10||f.type==11||f.type==12?f.contactWidth():width)/8;
        return footing(cx-spread,y)||footing(cx+spread,y);
    }
    private boolean projectileHits(Foe f,Bolt b){
        // EXE 0x4168cd..0x41693a: width(arg0), height(arg0), feet anchor and full shot half-extents.
        int w=f.contactWidth()/2,h=f.contactHeight()/2;
        return Math.abs(f.center()-(int)b.x)<w+b.width()/2&&Math.abs(f.y+f.height()-1-h-(int)b.y)<h+b.height()/2;
    }
    public void update(float dt,float heroX,float heroY){update(dt,heroX,heroY,true);}
    public void update(float dt,float heroX,float heroY,boolean wizard){beginHeroStep(dt,heroX+16,heroY+49,wizard);updateWorld(dt,heroX+16,heroY+49);} // F-03: top-left adapter; the world takes hero centre x and feet y
    /** EXE40a3e3 /40c201: contact is part of the hero update, before movement and foe updates. */
    public void beginHeroStep(float dt,float heroCx,float heroFeet,boolean wizard){
        heroHalfWidth=game.heroWidth(wizard)/2;
        if(health<=0)return;
        foeFreezeTicks=Math.max(0,foeFreezeTicks-dt*OriginalClock.HZ);
        contactClock=(contactClock+dt*OriginalClock.HZ)%4;
        for(Foe f:foes)if(f.hp>0&&f.hiddenTime<=0&&f.contactActive&&immunity<=0){
            int w=f.contactWidth(),h=f.contactHeight();
            if(Math.abs(f.center()-heroCx)<w/2+game.heroWidth(wizard)/4&&Math.abs(f.y+f.height()-1-h/2-heroFeet+game.heroHeight/2)<h/2+game.heroHeight/4){
                if(shield){if((int)(contactClock+.00001f)%4==0)sounds.sound(wizard?Sound.FIREBALL:Sound.WATER_ARROW);int damage=f.type>=8&&f.type<=12?((int)(contactClock+.00001f)&1):5;hitFoe(f,damage,wizard?5:1);}
                else{health=Math.max(0,health-5);immunity=OriginalClock.seconds(170);break;}
            }
        }
        // EXE40a3e8..40a401: immunity is decremented after the contact test.
        immunity=Math.max(0,immunity-dt);shakeTime=Math.max(0,shakeTime-dt);
        // EXE 0x40a4a0: every 12th tick the shield drains one point of channel 1, and ends at zero.
        if(shield){shieldClock+=dt;while(shield&&shieldClock>=12f/OriginalClock.HZ){shieldClock-=12f/OriginalClock.HZ;if(--energy[1]<=0){energy[1]=0;shield=false;}}}
    }
    /** Called once after hero movement; beginHeroStep must already have run for this step. */
    public void updateWorld(float dt,float heroCx,float heroFeet){
        if(health<=0)return;
        for(Bolt b:bolts)b.game=game;
        webbed=Math.max(0,webbed-dt);cooldown=Math.max(0,cooldown-dt);swing=Math.max(0,swing-dt);
        for(Foe f:foes){f.returnedThisStep=false;if(f.hp<=0)f.contactActive=false;}
        // Worm +0x32 is an absolute deadline, including death, hidden and cast phases.
        for(Foe f:foes)if(f.type==9)f.attackCooldown-=dt;
        // EXE 0x40dbc0: the blow appears when the wind-up reaches zero, at the hero's position then.
        if(meleeWindup>0){meleeWindup-=dt;if(meleeWindup<=.0001f){meleeWindup=0;releaseBlow(heroCx,heroFeet);}}
        Foe minoClocks=minotaurClocks();
        mirrorMinotaurClocks();
        Foe fireClocks=fireClocks();mirrorFireClocks();
        Foe lichClocks=lichClocks();mirrorLichClocks();
        // EXE415840 visits each actor once in slot order, including its death/return branch.
        for(Foe f:foes){
            if(foeFreezeTicks>0&&f.hp>0)continue;
            if(f.type==11)particles.aura(f.center(),f.y+f.height()-1);
            if((f.type==10||f.type==8||f.type==9||f.type==11||f.type==12)&&f.hp<=0)f.advanceBossAnimation(dt,f.type==9?(f.direction>0?7:8):7);
            if((f.type==2||f.type==3||f.type==4||f.type==5||f.type==6||f.type==8||f.type==9||f.type==10||f.type==12)&&f.hp<=0&&f.respawnTime>0){if(f.type==8||f.type==9||f.type==10||f.type==12){double elapsed=f.flapClock+(double)dt,quantum=Math.ulp(f.respawnTime);float spent=(float)(Math.floor(elapsed/quantum)*quantum);f.respawnTime=Math.max(0,f.respawnTime-spent);f.flapClock=(float)(elapsed-spent);}else f.respawnTime-=dt;if(f.respawnTime<=.0001f){f.respawnTime=0;f.returnedThisStep=true;f.contactActive=false;if(f.type!=4&&f.type!=5&&f.type!=8){f.x=f.spawnX;f.y=f.spawnY;}f.hp=f.maxHealth();initializeReturnedBoss(f);f.direction=randomBelow(2)==0?1:-1;f.hiddenTime=OriginalClock.seconds(game.hiddenTicks(f.type));f.asleep=f.type==3;f.hung=false;if(f.type==8){f.flapClock=0;f.returnedThisStep=true;}if(f.type==10||f.type==12)f.vy=0;if(f.type==9||f.type==10||f.type==12){f.flapClock=0;f.returnedThisStep=true;}kills--;if((f.type==4||f.type==5||f.type==8)&&visible(f))sounds.sound(Sound.BORN);if(game==GameKind.TREASURES&&(f.type==2||f.type==6)&&visible(f))sounds.sound(Sound.WORM_BORN);/* T0x41fecc, T0x41cea7 */}}
            if(f.hp<=0)continue;
            f.contactActive=f.hiddenTime<=0;
            if(f.type==8&&f.hiddenTime>0){if(!f.returnedThisStep)f.hiddenTime=Math.max(0,f.hiddenTime-dt);continue;}
            if(f.type==12&&f.hiddenTime>0){if(!f.returnedThisStep)f.hiddenTime=Math.max(0,f.hiddenTime-dt);continue;}
            if((f.type==9||f.type==10)&&f.hiddenTime>0){if(!f.returnedThisStep)f.hiddenTime=Math.max(0,f.hiddenTime-dt);continue;}
            if(f.type==2){if(f.hiddenTime>0){if(!f.returnedThisStep)f.hiddenTime=Math.max(0,f.hiddenTime-dt);continue;}crawlWorm(f,dt);}
            if(f.type==3){if(f.hiddenTime>0){if(!f.returnedThisStep)f.hiddenTime=Math.max(0,f.hiddenTime-dt);continue;}if(f.asleep){hangBat(f,heroCx,heroFeet);continue;}flyBat(f,dt);}
            if(f.type==4){if(f.hiddenTime>0){if(!f.returnedThisStep)f.hiddenTime=Math.max(0,f.hiddenTime-dt);continue;}walkTroll(f,dt,heroCx,heroFeet);}
            if(f.type==5){if(f.hiddenTime>0){if(!f.returnedThisStep)f.hiddenTime=Math.max(0,f.hiddenTime-dt);continue;}chargeBrute(f,dt,heroCx,heroFeet);}
            if(f.type==6){if(f.hiddenTime>0){if(!f.returnedThisStep)f.hiddenTime=Math.max(0,f.hiddenTime-dt);continue;}walkShooter(f,dt,heroCx,heroFeet);}
            if((f.type==10||f.type==11||f.type==12)&&f.teleportPending){teleport(f);continue;}
            // EXE0x408924..0x408948: state0 special clock precedes Walk selection and floor probes.
            if(f.type==10&&f.attackTime<=0&&f.vy<=0){
                boolean expires=minoClocks.teleportCooldown>0&&minoClocks.teleportCooldown<=dt+.000001f;
                minoClocks.teleportCooldown=Math.max(0,minoClocks.teleportCooldown-dt);mirrorMinotaurClocks();
                if(expires){f.teleportPending=true;continue;}
            }
            // EXE40767d..4076a1: state0 clock runs before floor probes; zero is inactive.
            if(f.type==11&&f.attackTime<=0&&f.vy<=0){
                boolean expires=fireClocks.teleportCooldown>0&&fireClocks.teleportCooldown<=dt+.000001f;
                fireClocks.teleportCooldown=Math.max(0,fireClocks.teleportCooldown-dt);mirrorFireClocks();
                if(expires){f.teleportPending=true;continue;}
            }
            // EXE407f64..407f88: positive state0 special clock precedes floor probes.
            if(f.type==12&&f.attackTime<=0&&f.vy<=0){
                boolean expires=lichClocks.teleportCooldown>0&&lichClocks.teleportCooldown<=dt+.000001f;
                lichClocks.teleportCooldown=Math.max(0,lichClocks.teleportCooldown-dt);mirrorLichClocks();
                if(expires){f.teleportPending=true;continue;}
            }
            if(f.type==8)f.advanceBossAnimation(dt,f.wantedSpiderAnimation());
            if(f.type==9)f.advanceBossAnimation(dt,f.wantedWormAnimation());
            if(f.type==10){if(f.attackTime>0)f.direction=heroCx>f.center()?1:-1;f.advanceBossAnimation(dt,f.wantedMinotaurAnimation());}
            if(f.type==11){if(f.attackTime>0)f.direction=heroCx>f.center()?1:-1;f.advanceBossAnimation(dt,f.wantedMinotaurAnimation());}
            if(f.type==12){if(f.attackTime>0)f.direction=heroCx>f.center()?1:-1;f.advanceLichAnimation(dt);}
            f.turnCooldown=Math.max(0,f.turnCooldown-dt);
            int height=f.height();int front=(int)Math.floor((f.x+(f.direction>0?f.width()+2:-2))/64),feet=(int)Math.floor((f.y+height+1)/64);
            boolean minoFalling=f.type==10&&f.vy>0;
            boolean fireFalling=f.type==11&&f.vy>0;
            boolean lichFalling=f.type==12&&f.vy>0;
            boolean grounded=(f.type==10||f.type==11||f.type==12)?bossFooting(f):level.solid((int)(f.center()/64),feet);
            boolean minoPatrol=f.type==10&&grounded&&!minoFalling&&f.attackTime<=0;
            boolean firePatrol=f.type==11&&grounded&&!fireFalling&&f.attackTime<=0;
            int firePatrolDirection=f.direction;
            boolean lichPatrol=f.type==12&&grounded&&!lichFalling&&f.attackTime<=0;
            int lichPatrolDirection=f.direction;
            int minoPatrolDirection=f.direction,minoProbeWidth=f.type==10?f.bodyWidth():0;
            float patrolStartX=f.x;
            boolean wall=(f.type==9||f.type==10||f.type==11||f.type==12)?bossWall(f,3):f.type==8?bossWall(f,game.spiderSpeed()):level.solid(front,(int)((f.y+height/2)/64));
            boolean ledge=f.type==8?!bossFooting(f,f.direction*32,f.bodyWidth()):f.type!=3&&grounded&&!level.solid(front,feet);
            // EXE409244..40927a /40930f..409345:4px only after side and paired +/-32 floor probes.
            if(f.type==8){f.vy=0;if(f.attackTime<=0){if(wall||ledge)f.direction=-f.direction;else f.x+=f.direction*OriginalClock.speed(game.spiderSpeed())*dt;}}
            // EXE40986b..409899 /409919..409947: no gravity; side and forward floor before3px step.
            if(f.type==9){f.vy=0;if(f.attackTime<=0){if(wall||!bossFooting(f,f.direction*32,f.bodyWidth()))f.direction=-f.direction;else f.x+=f.direction*OriginalClock.speed(3)*dt;}}
            if(minoPatrol){if(wall)f.direction=-f.direction;else f.x+=f.direction*OriginalClock.speed(3)*dt;}
            if(firePatrol){if(wall)f.direction=-f.direction;else f.x+=f.direction*OriginalClock.speed(3)*dt;}
            if(lichPatrol){if(wall)f.direction=-f.direction;else f.x+=f.direction*OriginalClock.speed(3)*dt;}
            if(f.type!=8&&f.type!=9&&f.type!=10&&f.type!=11&&f.type!=12&&f.type!=2&&f.type!=3&&f.type!=4&&f.type!=5&&f.type!=6&&(wall||ledge)&&(f.turnCooldown<=0||f.type==9)&&f.attackTime<=0){f.direction=-f.direction;f.turnCooldown=.15f;}
            else if(f.type!=8&&f.type!=9&&f.type!=10&&f.type!=11&&f.type!=12&&f.type!=2&&f.type!=3&&f.type!=4&&f.type!=5&&f.type!=6&&!wall&&!ledge&&f.attackTime<=0)f.x+=f.direction*(f.type==8?OriginalClock.speed(4):f.type==9||f.type==10||f.type==11||f.type==12?OriginalClock.speed(3):55)*dt;
            if(f.type==10&&f.attackTime<=0){
                // EXE state3: enter without moving, then four pixels down per tick; no lateral drift.
                if(minoFalling){f.y+=OriginalClock.speed(4)*dt;if(bossFooting(f)){int row=Math.floorDiv((int)(f.y+height),64);f.y=row*64-height;f.vy=0;}}
                else f.vy=grounded?0:OriginalClock.speed(4);
            }
            // EXE407733/4077c2 enter state3 without moving;40795a..407984 falls4px then snaps.
            if(f.type==11&&f.attackTime<=0){
                if(fireFalling){f.y+=OriginalClock.speed(4)*dt;if(bossFooting(f)){int row=Math.floorDiv((int)(f.y+height),64);f.y=row*64-height;f.vy=0;}}
                else f.vy=grounded?0:OriginalClock.speed(4);
            }
            // EXE40801d/4080a9 enter state3;4082f6..408320 falls4px then checks landing.
            if(f.type==12&&f.attackTime<=0){
                if(lichFalling){f.y+=OriginalClock.speed(4)*dt;if(bossFooting(f)){int row=Math.floorDiv((int)(f.y+height),64);f.y=row*64-height;f.vy=0;}}
                else f.vy=grounded?0:OriginalClock.speed(4);
            }
            if(f.type!=8&&f.type!=9&&f.type!=10&&f.type!=11&&f.type!=12&&f.type!=3&&f.type!=2&&f.type!=4&&f.type!=5&&f.type!=6){
                f.vy+=1000*dt;float ny=f.y+f.vy*dt;
                int row=(int)((ny+height)/64);
                if(f.vy>=0&&(level.solid((int)((f.x+3)/64),row)||level.solid((int)((f.x+f.width()-3)/64),row))){ny=row*64-height;f.vy=0;}
                f.y=ny;
            }
            // EXE 0x40898b..0x40899d / 0x408a1a..0x408a2c: helper only follows a grounded step.
            boolean minoStepped=f.type==10&&grounded&&f.x!=patrolStartX&&f.attackTime<=0;
            boolean minoAttackReady=minoStepped&&minoClocks.attackCooldown>0&&minoClocks.attackCooldown<=dt+.000001f;
            // EXE4076f6/407785 call407c00 only after a successful grounded patrol step.
            boolean fireStepped=f.type==11&&grounded&&!fireFalling&&f.vy==0&&f.x!=patrolStartX&&f.attackTime<=0;
            boolean fireAttackReady=fireStepped&&fireClocks.attackCooldown>0&&fireClocks.attackCooldown<=dt+.000001f;
            boolean lichStepped=f.type==12&&grounded&&f.vy==0&&f.x!=patrolStartX&&f.attackTime<=0;
            boolean lichAttackReady=lichStepped&&lichClocks.attackCooldown>0&&lichClocks.attackCooldown<=dt+.000001f;
            if(f.type!=9&&f.type!=10&&f.type!=11&&f.type!=12)f.attackCooldown-=dt;
            if(lichStepped){lichClocks.attackCooldown=Math.max(0,lichClocks.attackCooldown-dt);mirrorLichClocks();}
            if(fireStepped){fireClocks.attackCooldown=Math.max(0,fireClocks.attackCooldown-dt);mirrorFireClocks();}
            else if(minoStepped){minoClocks.attackCooldown=Math.max(0,minoClocks.attackCooldown-dt);mirrorMinotaurClocks();}
            if(f.type==8){
                if(f.attackTime>0){float before=f.attackTime;f.attackTime=Math.max(0,f.attackTime-dt);if(before>OriginalClock.seconds(1)&&f.attackTime<=OriginalClock.seconds(1)){bolts.add(new Bolt(f.center()+f.direction*(f.bodyWidth()/2),f.y+height-1-15,f.direction*OriginalClock.speed(10),true,26));sounds.sound(Sound.CRAWLER_FIRE);}if(f.attackTime==0)f.attackCooldown=OriginalClock.seconds(10);}
                else{float distance=(heroCx-f.center())*f.direction;int spiderFeet=(int)f.y+height-1,heroBottom=(int)heroFeet;boolean sameLevel=(heroBottom>=spiderFeet-64&&heroBottom<=spiderFeet)||(heroBottom-game.heroHeight/2>=spiderFeet-64&&heroBottom-game.heroHeight/2<=spiderFeet)||(heroBottom-game.heroHeight>=spiderFeet-64&&heroBottom-game.heroHeight<=spiderFeet);if(f.x!=patrolStartX&&webbed<=0&&f.attackCooldown<-.000001f&&distance>=32&&distance<384&&sameLevel)f.attackTime=OriginalClock.seconds(29);}
            }
            if(f.type==9){
                if(f.attackTime>0){float before=f.attackTime;f.attackTime=Math.max(0,f.attackTime-dt);float shotAt=OriginalClock.seconds(game==GameKind.ONE?60:1);if(before>shotAt&&f.attackTime<=shotAt){if(game==GameKind.ONE)bolts.add(new Bolt(f.center()+f.direction*(f.bodyWidth()/2),f.y+height-1-15,f.direction*OriginalClock.speed(10),true,25));else{Bolt boulder=new Bolt(f.center()+f.direction*(f.width()/2),f.y+height-1-15,f.direction*OriginalClock.speed(5),true,11);boulder.variant=f.direction;bolts.add(boulder);} /* T0x41cd62 */sounds.sound(Sound.CRAWLER_FIRE);}if(f.attackTime==0)f.attackCooldown=OriginalClock.seconds(50+randomBelow(40)-20);}
                else{float distance=(heroCx-f.center())*f.direction;int bossFeet=(int)f.y+height-1,heroBottom=(int)heroFeet;boolean level9=(heroBottom>=bossFeet-64&&heroBottom<=bossFeet)||(heroBottom-game.heroHeight/2>=bossFeet-64&&heroBottom-game.heroHeight/2<=bossFeet)||(heroBottom-game.heroHeight>=bossFeet-64&&heroBottom-game.heroHeight<=bossFeet);if(f.x!=patrolStartX&&f.attackCooldown<-.000001f&&distance>=128&&distance<384&&level9)f.attackTime=OriginalClock.seconds(game.attackTicks(9));}
            }
            if(f.type==10){
                // EXE 0x408a85..0x408aae: face the current hero on every state-9 tick.
                if(f.attackTime>0){f.direction=heroCx>f.center()?1:-1;float before=f.attackTime;f.attackTime=Math.max(0,f.attackTime-dt);
                    if(before>OriginalClock.seconds(60)&&f.attackTime<=OriginalClock.seconds(60))sounds.sound(Sound.CRAWLER_FIRE);
                    if(before>OriginalClock.seconds(60)&&f.attackTime<=OriginalClock.seconds(60))for(int ray=0;ray<8;ray++){
                        double angle=Math.toRadians(12+45*ray);Bolt shot=new Bolt(f.center()+f.direction*(f.bodyWidth()/2),f.y+height-1-15,(float)Math.cos(angle)*OriginalClock.speed(4),true,27);shot.verticalSpeed=(float)Math.sin(angle)*OriginalClock.speed(4);bolts.add(shot);
                    }
                    // 0x408af3 updates local +0x32, not the global attack timer.
                }else if(minoAttackReady){f.attackTime=OriginalClock.seconds(79);minoClocks.attackCooldown=fireDelay();mirrorMinotaurClocks();}
            }
            // EXE 0x4089ae..0x4089d8 / 0x408a3d..0x408a67: after the step (or wall turn),
            // missing ground 32px ahead only turns with random(999)<10, towards the branch's opposite side.
            if(minoPatrol&&!bossFooting(f,minoPatrolDirection*32,minoProbeWidth)&&randomBelow(999)<10)f.direction=-minoPatrolDirection;
            if(f.type==11){
                if(f.attackTime>0){
                    f.direction=heroCx>f.center()?1:-1;
                    float before=f.attackTime;f.attackTime=Math.max(0,f.attackTime-dt);
                    if(before>OriginalClock.seconds(60)&&f.attackTime<=OriginalClock.seconds(60)){fireMissiles(f);sounds.sound(game==GameKind.ONE?Sound.FIREBALL:Sound.CRAWLER_FIRE);}
                }else if(fireAttackReady){f.attackTime=OriginalClock.seconds(79);fireClocks.attackCooldown=fireDelay();mirrorFireClocks();}
            }
            // EXE407707..40772a /407796..4077b9: edge decision follows step/helper, no automatic turn.
            if(firePatrol&&!bossFooting(f,firePatrolDirection*32,106)&&randomBelow(999)<10)f.direction=-firePatrolDirection;
            if(f.type==12){
                if(f.attackTime>0){
                    f.direction=heroCx>f.center()?1:-1;
                    float before=f.attackTime;f.attackTime=Math.max(0,f.attackTime-dt);
                    if(before>OriginalClock.seconds(60)&&f.attackTime<=OriginalClock.seconds(60)){
                        int spell=random.nextInt(3);sounds.sound(Sound.CRAWLER_FIRE);
                        if(spell==0)radialSkulls(f);
                        else if(spell==1)fireMissiles(f);
                        else for(int ray=0;ray<4;ray++){
                            Bolt shot=new Bolt(viewportX+10+random.nextInt(Math.max(1,(int)viewportWidth-20)),viewportY,0,true,14);
                            shot.verticalSpeed=OriginalClock.speed(7+random.nextInt(4));bolts.add(shot);
                        }
                    }
                }else if(lichAttackReady){f.attackTime=OriginalClock.seconds(79);lichClocks.attackCooldown=fireDelay();mirrorLichClocks();}
            }
            // EXE407fee..408011 /40807c..40809f: edge decision follows patrol step/helper.
            if(lichPatrol&&!bossFooting(f,lichPatrolDirection*32,106)&&randomBelow(999)<10)f.direction=-lichPatrolDirection;
        }
        // EXE 0x403257 / 0x4054d0: runs before movement, friendly shots against hostile ones.
        for(Bolt a:bolts){
            if(a.hostile||a.life<=0)continue;
            for(Bolt b:bolts){
                if(!b.hostile||b.life<=0)continue;
                if(Math.abs((int)a.x-b.x)<a.width()/2+b.width()/2&&Math.abs((int)a.y-b.y)<a.height()/2+b.height()/2){
                    int enemy=b.damage;b.damage-=a.damage;if(!piercing(a.kind))a.damage-=enemy;
                    if(b.damage<0){b.life=0;particles.burst(b.x,b.y,Particles.BURST,0);}
                    if(a.damage<0){a.life=0;break;}
                }
            }
        }
        java.util.ArrayList<Bolt> born=new java.util.ArrayList<Bolt>();
        for(Bolt b:bolts){
            b.game=game;b.life-=dt;b.age+=dt;if(b.kind==26&&b.damage!=0)b.verticalSpeed+=.5f*OriginalClock.HZ*OriginalClock.HZ*dt;float previous=b.x;b.x+=b.speed*dt;b.y+=b.verticalSpeed*dt;
            if(b.kind==13)orbit(b,heroCx,heroFeet);
            else if(b.kind==11)rollBoulder(b);
            else if(b.kind==16){int[] here=level.cell((int)(b.x/64),(int)(b.y/64));if(here!=null&&(here[5]&0x400)!=0)b.life=0;else rollBoulder(b);}
            else if(b.kind==12){particles.dust(b,false,false);if(((int)(b.age*OriginalClock.HZ+.5f)&1)==0)b.verticalSpeed+=OriginalClock.HZ;}
            else if(b.kind==21)homeBlow(b);
            else if(b.kind==20){if(((int)(b.age*OriginalClock.HZ+.5f))/5<3)b.x=previous;}
            else if(b.kind==17)sprayStars(b,born);
            else if(b.kind==18)growFinger(b,born);
            else if(b.kind==19)orbitRock(b,heroCx,heroFeet);
            else if(b.kind==22)spreadFlame(b,born);
            else if(b.kind==23)chainLightning(b,born);
            // EXE 0x403210 and T0x4032c0 have no wall test for the other types: such shots fly through rock.
            else if(b.kind==9)homeMissile(b,heroCx,heroFeet);
            else if(b.kind==10){if(ticks(b)%24==0)b.speed-=b.variant*OriginalClock.speed(1);} // case 9, T0x404468: slows down and comes back
            else if(b.kind==24){b.verticalSpeed+=.1f*OriginalClock.HZ*OriginalClock.HZ*dt;fanWave(b,born);}
            // EXE 0x404dd9: when the budget reaches 28 a type 7 shot copies itself one frame ahead.
            if(b.kind==7&&b.generation>0&&b.life>0&&b.life<=7.85f/OriginalClock.HZ){int gap=b.speed>0?b.width()-8:4-b.width();Bolt copy=new Bolt(b.x+gap,b.y,b.speed,b.hostile,7);copy.damage=b.damage;copy.age=b.age;copy.generation=b.generation-1;b.generation=0;born.add(copy);}
        }
        bolts.addAll(born);bolts.addAll(foeShards);foeShards.clear();for(Bolt b:bolts)b.game=game;
        for(int i=bolts.size()-1;i>=0;i--){
            Bolt b=bolts.get(i);
            // EXE 0x405197..0x40533c: a protected or webbed hero is skipped and the shot flies on.
            if(b.hostile&&b.life>0&&health>0&&immunity<=0&&webbed<=0&&Math.abs((int)heroCx-b.x)<heroHalfWidth+b.width()/2&&Math.abs((int)heroFeet-game.heroHeight/2-b.y)<game.heroHeight/2+b.height()/2){
                if(shield)energy[1]=Math.max(1,energy[1]-b.damage);
                else if(b.kind==26){webbed=OriginalClock.seconds(100);b.damage=0;b.speed=b.verticalSpeed=0;b.x=(int)heroCx;b.y=(int)heroFeet-40;} // 0x40b490: the web stays on the hero
                else{health=Math.max(0,health-b.damage);immunity=OriginalClock.seconds(170);}
                if(!piercing(b.kind)){b.life=0;particles.burst(b.x,b.y,Particles.BURST,Particles.DEFAULT);}
            }
            if(!b.hostile&&b.life>0)for(Foe f:foes)if(f.hp>0&&projectileHits(f,b)){
                particles.hit(b.x,b.y);
                hitFoe(f,b.damage,b.kind);if(!piercing(b.kind)&&!b.pierce)b.life=0;break;
            }
            if(b.life>0)particles.trail(b);
            if(b.life<=0){bolts.remove(i);particles.shotEnd(b);if(b.kind==11)shatter(b);}
        }
    }
    public void heal(){health=Math.min(20,health+1);}
}
