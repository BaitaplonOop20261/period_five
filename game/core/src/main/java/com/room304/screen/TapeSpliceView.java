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
    private static final Color DECK = Color.valueOf("344440"), RIM = Color.valueOf("78847a");
    private static final float PIECE_WIDTH = 98, PIECE_HEIGHT = 20;
    private static final float FEEDBACK_SECONDS = 2.4f, FINISH_HOLD_SECONDS = 1.2f;

    private final TapeSplice splice;
    private final StoryContent content;
    private final Stage stage = new Stage(new ExtendViewport(640, 480));
    private final Texture pixel;
    private final Label caption, status, hint, progress, trayEmpty;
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
        label(font, content.text("SPLICE-UI-SIDE"), 52, 440, 250, 22, .74f, BRASS, Align.left);
        label(font, content.text("SPLICE-UI-TITLE"), 52, 401, 360, 42, 1.16f, CREAM, Align.left);
        progress = label(font, "", 395, 405, 193, 34, .86f, BRASS, Align.right);
        label(font, content.text("SPLICE-UI-TRAY"), 52, 367, 200, 28, .8f, CREAM, Align.left);
        trayEmpty = label(font, content.text("SPLICE-UI-EMPTY"), 52, 308, 536, 52, .8f, BRASS, Align.center);
        label(font, content.text("SPLICE-UI-HEAD"), 258, 261, 306, 23, .74f, BRASS, Align.left);
        caption = label(font, "", 258, 195, 307, 64, .88f, CREAM, Align.left);
        caption.setWrap(true);
        label(font, content.text("SPLICE-UI-ORDER"), 52, 148, 300, 28, .8f, CREAM, Align.left);
        for (int i = 0; i < TapeSplice.PIECES; i++)
            label(font, Integer.toString(i + 1), cellX(i), 103, 24, 27, .72f, BRASS, Align.center);
        status = label(font, "", 52, 50, 536, 42, .81f, CREAM, Align.center);
        status.setWrap(true);
        hint = label(font, "", 52, 12, 448, 32, .76f, CREAM, Align.left);
        label(font, "Esc · Tạm dừng", 498, 12, 90, 32, .72f, BRASS, Align.right);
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
        fill(batch, 32, 8, 576, 464, PANEL);
        outline(batch, 32, 8, 576, 464, BRASS_DIM);
        fill(batch, 52, 399, 536, 1, BRASS_DIM);
        fill(batch, 52, 49, 536, 1, PANEL_EDGE);

        for (int i = 0; i < TapeSplice.PIECES; i++) {
            float x = cellX(i);
            boolean selected = splice.selected() == i;
            fill(batch, x, 309, 128, 54, selected ? DECK : DARK);
            outline(batch, x, 309, 128, 54, selected ? BRASS : PANEL_EDGE);
            if (selected) fill(batch, x + 1, 310, 126, 3, BRASS);
            if (i < splice.tray().size()) {
                Piece piece = splice.tray().get(i);
                drawPiece(batch, piece, x + 15, 327, piece == splice.listening());
            }
            boolean next = i == splice.slots().size();
            fill(batch, x, 95, 128, 48, DARK);
            outline(batch, x, 95, 128, 48, next ? BRASS : BRASS_DIM);
            if (next) fill(batch, x + 25, 116, 90, 2, BRASS_DIM);
            if (i < splice.slots().size()) drawPiece(batch, splice.slots().get(i), x + 25, 107, false);
        }

        if (splice.tray().isEmpty()) {
            fill(batch, 52, 309, 536, 54, DARK);
            outline(batch, 52, 309, 536, 54, PANEL_EDGE);
        }

        // The cassette window and subtitle display share the same transport state.
        fill(batch, 52, 181, 536, 114, DECK);
        outline(batch, 52, 181, 536, 114, RIM);
        fill(batch, 66, 198, 166, 79, DARK);
        outline(batch, 66, 198, 166, 79, BRASS_DIM);
        fill(batch, 101, 217, 96, 3, TAPE_SHINE);
        fill(batch, 101, 256, 96, 3, TAPE_SHINE);
        drawReel(batch, 102, 238);
        drawReel(batch, 196, 238);
        fill(batch, 245, 190, 332, 96, DARK);
        fill(batch, 258, 196, 306, 2, PANEL_EDGE);
        if (splice.listening() != null)
            fill(batch, 258, 196, 306 * (1 - splice.listenLeft() / TapeSplice.LISTEN_SECONDS), 2, SUCCESS);
        batch.setColor(Color.WHITE);
    }

    private void drawReel(Batch batch, float x, float y) {
        fill(batch, x - 22, y - 15, 44, 30, TAPE_SHINE);
        fill(batch, x - 16, y - 21, 32, 42, TAPE_SHINE);
        fill(batch, x - 13, y - 13, 26, 26, HEAD);
        float rotation = splice.listening() == null ? 0 : (TapeSplice.LISTEN_SECONDS - splice.listenLeft()) * 180;
        for (int tooth = 0; tooth < 3; tooth++) {
            float angle = rotation + tooth * 120;
            fill(batch, x + MathUtils.cosDeg(angle) * 8 - 2, y + MathUtils.sinDeg(angle) * 8 - 2, 5, 5, HEAD_DARK);
        }
        fill(batch, x - 3, y - 3, 6, 6, DARK);
    }

    /** A curled, scorched strip: shiny brown on the recorded side, dull grey-black wrong side up. */
    private void drawPiece(Batch batch, Piece piece, float x, float y, boolean playing) {
        boolean back = splice.flipped(piece);
        float wobble = playing ? MathUtils.sin(time * 18) : 0;
        fill(batch, x, y + wobble, PIECE_WIDTH, PIECE_HEIGHT, back ? TAPE_BACK : TAPE);
        if (back) {
            for (int i = 0; i < 5; i++) fill(batch, x + 9 + i * 17, y + 6, 6, 8, HEAD_DARK);
        }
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

    private static float cellX(int index) { return 52 + index * 136; }

    private void refresh() {
        if (splice.feedbackSerial() != seenFeedback) {
            seenFeedback = splice.feedbackSerial();
            feedbackTime = time;
        }
        Piece playing = splice.listening();
        if (playing != null) caption.setText(splice.flipped(playing) ? content.text("SPLICE-UI-NOISE") : pieceText.get(playing));
        else if (splice.complete()) caption.setText("");
        else caption.setText(content.text(splice.canSplice() ? "SPLICE-UI-READY" : "SPLICE-UI-LISTEN"));
        trayEmpty.setVisible(splice.tray().isEmpty());
        progress.setText(content.text("SPLICE-UI-PROGRESS").replace("{0}", Integer.toString(splice.slots().size()))
            .replace("{1}", Integer.toString(TapeSplice.PIECES)));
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
