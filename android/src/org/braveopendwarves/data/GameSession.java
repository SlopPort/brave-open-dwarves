package org.braveopendwarves.data;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

/** Android-free game state and rules. Advances in fixed steps at the nominal original rate. */
public final class GameSession {
    /** Platform services needed by the rules. */
    public interface Host {
        /** Prepares resources for a level before it becomes current; a failure leaves the old level active. */
        void prepareLevel(OriginalLevel next) throws IOException;
        void itemCollected(int type);
        void doorSound();
    }

    public static final float STEP = 1f / OriginalClock.HZ;
    private static final float MAX_FRAME = .05f;
    /** Pixels per original step; jump height is a pixel budget set at 0x40a920. */
    public static final int WALK_SPEED = 3, AIR_SPEED = 4, WATER_SPEED = 2, CLIMB_SPEED = 2, JUMP_HEIGHT = 120;
    /** Hero collision size from 0x40a300/0x40a330. */
    public static final int HERO_WIDTH = 70, HERO_HEIGHT = 75;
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
    private AnmAnimations minotaurAnimations,spiderAnimations,fireAnimations,lichAnimations,wormAnimations;
    private final File saveFile;
    private final Host host;
    private float accumulator;

    public final ArrayList<String> levels = new ArrayList<String>();
    public OriginalLevel level;
    public CombatWorld combat;
    public RetryState retryState;
    private boolean deathSaved,deathProcessed;
    public LiftWorld lifts;
    public ExitDoor door;
    public EnvironmentWorld environment;
    public int selected, keys, treasure, facing = 1, bankedScore;
    public boolean wizard = true, ground, paused, overview, completed;
    public boolean left, right, up, down, jump, fire, climbing;
    /** F-02: hero centre x and feet y, the EXE actor coordinates +0x10/+0x14 (feet = top + 49 in the port box). */
    public float heroX, heroFeet, vy, time;
    public String error, levelDigest;

    public GameSession(GogArchive archive, File saveFile, Host host) throws IOException {
        this.archive = archive;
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
    public float left() { return heroX - 16; }
    public float top() { return heroFeet - 49; }

    public int totalScore() { return (int) Math.min(100000000L, (long) bankedScore + ItemRules.score(level) + combat.defeatScore); }

    public void resetInput() { left = right = up = down = jump = jumpHeld = fire = false; }

    public void load(int index) {
        try {
            byte[] bytes = archive.read(levels.get(index));
            OriginalLevel next = new OriginalLevel(bytes);
            host.prepareLevel(next);
            level = next;
            levelType = LevelType.read(archive, next.theme); // W-13
            levelDigest = RunState.digest(bytes);
            combat = new CombatWorld(next, Integer.parseInt(levels.get(index).replaceAll("[^0-9]", "")));
            for(CombatWorld.Foe foe:combat.foes)if(foe.type==10){
                if(minotaurAnimations==null){PcxImage image=PcxImage.decode(archive.read("Data/Creatures/boss_mino.pcx"),true);minotaurAnimations=new AnmAnimations(archive.read("Data/Creatures/boss_mino.anm"),image.width,image.height);}
                combat.setMinotaurAnimations(minotaurAnimations);break;
            }
            for(CombatWorld.Foe foe:combat.foes)if(foe.type==8){
                if(spiderAnimations==null){PcxImage image=PcxImage.decode(archive.read("Data/Creatures/boss_spider.pcx"),true);spiderAnimations=new AnmAnimations(archive.read("Data/Creatures/boss_spider.anm"),image.width,image.height);}
                combat.setSpiderAnimations(spiderAnimations);break;
            }
            for(CombatWorld.Foe f:combat.foes)if(f.type==11){
                if(fireAnimations==null){PcxImage image=PcxImage.decode(archive.read("Data/Creatures/fire_elemental.pcx"),true);fireAnimations=new AnmAnimations(archive.read("Data/Creatures/fire_elemental.anm"),image.width,image.height);}
                combat.setFireAnimations(fireAnimations);break;
            }
            for(CombatWorld.Foe f:combat.foes)if(f.type==12){
                if(lichAnimations==null){PcxImage image=PcxImage.decode(archive.read("Data/Creatures/lich.pcx"),true);lichAnimations=new AnmAnimations(archive.read("Data/Creatures/lich.anm"),image.width,image.height);}
                combat.setLichAnimations(lichAnimations);break;
            }
            for(CombatWorld.Foe f:combat.foes)if(f.type==9){
                if(wormAnimations==null){PcxImage image=PcxImage.decode(archive.read("Data/Creatures/boss_worm.pcx"),true);wormAnimations=new AnmAnimations(archive.read("Data/Creatures/boss_worm.anm"),image.width,image.height);}
                combat.setWormAnimations(wormAnimations);break;
            }
            lifts = new LiftWorld(next);if (levelType.lifts == 0) lifts.lifts.clear(); // W-13: 0x414750
            combat.setLifts(lifts);
            selected = index;
            bankedScore = 0;
            completed = false;
            environment = new EnvironmentWorld(next);
            door = new ExitDoor(next);
            climbing = false;
            heroX = level.spawnX * 64 + 32;
            heroFeet = level.spawnY * 64 + 49;
            vy = 0;
            keys = treasure = 0;
            paused = false;
            error = null;
            accumulator = 0;
            hitStun = 0;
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
        if (number == 50 || (number >= 1000 && next < 0)) { completed = true; paused = true; resetInput(); save(); return; }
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
            combat.resetChapterEnergy(number + 1, wizard);
            retryState=RetryState.capture(combat,wizard,carriedLives,carriedThreshold);
            save();
        }
    }

    /** EXE41817c..418245: initialize map first, then apply the local password record. */
    private final DeveloperCodes codes=new DeveloperCodes();
    /** W-20, EXE 0x417d80: 0 all channels level 3 energy 100, 1 next map, 2 password record (0x417ef0), 3 one more life (entry copy and current). */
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
        wizard=asWizard;combat.selectedSpell=wizard?0:1;retryState=RetryState.capture(combat,wizard,3);
        bankedScore=0;paused=false;resetInput();save();
    }
    public void startFromPassword(NativePasswordSlots.Slot slot)throws IOException{
        if(slot==null)throw new IOException("Nie znaleziono hasla w wybranym pliku");
        int index=slot.levelIndex(levels); // Validate before changing the current session.
        load(index);if(error!=null)throw new IOException(error);
        wizard=slot.wizard;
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
        previous.restoreInventory(combat);retryState=previous;wizard=previous.wizard;bankedScore=score;
        save();return true;
    }
    private void finishDeath(){
        resetInput();
        if(!deathProcessed){retryState.terminalDeath=retryState.lives<=0;retryState.awardScoreLife(totalScore());deathProcessed=true;}
        if(!deathSaved){save();deathSaved=error==null;}
    }
    public void save() {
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
        accumulator += Math.min(MAX_FRAME, elapsed);
        while (accumulator >= STEP) {
            accumulator -= STEP;
            step();
        }
    }

    /** Runs one fixed simulation step. */
    public void step() {
        float dt = STEP;
        if (paused || overview || completed || level == null) return;
        time += dt;
        if (combat.health <= 0) { finishDeath(); return; }
        LiftWorld.Lift passenger = null;
        if (vy >= 0) for (LiftWorld.Lift lift : lifts.lifts) if (lift.supports(centerX(), feetY())) { passenger = lift; break; }
        onLift = passenger != null;
        lifts.update(dt, heroX, heroFeet);
        // 0x416002: feet snap to the deck; a horizontal lift carries x without any wall probe.
        if (passenger != null) {
            if (passenger.type == 1) heroX = Math.max(16, Math.min(level.width * 64 - 16, heroX + passenger.x - passenger.previousX));
            heroFeet = Math.max(49, passenger.floor() - 1);
            ground = true;
        }
        combat.regenerateEnergy(dt, wizard);
        int contactHealthBefore = combat.health;
        combat.beginHeroStep(dt, heroX, heroFeet, wizard);
        if(combat.health<contactHealthBefore&&combat.health>0)startHitReaction();
        if(combat.health<=0){finishDeath();return;}
        if (hitStun > 0) knockBack();
        else if (combat.webbed <= 0) move(dt);
        else { vy = 0; jump = false; }
        if (fire) combat.attack(left(), top(), facing, wizard);
        combat.viewportX = Math.max(0, Math.min(level.width * 64 - 960, left() - 450));
        combat.viewportY = Math.max(0, Math.min(level.height * 64 - 420, top() - 180));
        combat.viewportWidth = 960;
        int healthBefore = combat.health;
        collectItems(true); // Item20 must freeze foes during the collection step.
        combat.updateWorld(dt, heroX, heroFeet);
        if (combat.health < healthBefore && combat.health > 0) startHitReaction();
        environment.update(dt, left(), top(), combat);
        if (combat.health <= 0) { finishDeath(); return; }
        collectItems(false);
        retryState.awardScoreLife(totalScore());
        // EXE416fe1..41700e checks the map number, not a periodic ten-tick clock.
        if (combat.levelNumber % 10 == 0 && combat.bossHealth() <= 0 && door.progress < 0) { door.unlock(); host.doorSound(); }
        if (door.update(dt, keys, centerX(), feetY(), ground)) advance();
        else if (door.started) host.doorSound();
    }

    /** Floor probe from 0x415ce0: outside the map, type 1, or platform flag 0x20. */
    private boolean floor(int column, int row) {
        if (column < 0 || row < 0 || column >= level.width || row >= level.height) return true;
        int[] cell = level.cell(column, row);
        return cell[0] == 1 || (cell[5] & 0x20) != 0;
    }

    private boolean free(int column, int row) {
        return column >= 0 && row >= 0 && column < level.width && row < level.height && level.cell(column, row)[0] == 0;
    }

    /** Side probe from 0x415980/0x415ae0: feet, middle and head at 3/8 of the width from the center. */
    private boolean sideFree(float dx) {
        for (LiftWorld.Lift lift : lifts.lifts) if (lift.blocksSide(centerX(), feetY(), facing)) return false;
        int column = (int) Math.floor((centerX() + dx + Math.signum(dx) * (HERO_WIDTH * 3 / 8)) / 64), feet = (int) feetY();
        return free(column, Math.floorDiv(feet, 64)) && free(column, Math.floorDiv(feet - HERO_HEIGHT / 2, 64)) && free(column, Math.floorDiv(feet - HERO_HEIGHT, 64));
    }

    /** Enters the original hit state 5 (0x40b545): no control for 20 steps. */
    public void startHitReaction() { hitStun = HIT_STEPS; }

    /** Hit state update from 0x40b620: pushed 5 px per step against the facing direction. */
    private void knockBack() {
        hitStun--;
        vy = 0;
        rise = 0;
        jump = false;
        climbing = false;
        ground = false;
        float dx = -facing * HIT_PUSH;
        if (sideFree(dx)) heroX = Math.max(16, Math.min(level.width * 64 - 16, heroX + dx));
    }

    private boolean ladderAt(int column, int pixelY) { return level.ladder(column, Math.floorDiv(pixelY, 64)); }

    /** Ladder state 2 from 0x40ab6d: no gravity or jump; up, then down, then sideways, in that priority. */
    private void climbStep() {
        int column = (int) Math.floor(centerX() / 64), feet = (int) feetY();
        boolean water = environment.water;
        int side = water ? WATER_SPEED : WALK_SPEED;
        jump = false;
        vy = 0;
        rise = 0;
        ground = false;
        if (up) {
            if (ladderAt(column, feet - CLIMB_SPEED)) { heroFeet = Math.max(49, heroFeet - CLIMB_SPEED); heroX = column * 64 + 32; }
            else { climbing = false; facing = 1; heroFeet = Math.max(49, Math.floorDiv(feet + 1, 64) * 64 - 1); ground = true; } // 0x415e20
        } else if (down) {
            if (ladderAt(column, feet + CLIMB_SPEED)) { heroFeet += CLIMB_SPEED; heroX = column * 64 + 32; }
        } else if (right || left) {
            int dx = right ? side : -side;
            facing = right ? 1 : -1;
            if (sideFree(dx)) { heroX = Math.max(16, Math.min(level.width * 64 - 16, heroX + dx)); climbing = false; }
        }
    }

    private void move(float dt) {
        if (climbing) { climbStep(); return; }
        // Grabbing happens only from the ground state: up needs the ladder at feet-64 and feet-2 (0x40a7f1), down at feet+2 (0x40a956).
        int ladderColumn = (int) Math.floor(centerX() / 64), feet = (int) feetY();
        boolean grabUp = ground && up && ladderAt(ladderColumn, feet - 64) && ladderAt(ladderColumn, feet - 2);
        boolean grabDown = ground && !grabUp && down && ladderAt(ladderColumn, feet + 2);
        if (grabUp || grabDown) {
            heroFeet = Math.max(49, heroFeet + (grabUp ? -CLIMB_SPEED : CLIMB_SPEED));
            heroX = ladderColumn * 64 + 32;
            climbing = true;
            ground = false;
            jump = false;
            vy = 0;
            rise = 0;
            return;
        }
        // Original movement is constant pixels per step: 0x40a6ed walk, 0x40aa56 rise, 0x40ae12 fall.
        boolean water = environment.water;
        float walk = (water ? WATER_SPEED : WALK_SPEED) * OriginalClock.HZ, vertical = (water ? WATER_SPEED : AIR_SPEED) * OriginalClock.HZ;
        float vx = right ? walk : left ? -walk : 0;
        if (vx != 0) facing = vx > 0 ? 1 : -1;
        // Holding the button jumps again on landing (0x40a8b0).
        // 0x40a8d9: a ladder overhead takes the button; 0x40a8fa: a lift blocks jumping unless the Jump in lift option is set.
        if ((jump || jumpHeld) && ground && !ladderAt(ladderColumn, feet - 64) && !(onLift && !levelType.jumpInLift)) { rise = JUMP_HEIGHT; ground = false; }
        jump = false;
        if (!jumpHeld) rise = 0;
        // The second hero moves faster while rising (0x40c95e..0x40c9c4).
        if (!wizard && rise > 0 && vx != 0) vx = Math.signum(vx) * (water ? 3 : 4) * OriginalClock.HZ;
        float nx = heroX + vx * dt;
        if (vx != 0 && !sideFree(vx * dt)) nx = heroX;
        if (rise > 0 && !free((int) Math.floor(centerX() / 64), Math.floorDiv((int) feetY() - HERO_HEIGHT, 64))) rise = 0;
        if (rise > 0) for (LiftWorld.Lift lift : lifts.lifts) if (lift.blocksRise(centerX(), feetY())) rise = 0;
        heroX = Math.max(16, Math.min(level.width * 64 - 16, nx));
        if (rise > 0) { vy = -vertical; rise -= vertical * dt; }
        else vy = vertical;
        float ny = heroFeet + vy * dt;
        ground = false;
        if (vy >= 0) {
            int r = (int) ((ny + 1) / 64), reach = HERO_WIDTH / 8;
            int leftColumn = (int) Math.floor((centerX() - reach) / 64), rightColumn = (int) Math.floor((centerX() + reach) / 64);
            if (floor(leftColumn, r) || floor(rightColumn, r)) { ny = r * 64 - 1; vy = 0; ground = true; }
        }
        if (vy >= 0) for (LiftWorld.Lift lift : lifts.lifts) {
            float floor = lift.floor();
            if (lift.supports(centerX(), ny)) { ny = floor - 1; vy = 0; ground = true; }
        }
        heroFeet = Math.max(49, Math.min(level.height * 64 - 1, ny));
    }

    private void collectItems(boolean freezeOnly) {
        for (OriginalLevel.Item item : level.items) {
            if ((item.type==20)!=freezeOnly) continue;
            if (item.taken || Math.abs(item.x - heroX) >= 25 || Math.abs(item.y - (heroFeet - 24)) >= 35 || !ItemRules.supported(item.type)) continue;
            item.taken = true;
            treasure++;
            if(item.type==51&&retryState.lives<Integer.MAX_VALUE)retryState.lives++;
            if(ItemRules.equipmentSlot(item.type)==0x1b)equipment1b=item.type;else if(ItemRules.equipmentSlot(item.type)==0x1a)equipment1a=item.type;
            // W-04, 0x4162b0 case 0x22 -> 0x417ef0: item 34 writes a password record from the map-entry copy.
            if(item.type==34&&passwords!=null&&retryState!=null){NativePasswordSlots.Slot made=passwords.create(Integer.parseInt(levels.get(selected).replaceAll("[^0-9]","")),retryState);lastPassword=made.password;writePasswords();}
            if (item.type >= 41 && item.type <= 43) keys |= 1 << (item.type - 41);
            if(ItemRules.freezeTicks(item.type)>0)combat.foeFreezeTicks=ItemRules.freezeTicks(item.type);
            combat.collectPowerOrb(item.type);
            combat.replenishEnergy(item.type);
            combat.health = Math.min(20, combat.health + ItemRules.healing(item.type));
            if (ItemRules.healing(item.type) > 0) environment.remainder = 0;
            if (ItemRules.protectionTicks(item.type) > 0) combat.immunity = Math.max(combat.immunity, OriginalClock.seconds(ItemRules.protectionTicks(item.type)));
            host.itemCollected(item.type);
        }
    }
}
