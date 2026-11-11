import org.braveopendwarves.data.*;
public final class BossTest {
    static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
    public static void main(String[] args)throws Exception{
        CombatWorld w=new CombatWorld(CombatTest.map());CombatWorld.Foe boss=new CombatWorld.Foe(9,240,216);boss.direction=-1;boss.attackCooldown=0;w.foes.add(boss);w.immunity=100;
        w.update(.01f,50,206);check(boss.attackTime>1,"boss starts windup in range");float position=boss.x;
        for(int i=0;i<40;i++)w.update(.01f,50,206);check(boss.x==position,"boss holds position while attacking");
        check(!w.bolts.isEmpty()&&w.bolts.get(0).hostile,"boss fires during attack");
        check(w.bolts.get(0).kind==25&&Math.abs(w.bolts.get(0).speed)==750&&w.bolts.get(0).life<52f/75,"boss projectile type speed and range budget");
        boss.hp=1;w.cooldown=0;float meleeX=boss.x-50,meleeY=boss.y;w.selectedSpell=1;check(w.attack(meleeX,meleeY,1,false),"boss melee accepted");for(int n=0;n<10;n++)w.update(1f/75,meleeX,meleeY);check(boss.hp<=0&&w.kills==1,"boss can be defeated by melee");
        CombatWorld tracking=new CombatWorld(CombatTest.map());CombatWorld.Foe mino=new CombatWorld.Foe(10,240,138);tracking.foes.add(mino);tracking.immunity=100;mino.attackTime=OriginalClock.seconds(79);mino.direction=1;
        mino.attackCooldown=2.5f;
        tracking.update(1f/75,50,206);check(mino.attackCooldown==2.5f,"minotaur attack timer freezes during state9");check(mino.direction==-1,"minotaur tracks hero crossing behind during windup");
        tracking.update(1f/75,400,206);check(mino.direction==1,"minotaur can face back during the same cast");
        tracking.update(1f/75,mino.center()-16,206);check(mino.direction==-1,"minotaur faces left at equal hero center as original setle");
        tracking.bolts.clear();mino.attackTime=OriginalClock.seconds(61);tracking.update(1f/75,400,206);
        check(tracking.bolts.size()==8&&tracking.bolts.get(0).x>mino.center(),"minotaur volley originates on newly faced side");
        ExitDoor door=new ExitDoor(CombatTest.map());door.unlock();check(door.progress==0,"boss unlock begins door animation");
        try(GogArchive archive=new GogArchive(new java.io.File("Gnomes.dat"))){OriginalLevel level=new OriginalLevel(archive.read("Data/Levels/Level0010.dat"));w=new CombatWorld(level);check(w.foes.size()==1&&w.foes.get(0).type==9,"original map 10 includes boss");}
        w=new CombatWorld(CombatTest.map());boss=new CombatWorld.Foe(10,240,138);boss.attackCooldown=.001f;w.foes.add(boss);w.immunity=100;
        w.update(.001f,450,206);check(boss.attackTime>1&&boss.direction==1,"mino starts independent radial attack");
        for(int i=0;i<26;i++)w.update(.01f,450,206);
        check(w.bolts.size()==8,"mino fires eight rays");boolean above=false,below=false;
        for(CombatWorld.Bolt shot:w.bolts){check(shot.kind==27&&Math.abs(Math.hypot(shot.speed,shot.verticalSpeed)-300)<.01,"radial velocity magnitude");above|=shot.verticalSpeed<0;below|=shot.verticalSpeed>0;}
        check(above&&below,"rays spread vertically");
        w=new CombatWorld(CombatTest.map());boss=new CombatWorld.Foe(8,200,134);boss.attackCooldown=0;w.foes.add(boss);w.immunity=100;
        w.update(.001f,450,206);check(boss.attackTime>0&&boss.attackTime<.4f,"spider short windup");for(int i=0;i<29;i++)w.update(1f/75,450,206);check(!w.bolts.isEmpty()&&w.bolts.get(0).kind==26,"spider fires web");
        w=new CombatWorld(CombatTest.map());CombatWorld.Bolt web=new CombatWorld.Bolt(116,231,0,true,26);w.bolts.add(web);w.update(.01f,100,206);check(w.health==20&&w.webbed>1.3f,"web binds without health damage");check(!w.attack(100,206,1,true),"bound hero cannot attack");w.update(1.4f,100,206);check(w.webbed==0,"web bind expires");
        try(GogArchive archive=new GogArchive(new java.io.File("Gnomes.dat"))){OriginalLevel level=new OriginalLevel(archive.read("Data/Levels/Level0020.dat"));w=new CombatWorld(level);boolean found=false;for(CombatWorld.Foe foe:w.foes)found|=foe.type==10;check(found,"original map 20 includes mino");}
        try(GogArchive archive=new GogArchive(new java.io.File("Gnomes.dat"))){OriginalLevel level=new OriginalLevel(archive.read("Data/Levels/Level0040.dat"));w=new CombatWorld(level);check(w.foes.size()==1&&w.foes.get(0).type==11,"original map 40 includes fire elemental");boss=w.foes.get(0);check(boss.hp==750&&boss.width()==80&&boss.height()==80,"fire elemental health and frame bounds");AnmAnimations anm=new AnmAnimations(archive.read("Data/Creatures/fire_elemental.anm"),640,240);check(anm.sample("WalkRight",5)!=null&&anm.sample("FallLeft",5)!=null&&anm.sample("Dead",0)!=null,"fire elemental sequences resolve");}
        w=new CombatWorld(CombatTest.map());boss=new CombatWorld.Foe(11,240,176);boss.attackCooldown=0;w.foes.add(boss);w.immunity=100;
        w.update(.001f,30,206);check(boss.attackTime>1,"fire elemental starts cast");position=boss.x;
        for(int i=0;i<18;i++)w.update(1f/75,30,206);check(w.bolts.isEmpty(),"fire elemental waits nineteen ticks before firing");
        for(int i=0;i<2;i++)w.update(1f/75,30,206);check(w.bolts.size()==3&&boss.x==position&&boss.direction==-1,"fire elemental casts three shots while facing hero and holding position");
        for(int i=0;i<3;i++){CombatWorld.Bolt shot=w.bolts.get(i);check(shot.kind==9&&shot.variant==i&&shot.damage==2,"fire elemental original shot type variant and half damage");check(Math.abs(shot.speed-new float[]{0,300,420}[i])<.01&&Math.abs(shot.verticalSpeed-new float[]{-420,-300,0}[i])<.01,"fire elemental fixed world direction vectors");}
        w.bolts.clear();boss.attackTime=.001f;w.update(.002f,30,206);check(boss.attackTime==0&&boss.attackCooldown>=100f/75&&boss.attackCooldown<500f/75,"fire elemental randomized cast delay");
        OriginalLevel destination=CombatTest.map();for(int col=0;col<destination.width;col++)destination.cell(col,4)[0]=0;destination.cell(5,3)[0]=1;
        w=new CombatWorld(destination);boss=new CombatWorld.Foe(11,50,100);boss.teleportPending=true;w.foes.add(boss);w.immunity=100;
        w.update(.001f,20,20);check(boss.center()==5*64+32&&boss.y+boss.height()==2*64+63,"teleport uses original center and feet coordinates");check(boss.teleportCooldown>=100f/75&&boss.teleportCooldown<1300f/75&&Math.abs(boss.attackCooldown-4f/75)<.0001f,"teleport resets original delays");
        w=new CombatWorld(CombatTest.map());boss=new CombatWorld.Foe(11,240,176);boss.teleportCooldown=.001f;boss.attackTime=.5f;w.foes.add(boss);w.immunity=100;w.update(.002f,20,20);check(!boss.teleportPending&&boss.teleportCooldown==.001f,"teleport countdown waits during cast");
        boss.attackTime=0;w.update(.002f,20,20);check(boss.teleportPending,"expired patrol countdown enters pending teleport");position=boss.x;w.update(.001f,20,20);check(!boss.teleportPending&&boss.x==position,"map without eligible interior floor terminates teleport safely");
        try(GogArchive archive=new GogArchive(new java.io.File("Gnomes.dat"))){OriginalLevel level=new OriginalLevel(archive.read("Data/Levels/Level0050.dat"));w=new CombatWorld(level);check(w.foes.size()==9&&w.foes.get(0).type==12,"map 50 includes lich and eight bats");boss=w.foes.get(0);check(boss.hp==800&&boss.width()==92&&boss.height()==105,"lich health and geometry");AnmAnimations anm=new AnmAnimations(archive.read("Data/Creatures/lich.anm"),552,210);check(anm.sample("CastRight",0)!=null&&anm.sample("CastLeft",0)!=null,"lich cast animations resolve");}
        java.lang.reflect.Field rng=CombatWorld.class.getDeclaredField("random");rng.setAccessible(true);java.util.Random random=(java.util.Random)rng.get(null);
        int[] seeds={0,2,3},counts={8,3,4},kinds={27,9,14},damage={3,2,15};
        for(int spell=0;spell<3;spell++){
            w=new CombatWorld(CombatTest.map());w.viewportX=100;w.viewportY=20;w.viewportWidth=200;w.immunity=100;boss=new CombatWorld.Foe(12,240,151);boss.attackTime=60f/75+.001f;w.foes.add(boss);random.setSeed(seeds[spell]);
            w.update(.002f,20,206);check(w.bolts.size()==counts[spell]&&boss.direction==-1,"lich spell count and facing");
            for(CombatWorld.Bolt shot:w.bolts){check(shot.kind==kinds[spell]&&shot.damage==damage[spell],"lich original spell type and damage");if(spell==2)check(shot.speed==0&&shot.verticalSpeed>=525&&shot.verticalSpeed<=750&&shot.x>=110&&shot.x<290&&Math.abs(shot.y-20-shot.verticalSpeed*.002f)<.001f,"icicle viewport placement and fall speed");}
        }
        w=new CombatWorld(destination);boss=new CombatWorld.Foe(12,50,100);boss.teleportPending=true;w.foes.add(boss);w.immunity=100;w.update(.001f,20,20);check(boss.center()==352&&boss.y+105==191,"lich shares original teleport floor placement");
        for(int kind:new int[]{9,22,5,20,24,1}){
            w=new CombatWorld(CombatTest.map());boss=new CombatWorld.Foe(11,240,176);boss.teleportCooldown=10;w.foes.add(boss);w.immunity=100;CombatWorld.Bolt shot=new CombatWorld.Bolt(280,216,0,false,kind);w.bolts.add(shot);w.update(0,0,0);
            int expected=kind==24||kind==1?740:750;check(boss.hp==expected&&boss.teleportCooldown==10,"fire elemental projectile immunity and vulnerability without hit teleport");
        }
        w=new CombatWorld(CombatTest.map());boss=new CombatWorld.Foe(12,240,151);boss.teleportCooldown=10;w.foes.add(boss);w.immunity=100;w.bolts.add(new CombatWorld.Bolt(286,200,0,false,1));w.update(0,0,0);check(boss.hp==790&&Math.abs(boss.teleportCooldown-5f/75)<.0001f,"lich damage primes five-tick teleport");
        boss.teleportCooldown=2f/75;w.bolts.add(new CombatWorld.Bolt(286,200,0,false,1));w.update(0,0,0);check(Math.abs(boss.teleportCooldown-2f/75)<.0001f,"further hits do not postpone an earlier teleport");
        for(int mapNumber:new int[]{1,10}){
            w=new CombatWorld(CombatTest.map(),mapNumber);boss=new CombatWorld.Foe(9,240,216);w.foes.add(boss);w.immunity=100;boss.hp=1;w.bolts.add(new CombatWorld.Bolt(320,236,0,false,1));w.update(0,0,0);
            check(boss.hp<=0&&boss.respawnTime==OriginalClock.seconds(mapNumber==10?750000:750),"worm death delay depends on actual map number");
            boss.x=100;boss.y=100;boss.respawnTime=1f/75;w.update(1f/75,0,0);check(boss.hp==500&&boss.x==boss.spawnX&&boss.y==boss.spawnY&&boss.hiddenTime>0&&w.kills==0,"worm returns to spawn with full health and hidden phase");
            float restingX=boss.x;w.update(.1f,boss.x,boss.y);check(boss.x==restingX&&w.health==20,"returning worm does not move or deal contact during state6");
        }
        try(GogArchive archive=new GogArchive(new java.io.File("Gnomes.dat"))){
            OriginalLevel map=new OriginalLevel(archive.read("Data/Levels/Level0010.dat"));w=new CombatWorld(map,10);boss=w.foes.get(0);boss.hp=0;boss.respawnTime=OriginalClock.seconds(750000);w.kills=1;
            RunState saved=new RunState();saved.levelName="Data/Levels/Level0010.dat";saved.digest=RunState.digest(archive.read(saved.levelName));saved.x=map.spawnX*64;saved.y=map.spawnY*64;saved.health=20;saved.facing=1;saved.taken=new boolean[map.items.length];saved.captureFoes(w);saved.captureLifts(new LiftWorld(map));
            saved.validate(saved.levelName,saved.digest,map,w);java.io.File file=java.io.File.createTempFile("worm-state", ".bod",new java.io.File("build"));try{saved.write(file);RunState read=RunState.read(file);read.validate(saved.levelName,saved.digest,map,w);read.restoreFoes(w);check(w.foes.get(0).respawnTime==10000,"boss long death delay survives checkpoint");read.foeAi[0][0]=10001;boolean rejected=false;try{read.validate(saved.levelName,saved.digest,map,w);}catch(java.io.IOException expected){rejected=true;}check(rejected,"boss death delay bounds validated");}finally{file.delete();}
        }
        w=new CombatWorld(destination);boss=new CombatWorld.Foe(10,50,100);boss.teleportPending=true;w.foes.add(boss);w.immunity=100;w.update(.001f,20,20);check(boss.center()==352&&boss.y+118==191,"minotaur special state relocates to original floor coordinates");check(!boss.teleportPending&&Math.abs(boss.attackCooldown-4f/75)<.0001f&&boss.teleportCooldown>=100f/75&&boss.teleportCooldown<1300f/75,"minotaur teleport schedules original fast next cast");
        w=new CombatWorld(CombatTest.map());boss=new CombatWorld.Foe(10,240,138);w.foes.add(boss);w.immunity=100;check(boss.attackCooldown>=100f/75&&boss.attackCooldown<500f/75&&boss.teleportCooldown>=100f/75&&boss.teleportCooldown<300f/75,"minotaur original initial timer ranges");boss.attackTime=.001f;boss.teleportCooldown=2;boss.attackCooldown=2.5f;w.update(.002f,20,20);check(boss.attackTime==0&&boss.attackCooldown==2.5f,"minotaur cast end preserves previously scheduled global cooldown");
        boss.attackTime=.5f;boss.teleportCooldown=.001f;w.update(.002f,20,20);check(!boss.teleportPending&&boss.teleportCooldown==.001f,"minotaur teleport waits until casting finishes");boss.attackTime=0;w.update(.002f,20,20);check(boss.teleportPending,"minotaur patrol enters special state when countdown expires");
        w=new CombatWorld(CombatTest.map());boss=new CombatWorld.Foe(10,240,138);w.foes.add(boss);w.immunity=100;boss.attackCooldown=1f/75;w.update(1f/75,400,206);check(boss.attackTime>1&&boss.attackCooldown>=100f/75&&boss.attackCooldown<500f/75,"minotaur schedules next global delay at attack entry");
        float scheduled=boss.attackCooldown;boss.attackTime=1f/75;w.update(1f/75,400,206);check(boss.attackTime==0&&boss.attackCooldown==scheduled,"minotaur cast completion does not reroll global delay");
        w=new CombatWorld(CombatTest.map());boss=new CombatWorld.Foe(10,240,138);w.foes.add(boss);w.immunity=100;boss.attackCooldown=0;boss.teleportCooldown=10;w.update(1f/75,400,206);check(boss.attackTime==0,"zero minotaur timer stays inactive as original helper guard");
        OriginalLevel wallMap=CombatTest.map();wallMap.cell(5,3)[0]=1;
        w=new CombatWorld(wallMap);boss=new CombatWorld.Foe(10,240,138);w.foes.add(boss);w.immunity=100;boss.attackCooldown=1f/75;boss.teleportCooldown=10;position=boss.x;w.update(1f/75,400,206);check(boss.x==position&&boss.attackCooldown==1f/75&&boss.attackTime==0,"blocked minotaur patrol does not step attack timer");
        w=new CombatWorld(CombatTest.map());boss=new CombatWorld.Foe(10,240,0);w.foes.add(boss);w.immunity=100;boss.attackCooldown=1f/75;boss.teleportCooldown=10;w.update(1f/75,400,206);check(boss.attackCooldown==1f/75&&boss.attackTime==0,"airborne minotaur does not step or start attack");
        w=new CombatWorld(CombatTest.map());boss=new CombatWorld.Foe(10,240,138);w.foes.add(boss);w.immunity=100;boss.attackCooldown=2f/75;boss.teleportCooldown=10;w.update(1f/75,400,206);check(Math.abs(boss.attackCooldown-1f/75)<.0001f&&boss.attackTime==0,"successful grounded minotaur step decrements attack timer");w.update(1f/75,400,206);check(boss.attackTime>1,"minotaur starts attack when successful patrol step expires timer");
        w=new CombatWorld(CombatTest.map());boss=new CombatWorld.Foe(10,240,0);w.foes.add(boss);w.immunity=100;boss.attackCooldown=2;boss.teleportCooldown=10;position=boss.x;
        w.update(1f/75,400,206);check(boss.y==0&&boss.vy==300&&boss.x==position,"minotaur enters falling state without moving on entry tick");
        for(int tick=1;tick<=5;tick++){w.update(1f/75,400,206);check(Math.abs(boss.y-4*tick)<.001&&boss.x==position&&boss.vy==300,"minotaur falls four pixels per tick without acceleration or horizontal drift");}
        boss.y=134;w.update(1f/75,400,206);check(boss.y==138&&boss.vy==0,"minotaur landing snaps feet to tile edge and leaves fall state");
        boss.hp=0;boss.vy=300;boss.respawnTime=1f/75;w.kills=1;w.update(1f/75,400,206);check(boss.vy==0&&boss.hiddenTime>0,"minotaur respawn clears previous falling state");boss.hiddenTime=0;
        boss.y=0;boss.vy=0;boss.attackTime=.5f;w.update(1f/75,400,206);check(boss.y==0,"minotaur attack state does not apply gravity");
        try(GogArchive archive=new GogArchive(new java.io.File("Gnomes.dat"))){
            PcxImage image=PcxImage.decode(archive.read("Data/Creatures/boss_mino.pcx"),true);AnmAnimations minoAnm=new AnmAnimations(archive.read("Data/Creatures/boss_mino.anm"),image.width,image.height);
            OriginalLevel frameMap=CombatTest.map();frameMap.cell(5,1)[0]=1;w=new CombatWorld(frameMap);boss=new CombatWorld.Foe(10,240,138);w.foes.add(boss);w.setMinotaurAnimations(minoAnm);w.immunity=100;boss.teleportCooldown=10;boss.attackCooldown=2;
            check(boss.bodyWidth()==106&&boss.bodyHeight()==129,"minotaur probes use first original walk frame dimensions");position=boss.x;w.update(1f/75,400,206);check(boss.x==position,"tall minotaur frame detects head obstacle missed by fixed bounds");
            boss.direction=1;boss.turnCooldown=0;boss.animClock=9f/75;check(boss.bodyWidth()==90&&boss.bodyHeight()==117,"minotaur probe dimensions advance with ANM walk clock");w.update(1f/75,400,206);check(boss.x>position,"shorter next frame clears the same overhead obstacle");
            boss.animClock=18f/75;RunState frameSave=new RunState();frameSave.captureFoes(w);boss.animClock=0;frameSave.restoreFoes(w);check(boss.minotaurFrame().name.equals("right_go3"),"checkpoint restores minotaur frame clock used by probes and rendering");
            boss.attackTime=61f/75;boss.direction=1;float shotOrigin=boss.center()+57;w.bolts.clear();w.update(1f/75,400,206);check(w.bolts.size()==8&&Math.abs(w.bolts.get(0).x-shotOrigin-(float)Math.cos(Math.toRadians(12))*4)<.01,"minotaur volley offset uses half current kick frame width114");
        }
        for(int edgeSeed:new int[]{0,14}){
            OriginalLevel edgeMap=CombatTest.map();edgeMap.cell(5,4)[0]=0;w=new CombatWorld(edgeMap);boss=new CombatWorld.Foe(10,240,138);w.foes.add(boss);w.immunity=100;boss.attackCooldown=2;boss.teleportCooldown=10;CombatWorld.seed(edgeSeed);w.update(1f/75,400,206);
            check(boss.x==243&&boss.direction==(edgeSeed==14?-1:1),"minotaur takes step before probabilistic ledge turn (random999 threshold10)");
            if(edgeSeed==0){for(int tick=0;tick<12;tick++){CombatWorld.seed(0);w.update(1f/75,400,206);}check(boss.vy==300&&boss.y>138,"minotaur may walk off edge and enter constant fall instead of automatic turn");}
        }
        OriginalLevel cornerMap=CombatTest.map();cornerMap.cell(5,3)[0]=1;cornerMap.cell(3,3)[0]=1;w=new CombatWorld(cornerMap);boss=new CombatWorld.Foe(10,240,138);w.foes.add(boss);w.immunity=100;boss.attackCooldown=2;boss.teleportCooldown=10;w.update(1f/75,400,206);check(boss.direction==-1&&boss.turnCooldown==0,"minotaur turns at wall without prototype cooldown");w.update(1f/75,400,206);check(boss.direction==1&&boss.x==240,"opposite wall can turn minotaur on immediately following tick");
        for(int mapNumber:new int[]{1,20}){
            w=new CombatWorld(CombatTest.map(),mapNumber);boss=new CombatWorld.Foe(10,200,138);w.foes.add(boss);w.immunity=100;boss.hp=1;boss.attackTime=.5f;w.bolts.add(new CombatWorld.Bolt(245,197,0,false,1));w.update(0,0,0);check(boss.hp<=0&&boss.attackTime==0&&boss.respawnTime==OriginalClock.seconds(mapNumber==20?750000:750),"minotaur death delay uses map-specific original duration");
            boss.x=100;boss.y=90;boss.respawnTime=1f/75;w.update(1f/75,0,0);check(boss.hp==1000&&boss.x==boss.spawnX&&boss.y==boss.spawnY&&boss.hiddenTime>0&&w.kills==0,"minotaur returns to original position with full health");float resting=boss.x;w.update(.1f,boss.x,boss.y);check(boss.x==resting&&w.health==20,"minotaur return phase blocks movement and contact");
        }
        try(GogArchive archive=new GogArchive(new java.io.File("Gnomes.dat"))){OriginalLevel map=new OriginalLevel(archive.read("Data/Levels/Level0020.dat"));w=new CombatWorld(map,20);RunState state=new RunState();state.levelName="Data/Levels/Level0020.dat";state.digest=RunState.digest(archive.read(state.levelName));state.x=map.spawnX*64;state.y=map.spawnY*64;state.health=20;state.facing=1;state.taken=new boolean[map.items.length];for(CombatWorld.Foe foe:w.foes)if(foe.type==10){foe.hp=0;foe.respawnTime=10000;}state.captureFoes(w);state.captureLifts(new LiftWorld(map));state.validate(state.levelName,state.digest,map,w);}
        System.out.println("Boss tests passed");
    }
}
