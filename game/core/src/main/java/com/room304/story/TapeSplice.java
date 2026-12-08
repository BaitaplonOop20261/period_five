package com.room304.story;

import java.util.*;

/**
 * C4-05 side B, "Ghép băng cháy": the burnt section Linh cut out broke into four short pieces. Each piece can be
 * laid on the head to hear a few seconds; a piece lying wrong side up only gives distorted noise and must be
 * turned over. The four pieces go into the slots in the order they were recorded, then get spliced. No time
 * limit: this is a listening scene. Presentation reads the model; the story only reads {@link #complete()}.
 */
public final class TapeSplice {
    /** Recording order: the siren, Hùng calling from the stairs, Nga answering, his footsteps going away. */
    public enum Piece { SIREN, CALL, REPLY, STEPS }
    /** What the last action produced, for the view; the story never reads it. */
    public enum Feedback { NONE, PLACED, FLIPPED_IN_SLOT, JUMBLED, COMPLETE }

    public static final int PIECES = Piece.values().length;
    /** How long a piece plays on the head. */
    public static final float LISTEN_SECONDS = 2.6f;
    /** The pieces lie scrambled in the tray, two of them wrong side up, so every run plays the same. */
    private static final List<Piece> START = List.of(Piece.REPLY, Piece.STEPS, Piece.SIREN, Piece.CALL);
    private static final Set<Piece> START_FLIPPED = EnumSet.of(Piece.CALL, Piece.STEPS);

    private final List<Piece> tray = new ArrayList<>(START);
    private final List<Piece> slots = new ArrayList<>();
    private final EnumSet<Piece> flipped = EnumSet.copyOf(START_FLIPPED);
    private int selected;
    private Piece listening;
    private float listenLeft;
    private Feedback feedback = Feedback.NONE;
    private int feedbackSerial;

    public List<Piece> tray() { return Collections.unmodifiableList(tray); }
    public List<Piece> slots() { return Collections.unmodifiableList(slots); }
    public boolean flipped(Piece piece) { return flipped.contains(piece); }
    /** Index in the tray of the piece under the cursor, or -1 once the tray is empty. */
    public int selected() { return tray.isEmpty() ? -1 : selected; }
    public Piece selectedPiece() { return tray.isEmpty() ? null : tray.get(selected); }
    /** The piece on the head right now, or null. */
    public Piece listening() { return listening; }
    public float listenLeft() { return listenLeft; }
    public boolean complete() { return feedback == Feedback.COMPLETE; }
    public boolean canSplice() { return !complete() && slots.size() == PIECES; }
    public Feedback feedback() { return feedback; }
    /** Increases with every new feedback, so the view can restart a short message. */
    public int feedbackSerial() { return feedbackSerial; }

    public void select(int direction) {
        if (complete() || tray.isEmpty() || direction == 0) return;
        selected = Math.floorMod(selected + (direction < 0 ? -1 : 1), tray.size());
    }

    /** Turns the selected tray piece over. */
    public void flip() {
        Piece piece = selectedPiece();
        if (complete() || piece == null) return;
        if (!flipped.remove(piece)) flipped.add(piece);
        if (listening == piece) listening = null;
    }

    /** Lays the selected tray piece on the head for a few seconds; wrong side up it is only noise. */
    public void listen() {
        Piece piece = selectedPiece();
        if (complete() || piece == null) return;
        listening = piece;
        listenLeft = LISTEN_SECONDS;
    }

    /** Puts the selected tray piece into the next empty slot. */
    public void place() {
        Piece piece = selectedPiece();
        if (complete() || piece == null) return;
        tray.remove(selected);
        slots.add(piece);
        if (listening == piece) listening = null;
        if (selected >= tray.size()) selected = Math.max(0, tray.size() - 1);
        notify(Feedback.PLACED);
    }

    /** Takes the last placed piece back into the tray and selects it. */
    public void takeBack() {
        if (complete() || slots.isEmpty()) return;
        tray.add(slots.removeLast());
        selected = tray.size() - 1;
    }

    /**
     * Splices the four slotted pieces. A piece wrong side up only gives noise (the pieces stay so it can be taken
     * back and turned over); a wrong order plays jumbled and every piece goes back to the tray to be sorted again.
     */
    public void splice() {
        if (!canSplice()) return;
        for (Piece piece : slots) if (flipped.contains(piece)) { notify(Feedback.FLIPPED_IN_SLOT); return; }
        for (int i = 0; i < PIECES; i++) {
            if (slots.get(i).ordinal() != i) {
                tray.addAll(slots);
                slots.clear();
                selected = 0;
                notify(Feedback.JUMBLED);
                return;
            }
        }
        listening = null;
        notify(Feedback.COMPLETE);
    }

    /** Called each played frame; never while paused. */
    public void update(float delta) {
        if (listening == null || !Float.isFinite(delta) || delta <= 0) return;
        listenLeft = Math.max(0, listenLeft - delta);
        if (listenLeft == 0) listening = null;
    }

    private void notify(Feedback value) {
        feedback = value;
        feedbackSerial++;
    }
}
