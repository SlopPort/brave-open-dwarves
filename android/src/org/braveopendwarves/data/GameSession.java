package org.braveopendwarves.data;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

/** Android-free game state and rules. Advances in fixed steps at the nominal original rate. */
public final class GameSession {
    /** Platform services needed by the rules. */
    public interface Host extends Sound.Sink {
        /** Prepares resources for a level before it becomes current; a failure leaves the old level active. */
        void prepareLevel(OriginalLevel next) throws IOException;
        void sound(Sound sound);
    }

    public static final float STEP = 1f / OriginalClock.HZ;
    private static final float MAX_FRAME = .05f;
    /** Pixels per original step; jump height is a pixel budget set at 0x40a920. */
    public static final int WALK_SPEED = 3, AIR_SPEED = 4, WATER_SPEED = 2, CLIMB_SPEED = 2, JUMP_HEIGHT = 120;
    /** Hero collision size from 0x40a300/0x40a330. */
    public static final int HERO_WIDTH = 70, SECOND_HERO_WIDTH = 80, HERO_HEIGHT = 75; // 0x40a300, 0x40c110; 0x40a330, 0x40c140
    public static final int HIT_STEPS = 20, HIT_PUSH = 5;
    /** Gnomes.ini option read at 0x417436; the original default is off. */
    /** W-13: LevelType<theme>.ini of the loaded map ("Jump in lift" is 1 only for theme 4). */
    public LevelType levelType = LevelType.parse("");
    public boolean onLift;
    public int hitStun;
    private float rise;
    /** Jump button currently down; releasing it ends the rise. */
    public boolean jumpHeld;
    /** W-04: original password table (copy of dwarves.sav slots) and the code written by the last item 34; -1 when none. */
    public NativePasswordSlots passwords;
    /** File the table came from; 0x4184a0 rewrites it after each new record. Null keeps the record in memory only. */
    public java.io.File passwordFile;
    private void writePasswords(){if(passwordFile!=null)try{passwords.write(passwordFile,passwordFile);}catch(IOException e){error="Nie zapisano hasla: "+e.getMessage();}}
    public int lastPassword=-1;
    /** W-02/W-05: last type stored at 0x4a89f8+0x1a / +0x1b; never read by the EXE, kept for inspection only (not saved). */
    public int equipment1a, equipment1b;

    private final GogArchive archive;
    /** Rules of the game in the archive. */
    public final GameKind game;
    private AnmAnimations minotaurAnimations,spiderAnimations,fireAnimations,lichAnimations,wormAnimations;
    private final File saveFile;
    private final Host host;
    private float accumulator;
    /** M-06, PORT: 1 is the speed of the EXE; a slower game takes fewer equal steps, so the rules stay the same. */
    public float speed = 1;

    public final ArrayList<String> levels = new ArrayList<String>();
    public OriginalLevel level;
    public CombatWorld combat;
    public RetryState retryState;
    private boolean deathSaved,deathProcessed;
    public LiftWorld lifts;
    public ExitDoor door;
    public EnvironmentWorld environment;
    public int selected, keys, treasure, facing = 1, bankedScore;
    /** EXE 0x4b0464 == 1: the weapon panel is open and the world stands still. */
    public boolean choosing;
    public boolean wizard = true, ground, paused, overview, completed;
    public boolean left, right, up, down, jump, fire, climbing;
    /** F-02: hero centre x and feet y, the EXE actor coordinates +0x10/+0x14 (feet = top + 49 in the port box). */
    public float heroX, heroFeet, vy, time;
    public String error, levelDigest;

    public GameSession(GogArchive archive, File saveFile, Host host) throws IOException {
        this.archive = archive;
        GameKind kind = GameKind.of(archive); game = kind == null ? GameKind.ONE : kind;
        this.saveFile = saveFile;
        this.host = host;
        for (GogArchive.Entry entry : archive.entries())
            if (entry.name.toLowerCase(Locale.ROOT).matches("data/levels/level[0-9]{4}\\.dat")) levels.add(entry.name);
        Collections.sort(levels);
        if (levels.isEmpty()) throw new IOException("Archiwum nie zawiera poziomow");
    }

    /** EXE actor +0x10: horizontal centre. */
    public float centerX() { return heroX; }
    /** EXE actor +0x14: feet, the last pixel row above the floor tile. */
    public float feetY() { return heroFeet; }
    /** Top-left of the port hero box, for callers not yet moved to F-02 coordinates (F-03, F-04). */
    /** F-24: EXE actor state +0x24 dispatched by 0x40a360: 0 ground 0x40a5d0, 1 rise 0x40aa00, 2 ladder 0x40ab50, 3 fall 0x40adf0, 4 dead, 5 hit 0x40b620. Derived from the port fields. */
    public int actorState() { return combat.health <= 0 ? 4 : hitStun > 0 ? 5 : climbing ? 2 : rise > 0 ? 1 : ground ? 0 : 3; }
    /** 0x49ebd8 types 1 and 7. */
    public int maxHealth() { return VitalStats.health(wizard ? 1 : 7); }
    public int heroWidth() { return game.heroWidth(wizard); }
    public float left() { return heroX - 16; }
    public float top() { return heroFeet - 49; }

    public int totalScore() { return (int) Math.min(100000000L, (long) bankedScore + ItemRules.score(level) + combat.defeatScore); }

    public void resetInput() { left = right = up = down = jump = jumpHeld = fire = false; }

    public void load(int index) {
        try {
            byte[] bytes = archive.read(levels.get(index));
            OriginalLevel next = new OriginalLevel(bytes);
            next.game = game;
            host.prepareLevel(next);
            level = next;
            levelType = LevelType.read(archive, next.theme); // W-13
            levelDigest = RunState.digest(bytes);
            combat = new CombatWorld(next, Integer.parseInt(levels.get(index).replaceAll("[^0-9]", "")));
            if(game==GameKind.ONE)for(CombatWorld.Foe foe:combat.foes)if(foe.type==10){
                if(minotaurAnimations==null){PcxImage image=PcxImage.decode(archive.read("Data/Creatures/boss_mino.pcx"),true);minotaurAnimations=new AnmAnimations(archive.read("Data/Creatures/boss_mino.anm"),image.width,image.height);}
                combat.setMinotaurAnimations(minotaurAnimations);break;
            }
            if(game==GameKind.ONE)for(CombatWorld.Foe foe:combat.foes)if(foe.type==8){
                if(spiderAnimations==null){PcxImage image=PcxImage.decode(archive.read("Data/Creatures/boss_spider.pcx"),true);spiderAnimations=new AnmAnimations(archive.read("Data/Creatures/boss_spider.anm"),image.width,image.height);}
                combat.setSpiderAnimations(spiderAnimations);break;
            }
            if(game==GameKind.ONE)for(CombatWorld.Foe f:combat.foes)if(f.type==11){
                if(fireAnimations==null){PcxImage image=PcxImage.decode(archive.read("Data/Creatures/fire_elemental.pcx"),true);fireAnimations=new AnmAnimations(archive.read("Data/Creatures/fire_elemental.anm"),image.width,image.height);}
                combat.setFireAnimations(fireAnimations);break;
            }
            if(game==GameKind.ONE)for(CombatWorld.Foe f:combat.foes)if(f.type==12){
                if(lichAnimations==null){PcxImage image=PcxImage.decode(archive.read("Data/Creatures/lich.pcx"),true);lichAnimations=new AnmAnimations(archive.read("Data/Creatures/lich.anm"),image.width,image.height);}
                combat.setLichAnimations(lichAnimations);break;
            }
            if(game==GameKind.ONE)for(CombatWorld.Foe f:combat.foes)if(f.type==9){
                if(wormAnimations==null){PcxImage image=PcxImage.decode(archive.read("Data/Creatures/boss_worm.pcx"),true);wormAnimations=new AnmAnimations(archive.read("Data/Creatures/boss_worm.anm"),image.width,image.height);}
                combat.setWormAnimations(wormAnimations);break;
            }
            lifts = new LiftWorld(next);if (levelType.lifts == 0) lifts.lifts.clear(); // W-13: 0x414750
            combat.setLifts(lifts);
            combat.health = maxHealth();
            selected = index;
            bankedScore = 0;
            completed = false;
            environment = new EnvironmentWorld(next);
            combat.sounds = lifts.sounds = environment.sounds = host;
            door = new ExitDoor(next);
            climbing = false;
            heroX = level.spawnX * 64 + 32;
            heroFeet = level.spawnY * 64 + 49;
            vy = 0;
            keys = treasure = 0;
            paused = false;
            error = null;
            accumulator = 0;
            hitStun = chapterPicture = hintTicks = 0;
            frames = new HeroFrames();
            if (game == GameKind.TREASURES) frames.warriorPose = CombatWorld.poseTicks(false) - 1;
            resetInput();
            ground=false;rise=0;deathSaved=deathProcessed=false;
            combat.resetChapterEnergy(1,wizard);
            retryState=RetryState.capture(combat,wizard,3);
        } catch (IOException e) {
            error = e.getMessage();
            paused = true;
        }
    }

    public void advance() {
        int number = Integer.parseInt(levels.get(selected).replaceAll("[^0-9]", ""));
        // W-16, EXE 0x415510: the exit loads number+1; next == 51 shows the end screen. Bonus maps 1001.. chain the same way; after the last one
        // the EXE fails to load Level1006, prints "Error loading level" and closes the window (0x422a90). The port ends the run there instead.
        String nextName = String.format(Locale.ROOT, "Data/Levels/Level%04d.dat", number + 1);
        int next = levels.indexOf(nextName);
        if (number == game.lastMap || (number >= 1000 && next < 0)) { completed = true; paused = true; resetInput(); save(); return; }
        if (next < 0) { error = "Brak nastepnego poziomu"; paused = true; return; }
        int score = totalScore(), health = combat.health, spell = combat.selectedSpell;
        int[] energy = combat.energy.clone(), abilities = combat.abilityLevels.clone();
        boolean character = wizard;
        int carriedLives=retryState.lives,carriedThreshold=retryState.nextLifeScore;
        load(next);
        if (error == null) {
            bankedScore = score;
            combat.health = health;
            System.arraycopy(energy, 0, combat.energy, 0, 4);
            System.arraycopy(abilities, 0, combat.abilityLevels, 0, 4);
            combat.selectedSpell = spell;
            wizard = character;
            combat.resetChapterEnergy(number + 1, wizard);chapter(number + 1);
            retryState=RetryState.capture(combat,wizard,carriedLives,carriedThreshold);
            save();
        }
    }

    /** EXE41817c..418245: initialize map first, then apply the local password record. */
    private final DeveloperCodes codes=new DeveloperCodes();
    /** W-20, EXE 0x417d80: 0 all channels level 3 energy 100, 1 next map, 2 password record (0x417ef0), 3 one more life (entry copy and current). */
    /** T0x40af30: number of the world picture shown before a chapter begins, 0 for none; not after a lost life. */
    public int chapterPicture;
    private void chapter(int number){chapterPicture=game==GameKind.TREASURES&&number%20==1&&number<1000?number/20+1:0;}
    /** T0x40ba60: steps left of the line about choosing a weapon, 700 after the first orb and 210 after a later one. */
    public int hintTicks;
    public int typeCode(char c){
        int code=codes.type(c);
        if(code==0)for(int i=0;i<4;i++){combat.abilityLevels[i]=3;combat.energy[i]=100;}
        if(code==1)advance();
        if(code==2&&passwords!=null&&retryState!=null){lastPassword=passwords.create(Integer.parseInt(levels.get(selected).replaceAll("[^0-9]","")),retryState).password;writePasswords();}
        if(code==3&&retryState!=null)retryState.addLife();
        return code;
    }
    /** W-19, EXE 0x42f090 -> 0x411e90(type 1 or 7, map 1): 3 lives, next life at 50000, score 0; map 1 is a chapter start, so 0x412c70 gives the chosen hero one channel at level 1 with 25 energy. */
    public void startCampaign(boolean asWizard)throws IOException{
        int index=levels.indexOf("Data/Levels/Level0001.dat");if(index<0)throw new IOException("Brak poziomu 1");
        wizard=asWizard;load(index);if(error!=null)throw new IOException(error);
        wizard=asWizard;combat.health=maxHealth();combat.selectedSpell=wizard?0:1;retryState=RetryState.capture(combat,wizard,3);
        bankedScore=0;paused=false;resetInput();chapter(1);save();
    }
    public void startFromPassword(NativePasswordSlots.Slot slot)throws IOException{
        if(slot==null)throw new IOException("Nie znaleziono hasla w wybranym pliku");
        int index=slot.levelIndex(levels); // Validate before changing the current session.
        load(index);if(error!=null)throw new IOException(error);
        wizard=slot.wizard;combat.health=maxHealth();
        for(int channel=0;channel<4;channel++){combat.energy[channel]=slot.energy(channel);combat.abilityLevels[channel]=slot.ability(channel);}
        combat.selectedSpell=wizard?0:1;
        retryState=RetryState.capture(combat,wizard,slot.lives);
        bankedScore=0;paused=false;resetInput();
    }

    /** Original death return restores map-entry inventory while retaining all earned score. */
    public boolean retry(){
        if(combat==null||combat.health>0||retryState==null||!retryState.canRetry())return false;
        RetryState previous=retryState;int score=totalScore();int index=selected;
        load(index);if(error!=null)return false;
        previous.restoreInventory(combat);retryState=previous;wizard=previous.wizard;combat.health=maxHealth();bankedScore=score;
        save();return true;
    }
    public HeroFrames frames = new HeroFrames();
    private void finishDeath(){
        resetInput();
        frames.die(wizard);
        if(!deathProcessed){if(game==GameKind.TREASURES)host.sound(Sound.HEART); /* T0x408db4 */ combat.particles.vanish(heroX,heroFeet);retryState.terminalDeath=retryState.lives<=0;retryState.awardScoreLife(totalScore());deathProcessed=true;}
        if(!deathSaved){save();deathSaved=error==null;}
    }
    /** Exploring the maps must not replace the campaign checkpoint. */
    public boolean readOnly;

    public void save() {
        if (readOnly) return;
        if (level == null) return;
        RunState state = new RunState();
        state.levelName = levels.get(selected);
        state.digest = levelDigest;
        state.heroX = combat.health>0?heroX:Math.max(16,Math.min(level.width*64-16,heroX));
        state.heroFeet = combat.health>0?heroFeet:Math.max(49,Math.min(level.height*64+49,heroFeet));
        state.health = combat.health;
        state.keys = keys;
        state.treasure = treasure;
        state.kills = combat.kills;
        state.facing = facing;
        state.wizard = wizard;
        state.taken = new boolean[level.items.length];
        for (int i = 0; i < state.taken.length; i++) state.taken[i] = level.items[i].taken;
        state.abilityLevels = combat.abilityLevels.clone();
        state.selectedSpell = combat.selectedSpell;
        state.energyClock = combat.energyClock;
        state.energy = combat.energy.clone();
        state.captureFoes(combat);
        state.captureCombat(combat);
        state.captureLifts(lifts);
        state.doorProgress = door.progress;
        state.environment = environment.snapshot();
        state.immunity = combat.immunity;
        state.webbed = combat.webbed;
        state.climbing = climbing;
        state.ground = ground;
        state.rise = rise;
        state.hitStun = hitStun;
        state.bankedScore = bankedScore;
        state.completed = completed;
        state.retryState=retryState.bytes();
        try { state.write(saveFile); } catch (IOException e) { error = "Nie udalo sie zapisac: " + e.getMessage(); }
    }

    public void restore() throws IOException {
        RunState state = RunState.read(saveFile);
        int index = levels.indexOf(state.levelName);
        if (index < 0) throw new IOException("Brak zapisanej mapy");
        load(index);
        if (error != null) throw new IOException(error);
        state.validate(levels.get(selected), levelDigest, level, combat);
        state.restoreLifts(lifts);
        heroX = state.heroX;
        heroFeet = state.heroFeet;
        vy = 0;
        facing = state.facing;
        wizard = state.wizard;
        keys = state.keys;
        treasure = state.treasure;
        combat.health = state.health;
        combat.kills = state.kills;
        combat.immunity = state.immunity;
        combat.webbed = state.webbed;
        door.progress = state.doorProgress;
        environment.restore(state.environment);
        bankedScore = state.bankedScore;
        completed = state.completed;
        if (state.motionSaved) { climbing = state.climbing; ground = state.ground; rise = state.rise; hitStun = state.hitStun; }
        else climbing = level.ladder((int) heroX / 64, (int) (heroFeet - 24) / 64);
        for (int i = 0; i < state.taken.length; i++) level.items[i].taken = state.taken[i];
        state.restoreFoes(combat);
        state.restoreCombat(combat);
        System.arraycopy(state.energy, 0, combat.energy, 0, 4);
        combat.energyClock = state.energyClock;
        System.arraycopy(state.abilityLevels, 0, combat.abilityLevels, 0, 4);
        combat.selectedSpell = state.selectedSpell;
        retryState=state.retryState.length==0?RetryState.capture(combat,wizard,3):RetryState.read(state.retryState);
        if(state.retryState.length!=RetryState.BYTES)retryState.migrateRewardThreshold(totalScore());
        deathSaved=deathProcessed=combat.health<=0;
        paused = true;
    }

    /** Consumes real elapsed time; long frames are capped so a stall cannot cause a burst of steps. */
    public void tick(float elapsed) {
        accumulator += Math.min(MAX_FRAME, elapsed) * speed;
        while (accumulator >= STEP) {
            accumulator -= STEP;
            step();
        }
    }

    /** V-02, PORT: 75 steps meet a 60 Hz screen, so pictures are drawn between the last two steps. Only for drawing; never saved. */
    private float shownX = Float.NaN, shownFeet;
    private void rememberPositions() {
        shownX = heroX; shownFeet = heroFeet;
        if (combat == null) return;
        for (int i = 0; i < combat.foes.size(); i++) { CombatWorld.Foe f = combat.foes.get(i); f.shownX = f.x; f.shownY = f.y; }
        for (int i = 0; i < combat.bolts.size(); i++) { CombatWorld.Bolt b = combat.bolts.get(i); b.shownX = b.x; b.shownY = b.y; }
        if (lifts != null) for (int i = 0; i < lifts.lifts.size(); i++) { LiftWorld.Lift l = lifts.lifts.get(i); l.shownX = l.x; l.shownY = l.y; }
    }
    /** What to add to the current coordinate; a jump of more than 48 px (door, teleport, return) is not smoothed. */
    public float between(float before, float now) {
        float back = before - now;
        return Float.isNaN(back) || Math.abs(back) > 48 ? 0 : back * (1 - Math.min(1, accumulator / STEP));
    }
    public float shiftX() { return between(shownX, heroX); }
    public float shiftY() { return Float.isNaN(shownX) ? 0 : between(shownFeet, heroFeet); }

    /** Runs one fixed simulation step. */
    public void step() {
        rememberPositions();
        float dt = STEP;
        if ((paused || choosing) && level != null) combat.particles.update(); // 0x415510: a paused game still moves its particles
        if (paused || choosing || overview || completed || level == null) return;
        time += dt;if(hintTicks>0)hintTicks--;
        combat.particles.update();
        combat.particles.ambient(level, combat.viewportX, combat.viewportY, combat.viewportWidth, combat.viewportHeight);
        float startX = heroX, startFeet = heroFeet;
        int attacksBefore = combat.attacks;
        if (combat.health <= 0) { finishDeath(); return; }
        for (LiftWorld.Lift lift : lifts.lifts) { lift.heroWidth = heroWidth(); lift.heroHeight = game.heroHeight; }
        lifts.view(combat.viewportX, combat.viewportY, combat.viewportWidth, combat.viewportHeight);
        lifts.update(dt, heroX, heroFeet);
        lifts.smoke(combat.particles);
        combat.regenerateEnergy(dt, wizard);
        int contactHealthBefore = combat.health;
        combat.beginHeroStep(dt, heroX, heroFeet, wizard);
        if(combat.health<contactHealthBefore&&combat.health>0)startHitReaction();
        if(combat.health<=0){finishDeath();return;}
        // 0x40a360: a web (+0x48) skips the state update altogether.
        if (combat.webbed <= 0) act(); else vy = 0;
        frames.step(wizard, climbing ? heroX != startX || heroFeet != startFeet : (left || right) && (game == GameKind.TREASURES ? !frames.attacking() : wizard || !fire), combat.attacks != attacksBefore);
        jump = false;
        combat.viewportX = Math.max(0, Math.min(level.width * 64 - 960, left() - 450));
        combat.viewportY = Math.max(0, Math.min(level.height * 64 - 540, top() - 240));
        combat.viewportWidth = 960;
        if (combat.shield) {
            if (wizard) combat.particles.aura(heroX, heroFeet); else combat.particles.waterShield(heroX, heroFeet, facing, heroX - startX);
        }
        int healthBefore = combat.health;
        collectItems(true); // Item20 must freeze foes during the collection step.
        combat.updateWorld(dt, heroX, heroFeet);
        if (combat.health < healthBefore && combat.health > 0) startHitReaction();
        environment.update(dt, left(), top(), combat, wizard);
        if (combat.health <= 0) { finishDeath(); return; }
        collectItems(false);
        retryState.awardScoreLife(totalScore());
        // EXE416fe1..41700e checks the map number, not a periodic ten-tick clock.
        if (game.bossMap(combat.levelNumber) && combat.bossHealth() <= 0 && door.progress < 0) { door.unlock(); host.sound(Sound.DOOR); }
        if (door.update(dt, keys, centerX(), feetY(), ground)) advance();
        else if (door.started) host.sound(Sound.DOOR);
    }

    /** Floor probe from 0x415ce0: outside the map, type 1, or platform flag 0x20. */
    private boolean floor(int column, int row) {
        if (column < 0 || row < 0 || column >= level.width || row >= level.height) return true;
        int[] cell = level.cell(column, row);
        return cell[0] == 1 || (cell[5] & 0x20) != 0 || (wizard && combat.shield && (cell[5] & 0x400) != 0); // 0x415ce0: the first hero's shield walks on lava
    }

    private boolean free(int column, int row) {
        return column >= 0 && row >= 0 && column < level.width && row < level.height && level.cell(column, row)[0] == 0;
    }

    /** Side probe from 0x415980/0x415ae0: feet, middle and head at 3/8 of the width from the center. */
    private boolean sideFree(float dx) {
        for (LiftWorld.Lift lift : lifts.lifts) if (lift.blocksSide(centerX(), feetY(), facing)) return false;
        int column = (int) Math.floor((centerX() + dx + Math.signum(dx) * (heroWidth() * 3 / 8)) / 64), feet = (int) feetY();
        return free(column, Math.floorDiv(feet, 64)) && free(column, Math.floorDiv(feet - game.heroHeight / 2, 64)) && free(column, Math.floorDiv(feet - game.heroHeight, 64));
    }

    /** Hit state 5: 20 steps for the first hero (0x40b490, 0x40b5b0), 10 for the second (0x40d420, 0x40d610). Off a ladder the hero faces right. */
    public void startHitReaction() {
        hitStun = wizard ? HIT_STEPS : HIT_STEPS / 2;
        if (climbing) facing = 1;
        climbing = ground = false;
        rise = 0;
    }

    /** Hit state 0x40b620: pushed 5 px per step against the facing direction; the last step only starts the fall and 150 steps of immunity. */
    private void knockBack() {
        vy = 0;
        if (--hitStun == 0) { combat.immunity = OriginalClock.seconds(150); return; }
        sideStep(-facing * HIT_PUSH);
    }

    private boolean sideStep(int dx) {
        if (!sideFree(dx)) return false;
        heroX = Math.max(16, Math.min(level.width * 64 - 16, heroX + dx));
        return true;
    }

    private boolean ladderAt(int column, int pixelY) { return level.ladder(column, Math.floorDiv(pixelY, 64)); }

    /** Ladder state 2 from 0x40ab6d: no gravity or jump; up, then down, then sideways, in that priority. */
    private void climbStep() {
        int column = (int) Math.floor(centerX() / 64), feet = (int) feetY();
        boolean water = environment.water;
        int side = water ? WATER_SPEED : WALK_SPEED;
        vy = 0;
        if (up) {
            if (ladderAt(column, feet - CLIMB_SPEED)) { heroFeet = Math.max(49, heroFeet - CLIMB_SPEED); heroX = column * 64 + 32; host.sound(Sound.CLIMB); }
            else { climbing = false; facing = 1; heroFeet = Math.max(49, Math.floorDiv(feet + 1, 64) * 64 - 1); ground = true; } // 0x415e20
        } else if (down) {
            if (ladderAt(column, feet + CLIMB_SPEED)) { heroFeet += CLIMB_SPEED; heroX = column * 64 + 32; host.sound(Sound.CLIMB); }
        } else if (right || left) {
            int dx = right ? side : -side;
            if (sideFree(dx)) { facing = right ? 1 : -1; sideStep(dx); climbing = false; ground = true; } // state 0
        }
    }

    /** Hero state switch 0x40a360 / 0x40c170. The state is held in hitStun (5), climbing (2), ground (0), rise (1); none of them means falling (3). */
    private void act() {
        if (hitStun > 0) knockBack();
        else if (climbing) climbStep();
        else if (ground) groundStep();
        else if (rise > 0) riseStep();
        else fallStep();
    }

    /** 0x40af10 / 0x40d680, called by the ground, rise and fall states only. Returns true while the button is down. */
    private boolean cast() {
        if (fire) combat.attack(left(), top(), facing, wizard);
        return fire;
    }

    /** 0x415e60 with argument 0: within 4 px of a deck the feet snap to it and a horizontal lift carries the hero without a wall probe. */
    private boolean board(LiftWorld.Lift lift) {
        heroFeet = Math.max(49, lift.floor() - 1);
        if (lift.type == 1) heroX = Math.max(16, Math.min(level.width * 64 - 16, heroX + lift.x - lift.previousX));
        return true;
    }
    private boolean onDeck() {
        onLift = false;
        for (LiftWorld.Lift lift : lifts.lifts) if (lift.supports(centerX(), feetY())) return onLift = board(lift);
        return false;
    }

    /** 0x415ce0: either point at centre +/- width/8 one pixel below the feet. */
    private boolean onFloor() {
        int row = Math.floorDiv((int) feetY() + 1, 64), reach = heroWidth() / 8;
        return floor((int) Math.floor((centerX() + reach) / 64), row) || floor((int) Math.floor((centerX() - reach) / 64), row);
    }

    /** 0x4158f0. */
    private boolean ladder(int offset) { return ladderAt((int) Math.floor(centerX() / 64), (int) feetY() + offset); }

    private void grabLadder(int dy) {
        heroX = (int) Math.floor(centerX() / 64) * 64 + 32;
        heroFeet = Math.max(49, heroFeet + dy);
        climbing = true;
        ground = false;
    }

    /** T0x41dc30, T0x41ede0: the pictures marked StepRight and StepLeft in creature.ini, 40 ms each of 16, one picture later for the second hero. */
    private Sound footstep() {
        if (game == GameKind.ONE) return Sound.WALK;
        int picture = (int) (time * 1000) / 40 % 16 - (wizard ? 6 : 7);
        return picture == 0 ? Sound.WALK : picture == 8 ? Sound.WALK_LEFT : null;
    }
    /** State 0, 0x40a5d0 / 0x40c430: a ladder one pixel below the feet also supports the hero. */
    private void groundStep() {
        vy = 0;
        boolean deck = onDeck(), solid = onFloor();
        if (!deck && !solid && !ladder(1)) { ground = false; return; }
        boolean attacking = cast(), water = environment.water;
        boolean held = game == GameKind.TREASURES && frames.attacking(); // T0x41dc30, T0x41ede0: flag 2 stops both heroes, not the button
        if (attacking && !wizard && game == GameKind.ONE) return; // 0x40c430: the second hero stands still while the attack button is down
        if (right || left) {
            int before = facing;
            facing = right ? 1 : -1;
            if (facing == before && !held && sideStep(facing * (water ? WATER_SPEED : WALK_SPEED))) { Sound step = footstep(); if (step != null) host.sound(step); } // turning takes a step of its own
        }
        if (up && ladder(-64) && ladder(-CLIMB_SPEED)) grabLadder(-CLIMB_SPEED);
        // Holding the button jumps again on landing; a ladder overhead takes it, a lift blocks it unless "Jump in lift" is set.
        if ((jump || jumpHeld) && !ladder(-64) && (solid || deck || ladder(1)) && !(onLift && !levelType.jumpInLift)) {
            climbing = ground = false;
            rise = !wizard && water && combat.shield ? JUMP_HEIGHT * 3 : JUMP_HEIGHT; // 0x40c430
        }
        if (down && ladder(CLIMB_SPEED)) { rise = 0; grabLadder(CLIMB_SPEED); }
    }

    /** State 1, 0x40aa00 / 0x40c8b0. */
    private void riseStep() {
        cast();
        boolean water = environment.water;
        int vertical = game.airSpeed(wizard, water), side = game.riseSide(wizard, water), probe = game.riseProbe(wizard, water);
        boolean blocked = !jumpHeld || !free((int) Math.floor(centerX() / 64), Math.floorDiv((int) feetY() - game.heroHeight, 64));
        // 0x415e60 with argument 1: a vertical cabin stops the head, a horizontal deck takes the feet.
        if (!blocked) for (LiftWorld.Lift lift : lifts.lifts) {
            if (lift.type == 2 ? lift.blocksRise(centerX(), feetY()) : lift.supports(centerX(), feetY()) && board(lift)) { blocked = true; break; }
        }
        if (blocked) { rise = 0; vy = 0; return; }
        vy = -vertical * OriginalClock.HZ;
        heroFeet = Math.max(49, heroFeet - vertical);
        rise = Math.max(0, rise - vertical);
        if ((right || left) && sideFree(right ? probe : -probe)) { heroX = Math.max(16, Math.min(level.width * 64 - 16, heroX + (right ? side : -side))); facing = right ? 1 : -1; }
    }

    /** State 3, 0x40adf0 / 0x40cca0: the landing step has no sideways movement. */
    private void fallStep() {
        cast();
        boolean water = environment.water;
        int vertical = game.airSpeed(wizard, water);
        vy = vertical * OriginalClock.HZ;
        heroFeet += vertical;
        if (onFloor()) { heroFeet = Math.floorDiv((int) heroFeet + 1, 64) * 64 - 1; ground = true; vy = 0; }
        else if (onDeck()) { ground = true; vy = 0; }
        else if (right || left) {
            facing = right ? 1 : -1;
            sideStep(facing * (water ? WATER_SPEED : WALK_SPEED));
        }
        heroFeet = Math.max(49, Math.min(level.height * 64 - 1, heroFeet));
    }

    private void collectItems(boolean freezeOnly) {
        for (OriginalLevel.Item item : level.items) {
            if ((item.type==20)!=freezeOnly) continue;
            if (item.taken || !ItemRules.inReach(item.x, item.y, heroX, heroFeet, heroWidth(), game.heroHeight) || !game.itemSupported(item.type)) continue;
            item.taken = true;
            treasure++;
            if(item.type==51&&retryState.lives<Integer.MAX_VALUE)retryState.lives++;
            if(item.type==51&&game==GameKind.TREASURES)combat.health=maxHealth(); // T0x40ba60
            if(ItemRules.equipmentSlot(item.type)==0x1b)equipment1b=item.type;else if(ItemRules.equipmentSlot(item.type)==0x1a)equipment1a=item.type;
            // W-04, 0x4162b0 case 0x22 -> 0x417ef0: item 34 writes a password record from the map-entry copy.
            if(item.type==34&&passwords!=null&&retryState!=null){NativePasswordSlots.Slot made=passwords.create(Integer.parseInt(levels.get(selected).replaceAll("[^0-9]","")),retryState);lastPassword=made.password;writePasswords();}
            if (item.type >= 41 && item.type <= 43) keys |= 1 << (item.type - 41);
            if(ItemRules.freezeTicks(item.type)>0)combat.foeFreezeTicks=ItemRules.freezeTicks(item.type);
            if (game == GameKind.TREASURES && ItemRules.powerOrbChannel(item.type) >= 0) { int known = 0; for (int rank : combat.abilityLevels) known += rank; hintTicks = known == 1 ? 700 : 210; }
            combat.collectPowerOrb(item.type);
            combat.replenishEnergy(item.type);
            combat.health = Math.min(maxHealth(), combat.health + ItemRules.healing(item.type));
            if (ItemRules.healing(item.type) > 0) environment.remainder = 0;
            if (ItemRules.protectionTicks(item.type) > 0) combat.immunity = Math.max(combat.immunity, OriginalClock.seconds(ItemRules.protectionTicks(item.type)));
            Sound picked = Sound.item(game, item.type, game == GameKind.ONE ? 0 : CombatWorld.randomBelow(3));
            if (picked != null) host.sound(picked);
        }
    }
}
