package org.braveopendwarves.data;
import java.io.*;
import java.security.*;
import java.util.*;

/** Private engine checkpoint, bound to the exact original level bytes. */
public final class RunState {
    public String levelName,digest;
    /** F-04: hero centre x and feet y (v28); versions 1..27 stored the top-left of the 32x50 box and are converted on read. */
    public float heroX,heroFeet;
    public float doorProgress=-1;
    public float immunity,webbed,energyClock;
    /** Version16: modulo-four contact shield clock. Older checkpoints start at zero. */
    public float contactClock;
    /** Version25: global item20 freeze timer; older checkpoints default to zero. */
    public float foeFreezeTicks;
    public float[] environment={0,0,128,0};
    public int[] energy={25,0,0,0};
    public int[] abilityLevels={1,0,0,0};
    public boolean motionSaved,climbing,ground;
    public float rise;
    public int hitStun;
    public int selectedSpell;
    public int bankedScore;
    /** Version17: points earned by defeats on the current map; older saves default to zero. */
    public int defeatScore;
    public boolean completed;
    private boolean legacyHealth,deadAllowed;
    public byte[] retryState=new byte[0];
    public int health,keys,treasure,kills,facing;
    public boolean wizard;
    public boolean[] taken;
    public float[] foeX,foeY;
    public int[] foeHp,foeDirection;
    /** Version18: selected minotaur ANM; version19 extends the same byte to spider ANM. */
    public int[] foeAnimation;
    /** Version20: persistent actor contact flag, including the last inactive-state boundary. */
    public int[] foeContact;
    public float[][] foeMotion;
    /** Version 15: respawn, hidden, asleep, hung, climbing, flap, pause and animation clock of each foe. */
    public float[][] foeAi;
    public static final int FOE_AI_FIELDS=8;
    public float[][] liftState=new float[0][];
    public float[] combatTimers;
    public float[][] bolts=new float[0][];
    public void captureCombat(CombatWorld world){combatTimers=world.saveTimers();bolts=world.saveBolts();contactClock=world.contactClock;defeatScore=world.defeatScore;foeFreezeTicks=world.foeFreezeTicks;}
    public void restoreCombat(CombatWorld world){if(combatTimers!=null)world.loadTimers(combatTimers);world.loadBolts(bolts);world.contactClock=contactClock;world.defeatScore=defeatScore;world.foeFreezeTicks=foeFreezeTicks;}
    public void captureFoes(CombatWorld world){
        int n=world.foes.size();foeX=new float[n];foeY=new float[n];foeHp=new int[n];foeDirection=new int[n];foeAnimation=new int[n];foeContact=new int[n];foeMotion=new float[n][6];foeAi=new float[n][FOE_AI_FIELDS];
        for(int i=0;i<n;i++){
            CombatWorld.Foe f=world.foes.get(i);foeX[i]=f.x;foeY[i]=f.y;foeHp[i]=f.hp;foeDirection[i]=f.direction;foeAnimation[i]=f.minotaurAnimation;foeContact[i]=f.contactActive?1:0;
            foeMotion[i]=new float[]{f.vy,f.turnCooldown,Math.max(0,f.attackCooldown),f.attackTime,f.teleportCooldown,f.teleportPending?1:0};foeAi[i]=new float[]{f.respawnTime,f.hiddenTime,f.asleep?1:0,f.hung?1:0,f.climbing?1:0,f.flapClock,f.pauseTime,f.animClock};
        }
    }
    private static boolean validFoeAnimation(int type,int selected){
        if(type==9)return selected>=0&&selected<=8&&selected!=5&&selected!=6;
        if(type==12)return selected>=0&&(selected<=7||selected>=129&&selected<=135);
        return selected>=0&&selected<=7&&(type==8||type==10||type==11||selected==0)&&!(type==8&&(selected==5||selected==6));
    }
    public void restoreFoes(CombatWorld world){
        for(int i=0;i<foeX.length;i++){
            CombatWorld.Foe f=world.foes.get(i);f.x=foeX[i];f.y=foeY[i];f.hp=foeHp[i];f.direction=foeDirection[i];f.minotaurAnimation=foeAnimation==null?0:foeAnimation[i];
            if(foeMotion!=null){float[] m=foeMotion[i];f.vy=m[0];f.turnCooldown=m[1];f.attackCooldown=m[2];f.attackTime=m[3];f.teleportCooldown=m[4];f.teleportPending=m[5]==1;}
            // P-07: saves 1..14 have no foe timers; a dead regular foe would stay dead forever. It returns like in the EXE, after a full death timer (elapsed time is not stored: port choice).
            if(foeAi==null&&f.hp<=0&&f.type>=2&&f.type<=6)f.respawnTime=OriginalClock.seconds(world.game.respawnTicks(f.type,world.levelNumber));
            if(foeAi!=null){float[] a=foeAi[i];f.respawnTime=a[0];f.hiddenTime=a[1];f.asleep=a[2]==1;f.hung=a[3]==1;f.climbing=a[4]==1;f.flapClock=a[5];f.pauseTime=a[6];f.animClock=a[7];}
            f.contactActive=foeContact==null?f.hp>0&&f.hiddenTime<=0:foeContact[i]==1;
        }
    }
    public void captureLifts(LiftWorld world){
        liftState=new float[world.lifts.size()][7];
        for(int i=0;i<liftState.length;i++){LiftWorld.Lift l=world.lifts.get(i);liftState[i]=new float[]{l.x,l.y,l.wait,l.clock,l.direction,l.phase,l.type};}
    }
    public void restoreLifts(LiftWorld world)throws IOException{
        if(liftState.length!=world.lifts.size())throw new IOException("Zapis nie zawiera stanu wind; rozpocznij mape ponownie");
        for(int i=0;i<liftState.length;i++){
            float[] s=liftState[i];LiftWorld.Lift l=world.lifts.get(i);
            for(float v:s)if(Float.isNaN(v)||Float.isInfinite(v))throw new IOException("Nieprawidlowy stan windy");
            if(s[0]<0||s[1]<0||s[0]>512*64||s[1]>512*64||s[2]<0||s[2]>10.01f||s[3]<0||s[3]>=.011f||(s[4]!=0&&s[4]!=1)||s[5]<0||s[5]>3||s[5]!=(int)s[5]||s[6]!=l.type)throw new IOException("Nieprawidlowy stan windy");
        }
        for(int i=0;i<liftState.length;i++){float[] s=liftState[i];LiftWorld.Lift l=world.lifts.get(i);l.x=l.previousX=s[0];l.y=l.previousY=s[1];l.wait=s[2];l.clock=s[3];l.direction=(int)s[4];l.phase=(int)s[5];}
    }
    public static String digest(byte[] bytes){
        try{StringBuilder b=new StringBuilder();for(byte v:MessageDigest.getInstance("SHA-256").digest(bytes))b.append(String.format(Locale.ROOT,"%02x",v&255));return b.toString();}
        catch(NoSuchAlgorithmException e){throw new AssertionError(e);}
    }
    public void write(File target)throws IOException{
        File temp=new File(target.getParentFile(),target.getName()+".tmp");
        try{writeTo(temp);}catch(IOException e){temp.delete();throw e;}
        replace(temp,target);
    }
    /** The same safe way for the bytes of another save. */
    public static void store(File target,byte[] bytes)throws IOException{
        File temp=new File(target.getParentFile(),target.getName()+".tmp");
        try(FileOutputStream f=new FileOutputStream(temp)){f.write(bytes);f.getFD().sync();}catch(IOException e){temp.delete();throw e;}
        replace(temp,target);
    }
    private static void replace(File temp,File target)throws IOException{
        File backup=new File(target.getPath()+".bak");
        if(target.exists()){
            if(backup.exists()&&!backup.delete())throw new IOException("Nie mozna odswiezyc kopii zapisu");
            if(!target.renameTo(backup))throw new IOException("Nie mozna zachowac poprzedniego zapisu");
        }
        if(!temp.renameTo(target)){
            if(backup.exists()&&!backup.renameTo(target))throw new IOException("Poprzedni zapis pozostaje w kopii .bak");
            throw new IOException("Nie mozna zapisac punktu kontrolnego");
        }
        if(backup.exists())backup.delete();
    }
    private void writeTo(File temp)throws IOException{
        FileOutputStream file=new FileOutputStream(temp);
        try(DataOutputStream out=new DataOutputStream(new BufferedOutputStream(file))){
            out.writeInt(0x424f4431);out.writeInt(28);out.writeUTF(levelName);out.writeUTF(digest);
            out.writeFloat(heroX);out.writeFloat(heroFeet);out.writeInt(health);out.writeInt(keys);out.writeInt(treasure);out.writeInt(kills);out.writeInt(facing);out.writeBoolean(wizard);
            out.writeInt(taken.length);for(boolean t:taken)out.writeBoolean(t);
            out.writeInt(foeX.length);for(int i=0;i<foeX.length;i++){out.writeFloat(foeX[i]);out.writeFloat(foeY[i]);out.writeInt(foeHp[i]);out.writeInt(foeDirection[i]);}
            out.writeInt(liftState.length);for(float[] state:liftState)for(float v:state)out.writeFloat(v);
            out.writeFloat(doorProgress);
            for(float v:environment)out.writeFloat(v);
            out.writeInt(bankedScore);out.writeBoolean(completed);out.writeFloat(immunity);out.writeFloat(webbed);
            for(int i=0;i<foeX.length;i++)for(float v:foeMotion==null?new float[6]:foeMotion[i])out.writeFloat(v);
            for(int value:energy)out.writeInt(value);out.writeFloat(energyClock);for(int level:abilityLevels)out.writeByte(level);out.writeInt(selectedSpell);
            out.writeBoolean(climbing);out.writeBoolean(ground);out.writeFloat(rise);out.writeInt(hitStun);
            out.writeBoolean(combatTimers!=null);if(combatTimers!=null)for(float v:combatTimers)out.writeFloat(v);
            out.writeInt(bolts.length);for(float[] bolt:bolts)for(float v:bolt)out.writeFloat(v);
            for(int i=0;i<foeX.length;i++)for(float v:foeAi==null?new float[FOE_AI_FIELDS]:foeAi[i])out.writeFloat(v);
            out.writeFloat(contactClock);out.writeInt(defeatScore);
            for(int i=0;i<foeX.length;i++)out.writeByte(foeAnimation==null?0:foeAnimation[i]);
            for(int i=0;i<foeX.length;i++)out.writeByte(foeContact==null?1:foeContact[i]);
            out.writeFloat(foeFreezeTicks);
            out.writeInt(retryState.length);out.write(retryState);
            out.flush();file.getFD().sync(); // R-04: the bytes reach the disk before the rename
        }
    }
    public static boolean exists(File source){return source.isFile()||new File(source.getPath()+".bak").isFile();}
    /** The copy exists only after an interrupted write; it is used when the main file is missing or cannot be read. */
    public static RunState read(File source)throws IOException{
        File backup=new File(source.getPath()+".bak");
        if(!source.isFile())return readFile(backup);
        try{return readFile(source);}catch(IOException e){if(!backup.isFile())throw e;try{return readFile(backup);}catch(IOException both){throw e;}}
    }
    private static RunState readFile(File source)throws IOException{
        if(source.length()>1000000)throw new IOException("Punkt kontrolny jest za duzy");
        try(DataInputStream in=new DataInputStream(new BufferedInputStream(new FileInputStream(source)))){
            if(in.readInt()!=0x424f4431)throw new IOException("Nieobslugiwany zapis");
            int version=in.readInt();if(version<1||version>28)throw new IOException("Nieobslugiwany zapis");
            RunState s=new RunState();s.legacyHealth=version<6;s.deadAllowed=version>=26;s.levelName=in.readUTF();s.digest=in.readUTF();s.heroX=in.readFloat();s.heroFeet=in.readFloat();if(version<28){s.heroX+=16;s.heroFeet+=49;}s.health=in.readInt();s.keys=in.readInt();s.treasure=in.readInt();s.kills=in.readInt();s.facing=in.readInt();s.wizard=in.readBoolean();
            int n=in.readInt();if(n<0||n>20000)throw new IOException("Bledny licznik przedmiotow");s.taken=new boolean[n];for(int i=0;i<n;i++)s.taken[i]=in.readBoolean();
            n=in.readInt();if(n<0||n>20000)throw new IOException("Bledny licznik przeciwnikow");s.foeX=new float[n];s.foeY=new float[n];s.foeHp=new int[n];s.foeDirection=new int[n];
            for(int i=0;i<n;i++){s.foeX[i]=in.readFloat();s.foeY[i]=in.readFloat();s.foeHp[i]=in.readInt();s.foeDirection[i]=in.readInt();}
            if(version>=2){n=in.readInt();if(n<0||n>20000)throw new IOException("Bledny licznik wind");s.liftState=new float[n][7];for(float[] state:s.liftState)for(int i=0;i<7;i++)state[i]=in.readFloat();}
            if(version>=3)s.doorProgress=in.readFloat();
            if(version>=4)for(int i=0;i<4;i++)s.environment[i]=in.readFloat();
            if(version>=5){s.bankedScore=in.readInt();s.completed=in.readBoolean();}
            if(version>=7)s.immunity=in.readFloat();if(version>=8)s.webbed=in.readFloat();
            if(version>=9){s.foeMotion=new float[s.foeX.length][6];for(float[] motion:s.foeMotion)for(int i=0;i<6;i++)motion[i]=in.readFloat();}
            if(version>=10)for(int i=0;i<4;i++)s.energy[i]=in.readInt();
            if(version>=11)s.energyClock=in.readFloat();
            if(version>=12){for(int i=0;i<4;i++)s.abilityLevels[i]=in.readUnsignedByte();s.selectedSpell=in.readInt();}
            else if(!s.wizard){s.abilityLevels=new int[]{0,1,0,0};s.selectedSpell=1;}
            if(version>=13){s.motionSaved=true;s.climbing=in.readBoolean();s.ground=in.readBoolean();s.rise=in.readFloat();s.hitStun=in.readInt();}
            if(version>=14){if(in.readBoolean()){s.combatTimers=new float[CombatWorld.TIMER_FIELDS];for(int i=0;i<CombatWorld.TIMER_FIELDS;i++)s.combatTimers[i]=in.readFloat();}n=in.readInt();if(n<0||n>CombatWorld.MAX_SAVED_BOLTS)throw new IOException("Bledny licznik pociskow");s.bolts=new float[n][CombatWorld.BOLT_FIELDS];for(float[] bolt:s.bolts)for(int i=0;i<CombatWorld.BOLT_FIELDS;i++)bolt[i]=in.readFloat();}
            if(version>=15){s.foeAi=new float[s.foeX.length][FOE_AI_FIELDS];for(float[] ai:s.foeAi)for(int i=0;i<FOE_AI_FIELDS;i++)ai[i]=in.readFloat();}
            if(version>=16)s.contactClock=in.readFloat();
            if(version>=17)s.defeatScore=in.readInt();
            if(version>=18){s.foeAnimation=new int[s.foeX.length];for(int i=0;i<s.foeAnimation.length;i++)s.foeAnimation[i]=in.readUnsignedByte();}
            if(version>=20){s.foeContact=new int[s.foeX.length];for(int i=0;i<s.foeContact.length;i++)s.foeContact[i]=in.readUnsignedByte();}
            if(version>=25)s.foeFreezeTicks=in.readFloat();
            if(version>=26){int retryBytes=in.readInt();if(retryBytes!=0&&retryBytes!=(version==26?RetryState.LEGACY_BYTES:RetryState.BYTES))throw new IOException("Nieprawidlowy rozmiar punktu powrotu");s.retryState=new byte[retryBytes];in.readFully(s.retryState);}
            if(in.read()!=-1)throw new IOException("Nadmiarowe dane zapisu");return s;
        }
    }
    /** P-08: foes are placed by centre x (EXE +0x10), so a wide foe may overhang the map edge while its centre stays on the map. */
    private static boolean foeCoordinate(float x,float y,int width,OriginalLevel level){float c=x+width/2f;return !Float.isNaN(x)&&!Float.isInfinite(x)&&!Float.isNaN(y)&&!Float.isInfinite(y)&&c>=0&&c<=level.width*64&&y>=-105&&y<=level.height*64;}
    private static boolean coordinate(float x,float y,OriginalLevel level){return !Float.isNaN(x)&&!Float.isInfinite(x)&&!Float.isNaN(y)&&!Float.isInfinite(y)&&x>=0&&x<=level.width*64-32&&y>=-105&&y<=level.height*64;}
    public void validate(String expectedName,String expectedDigest,OriginalLevel level,CombatWorld combat)throws IOException{
        if(retryState==null)throw new IOException("Brak danych powrotu");
        if(retryState.length!=0)RetryState.read(retryState);
        if(legacyHealth){
            if(health<1||health>5||Float.isNaN(environment[3])||Float.isInfinite(environment[3])||environment[3]<0||environment[3]>3||environment[3]!=(int)environment[3])throw new IOException("Nieprawidlowe stare zdrowie");
            health=health*4-(int)environment[3];environment[3]=0;
            if(foeHp.length==combat.foes.size())for(int i=0;i<foeHp.length;i++){int type=combat.foes.get(i).type;if(foeHp[i]<-65535||foeHp[i]>VitalStats.legacyHealth(type))throw new IOException("Nieprawidlowe stare zdrowie przeciwnika");foeHp[i]=(int)Math.ceil(foeHp[i]*(double)VitalStats.health(type)/VitalStats.legacyHealth(type));}
            legacyHealth=false;
        }
        if(Float.isNaN(rise)||Float.isInfinite(rise)||rise<0||rise>3*GameSession.JUMP_HEIGHT||hitStun<0||hitStun>GameSession.HIT_STEPS)throw new IOException("Nieprawidlowy stan ruchu");
        if(Float.isNaN(energyClock)||Float.isInfinite(energyClock)||energyClock<0||energyClock>=128)throw new IOException("Nieprawidlowy licznik energii");
        if(abilityLevels==null||abilityLevels.length!=4||!CombatWorld.spellImplemented(selectedSpell))throw new IOException("Nieprawidlowy wybor czaru");
        for(int levelValue:abilityLevels)if(levelValue<0||levelValue>255)throw new IOException("Nieprawidlowy poziom umiejetnosci");
        if(abilityLevels[selectedSpell%4]<selectedSpell/4+1)throw new IOException("Zapis wybral zablokowany czar");
        if(Float.isNaN(foeFreezeTicks)||Float.isInfinite(foeFreezeTicks)||foeFreezeTicks<0||foeFreezeTicks>500)throw new IOException("Nieprawidlowy czas zatrzymania przeciwnikow");
        if(Float.isNaN(contactClock)||Float.isInfinite(contactClock)||contactClock<0||contactClock>=4)throw new IOException("Nieprawidlowy zegar kontaktu");
        if(combatTimers!=null&&!CombatWorld.validTimers(combatTimers))throw new IOException("Nieprawidlowe liczniki ataku");
        if(bolts==null||bolts.length>CombatWorld.MAX_SAVED_BOLTS)throw new IOException("Nieprawidlowy licznik pociskow");
        for(float[] bolt:bolts)if(!CombatWorld.validBolt(bolt))throw new IOException("Nieprawidlowy pocisk");
        if(energy==null||energy.length!=4)throw new IOException("Nieprawidlowa energia");
        for(int value:energy)if(value<0||value>100)throw new IOException("Nieprawidlowa energia");
        if(Float.isNaN(webbed)||Float.isInfinite(webbed)||webbed<0||webbed>OriginalClock.seconds(100)+.001f)throw new IOException("Nieprawidlowy czas pajeczyny");
        if(Float.isNaN(immunity)||Float.isInfinite(immunity)||immunity<0||immunity>OriginalClock.seconds(500)+.001f)throw new IOException("Nieprawidlowy czas ochrony");
        if(defeatScore<0||defeatScore>100000000)throw new IOException("Nieprawidlowe punkty za przeciwnikow");
        if(bankedScore<0||bankedScore>100000000)throw new IOException("Nieprawidlowy wynik kampanii");
        if(Float.isNaN(doorProgress)||Float.isInfinite(doorProgress)||doorProgress < -1||doorProgress>149)throw new IOException("Nieprawidlowy stan drzwi");
        if(!expectedName.equals(levelName)||!expectedDigest.equals(digest))throw new IOException("Zapis pochodzi z innej mapy lub wersji danych");
        if(!coordinate(heroX-16,heroFeet-49,level)||heroFeet-49<0||health<(deadAllowed?0:1)||health>VitalStats.health(wizard?1:7)||keys<0||keys>7||treasure<0||treasure>level.items.length||kills<0||kills>combat.foes.size()||(facing!=1&&facing!=-1)||taken.length!=level.items.length||foeX.length!=combat.foes.size())throw new IOException("Nieprawidlowy stan zapisu");
        if(foeContact!=null){if(foeContact.length!=foeX.length)throw new IOException("Nieprawidlowy licznik flag kontaktu");for(int flag:foeContact)if(flag!=0&&flag!=1)throw new IOException("Nieprawidlowa flaga kontaktu");}
        if(foeAnimation!=null){if(foeAnimation.length!=foeX.length)throw new IOException("Nieprawidlowy licznik animacji");for(int i=0;i<foeAnimation.length;i++)if(!validFoeAnimation(combat.foes.get(i).type,foeAnimation[i]))throw new IOException("Nieprawidlowa animacja przeciwnika");}
        if(foeMotion!=null){
            if(foeMotion.length!=foeX.length)throw new IOException("Nieprawidlowy licznik stanow przeciwnikow");
            for(int i=0;i<foeMotion.length;i++){
                float[] m=foeMotion[i];if(m==null||m.length!=6)throw new IOException("Nieprawidlowy stan ruchu przeciwnika");
                for(float v:m)if(Float.isNaN(v)||Float.isInfinite(v))throw new IOException("Nieprawidlowy licznik przeciwnika");
                if(Math.abs(m[0])>100000||m[1]<0||m[1]>.151f||m[2]<0||m[2]>OriginalClock.seconds(500)+.001f||m[3]<0||m[3]>OriginalClock.seconds(79)+.001f||m[4]<0||m[4]>OriginalClock.seconds(1300)+.001f||(m[5]!=0&&m[5]!=1)||(combat.foes.get(i).type!=10&&combat.foes.get(i).type!=11&&combat.foes.get(i).type!=12&&(m[4]!=0||m[5]!=0)))throw new IOException("Nieprawidlowy stan ruchu przeciwnika");
            }
        }
        if(foeAi!=null){
            if(foeAi.length!=foeX.length)throw new IOException("Nieprawidlowy licznik AI przeciwnikow");
            float[] most={0,OriginalClock.seconds(100),1,1,1,OriginalClock.seconds(20),OriginalClock.seconds(combat.game.pauseTicks()),1e7f};
            for(int aiIndex=0;aiIndex<foeAi.length;aiIndex++){
                float[] a=foeAi[aiIndex];
                {int type=combat.foes.get(aiIndex).type;most[0]=OriginalClock.seconds(type==11?1125:combat.game.respawnTicks(type,combat.levelNumber));}
                if(a==null||a.length!=FOE_AI_FIELDS)throw new IOException("Nieprawidlowy stan AI przeciwnika");
                for(int k=0;k<FOE_AI_FIELDS;k++)if(!(a[k]>=0&&a[k]<=most[k]+.001f)||(k>=2&&k<=4&&a[k]!=0&&a[k]!=1))throw new IOException("Nieprawidlowy stan AI przeciwnika");
            }
        }
        for(int i=0;i<foeX.length;i++)if(!foeCoordinate(foeX[i],foeY[i],combat.foes.get(i).width(),level)||foeHp[i]<-65535||foeHp[i]>combat.foes.get(i).maxHealth()||(foeDirection[i]!=1&&foeDirection[i]!=-1))throw new IOException("Nieprawidlowy stan przeciwnika");
    }
}
