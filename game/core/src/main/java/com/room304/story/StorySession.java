package com.room304.story;

import com.room304.dialogue.*;
import com.room304.world.SceneCatalog;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import static com.room304.story.GameState.*;
import static com.room304.story.StoryDirector.Action.*;

/** Runtime story orchestration. One state/director/controller across all rooms; no rendering. */
public final class StorySession {
    public static final String CASSETTE_TRIAL = "C4-05-TRIAL";
    public static final String CASSETTE_PLAY = "C4-05-TRIAL-PLAY";
    public static final String CASSETTE_NOISE = "C4-05-TRIAL-NOISE";
    public static final String CASSETTE_EJECT = "C4-05-TRIAL-EJECT";
    public static final String CASSETTE_PULL = "C4-05-TRIAL-PULL";
    public static final String CASSETTE_REVEAL = "C4-05-TRIAL-REVEAL";
    public static final String CASSETTE_PLAY_RECORDING = "C4-05-MAIN-D03";
    /** Side B of the tape, played after the burnt pieces are spliced in order (C4-05, after A and B only). */
    public static final String SIDE_B_RECORDING = "C4-05-SIDEB-TAPE";
    private static final String SIDE_B_END = "C4-05-SIDEB-TAPE-E10";
    /** Ending C choice and its confirmation. */
    public static final String GIVE_REGISTER = "C6-01-CHOICE06", GIVE_CONFIRM = "C6-01-GIVE-CHOICE01", GIVE_BACK = "C6-01-GIVE-CHOICE02";
    /** C-03: the fire flares from the extension cord; after its last line control returns (ESCAPE_C). */
    public static final String FIRE_FLARE = "C-03-MAIN-E01";
    private static final String ESCAPE_CONTROL = "C-03-MAIN-E15";
    /** C-05: the cut from the gate back into 304, and the closing card that records ending C. */
    public static final String CUT_TO_304 = "C-05-MAIN-E07";
    private static final String ENDING_C_CARD_END = "C-05-MAIN-TXT12";
    private static final String CASSETTE_RECORDING = "C4-05-RECORDING";
    private static final String CASSETTE_RECORDING_TITLE = "C4-05-MAIN-TXT04";
    private static final String REGISTER_TILT_LINE = "C1-04-READ-TILT";
    private static final float REGISTER_TILT_SPEED = 1.4f;
    private static final float READABLE_TILT = 0.7f;

    public record Note(String id,String title,List<String> text) {}
    private final StoryContent content;
    private final SceneCatalog world;
    private final StoryDirector director;
    private final DialogueController dialogue = new DialogueController();
    private final BiConsumer<RoomId,String> movePlayer;
    private final java.util.function.Consumer<String> onBlock;
    private String block, cue, objectiveOverride;
    private float elapsed;
    private float recordingPosition;
    private float registerTilt;
    private TapeRepair tapeRepair;
    private FireExtinguish fireExtinguish;
    private LockPick lockPick;
    private TapeSplice tapeSplice;
    private GateLock gateLock;
    /** Seconds of breath left in the burning hallway; runtime only, a loaded save starts with full breath. */
    public static final float OXYGEN_SECONDS = 25f;
    /** C-04: one breath bar for the whole way from 304 to the gate. */
    public static final float ESCAPE_OXYGEN_SECONDS = 60f;
    /** C-04 stairs drill: fewer flames than C2-02, but the smoke there takes breath faster. */
    public static final float ESCAPE_DRILL_RATE = 1.5f;
    public static final int ESCAPE_FLAMES = 2;
    private float oxygen = OXYGEN_SECONDS;
    private boolean suffocated;
    private boolean ended, notes, gathered, ngaVisible;
    /** Presentation: from the flare in C-03 the whole school burns, before the escape is recorded. */
    private boolean schoolFire;
    /** C-04 lines already heard in this attempt at the escape; a retry or a loaded save hears them again. */
    private final Set<String> escapeLines = new HashSet<>();
    /** True while the open conversation carries no progress, so Esc may drop it and return to exploring. */
    private boolean leavable;
    /** Progress when E started the current interaction; while it still matches, leaving equals never having pressed E. */
    private String interactionStart;
    private static final Set<String> LEAVABLE_MENUS = Set.of("OBJECT", "DUC", "NAM", "HUNG-MENU", "NOTES", "BOOK");
    private String overlay="NONE";
    private String playthroughId=UUID.randomUUID().toString();
    public String playthroughId(){return playthroughId;}
    public void restorePlaythroughId(String id){playthroughId=UUID.fromString(id).toString();}
    public String overlay() {return overlay;}
    public StorySession(StoryContent content,SceneCatalog world,GameState state,BiConsumer<RoomId,String> movePlayer) {
        this(content,world,state,movePlayer,id -> {});
    }
    /** Optional diagnostics observer; never changes progression. */
    public StorySession(StoryContent content,SceneCatalog world,GameState state,BiConsumer<RoomId,String> movePlayer,java.util.function.Consumer<String> onBlock) {
        this(content, world, state, movePlayer, onBlock, () -> false);
    }

    public StorySession(StoryContent content, SceneCatalog world, GameState state, BiConsumer<RoomId,String> movePlayer,
                        java.util.function.Consumer<String> onBlock, BooleanSupplier hasRequiredEndings) {
        this.content=content; this.world=world; this.movePlayer=movePlayer;this.onBlock=onBlock;
        this.director = new StoryDirector(state, () -> world.enableC() && hasRequiredEndings.getAsBoolean());
    }
    public GameState state() { return director.state(); }
    public StoryDirector director() { return director; }
    public DialogueController dialogue() { return dialogue; }
    public String cue() { return cue; }
    public String block() { return block; }
    public boolean ngaRevealActive() {
        return dialogue.isActive() && switch (dialogue.getLine().getId()) {
            case "C1-04-HAUNT-E08", "C6-01-GATHER-E10", "C6-01-GATHER-D11" -> true;
            case null, default -> false;
        };
    }
    public boolean ended() { return ended; }
    public boolean isNotes() { return notes; }
    public boolean exploring() { return !dialogue.isActive() && tapeRepair == null && fireExtinguish == null && lockPick == null
        && tapeSplice == null && gateLock == null && !suffocated && !director.blocksExploration() && !ended; }
    /** Talking, reading a close-up or the notes in the smoke still costs breath, at a third of the walking rate. */
    public static final float OXYGEN_TALK_RATE = 1f / 3;
    /** A talk never ends the run mid-line: breath stops here and runs out only once Linh can move again. */
    static final float OXYGEN_TALK_FLOOR = 1;
    /** Breath runs out from waking in the fire until the stairs are clear; the drill counts until its last flame is out. */
    public boolean oxygenActive() { return oxygenRate() > 0; }
    /** C-04 is running: the school burns and the group has not reached the gate yet. */
    public boolean escapeBreathing() { return state().escaping() && !state().reached(Event.OUTSIDE_ALL); }
    /** The breath bar is on screen in the C2 hallway fire, in the C-04 escape, and on the suffocation screen. */
    public boolean oxygenShown() { return suffocated || escapeBreathing() || fireActive() && state().room() == RoomId.HALLWAY; }
    public float oxygenCapacity() { return state().escaping() ? ESCAPE_OXYGEN_SECONDS : OXYGEN_SECONDS; }
    /**
     * Seconds of breath used per second played: 1 while walking or in the drill, a third while talking or reading.
     * In C-04 the bar keeps falling in every room, during the key minigame, and faster in the stairs drill.
     */
    public float oxygenRate() {
        if (suffocated) return 0;
        if (escapeBreathing()) {
            if (fireExtinguish != null) return fireExtinguish.complete() ? 0 : ESCAPE_DRILL_RATE;
            if (gateLock != null) return gateLock.open() ? 0 : 1;
            return exploring() && !notes ? 1 : OXYGEN_TALK_RATE;
        }
        if (!fireActive() || state().room() != RoomId.HALLWAY) return 0;
        if (fireExtinguish != null) return fireExtinguish.complete() ? 0 : 1;
        return exploring() && !notes ? 1 : OXYGEN_TALK_RATE;
    }
    public float oxygen() { return oxygen; }
    public boolean suffocated() { return suffocated; }
    /** The screen calls this each played frame (never while paused or fading between rooms). */
    public void breathe(float delta) {
        float rate = oxygenRate();
        if (rate <= 0 || delta <= 0) return;
        float floor = rate < 1 ? Math.min(oxygen, OXYGEN_TALK_FLOOR) : 0;
        oxygen = Math.max(floor, oxygen - delta * rate);
        if (oxygen == 0) {
            suffocated = true;
            fireExtinguish = null;
            gateLock = null;
        }
    }
    /**
     * C2: retry from the hallway wake-up point, keeping already completed story progress.
     * C-04: the escape starts over in 304 with the stairs burning and the extinguisher back in its cabinet.
     */
    public void retryAfterSuffocation() {
        if (!suffocated) return;
        if (state().escaping()) {
            director.restartEscape();
            escapeLines.clear();
            move(RoomId.ROOM_304, ESCAPE_SPAWN);
        } else move(RoomId.HALLWAY, "fire_wake");
        explore();
        oxygen = oxygenCapacity();
        suffocated = false;
    }
    /** Where Linh stands when C-03 hands control back, beside the last desk; C-04 restarts here. */
    public static final String ESCAPE_SPAWN = "escape";
    /** Shared hallucination on the third floor; presentation reads this, never the event set directly. */
    public boolean fireActive() { return state().fireActive(); }
    /**
     * Presentation only: the hallway already burns while Linh wakes (C2-01-MAIN), before fire_woke is recorded,
     * and keeps burning (except the stairs) until bà Năm disproves the fire.
     */
    public boolean fireVisible() { return fireVisible(state().room()); }
    /** The C2 hallucination burns only the third-floor hallway; Nga's fire in ending C burns every room. */
    public boolean fireVisible(RoomId room) {
        if (schoolBurning()) return true;
        return room == RoomId.HALLWAY && (state().hallwayBurning() || "C2-01-MAIN".equals(block));
    }
    /** Ending C, from the flare in C-03 to the last image. Presentation only. */
    public boolean schoolBurning() { return schoolFire || state().npcStage() == NpcStage.ESCAPE; }
    /** Presentation only: the stairs fire is out from the end of the drill (C2-02-MAIN), before fire_out is recorded. */
    public boolean stairsFireOut() {
        if (schoolBurning()) return state().reached(Event.ESCAPE_STAIRS_CLEAR);
        return state().reached(Event.FIRE_OUT) || "C2-02-MAIN".equals(block);
    }
    /** The walk out in B is part of the ending, not a save boundary; the walk out of the fire in C is. */
    public boolean canSave() {
        return exploring() && !notes && state().reached(Event.INITIAL_SCENE_DONE)
            && (state().requestedEnding() == Ending.NONE || escapeBreathing());
    }
    public String saveUnavailableReason(){return canSave()?"":"Hoàn tất hội thoại, ghi chú hoặc cảnh đang chạy để lưu.";}
    public List<String> visibleNpcs() {
        List<String> ids = new ArrayList<>(world.visibleNpcs(state()));
        if (block != null && block.startsWith("C4-01") && state().room() == RoomId.ROOM_304 && !ids.contains("duc")) ids.add("duc");
        if (block != null && (block.startsWith("C3-01") || block.equals("C2-04-MAIN")) && !ids.contains("nam")) ids.add("nam");
        if (block != null && block.equals("C3-03-MAIN") && !ids.contains("hung")) ids.add("hung");
        // Side B of the tape: Trang comes up to 304 to hear it (staged walking in from the door).
        if (block != null && block.startsWith("C4-05-SIDEB") && state().room() == RoomId.ROOM_304 && !ids.contains("trang")) ids.add("trang");
        // C-05 cuts back to 304: only Hùng at the last desk and Nga are left inside.
        if (state().escaping() && state().reached(Event.OUTSIDE_ALL) && state().room() == RoomId.ROOM_304) ids.retainAll(List.of("hung", "nga"));
        if (block != null && block.equals("C6-01-GATHER") && gathered) {ids = new ArrayList<>(List.of("trang","duc","nam","hung"));if(ngaVisible)ids.add("nga");}
        if(state().requestedEnding()==Ending.B) ids.remove("nga");
        return List.copyOf(ids);
    }
    public boolean present(String npc) { return visibleNpcs().contains(npc); }
    public void start(boolean skipOpening) {
        if (skipOpening) { action(OPENING); move(RoomId.ROOM_304,"entry"); play("C1-01-MAIN"); }
        else play("C0-01-MAIN");
    }
    /** A loaded save resumes in exploration, except a migrated stairs-loop save, which wakes in the fire again. */
    public void resume() {
        if (state().knows(Clue.ALTERED_REGISTER) && !state().reached(Event.FIRE_WOKE) && state().room() == RoomId.HALLWAY) play("C2-01-MAIN");
        oxygen = oxygenCapacity();
    }
    private void move(RoomId room,String spawn) {
        world.scene(room).spawn(spawn); movePlayer.accept(room,spawn); state().enteredRoom(room);
    }
    private void action(StoryDirector.Action action) {
        StoryDirector.Step step = director.activeStep();
        if (step == null) step = director.begin(action);
        if (step.action() != action) throw new IllegalStateException("Unexpected pending story action " + step.action());
        if (!director.complete(step, action == REOPEN_REGISTER ? "CONFIRM" : null)) throw new IllegalStateException("Stale story completion");
    }
    private void play(String id) {
        if (id.equals("C5-05-FULL")) director.begin(SIGN);
        if (CASSETTE_RECORDING.equals(id)) recordingPosition = 0;
        onBlock.accept(id);block=id; elapsed=0; leavable=false; Dialogue data=content.dialogue(id);
        dialogue.start(data,choice -> { director.finishedBlock(id); afterBlock(id); });
        enteredLine();
    }
    private void enteredLine() {
        elapsed=0;cue=dialogue.isActive()?dialogue.getLine().getCue():null;
        registerTilt = 0f;
        if(cue==null)return;
        switch(cue){case "C5-06-MAIN-E02"->overlay="FAINT_LINH";case "C5-06-MAIN-E07"->overlay="NONE";case "C6-01-GATHER-E02"->gathered=true;case "C6-01-GATHER-E10"->ngaVisible=true;case FIRE_FLARE->schoolFire=true;default->{}}
    }
    public void update(float delta) {
        if (!Float.isFinite(delta) || delta < 0) throw new IllegalArgumentException("Invalid story delta");
        if (!dialogue.isActive() || registerTiltActive()) return;
        if (cassetteRecordingActive()) {
            updateCassettePosition(recordingPosition + delta);
            return;
        }
        elapsed += delta;
        if (dialogue.getLine().isAutomatic() && elapsed >= dialogue.getLine().getDuration()) advance();
    }
    public void advance() {
        if (!dialogue.isActive() || registerTiltActive() || cassetteControlActive() || cassetteRecordingActive()
            || !dialogue.getLine().getChoices().isEmpty() || elapsed < dialogue.getLine().getDuration()) return;
        finishLine();
    }
    public boolean cassetteControlActive() {
        if (!dialogue.isActive()) return false;
        String line = dialogue.getLine().getId();
        return CASSETTE_PLAY_RECORDING.equals(line)
            || (CASSETTE_TRIAL.equals(block) && (CASSETTE_PLAY.equals(line) || CASSETTE_EJECT.equals(line)));
    }
    public void clickCassetteControl() {
        if (cassetteControlActive()) finishLine();
    }

    public boolean cassetteRecordingActive() { return CASSETTE_RECORDING.equals(block) && dialogue.isActive(); }
    public String cassetteRecordingTitle() { return content.text(CASSETTE_RECORDING_TITLE); }

    /** Keeps the authored caption clock on the audio timeline. Infinity indicates the end of the track. */
    public void updateCassettePosition(float position) {
        if (!cassetteRecordingActive() || !(position > recordingPosition)) return;
        elapsed += position - recordingPosition;
        recordingPosition = position;
        while (cassetteRecordingActive() && elapsed + .0001f >= dialogue.getLine().getDuration()) {
            float remaining = Math.max(0, elapsed - dialogue.getLine().getDuration());
            finishLine();
            if (cassetteRecordingActive()) elapsed = remaining;
        }
    }
    public TapeRepair tapeRepair() { return tapeRepair; }
    public boolean finishTapeRepair() {
        if (tapeRepair == null || tapeRepair.step() != TapeRepair.Step.COMPLETE) return false;
        tapeRepair = null;
        play("C4-05-MAIN");
        return true;
    }
    public FireExtinguish fireExtinguish() { return fireExtinguish; }
    public boolean finishFireExtinguish() {
        if (fireExtinguish == null || !fireExtinguish.complete()) return false;
        fireExtinguish = null;
        if (state().escaping()) {
            director.clearEscapeStairs();
            explore();
        } else play("C2-02-MAIN");
        return true;
    }
    public TapeSplice tapeSplice() { return tapeSplice; }
    /** Side B pieced together in the right order: the whole burnt section plays (C4-05-SIDEB-TAPE). */
    public boolean finishTapeSplice() {
        if (tapeSplice == null || !tapeSplice.complete()) return false;
        tapeSplice = null;
        play(SIDE_B_RECORDING);
        return true;
    }
    public GateLock gateLock() { return gateLock; }
    /** The gate key turned: everyone is out (C-04 ends) and C-05 plays at the gate. */
    public boolean finishGateLock() {
        if (gateLock == null || !gateLock.open()) return false;
        gateLock = null;
        action(EXIT_C);
        play("C-05-MAIN");
        return true;
    }
    public LockPick lockPick() { return lockPick; }
    /** Opened: the batteries are taken in C4-04-OPEN. Broken: the hairpin is gone and Linh fetches another. */
    public boolean finishLockPick() {
        if (lockPick == null || lockPick.picking()) return false;
        boolean opened = lockPick.state() == LockPick.State.OPEN;
        lockPick = null;
        if (opened) play("C4-04-OPEN");
        else { director.breakHairpin(); play("C4-04-BREAK"); }
        return true;
    }
    private void finishLine() {
        String finished=dialogue.getLine().getCue();
        if (finished != null) afterBeat(finished);
        dialogue.advance(); enteredLine();
    }
    public boolean registerTiltActive() {
        return dialogue.isActive() && REGISTER_TILT_LINE.equals(dialogue.getLine().getId());
    }
    public float registerTilt() { return registerTilt; }
    public float registerInkVisibility() {
        return Math.clamp(registerTilt / READABLE_TILT, 0f, 1f);
    }
    public void tiltRegister(float direction, float delta) {
        if (!registerTiltActive() || !Float.isFinite(direction) || !Float.isFinite(delta) || delta <= 0f) return;
        float step = Math.clamp(direction, -1f, 1f) * REGISTER_TILT_SPEED * delta;
        registerTilt = Math.clamp(registerTilt + step, -1f, 1f);
    }
    public boolean canPhotographRegister() { return registerTiltActive() && registerTilt >= READABLE_TILT; }
    public boolean photographRegister() {
        if (!canPhotographRegister()) return false;
        finishLine();
        return true;
    }
    public void choose(String id) { dialogue.choose(id); enteredLine(); }
    public void close() { dialogue.close(); director.cancel(); tapeRepair=null; fireExtinguish=null; lockPick=null; tapeSplice=null; gateLock=null; cue=null; }
    private void explore() { block=null; cue=null; notes=false; leavable=false; interactionStart=null; dialogue.close(); }
    /**
     * Reminders, documents and menus with a leave option can always be left. A scene opened with E can be left
     * until it records anything; after that it must play out so progress is never half applied.
     */
    public boolean canLeaveConversation() {
        if (!dialogue.isActive() || director.activeStep() != null || tapeRepair != null || fireExtinguish != null
            || lockPick != null || tapeSplice != null || gateLock != null || suffocated || ended || registerTiltActive()) return false;
        // The first listen records CASSETTE_CONTENT at its end and must play out; a replay changes nothing.
        if (cassetteRecordingActive()) return cassetteReplayActive();
        return leavable || interactionStart != null && interactionStart.equals(progressMark());
    }
    /** Replaying the tape from the player's menu after the recording has already been heard once. */
    public boolean cassetteReplayActive() { return cassetteRecordingActive() && state().knows(Clue.CASSETTE_CONTENT); }
    /** Everything a scene can change before it ends, including presentation flags set by cues. */
    private String progressMark() {
        GameState s = state();
        if (s.book == BookLocation.DESK_HUNG || s.requestedEnding != Ending.NONE) return null;
        return ProgressSnapshot.encode(s) + "|" + gathered + "|" + ngaVisible + "|" + overlay;
    }
    /** Back to exploring with nothing granted, as if the conversation had been read to its leave option. */
    public boolean leaveConversation() {
        if (!canLeaveConversation()) return false;
        explore();
        return true;
    }
    private void afterBeat(String id) {
        director.stageBeat(id);
        switch (id) {
            case "C0-03-MAIN-E10" -> { action(OPENING); move(RoomId.ROOM_304,"entry"); }
            case "C1-02-SAVE-E01", "C4-01-COUNT-E04" -> action(PHOTO);
            case "C1-04-HAUNT-E11" -> { action(OPEN_REGISTER); move(RoomId.HALLWAY,"fire_wake"); }
            case "C2-01-MAIN-E06" -> action(WAKE_IN_FIRE);
            case "C2-02-MAIN-E04" -> action(PUT_OUT_FIRE);
            case "C2-03-DOC-E02" -> action(READ_NEWSLETTER);
            case "C2-04-MAIN-E14" -> action(MEET_DUC);
            case "C3-01-MAIN-E15" -> action(RECEIVE_KEY); // control returns in the guard room; the group follows Linh
            case "C3-01-HALL-E10" -> move(RoomId.HALLWAY,"fire_cabinet"); // Linh ends the cutscene in front of the cabinet
            case "C3-02-MAIN-E02" -> action(LOCK_REGISTER);
            case "C3-02-MAIN-E05" -> move(RoomId.GROUND_FLOOR,"gate");
            case "C3-02-MAIN-E08" -> action(VERIFY_EXIT);
            case "C3-02-MAIN-E15" -> move(RoomId.CLASSROOM,"table"); // the caption walks the group from the gate to the teachers' room
            case "C3-03-MAIN-E10" -> action(MEET_HUNG);
            case "C3-04-CONFIRM-E04" -> action(REOPEN_REGISTER);
            case "C3-05-SAVE-E01" -> action(READ_RECORDS);
            case "C4-01-TRANS-E02" -> move(RoomId.ROOM_304,"family");
            case "C4-01-PLACE-E03" -> action(FAMILY_PHOTO);
            case "C4-02-TAKE-E01" -> action(TAKE_TAPE);
            case "C4-03-END-E01" -> action(CHECK_POWER);
            case "C4-04-DRAWER-E02" -> director.takeTool(Item.SCREWDRIVER);
            case "C4-04-HAIRPIN-E02" -> director.takeTool(Item.HAIRPIN);
            case "C4-04-OPEN-E01" -> action(RECEIVE_BATTERIES);
            case SIDE_B_END -> action(HEAR_SIDE_B);
            case "C4-05-END-E01" -> action(HEAR_TAPE);
            case "C5-04-CONFESS-E16" -> action(CONFESS);
            case "C5-05-FULL-E11" -> action(SIGN);
            case "C5-06-MAIN-E11" -> action(WARNING);
            case "C6-01-GATHER-E12" -> action(PREPARE_FINAL);
            case "A-01-MAIN-E03" -> action(RESOLVE_A);
            case "A-01-MAIN-E08" -> { move(RoomId.GUARD_ROOM,"farewell"); action(EXIT_A); }
            case "A-02-MAIN-E08" -> action(FINISH_A);
            case "B-01-ALREADY-E02", "B-01-LOCK-E02" -> action(LOCK_FOR_B);
            case "B-01-EXIT-E01" -> move(RoomId.GROUND_FLOOR,"entry");
            case "B-01-GATE-E01" -> { move(RoomId.GUARD_ROOM,"farewell"); action(EXIT_B); }
            case "B-02-MAIN-E05" -> action(FINISH_B);
            case ESCAPE_CONTROL -> { action(ESCAPE_C); move(RoomId.ROOM_304, ESCAPE_SPAWN); }
            case CUT_TO_304 -> move(RoomId.ROOM_304, ESCAPE_SPAWN); // Linh stays at the gate: the cut hides her
            case ENDING_C_CARD_END -> action(FINISH_C);
            default -> { }
        }
    }
    private void afterBlock(String id) {
        switch (id) {
            case "C0-01-MAIN" -> play("C0-02-MAIN");
            case "C0-02-MAIN" -> play("C0-03-MAIN");
            case "C0-03-MAIN" -> play("C1-01-MAIN");
            case "C1-02-WITH" -> play(state().knows(Clue.ALTERED_REGISTER)?"C1-02-WITHREAD":"C1-02-SAVE");
            case "C1-02-ALONE" -> play(state().knows(Clue.ALTERED_REGISTER)?"C1-02-ALONEREAD":"C1-02-SAVE");
            case "C1-04-READ" -> play(state().knows(Clue.CLASS_PHOTO)?"C1-04-PHOTO":"C1-04-HAUNT");
            case "C2-03-DOC" -> play(present("trang")?"C2-03-WITH":"C2-03-ALONE");
            case "C2-03-WITH" -> { if (present("duc") && state().reached(Event.DUC_MET)) play("C2-03-DUC"); else explore(); }
            case "C3-01-MAIN" -> explore(); // The test begins only when E targets the lower cabinet.
            case "C3-02-MAIN" -> play("C3-03-MAIN");
            case "C3-03-MAIN" -> { move(RoomId.ROOM_304,"cabinet"); play("C3-04-MAIN"); }
            case "C3-04-MAIN" -> decision();
            case "C3-04-CONFIRMBOX" -> reopenMenu();
            case "C3-05-MAIN" -> play(state().knows(Clue.CASSETTE_CONTENT)?"C3-05-HEARD":"C3-05-UNHEARD");
            case "C4-01-MAIN" -> play(state().knows(Clue.CLASS_PHOTO)?"C4-01-PLACE":"C4-01-COUNT");
            case "C4-01-PLACE" -> play(state().knows(Clue.CASSETTE_CONTENT)?"C4-01-HEARD":state().has(Item.CASSETTE)?"C4-01-OWNED":"C4-01-FIND");
            case "C4-02-MAIN" -> play(present("duc")?"C4-02-DUC1":"C4-02-LABEL");
            case "C4-02-LABEL" -> play(present("duc")?"C4-02-DUC2":"C4-02-ALONE");
            case "C4-03-MAIN" -> play(present("duc")?"C4-03-WITH":"C4-03-ALONE");
            case CASSETTE_RECORDING -> {
                if (state().knows(Clue.CASSETTE_CONTENT)) explore();
                else play("C4-05-REACTIONS");
            }
            case "C4-05-REACTIONS" -> { if (director.canBegin(HEAR_SIDE_B)) play("C4-05-SIDEB"); else recordsReaction(); }
            case "C4-05-SIDEB-REACT" -> recordsReaction();
            case "C5-05-FULL" -> play(state().reached(Event.SIDE_B_HEARD) ? "C5-05-DENY" : "C5-05-SIGN");
            case "C5-06-MAIN" -> play(state().reached(Event.HUNG_DENIED_SIDE_B) ? "C5-06-RULE" : "C5-06-HUNG");
            case "C5-02-DENY" -> {
                if (state().knows(Clue.CLASS_PHOTO) && !state().reached(Event.ASKED_REGISTER_PHOTO)) play("C5-02-PHOTO"); else registerHint();
            }
            case "C5-02-PHOTO" -> registerHint();
            case "C5-03-DENY" -> play(state().knows(Clue.CASSETTE_CONTENT)?"C5-03-HEARD":"C5-03-UNHEARD");
            case "C5-04-MAIN" -> play(state().knows(Clue.EVACUATION_AND_REPORT)?"C5-04-REPORT":"C5-04-NOREPORT");
            case "C6-01-MISS-PHOTO", "C6-01-MISS-RECORDS", "C6-01-MISS-TAPE", "C6-01-MISS-CONFESS", "C6-01-MISS-SIGNED" -> resumeInvestigation(id);
            case "C6-01-FINALMENU" -> finalMenu();
            case "B-01-TRANS" -> play(state().reached(Event.FINAL_PREPARED) ? "B-01-FULL" : "B-01-EARLY");
            // Control returns in the burning 304 with a full breath bar: the talk before it never counts against C-04.
            case "C-03-MAIN" -> { oxygen = ESCAPE_OXYGEN_SECONDS; explore(); }
            case "C-04-HALL", "C-04-STAIRS", "C-04-LOBBY" -> explore();
            case "C-04-GATE" -> { block = "KEY-RING"; cue = null; gateLock = new GateLock(); }
            default -> {
                String target = content.next(id).split(";")[0].trim();
                switch (target) {
                    case "EXP" -> explore();
                    case "CASSETTE-REPAIR" -> {
                        block = target;
                        cue = null;
                        tapeRepair = new TapeRepair();
                    }
                    case "FIRE-EXTINGUISH" -> {
                        block = target;
                        cue = null;
                        fireExtinguish = new FireExtinguish();
                    }
                    case "LOCK-PICK" -> {
                        block = target;
                        cue = null;
                        lockPick = new LockPick();
                    }
                    case "TAPE-SPLICE" -> {
                        block = target;
                        cue = null;
                        tapeSplice = new TapeSplice();
                    }
                    case "RETURN-HUNG" -> hungMenu();
                    case "UI-END" -> { dialogue.close(); block=null; cue=null; ended=true; }
                    case "C5-06" -> play("C5-06-MAIN");
                    case "A-02" -> play("A-02-MAIN");
                    case "B-02" -> play("B-02-MAIN");
                    default -> play(target);
                }
            }
        }
    }
    private void recordsReaction() { play(state().knows(Clue.EVACUATION_AND_REPORT)?"C4-05-RECORDS":"C4-05-NORECORDS"); }
    private void registerHint() {
        if (state().knows(Clue.CASSETTE_CONTENT)) hungMenu();
        else play("C5-02-HINT");
    }
    private DialogueChoice option(String id) { return new DialogueChoice(id,content.text(id),"END"); }
    private void menu(String id,String heading,List<String> ids,java.util.function.Consumer<String> chosen) {
        showMenu(id,heading,ids.stream().map(this::option).toList(),chosen);
    }
    private void showMenu(String id,String heading,List<DialogueChoice> options,java.util.function.Consumer<String> chosen) {
        block=id; elapsed=0; cue=null; leavable=LEAVABLE_MENUS.contains(id);
        dialogue.start(content.menu(id,heading,options),chosen);
    }
    private void decision() {
        menu("DECIDE","",List.of("C3-04-CHOICE01","C3-04-CHOICE02"),c -> {
            if (c.equals("C3-04-CHOICE01")) beginB();
            else play(state().reached(Event.STAY_EXPLAINED)?"C3-04-CONFIRMBOX":"C3-04-STAY");
        });
    }
    private void reopenMenu() {
        menu("REOPEN","",List.of("C3-04-CHOICE03","C3-04-CHOICE04"),c -> { if(c.equals("C3-04-CHOICE03")) play("C3-04-CONFIRM"); else decision(); });
    }
    private void hungMenu() {
        GameState progress = state();
        List<String> ids = new ArrayList<>();
        if (progress.reached(Event.HUNG_CONFESSION_DONE)) {
            if (!progress.knows(Clue.CLASS_PHOTO)) { play("C5-05-MISSINGPHOTO"); return; }
            if (!progress.knows(Clue.EVACUATION_AND_REPORT)) { play("C5-05-MISSINGRECORDS"); return; }
            if (director.canBegin(SIGN)) ids.add("C5-01-CHOICE04");
        } else {
            if (progress.knows(Clue.ALTERED_REGISTER) && !progress.reached(Event.ASKED_REGISTER)) ids.add("C5-01-CHOICE01");
            if (progress.knows(Clue.EVACUATION_AND_REPORT) && !progress.reached(Event.ASKED_COUNT)) ids.add("C5-01-CHOICE02");
            if (director.canBegin(CONFESS)) ids.add("C5-01-CHOICE03");
        }
        if (ids.isEmpty()) { explore(); return; }
        ids.add("C5-01-CHOICE06");
        menu("HUNG-MENU", content.text("C5-01-MENU-TXT01"), ids, choice -> {
            switch (choice) {
            case "C5-01-CHOICE01" -> play("C5-02-DENY");
            case "C5-01-CHOICE02" -> play("C5-03-DENY");
            case "C5-01-CHOICE03" -> play("C5-04-MAIN");
            case "C5-01-CHOICE04" -> play("C5-05-FULL");
            case "C5-01-CHOICE06" -> explore();
            default -> throw new IllegalArgumentException("Invalid choice for Hùng: " + choice);
            }
        });
    }
    private void beginB() { action(REQUEST_B); move(RoomId.ROOM_304,"cabinet"); play("B-01-TRANS"); }
    private void resumeInvestigation(String id) {
        objectiveOverride=switch(id) { case "C6-01-MISS-PHOTO" -> "OBJ-14"; case "C6-01-MISS-RECORDS" -> "OBJ-08"; case "C6-01-MISS-CONFESS" -> "OBJ-13"; case "C6-01-MISS-SIGNED" -> "OBJ-15"; default -> tapeObjective(); };
        explore();
    }
    /** On the C route ("Điểm danh ngược") A and B stay on screen, darkened with a padlock, so only "Đưa sổ cho Nga" can be chosen. */
    private void finalMenu() {
        boolean routeC=director.canBegin(REQUEST_C);
        List<DialogueChoice> options=new ArrayList<>();
        for(String id:List.of("C6-01-CHOICE03","C6-01-CHOICE04")) options.add(new DialogueChoice(id,content.text(id),"END",routeC));
        if(routeC) options.add(option(GIVE_REGISTER));
        showMenu("FINAL","",options,c -> { switch(c) {
            case "C6-01-CHOICE03" -> { action(REQUEST_A); play("A-01-MAIN"); }
            case "C6-01-CHOICE04" -> beginB();
            case GIVE_REGISTER -> { if (director.canBegin(REQUEST_C)) confirmGive(); else finalMenu(); }
            default -> throw new IllegalArgumentException("Invalid final choice");
        }});
    }
    /** "Đưa sổ cho Nga" asks once more; going back leaves the register where it was and the final menu open. */
    private void confirmGive() {
        menu("CONFIRM-C", content.text("C6-01-GIVE-TXT01"), List.of(GIVE_CONFIRM, GIVE_BACK), c -> {
            if (c.equals(GIVE_CONFIRM) && director.canBegin(REQUEST_C)) {
                action(REQUEST_C);
                play("C-01-MAIN");
            } else play("C6-01-FINALMENU");
        });
    }
    private void say(String id,Runnable after) { say(id,after,false); }
    /** {@code leavable} only when skipping {@code after} loses nothing: it merely explores or opens a menu that can be left. */
    private void say(String id,Runnable after,boolean leavable) {
        block=id; elapsed=0; cue=null; this.leavable=leavable;
        dialogue.start(new Dialogue(id,spokenLines(content.text(id))),c -> after.run());
    }
    /** Splits a reminder string into one line per text line; "Name: text" names a speaker, anything else is narration. */
    static List<DialogueLine> spokenLines(String source) {
        List<DialogueLine> lines=new ArrayList<>();
        for(String part:source.split("\n")) {
            if(part.isBlank()) continue;
            int split=part.indexOf(':');
            boolean named=split>0 && split<=24 && part.substring(0,split).indexOf('.')<0;
            lines.add(named?new DialogueLine(part.substring(0,split).strip(),part.substring(split+1).strip(),null):new DialogueLine("",part.strip(),null));
        }
        return lines;
    }
    private void say(String id) { say(id,this::explore,true); }
    private void read(String id,List<String> text,Runnable after) {
        // Documents only display pages; every caller continues to exploring or a leavable menu.
        block=id; cue=null; elapsed=0; leavable=true; dialogue.start(new Dialogue(id,text.stream().map(t -> new DialogueLine(content.documentId(t),"",t,null)).toList()),c -> after.run());
    }
    private List<String> document(String prefix) {
        if(prefix.equals("DOC-MSG")) return List.of(content.text("DOC-MSG-BODY"));
        if (prefix.equals("TRANSCRIPT")) {
            List<String> pages = new ArrayList<>();
            pages.add(cassetteRecordingTitle());
            Dialogue recording = content.dialogue(CASSETTE_RECORDING);
            for (int i = 0; i < recording.getLineCount(); i++) pages.add(content.text(recording.getLine(i).getId()));
            return pages;
        }
        int count=switch(prefix) { case "DOC-MSG","DOC-PHOTO","DOC-NEWS" -> 3; case "DOC-REGISTER","DOC-REPORT","DOC-INVENTORY" -> 5; case "DOC-GATE" -> 4; case "DOC-SIGNED" -> 7; default -> 1; };
        List<String> lines=new ArrayList<>(); for(int i=1;i<=count;i++) lines.add(content.text(prefix+"-"+String.format(java.util.Locale.ROOT,"%02d",i))); return lines;
    }
    private void readDocs(String prefix,Runnable after) { read(prefix,document(prefix),after); }
    private void objectRead(String reminder,List<String> pages) {
        say(reminder,() -> menu("OBJECT","",List.of("CHO-OBJECT-READ","CHO-OBJECT-BACK"),c -> { if(c.equals("CHO-OBJECT-READ")) read(reminder,pages,this::explore); else explore(); }),true);
    }
    private void heardCassetteMenu() {
        say("RE-PLAYER-HEARD", () -> menu("OBJECT", "", List.of("CHO-PLAYER-REPLAY", "CHO-PLAYER-TRANSCRIPT", "CHO-OBJECT-BACK"), c -> {
            switch (c) {
                case "CHO-PLAYER-REPLAY" -> play(CASSETTE_RECORDING);
                case "CHO-PLAYER-TRANSCRIPT" -> read("RE-PLAYER-HEARD", document("TRANSCRIPT"), this::explore);
                default -> explore();
            }
        }),true);
    }
    /** C-04: only the way out is open; the teachers' room and the guard room are burning. */
    private static final Set<String> ESCAPE_ROUTE = Set.of("door.hall", "door.304", "fire.cabinet", "stairs", "stairs.up", "gate");
    public boolean available(SceneCatalog.ObjectDef object) {
        if (state().escaping()) return ESCAPE_ROUTE.contains(object.id) && (!object.id.equals("door.hall") || state().room() == RoomId.ROOM_304)
            && (!object.id.equals("fire.cabinet") || !state().reached(Event.ESCAPE_EXTINGUISHER_TAKEN));
        // While the fire burns: take the extinguisher. Once bà Năm has disproved the fire, the untouched
        // extinguisher is back on its hook and Linh can look at it again; in between the cabinet is empty.
        if (object.id.equals("fire.cabinet"))
            return state().reached(Event.DUC_MET) || fireActive() && !state().reached(Event.EXTINGUISHER_TAKEN);
        return object.requiredEvent == null || state().reached(Event.valueOf(object.requiredEvent));
    }
    public void interact(String id) {
        if(!exploring()) return; objectiveOverride=null; interactionStart=progressMark();
        if (StoryConditions.leavingForB(state())) { leaveSchool(id); return; }
        if (state().escaping()) { escape(id); return; }
        if (visibleNpcs().contains(id)) { interactNpc(id); return; }
        SceneCatalog.ObjectDef object=world.scene(state().room()).object(id); // Never execute a remote/unknown object.
        if(!available(object))return;
        if(state().escorting() && !onWayTo304(id)) { say("RE-TEST-FIRST"); return; }
        switch(id) {
            case "photo" -> { if(state().knows(Clue.CLASS_PHOTO)) objectRead("RE-PHOTO",document("DOC-PHOTO")); else play(present("trang")?"C1-02-WITH":"C1-02-ALONE"); }
            case "desk" -> {
                if(!state().knows(Clue.ALTERED_REGISTER)) play("C1-04-READ");
                else if(state().reached(Event.INVESTIGATION_STARTED)) prepare(); else say("RE-DESK-EARLY");
            }
            case "player" -> {
                if(state().knows(Clue.CASSETTE_CONTENT)) heardCassetteMenu();
                else if(state().has(Item.BATTERY_PACK)) play(CASSETTE_TRIAL);
                else if(state().reached(Event.RECORDER_CHECKED)) say("RE-PLAYER-POWER");
                else if(state().has(Item.CASSETTE)) play("C4-03-MAIN");
                else if(state().reached(Event.PLAYER_EXAMINED)) say("RE-PLAYER-EMPTY");
                else play(present("trang")?"C1-03-WITH":"C1-03-ALONE");
            }
            case "crate" -> {
                if(!state().reached(Event.INVESTIGATION_STARTED)) say("RE-CRATE-EARLY");
                else if(state().has(Item.CASSETTE)) { List<String> pages=new ArrayList<>(document("DOC-TAPE")); pages.addAll(document("DOC-INVENTORY")); objectRead("RE-CRATE",pages); }
                else play("C4-02-MAIN");
            }
            case "cabinet" -> {
                if(!state().knows(Clue.ALTERED_REGISTER)) say("RE-CABINET-LOCKED");
                else if(!state().has(Item.CABINET_KEY)) say("RE-CABINET-ASK");
                else if(!state().reached(Event.RETREAT_TRIAL_DONE)) play("C3-02-MAIN");
                else if(!state().reached(Event.INVESTIGATION_STARTED)) decision();
                else say("RE-CABINET-INVESTIGATE");
            }
            case "cabinet.upper" -> say(state().reached(Event.NAM_MET)?"RE-CAB-UPPER":"RE-CAB-UPPER-EARLY");
            case "board" -> { if(!state().knows(Clue.ALTERED_REGISTER)) say("WORLD-NOTICE"); else if(state().reached(Event.NEWSLETTER_READ)) objectRead("RE-NEWS",document("DOC-NEWS")); else play("C2-03-DOC"); }
            case "door.304" -> {
                if (!state().hallwayBurning()) passage(id);
                else if (!fireActive()) say("RE-FIRE-304-AFTER");
                else if (state().reached(Event.FIRE_DOOR_CHECKED)) say("RE-FIRE-304-REPEAT");
                else play("C2-01-DOOR");
            }
            case "fire.cabinet" -> { if (state().reached(Event.DUC_MET)) say("RE-FIRE-CABINET"); else play("C2-01-TAKE"); }
            case "stairs" -> stairs();
            case "stairs.up" -> {
                passage(id);
                // Back upstairs with the group: the hallway is calm, and Linh checks the cabinet for herself.
                if (state().escorting() && !state().reached(Event.FIRE_DISPROVED)) play("C3-01-HALL");
            }
            case "guard.door" -> {
                passage(id);
                if (!state().reached(Event.DUC_MET)) play("C2-04-MAIN");
                else if (!state().reached(Event.NAM_MET)) play("C3-01-MAIN"); // migrated saves met Đức upstairs
            }
            case "gate" -> { if(state().phenomenon()==Phenomenon.ACTIVE) { move(RoomId.GROUND_FLOOR,"gate"); say("RE-GATE-LOOP"); } else if(StoryConditions.canRequestB(state())) decision(); else say("RE-TEST-FIRST"); }
            case "door.hung" -> {
                if(!state().knows(Clue.ALTERED_REGISTER)) say("RE-HUNG-EARLY");
                else if(!state().reached(Event.RETREAT_TRIAL_DONE)) say("RE-HUNG-LOOP");
                else passage("door.hung");
            }
            case "door.hall" -> passage(id);
            case "guard.drawer" -> {
                if (!state().pickingBatteryCabinet()) say("RE-GDRAWER-DONE");
                else if (state().has(Item.SCREWDRIVER)) say("RE-GDRAWER-TAKEN");
                else play("C4-04-DRAWER");
            }
            case "guard.table" -> {
                if (!state().pickingBatteryCabinet()) say("RE-GTABLE-DONE");
                else if (state().has(Item.HAIRPIN)) say("RE-GTABLE-TAKEN");
                else play("C4-04-HAIRPIN");
            }
            case "guard.cabinet" -> {
                if (!state().pickingBatteryCabinet()) say("RE-GCAB-DONE");
                else if (!state().has(Item.SCREWDRIVER) && !state().has(Item.HAIRPIN)) say("RE-GCAB-NEED-BOTH");
                else if (!state().has(Item.SCREWDRIVER)) say("RE-GCAB-NEED-SCREWDRIVER");
                else if (!state().has(Item.HAIRPIN)) say("RE-GCAB-NEED-HAIRPIN");
                else play("C4-04-PICK");
            }
            case "records" -> { if(state().reached(Event.INVESTIGATION_STARTED)) inspectRecords(); else say("RE-TEST-FIRST"); }
            case "evidence" -> { if(state().knows(Clue.SIGNED_ADDENDUM)) readDocs("DOC-SIGNED",this::explore); else interactNpc("hung"); }
            case "lastdesk" -> say(state().knows(Clue.ALTERED_REGISTER)?"RE-ENDDESK-HAUNT":"RE-ENDDESK-NORMAL");
            case "window" -> say(state().phenomenon()==Phenomenon.ACTIVE?"RE-WINDOW-HAUNT":"RE-WINDOW-NORMAL");
            default -> {if(object.dialogue!=null)play(object.dialogue);else throw new IllegalArgumentException("Unknown interaction "+id+" (configure dialogue)");}
        }
    }
    /**
     * C-04, the way out of the burning school: 304 → hallway (extinguisher cabinet, stairs drill) → lobby → gate.
     * Each spoken beat plays once per attempt, when Linh first reaches its place.
     */
    private void escape(String id) {
        if (present(id)) return; // nobody stops to talk: Hùng is held, the others follow Linh
        SceneCatalog.ObjectDef object = world.scene(state().room()).object(id); // Never execute a remote/unknown object.
        if (!available(object)) return;
        switch (id) {
            case "door.hall", "door.304", "stairs.up" -> { passage(id); escapeBeat(); }
            case "fire.cabinet" -> director.takeEscapeExtinguisher();
            case "stairs" -> {
                if (state().reached(Event.ESCAPE_STAIRS_CLEAR)) { passage(id); escapeBeat(); }
                else if (state().reached(Event.ESCAPE_EXTINGUISHER_TAKEN)) {
                    block = "FIRE-EXTINGUISH"; cue = null;
                    fireExtinguish = new FireExtinguish(ESCAPE_FLAMES);
                } else play("C-04-STAIRS");
            }
            case "gate" -> play("C-04-GATE");
            default -> throw new IllegalArgumentException("Unknown escape interaction " + id);
        }
    }
    /** The hallway and lobby lines of C-04, heard on arriving there for the first time in this attempt. */
    private void escapeBeat() {
        String beat = switch (state().room()) {
            case HALLWAY -> "C-04-HALL";
            case GROUND_FLOOR -> "C-04-LOBBY";
            default -> null;
        };
        if (beat != null && escapeLines.add(beat)) play(beat);
    }
    /** After locking the cabinet for B, the gate is the only way on; every other door keeps Linh in the lobby. */
    private void leaveSchool(String id) {
        if (present(id)) { say("RE-B-WAIT"); return; }
        world.scene(state().room()).object(id); // Unknown ids still fail loudly.
        if (id.equals("gate")) play("B-01-GATE"); else say("RE-B-BACK");
    }
    /** While leading the group to the lock trial, only the way up to 304 and the cabinets stay open. */
    private boolean onWayTo304(String id) {
        return switch (id) {
            case "door.hall" -> state().room() == RoomId.GUARD_ROOM;
            case "stairs.up", "door.304", "fire.cabinet", "cabinet", "cabinet.upper" -> true;
            default -> false;
        };
    }
    /**
     * Trang, Đức and bà Năm walk behind Linh while she leads them to the lock trial (presentation reads this).
     * They stay in the group through talks and close-ups too, so opening one never moves them.
     */
    public List<String> followers() {
        if (!state().escorting() && !escapeBreathing()) return List.of();
        List<String> ids = new ArrayList<>(visibleNpcs());
        ids.retainAll(List.of("trang", "duc", "nam"));
        return List.copyOf(ids);
    }
    private void passage(String id) {SceneCatalog.ObjectDef o=world.scene(state().room()).object(id);move(RoomId.valueOf(o.target),o.spawn);}
    private void stairs() {
        if(!state().knows(Clue.ALTERED_REGISTER)) play("C1-01-EXIT");
        else if(fireActive()) { if(state().reached(Event.EXTINGUISHER_TAKEN)) play("C2-02-AIM"); else say("RE-FIRE-STAIRS"); }
        else passage("stairs");
    }
    private void interactNpc(String id) {
        if(!present(id)) throw new IllegalArgumentException("NPC absent " + id);
        SceneCatalog.CharacterDef definition=world.npc(id);if(definition.requiredEvent!=null&&!state().reached(Event.valueOf(definition.requiredEvent)))return;
        switch(id) {
            case "trang" -> say(trangReminder());
            case "duc" -> { if(!state().reached(Event.DUC_MET)) play("C2-04-MAIN"); else say(state().reached(Event.FINAL_WARNING_DONE)?"RE-DUC-READY":state().knows(Clue.CASSETTE_CONTENT)?"RE-DUC-HEARD":state().reached(Event.DUC_PHOTO_SEEN)?"RE-DUC-FAMILY":"RE-DUC-START",this::ducMenu,true); }
            case "nam" -> say(state().reached(Event.FINAL_WARNING_DONE)?"RE-NAM-READY":state().knows(Clue.CASSETTE_CONTENT)?"RE-NAM-HEARD":state().has(Item.BATTERY_PACK)?"RE-NAM-BAT":state().pickingBatteryCabinet()?"RE-NAM-LOCK":state().knows(Clue.EVACUATION_AND_REPORT)?"RE-NAM-RECORDS":"RE-NAM-KEY",this::namMenu,true);
            case "hung" -> {
                if (state().knows(Clue.SIGNED_ADDENDUM)) play("C5-01-SIGNED");
                else if (state().reached(Event.HUNG_CONFESSION_DONE)) play("C5-01-AFTER");
                else if (state().reached(Event.HUNG_MENU_OPENED)) hungMenu();
                else play("C5-01-OPEN");
            }
            default -> {if(definition.dialogue!=null)play(definition.dialogue);}
        }
    }
    private void ducMenu() {
        List<String> ids=new ArrayList<>(); if(state().reached(Event.INVESTIGATION_STARTED) && !state().reached(Event.DUC_PHOTO_SEEN)) ids.add("CHO-DUC-FAMILY"); ids.add("CHO-DUC-LEAVE");
        menu("DUC","",ids,c -> { if(c.equals("CHO-DUC-FAMILY")) play(state().room()==RoomId.CLASSROOM?"C4-01-TRANS":"C4-01-MAIN"); else explore(); });
    }
    private void namMenu() {
        List<String> ids = new ArrayList<>();
        if (director.canBegin(READ_RECORDS)) ids.add("CHO-NAM-RECORDS");
        // Asking is enough once: afterwards bà Năm has pointed at her cabinet and the batteries come from picking it.
        if (state().reached(Event.RECORDER_CHECKED) && !state().reached(Event.BATTERY_CABINET_KNOWN)) ids.add("CHO-NAM-BAT");
        if (ids.isEmpty()) { explore(); return; }
        ids.add("CHO-NAM-LEAVE");
        menu("NAM", "", ids, choice -> {
            switch (choice) {
            case "CHO-NAM-RECORDS" -> play("C3-05-MAIN");
            case "CHO-NAM-BAT" -> play("C4-04-MAIN");
            case "CHO-NAM-LEAVE" -> explore();
            default -> throw new IllegalArgumentException("Invalid choice for Năm: " + choice);
            }
        });
    }
    private void inspectRecords() {
        if (!state().knows(Clue.EVACUATION_AND_REPORT)) play("C3-05-MAIN");
        else {
            List<String> text = new ArrayList<>(document("DOC-GATE"));
            text.addAll(document("DOC-REPORT"));
            read("RECORDS", text, this::explore);
        }
    }
    private void prepare() {
        if(StoryConditions.canPrepareFinal(state())) play("C6-01-GATHER");
        else play(!state().knows(Clue.CLASS_PHOTO)?"C6-01-MISS-PHOTO":!state().knows(Clue.EVACUATION_AND_REPORT)?"C6-01-MISS-RECORDS":!state().knows(Clue.CASSETTE_CONTENT)?"C6-01-MISS-TAPE":!state().reached(Event.HUNG_CONFESSION_DONE)?"C6-01-MISS-CONFESS":"C6-01-MISS-SIGNED");
    }
    private String trangReminder() {
        GameState s=state();
        if(s.reached(Event.FINAL_WARNING_DONE)) return "RE-TRANG-READY";
        if(s.reached(Event.HUNG_CONFESSION_DONE)) return !s.knows(Clue.CLASS_PHOTO)?"RE-TRANG-PHOTO":!s.knows(Clue.EVACUATION_AND_REPORT)?"RE-TRANG-RECORDS":"RE-TRANG-SIGN";
        if(s.knows(Clue.CASSETTE_CONTENT)) return "RE-TRANG-CONFESS";
        if(s.has(Item.CASSETTE)) return "RE-TRANG-UNHEARD";
        if(s.reached(Event.INVESTIGATION_STARTED)) return s.knows(Clue.EVACUATION_AND_REPORT)?"RE-TRANG-TAPE":"RE-TRANG-RECORDS";
        if(s.reached(Event.NAM_MET)) return "RE-TRANG-LOCK";
        if(s.reached(Event.FIRE_OUT)) return "RE-TRANG-DOWN";
        if(s.reached(Event.EXTINGUISHER_TAKEN)) return "RE-TRANG-SPRAY";
        if(s.knows(Clue.ALTERED_REGISTER)) return "RE-TRANG-FIRE";
        return s.knows(Clue.CLASS_PHOTO)?"RE-TRANG-START2":"RE-TRANG-START";
    }
    private String tapeObjective() { return state().has(Item.BATTERY_PACK)?"OBJ-12":state().pickingBatteryCabinet()?"OBJ-11A":state().reached(Event.RECORDER_CHECKED)?"OBJ-11":state().has(Item.CASSETTE)?"OBJ-10":"OBJ-09"; }
    public String objectiveId() {
        GameState s=state(); if(s.ending()!=Ending.NONE) return null;
        if(s.escaping()&&s.reached(Event.ESCAPE_EXTINGUISHER_TAKEN)&&!s.reached(Event.ESCAPE_STAIRS_CLEAR)) return "OBJ-03";
        if(s.requestedEnding()!=Ending.NONE) return "OBJ-18";
        if(s.reached(Event.FINAL_PREPARED)) return "OBJ-17";
        if(objectiveOverride!=null) return objectiveOverride;
        if(s.reached(Event.INVESTIGATION_STARTED)) {
            if(s.reached(Event.FINAL_WARNING_DONE)) return "OBJ-16";
            if(s.reached(Event.HUNG_CONFESSION_DONE)) return !s.knows(Clue.CLASS_PHOTO)?"OBJ-14":!s.knows(Clue.EVACUATION_AND_REPORT)?"OBJ-08":"OBJ-15";
            if(s.knows(Clue.CASSETTE_CONTENT)) return "OBJ-13";
            if(s.has(Item.CASSETTE)) return tapeObjective();
            return s.knows(Clue.EVACUATION_AND_REPORT)?"OBJ-09":"OBJ-08";
        }
        if(s.reached(Event.HUNG_INTRO_DONE)) return "OBJ-07";
        if(s.reached(Event.RETREAT_TRIAL_DONE)) return "OBJ-06";
        if(s.reached(Event.NAM_MET)) return s.reached(Event.FIRE_DISPROVED) || s.room() == RoomId.ROOM_304 ? "OBJ-05" : "OBJ-05A";
        if(s.reached(Event.FIRE_OUT)) return "OBJ-04";
        if(s.reached(Event.EXTINGUISHER_TAKEN)) return "OBJ-03";
        if(s.reached(Event.FIRE_WOKE)) return "OBJ-02";
        if(s.knows(Clue.ALTERED_REGISTER)) return null;
        return s.reached(Event.INITIAL_SCENE_DONE)?"OBJ-01":null;
    }
    public String objective() { String id=objectiveId();return id==null?"":content.text(id); }
    public List<Note> notes() {
        List<Note> result=new ArrayList<>(); GameState s=state();
        result.add(new Note("NOTE-MESSAGE",content.text("NOTE-MESSAGE"),document("DOC-MSG")));
        addNote(result,s.knows(Clue.CLASS_PHOTO),"PHOTO",s.knows(Clue.SIGNED_ADDENDUM)?"NOTE-PHOTO-02":"NOTE-PHOTO-01","DOC-PHOTO");
        addNote(result,s.knows(Clue.ALTERED_REGISTER),"REGISTER",s.reached(Event.HUNG_CONFESSION_DONE)?"NOTE-REGISTER-02":"NOTE-REGISTER-01","DOC-REGISTER");
        addNote(result,s.reached(Event.FIRE_OUT),"FIRE","NOTE-FIRE-01",null);
        if(s.reached(Event.DUC_MET)) {
            List<String> text=new ArrayList<>(List.of(content.text("NOTE-DUC-01")));
            if(s.knows(Clue.CASSETTE_CONTENT)) { String first=content.text("NOTE-DUC-01"); text=new ArrayList<>(List.of(first.substring(0,first.indexOf("Gia đình")),content.text("NOTE-DUC-02"))); }
            result.add(new Note("DUC",content.text("NOTE-DUC-TITLE"),text));
        }
        addNote(result,s.reached(Event.NAM_MET),"ESCAPE",s.reached(Event.RETREAT_TRIAL_DONE)?"NOTE-ESCAPE-01":"NOTE-ESCAPE-BEFORE",null);
        addNote(result,s.reached(Event.HUNG_INTRO_DONE),"HUNG",s.reached(Event.HUNG_CONFESSION_DONE)?"NOTE-CONFESSION-01":"NOTE-HUNG-01",null);
        if(s.knows(Clue.EVACUATION_AND_REPORT)) {
            List<String> text=new ArrayList<>(List.of(content.text("NOTE-RECORDS-01")));
            if(s.knows(Clue.CASSETTE_CONTENT)) text.add(content.text("NOTE-RECORDS-02"));
            if(s.reached(Event.HUNG_CONFESSION_DONE)) text.add(content.text("NOTE-RECORDS-03"));
            text.addAll(document("DOC-GATE"));text.addAll(document("DOC-REPORT"));result.add(new Note("RECORDS",content.text("NOTE-RECORDS-TITLE"),text));
        }
        addNote(result,s.reached(Event.DUC_PHOTO_SEEN),"FAMILY","NOTE-FAMILY-01","DOC-FAMILY");
        if(s.has(Item.CASSETTE)) {
            List<String> text=new ArrayList<>(List.of(content.text("NOTE-TAPE-01")));
            if(s.knows(Clue.CASSETTE_CONTENT)) { text.set(0,content.text("DOC-TAPE-01")); text.add(content.text("DOC-INVENTORY-04"));text.add(content.text("NOTE-TAPE-02")); }
            text.addAll(document("DOC-INVENTORY"));result.add(new Note("TAPE",content.text("NOTE-TAPE-TITLE"),text));
        }
        addNote(result,s.reached(Event.RECORDER_CHECKED),"POWER",s.knows(Clue.CASSETTE_CONTENT)?"NOTE-POWER-03":s.has(Item.BATTERY_PACK)?"NOTE-POWER-02":s.pickingBatteryCabinet()?"NOTE-POWER-01A":"NOTE-POWER-01",null);
        addNote(result,s.reached(Event.SIDE_B_HEARD),"SIDEB","NOTE-SIDEB-01",null);
        addNote(result,s.knows(Clue.SIGNED_ADDENDUM),"SIGNED","NOTE-SIGNED-01","DOC-SIGNED");
        addNote(result,s.reached(Event.NEWSLETTER_READ)||s.reached(Event.FINAL_WARNING_DONE),"WARNING",s.reached(Event.FINAL_WARNING_DONE)?"NOTE-WARNING-02":"NOTE-WARNING-01",s.reached(Event.NEWSLETTER_READ)?"DOC-NEWS":null);
        if(s.knows(Clue.CASSETTE_CONTENT)) result.add(new Note("TRANSCRIPT",content.text("TRANSCRIPT-TITLE"),document("TRANSCRIPT")));
        if(StoryConditions.fullReady(s)) result.add(new Note("READY",content.text("OBJ-16"),List.of(content.text("NOTE-READY"))));
        return List.copyOf(result);
    }
    /** Linh's last page in B: only what this run actually learned, then the choice she made with it. */
    public Note leavingNote() {
        GameState s=state(); List<String> lines=new ArrayList<>();
        for(Clue clue:Clue.values()) if(s.knows(clue)) lines.add(content.text(switch(clue) {
            case CLASS_PHOTO -> "NOTE-B-PHOTO"; case ALTERED_REGISTER -> "NOTE-B-REGISTER";
            case EVACUATION_AND_REPORT -> "NOTE-B-RECORDS"; case CASSETTE_CONTENT -> "NOTE-B-TAPE"; case SIGNED_ADDENDUM -> "NOTE-B-SIGNED";
        }));
        lines.add(content.text(s.reached(Event.FINAL_PREPARED)?"NOTE-B-FULL":"NOTE-B-EARLY"));
        return new Note("B",content.text("NOTE-B-TITLE"),List.copyOf(lines));
    }
    private void addNote(List<Note> out,boolean available,String id,String body,String doc) {
        if(!available) return; List<String> lines=new ArrayList<>(List.of(content.text(body))); if(doc!=null) lines.addAll(document(doc));out.add(new Note(id,content.text("NOTE-"+id+"-TITLE"),lines));
    }
    public void toggleNotes() {
        if(notes) { notes=false;explore();return; }
        if(!exploring()) return; notes=true; notesMenu();
    }
    private void notesMenu() {
        List<Note> available=notes(); List<DialogueChoice> options=new ArrayList<>();
        for(Note n:available) options.add(new DialogueChoice(n.id(),n.title(),"END"));
        if(state().book()==BookLocation.CARRIED) options.add(new DialogueChoice("BOOK",content.text("UI-BOOK-ITEM"),"END"));
        options.add(new DialogueChoice("BACK",content.text("UI-BACK"),"END"));
        block="NOTES";elapsed=0;cue=null;leavable=true;dialogue.start(content.menu("NOTES",content.text("UI-NOTES-TITLE"),options),c -> {
            if(c.equals("BOOK")) bookMenu(); else if(c.equals("BACK")) explore();
            else read(c,available.stream().filter(n->n.id().equals(c)).findFirst().orElseThrow().text(),this::notesMenu);
        });
    }
    private void bookMenu() {
        say(state().reached(Event.FINAL_WARNING_DONE)?"RE-REGISTER-WARN":state().reached(Event.HUNG_CONFESSION_DONE)?"RE-REGISTER-CONFESS":"RE-REGISTER",() ->
            menu("BOOK","",List.of("CHO-REG-READ","CHO-REG-CLOSE","CHO-REG-BACK"),c -> {
                if(c.equals("CHO-REG-READ")) { director.openBook(); readDocs("DOC-REGISTER",this::bookMenu); }
                else if(c.equals("CHO-REG-CLOSE")) { director.closeBook(); say(state().reached(Event.NAM_MET)?present("trang")?"RE-CLOSE-KNOWN-WITH":"RE-CLOSE-KNOWN-ALONE":present("trang")?"RE-CLOSE-UNKNOWN-WITH":"RE-CLOSE-UNKNOWN-ALONE"); }
                else explore();
            }),true);
    }
}
