import java.io.File;
import java.io.IOException;
import org.braveopendwarves.data.*;

/** Headless runs of the full game session against the user's local archive. */
public final class SessionTest {
    static final GameSession.Host HOST = new GameSession.Host() {
        @Override public void prepareLevel(OriginalLevel next) {}
        @Override public void itemCollected(int type) {}
        @Override public void doorSound() {}
    };

    static void check(boolean ok, String message) { if (!ok) throw new AssertionError(message); }

    static String play(GogArchive archive, File save, int map, long seed, int steps) throws IOException {
        GameSession s = new GameSession(archive, save, HOST);
        CombatWorld.seed(seed);
        s.load(map);
        check(s.error == null, "map loads: " + s.error);
        for (int i = 0; i < steps; i++) {
            int phase = i / 150 % 4;
            s.right = phase < 2;
            s.left = phase == 3;
            s.fire = i % 40 < 5;
            if (i % 90 == 0) s.jump = true;
            s.step();
        }
        return state(s);
    }

    static String state(GameSession s) {
        StringBuilder b = new StringBuilder();
        b.append(s.selected).append(' ').append(s.left()).append(' ').append(s.top()).append(' ').append(s.combat.health).append(' ').append(s.treasure).append(' ').append(s.combat.kills);
        for (CombatWorld.Foe foe : s.combat.foes) b.append(' ').append(foe.x).append(',').append(foe.y).append(',').append(foe.hp);
        return b.toString();
    }

    public static void main(String[] args) throws Exception {
        File save = File.createTempFile("session", ".bod");
        try (GogArchive archive = new GogArchive(new File(args[0]))) {
            GameSession probe = new GameSession(archive, save, HOST);
            int maps = probe.levels.size();
            check(maps == 55, "all maps listed");
            for (int map = 0; map < maps; map++) {
                String first = play(archive, save, map, 42, 1500), second = play(archive, save, map, 42, 1500);
                check(first.equals(second), "repeatable run on map index " + map);
            }

            check(MusicRules.track(10, 1).endsWith("boss_theme.it") && MusicRules.track(11, 2).endsWith("GNOM2.IT") && MusicRules.track(1, 6) == null, "music selection rules");
            for (String name : probe.levels) {
                OriginalLevel level = new OriginalLevel(archive.read(name));
                int number = Integer.parseInt(name.replaceAll("[^0-9]", ""));
                check(archive.read(MusicRules.track(number, level.theme)).length > 0, "music exists for " + name);
            }

            GameSession finalDoor=new GameSession(archive,save,HOST);finalDoor.load(49);finalDoor.combat.immunity=2;int survivingBats=0;for(CombatWorld.Foe finalFoe:finalDoor.combat.foes){if(finalFoe.type==12)finalFoe.hp=0;else if(finalFoe.hp>0)survivingBats++;}finalDoor.step();check(survivingBats==8&&finalDoor.door.progress>=0,"map50 exit opens after lich despite eight living bats");
            finalDoor.load(49);finalDoor.combat.immunity=2;for(CombatWorld.Foe finalFoe:finalDoor.combat.foes)if(finalFoe.type!=12)finalFoe.hp=0;finalDoor.step();check(finalDoor.door.progress<0,"living lich keeps final exit closed after all bats die");
            finalDoor.load(0);finalDoor.combat.foes.clear();finalDoor.combat.foes.add(new CombatWorld.Foe(12,240,151));finalDoor.combat.foes.get(0).hp=0;finalDoor.step();check(finalDoor.door.progress<0,"nonboss map number does not auto-unlock with dead synthetic boss");
            finalDoor.load(9);finalDoor.combat.foes.clear();finalDoor.step();check(finalDoor.door.progress>=0,"map multiple of10 with zero boss sum auto-unlocks");

            int fullJumps = 0, walks = 0, releases = 0;
            for (int map = 0; map < maps; map++) {
                GameSession p = new GameSession(archive, save, HOST);
                p.load(map);
                p.combat.foes.clear();
                for (int i = 0; i < 400 && !p.ground; i++) p.step();
                if (!p.ground || p.environment.water) continue;
                float x0 = p.left(), y0 = p.top();
                p.right = true;
                p.step();
                p.right = false;
                if (p.ground && p.left() - x0 == GameSession.WALK_SPEED) walks++;
                y0 = p.top();
                p.jump = p.jumpHeld = true;
                p.step();check(p.top()==y0,"0x40a5d0: the jump step only changes state");
                for (int i = 0; i < 2; i++) p.step();
                if (Math.abs(y0 - p.top() - 8) < .01f) {
                    for (int i = 2; i < GameSession.JUMP_HEIGHT / GameSession.AIR_SPEED; i++) p.step();
                    float risen = y0 - p.top();
                    check(risen <= GameSession.JUMP_HEIGHT + .5f, "jump never exceeds budget on map index " + map + ": " + risen);
                    if (Math.abs(risen - GameSession.JUMP_HEIGHT) < .5f) fullJumps++;
                    p.jumpHeld = false;
                    float top = p.top();
                    if (p.actorState() == 1) { p.step(); check(p.top() == top && p.actorState() == 3, "0x40aa00: the release step only changes state"); }
                    p.step();
                    check(p.ground || Math.abs(p.top() - top - GameSession.AIR_SPEED) < .01f, "constant fall speed on map index " + map);
                    releases++;
                }
            }
            check(walks > 20 && fullJumps > 5 && releases > 5, "physics exercised: walks=" + walks + " jumps=" + fullJumps + " releases=" + releases);

            PcxImage shots = PcxImage.decode(archive.read("Data/Shots.pcx"), true);
            SpriteFrames frames = new SpriteFrames(archive.read("Data/SHOTS.FRM"), shots.width, shots.height);
            for (int i = 1; i <= 4; i++) check(frames.get("torn_" + i) != null, "tornado frame " + i);

            int pushed = 0;
            for (int map = 0; map < maps; map++) {
                GameSession p = new GameSession(archive, save, HOST);
                p.load(map);
                p.combat.foes.clear();
                for (int i = 0; i < 400 && !p.ground; i++) p.step();
                if (!p.ground) continue;
                if (p.lifts.lifts.isEmpty()) check(p.feetY() % 64 == 63 && p.centerX() == p.left() + 16, "feet rest on the last row above the floor");
                float startX = p.left(), startY = p.top();
                p.facing = 1;
                p.left = p.right = false;
                p.startHitReaction();
                p.right = true;
                p.step();
                check(p.top() == startY && p.hitStun == GameSession.HIT_STEPS - 1, "hit state ignores control and gravity");
                if (startX - p.left() == GameSession.HIT_PUSH) pushed++;
                for (int i = 1; i < GameSession.HIT_STEPS; i++) p.step();
                check(p.hitStun == 0, "hit state lasts twenty steps");
            }
            check(pushed > 20, "hit pushes against facing: " + pushed);

            GameSession pit = new GameSession(archive, save, HOST);
            pit.load(pit.levels.indexOf("Data/Levels/Level0035.dat"));
            boolean crossed = false;
            for (int i = 0; i < 400 && !crossed; i++) {
                pit.combat.foes.clear();
                pit.left = true;
                float cx = pit.left() + 16;
                boolean edge = pit.ground && ((cx < 36 * 64 + 16 && cx > 35 * 64 + 32) || (cx < 33 * 64 + 16 && cx > 32 * 64 + 32));
                if (edge) pit.jump = pit.jumpHeld = true; else if (pit.ground) pit.jumpHeld = false;
                pit.step();
                crossed = pit.left() + 16 < 31 * 64 + 32 && pit.ground;
            }
            check(crossed && pit.combat.health == 20, "75 px hero crosses the map 35 pit");

            GameSession low = new GameSession(archive, save, HOST);
            low.load(low.levels.indexOf("Data/Levels/Level0035.dat"));
            for (int i = 0; i < 100 && !low.ground; i++) low.step();
            low.combat.foes.clear();
            low.jump = low.jumpHeld = true;
            float highest = low.feetY();
            for (int i = 0; i < 25; i++) { low.combat.foes.clear(); low.step(); low.jumpHeld = true; highest = Math.min(highest, low.feetY()); }
            check(highest > 703 - GameSession.JUMP_HEIGHT && (int) highest - GameSession.HERO_HEIGHT - 4 < 576, "ceiling stops the jump in a two-tile corridor: " + highest);

            GameSession rung = new GameSession(archive, save, HOST);
            rung.load(rung.levels.indexOf("Data/Levels/Level0035.dat"));
            rung.combat.foes.clear();
            rung.heroX = (29 * 64 + 11) + 16;
            rung.heroFeet = (654) + 49;
            rung.step();
            check(rung.ground, "stands below the ladder");
            rung.combat.foes.clear();
            rung.up = true;
            rung.step();
            check(rung.climbing && rung.centerX() == 29 * 64 + 32, "ground grab snaps to the ladder column");
            float climbFeet = rung.feetY();
            rung.jump = rung.jumpHeld = true;
            rung.combat.foes.clear();
            rung.step();
            check(rung.climbing && climbFeet - rung.feetY() == GameSession.CLIMB_SPEED, "ladder ignores jump, moves 2 px");
            rung.jumpHeld = false;
            for (int i = 0; i < 400 && rung.climbing; i++) { rung.combat.foes.clear(); rung.step(); }
            check(!rung.climbing && rung.ground && rung.feetY() % 64 == 63, "leaving the top aligns feet to a row");

            GameSession riding = null;
            for (int map = 0; map < maps && riding == null; map++) {
                GameSession t = new GameSession(archive, save, HOST);
                t.load(map);
                if (t.lifts.lifts.isEmpty()) continue;
                LiftWorld.Lift lift = t.lifts.lifts.get(0);
                t.combat.foes.clear();
                t.heroX = (lift.x - 16) + 16;
                t.heroFeet = (lift.floor() - 50) + 49;
                t.ground = true;
                t.jump = t.jumpHeld = true;
                t.step();
                if (t.onLift) riding = t;
            }
            check(riding != null && riding.vy >= 0, "lift blocks jumping with the option off");

            GameSession second = new GameSession(archive, save, HOST);
            second.load(second.levels.indexOf("Data/Levels/Level0035.dat"));
            second.wizard = false;
            second.combat.foes.clear();
            second.heroX = (29 * 64 + 11) + 16;
            second.heroFeet = (654) + 49;
            second.step();
            second.combat.foes.clear();
            float startFeet = second.feetY();
            second.up = true;
            for (int i = 0; i < 3; i++) { second.step(); second.combat.foes.clear(); }
            check(second.climbing && startFeet - second.feetY() == 6, "second hero uses the same ladder state");

            int cabins = 0, carried = 0;
            for (int map = 0; map < maps; map++) {
                GameSession t = new GameSession(archive, save, HOST);
                t.load(map);
                for (LiftWorld.Lift lift : t.lifts.lifts) {
                    if (lift.type == 2) {
                        check(lift.blocksSide(lift.x - 66, lift.y + 6, 1) && !lift.blocksSide(lift.x - 67, lift.y + 6, 1) && !lift.blocksSide(lift.x - 10, lift.y + 6, -1), "cabin side reach");
                        check(!lift.blocksSide(lift.x - 10, lift.y + 5, 1), "cabin above the lower bound does not block");
                        cabins++;
                    } else if (carried == 0) {
                        t.combat.foes.clear();
                        t.heroX = (lift.x - 16) + 16;
                        t.heroFeet = (lift.floor() - 50) + 49;
                        for (int i = 0; i < 800; i++) {
                            float before = t.left() - lift.x;
                            t.combat.foes.clear();
                            t.step();
                            if (t.onLift && lift.x != lift.previousX && t.left() - lift.x == before && t.feetY() == lift.floor() - 1) carried++;
                        }
                    }
                }
            }
            check(cabins > 0 && carried > 0, "cabins and carrying exercised: " + cabins + " " + carried);

            int splashCells = 0;
            for (int map = 0; map < maps && splashCells == 0; map++) {
                GameSession t = new GameSession(archive, save, HOST);
                t.load(map);
                for (int c = 0; c < t.level.width && splashCells == 0; c++) for (int r = 1; r < t.level.height && splashCells == 0; r++) {
                    if ((t.level.cell(c, r)[5] & 0x80) == 0 || (t.level.cell(c, r)[5] & 0x400) != 0 || (t.level.cell(c, r - 1)[5] & 0x480) != 0) continue;
                    EnvironmentWorld e = new EnvironmentWorld(t.level);
                    float px = c * 64;
                    e.update(GameSession.STEP, px, (r - 1) * 64, t.combat);
                    check(e.splashes == 0, "dry cell does not splash");
                    e.update(GameSession.STEP, px, r * 64, t.combat);
                    check(e.splashes == 1 && e.water, "entering water splashes once");
                    e.update(GameSession.STEP, px, r * 64, t.combat);
                    check(e.splashes == 1, "staying in water does not splash");
                    splashCells++;
                }
            }
            check(splashCells > 0, "splash exercised");

            GameSession air = new GameSession(archive, save, HOST);
            air.load(air.levels.indexOf("Data/Levels/Level0035.dat"));
            air.combat.foes.clear();
            air.heroX = (29 * 64 + 11) + 16;
            air.heroFeet = (620) + 49;
            air.ground = false;
            air.up = true;
            air.step();
            check(!air.climbing, "no ladder grab while airborne");

            // F-24 on map 35: ladder column 29, floor under feet 703.
            {
                GameSession h = new GameSession(archive, save, HOST);h.load(h.levels.indexOf("Data/Levels/Level0035.dat"));h.combat.foes.clear();
                h.heroX=29*64+32;h.heroFeet=703;h.ground=true;h.facing=-1;h.right=true;h.step();
                check(h.facing==1&&h.heroX==29*64+32,"turning takes a step without walking");h.step();check(h.heroX==29*64+35,"second step walks 3 px");
                h.right=false;h.heroX=29*64+32;h.up=true;h.step();h.step();h.step();h.up=false;check(h.climbing&&h.heroFeet==697,"three ladder steps");
                h.fire=true;int bolts=h.combat.bolts.size();float cd=h.combat.cooldown=0;h.step();check(h.combat.bolts.size()==bolts&&h.combat.cooldown<=cd,"no attack on a ladder");h.fire=false;
                h.right=true;h.step();h.right=false;check(!h.climbing&&h.actorState()==0&&h.heroX==29*64+35,"stepping off sideways returns to the ground state");
                float feet=h.heroFeet;for(int i=0;i<20;i++)h.step();check(h.ground&&h.heroFeet==feet,"a ladder one pixel below the feet supports the hero");
                h.up=true;h.step();h.up=false;h.facing=-1;h.startHitReaction();check(h.facing==1&&!h.climbing,"a hit on a ladder faces right");
                h.combat.immunity=0;float hx=h.heroX;for(int i=0;i<20;i++)h.step();check(h.actorState()==3&&hx-h.heroX<=19*5&&Math.abs(h.combat.immunity-2)<.001f,"twenty hit steps: nineteen pushes, fall, 150 steps of immunity");
                h.wizard=false;h.startHitReaction();check(h.hitStun==10,"second hero is stunned for 10 steps");h.hitStun=0;
                h.heroX=29*64+32;h.heroFeet=703;h.ground=true;h.climbing=false;h.facing=1;h.right=h.fire=h.jumpHeld=true;for(int i=0;i<5;i++)h.step();check(h.heroX==29*64+32&&h.actorState()==0,"second hero stands still while attacking");
                h.right=h.fire=h.jumpHeld=false;
            }
            // 0x40b6f0: the second hero's shield survives water and stops drowning; the first hero's ends.
            {
                GameSession w = new GameSession(archive, save, HOST);w.load(41);w.combat.foes.clear();
                for(boolean first:new boolean[]{true,false}){w.wizard=first;w.combat.health=20;w.combat.shield=true;w.combat.immunity=0;w.environment.counter=0;w.environment.interval=128;w.hitStun=0;w.climbing=false;w.heroX=22*64+32;w.heroFeet=383;w.ground=true;for(int i=0;i<400;i++){w.combat.foes.clear();w.combat.energy[1]=100;w.step();}
                    check(w.environment.water&&w.combat.shield==!first&&(w.combat.health==20)==!first,"shield under water, first hero="+first+" hp "+w.combat.health);}
                w.jumpHeld=true;w.heroX=26*64+32;for(int i=0;i<90&&w.heroFeet>255;i++){w.combat.shield=true;w.step();}check(w.heroFeet<=255,"shielded second hero jumps out of the map 42 basin");
            }

            GameSession clock = new GameSession(archive, save, HOST);
            clock.load(0);
            clock.tick(.05f);
            check(Math.abs(clock.time - 3 * GameSession.STEP) < 1e-5, "50 ms yields 3 steps at 75 Hz");
            float before = clock.time;
            clock.tick(100);
            check(clock.time - before <= 5 * GameSession.STEP, "stall is capped");
            clock.paused = true;
            before = clock.time;
            clock.tick(.05f);
            check(clock.time == before, "pause stops the simulation");

            clock.paused = false;
            clock.jump = true;
            clock.overview = true;
            clock.tick(.05f);
            check(clock.jump, "input waits while simulation is suspended");
            clock.overview = false;
            clock.heroX += 0;
            clock.save();
            GameSession restored = new GameSession(archive, save, HOST);
            restored.restore();
            check(restored.heroX == clock.heroX && restored.heroFeet == clock.heroFeet && restored.combat.health == clock.combat.health && restored.selected == clock.selected, "checkpoint round trip");
            check(restored.paused, "restored session starts paused");

            GameSession contactOrder = new GameSession(archive, save, HOST);contactOrder.load(0);contactOrder.heroX = (100) + 16;contactOrder.heroFeet = (206) + 49;contactOrder.facing=1;contactOrder.wizard=true;contactOrder.combat.foes.clear();contactOrder.combat.foes.add(new CombatWorld.Foe(2,133,231));contactOrder.combat.immunity=0;contactOrder.ground=true;contactOrder.right=true;
            for(int contactRow=1;contactRow<4;contactRow++)for(int contactCol=1;contactCol<5;contactCol++)contactOrder.level.cell(contactCol,contactRow)[0]=0;for(int contactCol=1;contactCol<5;contactCol++)contactOrder.level.cell(contactCol,4)[0]=1;
            contactOrder.step();check(contactOrder.combat.health==20&&contactOrder.left()==103,"contact uses pre-movement positions and does not hit on entry step");contactOrder.step();check(contactOrder.combat.health==15&&contactOrder.hitStun==GameSession.HIT_STEPS-1&&contactOrder.left()==98,"next step contact starts knockback before normal movement");
            int last = probe.levels.indexOf("Data/Levels/Level0050.dat");
            GameSession end = new GameSession(archive, save, HOST);
            end.load(last);
            end.advance();
            check(end.completed && end.paused, "map 50 completes the campaign");
            GameSession next = new GameSession(archive, save, HOST);
            next.load(0);
            next.bankedScore = 7;
            next.combat.defeatScore = 75;
            check(next.totalScore()==82,"campaign score includes current map defeat rewards");
            next.save();next.combat.defeatScore=0;next.restore();
            check(next.error==null&&next.combat.defeatScore==75&&next.totalScore()==82,"session checkpoint preserves defeat score without double banking");
            int number = Integer.parseInt(next.levels.get(0).replaceAll("[^0-9]", ""));
            next.advance();
            check(next.error!=null||(next.bankedScore==82&&next.combat.defeatScore==0&&next.totalScore()==82),"map advance banks defeat rewards exactly once");
            check(next.error != null || Integer.parseInt(next.levels.get(next.selected).replaceAll("[^0-9]", "")) == number + 1, "advance selects next numbered map");
            for(boolean hero:new boolean[]{true,false}){GameSession camp=new GameSession(archive, save, HOST);camp.load(5);camp.bankedScore=999;camp.startCampaign(hero);int ch=hero?0:1;
                check(camp.levels.get(camp.selected).endsWith("Level0001.dat")&&camp.wizard==hero&&camp.retryState.lives==3&&camp.retryState.nextLifeScore==50000&&camp.totalScore()==0,"W-19 campaign starts on map 1 with 3 lives and score 0");
                for(int c=0;c<4;c++)check(camp.combat.energy[c]==(c==ch?25:0)&&camp.combat.abilityLevels[c]==(c==ch?1:0),"W-19 chosen hero gets channel "+ch+" at level 1 with 25 energy");
                check(camp.combat.selectedSpell==(hero?0:1)&&!camp.paused,"W-19 default attack and input");}
            for(int theme=1;theme<=5;theme++){LevelType lt=LevelType.read(archive,theme);check(lt.optimizerIndex==1&&lt.jumpInLift==(theme==4)&&lt.lifts==(theme==1?0:theme==3?1:3)&&lt.blocks.equals("Blocks"+theme+".pcx"),"W-13 LevelType"+theme+".ini fields");}
            check(!LevelType.parse("").jumpInLift&&LevelType.parse("").optimizerIndex==1&&LevelType.parse("[Other]\nLifts = 5").lifts==0,"W-13 defaults and section");
            {GameSession lt=new GameSession(archive, save, HOST);boolean seen4=false,seenOther=false;for(int m=0;m<lt.levels.size();m++){lt.load(m);if(lt.level.theme==4){seen4=true;check(lt.levelType.jumpInLift,"theme 4 map allows jump in lift");}else{seenOther=true;check(!lt.levelType.jumpInLift,"other themes block jump in lift");}if(lt.level.theme==1)check(lt.lifts.lifts.isEmpty(),"Lifts=0 maps have no lifts");}check(seen4&&seenOther,"both kinds of maps");}
            // W-13: standing on a vertical lift, the button jumps only on theme 4 (map 33), not on theme 3 (map 21).
            for(int map:new int[]{32,20}){GameSession js=new GameSession(archive, save, HOST);js.load(map);js.combat.foes.clear();LiftWorld.Lift lift=null;for(LiftWorld.Lift x:js.lifts.lifts)if(lift==null&&x.type==2)lift=x;check(lift!=null,"lift fixture on map "+(map+1));
                js.paused=false;js.ground=true;js.heroX=lift.x;js.heroFeet=lift.floor();for(int i=0;i<5;i++)js.step();check(js.onLift,"hero stands on lift, map "+(map+1));float liftFeet=js.heroFeet;js.jumpHeld=true;for(int i=0;i<8;i++)js.step();
                check((js.heroFeet<liftFeet-10)==(map==32),"jump from lift on map "+(map+1)+" moved "+(liftFeet-js.heroFeet));}
            GameSession bonus = new GameSession(archive, save, HOST);int first=bonus.levels.indexOf("Data/Levels/Level1001.dat"),lastBonus=-1;for(int i=0;i<bonus.levels.size();i++)if(bonus.levels.get(i).matches(".*Level10\\d\\d\\.dat"))lastBonus=i;
            check(first>=0&&lastBonus>first,"bonus maps present");bonus.load(first);bonus.advance();check(!bonus.completed&&bonus.levels.get(bonus.selected).endsWith("Level1002.dat"),"W-16 exit from 1001 loads 1002 as in 0x415510");
            bonus.load(lastBonus);bonus.advance();check(bonus.completed,"W-16 exit from the last bonus map ends the run (EXE closes on the missing next file)");
            GameSession walk = new GameSession(archive, save, HOST);walk.load(2);walk.paused=false;CombatWorld.Foe shooter=null;OriginalLevel.Enemy shooterSpawn=null;
            for(int i=0;i<walk.combat.foes.size()&&shooter==null;i++)if(walk.combat.foes.get(i).type==6)shooter=walk.combat.foes.get(i);
            for(OriginalLevel.Enemy e:walk.level.enemies)if(e.type==6){shooterSpawn=e;break;}
            check(shooter!=null&&shooter.y+shooter.height()-1==shooterSpawn.y,"P-08 foe feet equal the map y (EXE +0x14)");
            float sx=shooter.x;walk.heroX=16;walk.heroFeet=49;for(int i=0;i<20;i++)walk.step();check(Math.abs(shooter.x-sx)>=10,"P-08 shooter walks on a real map instead of turning every tick");
            GameSession st = new GameSession(archive, save, HOST);st.load(0);st.paused=false;st.combat.foes.clear();
            for(int i=0;i<300&&!st.ground;i++)st.step();check(st.ground&&st.actorState()==0,"F-24 state 0 on ground");
            st.jump=true;st.jumpHeld=true;st.step();check(st.actorState()==1,"F-24 state 1 while rising");
            st.jumpHeld=false;st.step();check(st.actorState()==3||st.actorState()==0,"F-24 release ends rise (fall or landed)");
            st.climbing=true;check(st.actorState()==2,"F-24 state 2 on ladder");st.climbing=false;
            st.hitStun=3;check(st.actorState()==5,"F-24 state 5 hit");st.hitStun=0;
            st.combat.health=0;check(st.actorState()==4,"F-24 state 4 dead");
        } finally {
            save.delete();
        }
        System.out.println("PASS session: 55 maps repeatable, 75 Hz clock, input, checkpoint, campaign end");
    }
}
