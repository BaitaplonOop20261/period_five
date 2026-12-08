package com.room304.story;

import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import java.util.*;
import static com.room304.story.GameState.*;

/** Versioned progress contract used by SaveStore; transient runtime objects are never serialized. */
public final class ProgressSnapshot {
    private ProgressSnapshot() {}
    /**
     * 2: the C2 stairs loop became the hallway fire (FIRE_* events, FIRE stage, no second floor).
     * 3: the C4-04 batteries are picked out of bà Năm's locked cabinet (BATTERY_CABINET_KNOWN, lock tools).
     */
    public static final int VERSION = 3;
    public static final class Data {
        public int version;
        public String room, book, ending, requestedEnding, npcStage, tape, battery, records, supplement;
        public boolean cabinetLocked, bookCoverClosed;
        public String[] items, clues, events, completed;
    }
    /**
     * Stable points only: exploring, a finished ending, or walking out of the burning school in C-04. A save
     * from before ending C simply has no SIDE_B_HEARD/HUNG_DENIED_SIDE_B/ESCAPE_* events, read as not reached.
     */
    public static String encode(GameState s) {
        if (s.book == BookLocation.DESK_HUNG || (s.requestedEnding != Ending.NONE && s.ending == Ending.NONE && !s.escaping()))
            throw new IllegalStateException("Snapshot requires a stable exploration/ending boundary");
        Data d = new Data();
        d.version = VERSION; d.room = s.room.name(); d.book = s.book.name(); d.ending = s.ending.name();
        d.requestedEnding = s.requestedEnding.name(); d.npcStage = s.npcStage.name();
        d.tape = s.tape.name(); d.battery = s.battery.name(); d.records = s.records.name(); d.supplement = s.supplement.name();
        d.cabinetLocked = s.cabinetLocked; d.bookCoverClosed = s.bookCoverClosed;
        d.items = s.items.stream().map(Enum::name).toArray(String[]::new);
        d.clues = s.clues.stream().map(Enum::name).toArray(String[]::new);
        d.events = s.events.stream().map(Enum::name).toArray(String[]::new);
        d.completed = s.completed.toArray(String[]::new);
        Json json = new Json(); json.setUsePrototypes(false); json.setOutputType(JsonWriter.OutputType.json);
        return json.toJson(d);
    }
    public static GameState decode(String text, String source) {
        try {
            Data d = new Json().fromJson(Data.class, text);
            if (d == null || d.version < 1 || d.version > VERSION) throw new IllegalArgumentException("Unsupported snapshot version");
            if (d.version == 1) migrateLoopToFire(d);
            if (d.version == 2) migrateBatteryCabinet(d);
            GameState s = new GameState();
            s.room = RoomId.valueOf(d.room); s.book = BookLocation.valueOf(d.book);
            s.ending = Ending.valueOf(d.ending); s.requestedEnding = Ending.valueOf(d.requestedEnding);
            s.npcStage = NpcStage.valueOf(d.npcStage); s.tape = TapeLocation.valueOf(d.tape);
            s.battery = BatteryLocation.valueOf(d.battery); s.records = RecordsLocation.valueOf(d.records);
            s.supplement = SupplementLocation.valueOf(d.supplement);
            s.cabinetLocked = d.cabinetLocked; s.bookCoverClosed = d.bookCoverClosed;
            readEnums(d.items, Item.class, s.items); readEnums(d.clues, Clue.class, s.clues); readEnums(d.events, Event.class, s.events);
            if (d.completed == null) throw new IllegalArgumentException("Missing completed steps");
            for (String id : d.completed) if (id == null
                || Arrays.stream(StoryDirector.Action.values()).noneMatch(a -> a.contentId().equals(id))
                || !s.completed.add(id))
                throw new IllegalArgumentException("Invalid/duplicate completed ID " + id);
            validate(s);
            return s;
        } catch (RuntimeException e) { throw new IllegalArgumentException("Invalid progress snapshot " + source + ": " + e.getMessage(), e); }
    }
    private static final Set<String> LOOP_EVENTS = Set.of("STAIRS_ONCE", "MARK_RIGHT", "RETURNED_TO_MARK", "LOOP_CONFIRMED",
        "GUARD_DOOR_REVEALED", "CHALK_MARK", "DUC_ASKED_PHOTO", "DUC_ASKED_NAM", "SECOND_FLOOR_REACHED", "LOBBY_REACHED");
    /**
     * Version 1 saves came from the stairs loop. A run past the old opening (Đức met) is treated as having
     * put the fire out; a run still inside the loop goes back to the hallway, where resume replays C2-01.
     */
    private static void migrateLoopToFire(Data d) {
        if (d.events == null || d.completed == null) return;
        boolean metDuc = Arrays.asList(d.events).contains("DUC_MET");
        List<String> events = new ArrayList<>();
        for (String e : d.events) if (!LOOP_EVENTS.contains(e)) events.add(e);
        List<String> completed = new ArrayList<>();
        for (String c : d.completed) if (!Set.of("C2-01", "C2-02-MAIN", "C2-04").contains(c)) completed.add(c);
        if (metDuc) {
            events.addAll(List.of("FIRE_WOKE", "EXTINGUISHER_TAKEN", "FIRE_OUT"));
            completed.addAll(List.of("C2-01", "C2-02", "C2-04"));
        } else {
            events.remove("DUC_MET");
            if (Arrays.asList(d.clues == null ? new String[0] : d.clues).contains("ALTERED_REGISTER")) d.room = "HALLWAY";
        }
        if ("SECOND_FLOOR".equals(d.room)) d.room = "HALLWAY";
        if ("LOOP".equals(d.npcStage)) d.npcStage = "FIRE";
        d.events = events.toArray(String[]::new);
        d.completed = completed.toArray(String[]::new);
        d.version = 2;
    }
    /** Version 2 handed the batteries over in conversation; a run that has them already knows the cabinet. */
    private static void migrateBatteryCabinet(Data d) {
        if (d.items != null && d.events != null && Arrays.asList(d.items).contains("BATTERY_PACK")
            && !Arrays.asList(d.events).contains("BATTERY_CABINET_KNOWN")) {
            d.events = Arrays.copyOf(d.events, d.events.length + 1);
            d.events[d.events.length - 1] = "BATTERY_CABINET_KNOWN";
        }
        d.version = 3;
    }
    private static <E extends Enum<E>> void readEnums(String[] names, Class<E> type, Set<E> target) {
        if (names == null) throw new IllegalArgumentException("Missing " + type.getSimpleName() + " set");
        for (String name : names) if (!target.add(Enum.valueOf(type, name))) throw new IllegalArgumentException("Duplicate " + name);
    }
    private static void require(boolean condition, String reason) { if (!condition) throw new IllegalArgumentException(reason); }
    /** Stronger than a general snapshot: a fresh session must resume without a missing callback. */
    public static void validateForResume(GameState s) {
        validate(s);
        if (s.escaping()) { validateEscape(s); return; }
        require(s.ending==Ending.NONE&&s.requestedEnding==Ending.NONE&&s.reached(Event.INITIAL_SCENE_DONE),"File lưu không nằm ở mốc khám phá");
        require(!s.reached(Event.RETREAT_TRIAL_DONE)||s.reached(Event.HUNG_INTRO_DONE),"Chưa hoàn tất cảnh gặp thầy Hùng");
        require(!s.knows(Clue.SIGNED_ADDENDUM)||s.reached(Event.FINAL_WARNING_DONE),"Chưa hoàn tất cảnh cảnh báo");
        require(!s.reached(Event.FINAL_PREPARED),"Không thể lưu giữa lựa chọn kết thúc");
        require(!s.completed.contains(StoryDirector.Action.LOCK_REGISTER.contentId())||s.reached(Event.RETREAT_TRIAL_DONE),"Bước khóa sổ chưa hoàn tất");
        require(!s.knows(Clue.ALTERED_REGISTER)||s.book==BookLocation.CARRIED,"Vị trí sổ không thuộc mốc khám phá");
        require(s.tape==(s.has(Item.CASSETTE)?TapeLocation.CARRIED:TapeLocation.CRATE),"Băng còn trong cảnh đang chạy");
        require(s.records==RecordsLocation.GUARD_ROOM,"Hồ sơ còn trong cảnh kết thúc");
        require(s.battery==(s.knows(Clue.CASSETTE_CONTENT)?BatteryLocation.PLAYER:s.has(Item.BATTERY_PACK)?BatteryLocation.CARRIED:BatteryLocation.GUARD_ROOM),"Vị trí pin không thuộc mốc khám phá");
        require(s.supplement==(s.knows(Clue.SIGNED_ADDENDUM)?SupplementLocation.CARRIED:SupplementLocation.NONE),"Bản bổ sung còn trong cảnh đang chạy");
        for(StoryDirector.Action action:StoryDirector.Action.values()){
            Boolean effect=switch(action){
                case OPENING->s.reached(Event.OPENING_DONE);case PHOTO->s.knows(Clue.CLASS_PHOTO);case OPEN_REGISTER->s.knows(Clue.ALTERED_REGISTER);
                case WAKE_IN_FIRE->s.reached(Event.FIRE_WOKE);case PUT_OUT_FIRE->s.reached(Event.FIRE_OUT);case MEET_DUC->s.reached(Event.DUC_MET);
                case RECEIVE_KEY->s.reached(Event.NAM_MET);case LOCK_REGISTER,VERIFY_EXIT->s.reached(Event.RETREAT_TRIAL_DONE);case MEET_HUNG->s.reached(Event.HUNG_INTRO_DONE);
                case REOPEN_REGISTER->s.reached(Event.INVESTIGATION_STARTED);case READ_RECORDS->s.knows(Clue.EVACUATION_AND_REPORT);case FAMILY_PHOTO->s.reached(Event.DUC_PHOTO_SEEN);
                case READ_NEWSLETTER->s.reached(Event.NEWSLETTER_READ);case TAKE_TAPE->s.has(Item.CASSETTE);case CHECK_POWER->s.reached(Event.RECORDER_CHECKED);
                case RECEIVE_BATTERIES->s.has(Item.BATTERY_PACK);case HEAR_TAPE->s.knows(Clue.CASSETTE_CONTENT);case CONFESS->s.reached(Event.HUNG_CONFESSION_DONE);
                case SIGN->s.knows(Clue.SIGNED_ADDENDUM);case WARNING->s.reached(Event.FINAL_WARNING_DONE);default->null;
            };
            if(effect!=null)require(effect==s.completed.contains(action.contentId()),"Tiến độ không khớp bước "+action.contentId());
        }
    }
    /** C-04: the register stays with Nga, the evidence burns on the teacher's table; only the walk out remains. */
    private static void validateEscape(GameState s) {
        require(s.requestedEnding==Ending.C&&s.completed.contains(StoryDirector.Action.ESCAPE_C.contentId())
            &&!s.completed.contains(StoryDirector.Action.EXIT_C.contentId())&&!s.reached(Event.OUTSIDE_ALL),"File lưu không nằm trong đoạn thoát khỏi trường");
        require(s.room==RoomId.ROOM_304||s.room==RoomId.HALLWAY||s.room==RoomId.GROUND_FLOOR,"Vị trí không thuộc đường thoát khỏi trường");
        require(s.tape==TapeLocation.FINAL_TABLE&&s.records==RecordsLocation.FINAL_TABLE&&s.supplement==SupplementLocation.FINAL_TABLE
            &&s.battery==BatteryLocation.PLAYER,"Tư liệu không còn trên bàn cuối");
    }
    private static void validate(GameState s) {
        require(s.book != BookLocation.DESK_HUNG && (s.requestedEnding == Ending.NONE || s.ending != Ending.NONE || s.escaping()), "Unstable scene boundary");
        require(!s.reached(Event.INITIAL_SCENE_DONE)||s.reached(Event.OPENING_DONE),"Initial room before opening");
        require(s.knows(Clue.ALTERED_REGISTER)==(s.book!=BookLocation.TABLE_304),"Register knowledge/location conflict");
        require(s.ending!=Ending.NONE||(!s.reached(Event.OUTSIDE_ALL)&&!s.reached(Event.RESOLVED)),"Exit/resolution without completed ending");
        require(!s.reached(Event.SIDE_B_HEARD)||(s.has(Item.CASSETTE)&&s.has(Item.BATTERY_PACK)),"Side B without tape/batteries");
        require(!s.reached(Event.HUNG_DENIED_SIDE_B)||(s.reached(Event.SIDE_B_HEARD)&&s.knows(Clue.SIGNED_ADDENDUM)),"Denial without side B/signing");
        require((!s.reached(Event.ESCAPE_EXTINGUISHER_TAKEN)&&!s.reached(Event.ESCAPE_STAIRS_CLEAR))||s.npcStage==NpcStage.ESCAPE,"Escape progress outside the escape");
        require(!s.reached(Event.ESCAPE_STAIRS_CLEAR)||s.reached(Event.ESCAPE_EXTINGUISHER_TAKEN),"Stairs cleared without extinguisher");
        require((s.book==BookLocation.LAST_DESK)==(s.requestedEnding==Ending.C),"Register on the last desk outside ending C");
        require(s.supplement!=SupplementLocation.DESK_HUNG,"Unfinished signed document handover");
        require(!s.reached(Event.FIRE_WOKE)||s.knows(Clue.ALTERED_REGISTER),"Fire without register");
        require(!s.reached(Event.FIRE_DOOR_CHECKED)||s.reached(Event.FIRE_WOKE),"Door checked before the fire");
        require(!s.reached(Event.EXTINGUISHER_TAKEN)||s.reached(Event.FIRE_WOKE),"Extinguisher before fire");
        require(!s.reached(Event.FIRE_OUT)||s.reached(Event.EXTINGUISHER_TAKEN),"Fire out without extinguisher");
        require(!s.reached(Event.DUC_MET)||s.reached(Event.FIRE_OUT),"Duc before fire out");
        require(!s.reached(Event.NAM_MET)||s.reached(Event.DUC_MET),"Key meeting before Duc");
        require(!s.reached(Event.FIRE_DISPROVED)||s.reached(Event.NAM_MET),"Calm hallway before the key meeting");
        require(!s.has(Item.CASSETTE)||s.reached(Event.INVESTIGATION_STARTED),"Tape before investigation");
        require(!s.reached(Event.RECORDER_CHECKED)||s.has(Item.CASSETTE),"Power check without tape");
        require(!s.has(Item.BATTERY_PACK)||s.reached(Event.RECORDER_CHECKED),"Batteries before power check");
        require(!s.reached(Event.BATTERY_CABINET_KNOWN)||s.reached(Event.RECORDER_CHECKED),"Battery cabinet before power check");
        require(!s.has(Item.BATTERY_PACK)||s.reached(Event.BATTERY_CABINET_KNOWN),"Batteries without the cabinet");
        require((!s.has(Item.SCREWDRIVER)&&!s.has(Item.HAIRPIN))||s.pickingBatteryCabinet(),"Lock tools outside the battery cabinet");
        require(!s.knows(Clue.EVACUATION_AND_REPORT)||s.reached(Event.INVESTIGATION_STARTED),"Records before investigation");
        require(!s.reached(Event.DUC_PHOTO_SEEN)||(s.reached(Event.INVESTIGATION_STARTED)&&s.knows(Clue.CLASS_PHOTO)),"Invalid family photo");
        require(!s.reached(Event.FINAL_PREPARED)||(StoryConditions.evidenceComplete(s)&&s.reached(Event.FINAL_WARNING_DONE)&&s.reached(Event.INVESTIGATION_STARTED)),"Prepared without all gates");
        require(s.has(Item.CABINET_KEY)==(s.reached(Event.NAM_MET)&&(s.ending==Ending.NONE||s.ending==Ending.C)),"Key ownership conflicts with progress");
        NpcStage expected=s.completed.contains(StoryDirector.Action.ESCAPE_C.contentId())?NpcStage.ESCAPE:s.reached(Event.OUTSIDE_ALL)?s.requestedEnding==Ending.A?NpcStage.EXIT_A:NpcStage.EXIT_B:
            s.requestedEnding==Ending.B&&s.completed.contains(StoryDirector.Action.LOCK_FOR_B.contentId())?NpcStage.LEAVE_B:
            s.reached(Event.FINAL_PREPARED)||s.requestedEnding==Ending.B?NpcStage.FINAL:s.reached(Event.FINAL_WARNING_DONE)?NpcStage.READY:
            s.reached(Event.HUNG_CONFESSION_DONE)?NpcStage.CONFRONT:s.reached(Event.INVESTIGATION_STARTED)?NpcStage.INVESTIGATE:
            s.reached(Event.HUNG_INTRO_DONE)?NpcStage.DECISION:s.reached(Event.DUC_MET)?NpcStage.GROUP:
            s.knows(Clue.ALTERED_REGISTER)?NpcStage.FIRE:s.reached(Event.OPENING_DONE)?NpcStage.INITIAL:NpcStage.INTRO;
        require(s.npcStage==expected,"NPC stage conflicts with story progress");
        for(StoryDirector.Action action:StoryDirector.Action.values())if(s.completed.contains(action.contentId())) {
            boolean applied=switch(action) {
                case OPENING->s.reached(Event.OPENING_DONE);case PHOTO->s.knows(Clue.CLASS_PHOTO);case OPEN_REGISTER->s.knows(Clue.ALTERED_REGISTER);
                case WAKE_IN_FIRE->s.reached(Event.FIRE_WOKE);case PUT_OUT_FIRE->s.reached(Event.FIRE_OUT);case MEET_DUC->s.reached(Event.DUC_MET);
                case RECEIVE_KEY,LOCK_REGISTER->s.reached(Event.NAM_MET);case VERIFY_EXIT->s.reached(Event.RETREAT_TRIAL_DONE);case MEET_HUNG->s.reached(Event.HUNG_INTRO_DONE);
                case REOPEN_REGISTER->s.reached(Event.INVESTIGATION_STARTED);case READ_RECORDS->s.knows(Clue.EVACUATION_AND_REPORT);case FAMILY_PHOTO->s.reached(Event.DUC_PHOTO_SEEN);
                case READ_NEWSLETTER->s.reached(Event.NEWSLETTER_READ);case TAKE_TAPE->s.has(Item.CASSETTE);case CHECK_POWER->s.reached(Event.RECORDER_CHECKED);
                case RECEIVE_BATTERIES->s.has(Item.BATTERY_PACK);case HEAR_TAPE->s.knows(Clue.CASSETTE_CONTENT);case CONFESS->s.reached(Event.HUNG_CONFESSION_DONE);
                case SIGN->s.knows(Clue.SIGNED_ADDENDUM);case WARNING->s.reached(Event.FINAL_WARNING_DONE);case PREPARE_FINAL->s.reached(Event.FINAL_PREPARED);
                case REQUEST_A->s.requestedEnding==Ending.A;case RESOLVE_A->s.reached(Event.RESOLVED);case EXIT_A->s.reached(Event.OUTSIDE_ALL)&&s.requestedEnding==Ending.A;case FINISH_A->s.ending==Ending.A;
                case REQUEST_B,LOCK_FOR_B->s.requestedEnding==Ending.B;case EXIT_B->s.reached(Event.OUTSIDE_ALL)&&s.requestedEnding==Ending.B;case FINISH_B->s.ending==Ending.B;
                case HEAR_SIDE_B->s.reached(Event.SIDE_B_HEARD);
                case REQUEST_C->s.requestedEnding==Ending.C&&s.book==BookLocation.LAST_DESK;case ESCAPE_C->s.npcStage==NpcStage.ESCAPE;
                case EXIT_C->s.reached(Event.OUTSIDE_ALL)&&s.requestedEnding==Ending.C;case FINISH_C->s.ending==Ending.C;
            };require(applied,"Completed action without its effect: "+action.contentId());
        }
        require(!s.knows(Clue.CASSETTE_CONTENT) || (s.has(Item.CASSETTE) && s.has(Item.BATTERY_PACK)), "Heard tape without tape/batteries");
        require(!s.reached(Event.HUNG_CONFESSION_DONE) || s.knows(Clue.CASSETTE_CONTENT), "Confession without tape content");
        require(!s.knows(Clue.SIGNED_ADDENDUM) || StoryConditions.evidenceComplete(s), "Signed without evidence/confession");
        require(!s.reached(Event.FINAL_WARNING_DONE) || s.knows(Clue.SIGNED_ADDENDUM), "Warning without signing");
        require(!s.reached(Event.RETREAT_TRIAL_DONE) || (s.reached(Event.NAM_MET) && s.knows(Clue.ALTERED_REGISTER)), "Trial without key meeting/register");
        require(!s.reached(Event.HUNG_INTRO_DONE) || s.reached(Event.RETREAT_TRIAL_DONE), "Hung intro before trial");
        require(!s.reached(Event.INVESTIGATION_STARTED) || s.reached(Event.HUNG_INTRO_DONE), "Investigation before intro");
        require(s.book != BookLocation.LOCKED_CABINET || s.cabinetLocked, "Register in unlocked cabinet");
        require(s.has(Item.CASSETTE) == (s.tape != TapeLocation.CRATE), "Tape ownership/location conflict");
        require(s.has(Item.BATTERY_PACK) == (s.battery != BatteryLocation.GUARD_ROOM), "Battery ownership/location conflict");
        require(s.knows(Clue.SIGNED_ADDENDUM) == (s.supplement != SupplementLocation.NONE), "Supplement knowledge/location conflict");
        require(s.book != BookLocation.FINAL_TABLE || s.reached(Event.FINAL_PREPARED), "Final table without preparation");
        require(s.ending == Ending.NONE || s.ending == Ending.C || (s.ending == s.requestedEnding && s.reached(Event.OUTSIDE_ALL)
            && (s.room == RoomId.GROUND_FLOOR || s.room == RoomId.GUARD_ROOM) && !s.has(Item.CABINET_KEY)), "Ending without exit/key return");
        require(s.ending != Ending.A || (s.reached(Event.RESOLVED) && s.clues.size() == Clue.values().length && s.book == BookLocation.CARRIED), "Incomplete A");
        require(s.requestedEnding != Ending.C || (StoryConditions.fullReady(s) && s.reached(Event.FINAL_PREPARED)
            && s.reached(Event.SIDE_B_HEARD) && s.reached(Event.HUNG_DENIED_SIDE_B) && !s.reached(Event.RESOLVED)), "Ending C without its gates");
        require(s.ending != Ending.C || (s.npcStage == NpcStage.ESCAPE && s.reached(Event.ESCAPE_STAIRS_CLEAR)
            && s.reached(Event.OUTSIDE_ALL)), "Incomplete C");
        require(s.ending != Ending.B || (s.book == BookLocation.LOCKED_CABINET
            && s.knows(Clue.ALTERED_REGISTER) && s.reached(Event.NAM_MET)
            && s.reached(Event.RETREAT_TRIAL_DONE) && s.reached(Event.HUNG_INTRO_DONE)
            && !s.reached(Event.RESOLVED)), "Incomplete B");
    }
}
