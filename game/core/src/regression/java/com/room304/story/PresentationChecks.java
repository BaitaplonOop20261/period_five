package com.room304.story;

import com.badlogic.gdx.audio.*;
import com.badlogic.gdx.files.FileHandle;
import com.room304.assets.AssetCatalog;
import com.room304.audio.StoryAudio;
import com.room304.screen.AudioSettings;
import com.room304.world.*;
import java.lang.reflect.Proxy;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import static com.room304.story.GameState.*;

/** Binding, mixing and ownership checks against the actual runtime adapters. */
final class PresentationChecks {
    private static final class Backend {
        int plays,loops,pauses,resumes,stops,disposes;boolean playing;float volume,position;
        Music.OnCompletionListener completion;
        Object proxy(Class<?> type){return Proxy.newProxyInstance(type.getClassLoader(),new Class<?>[]{type},(p,m,a)->{
            switch(m.getName()){
                case "play","loop" -> {
                    plays++;
                    if (m.getName().equals("loop")) loops++;
                    playing = true;
                    if (a != null && a.length > 0 && a[0] instanceof Float v) volume = v;
                    if (m.getReturnType() == long.class) return (long) plays;
                }
                case "setVolume" -> volume=((Number)a[a.length-1]).floatValue();
                case "pause" -> {pauses++;playing=false;}
                case "resume" -> {resumes++;playing=true;}
                case "stop" -> {if(type==Sound.class)assert a.length==1 : "Never stop a shared Sound globally";stops++;playing=false;}
                case "dispose" -> disposes++;
                case "isPlaying" -> {return playing;}
                case "isLooping" -> {return true;}
                case "getVolume" -> {return volume;}
                case "getPosition" -> {return position;}
                case "setOnCompletionListener" -> completion=(Music.OnCompletionListener)a[0];
            }return null;
        });}
    }
    /** A staged walk must route around a desk, never through it, and snap a blocked mark to free floor. */
    private static void checkStagePath(){
        com.badlogic.gdx.math.Rectangle desk=new com.badlogic.gdx.math.Rectangle(80,40,40,120);
        com.room304.world.StagePath.Standable free=(x,y)->x>=0&&y>=0&&x<=200&&y<=200&&!desk.contains(x,y);
        var path=com.room304.world.StagePath.plan(free,200,200,new com.badlogic.gdx.math.Vector2(40,100),new com.badlogic.gdx.math.Vector2(160,100));
        for(float d=0,total=com.room304.world.StagePath.length(path);d<=total;d+=1){
            var q=com.room304.world.StagePath.at(path,d,new com.badlogic.gdx.math.Vector2());
            assert free.at(q.x,q.y):"Staged walk crossed the desk at "+q;
        }
        assert path.get(path.size()-1).dst(160,100)<1:"Free mark must be reached exactly";
        var snapped=com.room304.world.StagePath.plan(free,200,200,new com.badlogic.gdx.math.Vector2(40,100),new com.badlogic.gdx.math.Vector2(100,100));
        var seat=snapped.get(snapped.size()-1);var approach=snapped.get(snapped.size()-2);
        assert seat.dst(100,100)<.01f&&free.at(approach.x,approach.y)&&approach.dst(seat)<=30:"A blocked seat is entered by one short step from nearby floor";
        for(int i=1;i<snapped.size()-1;i++){var a=snapped.get(i-1);var b=snapped.get(i);for(float t=0;t<=1;t+=.01f)assert free.at(a.x+(b.x-a.x)*t,a.y+(b.y-a.y)*t):"Route to a seat crossed the desk";}
    }
    static void run(Path fixtures,Path assetRoot,AssetCatalog assets,StoryContent content,SceneCatalog world)throws Exception{
        checkStagePath();
        checkInspections(assetRoot,assets,world);
        checkRegisterShutter(assetRoot,assets,content,world);
        checkFireDoorLoop(assetRoot, assets, content, world);
        checkFireSprayStops(assetRoot, assets, content);
        checkCassetteAudio(assetRoot, assets, content, world, false);
        checkCassetteAudio(assetRoot, assets, content, world, true);
        Path visualFile=assetRoot.resolve(assets.path("story.visuals"));StoryVisuals v=StoryVisuals.load(new FileHandle(visualFile.toFile()),assets,content,world);
        assert v.document("DOC-SIGNED-07").equals("inspection.evidence_signed");assert v.document("C3-05-MAIN-T05__7").equals("inspection.papers");var seated=v.cue("C-03-MAIN-E10").actors().get(0);assert seated.id().equals("hung")&&seated.endPose().equals("pose.seated")&&seated.waitArrival():"C-03 pulls thầy Hùng down at the last desk";assert v.document("UNKNOWN")==null;
        assert v.cue("C4-05-SIDEB-D01").actors().stream().anyMatch(a->a.id().equals("trang")&&a.walks()):"Trang walks into 304 for side B";
        assert v.cue("C-05-MAIN-E08").actors().stream().filter(StoryVisuals.Actor::hidden).map(StoryVisuals.Actor::id).collect(java.util.stream.Collectors.toSet()).equals(Set.of("linh","nga")):"The cut to 304 shows thầy Hùng alone";
        assert v.cue("C-02-MAIN-E06")==null&&v.cue("C-02-MAIN-E16")==null:"The old ending C staging is gone";
        // Ending A: the photo beat is drawn by EndingAEpilogueView (caption below the untouched photo), the
        // hand-off is a world effect, and the haunting roll-call bell no longer rings over the ordinary ending.
        assert v.document("A-02-MAIN-T09")==null : "A photo must not fall back to the full-screen document";
        assert "handoff".equals(v.cue("A-02-MAIN-E08").effect()) && "prop.papers".equals(v.cue("A-02-MAIN-E08").asset());
        assert v.cue("A-02-MAIN-D01").actors().stream().anyMatch(actor->actor.id().equals("linh")&&actor.pose().equals("idle.down"));
        var audioBindings=new com.badlogic.gdx.utils.JsonReader().parse(Files.readString(assetRoot.resolve(assets.path("story.audio")))).get("bindings");
        for(var binding:audioBindings)assert !(binding.getString("cue").startsWith("A-0")&&binding.getString("asset").equals("sfx.rollcall.bell")) : "Ending A must not use the roll-call bell: "+binding.getString("cue");
        String raw=Files.readString(visualFile);Path bad=fixtures.resolve("visual-invalid.json");
        try{Files.writeString(bad,raw.replace("C-03-MAIN-E10","NO-SUCH-CUE"));reject(()->StoryVisuals.load(new FileHandle(bad.toFile()),assets,content,world));Files.writeString(bad,raw.replace("\"anchor\": \"lastdesk\"","\"anchor\": \"no-such-object\""));reject(()->StoryVisuals.load(new FileHandle(bad.toFile()),assets,content,world));}finally{Files.deleteIfExists(bad);}
        String manifest=Files.readString(assetRoot.resolve(AssetCatalog.MANIFEST));int end=manifest.lastIndexOf(']');
        Path fakeManifest=fixtures.resolve("audio-manifest.json");Path audioConfig=fixtures.resolve("audio-config.json");
        try{
            Files.writeString(fakeManifest,manifest.substring(0,end)+",{\"id\":\"test.voice\",\"path\":\"audio/test_voice.wav\",\"type\":\"sound\",\"required\":false},{\"id\":\"test.fx\",\"path\":\"audio/test_fx.wav\",\"type\":\"sound\",\"required\":false},{\"id\":\"test.step\",\"path\":\"audio/test_step.wav\",\"type\":\"sound\",\"required\":false}"+manifest.substring(end));
            AssetCatalog catalog=AssetCatalog.load(new FileHandle(fakeManifest.toFile()));Backend voice=new Backend(),fx=new Backend(),steps=new Backend(),music=new Backend();
            Map<String,Sound> sounds=Map.of("test.voice",(Sound)voice.proxy(Sound.class),"test.fx",(Sound)fx.proxy(Sound.class),"test.step",(Sound)steps.proxy(Sound.class));Music loop=(Music)music.proxy(Music.class);
            StorySession session=new StorySession(content,world,new GameState(),(r,s)->{});session.start(true);String cue=session.dialogue().getLine().getId();
            String config="{\"version\":1,\"ambience\":{\"ROOM_304/NORMAL\":\"audio.school.birds\"},\"footsteps\":{\"asset\":\"test.step\",\"distance\":10},\"bindings\":[{\"cue\":\""+cue+"\",\"asset\":\"test.voice\",\"channel\":\"voice\"},{\"cue\":\""+cue+"\",\"asset\":\"test.fx\",\"channel\":\"fx\",\"decorative\":true}]}";
            Files.writeString(audioConfig,config);AudioSettings settings=new AudioSettings();settings.master=settings.music=settings.voice=settings.fx=1;
            StoryAudio audio=new StoryAudio(new FileHandle(audioConfig.toFile()),catalog,sounds::get,id->loop,settings,content);
            try{
                audio.update(session,false,.01f);assert voice.plays==1&&fx.plays==1;assert Math.abs(voice.volume-1)<.001f&&Math.abs(fx.volume-.4f)<.001f&&Math.abs(music.volume-.25f)<.001f;
                audio.update(session,false,.01f);assert voice.plays==1&&fx.plays==1 : "Clip retriggered every frame";
                audio.update(session,true,.25f);audio.update(session,true,.25f);assert voice.pauses==1&&fx.pauses==1;
                audio.update(session,false,.01f);assert voice.resumes==1&&fx.resumes==1;
                settings.muted=true;audio.update(session,false,.01f);assert voice.volume==0&&music.volume==0;settings.muted=false;
                for(int i=0;i<30&&session.dialogue().isActive();i++){session.update(5);session.advance();}assert session.exploring();
                audio.update(session,false,.25f);assert voice.stops==1&&fx.stops==1&&Math.abs(music.volume-1)<.001f;
                audio.update(session,false,.01f,9);audio.update(session,false,.01f,0);assert steps.plays==0 : "Idle/collision must not emit steps";
                audio.update(session,false,.01f,10);assert steps.plays==1;audio.update(session,true,.1f,100);assert steps.plays==1&&steps.pauses==1;
                audio.update(session,false,.01f,0);assert steps.stops==1;
                audio.playEffect("test.fx");
                audio.update(session,false,.01f);
                assert fx.plays==2&&fx.stops==1 : "Gameplay effect survives dialogue changes";
                audio.update(session,true,.01f);
                assert fx.pauses==2 : "Gameplay effect pauses with the game";
                audio.update(session,false,.01f);
                assert fx.resumes==2;
                settings.muted=true;audio.update(session,false,.01f);
                assert fx.volume==0 : "Gameplay effect follows mute";
                settings.muted=false;
                audio.playEffect("test.fx");
                assert fx.plays==3&&fx.stops==2 : "Repeated chalk effect replaces its previous instance";
            }finally{audio.dispose();}
            assert fx.stops==3 : "Gameplay effect stops when leaving the screen";
            assert voice.disposes==0&&fx.disposes==0&&music.disposes==0&&steps.disposes==0 : "Adapter disposed borrowed assets";
            Files.writeString(audioConfig,config.replace(cue,"NO-SUCH-CUE"));reject(()->new StoryAudio(new FileHandle(audioConfig.toFile()),catalog,sounds::get,id->loop,settings,content));
            Files.writeString(audioConfig,config.replace("\"distance\":10","\"distance\":0"));reject(()->new StoryAudio(new FileHandle(audioConfig.toFile()),catalog,sounds::get,id->loop,settings,content));
        }finally{Files.deleteIfExists(fakeManifest);Files.deleteIfExists(audioConfig);}
        System.out.println("Presentation checks passed: document/pose refs, fire audio, cassette audio with sound and muted, invalid bindings, concurrent voice/FX, MIX-01, pause/mute/restore, distance footsteps, borrowed ownership.");
    }
    private static void checkFireDoorLoop(Path root, AssetCatalog assets, StoryContent content, SceneCatalog world) {
        StorySession session = StoryRuntimeChecks.newGame();
        Backend door = new Backend();
        Sound clip = (Sound) door.proxy(Sound.class);
        StoryAudio audio = new StoryAudio(new FileHandle(root.resolve(assets.path("story.audio")).toFile()),
            assets, id -> id.equals("sfx.fire.door") ? clip : null, id -> null, new AudioSettings(), content);
        try {
            audio.update(session, false, 0);
            assert door.plays == 0 : "The door is quiet before the hallucination";
            session.interact("desk");
            for (int i = 0; i < 100 && session.dialogue().isActive() && !session.fireVisible(); i++) {
                if (session.registerTiltActive()) {
                    session.tiltRegister(1f, 1f);
                    session.photographRegister();
                } else {
                    session.update(5);
                    if (!session.fireVisible()) session.advance();
                }
            }
            assert "C2-01-MAIN".equals(session.block()) && session.fireVisible() && !session.fireActive();
            audio.update(session, false, 0);
            assert door.plays == 1 && door.loops == 1 : "The loop starts when the flames first appear";

            StoryRuntimeChecks.drain(session);
            session.interact("door.304");
            audio.update(session, false, 0);
            StoryRuntimeChecks.drain(session);
            audio.update(session, false, 0);
            assert door.plays == 1 && door.stops == 0 : "The door dialogue shares the running loop";

            session.interact("fire.cabinet");
            StoryRuntimeChecks.drain(session);
            session.interact("stairs");
            StoryRuntimeChecks.drain(session);
            assert session.stairsFireOut() && session.fireVisible();
            audio.update(session, false, 0);
            assert door.plays == 1 && door.stops == 0 : "The hallway still burns after clearing the stairs";

            session.interact("stairs");
            assert session.state().room() == RoomId.GROUND_FLOOR;
            audio.update(session, false, 0);
            assert door.stops == 1 : "Leaving the hallway stops the door sound";

            GameState endingState = new GameState();
            endingState.enteredRoom(RoomId.HALLWAY);
            endingState.npcStage = NpcStage.ESCAPE;
            StorySession endingFire = new StorySession(content, world, endingState, (room, spawn) -> {});
            try {
                assert endingFire.fireVisible();
                audio.update(endingFire, false, 0);
                assert door.plays == 1 : "The door loop belongs only to the opening hallucination";
            } finally { endingFire.close(); }
        } finally { audio.dispose(); session.close(); }
    }
    private static void checkFireSprayStops(Path root, AssetCatalog assets, StoryContent content) {
        StorySession session = StoryRuntimeChecks.newGame();
        session.interact("desk");
        StoryRuntimeChecks.drain(session);
        session.interact("fire.cabinet");
        StoryRuntimeChecks.drain(session);
        session.interact("stairs");
        while (session.dialogue().isActive()) { session.update(5); session.advance(); }

        Backend spray = new Backend();
        Sound clip = (Sound) spray.proxy(Sound.class);
        StoryAudio audio = new StoryAudio(new FileHandle(root.resolve(assets.path("story.audio")).toFile()),
            assets, id -> id.equals("sfx.extinguisher.spray") ? clip : null, id -> null, new AudioSettings(), content);
        try {
            session.fireExtinguish().pullPin();
            session.fireExtinguish().spray(true, .1f);
            audio.update(session, false, .1f);
            assert spray.plays == 1 && spray.playing : "Holding spray starts its loop";
            session.breathe(session.oxygen());
            audio.update(session, false, 0);
            assert spray.stops == 1 && !spray.playing : "Suffocation stops the spray before retry";
            session.retryAfterSuffocation();
            audio.update(session, false, 0);
            assert spray.plays == 1 && spray.stops == 1 : "The spray stays off in the hallway";
        } finally { audio.dispose(); session.close(); }
    }
    private static void checkCassetteAudio(Path root, AssetCatalog assets, StoryContent content, SceneCatalog world, boolean muted) {
        GameState state = new GameState();
        state.enteredRoom(RoomId.ROOM_304);
        state.items.addAll(Set.of(Item.CASSETTE, Item.BATTERY_PACK));
        state.tape = TapeLocation.CARRIED;
        state.battery = BatteryLocation.CARRIED;
        StorySession session = new StorySession(content, world, state, (room, spawn) -> {});
        Backend jam = new Backend();
        Sound clip = (Sound)jam.proxy(Sound.class);
        AudioSettings settings = new AudioSettings();
        settings.muted = muted;
        Backend recording = new Backend();
        Music track = (Music) recording.proxy(Music.class);
        StoryAudio audio = new StoryAudio(new FileHandle(root.resolve(assets.path("story.audio")).toFile()),
            assets, id -> id.equals("sfx.cassette.jam") ? clip : null,
            id -> id.equals("audio.cassette.recording") ? track : null, settings, content);
        try {
            session.interact("player");
            session.update(1);
            session.advance();
            assert session.cassetteControlActive() && state.batteryLocation() == BatteryLocation.PLAYER;
            audio.update(session, false, 0);
            assert jam.plays == 0;
            session.clickCassetteControl();
            audio.update(session, false, 0);
            assert jam.plays == 1 && jam.volume == settings.level("fx");
            session.update(4);
            session.advance();
            audio.update(session, false, 0);
            assert jam.plays == 1 && jam.stops == 0;
            session.update(1);
            audio.update(session, false, 0);
            assert jam.stops == 1 && StorySession.CASSETTE_EJECT.equals(session.dialogue().getLine().getId());
            session.clickCassetteControl();
            session.update(3);
            assert StorySession.CASSETTE_REVEAL.equals(session.dialogue().getLine().getId());
            assert state.tapeLocation() == TapeLocation.CARRIED && !state.knows(Clue.CASSETTE_CONTENT);
            session.advance();
            StoryRuntimeChecks.solveCassetteRepair(session);
            session.update(1.6f);
            session.update(3f);
            audio.update(session, false, 0);
            assert recording.plays == 0 && StorySession.CASSETTE_PLAY_RECORDING.equals(session.dialogue().getLine().getId());
            session.clickCassetteControl();
            audio.update(session, false, 0);
            assert recording.plays == 1 && recording.volume == settings.level("voice");
            recording.position = 7.9f;
            session.updateCassettePosition(audio.cassettePosition());
            audio.update(session, false, 0);
            assert "C4-05-MAIN-D06".equals(session.dialogue().getLine().getId()) && recording.plays == 1;
            audio.update(session, true, 0);
            assert recording.pauses == 1;
            audio.update(session, false, 0);
            assert recording.plays == 2 && audio.cassettePosition() == 7.9f;
            recording.completion.onCompletion(track);
            session.updateCassettePosition(audio.cassettePosition());
            audio.update(session, false, 0);
            assert recording.stops == 1 && recording.completion == null && recording.disposes == 0;
            assert "C4-05-MAIN-E14".equals(session.dialogue().getLine().getId()) && !state.knows(Clue.CASSETTE_CONTENT);
        } finally {
            audio.dispose();
            session.close();
        }
    }
    private static void checkRegisterShutter(Path root,AssetCatalog assets,StoryContent content,SceneCatalog world) {
        Backend shutter=new Backend();
        Sound clip=(Sound)shutter.proxy(Sound.class);
        StorySession session=new StorySession(content,world,new GameState(),(r,s)->{});
        session.start(true);
        for(int i=0;i<100&&session.dialogue().isActive();i++){session.update(5);session.advance();}
        session.interact("desk");
        for(int i=0;i<100&&!session.registerTiltActive();i++){session.update(5);session.advance();}
        assert session.registerTiltActive();
        StoryAudio audio=new StoryAudio(new FileHandle(root.resolve(assets.path("story.audio")).toFile()),
            assets,id->id.equals("sfx.camera")?clip:null,id->null,new AudioSettings(),content);
        try {
            audio.update(session,false,.01f);
            assert !session.photographRegister()&&shutter.plays==0;
            session.tiltRegister(1,1);
            assert session.photographRegister();
            audio.update(session,false,.01f);
            assert shutter.plays==1 : "Register photograph must play the shutter";
            session.update(.41f);
            audio.update(session,false,.41f);
            assert shutter.plays==1&&shutter.stops==0 : "Shutter must finish across the 0.4-second photo cue";
            audio.update(session,true,.01f);
            assert shutter.pauses==1;
            audio.update(session,false,.01f);
            assert shutter.resumes==1;
        } finally {audio.dispose();session.close();}
        assert shutter.stops==1&&shutter.disposes==0;
    }
    private static void checkInspections(Path root,AssetCatalog assets,SceneCatalog world)throws Exception {
        for(RoomId room:RoomId.values()) for(var object:world.scene(room).objects)
            if(object.type.equals("PROP")) assert object.inspection!=null : "Missing close-up: "+room+"/"+object.id;
        int images=0;
        for(var entry:assets.entries()) if(entry.id().startsWith("inspection.")) {
            var image=ImageIO.read(root.resolve(entry.path()).toFile());
            assert entry.required()&&image!=null&&image.getColorModel().hasAlpha() : "Invalid packaged close-up "+entry.id();
            images++;
        }
        assert images==31;
        GameState state=new GameState();state.enteredRoom(RoomId.ROOM_304);
        var room=world.scene(RoomId.ROOM_304);
        assert StoryWorldView.inspectionAsset(room.object("desk"),state).equals("inspection.register");
        assert StoryWorldView.inspectionAsset(room.object("desk"),state,"C1-04-READ-T02__1").equals(StoryWorldView.OPEN_REGISTER_ART);
        assert StoryWorldView.inspectionAsset(room.object("crate"),state).equals("inspection.crate");
        state.book=BookLocation.CARRIED;state.cabinetLocked=false;state.events.add(Event.RECORDER_CHECKED);
        assert StoryWorldView.inspectionAsset(room.object("desk"),state).equals("inspection.desk_empty");
        assert StoryWorldView.inspectionAsset(room.object("cabinet"),state).equals("inspection.cabinet_open");
        assert StoryWorldView.inspectionAsset(room.object("player"),state).equals("inspection.player_open");
        state.tape=TapeLocation.PLAYER;
        assert StoryWorldView.inspectionAsset(room.object("player"),state).equals("inspection.player_open") : "An inserted tape without batteries must not look powered/playing";
        state.tape=TapeLocation.CARRIED;
        state.battery=BatteryLocation.PLAYER;
        assert StoryWorldView.inspectionAsset(room.object("player"),state).equals("inspection.player_powered");
        state.tape=TapeLocation.PLAYER;
        assert StoryWorldView.inspectionAsset(room.object("player"),state,"C4-05-MAIN-D06").equals("inspection.player_playing");
        assert StoryWorldView.inspectionAsset(room.object("player"),state,"C4-05-MAIN-E14").equals("inspection.player_powered");
        assert StoryWorldView.inspectionAsset(room.object("player"),state).equals("inspection.player_powered");
        state.tape=TapeLocation.CARRIED;
        assert StoryWorldView.inspectionAsset(room.object("player"),state,StorySession.CASSETTE_REVEAL)
            .equals("inspection.cassette_burnt");
        state.items.add(Item.CASSETTE);
        assert StoryWorldView.inspectionAsset(room.object("crate"),state).equals("inspection.crate_open");
        state.book=BookLocation.FINAL_TABLE;state.clues.add(Clue.SIGNED_ADDENDUM);
        assert StoryWorldView.inspectionAsset(room.object("desk"),state).equals("inspection.desk_final");
        assert StoryWorldView.inspectionAsset(world.scene(RoomId.CLASSROOM).object("evidence"),state).equals("inspection.evidence_signed");
        var door=world.scene(RoomId.GROUND_FLOOR).object("guard.door");
        // Like the teachers' room door, the guard-room door only says its line: no close-up of the door.
        assert StoryWorldView.inspectionAsset(door,state)==null : StoryWorldView.inspectionAsset(door,state);
        state.clues.add(Clue.ALTERED_REGISTER);
        var cabinet=world.scene(RoomId.HALLWAY).object("fire.cabinet");
        assert StoryWorldView.inspectionAsset(cabinet,state).equals("inspection.fire_cabinet");
        state.events.add(Event.FIRE_WOKE);
        assert StoryWorldView.inspectionAsset(cabinet,state).equals("inspection.fire_cabinet_open");
        state.events.add(Event.EXTINGUISHER_TAKEN);
        assert StoryWorldView.inspectionAsset(cabinet,state).equals("inspection.fire_cabinet_empty");
        state.events.add(Event.FIRE_OUT);
        var gate=world.scene(RoomId.GROUND_FLOOR).object("gate");
        assert StoryWorldView.inspectionAsset(gate,state).equals("inspection.gate_closed");
        state.book=BookLocation.LOCKED_CABINET;state.cabinetLocked=true;
        assert StoryWorldView.inspectionAsset(gate,state).equals("inspection.gate_open");
        assert StoryWorldView.inspectionAsset(room.object("cabinet"),state).equals("inspection.cabinet_locked");
        System.out.println("Inspection bindings passed: all props, " + images + " RGBA close-ups, book/cabinet/tape/power/signature/door states.");
    }
    private static void reject(Runnable run){try{run.run();throw new AssertionError("Invalid presentation binding accepted");}catch(IllegalArgumentException expected){assert expected.getMessage()!=null;}}
}
