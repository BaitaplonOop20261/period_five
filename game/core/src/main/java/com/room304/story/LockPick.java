package com.room304.story;

/**
 * C4-04: Linh picks the lock of bà Năm's filing cabinet with a hairpin, a small screwdriver holding the tension.
 * Each pin must be lifted and released inside its set band; lifting past the band oversets it, the pin drops
 * and the hairpin bends a little more. The fourth overset breaks the hairpin. Heights are fractions (0..1)
 * of the pin's travel, independent of the screen size.
 */
public final class LockPick {
    public enum State { PICKING, OPEN, BROKEN }
    /** What the last release or overset did; the view shows it, the story never reads it. */
    public enum Feedback { NONE, SET, OVERSET, DROPPED }

    public static final int PINS = 5;
    public static final int MAX_MISTAKES = 4;
    /** Pin travel per second while the lift key is held: the full travel takes a little over two seconds. */
    public static final float LIFT_SPEED = .45f;
    /** Set bands per pin, fixed so every run (and the regression checks) plays the same lock. */
    private static final float[] LOW = {.44f, .62f, .30f, .70f, .50f};
    private static final float[] HIGH = {.58f, .75f, .44f, .83f, .63f};

    private final float[] height = new float[PINS];
    private final boolean[] set = new boolean[PINS];
    private int selected;
    private int mistakes;
    private boolean waitRelease;
    private State state = State.PICKING;
    private Feedback feedback = Feedback.NONE;
    private int feedbackSerial;

    public State state() { return state; }
    public boolean picking() { return state == State.PICKING; }
    public int selected() { return selected; }
    public int mistakes() { return mistakes; }
    public float height(int pin) { return height[pin]; }
    public boolean isSet(int pin) { return set[pin]; }
    public float low(int pin) { return LOW[pin]; }
    public float high(int pin) { return HIGH[pin]; }
    /** True while the selected pin sits in its set band: releasing now sets it. */
    public boolean inBand() { return picking() && !set[selected] && inBand(selected); }
    public int setCount() {
        int count = 0;
        for (boolean pinSet : set) if (pinSet) count++;
        return count;
    }
    public Feedback feedback() { return feedback; }
    /** Increases with every new feedback, so the view can restart a short flash without polling twice. */
    public int feedbackSerial() { return feedbackSerial; }

    /** Moves the hairpin to the next unset pin left (-1) or right (+1); ignored while a pin is lifted. */
    public void select(int direction) {
        if (!picking() || direction == 0 || height[selected] > 0) return;
        int step = direction < 0 ? -1 : 1;
        for (int cursor = selected + step; cursor >= 0 && cursor < PINS; cursor += step)
            if (!set[cursor]) { selected = cursor; return; }
    }

    /**
     * Called every played frame with the lift key state. Holding lifts the selected pin; releasing inside the band
     * sets it, releasing below drops it without penalty. After an overset the key must be released before lifting
     * again, so holding the key never runs through the remaining hairpin.
     */
    public void lift(boolean held, float delta) {
        if (!picking() || !Float.isFinite(delta) || delta < 0) return;
        if (!held) {
            waitRelease = false;
            if (height[selected] > 0) release();
            return;
        }
        if (waitRelease || set[selected]) return;
        height[selected] = Math.min(1, height[selected] + LIFT_SPEED * delta);
        if (height[selected] > HIGH[selected]) overset();
    }

    private void release() {
        if (inBand(selected)) {
            set[selected] = true;
            height[selected] = HIGH[selected];
            notify(Feedback.SET);
            if (setCount() == PINS) state = State.OPEN;
            else selectNearestUnset();
        } else {
            height[selected] = 0;
            notify(Feedback.DROPPED);
        }
    }

    private void overset() {
        height[selected] = 0;
        waitRelease = true;
        mistakes++;
        notify(Feedback.OVERSET);
        if (mistakes >= MAX_MISTAKES) state = State.BROKEN;
    }

    private void selectNearestUnset() {
        for (int distance = 1; distance < PINS; distance++) {
            if (selected + distance < PINS && !set[selected + distance]) { selected += distance; return; }
            if (selected - distance >= 0 && !set[selected - distance]) { selected -= distance; return; }
        }
    }

    private boolean inBand(int pin) { return height[pin] >= LOW[pin] && height[pin] <= HIGH[pin]; }

    private void notify(Feedback value) {
        feedback = value;
        feedbackSerial++;
    }
}
