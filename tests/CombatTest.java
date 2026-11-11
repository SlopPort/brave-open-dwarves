import org.braveopendwarves.data.*;
public final class CombatTest {
    static void put(byte[] b,int p,int n){for(int i=0;i<4;i++)b[p+i]=(byte)(n>>(i*8));}
    static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    static OriginalLevel map() throws Exception {
        byte[] b=new byte[2048+8*5*24];put(b,0,8);put(b,4,5);put(b,332,1);put(b,336,2);put(b,360,1);
        for(int x=0;x<8;x++)put(b,2048+(4*8+x)*24,1);
        return new OriginalLevel(b);
    }
    static void defeatRewards()throws Exception{
        int[] types={2,3,4,5,6,8,9,10,11,12},points={75,50,150,200,100,10000,10000,20000,20000,100000};
        for(int i=0;i<types.length;i++){
            int type=types[i];check(VitalStats.reward(type)==points[i],"original defeat reward table");CombatWorld w=new CombatWorld(map());CombatWorld.Foe f=new CombatWorld.Foe(type,240,138);w.foes.add(f);f.hp=1;f.asleep=false;w.shield=true;w.energy[1]=25;w.contactClock=1;w.update(0,f.center()-16,f.y+f.height()-1-f.contactHeight()/2-12,false);check(w.defeatScore==points[i]&&f.hp<=0,"shield kill awards original points once");w.update(0,0,0);check(w.defeatScore==points[i],"dead foe cannot award points twice");
            if(f.respawnTime>0){f.respawnTime=1f/75;w.immunity=100;w.update(1f/75,0,0);check(f.hp>0&&w.defeatScore==points[i]&&w.kills==0,"respawn keeps earned points while clearing current kill count");f.hp=1;w.shield=false;w.bolts.add(new CombatWorld.Bolt(f.center(),f.y+f.height()/2,0,false,1));w.update(0,0,0);check(w.defeatScore==2*points[i],"defeating returned foe awards points again through projectile handler");}
        }
    }
    public static void main(String[] args)throws Exception{
        defeatRewards();
        CombatWorld w=new CombatWorld(map());CombatWorld.Foe f=new CombatWorld.Foe(4,140,151);w.foes.add(f);f.hp=8;
        w.selectedSpell=1;check(w.attack(100,206,1,false),"melee accepted");for(int n=0;n<9;n++)w.update(1f/75,100,206);check(f.hp==8&&w.bolts.isEmpty(),"melee waits for ten tick wind-up");w.update(1f/75,100,206);check(f.hp<=0&&w.kills==1&&w.bolts.isEmpty(),"melee kill consumes the blow");
        w.cooldown=1;w.selectedSpell=1;check(!w.attack(100,206,1,false),"cooldown enforced");
        w=new CombatWorld(map());f=new CombatWorld.Foe(4,140,151);w.foes.add(f);
        w.selectedSpell=1;w.attack(100,206,-1,false);for(int n=0;n<10;n++)w.update(1f/75,100,206);check(f.hp==15,"type 4 blow is centred on the hero and also hits behind");
        w=new CombatWorld(map());f=new CombatWorld.Foe(4,220,151);w.foes.add(f);
        for(int i=0;i<240;i++){w.attack(100,206,1,true);w.update(1f/120,100,206);}
        check(f.hp<=0&&w.kills==1,"projectiles hit and kill once");
        w=new CombatWorld(map());f=new CombatWorld.Foe(4,100,151);w.foes.add(f);
        w.update(.01f,100,206);check(w.health==15,"contact damage");check(Math.abs(w.immunity-(170f/75-.01f))<.001f,"contact immunity decrements after original contact test");
        for(int i=0;i<50;i++)w.update(.01f,f.x,f.y);check(w.health==15,"immunity window");
        CombatWorld contactExpiry=new CombatWorld(map());contactExpiry.foes.add(new CombatWorld.Foe(4,100,151));contactExpiry.immunity=1f/75;contactExpiry.update(1f/75,100,206);check(contactExpiry.health==20&&contactExpiry.immunity==0,"contact tests immunity before decrementing final protected tick");contactExpiry.update(1f/75,100,206);check(contactExpiry.health==15,"contact becomes active on following hero step");
        w.health=1;w.immunity=0;w.update(.01f,f.x,f.y);check(w.health==0,"death");
        check(!w.attack(100,206,1,true),"dead hero cannot attack");
        w=new CombatWorld(map());f=new CombatWorld.Foe(4,400,151);w.foes.add(f);
        for(int i=0;i<600;i++)w.update(1f/120,0,0);check(f.x>=0&&f.x<480,"patrol stays within wall boundaries");
        w.health=19;w.heal();w.heal();check(w.health==20,"health cap");
        OriginalLevel blocked=map();blocked.cell(2,3)[0]=1;
        w=new CombatWorld(blocked);f=new CombatWorld.Foe(4,180,151);w.foes.add(f);
        f.x=140;w.selectedSpell=1;w.attack(100,206,1,false);for(int n=0;n<10;n++)w.update(1f/75,100,206);check(f.hp==15,"type 4 blow has no wall test");
        w=new CombatWorld(blocked);w.attack(100,206,1,true);check(w.bolts.isEmpty(),"muzzle cannot spawn inside wall");
        w=new CombatWorld(blocked);w.attack(50,206,1,true);w.update(.5f,50,206);check(w.bolts.isEmpty(),"projectile cannot tunnel through wall");
        int[][] exeSize={{2,64,25},{3,44,54},{4,92,105},{5,96,90},{6,64,32}};for(int[] e:exeSize){CombatWorld.Foe sized=new CombatWorld.Foe(e[0],0,0);check(sized.width()==e[1]&&sized.height()==e[2],"EXE size of type "+e[0]);}
        w=new CombatWorld(map());f=new CombatWorld.Foe(2,200,231);w.foes.add(f);w.immunity=100;w.update(1f/75,0,0);check(Math.abs(f.x-201)<.01f&&f.y==231,"worm crawls one pixel per tick without gravity");
        OriginalLevel gap=map();gap.cell(3,4)[0]=0;w=new CombatWorld(gap);f=new CombatWorld.Foe(2,118,231);w.foes.add(f);w.immunity=100;for(int n=0;n<4;n++)w.update(1f/75,0,0);check(f.direction==-1&&f.x<=120.1f,"worm turns before a missing floor cell");
        w=new CombatWorld(map());f=new CombatWorld.Foe(2,200,231);f.direction=1;f.hp=1;w.foes.add(f);w.bolts.add(new CombatWorld.Bolt(232,243,0,false,1));w.immunity=100;w.update(1f/75,0,0);check(f.hp<=0&&w.kills==1,"worm can be killed");for(int n=0;n<750;n++)w.update(1f/75,0,0);check(f.hp==5&&f.x==200&&w.kills==0&&f.hiddenTime>0,"worm returns after 750 ticks");float hiddenAt=f.x;for(int n=0;n<99;n++)w.update(1f/75,0,0);check(f.x==hiddenAt,"worm stays hidden for 100 ticks");
        w=new CombatWorld(map());f=new CombatWorld.Foe(4,200,151);w.foes.add(f);w.immunity=100;w.update(1f/75,0,0);check(Math.abs(f.x-201)<.01f&&f.y==151,"type 4 walks one pixel per tick without gravity");
        w=new CombatWorld(map());f=new CombatWorld.Foe(4,100,151);w.foes.add(f);w.immunity=100;float heroAt=f.center()+1+100-16;w.update(1f/75,heroAt,206);check(f.attackTime>0&&w.bolts.isEmpty(),"type 4 starts a throw at a hero ahead");float stood=f.x;for(int n=0;n<27;n++)w.update(1f/75,heroAt,206);check(w.bolts.isEmpty()&&f.x==stood,"type 4 stands through the wind-up");w.update(1f/75,heroAt,206);check(w.bolts.size()==1&&w.bolts.get(0).hostile&&w.bolts.get(0).kind==2&&Math.abs(w.bolts.get(0).y-203)<.01f,"type 4 throws on tick 28");w.update(1f/75,heroAt,206);check(f.attackTime==0&&f.attackCooldown>=79f/75&&f.attackCooldown<=119f/75+.01f,"type 4 rests 80..119 ticks");
        w=new CombatWorld(map());f=new CombatWorld.Foe(4,100,151);f.direction=1;w.foes.add(f);w.immunity=100;w.update(1f/75,f.center()+1+64-17,206);check(f.attackTime==0,"type 4 ignores a hero under 64 px");
        w=new CombatWorld(map());f=new CombatWorld.Foe(4,200,151);f.hp=1;w.foes.add(f);w.immunity=100;w.bolts.add(new CombatWorld.Bolt(f.center(),200,0,false,1));w.update(1f/75,0,0);w.update(1f/75,0,0);check(f.hp<=0&&w.kills==1&&w.bolts.size()==5,"type 4 bursts into five shots");float deadAt=f.x;for(int n=0;n<1125;n++)w.update(1f/75,0,0);check(f.hp==f.maxHealth()&&f.x==deadAt&&f.hiddenTime>0&&w.kills==0,"type 4 stands up where it fell");
        w=new CombatWorld(map());f=new CombatWorld.Foe(5,200,166);w.foes.add(f);w.immunity=100;w.update(1f/75,0,0);check(Math.abs(f.x-202)<.01f&&f.y==166,"type 5 walks two pixels per tick without gravity");
        w=new CombatWorld(map());f=new CombatWorld.Foe(5,100,166);w.foes.add(f);w.immunity=100;float prey5=f.center()+2+100-16;w.update(1f/75,prey5,206);check(f.attackTime>0,"type 5 charges a hero ahead");float from5=f.x;w.update(1f/75,prey5,206);check(Math.abs(f.x-from5-4)<.01f&&w.bolts.isEmpty(),"type 5 charges four pixels per tick and throws nothing");
        OriginalLevel wall5=map();wall5.cell(4,3)[0]=1;w=new CombatWorld(wall5);f=new CombatWorld.Foe(5,155,166);f.direction=1;w.foes.add(f);w.immunity=100;for(int n=0;n<30&&f.pauseTime==0;n++)w.update(1f/75,0,0);check(f.pauseTime>0&&f.direction==1,"type 5 pauses at a wall");for(int n=0;n<75;n++)w.update(1f/75,0,0);check(f.direction==-1,"type 5 turns after 75 ticks");
        w=new CombatWorld(map());f=new CombatWorld.Foe(5,200,166);f.hp=1;w.foes.add(f);w.immunity=100;w.bolts.add(new CombatWorld.Bolt(f.center(),210,0,false,1));w.update(1f/75,0,0);float fell5=f.x;check(f.hp<=0&&w.bolts.isEmpty(),"type 5 dies without shots");for(int n=0;n<1125;n++)w.update(1f/75,0,0);check(f.hp==f.maxHealth()&&f.x==fell5&&f.hiddenTime>0&&f.hiddenTime<=39f/75+.01f,"type 5 stands up where it fell");
        w=new CombatWorld(map());f=new CombatWorld.Foe(6,100,224);w.foes.add(f);w.immunity=100;float prey6=f.center()+1+100-16;w.update(1f/75,prey6,206);check(f.attackTime>0&&w.bolts.isEmpty(),"type 6 starts a shot at a hero ahead");float stood6=f.x;for(int n=0;n<77;n++)w.update(1f/75,prey6,206);check(w.bolts.isEmpty()&&f.x==stood6,"type 6 stands through the wind-up");w.update(1f/75,prey6,206);check(w.bolts.size()==1&&w.bolts.get(0).hostile&&w.bolts.get(0).kind==3&&w.bolts.get(0).y==247,"type 6 fires on tick 78");
        w=new CombatWorld(map());f=new CombatWorld.Foe(6,200,224);f.hp=1;w.foes.add(f);w.immunity=100;w.bolts.add(new CombatWorld.Bolt(f.center(),240,0,false,1));w.update(1f/75,0,0);check(f.hp<=0,"type 6 can be killed");for(int n=0;n<600;n++)w.update(1f/75,0,0);check(f.hp==f.maxHealth()&&f.x==200&&f.hiddenTime>0&&f.hiddenTime<=100f/75+.01f,"type 6 returns to its start after 600 ticks");
        for(int kind:new int[]{2,3,4,5,6}){int y=kind==3?180:256-new CombatWorld.Foe(kind,0,0).height()-0;w=new CombatWorld(map());f=new CombatWorld.Foe(kind,200,y);f.asleep=false;w.foes.add(f);w.update(1f/75,f.center()-16,f.y+f.height()/2-25);check(w.health==15,"contact costs 5 for type "+kind);f.hp=f.maxHealth();}
        w=new CombatWorld(map());f=new CombatWorld.Foe(5,200,166);f.hiddenTime=1;w.foes.add(f);w.update(1f/75,f.center()-16,f.y+20);check(w.health==20,"hidden foe has no contact");
        w=new CombatWorld(map());f=new CombatWorld.Foe(5,200,166);f.pauseTime=1;w.foes.add(f);w.update(1f/75,248+65-16,206);check(w.health==20,"contact misses at half width plus 17");w=new CombatWorld(map());f=new CombatWorld.Foe(5,200,166);f.pauseTime=1;w.foes.add(f);w.update(1f/75,248+64-16,206);check(w.health==15,"contact reaches half width plus 16");
        OriginalLevel wall14=map();wall14.cell(4,3)[0]=1;w=new CombatWorld(wall14);f=new CombatWorld.Foe(5,200,166);f.pauseTime=1;w.foes.add(f);w.update(1f/75,248+64-16,206);check(w.health==15,"contact has no wall test");
        w=new CombatWorld(map());f=new CombatWorld.Foe(5,200,166);w.foes.add(f);w.immunity=100;w.bolts.add(new CombatWorld.Bolt(f.center(),210,0,false,1));int before15=f.hp;w.update(1f/75,0,0);check(f.hp==before15-10&&Math.abs(f.x-202)<.01f&&f.direction==1&&f.attackTime==0&&f.pauseTime==0&&f.hiddenTime==0,"a survived hit has no knockback or stun");
        f=new CombatWorld.Foe(5,200,166);check(java.util.Arrays.equals(f.bruteFrame(),new int[]{5,0}),"type 5 first walk frame right");f.direction=-1;check(java.util.Arrays.equals(f.bruteFrame(),new int[]{0,1}),"type 5 first walk frame left");f.animClock=6f/75;check(f.bruteFrame()[0]==1,"type 5 walk advances every 6 ticks");f.attackTime=1;check(java.util.Arrays.equals(f.bruteFrame(),new int[]{5,1}),"type 5 charge frame left");f.attackTime=0;f.pauseTime=75f/75;check(java.util.Arrays.equals(f.bruteFrame(),new int[]{3,2}),"type 5 pause frame at counter 75 is table entry 0 after shift 2");f.pauseTime=0;f.hiddenTime=1f/75;check(java.util.Arrays.equals(f.bruteFrame(),new int[]{3,3}),"type 5 last rise frame");f.hiddenTime=0;f.hp=0;check(java.util.Arrays.equals(f.bruteFrame(),new int[]{0,3}),"type 5 dead frame");
        f=new CombatWorld.Foe(2,0,0);check(f.crawlFrame()[0]==0,"type 2 first frame right");f.direction=-1;check(f.crawlFrame()[0]==9,"type 2 first frame left");f.animClock=8f/75;check(f.crawlFrame()[0]==8,"type 2 advances every 8 ticks");f.animClock=24f/75;check(f.crawlFrame()[0]==8,"type 2 cycle returns through column 1");f.hiddenTime=100f/75;check(java.util.Arrays.equals(f.crawlFrame(),new int[]{0,1}),"rise starts at column 0");f.hiddenTime=1f/75;check(java.util.Arrays.equals(f.crawlFrame(),new int[]{5,1}),"rise ends at column 5");
        f=new CombatWorld.Foe(6,0,0);f.animClock=6f/75;check(f.crawlFrame()[0]==1,"type 6 advances every 6 ticks");f.attackTime=79f/75;check(f.crawlFrame()[0]==0,"type 6 aim starts at column 0");f.attackTime=1f/75;check(f.crawlFrame()[0]==4,"type 6 aim ends at column 4");f.direction=-1;check(f.crawlFrame()[0]==5,"type 6 aim mirrors left");
        f=new CombatWorld.Foe(3,0,0);check(java.util.Arrays.equals(f.sheetFrame(),new int[]{132,0}),"type 3 hanging cell");f.asleep=false;check(f.sheetFrame()[0]==0,"type 3 first flight cell");f.animClock=5f/75;check(f.sheetFrame()[0]==88,"type 3 advances every 5 ticks");f.direction=-1;check(f.sheetFrame()[0]==320,"type 3 left cell");f.hiddenTime=100f/75;check(java.util.Arrays.equals(f.sheetFrame(),new int[]{0,54}),"type 3 rise starts in the second row");f.hiddenTime=1f/75;check(java.util.Arrays.equals(f.sheetFrame(),new int[]{220,0}),"type 3 rise ends in the first row");
        f=new CombatWorld.Foe(4,0,0);check(java.util.Arrays.equals(f.sheetFrame(),new int[]{460,0}),"type 4 first cell right");f.direction=-1;check(java.util.Arrays.equals(f.sheetFrame(),new int[]{0,105}),"type 4 first cell left");f.animClock=8f/75;check(f.sheetFrame()[0]==92,"type 4 advances every 8 ticks");f.attackTime=29f/75;check(f.sheetFrame()[0]==460,"type 4 throw starts at table entry 5");f.attackTime=15f/75;check(f.sheetFrame()[0]==368,"type 4 throw middle");f.attackTime=0;f.hiddenTime=1f/75;check(java.util.Arrays.equals(f.sheetFrame(),new int[]{368,315}),"type 4 rise ends at column 4");f.hiddenTime=0;f.hp=0;check(java.util.Arrays.equals(f.sheetFrame(),new int[]{0,315}),"type 4 dead cell");
        w=new CombatWorld(map());f=new CombatWorld.Foe(9,240,216);f.direction=-1;w.foes.add(f);w.immunity=100;w.update(1f/75,104,206);check(f.attackTime>0,"boss worm attacks on its first eligible tick");for(int n=0;n<90&&f.attackTime>0;n++)w.update(1f/75,104,206);check(f.attackTime==0&&f.attackCooldown>=29f/75&&f.attackCooldown<=69f/75+.01f,"boss worm rests 30..69 ticks");
        OriginalLevel edge=map();edge.cell(3,4)[0]=0;
        w=new CombatWorld(edge);f=new CombatWorld.Foe(4,90,151);w.foes.add(f);
        for(int i=0;i<600;i++)w.update(1f/120,0,0);check(f.x+92<=194&&f.y<=151.1f,"patrol avoids missing floor");
        w=new CombatWorld(map());f=new CombatWorld.Foe(3,200,100);w.foes.add(f);
        w.update(1f/75,900,160);check(f.asleep&&f.y==129&&f.x==200,"bat hangs in its cell while the hero is far");w.immunity=100;w.update(1f/75,100,160);check(!f.asleep&&f.y==161,"bat drops 32 px and wakes near a level hero");float batX=f.x;w.update(1f/75,100,160);check(Math.abs(Math.abs(f.x-batX)-4)<.01f&&Math.abs(f.y-163)<.01f,"bat flies four across and two down");for(int n=0;n<19;n++)w.update(1f/75,100,160);check(f.climbing,"bat climbs after 20 ticks");
        f.hp=1;w.bolts.add(new CombatWorld.Bolt(f.center(),f.y+27,0,false,1));w.update(1f/75,100,160);check(f.hp<=0&&w.kills==1,"bat can be killed");for(int n=0;n<1125;n++)w.update(1f/75,100,160);check(f.hp==10&&f.x==200&&f.hiddenTime>0&&f.asleep&&w.kills==0,"bat returns after 1125 ticks");
        w=new CombatWorld(map());f=new CombatWorld.Foe(2,200,231);w.foes.add(f);
        for(int i=0;i<120;i++)w.update(1f/120,0,0);check(Math.abs(f.y+25-256)<.1f,"worm rests on floor using short body");
        w=new CombatWorld(map());f=new CombatWorld.Foe(6,200,224);f.direction=-1;w.foes.add(f);
        for(int i=0;i<360;i++)w.update(1f/120,100,206);check(w.health<20,"crawler projectile damages hero");check(f.hp==15,"hostile bolt does not damage shooter");
        w=new CombatWorld(map());f=new CombatWorld.Foe(5,140,166);w.foes.add(f);w.selectedSpell=1;w.attack(100,206,1,false);for(int n=0;n<10;n++)w.update(1f/75,100,206);check(f.hp==40&&w.kills==0,"large skeleton survives one melee strike");
        w=new CombatWorld(map());w.abilityLevels[0]=1;w.cycleSpell();check(w.selectedSpell==0,"tier needs channel level two");
        w.abilityLevels[0]=2;w.cycleSpell();check(w.selectedSpell==4,"tornado unlocks at level two");
        w.energy[0]=4;check(!w.attack(100,206,1,true),"tornado needs five energy");
        w.energy[0]=5;check(w.attack(100,206,1,true)&&w.energy[0]==0&&w.bolts.get(0).kind==10&&w.bolts.get(0).damage==1,"tornado uses original cost and shot");
        w=new CombatWorld(map());w.viewportWidth=960;w.abilityLevels[0]=3;w.selectedSpell=4;w.cycleSpell();check(w.selectedSpell==8,"icicles unlock at level three");
        w.energy[0]=7;check(w.attack(100,206,1,true)&&w.energy[0]==0&&w.bolts.size()==7,"icicles cost seven and spawn seven shots");
        for(CombatWorld.Bolt b:w.bolts)check(!b.hostile&&b.kind==14&&b.damage==15&&b.verticalSpeed>0,"icicle uses original shot");
        System.out.println("PASS combat: melee, facing, cooldown, projectiles, damage, immunity, death, patrol, healing");
    }
}

