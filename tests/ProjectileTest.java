import org.braveopendwarves.data.*;
public final class ProjectileTest {
    static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
    public static void main(String[] args)throws Exception{
        CombatWorld w=new CombatWorld(CombatTest.map());CombatWorld.Bolt friendly=new CombatWorld.Bolt(160,210,0,false,1),enemy=new CombatWorld.Bolt(170,210,0,true,25);w.bolts.add(friendly);w.bolts.add(enemy);w.update(.01f,0,0);
        check(w.bolts.size()==1&&friendly.damage==5,"strong projectile survives with reduced damage");
        CombatWorld.Foe foe=new CombatWorld.Foe(4,144,185);w.foes.add(foe);w.update(.01f,0,0);check(foe.hp==45&&w.bolts.isEmpty(),"remaining projectile damage applied to enemy");
        w=new CombatWorld(CombatTest.map());friendly=new CombatWorld.Bolt(160,210,0,false,1);enemy=new CombatWorld.Bolt(170,210,0,true,3);friendly.damage=4;w.bolts.add(friendly);w.bolts.add(enemy);w.update(.01f,0,0);check(w.bolts.size()==2&&friendly.damage==0&&enemy.damage==0,"equal projectiles retain zero damage like original");
        w.update(.01f,144,185);check(w.health==20,"zero damage projectile does not hurt hero");
        w=new CombatWorld(CombatTest.map());w.bolts.add(new CombatWorld.Bolt(160,210,0,true,3));w.bolts.add(new CombatWorld.Bolt(170,210,0,true,25));w.update(.01f,0,0);check(w.bolts.size()==2&&w.bolts.get(0).damage==4,"same side projectiles do not intercept");
        w=new CombatWorld(CombatTest.map());friendly=new CombatWorld.Bolt(160,210,0,false,10);enemy=new CombatWorld.Bolt(165,210,0,true,27);w.bolts.add(friendly);w.bolts.add(enemy);friendly.damage=4;w.update(.01f,0,0);check(friendly.damage==4&&enemy.damage==-1&&w.bolts.size()==1,"piercing shot keeps damage and destroys weaker enemy");
        w=new CombatWorld(CombatTest.map());friendly=new CombatWorld.Bolt(160,210,0,false,1);enemy=new CombatWorld.Bolt(260,210,-1000,true,25);w.bolts.add(friendly);w.bolts.add(enemy);w.update(.08f,0,0);check(friendly.damage==10,"interception uses positions before movement");
        w=new CombatWorld(CombatTest.map());CombatWorld.Foe near=new CombatWorld.Foe(4,144,185),other=new CombatWorld.Foe(4,144,185);int hp=near.hp;w.foes.add(near);w.foes.add(other);friendly=new CombatWorld.Bolt(160,210,0,false,10);w.bolts.add(friendly);w.immunity=100;for(int n=0;n<3;n++)w.update(1f/75,0,0);check(near.hp==hp-3&&other.hp==hp&&w.bolts.size()==1,"piercing shot survives and hits only first target each tick");
        int[] cast={25,25,25,18,25,27,25,27,25,25,25,19};for(int s=0;s<12;s++)check(CombatWorld.castTicks(s)==cast[s],"cast period from table spell "+s);
        w=new CombatWorld(CombatTest.map());w.abilityLevels[1]=2;w.energy[1]=6;w.selectedSpell=5;check(w.attack(100,160,1,true)&&w.energy[1]==3&&w.bolts.size()==3,"spell 5 costs 3 and fires three shots");
        int[] first={0,3,5};for(int i=0;i<3;i++){CombatWorld.Bolt b=w.bolts.get(i);check(b.kind==9&&b.damage==5&&b.variant==first[i]&&b.x==116&&b.y==184&&b.speed==CombatWorld.DIR_X[first[i]]*300&&b.verticalSpeed==CombatWorld.DIR_Y[first[i]]*300,"spell 5 first pattern");}
        check(w.bolts.get(1).width()==25&&w.bolts.get(1).height()==23,"spell 5 frame size");
        w.bolts.clear();w.cooldown=0;check(w.attack(100,160,-1,true)&&w.bolts.get(0).variant==1&&w.bolts.get(1).variant==4&&w.bolts.get(2).variant==7&&w.bolts.get(0).speed==300,"spell 5 alternates and ignores facing");
        w=new CombatWorld(CombatTest.map());w.abilityLevels[2]=2;w.energy[2]=5;w.selectedSpell=6;check(w.attack(100,160,1,true)&&w.energy[2]==0&&w.bolts.size()==1&&w.bolts.get(0).kind==7&&w.bolts.get(0).damage==2&&w.bolts.get(0).x==151&&w.bolts.get(0).generation==7,"spell 6 starts a type 7 chain");
        CombatWorld.Bolt head=w.bolts.get(0);w.update(1f/75,0,0);check(w.bolts.size()==2&&head.generation==0&&w.bolts.get(1).generation==6&&Math.abs(w.bolts.get(1).x-(head.x+54))<.01f&&w.bolts.get(1).speed==head.speed,"type 7 copies itself one frame ahead");
        w.update(1f/75,0,0);check(w.bolts.size()==3&&w.bolts.get(2).generation==5,"each copy spawns the next link");
        w=new CombatWorld(CombatTest.map());CombatWorld.Bolt left=new CombatWorld.Bolt(300,210,-300,false,7);left.generation=1;w.bolts.add(left);w.update(1f/75,0,0);check(Math.abs(w.bolts.get(1).x-(left.x-58))<.01f,"left copy offset");
        w=new CombatWorld(CombatTest.map());w.abilityLevels[3]=2;w.energy[3]=5;w.selectedSpell=7;check(w.attack(100,160,1,true)&&w.energy[3]==0&&w.bolts.get(0).kind==11&&w.bolts.get(0).x==151&&w.bolts.get(0).y==174&&w.bolts.get(0).speed==375&&w.bolts.get(0).damage==3,"spell 7 launches boulder");
        CombatWorld.Bolt rock=w.bolts.get(0);rock.x=160;rock.y=100;w.update(1f/75,0,0);check(rock.speed==0&&rock.verticalSpeed==375,"boulder drops straight in air");
        for(int n=0;n<60&&rock.speed==0;n++)w.update(1f/75,0,0);check(rock.y==227&&rock.speed==375&&rock.verticalSpeed==0,"boulder lands then rolls on");
        for(int n=0;n<200&&rock.life>0&&w.bolts.contains(rock);n++)w.update(1f/75,0,0);check(!w.bolts.contains(rock)&&w.bolts.size()==5,"boulder explodes at map edge into five shards");
        CombatWorld.Bolt piece=w.bolts.get(0);float rise=piece.verticalSpeed;check(piece.kind==12&&piece.damage==10&&rise<=-450&&rise>=-1125&&piece.speed>=-1125&&piece.speed<1125,"shard ranges from EXE");w.update(1f/75,0,0);w.update(1f/75,0,0);check(piece.verticalSpeed==rise+75,"shard gravity one per two ticks");
        w=new CombatWorld(CombatTest.map());w.abilityLevels[1]=3;w.energy[1]=10;w.selectedSpell=9;w.immunity=50;w.cooldown=0;w.attack(100,160,1,true);check(w.shield&&w.immunity==0&&w.energy[1]==7&&w.bolts.isEmpty(),"spell 9 raises shield and clears immunity");
        w.bolts.add(new CombatWorld.Bolt(116,185,0,true,25));w.update(0,100,160);check(w.health==20&&w.energy[1]==2&&w.immunity==0&&w.bolts.isEmpty(),"shield spends channel 1 instead of health");
        w.bolts.add(new CombatWorld.Bolt(116,185,0,true,14));w.update(0,100,160);check(w.health==20&&w.energy[1]==1,"shield hit never drops channel below one");
        w.cooldown=0;w.energy[1]=6;w.attack(100,160,-1,true);check(w.energy[1]==3&&w.bolts.size()==1&&w.bolts.get(0).kind==9&&w.bolts.get(0).variant==6&&w.bolts.get(0).speed==-420,"second cast fires along facing");w.bolts.clear();
        for(int n=0;n<36;n++)w.update(1f/75,0,0);check(!w.shield&&w.energy[1]==0,"shield drains one point each 12 ticks and ends at zero");
        w=new CombatWorld(CombatTest.map());w.abilityLevels[2]=3;w.energy[2]=7;w.selectedSpell=10;check(w.attack(100,160,1,true)&&w.energy[2]==0&&w.bolts.size()==5&&w.bolts.get(1).angle==72&&w.bolts.get(4).angle==288&&w.bolts.get(0).kind==13&&w.bolts.get(0).damage==1,"spell 10 makes five stars");
        CombatWorld.Bolt star=w.bolts.get(0);w.immunity=100;w.update(1f/75,100,160);check(star.budget==3195&&star.angle==3&&star.radius==5&&Math.abs(star.x-116)<.01f&&Math.abs(star.y-169)<.01f,"star starts on hero then grows radius");
        for(int n=0;n<20;n++)w.update(1f/75,100,160);check(star.radius==64&&star.angle==63&&star.frame==3,"star keeps radius 64");
        star.budget=255;int spiral=star.angle;float before=star.radius;w.update(1f/75,100,160);check(star.radius==before+5&&star.angle==spiral+1,"star spirals out at the end");
        check(CombatWorld.piercing(10)&&!CombatWorld.piercing(1)&&!CombatWorld.piercing(25),"piercing flags from table");
        int[][] exe={{10,256,8},{5,512,4},{4,512,10},{35,16,0},{13,384,8},{7,448,10},{2,32,4},{12,384,8},{5,512,4},{1,1920,6},{3,960,5},{10,320,5},{1,3200,5},{15,640,7},{2,64,2},{5,960,5},{1,384,8},{1,256,8},{1,6400,5},{1,512,8},{10,512,5},{1,256,1},{3,128,4},{5,512,8},{5,512,10},{1,1280,10},{3,512,4}};
        check(CombatWorld.BOLT_TABLE.length==28,"projectile table has types 0-27");
        for(int t=1;t<=27;t++){check(java.util.Arrays.equals(CombatWorld.BOLT_TABLE[t],exe[t-1]),"table row "+t);int ticks=exe[t-1][1]/Math.max(1,exe[t-1][2])+1;check(CombatWorld.lifeTicks(t)==ticks,"life ticks "+t);for(boolean hostile:new boolean[]{false,true}){if(t==13&&hostile)continue;CombatWorld.Bolt b=new CombatWorld.Bolt(160,210,0,hostile,t);check(b.damage==exe[t-1][0],"bolt uses table row "+t);if(t==26)b.damage=0;w=new CombatWorld(CombatTest.map());w.immunity=100;w.bolts.add(b);for(int n=1;n<ticks;n++){w.update(1f/75,0,0);check(w.bolts.size()==1,"bolt alive before tick "+ticks+" type "+t);}w.update(1f/75,0,0);check(!w.bolts.contains(b),"bolt expires on budget below zero type "+t);}}
        System.out.println("Projectile interception tests passed");
    }
}
