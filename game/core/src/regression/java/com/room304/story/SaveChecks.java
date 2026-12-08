package com.room304.story;

import java.nio.file.*;
import java.util.*;
import com.badlogic.gdx.utils.Json;
import static com.room304.story.GameState.*;

/** Save compatibility, recovery and impossible resume states. All files live in test fixtures. */
final class SaveChecks {
    private static void reject(Runnable action){
        try{action.run();throw new AssertionError("Invalid save accepted");}catch(IllegalArgumentException|IllegalStateException expected){}
    }
    /** Saves from before ending C "Điểm danh ngược" carry no side B events and still load; C can't be faked. */
    private static void checkEndingCSnapshots(){
        GameState ready=StoryRuntimeChecks.ready(false).state();
        String old=ProgressSnapshot.encode(ready);
        assert !old.contains("SIDE_B")&&!old.contains("ESCAPE") : "A run without A and B never records side B";
        GameState loaded=ProgressSnapshot.decode(old,"pre-C save");ProgressSnapshot.validateForResume(loaded);
        assert !loaded.reached(Event.SIDE_B_HEARD)&&!loaded.reached(Event.HUNG_DENIED_SIDE_B);
        reject(()->ProgressSnapshot.decode(old.replace("\"events\":[","\"events\":[\"HUNG_DENIED_SIDE_B\","),"denial without side B"));
        reject(()->ProgressSnapshot.decode(old.replace("\"requestedEnding\":\"NONE\"","\"requestedEnding\":\"C\"").replace("\"book\":\"FINAL_TABLE\"","\"book\":\"LAST_DESK\""),"C without side B"));
    }
    static void run(Path fixtures)throws Exception{
        var world=StoryRuntimeChecks.world;
        checkLoopSnapshotMigration();
        checkStairsFireSavePosition();
        checkEscortSnapshots();
        checkEndingCSnapshots();
        Path dir=Files.createTempDirectory(fixtures,"save-v2-");
        SaveStore store=new SaveStore(dir.resolve("room304.json"));
        try{
            StorySession s=StoryRuntimeChecks.investigate(false,false);
            var point=world.scene(s.state().room()).spawn("entry");
            store.save(s,point.x,point.y,"left",world);String first=Files.readString(store.path());
            assert store.load().savedAt()>0&&store.load().playthroughId().equals(s.playthroughId());
            assert !store.overwritesAnotherRun(s)&&store.overwritesAnotherRun(StoryRuntimeChecks.newGame());
            s.interact("crate");StoryRuntimeChecks.drain(s);store.save(s,point.x,point.y,"right",world);
            assert store.load().state().has(Item.CASSETTE)&&!store.loadBackup().state().has(Item.CASSETTE);
            byte[] backup=Files.readAllBytes(store.backupPath());
            Files.writeString(store.path(),"{broken");assert !store.inspect(false).valid()&&store.inspect(true).valid();
            store.loadBackup();assert Files.readString(store.path()).equals("{broken");
            store.save(s,point.x,point.y,"up",world);assert Arrays.equals(backup,Files.readAllBytes(store.backupPath()));
            String good=Files.readString(store.path());
            s.toggleNotes();reject(()->store.save(s,point.x,point.y,"up",world));s.toggleNotes();
            assert good.equals(Files.readString(store.path()));
            reject(()->store.save(s,Float.NaN,point.y,"up",world));reject(()->store.save(s,point.x,point.y,"bad",world));
            var npc=world.npcPosition(s.state(),"duc");reject(()->store.save(s,npc.x,npc.y,"up",world));
            for(String change:List.of(good.replace("\"contentVersion\":1","\"contentVersion\":99"),good.replace("\"version\":2","\"version\":99"))){
                Files.writeString(store.path(),change);reject(store::load);
            }
            Files.writeString(store.path()," ".repeat(1_000_001));reject(store::load);
            // Every authored objective must survive save decoding, including hallway and floor two.
            Json objectiveJson=new Json();objectiveJson.setUsePrototypes(false);
            SaveStore.Data objectiveSave=objectiveJson.fromJson(SaveStore.Data.class,good);
            for(String objective:List.of("OBJ-SECOND","OBJ-DESCEND","OBJ-KNOCK","OBJ-MARK","OBJ-STAIRS")) {
                objectiveSave.objectiveId=objective;
                Files.writeString(store.path(),objectiveJson.toJson(objectiveSave));
                assert objective.equals(store.load().objectiveId());
            }
            objectiveSave.objectiveId="OBJ-UNKNOWN";
            Files.writeString(store.path(),objectiveJson.toJson(objectiveSave));reject(store::load);
            Files.writeString(store.path(),good);

            // A blocked backup destination must abort before touching the primary.
            Files.delete(store.backupPath());Files.createDirectory(store.backupPath());
            reject(()->store.save(s,point.x,point.y,"up",world));assert good.equals(Files.readString(store.path()));
            Files.delete(store.backupPath());

            SaveStore.Data legacy=new SaveStore.Data();legacy.version=1;
            legacy.progress=ProgressSnapshot.encode(s.state()).replace("\"cabinetLocked\":false,","").replace("\"bookCoverClosed\":false,","");legacy.x=point.x;legacy.y=point.y;legacy.facing="up";
            Path old=dir.resolve("legacy.json");Files.writeString(old,new Json().toJson(legacy));byte[] oldBytes=Files.readAllBytes(old);
            SaveStore migrated=new SaveStore(dir.resolve("new/room304.json"));
            assert migrated.importLegacy(old,world)&&!migrated.importLegacy(old,world);
            assert migrated.load().state().has(Item.CASSETTE)&&Arrays.equals(oldBytes,Files.readAllBytes(old));
            assert Files.readString(migrated.path()).contains("\"version\":2");
            migrated.delete(false);assert !migrated.exists()&&!migrated.importLegacy(old,world):"Deleted slot must not reappear from legacy save";
            assert Arrays.equals(oldBytes,Files.readAllBytes(old));
            migrated.save(s,point.x,point.y,"up",world);migrated.save(s,point.x,point.y,"left",world);
            String kept=Files.readString(migrated.path());migrated.delete(true);
            assert !migrated.hasBackup()&&kept.equals(Files.readString(migrated.path())):"Deleting backup must preserve primary";
            migrated.delete(false);migrated.delete(true);assert !migrated.exists()&&!migrated.hasBackup();
            assert SaveStore.userPath("Windows 11",Map.of("LOCALAPPDATA",dir.toString()),"unused").equals(dir.resolve("Room304/saves/room304.json"));
            assert SaveStore.userPath("Linux",Map.of(),dir.toString()).equals(dir.resolve(".room304/saves/room304.json"));

            // Reproduce the formerly accepted completed LOCK_REGISTER, before the actual trial.
            StorySession key=StoryRuntimeChecks.newGame();key.interact("desk");StoryRuntimeChecks.drain(key);
            StoryRuntimeChecks.escapeFire(key);key.interact("guard.door");StoryRuntimeChecks.drain(key);assert key.canSave();
            ProgressSnapshot.validateForResume(key.state());
            key.state().completed.add(StoryDirector.Action.LOCK_REGISTER.contentId());
            reject(()->ProgressSnapshot.validateForResume(key.state()));
            SaveStore.Data bad=new Json().fromJson(SaveStore.Data.class,good);bad.progress=ProgressSnapshot.encode(key.state());
            Json full=new Json();full.setUsePrototypes(false);Files.writeString(store.path(),full.toJson(bad));reject(store::load);
            Files.writeString(store.path(),good);
            key.state().completed.remove(StoryDirector.Action.LOCK_REGISTER.contentId());
            key.state().events.add(Event.RETREAT_TRIAL_DONE);key.state().book=BookLocation.LOCKED_CABINET;
            reject(()->ProgressSnapshot.validateForResume(key.state()));
            StorySession ready=StoryRuntimeChecks.ready(false);ready.state().events.remove(Event.FINAL_WARNING_DONE);
            reject(()->ProgressSnapshot.validateForResume(ready.state()));
            ready.state().events.add(Event.FINAL_WARNING_DONE);ready.interact("desk");StoryRuntimeChecks.drain(ready);
            reject(()->ProgressSnapshot.validateForResume(ready.state()));
            // Windows can briefly deny replacing a file that was just written; saving again quickly must still succeed.
            for(int i=0;i<300;i++)store.save(s,point.x,point.y,i%2==0?"up":"down",world);
            assert store.load().facing().equals("down")&&store.loadBackup().facing().equals("up");
            System.out.println("Save v2 checks passed: backup recovery, corrupt primary, write failure, v1 migration, stable path, resume invariants, rapid repeated saves.");
        }finally{
            try(var paths=Files.walk(dir)){for(Path path:paths.sorted(Comparator.reverseOrder()).toList())Files.delete(path);}
        }
    }

    /** Rewrites a current snapshot the way the stairs-loop build (version 1) stored it. */
    private static String asVersionOne(GameState state, List<String> dropEvents, List<String> addEvents,
                                       Map<String,String> completed, String room, String stage) {
        Json json=new Json();json.setUsePrototypes(false);json.setOutputType(com.badlogic.gdx.utils.JsonWriter.OutputType.json);
        ProgressSnapshot.Data d=json.fromJson(ProgressSnapshot.Data.class,ProgressSnapshot.encode(state));
        List<String> events=new ArrayList<>(Arrays.asList(d.events));events.removeAll(dropEvents);events.addAll(addEvents);
        d.events=events.toArray(String[]::new);
        d.completed=Arrays.stream(d.completed).map(id->completed.getOrDefault(id,id)).toArray(String[]::new);
        d.version=1;if(room!=null)d.room=room;if(stage!=null)d.npcStage=stage;
        return json.toJson(d);
    }
    /** Saving while leading the group resumes the escort; a save already in 304 skips the calm-hallway scene. */
    private static void checkEscortSnapshots() {
        StorySession lobby=StoryRuntimeChecks.toEscortLobby();assert lobby.canSave();
        GameState restored=ProgressSnapshot.decode(ProgressSnapshot.encode(lobby.state()),"escort lobby");ProgressSnapshot.validateForResume(restored);
        StorySession resumed=new StorySession(StoryRuntimeChecks.content,StoryRuntimeChecks.world,restored,(room,spawn)->StoryRuntimeChecks.world.scene(room).spawn(spawn));
        resumed.resume();assert resumed.exploring() && resumed.followers().size()==3 : resumed.followers();
        StoryRuntimeChecks.finishEscort(resumed);resumed.interact("cabinet");StoryRuntimeChecks.drain(resumed);assert "DECIDE".equals(resumed.block()) : resumed.block();
        // Saves made in 304 before this scene existed: no fire_disproved, and the lock trial still opens.
        StorySession old=StoryRuntimeChecks.toEscortLobby();old.state().enteredRoom(RoomId.ROOM_304);
        GameState inRoom=ProgressSnapshot.decode(ProgressSnapshot.encode(old.state()),"escort 304");ProgressSnapshot.validateForResume(inRoom);
        StorySession later=new StorySession(StoryRuntimeChecks.content,StoryRuntimeChecks.world,inRoom,(room,spawn)->StoryRuntimeChecks.world.scene(room).spawn(spawn));
        later.resume();assert later.exploring() && !later.state().reached(Event.FIRE_DISPROVED) && "OBJ-05".equals(later.objectiveId());
        later.interact("cabinet");StoryRuntimeChecks.drain(later);assert "DECIDE".equals(later.block()) : later.block();
        System.out.println("Escort saves passed: the lobby resumes behind Linh, 304 saves still reach the lock trial.");
    }
    private static void checkStairsFireSavePosition() {
        var world = StoryRuntimeChecks.world;
        var hallway = world.scene(RoomId.HALLWAY);
        var fire = hallway.stairsFireCollision;
        var wake = hallway.spawn("fire_wake");
        var session = StoryRuntimeChecks.newGame();
        session.interact("desk");
        StoryRuntimeChecks.drain(session);
        var insideFire = new SaveStore.Loaded(session.state(), fire.x + fire.width / 2, fire.y, "up");
        var resolved = SaveStore.resolvePosition(insideFire, world);
        assert resolved.x() == wake.x && resolved.y() == wake.y : "Older saves inside the fire need a safe spawn";
        assert resolved.state() == insideFire.state() && resolved.playthroughId().equals(insideFire.playthroughId());
        assert SaveStore.resolvePosition(resolved, world) == resolved : "Safe hallway positions are already valid";
        StoryRuntimeChecks.escapeFire(session);
        assert SaveStore.resolvePosition(insideFire, world) == insideFire : "Cleared stairway positions are valid";
    }
    private static void checkLoopSnapshotMigration() {
        // Still inside the old loop (on the second floor): back to the hallway, where resume replays the wake-up.
        StorySession fire=StoryRuntimeChecks.newGame();fire.interact("desk");StoryRuntimeChecks.drain(fire);
        assert fire.state().reached(Event.FIRE_WOKE);
        String loop=asVersionOne(fire.state(),List.of("FIRE_WOKE"),List.of("STAIRS_ONCE","CHALK_MARK","MARK_RIGHT"),Map.of("C2-01","C2-01"),"SECOND_FLOOR","LOOP");
        GameState midLoop=ProgressSnapshot.decode(loop,"v1 loop");
        assert midLoop.room()==RoomId.HALLWAY && midLoop.npcStage()==NpcStage.FIRE && midLoop.knows(Clue.ALTERED_REGISTER);
        assert !midLoop.reached(Event.FIRE_WOKE) && !midLoop.completed.contains("C2-01") : midLoop.events();
        ProgressSnapshot.validateForResume(midLoop);
        StorySession resumed=new StorySession(StoryRuntimeChecks.content,StoryRuntimeChecks.world,midLoop,(room,spawn)->StoryRuntimeChecks.world.scene(room).spawn(spawn));
        resumed.resume();
        assert "C2-01-MAIN".equals(resumed.block()) : resumed.block();
        StoryRuntimeChecks.drain(resumed);
        assert resumed.exploring() && resumed.fireActive() && resumed.state().reached(Event.FIRE_WOKE);
        resumed.resume();assert resumed.exploring() : "Resume replays the wake-up only once";

        // Past the old opening (Đức met upstairs, before bà Năm): the fire counts as already put out.
        StorySession met=StoryRuntimeChecks.newGame();met.interact("desk");StoryRuntimeChecks.drain(met);StoryRuntimeChecks.escapeFire(met);
        met.state().enteredRoom(RoomId.GUARD_ROOM);
        var step=met.director().begin(StoryDirector.Action.MEET_DUC);assert met.director().complete(step,null);
        met.state().enteredRoom(RoomId.HALLWAY);
        String old=asVersionOne(met.state(),List.of("FIRE_WOKE","EXTINGUISHER_TAKEN","FIRE_OUT"),List.of("LOOP_CONFIRMED","GUARD_DOOR_REVEALED","CHALK_MARK"),
            Map.of("C2-02","C2-02-MAIN"),null,null);
        GameState upgraded=ProgressSnapshot.decode(old,"v1 met");
        assert upgraded.reached(Event.DUC_MET) && upgraded.reached(Event.FIRE_OUT) && upgraded.reached(Event.EXTINGUISHER_TAKEN) && !upgraded.fireActive();
        assert upgraded.completed.containsAll(List.of("C2-01","C2-02","C2-04")) && !upgraded.completed.contains("C2-02-MAIN");
        ProgressSnapshot.validateForResume(upgraded);
        StorySession later=new StorySession(StoryRuntimeChecks.content,StoryRuntimeChecks.world,upgraded,(room,spawn)->StoryRuntimeChecks.world.scene(room).spawn(spawn));
        later.resume();assert later.exploring();
        later.state().enteredRoom(RoomId.GROUND_FLOOR);later.interact("guard.door");
        assert "C3-01-MAIN".equals(later.block()) : "Migrated run meets bà Năm next: "+later.block();
        System.out.println("Save migration passed: stairs-loop snapshots resume in the fire hallway or after it.");
    }
}
