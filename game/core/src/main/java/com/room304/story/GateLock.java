package com.room304.story;

/** Each gate catch engages when both handles rest at its marked angles. */
public final class GateLock {
    private static final float[][] MARKS = {{-.55f, .45f}, {.65f, -.65f}, {-.25f, .75f}};
    private static final float SPEED = 1.45f, TOLERANCE = .11f, SETTLE_SECONDS = .22f;
    private int cleared;
    private float upper, lower, settled;

    public int cleared() { return cleared; }
    public int catches() { return MARKS.length; }
    public boolean open() { return cleared == catches(); }
    public float upper() { return upper; }
    public float lower() { return lower; }
    public float upperMark() { return MARKS[Math.min(cleared, catches() - 1)][0]; }
    public float lowerMark() { return MARKS[Math.min(cleared, catches() - 1)][1]; }
    public boolean upperAligned() { return Math.abs(upper - upperMark()) <= TOLERANCE; }
    public boolean lowerAligned() { return Math.abs(lower - lowerMark()) <= TOLERANCE; }

    /** Returns true only on the frame a new lamp lights, including the final lamp. */
    public boolean move(float horizontal, float vertical, float delta) {
        if (open() || !Float.isFinite(delta) || delta <= 0) return false;
        upper = Math.clamp(upper + horizontal * SPEED * delta, -1f, 1f);
        lower = Math.clamp(lower + vertical * SPEED * delta, -1f, 1f);
        if (!upperAligned() || !lowerAligned() || horizontal != 0 || vertical != 0) {
            settled = 0;
            return false;
        }
        settled += delta;
        if (settled < SETTLE_SECONDS) return false;
        settled = 0;
        cleared++;
        return true;
    }
}
