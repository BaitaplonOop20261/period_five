package com.room304.story;

import java.util.*;

/**
 * C-04 at the locked school gate, "Chùm chìa": bà Năm's hands shake and she cannot remember which key it is, so
 * Linh tries them one by one while the smoke keeps taking breath. The hint is the shape: the gate lock is a big
 * keyhole cut for three teeth, and only one key on the ring has that cut. Each try takes a moment of fumbling.
 * StorySession owns the breath; the story only reads {@link #open()}.
 */
public final class KeyRing {
    /** Tooth heights (1..3) of each key's three teeth; index {@link #GATE_KEY} matches the gate lock. */
    private static final int[][] TEETH = {
        {1, 3, 2}, {2, 2, 2}, {3, 1, 3}, {1, 2, 1}, {3, 2, 1}, {2, 3, 3}
    };
    /** Big keys fit the gate; small ones (cabinets, drawers) never go in. */
    private static final boolean[] LARGE = {true, false, true, false, true, true};
    public static final int KEYS = TEETH.length;
    public static final int GATE_KEY = 4;
    /** Seconds Linh fumbles with a key in the lock before it turns or sticks. */
    public static final float TRY_SECONDS = .9f;

    public enum Feedback { NONE, WRONG, OPEN }

    private final boolean[] tried = new boolean[KEYS];
    private int selected;
    private int trying = -1;
    private float tryLeft;
    private Feedback feedback = Feedback.NONE;
    private int feedbackSerial;

    public int selected() { return selected; }
    public int teeth(int key, int tooth) { return TEETH[key][tooth]; }
    public int lockTeeth(int tooth) { return TEETH[GATE_KEY][tooth]; }
    public boolean large(int key) { return LARGE[key]; }
    public boolean tried(int key) { return tried[key]; }
    /** The key in the lock right now, or -1. */
    public int trying() { return trying; }
    public float tryProgress() { return trying < 0 ? 0 : 1 - tryLeft / TRY_SECONDS; }
    public boolean open() { return feedback == Feedback.OPEN; }
    public Feedback feedback() { return feedback; }
    public int feedbackSerial() { return feedbackSerial; }
    public int triedCount() {
        int count = 0;
        for (boolean value : tried) if (value) count++;
        return count;
    }

    /** Moves along the ring; ignored while a key is in the lock. */
    public void select(int direction) {
        if (open() || trying >= 0 || direction == 0) return;
        selected = Math.floorMod(selected + (direction < 0 ? -1 : 1), KEYS);
    }

    /** Puts the selected key into the lock. Holding the key down never starts a second try mid-way. */
    public void tryKey() {
        if (open() || trying >= 0) return;
        trying = selected;
        tryLeft = TRY_SECONDS;
    }

    /** Called each played frame; never while paused. */
    public void update(float delta) {
        if (trying < 0 || !Float.isFinite(delta) || delta <= 0) return;
        tryLeft = Math.max(0, tryLeft - delta);
        if (tryLeft > 0) return;
        int key = trying;
        trying = -1;
        tried[key] = true;
        notify(key == GATE_KEY ? Feedback.OPEN : Feedback.WRONG);
    }

    private void notify(Feedback value) {
        feedback = value;
        feedbackSerial++;
    }
}
