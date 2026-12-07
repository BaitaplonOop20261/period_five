package com.room304.story;

/**
 * The C2-02 drill, following the PASS steps: pull the pin, aim at the base, squeeze, sweep across.
 * Positions are fractions of the close-up (x left to right, y base to tip), independent of the screen.
 * There is no timer and no way to fail: spraying the wrong place only does nothing.
 */
public final class FireExtinguish {
    public enum Step { PULL_PIN, SPRAY, COMPLETE }

    public static final int FLAMES = 3;
    /** Horizontal centre of each flame cluster. */
    private static final float[] CENTERS = { .22f, .5f, .78f };
    /** The nozzle must be within this distance of a cluster's centre to reach it. */
    public static final float REACH = .1f;
    /** Anything above this height hits the flames, not their base, and does not put them out. */
    public static final float BASE_HEIGHT = .3f;
    private static final float AIM_SPEED = .8f;
    /** Seconds of spraying one base to put out a full cluster. */
    private static final float PUT_OUT_SECONDS = 1.2f;

    private Step step = Step.PULL_PIN;
    private final float[] intensity = { 1, 1, 1 };
    // Start high, so the first lesson is to lower the nozzle to the base.
    private float nozzleX = .5f, nozzleY = .75f;
    private boolean spraying, missed;

    public Step step() { return step; }
    public boolean complete() { return step == Step.COMPLETE; }
    public float nozzleX() { return nozzleX; }
    public float nozzleY() { return nozzleY; }
    public float center(int flame) { return CENTERS[flame]; }
    public float intensity(int flame) { return intensity[flame]; }
    /** True while the last spray frame went out of the nozzle. */
    public boolean spraying() { return spraying; }
    /** True when the last spray hit nothing that could go out (too high, or between clusters). */
    public boolean missed() { return missed; }

    public void pullPin() {
        if (step == Step.PULL_PIN) step = Step.SPRAY;
    }

    public void aim(float horizontal, float vertical, float delta) {
        if (step != Step.SPRAY || !valid(horizontal) || !valid(vertical) || !valid(delta) || delta < 0) return;
        nozzleX = Math.clamp(nozzleX + Math.clamp(horizontal, -1f, 1f) * AIM_SPEED * delta, 0f, 1f);
        nozzleY = Math.clamp(nozzleY + Math.clamp(vertical, -1f, 1f) * AIM_SPEED * delta, 0f, 1f);
    }

    /** One frame with the handle squeezed (held) or released. */
    public void spray(boolean squeezed, float delta) {
        spraying = squeezed && step == Step.SPRAY && valid(delta) && delta > 0;
        if (!spraying) { missed = false; return; }
        int target = target();
        missed = target < 0 || nozzleY > BASE_HEIGHT;
        if (missed) return;
        intensity[target] = Math.max(0, intensity[target] - delta / PUT_OUT_SECONDS);
        for (float value : intensity) if (value > 0) return;
        step = Step.COMPLETE;
        spraying = false;
    }

    /** The burning cluster under the nozzle, or -1. */
    public int target() {
        for (int i = 0; i < FLAMES; i++)
            if (intensity[i] > 0 && Math.abs(nozzleX - CENTERS[i]) <= REACH) return i;
        return -1;
    }

    public int burning() {
        int count = 0;
        for (float value : intensity) if (value > 0) count++;
        return count;
    }

    private static boolean valid(float value) { return Float.isFinite(value); }
}
