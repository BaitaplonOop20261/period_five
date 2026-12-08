package com.room304.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.room304.assets.GameAssets;
import com.room304.story.StoryContent;
import com.room304.story.TapeSplice;
import com.room304.story.TapeSplice.Piece;
import com.room304.ui.UiFont;
import java.util.EnumMap;
import java.util.Map;

/**
 * "Ghép băng cháy" for C4-05 side B: four burnt tape pieces in a tray, the playback head with its caption, and four
 * slots in recording order. Reads the TapeSplice model, never changes story state. Every sound has a caption.
 */
final class TapeSpliceView implements Disposable {
    private static final Color DARK = Color.valueOf("151311"), PANEL = Color.valueOf("211a16"), PANEL_EDGE = Color.valueOf("403126");
    private static final Color CREAM = Color.valueOf("e9dfca"), BRASS = Color.valueOf("c8a673"), BRASS_DIM = Color.valueOf("6b5a40");
    private static final Color ERROR = Color.valueOf("d77b68"), SUCCESS = Color.valueOf("b7c58f");
    private static final Color TAPE = Color.valueOf("5a3a22"), TAPE_SHINE = Color.valueOf("8a5f3a"), TAPE_BACK = Color.valueOf("2c2723");
    private static final Color BURNT = Color.valueOf("15100d"), HEAD = Color.valueOf("8d9096"), HEAD_DARK = Color.valueOf("4b4d52");
    private static final float PIECE_WIDTH = 104, PIECE_HEIGHT = 18, TRAY_Y = 300, SLOT_Y = 112, HEAD_Y = 214;
    private static final float FEEDBACK_SECONDS = 2.4f, FINISH_HOLD_SECONDS = 1.2f;

    private final TapeSplice splice;
    private final StoryContent content;
    private final Stage stage = new Stage(new ExtendViewport(640, 480));
    private final Texture pixel;
    private final Label caption, status, hint;
    private final Map<Piece, String> pieceText = new EnumMap<>(Piece.class);
    private float time, doneTime = -1, feedbackTime = -1;
    private int seenFeedback;
    private boolean finishRequested;

    TapeSpliceView(GameAssets assets, BitmapFont font, StoryContent content, TapeSplice splice) {
        this.splice = splice;
        this.content = content;
        for (Piece piece : Piece.values()) pieceText.put(piece, content.text("SPLICE-UI-PIECE-" + piece.name()));
        Pixmap white = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        white.setColor(Color.WHITE);
        white.fill();
        pixel = new Texture(white);
        white.dispose();
        seenFeedback = splice.feedbackSerial();
        Actor board = new Actor() {
            @Override public void draw(Batch batch, float parentAlpha) { drawBoard(batch); }
        };
        board.setName("tape-splice-board");
        board.setTouchable(Touchable.disabled);
        stage.addActor(board);
        label(font, content.text("SPLICE-UI-TITLE"), 64, 424, 200, 30, .95f, CREAM, Align.left);
        caption = label(font, "", 80, HEAD_Y - 52, 480, 44, .82f, CREAM, Align.center);
        caption.setWrap(true);
        status = label(font, "", 72, 54, 496, 40, .8f, CREAM, Align.center);
        status.setWrap(true);
        hint = label(font, "", 40, 5, 450, 28, .7f, CREAM, Align.center);
        label(font, "Esc · Tạm dừng", 490, 5, 100, 28, .72f, BRASS, Align.right);
    }

    private Label label(BitmapFont font, String text, float x, float y, float width, float height, float scale, Color color, int align) {
        Label label = new Label(text, new Label.LabelStyle(font, color));
        UiFont.scale(label, scale);
        label.setAlignment(align);
        label.setBounds(x, y, width, height);
        label.setTouchable(Touchable.disabled);
        stage.addActor(label);
        return label;
    }

    private void drawBoard(Batch batch) {
        fill(batch, -stage.getRoot().getX(), -stage.getRoot().getY(), stage.getWidth(), stage.getHeight(), DARK);
        fill(batch, 50, 20, 540, 440, PANEL_EDGE);
        fill(batch, 54, 24, 532, 432, PANEL);
        outline(batch, 50, 20, 540, 440, BRASS_DIM);
        fill(batch, 68, 418, 504, 1, BRASS);
        // Tray: the loose pieces, the selected one raised and framed.
        for (int i = 0; i < splice.tray().size(); i++) {
            Piece piece = splice.tray().get(i);
            float x = trayX(i), y = TRAY_Y + (i == splice.selected() ? 10 : 0);
            if (i == splice.selected()) outline(batch, x - 6, y - 6, PIECE_WIDTH + 12, PIECE_HEIGHT + 12, BRASS);
            drawPiece(batch, piece, x, y, piece == splice.listening());
        }
        // Playback head between tray and slots; the playing piece is drawn across it.
        fill(batch, 270, HEAD_Y, 100, 30, HEAD_DARK);
        fill(batch, 276, HEAD_Y + 6, 88, 18, HEAD);
        fill(batch, 316, HEAD_Y + 30, 8, 8, HEAD_DARK);
        if (splice.listening() != null) drawPiece(batch, splice.listening(), 268, HEAD_Y + 38, true);
        // Slots, numbered in recording order.
        for (int i = 0; i < TapeSplice.PIECES; i++) {
            float x = slotX(i);
            outline(batch, x - 4, SLOT_Y - 6, PIECE_WIDTH + 8, PIECE_HEIGHT + 12, BRASS_DIM);
            fill(batch, x + PIECE_WIDTH / 2 - 1, SLOT_Y - 16, 2, 6, BRASS_DIM);
            if (i < splice.slots().size()) drawPiece(batch, splice.slots().get(i), x, SLOT_Y, false);
        }
        batch.setColor(Color.WHITE);
    }

    /** A curled, scorched strip: shiny brown on the recorded side, dull grey-black wrong side up. */
    private void drawPiece(Batch batch, Piece piece, float x, float y, boolean playing) {
        boolean back = splice.flipped(piece);
        float wobble = playing ? MathUtils.sin(time * 18) : 0;
        fill(batch, x, y + wobble, PIECE_WIDTH, PIECE_HEIGHT, back ? TAPE_BACK : TAPE);
        if (!back) fill(batch, x + 4, y + PIECE_HEIGHT - 5 + wobble, PIECE_WIDTH - 8, 2, TAPE_SHINE);
        // Burnt, uneven ends differ per piece so they can be told apart.
        int seed = piece.ordinal() * 7 + 3;
        for (int k = 0; k < 4; k++) {
            float h = 3 + (seed + k * 5) % 7;
            fill(batch, x - 2, y + k * 4.5f, 6, Math.min(h, PIECE_HEIGHT - k * 4.5f), BURNT);
            fill(batch, x + PIECE_WIDTH - 4, y + PIECE_HEIGHT - k * 4.5f - h, 6, h, BURNT);
        }
        fill(batch, x + 20 + piece.ordinal() * 14, y + 3, 10, 4, BURNT);
    }

    private static float trayX(int index) { return 92 + index * 120; }
    private static float slotX(int index) { return 92 + index * 120; }

    private void refresh() {
        if (splice.feedbackSerial() != seenFeedback) {
            seenFeedback = splice.feedbackSerial();
            feedbackTime = time;
        }
        Piece playing = splice.listening();
        if (playing != null) caption.setText(splice.flipped(playing) ? content.text("SPLICE-UI-NOISE") : pieceText.get(playing));
        else caption.setText("");
        boolean recent = feedbackTime >= 0 && time - feedbackTime <= FEEDBACK_SECONDS;
        switch (splice.feedback()) {
            case COMPLETE -> show(content.text("SPLICE-UI-DONE"), SUCCESS);
            case JUMBLED -> show(recent ? content.text("SPLICE-UI-JUMBLED") + "\n" + content.text("SPLICE-UI-HINT-TRANG") : "", ERROR);
            case FLIPPED_IN_SLOT -> show(recent ? content.text("SPLICE-UI-NOISE") + "\n" + content.text("SPLICE-UI-FLIPPED") : "", ERROR);
            default -> show("", CREAM);
        }
        String keys = splice.canSplice() ? content.text("SPLICE-UI-SPLICE") : content.text("SPLICE-UI-HINT");
        if (!hint.textEquals(keys)) hint.setText(keys);
        hint.setVisible(!splice.complete());
    }

    private void show(String text, Color color) {
        if (!status.textEquals(text)) status.setText(text);
        status.setColor(color);
    }

    private void fill(Batch batch, float x, float y, float width, float height, Color color) {
        batch.setColor(color);
        batch.draw(pixel, x, y, width, height);
    }

    private void outline(Batch batch, float x, float y, float width, float height, Color color) {
        fill(batch, x, y, width, 1, color);
        fill(batch, x, y + height - 1, width, 1, color);
        fill(batch, x, y, 1, height, color);
        fill(batch, x + width - 1, y, 1, height, color);
    }

    Stage stage() { return stage; }

    void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        stage.getViewport().update(width, height, true);
        stage.getRoot().setPosition((stage.getWidth() - 640) / 2, (stage.getHeight() - 480) / 2);
    }

    void draw(float delta) {
        time += delta;
        if (splice.complete()) {
            if (doneTime < 0) doneTime = time;
            else if (time - doneTime >= FINISH_HOLD_SECONDS) finishRequested = true;
        }
        refresh();
        stage.getViewport().apply();
        stage.act(delta);
        stage.draw();
    }

    boolean consumeFinish() {
        boolean requested = finishRequested;
        finishRequested = false;
        return requested;
    }

    @Override public void dispose() {
        stage.dispose();
        pixel.dispose();
    }
}
