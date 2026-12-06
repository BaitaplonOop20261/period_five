package com.room304.story;

/** The positions are fractions along the uncut tape, independent of the screen size. */
public final class TapeRepair {
    public enum Step { CUT, REMOVE, ALIGN, COMPLETE }
    public enum End { LEFT, RIGHT }

    public static final float CENTER = .5f;
    private static final float SNAP_GAP = .018f;
    private Step step = Step.CUT;
    private float leftCut = -1, rightCut = -1;
    private float leftEdge, rightEdge;
    private boolean leftError, rightError;

    public Step step() { return step; }
    public float cut(End end) { return end == End.LEFT ? leftCut : rightCut; }
    public float edge(End end) { return end == End.LEFT ? leftEdge : rightEdge; }
    public boolean cutError(End end) { return end == End.LEFT ? leftError : rightError; }
    public boolean canCut() { return step == Step.CUT && leftCut >= 0 && rightCut >= 0; }
    public boolean canSplice() { return step == Step.ALIGN && leftEdge == rightEdge; }

    public void placeCut(float position) {
        if (step != Step.CUT || !Float.isFinite(position) || position < 0 || position > 1) return;
        if (position < CENTER) {
            leftCut = position;
            leftError = false;
        } else {
            rightCut = position;
            rightError = false;
        }
    }

    public void cut() {
        if (!canCut()) return;
        // Leave just enough flat tape on each side of the damaged section.
        leftError = leftCut < .18f || leftCut > .235f;
        rightError = rightCut < .755f || rightCut > .82f;
        if (leftError || rightError) return;
        leftEdge = leftCut;
        rightEdge = rightCut;
        step = Step.REMOVE;
    }

    public void removeDamagedTape() {
        if (step == Step.REMOVE) step = Step.ALIGN;
    }

    public void moveEnd(End end, float position) {
        if (step != Step.ALIGN || !Float.isFinite(position)) return;
        if (end == End.LEFT) leftEdge = Math.clamp(position, leftCut, CENTER);
        else rightEdge = Math.clamp(position, CENTER, rightCut);
        if (rightEdge - leftEdge <= SNAP_GAP) leftEdge = rightEdge = CENTER;
    }

    public void splice() {
        if (canSplice()) step = Step.COMPLETE;
    }
}
