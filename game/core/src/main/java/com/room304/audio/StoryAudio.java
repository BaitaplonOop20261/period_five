package com.room304.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.*;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.Disposable;
import com.room304.assets.*;
import com.room304.screen.AudioSettings;
import com.room304.story.*;
import java.util.*;
import java.util.function.Function;

/** Optional clips; per-instance sound handles, never shared Sound.stop/pause/dispose. */
public final class StoryAudio implements Disposable {
    private record Binding(String asset,String channel,boolean loop,boolean decorative,boolean hold) {}
    private record Playing(Sound sound,long id,Binding binding) {}
    private final AudioSettings settings;
    private final Function<String,Sound> sounds;
    private final Function<String,Music> musicAssets;
    private final Map<String,List<Binding>> bindings=new HashMap<>();
    private final Map<String,String> ambience=new HashMap<>();
    private final List<Playing> clips=new ArrayList<>();
    /** One-shot clips (e.g. the roll-call bell) that ring out across later lines. */
    private final List<Playing> held=new ArrayList<>();
    private final String cassetteAsset;
    /** Optional effects tied to story and minigame state. */
    private final String fireAsset, fireDoorAsset, realFireAsset, sprayAsset, breathAsset, suffocateAsset;
    private final String sirenAsset, sideBFireAsset, tapeHeadAsset;
    private final String lockMoveAsset, lockSetAsset, lockSnapAsset;
    private final String tapeCutAsset, tapeRemoveAsset, tapeSpliceAsset;
    private Sound fireSound, fireDoorSound, realFireSound, spraySound, breathSound;
    private Sound sirenSound, sideBFireSound, tapeHeadSound;
    private long fireId = -1, fireDoorId = -1, realFireId = -1, sprayId = -1, breathId = -1;
    private long sirenId = -1, sideBFireId = -1, tapeHeadId = -1;
    private LockPick lastLock;
    private int lastPin = -1, lastLockSerial;
    private boolean wasLifting, wasSuffocated;
    private TapeRepair lastRepair;
    private TapeRepair.Step lastRepairStep;
    private String currentLine,currentAmbience,stepAsset;
    private float stepDistance,travel,duck=1;
    private Sound step;private long stepId=-1;
    private Music music;private boolean wasPaused;
    private Music cassette;
    private boolean cassetteActive, cassetteComplete;
    public StoryAudio(GameAssets assets,AudioSettings settings,StoryContent content){
        this(Gdx.files.internal(assets.catalog().path("story.audio")),assets.catalog(),assets::sound,assets::music,settings,content);
    }
    /** Same backend contract for deterministic tests without an audio device. */
    public StoryAudio(FileHandle config,AssetCatalog assets,Function<String,Sound> sounds,Function<String,Music> musicAssets,AudioSettings settings,StoryContent content){
        this.settings=settings;this.sounds=sounds;this.musicAssets=musicAssets;
        try{
            JsonValue data=new JsonReader().parse(config);if(data.getInt("version")!=1)throw new IllegalArgumentException("Unsupported audio config");
            cassetteAsset = data.getString("cassetteRecording", null);
            if (cassetteAsset != null) type(assets, cassetteAsset, "music");
            fireAsset = data.getString("fireLoop", null);
            if (fireAsset != null) type(assets, fireAsset, "sound");
            fireDoorAsset = data.getString("fireDoorLoop", null);
            if (fireDoorAsset != null) type(assets, fireDoorAsset, "sound");
            realFireAsset = data.getString("realFireLoop", null);
            if (realFireAsset != null) type(assets, realFireAsset, "sound");
            sprayAsset = data.getString("sprayLoop", null);
            if (sprayAsset != null) type(assets, sprayAsset, "sound");
            breathAsset = data.getString("breathLoop", null);
            if (breathAsset != null) type(assets, breathAsset, "sound");
            sirenAsset = data.getString("sirenLoop", null);
            if (sirenAsset != null) type(assets, sirenAsset, "sound");
            sideBFireAsset = data.getString("sideBFireLoop", null);
            if (sideBFireAsset != null) type(assets, sideBFireAsset, "sound");
            tapeHeadAsset = data.getString("tapeHeadLoop", null);
            if (tapeHeadAsset != null) type(assets, tapeHeadAsset, "sound");
            suffocateAsset = data.getString("suffocateEffect", null);
            if (suffocateAsset != null) type(assets, suffocateAsset, "sound");
            lockMoveAsset = data.getString("lockpickMove", null);
            if (lockMoveAsset != null) type(assets, lockMoveAsset, "sound");
            lockSetAsset = data.getString("lockpickSet", null);
            if (lockSetAsset != null) type(assets, lockSetAsset, "sound");
            lockSnapAsset = data.getString("lockpickSnap", null);
            if (lockSnapAsset != null) type(assets, lockSnapAsset, "sound");
            tapeCutAsset = data.getString("tapeCutEffect", null);
            if (tapeCutAsset != null) type(assets, tapeCutAsset, "sound");
            tapeRemoveAsset = data.getString("tapeRemoveEffect", null);
            if (tapeRemoveAsset != null) type(assets, tapeRemoveAsset, "sound");
            tapeSpliceAsset = data.getString("tapeSpliceEffect", null);
            if (tapeSpliceAsset != null) type(assets, tapeSpliceAsset, "sound");
            for(JsonValue v:data.get("ambience")){String[] key=v.name.split("/",-1);if(key.length!=2)throw new IllegalArgumentException("Invalid ambience key "+v.name);GameState.RoomId.valueOf(key[0]);GameState.Phenomenon.valueOf(key[1]);type(assets,v.asString(),"music");ambience.put(v.name,v.asString());}
            for(JsonValue v:data.get("bindings")){
                String cue=v.getString("cue"),asset=v.getString("asset"),channel=v.getString("channel");type(assets,asset,"sound");
                boolean decorative=v.getBoolean("decorative",false);if(!Set.of("voice","fx").contains(channel)||!content.hasLine(cue)||(decorative&&!channel.equals("fx")))throw new IllegalArgumentException("Invalid audio binding "+cue);
                List<Binding> values=bindings.computeIfAbsent(cue,k->new ArrayList<>());if(values.stream().anyMatch(b->b.asset().equals(asset)))throw new IllegalArgumentException("Duplicate audio binding "+cue+"/"+asset);
                boolean hold=v.getBoolean("hold",false);if(hold&&v.getBoolean("loop",false))throw new IllegalArgumentException("Held audio cannot loop "+cue);
                values.add(new Binding(asset,channel,v.getBoolean("loop",false),decorative,hold));
            }
            JsonValue steps=data.get("footsteps");if(steps!=null){stepAsset=steps.getString("asset");type(assets,stepAsset,"sound");stepDistance=steps.getFloat("distance");if(!Float.isFinite(stepDistance)||stepDistance<=0)throw new IllegalArgumentException("Invalid footstep distance");}
        }catch(RuntimeException e){throw new IllegalArgumentException("Invalid story audio "+config.path()+": "+e.getMessage(),e);}
    }
    private static void type(AssetCatalog assets,String id,String expected){if(!assets.entry(id).type().equals(expected))throw new IllegalArgumentException("Expected "+expected+": "+id);}
    private float volume(Binding b){return settings.level(b.channel())*(b.decorative()? .4f+(duck-.25f)*.8f:1);}
    public void update(StorySession session,boolean paused,float delta){update(session,paused,delta,0);}

    /** A muted recording still has an audio clock. NaN lets the scene run if playback is unavailable. */
    public float cassettePosition() {
        if (cassetteComplete) return Float.POSITIVE_INFINITY;
        return cassette != null && cassette.isPlaying() ? cassette.getPosition() : Float.NaN;
    }

    private void updateCassette(boolean active, boolean paused) {
        boolean starting = active && !cassetteActive;
        if (!active && cassetteActive) stopCassette();
        cassetteActive = active;
        if (starting && cassetteAsset != null) {
            cassette = musicAssets.apply(cassetteAsset);
            if (cassette != null) {
                cassette.setLooping(false);
                cassette.setOnCompletionListener(ended -> cassetteComplete = true);
            }
        }
        if (cassette == null) return;
        cassette.setVolume(settings.level("voice"));
        if (paused && !wasPaused) cassette.pause();
        else if (!paused && (starting || wasPaused) && !cassetteComplete) cassette.play();
    }

    private void stopCassette() {
        if (cassette != null) {
            cassette.setOnCompletionListener(null);
            cassette.stop();
            cassette = null;
        }
        cassetteComplete = false;
    }
    /** Short gameplay effects share the normal pause, mute and screen disposal lifecycle. */
    public void playEffect(String asset) {
        Sound sound=sounds.apply(asset);
        if(sound==null)return;
        for(Iterator<Playing> it=held.iterator();it.hasNext();){
            Playing p=it.next();
            if(p.binding().asset().equals(asset)){p.sound().stop(p.id());it.remove();}
        }
        Binding binding=new Binding(asset,"fx",false,false,true);
        long id=sound.play(volume(binding));
        if(id>=0)held.add(new Playing(sound,id,binding));
    }
    public void update(StorySession session,boolean paused,float delta,float distance){
        if(!Float.isFinite(delta)||delta<0||!Float.isFinite(distance)||distance<0)throw new IllegalArgumentException("Invalid audio update");
        boolean reading=session.dialogue().isActive()&&!session.dialogue().getLine().getText().isBlank();if(!paused)duck=reading?.25f:Math.min(1,duck+delta*3);
        String desired=ambience.get(session.state().room().name()+"/"+session.state().phenomenon().name());
        // The first haunt silences school ambience before the register transaction commits.
        if("C1-04-HAUNT".equals(session.block()))desired=null;
        if(!Objects.equals(desired,currentAmbience)){if(music!=null)music.stop();currentAmbience=desired;music=desired==null?null:musicAssets.apply(desired);if(music!=null){music.setLooping(true);if(!paused)music.play();}}
        if(music!=null){music.setVolume(settings.level("music")*duck);if(paused&&!wasPaused)music.pause();else if(!paused&&!music.isPlaying())music.play();}
        String line=session.dialogue().isActive()?session.dialogue().getLine().getId():null;
        if(!paused&&!Objects.equals(line,currentLine)){
            stopClips();currentLine=line;
            for(Binding b:bindings.getOrDefault(line,List.of())){Sound sound=sounds.apply(b.asset());if(sound!=null){
                if(b.hold())stopHeld();
                long id=b.loop()?sound.loop(volume(b)):sound.play(volume(b));if(id>=0)(b.hold()?held:clips).add(new Playing(sound,id,b));}}
        }
        updateCassette(session.cassetteRecordingActive(), paused);
        boolean inHallway = session.state().room() == GameState.RoomId.HALLWAY;
        boolean schoolBurning = session.schoolBurning();
        boolean burning = session.fireVisible() && (schoolBurning || inHallway);
        FireExtinguish drill = session.fireExtinguish();
        boolean sprayingNow = drill != null && drill.spraying();
        boolean useRealFire = realFireAsset != null && schoolBurning && drill == null;
        if (fireAsset != null) {
            boolean wantFire = !useRealFire && (burning || drill != null);
            if (fireSound == null && wantFire) fireSound = sounds.apply(fireAsset);
            fireId = loopWhile(wantFire, fireSound, fireId, paused);
        }
        if (fireDoorAsset != null) {
            boolean doorAudible = burning && inHallway && !schoolBurning && !session.suffocated();
            if (fireDoorSound == null && doorAudible) fireDoorSound = sounds.apply(fireDoorAsset);
            fireDoorId = loopWhile(doorAudible, fireDoorSound, fireDoorId, paused);
        }
        if (realFireAsset != null) {
            boolean outside = session.state().reached(GameState.Event.OUTSIDE_ALL) && session.state().room() != GameState.RoomId.ROOM_304;
            if (realFireSound == null && useRealFire) realFireSound = sounds.apply(realFireAsset);
            realFireId = loopWhile(useRealFire, realFireSound, realFireId, paused, outside ? .35f : .65f);
        }
        if (sprayAsset != null) { if (spraySound == null && sprayingNow) spraySound = sounds.apply(sprayAsset); sprayId = loopWhile(sprayingNow, spraySound, sprayId, paused); }
        boolean lowOxygen = !session.suffocated() && session.oxygenShown() && session.oxygen() / session.oxygenCapacity() < 0.30f;
        if (breathAsset != null) { if (breathSound == null && lowOxygen) breathSound = sounds.apply(breathAsset); breathId = loopWhile(lowOxygen, breathSound, breathId, paused); }
        boolean sideBSiren = StorySession.SIDE_B_RECORDING.equals(session.block()) && line != null && !"C4-05-SIDEB-TAPE-E10".equals(line);
        boolean endingCSiren = "C-05-MAIN".equals(session.block()) && line != null;
        if (sirenAsset != null) {
            boolean sirenWanted = sideBSiren || endingCSiren;
            if (sirenSound == null && sirenWanted) sirenSound = sounds.apply(sirenAsset);
            float sirenScale = sideBSiren && (line.endsWith("-E06") || line.endsWith("-D07") || line.endsWith("-E08") || line.endsWith("-D09")) ? .28f : .65f;
            sirenId = loopWhile(sirenWanted, sirenSound, sirenId, paused, sirenScale);
        }
        if (sideBFireAsset != null) {
            boolean sideBHeadFire = StorySession.SIDE_B_RECORDING.equals(session.block()) && line != null
                && (line.endsWith("-E01") || line.endsWith("-D02") || line.endsWith("-D03") || line.endsWith("-D04") || line.endsWith("-E05"));
            if (sideBFireSound == null && sideBHeadFire) sideBFireSound = sounds.apply(sideBFireAsset);
            sideBFireId = loopWhile(sideBHeadFire, sideBFireSound, sideBFireId, paused, .65f);
        }
        if (tapeHeadAsset != null) {
            TapeSplice splice = session.tapeSplice();
            boolean wantHead = splice != null && !splice.complete();
            if (tapeHeadSound == null && wantHead) tapeHeadSound = sounds.apply(tapeHeadAsset);
            float headScale = wantHead && splice.listening() != null ? .68f : .35f;
            tapeHeadId = loopWhile(wantHead, tapeHeadSound, tapeHeadId, paused, headScale);
        }
        boolean suffocatedNow = session.suffocated();
        if (suffocateAsset != null && !paused && suffocatedNow && !wasSuffocated) playEffect(suffocateAsset);
        wasSuffocated = suffocatedNow;
        updateLockPick(session.lockPick(), paused);
        updateTapeRepair(session.tapeRepair(), paused);
        for(List<Playing> list:List.of(clips,held))for(Playing p:list){p.sound().setVolume(p.id(),volume(p.binding()));if(paused&&!wasPaused)p.sound().pause(p.id());else if(!paused&&wasPaused)p.sound().resume(p.id());}
        if(stepAsset!=null){
            if(!paused&&session.exploring()&&distance>0){travel+=distance;if(travel>=stepDistance){travel%=stepDistance;if(step!=null&&stepId>=0)step.stop(stepId);step=sounds.apply(stepAsset);stepId=step==null?-1:step.play(settings.level("fx")*(.4f+(duck-.25f)*.8f));}}
            else if(!paused){travel=0;if(step!=null&&stepId>=0){step.stop(stepId);stepId=-1;}}
            if(step!=null&&stepId>=0){step.setVolume(stepId,settings.level("fx")*(.4f+(duck-.25f)*.8f));if(paused&&!wasPaused)step.pause(stepId);else if(!paused&&wasPaused)step.resume(stepId);}
        }
        wasPaused=paused;
    }
    private void updateLockPick(LockPick lock, boolean paused) {
        if (lock != lastLock) {
            lastLock = lock;
            lastPin = lock == null ? -1 : lock.selected();
            lastLockSerial = lock == null ? 0 : lock.feedbackSerial();
            wasLifting = false;
            return;
        }
        if (lock == null || paused) return;
        int pin = lock.selected();
        if (pin != lastPin) {
            lastPin = pin;
            if (lockMoveAsset != null) playEffect(lockMoveAsset);
        }
        boolean lifting = lock.height(pin) > 0f;
        if (lifting && !wasLifting && lockMoveAsset != null) playEffect(lockMoveAsset);
        wasLifting = lifting;
        if (lock.feedbackSerial() != lastLockSerial) {
            lastLockSerial = lock.feedbackSerial();
            if (lock.feedback() == LockPick.Feedback.SET && lockSetAsset != null) playEffect(lockSetAsset);
            else if (lock.feedback() == LockPick.Feedback.OVERSET && lockSnapAsset != null) playEffect(lockSnapAsset);
        }
    }
    private void updateTapeRepair(TapeRepair repair, boolean paused) {
        if (repair != lastRepair) {
            lastRepair = repair;
            lastRepairStep = repair == null ? null : repair.step();
            return;
        }
        if (repair == null || paused) return;
        TapeRepair.Step stepNow = repair.step();
        if (stepNow != lastRepairStep) {
            if (lastRepairStep == TapeRepair.Step.CUT && stepNow == TapeRepair.Step.REMOVE && tapeCutAsset != null) playEffect(tapeCutAsset);
            else if (lastRepairStep == TapeRepair.Step.REMOVE && stepNow == TapeRepair.Step.ALIGN && tapeRemoveAsset != null) playEffect(tapeRemoveAsset);
            else if (lastRepairStep == TapeRepair.Step.ALIGN && stepNow == TapeRepair.Step.COMPLETE && tapeSpliceAsset != null) playEffect(tapeSpliceAsset);
            lastRepairStep = stepNow;
        }
    }
    /** Starts, keeps or stops one looping handle; returns the handle (or -1). */
    private long loopWhile(boolean wanted, Sound sound, long id, boolean paused) {
        return loopWhile(wanted, sound, id, paused, .7f);
    }
    private long loopWhile(boolean wanted, Sound sound, long id, boolean paused, float scale) {
        if (sound == null) return -1;
        if (!wanted) { if (id >= 0) sound.stop(id); return -1; }
        if (id < 0 && !paused) id = sound.loop(settings.level("fx") * scale);
        if (id >= 0) {
            sound.setVolume(id, settings.level("fx") * scale);
            if (paused && !wasPaused) sound.pause(id);
            else if (!paused && wasPaused) sound.resume(id);
        }
        return id;
    }
    private void stopClips(){for(Playing p:clips)p.sound().stop(p.id());clips.clear();}
    private void stopHeld(){for(Playing p:held)p.sound().stop(p.id());held.clear();}
    @Override public void dispose() {
        if (fireSound != null && fireId >= 0) fireSound.stop(fireId);
        if (fireDoorSound != null && fireDoorId >= 0) fireDoorSound.stop(fireDoorId);
        if (realFireSound != null && realFireId >= 0) realFireSound.stop(realFireId);
        if (spraySound != null && sprayId >= 0) spraySound.stop(sprayId);
        if (breathSound != null && breathId >= 0) breathSound.stop(breathId);
        if (sirenSound != null && sirenId >= 0) sirenSound.stop(sirenId);
        if (sideBFireSound != null && sideBFireId >= 0) sideBFireSound.stop(sideBFireId);
        if (tapeHeadSound != null && tapeHeadId >= 0) tapeHeadSound.stop(tapeHeadId);
        if (music != null) music.stop();
        stopCassette();
        stopClips();
        stopHeld();
        if (step != null && stepId >= 0) step.stop(stepId);
    }
}
