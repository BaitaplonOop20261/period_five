package com.room304.story;

import java.util.*;

/** Progress of ONE playthrough. No textures, UI, timers or duplicated player coordinates. */
public final class GameState {
    public enum RoomId { ROOM_304, HALLWAY, CLASSROOM, GUARD_ROOM, GROUND_FLOOR }
    /** LAST_DESK: ending C, Linh put the register on Nga's last desk for her to read the roll herself. */
    public enum BookLocation { TABLE_304, CARRIED, LOCKED_CABINET, DESK_HUNG, FINAL_TABLE, LAST_DESK }
    /** SCREWDRIVER and HAIRPIN are bà Năm's, borrowed only to pick the battery cabinet (C4-04). */
    public enum Item { CABINET_KEY, CASSETTE, BATTERY_PACK, SCREWDRIVER, HAIRPIN }
    public enum Clue { CLASS_PHOTO, ALTERED_REGISTER, EVACUATION_AND_REPORT, CASSETTE_CONTENT, SIGNED_ADDENDUM }
    public enum Event {
        OPENING_DONE, FIRE_WOKE, EXTINGUISHER_TAKEN, FIRE_OUT, DUC_MET, NAM_MET,
        RETREAT_TRIAL_DONE, HUNG_INTRO_DONE, INVESTIGATION_STARTED, RECORDER_CHECKED,
        HUNG_CONFESSION_DONE, FINAL_WARNING_DONE, DUC_PHOTO_SEEN, NGA_IDENTIFIED,
        NEWSLETTER_READ, FINAL_PREPARED, OUTSIDE_ALL, RESOLVED,
        INITIAL_SCENE_DONE, PLAYER_EXAMINED,
        STAY_EXPLAINED, HUNG_MENU_OPENED, ASKED_REGISTER, ASKED_REGISTER_PHOTO, ASKED_COUNT,
        /** C3-01-HALL: back on the third floor with the group, the hallway was never burnt. */
        FIRE_DISPROVED,
        /** C4-04: bà Năm told Linh the batteries are in her locked filing cabinet, and the key is at her home. */
        BATTERY_CABINET_KNOWN,
        /** C4-05, only in a run after A and B: the burnt side of the tape, Hùng on the stairs promising help. */
        SIDE_B_HEARD,
        /** C5-05: Hùng admitted side B aloud but refused to write it into the addendum. */
        HUNG_DENIED_SIDE_B,
        /** C-04, the escape from the burning school: the extinguisher from the hallway cabinet is in Linh's hands. */
        ESCAPE_EXTINGUISHER_TAKEN,
        /** C-04: the fire blocking the stairs is out. */
        ESCAPE_STAIRS_CLEAR,
        FIRE_DOOR_CHECKED
    }
    public enum Ending { NONE, A, B, C }
    public enum Phenomenon { NORMAL, ACTIVE, SUSPENDED, RESOLVED }
    /** ESCAPE: ending C from the fire on; Trang, Đức and bà Năm follow Linh, Hùng stays at the last desk. */
    public enum NpcStage { INTRO, INITIAL, FIRE, GROUP, DECISION, INVESTIGATE, CONFRONT, READY, FINAL, LEAVE_B, EXIT_A, EXIT_B, ESCAPE }
    public enum TapeLocation { CRATE, CARRIED, PLAYER, FINAL_TABLE }
    public enum BatteryLocation { GUARD_ROOM, CARRIED, PLAYER }
    public enum RecordsLocation { GUARD_ROOM, FINAL_TABLE, NAM, CARRIED }
    public enum SupplementLocation { NONE, DESK_HUNG, CARRIED, FINAL_TABLE }

    RoomId room = RoomId.HALLWAY;
    BookLocation book = BookLocation.TABLE_304;
    final EnumSet<Item> items = EnumSet.noneOf(Item.class);
    final EnumSet<Clue> clues = EnumSet.noneOf(Clue.class);
    final EnumSet<Event> events = EnumSet.noneOf(Event.class);
    final Set<String> completed = new LinkedHashSet<>();
    Ending requestedEnding = Ending.NONE;
    Ending ending = Ending.NONE;
    NpcStage npcStage = NpcStage.INTRO;
    boolean cabinetLocked = true;
    boolean bookCoverClosed = true;
    TapeLocation tape = TapeLocation.CRATE;
    BatteryLocation battery = BatteryLocation.GUARD_ROOM;
    RecordsLocation records = RecordsLocation.GUARD_ROOM;
    SupplementLocation supplement = SupplementLocation.NONE;

    public RoomId room() { return room; }
    public BookLocation book() { return book; }
    public Ending ending() { return ending; }
    public Ending requestedEnding() { return requestedEnding; }
    public NpcStage npcStage() { return npcStage; }
    public boolean cabinetLocked() { return cabinetLocked; }
    public boolean bookCoverClosed() { return bookCoverClosed; }
    public TapeLocation tapeLocation() { return tape; }
    public BatteryLocation batteryLocation() { return battery; }
    public RecordsLocation recordsLocation() { return records; }
    public SupplementLocation supplementLocation() { return supplement; }
    public boolean has(Item item) { return items.contains(item); }
    public boolean knows(Clue clue) { return clues.contains(clue); }
    public boolean reached(Event event) { return events.contains(event); }
    public Set<Item> items() { return Collections.unmodifiableSet(items); }
    public Set<Clue> clues() { return Collections.unmodifiableSet(clues); }
    public Set<Event> events() { return Collections.unmodifiableSet(events); }
    public Set<String> completedSteps() { return Collections.unmodifiableSet(completed); }
    /** Called only AFTER the screen validates map/spawn and successfully places the player. */
    public void enteredRoom(RoomId room) { this.room = Objects.requireNonNull(room); }
    /** The hallway fire is a shared hallucination: from waking in the hallway until the stairs fire is out. */
    public boolean fireActive() { return reached(Event.FIRE_WOKE) && !reached(Event.FIRE_OUT); }
    /** The rest of the hallway keeps burning after the stairs are cleared, until bà Năm disproves the fire. */
    public boolean hallwayBurning() { return reached(Event.FIRE_WOKE) && !reached(Event.DUC_MET); }
    /** From bà Năm's key to the lock trial, Trang, Đức and bà Năm walk behind Linh up to room 304. */
    public boolean escorting() { return reached(Event.NAM_MET) && !reached(Event.RETREAT_TRIAL_DONE); }
    /** Between bà Năm's directions and opening her cabinet, Linh looks for something to pick the lock with. */
    public boolean pickingBatteryCabinet() { return reached(Event.BATTERY_CABINET_KNOWN) && !has(Item.BATTERY_PACK); }
    /** C-04: Linh leads the others out of the school Nga set on fire; Hùng is held at the last desk. */
    public boolean escaping() { return npcStage == NpcStage.ESCAPE && ending == Ending.NONE; }
    public Phenomenon phenomenon() {
        if (reached(Event.RESOLVED)) return Phenomenon.RESOLVED;
        if (!knows(Clue.ALTERED_REGISTER)) return Phenomenon.NORMAL;
        return book == BookLocation.LOCKED_CABINET && cabinetLocked ? Phenomenon.SUSPENDED : Phenomenon.ACTIVE;
    }
    /** The school gate stands open once bà Năm has opened it (C3-02) and while the register stays locked away;
     *  reopening the register to keep investigating shuts it again. */
    public boolean gateOpen() { return reached(Event.RETREAT_TRIAL_DONE) && phenomenon() == Phenomenon.SUSPENDED; }
}
