package com.room304.story;

import com.badlogic.gdx.files.FileHandle;
import com.room304.assets.AssetCatalog;
import com.room304.world.SceneCatalog;
import com.room304.world.StoryWorldView;
import java.nio.file.*;
import java.util.*;
import static com.room304.story.GameState.*;

/** Drives the same session, content, interaction selectors and callbacks as the playable screen. */
public final class StoryRuntimeChecks {
    public static StoryContent content; public static SceneCatalog world;
    private static final Set<String> visited=new TreeSet<>();
    public static void run(Path fixtures,Path assets) throws Exception {
        AssetCatalog catalog=AssetCatalog.load(new FileHandle(assets.resolve(AssetCatalog.MANIFEST).toFile()));
        content=StoryContent.load(new FileHandle(assets.resolve(catalog.path("story.content")).toFile()));
        world=SceneCatalog.load(new FileHandle(assets.resolve(catalog.path("story.world")).toFile()),catalog);
        world.validateContent(content);PresentationChecks.run(fixtures,assets,catalog,content,world);assert content.blockIds().size()==118;
        checkRegisterTilt(false);
        checkRegisterTilt(true);
        checkSpokenLines();
        StorySession immediate=toDecision();choice(immediate,"C3-04-CHOICE01");walkOutB(immediate,false);assert immediate.ended() && immediate.state().ending()==Ending.B;
        checkGateOpen();
        checkRetreatDuringInvestigation();
        StorySession a=ready(false);assert !a.state().reached(Event.SIDE_B_HEARD)&&!a.state().reached(Event.HUNG_DENIED_SIDE_B):"No side B before A and B";
        assert visited.contains("C5-06-HUNG")&&!a.state().events().contains(Event.HUNG_DENIED_SIDE_B);
        a.interact("desk");drain(a);assertChoices(a,"C6-01-CHOICE03","C6-01-CHOICE04");assertLocked(a);finishA(a);
        StorySession b=ready(true);b.interact("desk");drain(b);choice(b,"C6-01-CHOICE04");drain(b);walkOutB(b,true);assert b.ended() && b.state().ending()==Ending.B && b.state().clues().size()==5;
        StorySession c=investigate(false,false);c.interact("crate");drain(c);go(c,RoomId.CLASSROOM);c.interact("hung");drain(c);assert c.dialogue().getLine().getChoices().stream().noneMatch(o->o.getId().equals("C5-01-CHOICE03"));
        choice(c,"C5-01-CHOICE06");assert !c.state().knows(Clue.CASSETTE_CONTENT);
        StorySession cancel=toDecision();choice(cancel,"C3-04-CHOICE02");drain(cancel);choice(cancel,"C3-04-CHOICE04");assert !cancel.state().reached(Event.INVESTIGATION_STARTED) && cancel.state().book()==BookLocation.LOCKED_CABINET;
        StorySession notes=investigate(false,false);notes.toggleNotes();choice(notes,"BOOK");drain(notes);choice(notes,"CHO-REG-CLOSE");drain(notes);assert notes.state().phenomenon()==Phenomenon.ACTIVE && notes.state().bookCoverClosed();
        checkNamTopics();
        checkLeaveConversation();
        checkLockPickModel();
        checkOptionalRoutes();
        checkCabinetAfterFire();
        checkOxygen();
        checkMissingAndPermutations();
        checkRemainingBlocks(fixtures,assets,catalog);
        checkInvalidSnapshots();
        checkGuardRoomGeometry();
        checkSaves(fixtures);
        SaveChecks.run(fixtures);
        Path endingsFolder = Files.createTempDirectory(fixtures, "ending-history-");
        Path slot = endingsFolder.resolve("slot.json");
        SaveStore endings = new SaveStore(slot);
        StorySession cc = finalWithHistory(endings);
        checkLockedC(cc);
        endings.recordCompletedEnding(b.state().ending());
        checkLockedC(finalWithHistory(new SaveStore(slot)));
        endings.recordCompletedEnding(a.state().ending());
        endings.recordCompletedEnding(a.state().ending());
        endings.delete(false);
        // A and B done, but this run never heard side B: still no C.
        checkLockedC(finalWithHistory(new SaveStore(slot)));
        checkEndingC(new SaveStore(slot));

        Path disabledFile = Files.createTempFile(fixtures, "world-without-c-", ".json");
        SceneCatalog original = world;
        try {
            String worldJson = Files.readString(assets.resolve(catalog.path("story.world")));
            Files.writeString(disabledFile, worldJson.replace("\"enableC\": true", "\"enableC\": false"));
            world = SceneCatalog.load(new FileHandle(disabledFile.toFile()), catalog);
            history = endings::hasCompletedRequiredEndings;
            StorySession off = ready(false);
            assert !off.state().reached(Event.SIDE_B_HEARD) : "No side B while C is disabled";
            off.interact("desk");
            drain(off);
            checkLockedC(off);
        } finally {
            world = original;
            history = () -> false;
            Files.deleteIfExists(disabledFile);
            try (var files = Files.list(endingsFolder)) {
                for (Path file : files.toList()) Files.delete(file);
            }
            Files.delete(endingsFolder);
        }
        StoryFuzzChecks.run(fixtures, content, world, 200, 40000);
        Set<String> missing=new TreeSet<>(content.blockIds());missing.removeAll(visited);System.out.println("Unvisited story blocks: "+missing);
        System.out.println("Authored runtime block coverage: "+visited.size()+"/"+content.blockIds().size());
        System.out.println("Story runtime checks passed: full A, early/late B, owned/unheard gate, reopen cancel, NPC topics, notes/book.");
    }
    private static StorySession finalWithHistory(SaveStore endings) {
        StorySession ready = ready(false);
        StorySession session = new StorySession(content, world, ready.state(),
            (room, spawn) -> world.scene(room).spawn(spawn), visited::add, endings::hasCompletedRequiredEndings);
        session.interact("desk");
        drain(session);
        return session;
    }

    private static void checkLockedC(StorySession session) {
        assertChoices(session, "C6-01-CHOICE03", "C6-01-CHOICE04");
        rejectMenuChoice(session, "C6-01-CHOICE06");
        assert !session.director().canBegin(StoryDirector.Action.REQUEST_C);
    }
    /** The run itself unlocks C: side B is heard in C4-05, thầy Hùng denies it in C5-05, then C6-01 offers the register to Nga. */
    private static void checkEndingC(SaveStore endings) {
        history = endings::hasCompletedRequiredEndings;
        StorySession s;
        try { s = ready(false); } finally { history = () -> false; }
        assert s.state().reached(Event.SIDE_B_HEARD) && s.state().reached(Event.HUNG_DENIED_SIDE_B) : s.state().events();
        assert visited.containsAll(List.of("C4-05-SIDEB", "C4-05-SIDEB-TAPE", "C4-05-SIDEB-REACT", "C5-05-DENY", "C5-05-SIGN", "C5-06-RULE"));
        assert s.state().knows(Clue.CASSETTE_CONTENT) && s.state().knows(Clue.SIGNED_ADDENDUM);

        // Heard but not denied: no C.
        String snapshot = ProgressSnapshot.encode(s.state());
        GameState undenied = ProgressSnapshot.decode(snapshot.replace(",\"HUNG_DENIED_SIDE_B\"", "").replace("\"HUNG_DENIED_SIDE_B\",", ""), "undenied");
        assert undenied.reached(Event.SIDE_B_HEARD) && !undenied.reached(Event.HUNG_DENIED_SIDE_B);
        StorySession locked = new StorySession(content, world, undenied, (room, spawn) -> world.scene(room).spawn(spawn), visited::add, () -> true);
        locked.interact("desk");
        drain(locked);
        checkLockedC(locked);

        s.interact("desk");
        drain(s);
        assertChoices(s, "C6-01-CHOICE03", "C6-01-CHOICE04", "C6-01-CHOICE06");
        assertLocked(s, "C6-01-CHOICE03", "C6-01-CHOICE04");
        rejectMenuChoice(s, "C6-01-CHOICE03");
        rejectMenuChoice(s, "C6-01-CHOICE04");
        assert "FINAL".equals(s.block()) && s.state().requestedEnding() == Ending.NONE : "Locked A/B choices must not start an ending";
        s.choose("C6-01-CHOICE06");
        assert "CONFIRM-C".equals(s.block()) && s.dialogue().getLine().getText().equals(content.text("C6-01-GIVE-TXT01"));
        assertChoices(s, "C6-01-GIVE-CHOICE01", "C6-01-GIVE-CHOICE02");
        choice(s, "C6-01-GIVE-CHOICE02");
        assert "FINAL".equals(s.block()) && !s.ended() && s.state().book() == BookLocation.FINAL_TABLE
            && s.state().requestedEnding() == Ending.NONE : "Quay lại leaves the register where it was";
        s.choose("C6-01-CHOICE06");
        s.choose("C6-01-GIVE-CHOICE01");
        assert "C-01-MAIN".equals(s.block()) && s.state().book() == BookLocation.LAST_DESK && s.state().requestedEnding() == Ending.C;
        drain(s);

        // C-04: control returns in the burning 304, the group follows Linh, Hùng stays at the last desk.
        assert s.exploring() && s.state().escaping() && s.state().room() == RoomId.ROOM_304 && s.state().npcStage() == NpcStage.ESCAPE;
        assert s.state().ending() == Ending.NONE && s.fireVisible() && s.oxygenShown() && s.oxygenCapacity() == 60 && s.oxygen() == 60 : s.state().ending() + " / " + s.oxygen();
        assertGroupFollows(s);
        assert s.present("hung") && s.canSave() && "OBJ-18".equals(s.objectiveId());
        s.interact("hung");
        assert s.exploring() : "Nobody stops to talk during the escape";
        resumes(s);

        // Out of oxygen: the whole escape starts again from 304.
        s.interact("door.hall");
        assert "C-04-HALL".equals(s.block()) && s.state().room() == RoomId.HALLWAY : s.block();
        drain(s);
        assertGroupFollows(s);
        s.interact("stairs");
        assert "C-04-STAIRS".equals(s.block()) : s.block();
        drain(s);
        assert "OBJ-18".equals(s.objectiveId()) || "OBJ-03".equals(s.objectiveId());
        s.interact("fire.cabinet");
        assert s.state().reached(Event.ESCAPE_EXTINGUISHER_TAKEN) && "OBJ-03".equals(s.objectiveId());
        resumes(s);
        s.breathe(s.oxygen() + 1);
        assert s.suffocated() && !s.canSave();
        s.retryAfterSuffocation();
        assert s.exploring() && s.state().room() == RoomId.ROOM_304 && s.oxygen() == s.oxygenCapacity()
            && !s.state().reached(Event.ESCAPE_EXTINGUISHER_TAKEN) && !s.stairsFireOut() : "Retry starts C-04 over";

        // The run: hallway, extinguisher, a smaller stairs drill that burns breath faster, lobby, key ring.
        s.interact("door.hall");
        assert "C-04-HALL".equals(s.block()) : "Each attempt replays its spoken beats";
        drain(s);
        s.interact("fire.cabinet");
        s.interact("stairs");
        FireExtinguish drill = s.fireExtinguish();
        assert drill != null && drill.flames() < FireExtinguish.FLAMES && s.oxygenRate() > 1 : "Fewer flames, faster breath";
        drain(s);
        assert s.exploring() && s.state().reached(Event.ESCAPE_STAIRS_CLEAR) && s.stairsFireOut() && s.fireVisible();
        resumes(s);
        s.interact("stairs");
        assert s.state().room() == RoomId.GROUND_FLOOR && "C-04-LOBBY".equals(s.block()) : s.block();
        drain(s);
        assertGroupFollows(s);
        s.interact("guard.door");
        assert s.exploring() && s.state().room() == RoomId.GROUND_FLOOR : "The guard room burns";
        s.interact("gate");
        assert "C-04-GATE".equals(s.block()) : s.block();
        for (int i = 0; i < 20 && s.gateLock() == null; i++) { s.update(5); s.advance(); }
        GateLock ring = s.gateLock();
        assert ring != null && s.oxygenRate() == 1 && !s.canSave() : "Breath keeps falling at the gate";
        float before = s.oxygen();
        s.breathe(1);
        assert s.oxygen() < before;
        ring.move(-1, 0, .38f);
        assert ring.upperAligned() && !ring.lowerAligned();
        assert !ring.move(0, 0, 1) && ring.cleared() == 0 && !s.finishGateLock();
        solveGate(ring);
        assert ring.open() && !s.state().reached(Event.OUTSIDE_ALL);
        assert s.finishGateLock() && !s.finishGateLock() : "The gate opens once";
        assert "C-05-MAIN".equals(s.block()) && s.state().reached(Event.OUTSIDE_ALL) && !s.oxygenShown();
        boolean cut = false;
        for (int i = 0; i < 40 && s.dialogue().isActive(); i++) {
            String line = s.dialogue().getLine().getId();
            if ("C-05-MAIN-E08".equals(line)) {
                cut = true;
                assert s.state().room() == RoomId.ROOM_304 && s.present("hung") && s.fireVisible() : "Cut back into the burning 304";
            }
            assert s.state().ending() == Ending.NONE : "Ending C is recorded only at the end of C-05, not at " + line;
            s.update(5);
            s.advance();
        }
        assert cut && s.ended() && s.state().ending() == Ending.C && s.state().reached(Event.OUTSIDE_ALL);
        GameState decoded = ProgressSnapshot.decode(ProgressSnapshot.encode(s.state()), "C ending");
        assert decoded.ending() == Ending.C;
        visited.addAll(List.of("C-04-HALL", "C-04-STAIRS", "C-04-LOBBY", "C-04-GATE", "C-05-MAIN"));
    }
    static void solveGate(GateLock gate) {
        int clicks = 0;
        for (int i = 0; i < 600 && !gate.open(); i++) {
            float h = gate.upperAligned() ? 0 : Math.signum(gate.upperMark() - gate.upper());
            float v = gate.lowerAligned() ? 0 : Math.signum(gate.lowerMark() - gate.lower());
            if (gate.move(h, v, 1f / 60)) clicks++;
        }
        assert gate.open() && clicks == 3;
        assert !gate.move(0, 0, 1);
    }

    private static void assertGroupFollows(StorySession s) {
        assert s.followers().size() == 3 && s.followers().containsAll(List.of("trang", "duc", "nam")) : s.followers();
    }
    /** Saving mid C-04 and loading keeps every escape milestone. */
    private static void resumes(StorySession s) {
        assert s.canSave();
        GameState loaded = ProgressSnapshot.decode(ProgressSnapshot.encode(s.state()), "mid escape");
        ProgressSnapshot.validateForResume(loaded);
        assert loaded.events().equals(s.state().events()) && loaded.escaping() && loaded.book() == BookLocation.LAST_DESK;
    }
    private static void checkRegisterTilt(boolean classPhotoFirst) {
        StorySession session = newGame();
        if (classPhotoFirst) {
            session.interact("photo");
            drain(session);
        }
        session.interact("desk");
        String previousLine = null;
        for (int i = 0; i < 30 && !session.registerTiltActive(); i++) {
            var line = session.dialogue().getLine();
            assert !line.getText().toLowerCase(Locale.ROOT).contains("có mặt") : "Ink shown before tilting";
            if ("C1-04-READ-D08".equals(line.getId())) assert "C1-04-READ-D06".equals(previousLine);
            previousLine = line.getId();
            advanceOneLine(session);
        }
        assert "C1-04-READ-D08".equals(previousLine) && session.registerTiltActive();
        assert session.registerTilt() == 0f && session.registerInkVisibility() == 0f;
        assert !session.photographRegister() && !session.canSave();
        session.tiltRegister(-1f, 2f);
        assert session.registerTilt() == -1f && !session.canPhotographRegister();
        session.tiltRegister(1f, 1f);
        assert session.registerInkVisibility() > 0f && session.registerInkVisibility() < 1f;
        assert !session.photographRegister();
        session.tiltRegister(1f, 1f);
        assert session.registerTilt() == 1f && session.canPhotographRegister();
        session.update(30f);
        session.advance();
        session.toggleNotes();
        session.interact("photo");
        assert session.registerTiltActive() && !session.isNotes();
        assert !session.state().knows(Clue.ALTERED_REGISTER);
        boolean captured = session.photographRegister();
        assert captured && !session.photographRegister();
        assert "C1-04-READ-E09".equals(session.cue());
        session.advance();
        session.update(0.2f);
        assert "C1-04-READ-E09".equals(session.cue());
        session.update(0.21f);
        assert session.dialogue().getLine().getId().equals("C1-04-READ-D07");
        session.advance();
        assert session.dialogue().getLine().getId().equals("C1-04-READ-T02__4");
        assert !session.state().knows(Clue.ALTERED_REGISTER) && !session.canSave();

        boolean photoBranch = false;
        for (int i = 0; i < 50 && !session.exploring(); i++) {
            photoBranch |= "C1-04-PHOTO".equals(session.block());
            advanceOneLine(session);
        }
        assert photoBranch == classPhotoFirst && session.state().knows(Clue.CLASS_PHOTO) == classPhotoFirst;
        assert session.canSave() && session.state().knows(Clue.ALTERED_REGISTER);
        session.toggleNotes();
        session.choose("REGISTER");
        boolean foundInk = false;
        for (int i = 0; i < 10 && "REGISTER".equals(session.block()); i++) {
            assert !session.registerTiltActive();
            foundInk |= content.text("DOC-REGISTER-05").equals(session.dialogue().getCurrentLine());
            session.advance();
        }
        assert foundInk && "NOTES".equals(session.block());
    }
    private static void advanceOneLine(StorySession session) {
        boolean automatic = session.dialogue().getLine().isAutomatic();
        session.update(5f);
        if (!automatic) session.advance();
    }
    private static void checkNamTopics() {
        StorySession session = investigate(false, false);
        go(session, RoomId.GUARD_ROOM);
        session.interact("nam");
        drain(session);
        assertChoices(session, "CHO-NAM-RECORDS", "CHO-NAM-LEAVE");
        rejectMenuChoice(session, "CHO-NAM-BAT");
        choice(session, "CHO-NAM-RECORDS");
        assert session.state().knows(Clue.EVACUATION_AND_REPORT);
        assert !session.director().canBegin(StoryDirector.Action.READ_RECORDS);
        session.interact("nam");
        drain(session);
        assert session.exploring();
        session.interact("records");
        assert "RECORDS".equals(session.block());
        drain(session);

        go(session, RoomId.ROOM_304);
        session.interact("crate");
        drain(session);
        session.interact("player");
        drain(session);
        go(session, RoomId.GUARD_ROOM);
        session.interact("nam");
        drain(session);
        assertChoices(session, "CHO-NAM-BAT", "CHO-NAM-LEAVE");
        rejectMenuChoice(session, "CHO-NAM-RECORDS");
        // C4-04: bà Năm only points at her cabinet; the key is at her home, so no batteries from the talk.
        choice(session, "CHO-NAM-BAT");
        assert !session.state().has(Item.BATTERY_PACK) && session.state().reached(Event.BATTERY_CABINET_KNOWN);
        assert "OBJ-11A".equals(session.objectiveId()) : session.objectiveId();
        assert !session.director().canBegin(StoryDirector.Action.RECEIVE_BATTERIES) : "Talking never hands over the batteries";
        session.interact("nam");
        assert "RE-NAM-LOCK".equals(session.block()) : session.block();
        drain(session);
        assert session.exploring() : "Asked once: no battery topic is offered again";

        session.interact("guard.cabinet");
        assert "RE-GCAB-NEED-BOTH".equals(session.block()) : session.block();
        drain(session);
        session.interact("guard.table");
        assert "C4-04-HAIRPIN".equals(session.block()) : session.block();
        drain(session);
        assert session.state().has(Item.HAIRPIN) && session.exploring();
        session.interact("guard.table");
        assert "RE-GTABLE-TAKEN".equals(session.block());
        drain(session);
        session.interact("guard.cabinet");
        assert "RE-GCAB-NEED-SCREWDRIVER".equals(session.block()) : session.block();
        drain(session);
        // A save with one tool in hand resumes with it.
        GameState holding = ProgressSnapshot.decode(ProgressSnapshot.encode(session.state()), "Năm hairpin");
        ProgressSnapshot.validateForResume(holding);
        assert holding.has(Item.HAIRPIN) && !holding.has(Item.SCREWDRIVER);
        session.interact("guard.drawer");
        assert "C4-04-DRAWER".equals(session.block());
        drain(session);
        assert session.state().has(Item.SCREWDRIVER);
        session.interact("guard.drawer");
        assert "RE-GDRAWER-TAKEN".equals(session.block());
        drain(session);

        // Four oversets break the hairpin; another one comes from the same box.
        session.interact("guard.cabinet");
        assert "C4-04-PICK".equals(session.block());
        while (session.dialogue().isActive()) { session.update(5); session.advance(); }
        LockPick lock = session.lockPick();
        assert lock != null && !session.exploring() && !session.canSave() && !session.finishLockPick();
        for (int miss = 0; miss < LockPick.MAX_MISTAKES; miss++) {
            lock.lift(true, 10f);
            assert lock.mistakes() == miss + 1 && lock.height(lock.selected()) == 0;
            lock.lift(true, 10f);
            assert lock.mistakes() == miss + 1 : "Holding through an overset never costs a second mistake";
            lock.lift(false, 0);
        }
        assert lock.state() == LockPick.State.BROKEN && session.finishLockPick() && "C4-04-BREAK".equals(session.block());
        drain(session);
        assert session.exploring() && !session.state().has(Item.HAIRPIN) && session.state().has(Item.SCREWDRIVER);
        session.interact("guard.cabinet");
        assert "RE-GCAB-NEED-HAIRPIN".equals(session.block());
        drain(session);
        session.interact("guard.table");
        assert "C4-04-HAIRPIN".equals(session.block());
        drain(session);
        session.interact("guard.cabinet");
        drain(session);
        assert session.state().has(Item.BATTERY_PACK) && session.state().batteryLocation() == BatteryLocation.CARRIED;
        assert !session.state().has(Item.SCREWDRIVER) && !session.state().has(Item.HAIRPIN) : "The tools go back to bà Năm";
        assert "OBJ-12".equals(session.objectiveId());
        assert !session.director().canBegin(StoryDirector.Action.RECEIVE_BATTERIES);
        for (String done : List.of("guard.cabinet", "guard.drawer", "guard.table")) {
            session.interact(done);
            assert session.block().startsWith("RE-G") && session.block().endsWith("-DONE") : session.block();
            drain(session);
        }
        GameState saved = ProgressSnapshot.decode(ProgressSnapshot.encode(session.state()), "Năm topics");
        StorySession resumed = new StorySession(content, world, saved, (room, spawn) -> {});
        resumed.interact("nam");
        drain(resumed);
        assert resumed.exploring();
    }
    /** Esc may drop reminders, documents, leave-able menus and E scenes that recorded nothing yet; never a half-applied scene. */
    private static void checkLeaveConversation() {
        StorySession s = newGame();
        String before = ProgressSnapshot.encode(s.state());
        s.interact("window");
        assert s.canLeaveConversation() && s.leaveConversation() && s.exploring() && s.block() == null;
        assert before.equals(ProgressSnapshot.encode(s.state())) : "Leaving a reminder changed progress";
        s.interact("photo");
        assert s.block().startsWith("C1-02-") && s.leaveConversation() && s.exploring();
        assert before.equals(ProgressSnapshot.encode(s.state())) : "Leaving an object scene before it records changed progress";
        s.interact("photo");
        while (s.dialogue().isActive() && before.equals(ProgressSnapshot.encode(s.state()))) {
            assert s.canLeaveConversation() : "Unrecorded scene line must be leavable: " + s.block();
            if (!s.dialogue().getLine().getChoices().isEmpty()) choice(s, s.dialogue().getLine().getChoices().get(0).getId());
            else advanceOneLine(s);
        }
        assert s.state().knows(Clue.CLASS_PHOTO);
        if (s.dialogue().isActive()) {
            String scene = s.block();
            assert !s.canLeaveConversation() && !s.leaveConversation() && scene.equals(s.block()) : "Recorded scene was left: " + scene;
        }
        drain(s);
        s.toggleNotes();
        assert "NOTES".equals(s.block()) && s.leaveConversation() && s.exploring() && !s.isNotes();

        StorySession nam = investigate(false, false);
        go(nam, RoomId.GUARD_ROOM);
        nam.interact("nam");
        assert nam.canLeaveConversation() && nam.leaveConversation() && nam.exploring();
        nam.interact("nam");
        drain(nam);
        assertChoices(nam, "CHO-NAM-RECORDS", "CHO-NAM-LEAVE");
        assert nam.leaveConversation() && nam.exploring() && !nam.state().knows(Clue.EVACUATION_AND_REPORT);
        nam.interact("nam");
        drain(nam);
        assertChoices(nam, "CHO-NAM-RECORDS", "CHO-NAM-LEAVE");
        choice(nam, "CHO-NAM-RECORDS");
        assert nam.state().knows(Clue.EVACUATION_AND_REPORT);

        StorySession decide = toDecision();
        assert "DECIDE".equals(decide.block()) && !decide.leaveConversation() && "DECIDE".equals(decide.block());
    }
    /** C4-04 lock model alone: setting, early release, overset and the pin order are independent of the story. */
    private static void checkLockPickModel() {
        LockPick lock = new LockPick();
        lock.select(-1);
        assert lock.selected() == 0;
        lock.lift(true, lock.low(0) / LockPick.LIFT_SPEED * .5f);
        lock.select(1);
        assert lock.selected() == 0 : "No switching pins while one is lifted";
        lock.lift(false, 0);
        assert !lock.isSet(0) && lock.height(0) == 0 && lock.feedback() == LockPick.Feedback.DROPPED && lock.mistakes() == 0;
        lock.lift(true, (lock.low(0) + lock.high(0)) / 2 / LockPick.LIFT_SPEED);
        assert lock.inBand();
        lock.lift(false, 0);
        assert lock.isSet(0) && lock.feedback() == LockPick.Feedback.SET && lock.selected() == 1;
        lock.select(-1);
        assert lock.selected() == 1 : "Set pins are skipped";
        lock.select(1);
        lock.select(1);
        assert lock.selected() == 3;
        lock.lift(true, 10);
        assert lock.mistakes() == 1 && lock.feedback() == LockPick.Feedback.OVERSET && !lock.isSet(3);
        lock.lift(false, 0);
        lock.lift(true, Float.NaN);
        assert lock.height(3) == 0;
        for (int i = 0; i < LockPick.PINS && lock.picking(); i++) setSelectedPin(lock);
        assert lock.state() == LockPick.State.OPEN && lock.setCount() == LockPick.PINS;
        lock.lift(true, 1);
        lock.select(-1);
        assert lock.state() == LockPick.State.OPEN : "A finished lock ignores input";
    }
    /** Lifts the selected pin in small steps and releases it inside its band. */
    private static void setSelectedPin(LockPick lock) {
        for (int step = 0; step < 1000 && !lock.inBand(); step++) lock.lift(true, .01f);
        assert lock.inBand();
        lock.lift(false, 0);
    }
    static void solveLockPick(StorySession session) {
        LockPick lock = session.lockPick();
        assert !session.exploring() && !session.canSave() && !session.finishLockPick();
        while (lock.picking()) setSelectedPin(lock);
        assert lock.state() == LockPick.State.OPEN && session.finishLockPick();
    }
    /** Talks to bà Năm's cabinet with both tools after she pointed at it (CHO-NAM-BAT already chosen). */
    static void pickBatteries(StorySession s) {
        assert s.state().room() == RoomId.GUARD_ROOM && s.state().pickingBatteryCabinet();
        s.interact("guard.drawer");drain(s);
        s.interact("guard.table");drain(s);
        s.interact("guard.cabinet");drain(s);
        assert s.state().has(Item.BATTERY_PACK) && s.exploring();
    }
    private static void assertChoices(StorySession session, String... ids) {
        assert session.dialogue().isActive() : "Expected active choice menu";
        var actual = session.dialogue().getLine().getChoices().stream().map(c -> c.getId()).toList();
        assert actual.equals(List.of(ids)) : actual;
    }
    /** On the C route the A and B options stay listed but locked; every other option stays open. */
    private static void assertLocked(StorySession session, String... ids) {
        var locked = session.dialogue().getLine().getChoices().stream().filter(c -> c.isLocked()).map(c -> c.getId()).toList();
        assert locked.equals(List.of(ids)) : locked;
    }
    private static void rejectMenuChoice(StorySession session, String id) {
        long revision = session.dialogue().getRevision();
        try {
            session.choose(id);
            throw new AssertionError("Accepted obsolete choice: " + id);
        } catch (IllegalArgumentException expected) {
            assert session.dialogue().getRevision() == revision;
        }
    }
    private static void checkRetreatDuringInvestigation() {
        StorySession session = investigate(false, false);
        GameState saved = ProgressSnapshot.decode(ProgressSnapshot.encode(session.state()), "Retreat during investigation");
        for (StorySession run : List.of(session, new StorySession(content, world, saved, (room, spawn) -> {}))) {
            assert !run.director().canBegin(StoryDirector.Action.REQUEST_B);
            run.interact("cabinet");
            assert "RE-CABINET-INVESTIGATE".equals(run.block());
            rejectMenuChoice(run, "CHO-CAB-LEAVE");
            drain(run);
            assert run.exploring() && run.state().book() == BookLocation.CARRIED;
            run.interact("desk");
            assert "C6-01-MISS-PHOTO".equals(run.block());
            rejectMenuChoice(run, "C6-01-CHOICE02");
            drain(run);
            assert run.exploring() && "OBJ-14".equals(run.objectiveId());
            assert run.state().requestedEnding() == Ending.NONE;
        }
    }
    private static void checkOptionalRoutes() {
        StorySession s=newGame();s.interact("player");drain(s);s.interact("photo");drain(s);s.interact("desk");drain(s);escapeFire(s);s.interact("board");drain(s);s.interact("guard.door");drain(s);leadGroupUp(s);s.interact("cabinet.upper");drain(s);s.interact("cabinet");drain(s);choice(s,"C3-04-CHOICE02");choice(s,"C3-04-CHOICE03");
        s.interact("duc");drain(s);choice(s,"CHO-DUC-FAMILY");assert s.state().reached(Event.DUC_PHOTO_SEEN);
        go(s,RoomId.GUARD_ROOM);s.interact("records");drain(s);go(s,RoomId.CLASSROOM);s.interact("hung");drain(s);
        assertChoices(s, "C5-01-CHOICE01", "C5-01-CHOICE02", "C5-01-CHOICE06");
        choice(s,"C5-01-CHOICE01");
        assertChoices(s, "C5-01-CHOICE02", "C5-01-CHOICE06");
        rejectMenuChoice(s, "C5-01-CHOICE01");
        choice(s,"C5-01-CHOICE02");
        assert s.exploring();
        s.interact("hung");drain(s);assert s.exploring();
        go(s,RoomId.ROOM_304);s.interact("desk");drain(s);assert s.exploring();
        StorySession family=investigate(false,true);assert family.state().knows(Clue.CLASS_PHOTO)&&family.state().reached(Event.NGA_IDENTIFIED);
        for(boolean reverse:List.of(false,true)) {
            StorySession r=ready(reverse);go(r,RoomId.CLASSROOM);
            r.interact("hung");drain(r);assert r.exploring();
            r.interact("evidence");assert "DOC-SIGNED".equals(r.block());drain(r);
            r.toggleNotes();for(StorySession.Note note:r.notes())assert !note.text().isEmpty();r.toggleNotes();
        }
    }
    private static void checkMissingAndPermutations() {
        StorySession e=newGame();e.interact("door.hall");e.interact("stairs");drain(e);assert !e.state().knows(Clue.ALTERED_REGISTER)&&e.exploring();
        StorySession earlyNews=toDecision();choice(earlyNews,"C3-04-CHOICE02");choice(earlyNews,"C3-04-CHOICE03");go(earlyNews,RoomId.GROUND_FLOOR);earlyNews.interact("board");drain(earlyNews);assert earlyNews.state().reached(Event.NEWSLETTER_READ)&&!earlyNews.state().reached(Event.FINAL_WARNING_DONE);
        StorySession gates=investigate(false,false);gates.interact("desk");drain(gates);assert gates.exploring();
        gates.interact("photo");drain(gates);gates.interact("desk");drain(gates);assert gates.exploring() && "OBJ-08".equals(gates.objectiveId());
        for(int variant=0;variant<24;variant++) {
            boolean recordsFirst=(variant&1)!=0,familyLate=(variant&2)!=0,photoEarly=(variant&4)!=0,exitB=variant>=12;
            StorySession s=investigate(photoEarly,false);
            if(!photoEarly && !familyLate){s.interact("duc");drain(s);choice(s,"CHO-DUC-FAMILY");}
            if(recordsFirst){go(s,RoomId.GUARD_ROOM);s.interact("records");drain(s);go(s,RoomId.ROOM_304);}
            s.interact("player");drain(s); // Alone in investigation, cassette still absent.
            s.interact("crate");drain(s);s.interact("player");drain(s);go(s,RoomId.GUARD_ROOM);s.interact("nam");drain(s);choice(s,"CHO-NAM-BAT");pickBatteries(s);go(s,RoomId.ROOM_304);s.interact("player");drain(s);
            assert !s.director().canBegin(StoryDirector.Action.REQUEST_B);
            if(recordsFirst && s.state().knows(Clue.CLASS_PHOTO)){s.interact("desk");drain(s);assert s.exploring();}
            go(s,RoomId.CLASSROOM);s.interact("hung");drain(s);
            if(recordsFirst)choice(s,"C5-01-CHOICE02");
            choice(s,"C5-01-CHOICE03");assert s.state().reached(Event.HUNG_CONFESSION_DONE);
            assert !s.director().canBegin(StoryDirector.Action.CONFESS);
            if (s.state().knows(Clue.CLASS_PHOTO) && s.state().knows(Clue.EVACUATION_AND_REPORT)) {
                assertChoices(s, "C5-01-CHOICE04", "C5-01-CHOICE06");
                rejectMenuChoice(s, "C5-01-CHOICE03");
                rejectMenuChoice(s, "C5-01-CHOICE01");
                rejectMenuChoice(s, "C5-01-CHOICE02");
                choice(s, "C5-01-CHOICE06");
            } else assert s.exploring();
            if(s.state().knows(Clue.CLASS_PHOTO)&&s.state().knows(Clue.EVACUATION_AND_REPORT)){go(s,RoomId.ROOM_304);s.interact("desk");drain(s);assert s.exploring();go(s,RoomId.CLASSROOM);}
            if(familyLate){s.interact("duc");drain(s);choice(s,"CHO-DUC-FAMILY");assert s.state().room()==RoomId.ROOM_304&&!s.present("duc")&&s.state().reached(Event.DUC_PHOTO_SEEN);go(s,RoomId.CLASSROOM);}
            if(!recordsFirst){s.interact("hung");drain(s);assert s.exploring() && !s.director().canBegin(StoryDirector.Action.SIGN);go(s,RoomId.GUARD_ROOM);s.interact("records");drain(s);go(s,RoomId.CLASSROOM);}
            s.interact("hung");drain(s);choice(s,"C5-01-CHOICE04");assert s.state().reached(Event.FINAL_WARNING_DONE)&&s.exploring();
            ProgressSnapshot.validateForResume(s.state());GameState restored=ProgressSnapshot.decode(ProgressSnapshot.encode(s.state()),"permutation "+variant);assert restored.completedSteps().equals(s.state().completedSteps());
            s.interact("hung");drain(s);assert s.exploring();go(s,RoomId.ROOM_304);s.interact("desk");drain(s);choice(s,exitB?"C6-01-CHOICE04":"C6-01-CHOICE03");if(exitB)walkOutB(s,true);assert s.ended()&&s.state().ending()==(exitB?Ending.B:Ending.A);
        }
    }
    private static void checkRemainingBlocks(Path fixtures,Path assets,AssetCatalog assetsCatalog) throws Exception {
        StorySession photo=newGame();photo.interact("desk");drain(photo);escapeFire(photo);go(photo,RoomId.ROOM_304);photo.interact("photo");drain(photo);assert photo.state().knows(Clue.CLASS_PHOTO);go(photo,RoomId.GROUND_FLOOR);photo.interact("board");drain(photo);
        // Đức now joins in the guard room, and C3-01 holds every other interaction until the exit test, so the
        // newsletter is read before he is with the group. C2-03-DUC stays a defensive branch; drive it directly.
        StorySession withDuc=newGame();withDuc.interact("desk");drain(withDuc);escapeFire(withDuc);
        withDuc.state().events.add(Event.DUC_MET);withDuc.state().npcStage=NpcStage.GROUP;
        assert withDuc.present("duc");withDuc.interact("board");drain(withDuc);assert visited.contains("C2-03-DUC");
        StorySession owned=investigate(false,false);owned.interact("crate");drain(owned);owned.interact("duc");drain(owned);choice(owned,"CHO-DUC-FAMILY");assert owned.state().has(Item.CASSETTE)&&!owned.state().knows(Clue.CASSETTE_CONTENT);
        // Source always places DUC at 304 for the first tape/power check. These ALONE
        // variants are defensive authored branches; exercise them with an absent-NPC config.
        com.badlogic.gdx.utils.JsonValue data=new com.badlogic.gdx.utils.JsonReader().parse(Files.readString(assets.resolve(assetsCatalog.path("story.world"))));
        com.badlogic.gdx.utils.JsonValue placements=data.get("placements").get("INVESTIGATE");for(com.badlogic.gdx.utils.JsonValue p=placements.child;p!=null;){var next=p.next;if(p.getString("id").equals("duc"))p.remove();p=next;}
        Path absent=Files.createTempFile(fixtures,"world-absent-",".json");SceneCatalog previous=world;
        try{Files.writeString(absent,data.toJson(com.badlogic.gdx.utils.JsonWriter.OutputType.json));world=SceneCatalog.load(new FileHandle(absent.toFile()),assetsCatalog);StorySession alone=investigate(false,false);alone.interact("crate");drain(alone);alone.interact("player");drain(alone);assert alone.state().reached(Event.RECORDER_CHECKED);}
        finally{world=previous;Files.deleteIfExists(absent);}
    }
    private static void checkInvalidSnapshots() {
        GameState ghost=new GameState();ghost.completed.add(StoryDirector.Action.PHOTO.contentId());rejectSnapshot(ghost);
        GameState noOpening=new GameState();noOpening.events.add(Event.INITIAL_SCENE_DONE);rejectSnapshot(noOpening);
        GameState wrongStage=ready(false).state();wrongStage.npcStage=NpcStage.INTRO;rejectSnapshot(wrongStage);
        GameState falseExit=new GameState();falseExit.events.add(Event.OUTSIDE_ALL);falseExit.npcStage=NpcStage.EXIT_B;rejectSnapshot(falseExit);
    }
    private static void rejectSnapshot(GameState state) {try{ProgressSnapshot.decode(ProgressSnapshot.encode(state),"invalid fixture");throw new AssertionError("Inconsistent snapshot accepted");}catch(IllegalArgumentException expected){}}
    // A reminder that mixes narration with a named line must not show the narration as the speaker name.
    private static void checkSpokenLines() {
        assert StorySession.spokenLines(content.text("RE-GATE-LOOP")).getFirst().getSpeaker().isEmpty();
        assert StorySession.spokenLines(content.text("RE-NAM-KEY")).getFirst().getSpeaker().equals("Bà Năm");
    }
    private static void checkGuardRoomGeometry() {
        var room = world.scene(RoomId.GUARD_ROOM);
        assert !world.canStand(room, 12, 200) : "Guard room west wall";
        assert !world.canStand(room, 610, 200) : "Guard room east wall";
        assert !world.canStand(room, 310, 12) : "Former guard-room exit";
        assert !world.canStand(room, 200, 390) && !world.canStand(room, 420, 390) : "Guard room north wall";
        assert world.canStand(room, 305, 380) && !world.canStand(room, 305, 405) : "North doorway threshold";
        var door = room.object("door.hall");
        assert door.bounds().contains(315, 380) && !door.bounds().contains(315, 25);
        assert door.target.equals("GROUND_FLOOR") && door.spawn.equals("guard");

        var state = new GameState();
        state.enteredRoom(RoomId.GUARD_ROOM);
        var saved = new SaveStore.Loaded(state, 310, 12, "down");
        var resolved = SaveStore.resolvePosition(saved, world);
        var entry = room.spawn("entry");
        assert resolved.x() == entry.x && resolved.y() == entry.y;
        assert resolved.state() == saved.state() && resolved.playthroughId().equals(saved.playthroughId());
        var onFloor = new SaveStore.Loaded(state, 310, 120, "up");
        assert SaveStore.resolvePosition(onFloor, world) == onFloor;
    }
    private static void checkSaves(Path fixtures) throws Exception {
        Path folder=Files.createTempDirectory(fixtures,"save-check-");Path file=folder.resolve("slot.json");SaveStore store=new SaveStore(file);
        try {
            try{store.load(world);throw new AssertionError("Missing save accepted");}catch(IllegalArgumentException expected){}
            StorySession s=investigate(false,false);SceneCatalog.Point p=world.scene(s.state().room()).spawn("entry");store.save(s,p.x,p.y,"left",world);String original=Files.readString(file);
            SaveStore.Loaded read=store.load(world);StorySession restored=new StorySession(content,world,read.state(),(room,spawn)->world.scene(room).spawn(spawn));assert restored.canSave()&&restored.state().book()==BookLocation.CARRIED&&read.facing().equals("left");
            restored.interact("crate");try{store.save(restored,p.x,p.y,"left",world);throw new AssertionError("Mid-dialogue save accepted");}catch(IllegalStateException expected){}assert Files.readString(file).equals(original);drain(restored);assert restored.state().has(Item.CASSETTE);
            store.save(restored,p.x,p.y,"up",world);assert store.load(world).state().has(Item.CASSETTE);
            StorySession mature=ready(false);SceneCatalog.Point checkpoint=world.scene(mature.state().room()).spawn("entry");store.save(mature,checkpoint.x,checkpoint.y,"up",world);var matureLoad=store.load(world);StorySession continued=new StorySession(content,world,matureLoad.state(),(room,spawn)->world.scene(room).spawn(spawn),visited::add);continued.interact("desk");drain(continued);choice(continued,"C6-01-CHOICE03");assert continued.ended()&&continued.state().ending()==Ending.A;
            Files.writeString(file,"{broken");try{store.load(world);throw new AssertionError("Corrupt save accepted");}catch(IllegalArgumentException expected){}
            Files.writeString(file,original.replace("\"version\":2","\"version\":99"));try{store.load(world);throw new AssertionError("Future save accepted");}catch(IllegalArgumentException expected){}
            com.badlogic.gdx.utils.Json json=new com.badlogic.gdx.utils.Json();SaveStore.Data outside=json.fromJson(SaveStore.Data.class,original);outside.x=99999;Files.writeString(file,json.toJson(outside));try{store.load(world);throw new AssertionError("Outside save accepted");}catch(IllegalArgumentException expected){}
        }finally{Files.deleteIfExists(file);Files.deleteIfExists(store.backupPath());Files.deleteIfExists(folder);}
    }
    /**
     * C1-04 ends in the burning hallway: the stairs stay blocked until Linh takes the extinguisher from the
     * cabinet beside Trang and puts the fire out; then the stairs lead straight to the lobby, and the gate
     * still keeps everyone in.
     */
    static void escapeFire(StorySession s) {
        assert s.exploring() && s.state().room()==RoomId.HALLWAY && s.fireActive() : s.block()+" "+s.state().room();
        assert s.state().reached(Event.FIRE_WOKE) && s.state().npcStage()==NpcStage.FIRE && "OBJ-02".equals(s.objectiveId()) : s.objectiveId();
        assert !s.present("duc") : "Đức waits in the guard room, not upstairs";
        trangSays(s,"RE-TRANG-FIRE");
        s.interact("stairs");assert "RE-FIRE-STAIRS".equals(s.block()) : s.block();drain(s);
        assert s.state().room()==RoomId.HALLWAY && s.fireActive();
        s.interact("door.304");assert "C2-01-DOOR".equals(s.block()) : s.block();
        assert s.leaveConversation() && !s.state().reached(Event.FIRE_DOOR_CHECKED);
        s.interact("door.304");assert "C2-01-DOOR-T01".equals(s.dialogue().getLine().getId());
        s.advance();assert "C2-01-DOOR-D02".equals(s.dialogue().getLine().getId());
        s.advance();assert "C2-01-DOOR-D03".equals(s.dialogue().getLine().getId());
        drain(s);
        assert ProgressSnapshot.decode(ProgressSnapshot.encode(s.state()), "checked fire door").reached(Event.FIRE_DOOR_CHECKED);
        s.interact("door.304");assert "RE-FIRE-304-REPEAT".equals(s.block()) : s.block();drain(s);
        assert s.state().room()==RoomId.HALLWAY;
        var cabinet=world.scene(RoomId.HALLWAY).object("fire.cabinet");
        assert s.available(cabinet);
        assert "inspection.fire_cabinet_open".equals(StoryWorldView.inspectionAsset(cabinet,s.state())) : "Open in the hallucination";
        s.interact("fire.cabinet");assert "C2-01-TAKE".equals(s.block()) : s.block();drain(s);
        assert s.state().reached(Event.EXTINGUISHER_TAKEN) && !s.available(cabinet) && "OBJ-03".equals(s.objectiveId());
        trangSays(s,"RE-TRANG-SPRAY");
        s.interact("stairs");assert "C2-02-AIM".equals(s.block()) : s.block();drain(s);
        assert s.exploring() && s.state().reached(Event.FIRE_OUT) && !s.fireActive() && s.state().room()==RoomId.HALLWAY;
        assert "OBJ-04".equals(s.objectiveId()) && !s.available(cabinet);
        // Only the stairs are clear: the rest of the hallway (and room 304) still burns until bà Năm.
        assert s.fireVisible() && s.stairsFireOut();
        s.interact("door.304");assert "RE-FIRE-304-AFTER".equals(s.block()) : s.block();drain(s);
        assert s.state().room()==RoomId.HALLWAY && s.exploring();
        trangSays(s,"RE-TRANG-DOWN");
        s.interact("stairs");assert s.exploring() && s.state().room()==RoomId.GROUND_FLOOR : "Stairs lead straight to the lobby: "+s.block();
        s.interact("gate");assert "RE-GATE-LOOP".equals(s.block()) : s.block();drain(s);
        assert s.state().room()==RoomId.GROUND_FLOOR && s.exploring();
        // Going back up replays nothing; the stairs stay open while the rest still burns.
        s.interact("stairs.up");drain(s);assert s.exploring() && s.state().room()==RoomId.HALLWAY && !s.fireActive() && s.fireVisible();
        s.interact("stairs");assert s.exploring() && s.state().room()==RoomId.GROUND_FLOOR : s.block();
    }
    /** After the calm hallway disproves the fire the extinguisher is back in its cabinet; looking at it changes nothing. */
    static void checkCabinetAfterFire() {
        var cabinet=world.scene(RoomId.HALLWAY).object("fire.cabinet");
        StorySession s=investigate(false,false);
        assert s.exploring() && s.state().room()==RoomId.ROOM_304 : s.block();
        s.interact("door.hall");assert s.exploring() && s.state().room()==RoomId.HALLWAY : s.block();
        assert s.available(cabinet) && !s.fireVisible();
        assert "inspection.fire_cabinet".equals(StoryWorldView.inspectionAsset(cabinet,s.state())) : "The real cabinet is shut";
        var events=Set.copyOf(s.state().events());var clues=Set.copyOf(s.state().clues());
        s.interact("fire.cabinet");assert "RE-FIRE-CABINET".equals(s.block()) : s.block();drain(s);
        assert s.exploring() && events.equals(s.state().events()) && clues.equals(s.state().clues());
        s.interact("fire.cabinet");assert "RE-FIRE-CABINET".equals(s.block()) : "Reopens on a new press: "+s.block();drain(s);
    }
    /** Breath runs only while exploring the burning hallway or in the drill; out of breath is a game over with retry. */
    static void checkOxygen() {
        StorySession s=newGame();s.interact("desk");drain(s);
        float full=StorySession.OXYGEN_SECONDS;
        assert s.exploring() && s.fireActive() && s.oxygenActive() && s.oxygen()==full;
        s.breathe(10);assert s.oxygen()==full-10 : s.oxygen();
        s.toggleNotes();assert s.oxygenRate()==StorySession.OXYGEN_TALK_RATE;s.breathe(3);assert Math.abs(s.oxygen()-(full-11))<1e-3 : "Notes cost a third: "+s.oxygen();s.toggleNotes();
        s.interact("fire.cabinet");assert "C2-01-TAKE".equals(s.block()) && s.oxygenRate()==StorySession.OXYGEN_TALK_RATE;s.breathe(3);assert Math.abs(s.oxygen()-(full-12))<1e-3 : "Dialogue costs a third: "+s.oxygen();
        s.breathe(full*10);assert !s.suffocated() && s.oxygen()==1 : "A talk never ends the run mid-line: "+s.oxygen();
        drain(s);assert s.exploring() && s.oxygenRate()==1;s.breathe(.5f);assert s.oxygen()==.5f;
        s.breathe(full);
        assert s.suffocated() && s.oxygen()==0 && !s.exploring() && !s.canSave() && !s.oxygenActive();
        s.interact("stairs");assert s.suffocated() && !s.dialogue().isActive() : "No interaction after suffocating";
        s.retryAfterSuffocation();
        assert !s.suffocated() && s.oxygen()==full && s.exploring() && s.state().room()==RoomId.HALLWAY && s.state().reached(Event.EXTINGUISHER_TAKEN);
        // Running out of breath with the pin pulled ends the drill and returns to hallway exploration on retry.
        s.interact("stairs");assert "C2-02-AIM".equals(s.block()) : s.block();
        while(s.dialogue().isActive()){s.update(5);s.advance();}
        FireExtinguish drill=s.fireExtinguish();assert drill!=null && s.oxygenActive();
        drill.pullPin();s.breathe(full+1);assert s.suffocated() && s.fireExtinguish()==null;
        s.retryAfterSuffocation();
        assert s.exploring() && s.block()==null && s.fireExtinguish()==null && s.oxygen()==full;
        assert s.state().room()==RoomId.HALLWAY && s.state().reached(Event.EXTINGUISHER_TAKEN);
        s.interact("stairs");
        drain(s);
        assert s.state().reached(Event.FIRE_OUT) && !s.oxygenActive();s.breathe(full);assert !s.suffocated() : "The cleared stairs end the breath timer";
    }
    public static void drain(StorySession s) {
        for(int i=0;i<3000;i++) {
            if (s.tapeRepair() != null) {
                solveCassetteRepair(s);
                continue;
            }
            if (s.fireExtinguish() != null) {
                solveFireExtinguish(s);
                continue;
            }
            if (s.lockPick() != null) {
                solveLockPick(s);
                continue;
            }
            if (s.tapeSplice() != null) {
                solveTapeSplice(s);
                continue;
            }
            if (s.gateLock() != null) {
                GateLock ring = s.gateLock();
                solveGate(ring);
                s.finishGateLock();
                continue;
            }
            if (!s.dialogue().isActive()) return;
            if(content.blockIds().contains(s.block()))visited.add(s.block());
            if(!s.dialogue().getLine().getChoices().isEmpty()) return;
            if (s.registerTiltActive()) {
                s.tiltRegister(1f, 1f);
                s.photographRegister();
                continue;
            }
            if (s.cassetteControlActive()) {
                s.clickCassetteControl();
                continue;
            }
            s.update(5);s.advance();
        }
        throw new AssertionError("Sequence stuck " + s.block());
    }
    public static void choice(StorySession s,String id) { s.choose(id);drain(s); }
    /** A-02 plays in the guard room with the whole group beside Linh, then the photo beats close the run. */
    static void finishA(StorySession s) {
        s.choose("C6-01-CHOICE03");
        for(int i=0;i<200 && s.dialogue().isActive() && !"A-02-MAIN".equals(s.block());i++){visited.add(s.block());s.update(5);if(!"A-02-MAIN".equals(s.block()))s.advance();}
        assert "A-02-MAIN".equals(s.block()) && "A-02-MAIN-D01".equals(s.dialogue().getLine().getId()) : s.block();
        assert s.state().room()==RoomId.GUARD_ROOM && s.state().npcStage()==NpcStage.EXIT_A : s.state().room()+" "+s.state().npcStage();
        assert s.visibleNpcs().containsAll(List.of("trang","duc","nam","hung")) && !s.present("nga") : s.visibleNpcs();
        assert !s.canSave() && s.state().ending()==Ending.NONE && "OBJ-18".equals(s.objectiveId());
        var lines=content.dialogue("A-02-MAIN");List<String> ids=new ArrayList<>();for(int i=0;i<lines.getLineCount();i++)ids.add(lines.getLine(i).getId());
        int photo=ids.indexOf("A-02-MAIN-T09");
        assert photo>0 && ids.get(photo-1).equals("A-02-MAIN-E08") && ids.get(photo+1).equals("A-02-MAIN-TXT10") && ids.get(photo+2).equals("A-02-MAIN-TXT11") : ids;
        var caption=lines.getLine(photo);
        assert caption.getText().isEmpty() && caption.getDuration()>=1 && !caption.isAutomatic() && "A-02-MAIN-T09".equals(caption.getCue()) : "Photo beat waits for the drawn caption";
        assert !content.text("DOC-PHOTO-FINAL").isBlank();
        drain(s);
        assert s.ended() && s.state().ending()==Ending.A && !s.state().has(Item.CABINET_KEY) && s.state().recordsLocation()==RecordsLocation.CARRIED && s.state().book()==BookLocation.CARRIED;
    }
    /** After the B lock Linh walks to the lobby gate herself; only the gate goes on and nothing is saved mid-ending. */
    static void walkOutB(StorySession s,boolean full) {
        assert s.exploring() && !s.ended() && s.state().room()==RoomId.GROUND_FLOOR && s.state().npcStage()==NpcStage.LEAVE_B : s.block()+" "+s.state().room();
        assert !s.canSave() && "OBJ-18".equals(s.objectiveId()) && s.state().ending()==Ending.NONE;
        assert s.visibleNpcs().containsAll(List.of("trang","duc","nam","hung")) && !s.present("nga") : s.visibleNpcs();
        try { ProgressSnapshot.validateForResume(s.state()); throw new AssertionError("Mid-ending walk must not be resumable"); }
        catch (IllegalArgumentException expected) { }
        for(String door:List.of("stairs.up","door.hung","guard.door")) {
            s.interact(door);assert "RE-B-BACK".equals(s.block()) : door;drain(s);
            assert s.exploring() && s.state().room()==RoomId.GROUND_FLOOR && s.state().npcStage()==NpcStage.LEAVE_B : door;
        }
        s.interact("nam");assert "RE-B-WAIT".equals(s.block());drain(s);assert s.exploring();
        s.interact("gate");assert "B-01-GATE".equals(s.block());drain(s);
        assert s.ended() && s.state().ending()==Ending.B && s.state().room()==RoomId.GUARD_ROOM && s.state().npcStage()==NpcStage.EXIT_B && s.present("nam");
        var lines=content.dialogue("B-02-MAIN");List<String> ids=new ArrayList<>();for(int i=0;i<lines.getLineCount();i++)ids.add(lines.getLine(i).getId());
        assert ids.indexOf("B-02-MAIN-E05")+1==ids.indexOf("B-02-MAIN-E06") && ids.indexOf("B-02-MAIN-E06")+1==ids.indexOf("B-02-MAIN-TXT07") : ids;
        List<String> page=s.leavingNote().text();
        assert page.size()==s.state().clues().size()+1 && page.contains(content.text("NOTE-B-REGISTER")) : page;
        assert page.getLast().equals(content.text(full?"NOTE-B-FULL":"NOTE-B-EARLY")) : page;
        assert full==page.contains(content.text("NOTE-B-SIGNED")) : page;
    }
    // Trang's reminder must point at what is actually open: the cabinet, the fire at the stairs, then the guard room.
    static void trangSays(StorySession s,String id) { assert s.exploring()&&s.present("trang"):"Trang must be available for "+id; s.interact("trang"); assert id.equals(s.block()):"Trang reminder "+s.block()+" instead of "+id; drain(s); }
    public static void go(StorySession s,RoomId room) { assert s.exploring();s.state().enteredRoom(room); }
    /** Whether the player has already reached A and B; true only while a test plays an ending C run. */
    static java.util.function.BooleanSupplier history=()->false;
    public static StorySession newGame() { StorySession s=new StorySession(content,world,new GameState(),(room,spawn)->world.scene(room).spawn(spawn),visited::add,history);s.start(false);drain(s);assert s.exploring();return s; }
    /** The gate shows open from bà Năm's test until the register is taken out again; choosing B keeps it open. */
    private static void checkGateOpen() {
        assert !newGame().state().gateOpen() : "Gate starts shut";
        StorySession stay=toDecision();assert stay.state().gateOpen() : "Gate open after the exit test";
        choice(stay,"C3-04-CHOICE02");drain(stay);choice(stay,"C3-04-CHOICE03");drain(stay);
        assert stay.state().reached(Event.INVESTIGATION_STARTED) && !stay.state().gateOpen() : "Reopening the register shuts the gate";
        StorySession leave=toDecision();choice(leave,"C3-04-CHOICE01");assert leave.state().gateOpen() : "Choosing B keeps the gate open";
    }
    public static StorySession toDecision() {
        StorySession s=newGame();s.interact("desk");drain(s);escapeFire(s);assert s.present("duc")==false;s.interact("guard.door");assert "C2-04-MAIN".equals(s.block()) : s.block();assert s.present("duc") && s.present("nam");drain(s);assert s.state().reached(Event.DUC_MET) && s.state().reached(Event.NAM_MET);
        leadGroupUp(s);s.interact("cabinet");drain(s);assert s.block().equals("DECIDE");return s;
    }
    /** After C3-01 Linh leads the group from the guard room; only the way up to 304 stays open. */
    public static StorySession toEscortLobby() {
        StorySession s=newGame();s.interact("desk");drain(s);escapeFire(s);s.interact("guard.door");drain(s);
        assert s.exploring() && s.state().room()==RoomId.GUARD_ROOM : s.block();
        assert s.followers().containsAll(List.of("trang","duc","nam")) : s.followers();
        assert "OBJ-05A".equals(s.objectiveId()) : s.objectiveId();
        s.interact("door.hall");assert s.exploring() && s.state().room()==RoomId.GROUND_FLOOR : s.block();
        assert s.followers().size()==3 : s.followers();
        s.interact("board");assert "RE-TEST-FIRST".equals(s.block()) : s.block();drain(s);
        return s;
    }
    static void leadGroupUp(StorySession s) {
        assert s.exploring() && s.state().room()==RoomId.GUARD_ROOM && s.followers().size()==3 : s.block()+" "+s.state().room()+" "+s.followers();
        s.interact("door.hall");assert s.state().room()==RoomId.GROUND_FLOOR;
        s.interact("board");assert "RE-TEST-FIRST".equals(s.block()) : s.block();drain(s);
        finishEscort(s);
    }
    static void finishEscort(StorySession s) {
        s.interact("stairs.up");assert "C3-01-HALL".equals(s.block()) : s.block();assert s.followers().size()==3 : "The group stays together through the scene";drain(s);
        assert s.exploring() && s.state().room()==RoomId.HALLWAY && s.state().reached(Event.FIRE_DISPROVED) && !s.fireVisible();
        assert s.followers().size()==3 && "OBJ-05".equals(s.objectiveId()) : s.followers()+" "+s.objectiveId();
        s.interact("stairs");assert "RE-TEST-FIRST".equals(s.block()) : s.block();drain(s);
        s.interact("fire.cabinet");assert "RE-FIRE-CABINET".equals(s.block()) : s.block();drain(s);
        s.interact("door.304");assert s.exploring() && s.state().room()==RoomId.ROOM_304 : s.block();
        s.interact("door.hall");assert "RE-TEST-FIRST".equals(s.block()) : "Stay in 304 for the lock trial: "+s.block();drain(s);
    }
    public static StorySession investigate(boolean photo,boolean family) {
        StorySession s=toDecision();choice(s,"C3-04-CHOICE02");choice(s,"C3-04-CHOICE03");assert s.canSave();
        if(photo) {s.interact("photo");drain(s);}
        if(family) {s.interact("duc");drain(s);choice(s,"CHO-DUC-FAMILY");}
        return s;
    }
    public static StorySession ready(boolean reverse) {
        StorySession s=investigate(!reverse,false);
        if(!reverse){go(s,RoomId.GUARD_ROOM);s.interact("records");drain(s);go(s,RoomId.ROOM_304);}
        s.interact("crate");drain(s);s.interact("player");drain(s);go(s,RoomId.GUARD_ROOM);s.interact("nam");drain(s);choice(s,"CHO-NAM-BAT");pickBatteries(s);go(s,RoomId.ROOM_304);s.interact("player");drain(s);go(s,RoomId.CLASSROOM);s.interact("hung");drain(s);choice(s,"C5-01-CHOICE03");
        if(reverse) {
            assert s.exploring() && !s.director().canBegin(StoryDirector.Action.SIGN);
            go(s,RoomId.ROOM_304);s.interact("photo");drain(s);go(s,RoomId.GUARD_ROOM);s.interact("records");drain(s);go(s,RoomId.CLASSROOM);s.interact("hung");drain(s);
        }
        assertChoices(s, "C5-01-CHOICE04", "C5-01-CHOICE06");
        choice(s,"C5-01-CHOICE04");
        assert s.state().reached(Event.FINAL_WARNING_DONE) && s.exploring();go(s,RoomId.ROOM_304);return s;
    }

    /** Pull the pin, show that spraying the flames' tips does nothing, then sweep each base. */
    static void solveFireExtinguish(StorySession session) {
        FireExtinguish drill = session.fireExtinguish();
        assert !session.exploring() && !session.canSave() && !session.finishFireExtinguish();
        drill.spray(true, 1f);
        assert !drill.spraying() && drill.burning() == drill.flames() : "No spray before the pin";
        drill.aim(-1, -1, 1f);
        assert drill.nozzleX() == .5f && drill.nozzleY() == .75f : "No aiming before the pin";
        drill.pullPin();
        drill.spray(true, 1f);
        assert drill.spraying() && drill.missed() && drill.intensity(1) == 1 : "Spraying the tips does nothing";
        drill.aim(0, -1, 1f);
        for (int i = 0; i < drill.flames(); i++) {
            float dx = drill.center(i) - drill.nozzleX();
            drill.aim(Math.signum(dx), 0, Math.abs(dx) / .8f);
            assert drill.target() == i : "Aim at flame " + i + " ended at " + drill.nozzleX();
            drill.spray(true, .6f);
            assert drill.intensity(i) > 0 && !drill.complete() : "One short burst is not enough";
            drill.spray(true, 1f);
            assert drill.intensity(i) == 0;
        }
        assert drill.complete() && !drill.spraying() && (session.state().escaping() || !session.state().reached(Event.FIRE_OUT));
        if (!session.finishFireExtinguish()) throw new AssertionError("Extinguished fire did not continue the scene");
        if (session.state().escaping()) {
            assert session.exploring() && session.state().reached(Event.ESCAPE_STAIRS_CLEAR) && session.fireExtinguish() == null;
            return;
        }
        assert "C2-02-MAIN".equals(session.block()) && session.fireExtinguish() == null;
        assert session.stairsFireOut() && session.fireVisible() : "The drill clears the stairs only; the hallway keeps burning";
    }

    /** Listen, try the pieces wrong side up and in the wrong order, then splice them in time order. */
    static void solveTapeSplice(StorySession session) {
        TapeSplice splice = session.tapeSplice();
        assert !session.exploring() && !session.canSave() && !session.finishTapeSplice();
        assert splice.tray().size() == TapeSplice.PIECES && splice.slots().isEmpty();
        splice.listen();
        assert splice.listening() == splice.selectedPiece();
        splice.update(TapeSplice.LISTEN_SECONDS);
        assert splice.listening() == null;
        for (int i = 0; i < TapeSplice.PIECES; i++) splice.place();
        assert splice.canSplice();
        splice.splice();
        assert splice.feedback() == TapeSplice.Feedback.FLIPPED_IN_SLOT && splice.slots().size() == TapeSplice.PIECES : "A flipped piece only gives noise";
        for (int i = 0; i < TapeSplice.PIECES; i++) splice.takeBack();
        for (TapeSplice.Piece piece : TapeSplice.Piece.values()) if (splice.flipped(piece)) { pick(splice, piece); splice.flip(); }
        // Wrong order: steps before the siren plays jumbled and the pieces go back to the tray.
        for (TapeSplice.Piece piece : List.of(TapeSplice.Piece.STEPS, TapeSplice.Piece.SIREN, TapeSplice.Piece.CALL, TapeSplice.Piece.REPLY)) { pick(splice, piece); splice.place(); }
        splice.splice();
        assert splice.feedback() == TapeSplice.Feedback.JUMBLED && splice.slots().isEmpty() && !splice.complete();
        for (TapeSplice.Piece piece : TapeSplice.Piece.values()) { pick(splice, piece); splice.place(); }
        splice.splice();
        assert splice.complete() && !session.state().reached(Event.SIDE_B_HEARD) : "Side B counts only after the whole tape plays";
        assert session.finishTapeSplice() && !session.finishTapeSplice() : "A held key never splices twice";
        assert StorySession.SIDE_B_RECORDING.equals(session.block());
    }
    private static void pick(TapeSplice splice, TapeSplice.Piece piece) {
        for (int i = 0; i < TapeSplice.PIECES && splice.selectedPiece() != piece; i++) splice.select(1);
        assert splice.selectedPiece() == piece : piece;
    }
    static void solveCassetteRepair(StorySession session) {
        TapeRepair repair = session.tapeRepair();
        assert !session.exploring() && !session.canSave();
        assert !session.finishTapeRepair();
        repair.placeCut(.21f);
        repair.placeCut(.78f);
        repair.cut();
        repair.removeDamagedTape();
        repair.moveEnd(TapeRepair.End.LEFT, TapeRepair.CENTER);
        repair.moveEnd(TapeRepair.End.RIGHT, TapeRepair.CENTER);
        repair.splice();
        assert repair.step() == TapeRepair.Step.COMPLETE && !session.state().knows(Clue.CASSETTE_CONTENT);
        if (!session.finishTapeRepair()) throw new AssertionError("Repaired tape did not return to playback");
        assert "C4-05-MAIN".equals(session.block()) && !session.state().knows(Clue.CASSETTE_CONTENT);
    }
}
