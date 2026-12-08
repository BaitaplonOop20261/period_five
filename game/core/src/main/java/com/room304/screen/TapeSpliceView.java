package com.room304.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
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
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * "Ghép băng cháy" for C4-05 side B, drawn as a night repair bench: burnt pieces on a cutting mat, a cassette deck
 * whose reels and VU meter follow the head, and a splicing track in recording order. Reads the TapeSplice model,
 * never changes story state. Every sound has a caption. Labels and key caps are built once; frames only draw.
 */
final class TapeSpliceView implements Disposable {
    private static final Color VOID = Color.valueOf("0b0908"), PANEL = Color.valueOf("1c1613"), PANEL_HI = Color.valueOf("2a211c");
    private static final Color PANEL_EDGE = Color.valueOf("3d2f25"), INSET = Color.valueOf("110d0b");
    private static final Color CREAM = Color.valueOf("e9dfca"), BRASS = Color.valueOf("c8a673"), BRASS_DIM = Color.valueOf("6b5a40");
    private static final Color BLOOD = Color.valueOf("8e2a20"), LED_RED = Color.valueOf("e0483a"), EMBER = Color.valueOf("e07a2e");
    private static final Color ERROR = Color.valueOf("d77b68"), SUCCESS = Color.valueOf("b7c58f"), SUCCESS_DIM = Color.valueOf("4d5a36");
    private static final Color TAPE = Color.valueOf("5a3a22"), TAPE_SHINE = Color.valueOf("8a5f3a"), TAPE_BACK = Color.valueOf("2c2723");
    private static final Color BURNT = Color.valueOf("15100d"), CHAR = Color.valueOf("2a1a12"), HEAD = Color.valueOf("8d9096");
    private static final Color HEAD_DARK = Color.valueOf("4b4d52"), MAT = Color.valueOf("17221d"), MAT_GRID = Color.valueOf("22332b");
    private static final Color SHELL = Color.valueOf("2b2724"), SHELL_EDGE = Color.valueOf("4a433d"), STICKER = Color.valueOf("c9b994");
    private static final Color STICKER_DIM = Color.valueOf("8f8166"), WINDOW = Color.valueOf("0e0c0b"), KEYCAP = Color.valueOf("2e251f");

    private static final float PIECE_WIDTH = 98, PIECE_HEIGHT = 20;
    private static final float FEEDBACK_SECONDS = 2.4f, FINISH_HOLD_SECONDS = 1.2f;
    private static final float CELL_WIDTH = 128, CELL_GAP = 8, LEFT = 52;
    private static final float TRAY_Y = 302, TRAY_H = 60, DECK_Y = 172, DECK_H = 112, TRACK_Y = 92, TRACK_H = 48;
    private static final int VU_SEGMENTS = 18;

    private final TapeSplice splice;
    private final StoryContent content;
    private final Stage stage = new Stage(new ExtendViewport(640, 480));
    private final Texture pixel;
    private final Label caption, status, progress, trayEmpty;
    private final Label[] slotNumbers = new Label[TapeSplice.PIECES];
    private final Map<Piece, String> pieceText = new EnumMap<>(Piece.class);
    private final KeyRow browseKeys, spliceKeys, pauseKeys;
    private final Color tint = new Color();
    private float time, doneTime = -1, feedbackTime = -1;
    private int seenFeedback;
    private boolean finishRequested, errorRecent;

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

        label(font, content.text("SPLICE-UI-SIDE"), 70, 440, 250, 22, .72f, BRASS, Align.left);
        label(font, content.text("SPLICE-UI-TITLE"), LEFT, 403, 360, 40, 1.22f, CREAM, Align.left);
        progress = label(font, "", 395, 440, 193, 22, .72f, BRASS, Align.right);
        label(font, content.text("SPLICE-UI-TRAY").toUpperCase(), LEFT, 365, 260, 22, .66f, BRASS_DIM, Align.left);
        trayEmpty = label(font, content.text("SPLICE-UI-EMPTY"), LEFT, TRAY_Y, 536, TRAY_H, .8f, BRASS_DIM, Align.center);
        label(font, content.text("SPLICE-UI-HEAD"), 290, 253, 200, 20, .66f, BRASS, Align.left);
        caption = label(font, "", 270, 198, 300, 52, .84f, CREAM, Align.left);
        caption.setWrap(true);
        label(font, content.text("SPLICE-UI-ORDER").toUpperCase(), LEFT, 143, 300, 22, .66f, BRASS_DIM, Align.left);
        for (int i = 0; i < TapeSplice.PIECES; i++)
            slotNumbers[i] = label(font, Integer.toString(i + 1), cellX(i) + 4, TRACK_Y + TRACK_H - 17, 16, 14, .6f, BRASS_DIM, Align.center);
        status = label(font, "", LEFT + 14, 50, 522, 38, .8f, CREAM, Align.center);
        status.setWrap(true);

        float pauseRight = 588;
        pauseKeys = new KeyRow(font, "Esc Tạm dừng", 0, 22, 140, .66f);
        pauseKeys.moveRight(pauseRight);
        float hintWidth = pauseKeys.left() - LEFT - 16;
        browseKeys = new KeyRow(font, content.text("SPLICE-UI-HINT"), LEFT, 22, hintWidth, .66f);
        spliceKeys = new KeyRow(font, content.text("SPLICE-UI-SPLICE"), LEFT, 22, hintWidth, .66f);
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

    // ---------------------------------------------------------------- board

    private void drawBoard(Batch batch) {
        float sx = -stage.getRoot().getX(), sy = -stage.getRoot().getY(), sw = stage.getWidth(), sh = stage.getHeight();
        fill(batch, sx, sy, sw, sh, VOID);
        drawPanel(batch);
        drawHeader(batch);
        drawTray(batch);
        drawDeck(batch);
        drawTrack(batch);
        drawStatus(batch);
        browseKeys.drawCaps(batch);
        spliceKeys.drawCaps(batch);
        pauseKeys.drawCaps(batch);
        drawAtmosphere(batch, sx, sy, sw, sh);
        batch.setColor(Color.WHITE);
    }

    /** Bevelled bench panel with brass rivets; flashes red briefly after a failed splice. */
    private void drawPanel(Batch batch) {
        fill(batch, 36, 4, 576, 464, INSET); // drop shadow
        fill(batch, 32, 8, 576, 464, PANEL);
        fill(batch, 33, 9, 574, 3, INSET);
        fill(batch, 33, 468, 574, 2, PANEL_HI);
        outline(batch, 32, 8, 576, 464, BRASS_DIM);
        outline(batch, 36, 12, 568, 456, PANEL_EDGE);
        rivet(batch, 40, 16);
        rivet(batch, 596, 16);
        rivet(batch, 40, 456);
        rivet(batch, 596, 456);
        if (errorRecent) {
            float fade = 1 - (time - feedbackTime) / FEEDBACK_SECONDS;
            fade(batch, 32, 8, 576, 2, LED_RED, fade);
            fade(batch, 32, 470, 576, 2, LED_RED, fade);
            fade(batch, 32, 8, 2, 464, LED_RED, fade);
            fade(batch, 606, 8, 2, 464, LED_RED, fade);
        }
        fill(batch, LEFT, 397, 536, 1, BRASS_DIM);
        fill(batch, LEFT, 396, 160, 1, BRASS);
        fill(batch, LEFT, 48, 536, 1, PANEL_EDGE);
    }

    private void rivet(Batch batch, float x, float y) {
        fill(batch, x, y, 4, 4, BRASS_DIM);
        fill(batch, x, y + 3, 3, 1, BRASS);
    }

    private void drawHeader(Batch batch) {
        // Recording light: steady red while the head plays, slow pulse otherwise.
        float pulse = splice.listening() != null ? 1 : .35f + .3f * (MathUtils.sin(time * 2.4f) + 1) / 2;
        fill(batch, LEFT, 446, 10, 10, INSET);
        fade(batch, LEFT + 2, 448, 6, 6, splice.complete() ? SUCCESS : LED_RED, pulse);
        fade(batch, LEFT - 1, 445, 12, 12, splice.complete() ? SUCCESS : LED_RED, pulse * .18f);
        // One small reel pip per piece placed.
        for (int i = 0; i < TapeSplice.PIECES; i++) {
            float x = 588 - (TapeSplice.PIECES - i) * 22 + 4;
            boolean placed = i < splice.slots().size();
            Color color = splice.complete() ? SUCCESS : placed ? BRASS : PANEL_EDGE;
            fill(batch, x, 412, 16, 16, INSET);
            outline(batch, x, 412, 16, 16, color);
            if (placed || splice.complete()) {
                fill(batch, x + 4, 416, 8, 8, color);
                fill(batch, x + 7, 419, 2, 2, INSET);
            }
        }
    }

    // ---------------------------------------------------------------- tray

    private void drawTray(Batch batch) {
        // Green cutting mat with a faint grid.
        fill(batch, LEFT, TRAY_Y, 536, TRAY_H, MAT);
        for (float gx = LEFT + 16; gx < LEFT + 536; gx += 16) fill(batch, gx, TRAY_Y, 1, TRAY_H, MAT_GRID);
        for (float gy = TRAY_Y + 12; gy < TRAY_Y + TRAY_H; gy += 12) fill(batch, LEFT, gy, 536, 1, MAT_GRID);
        outline(batch, LEFT, TRAY_Y, 536, TRAY_H, PANEL_EDGE);
        fill(batch, LEFT, TRAY_Y + TRAY_H - 1, 536, 1, INSET);

        for (int i = 0; i < splice.tray().size(); i++) {
            float x = cellX(i);
            Piece piece = splice.tray().get(i);
            boolean selected = splice.selected() == i;
            float lift = selected ? 4 + MathUtils.sin(time * 3) : 0;
            float px = x + 15, py = TRAY_Y + 20;
            fade(batch, px + 3, py - 4, PIECE_WIDTH, PIECE_HEIGHT - 4, Color.BLACK, selected ? .55f : .35f);
            drawPiece(batch, piece, px, py + lift, piece == splice.listening(), true);
            if (selected) brackets(batch, x + 3, TRAY_Y + 4, CELL_WIDTH - 6, TRAY_H - 8, BRASS);
            if (splice.flipped(piece)) flipMark(batch, x + CELL_WIDTH - 20, TRAY_Y + TRAY_H - 15);
        }
        // Cursor caret under the selected piece.
        int selected = splice.selected();
        if (selected >= 0) {
            float cx = cellX(selected) + CELL_WIDTH / 2;
            float bob = MathUtils.sin(time * 5) > 0 ? 1 : 0;
            fill(batch, cx - 4, TRAY_Y - 6 - bob, 9, 2, BRASS);
            fill(batch, cx - 2, TRAY_Y - 8 - bob, 5, 2, BRASS);
            fill(batch, cx, TRAY_Y - 10 - bob, 1, 2, BRASS);
        }
        if (splice.tray().isEmpty()) fade(batch, LEFT, TRAY_Y, 536, TRAY_H, Color.BLACK, .45f);
    }

    /** Corner brackets, like a viewfinder, around the piece under the cursor. */
    private void brackets(Batch batch, float x, float y, float w, float h, Color color) {
        float l = 10;
        fill(batch, x, y, l, 2, color);
        fill(batch, x, y, 2, l, color);
        fill(batch, x + w - l, y, l, 2, color);
        fill(batch, x + w - 2, y, 2, l, color);
        fill(batch, x, y + h - 2, l, 2, color);
        fill(batch, x, y + h - l, 2, l, color);
        fill(batch, x + w - l, y + h - 2, l, 2, color);
        fill(batch, x + w - 2, y + h - l, 2, l, color);
    }

    /** A small red turn-over arrow on pieces lying wrong side up. */
    private void flipMark(Batch batch, float x, float y) {
        fill(batch, x, y, 12, 10, INSET);
        fill(batch, x + 2, y + 6, 7, 1, ERROR);
        fill(batch, x + 8, y + 4, 1, 3, ERROR);
        fill(batch, x + 3, y + 3, 7, 1, ERROR);
        fill(batch, x + 3, y + 3, 1, 3, ERROR);
        fill(batch, x + 1, y + 5, 3, 1, ERROR);
        fill(batch, x + 9, y + 4, 2, 1, ERROR);
    }

    /**
     * A curled, scorched strip: shiny brown on the recorded side, matte grey-black with print-through marks wrong
     * side up. The curl and the burnt bites differ per piece so pieces can be told apart without reading.
     */
    private void drawPiece(Batch batch, Piece piece, float x, float y, boolean playing, boolean embers) {
        boolean back = splice.flipped(piece);
        float wobble = playing ? MathUtils.sin(time * 18) : 0;
        int seed = piece.ordinal() * 7 + 3;
        int segments = 7;
        float segW = PIECE_WIDTH / segments;
        for (int s = 0; s < segments; s++) {
            float curl = Math.round(MathUtils.sin((s + seed) * .9f) * 1.5f);
            float sx = x + s * segW, sy = y + curl + wobble;
            fill(batch, sx, sy, segW + .5f, PIECE_HEIGHT, back ? TAPE_BACK : TAPE);
            if (back) {
                if (s % 2 == 1) fill(batch, sx + 3, sy + 6, 6, 8, HEAD_DARK);
                fill(batch, sx, sy + 2, segW, 1, BURNT);
            } else {
                fill(batch, sx, sy + PIECE_HEIGHT - 5, segW + .5f, 2, TAPE_SHINE);
                fill(batch, sx, sy + 3, segW + .5f, 1, CHAR);
            }
        }
        // Charring creeps in from both burnt ends.
        for (int k = 0; k < 4; k++) {
            float h = 3 + (seed + k * 5) % 7;
            float yk = y + k * 4.5f + wobble;
            fill(batch, x - 2, yk, 6, Math.min(h, PIECE_HEIGHT - k * 4.5f), BURNT);
            fill(batch, x + 4, yk + 1, 4, Math.min(h - 2, PIECE_HEIGHT - k * 4.5f), CHAR);
            fill(batch, x + PIECE_WIDTH - 4, y + PIECE_HEIGHT - k * 4.5f - h + wobble, 6, h, BURNT);
            fill(batch, x + PIECE_WIDTH - 8, y + PIECE_HEIGHT - k * 4.5f - h + 1 + wobble, 4, Math.max(0, h - 2), CHAR);
        }
        fill(batch, x + 20 + piece.ordinal() * 14, y + 3 + wobble, 10, 4, BURNT);
        fill(batch, x + 54 - piece.ordinal() * 6, y + 12 + wobble, 6, 3, CHAR);
        if (embers) {
            // Two embers still glowing faintly at the edges.
            float glowA = .35f + .35f * (MathUtils.sin(time * 4 + seed) + 1) / 2;
            float glowB = .35f + .35f * (MathUtils.sin(time * 3.1f + seed * 2) + 1) / 2;
            fade(batch, x - 1, y + 2 + (seed % 3) * 5 + wobble, 2, 2, EMBER, glowA);
            fade(batch, x + PIECE_WIDTH - 1, y + 14 - (seed % 4) * 3 + wobble, 2, 2, EMBER, glowB);
        }
    }

    // ---------------------------------------------------------------- deck

    private void drawDeck(Batch batch) {
        float heat = splice.listening() == null ? 0 : 1;
        fill(batch, LEFT, DECK_Y, 536, DECK_H, PANEL_HI);
        outline(batch, LEFT, DECK_Y, 536, DECK_H, PANEL_EDGE);
        fill(batch, LEFT + 1, DECK_Y + DECK_H - 2, 534, 1, BRASS_DIM);
        // Speaker grille on the far left edge of the deck.
        for (int r = 0; r < 6; r++) for (int c = 0; c < 2; c++) fill(batch, LEFT + 6 + c * 4, DECK_Y + 22 + r * 12, 2, 2, INSET);
        drawCassette(batch, 70, DECK_Y + 10);
        drawScreen(batch, 262, DECK_Y + 10, 316, 92, heat);
    }

    /** A cassette shell seen from the front: aged label, "B" side mark, window with both reels, head below. */
    private void drawCassette(Batch batch, float x, float y) {
        float w = 180, h = 92;
        fill(batch, x + 2, y - 2, w, h, INSET);
        fill(batch, x, y, w, h, SHELL);
        outline(batch, x, y, w, h, SHELL_EDGE);
        for (float[] screw : new float[][] {{x + 4, y + 4}, {x + w - 8, y + 4}, {x + 4, y + h - 8}, {x + w - 8, y + h - 8}})
            fill(batch, screw[0], screw[1], 4, 4, HEAD_DARK);
        // Label sticker, scorched at one corner.
        fill(batch, x + 12, y + 30, w - 24, h - 40, STICKER);
        fill(batch, x + 12, y + h - 14, w - 24, 4, BLOOD);
        fill(batch, x + 12, y + 30, w - 24, 2, STICKER_DIM);
        fill(batch, x + w - 34, y + h - 26, 22, 16, CHAR);
        fill(batch, x + w - 26, y + h - 30, 14, 6, CHAR);
        fill(batch, x + w - 40, y + h - 20, 6, 8, STICKER_DIM);
        // Big handwritten "B" in pixels.
        float bx = x + 20, by = y + 44;
        fill(batch, bx, by, 3, 20, BLOOD);
        fill(batch, bx, by + 18, 10, 2, BLOOD);
        fill(batch, bx, by + 9, 10, 2, BLOOD);
        fill(batch, bx, by, 11, 2, BLOOD);
        fill(batch, bx + 10, by + 11, 2, 7, BLOOD);
        fill(batch, bx + 11, by + 2, 2, 7, BLOOD);
        // Window with reels.
        float wx = x + 44, wy = y + 36, ww = 92, wh = 30;
        fill(batch, wx, wy, ww, wh, WINDOW);
        outline(batch, wx, wy, ww, wh, SHELL_EDGE);
        float progress = splice.slots().size() / (float) TapeSplice.PIECES;
        drawReel(batch, wx + 20, wy + wh / 2, 9 + 4 * (1 - progress));
        drawReel(batch, wx + ww - 20, wy + wh / 2, 9 + 4 * progress);
        fill(batch, wx + 20, wy + 2, ww - 40, 2, TAPE);
        // Bottom: trapezoid with guide holes and the playback head pressing in.
        fill(batch, x + 30, y, w - 60, 22, SHELL_EDGE);
        fill(batch, x + 34, y + 2, w - 68, 18, SHELL);
        for (int i = 0; i < 4; i++) fill(batch, x + 46 + i * 26, y + 8, 6, 6, INSET);
        fill(batch, x + 34, y + 2, w - 68, 2, TAPE);
        float press = splice.listening() != null ? 3 : 0;
        fill(batch, x + w / 2 - 12, y - 8 + press, 24, 10, HEAD);
        fill(batch, x + w / 2 - 12, y - 8 + press, 24, 2, HEAD_DARK);
        fill(batch, x + w / 2 - 2, y + press, 4, 2, splice.listening() != null ? LED_RED : HEAD_DARK);
    }

    private void drawReel(Batch batch, float x, float y, float radius) {
        // Wound tape as a chunky pixel disc.
        float r = Math.round(radius);
        fill(batch, x - r, y - r + 3, 2 * r, 2 * r - 6, TAPE);
        fill(batch, x - r + 3, y - r, 2 * r - 6, 2 * r, TAPE);
        fill(batch, x - r + 2, y + r - 4, 2 * r - 4, 1, TAPE_SHINE);
        fill(batch, x - 7, y - 7, 14, 14, HEAD);
        float rotation = splice.listening() == null ? 0 : (TapeSplice.LISTEN_SECONDS - splice.listenLeft()) * 220;
        for (int tooth = 0; tooth < 3; tooth++) {
            float angle = rotation + tooth * 120;
            fill(batch, x + MathUtils.cosDeg(angle) * 4.5f - 1.5f, y + MathUtils.sinDeg(angle) * 4.5f - 1.5f, 3, 3, HEAD_DARK);
        }
        fill(batch, x - 2, y - 2, 4, 4, WINDOW);
    }

    /** The subtitle display: header with LED, caption, VU meter and play progress. */
    private void drawScreen(Batch batch, float x, float y, float w, float h, float heat) {
        fill(batch, x, y, w, h, INSET);
        outline(batch, x, y, w, h, splice.listening() != null ? BRASS : PANEL_EDGE);
        fill(batch, x + 1, y + h - 22, w - 2, 1, PANEL_EDGE);
        float led = splice.listening() != null ? (MathUtils.sin(time * 10) > -.4f ? 1 : .4f) : .25f;
        fade(batch, x + 12, y + h - 14, 6, 6, LED_RED, led);

        // VU meter: steady speech when the recorded side plays, erratic red noise when flipped.
        Piece playing = splice.listening();
        boolean noise = playing != null && splice.flipped(playing);
        float baseY = y + 20, segW = 7;
        for (int row = 0; row < 2; row++) {
            float level = 0;
            if (playing != null) {
                float t = time * (noise ? 23 : 9) + row * 1.7f + playing.ordinal();
                level = noise ? .55f + .45f * MathUtils.sin(t * 2.3f) * MathUtils.cos(t * 1.1f)
                    : .35f + .3f * MathUtils.sin(t) + .2f * MathUtils.sin(t * 2.7f);
                level = MathUtils.clamp(level, 0, 1) * heat;
            }
            int lit = Math.round(level * VU_SEGMENTS);
            for (int s = 0; s < VU_SEGMENTS; s++) {
                Color c = s >= VU_SEGMENTS - 3 ? LED_RED : s >= VU_SEGMENTS - 7 ? EMBER : SUCCESS;
                if (noise) c = s % 2 == 0 ? LED_RED : ERROR;
                fade(batch, x + 8 + s * (segW + 2), baseY - row * 6, segW, 3, c, s < lit ? 1 : .14f);
            }
        }
        // Play progress line.
        fill(batch, x + 8, y + 6, w - 16, 2, PANEL_EDGE);
        if (playing != null) {
            float done = 1 - splice.listenLeft() / TapeSplice.LISTEN_SECONDS;
            fill(batch, x + 8, y + 6, (w - 16) * done, 2, noise ? ERROR : SUCCESS);
            fill(batch, x + 8 + (w - 16) * done - 1, y + 4, 2, 6, CREAM);
        }
        // Thin scan noise over the display when the head is reading the wrong side.
        if (noise) for (int i = 0; i < 6; i++) {
            float ny = y + 24 + MathUtils.random(h - 48);
            fade(batch, x + 1, ny, w - 2, 1, CREAM, .08f + MathUtils.random(.1f));
        }
    }

    // ---------------------------------------------------------------- track

    private void drawTrack(Batch batch) {
        boolean done = splice.complete();
        // Guide rails the spliced tape runs along.
        fill(batch, LEFT, TRACK_Y + 10, 536, 2, done ? SUCCESS_DIM : PANEL_EDGE);
        fill(batch, LEFT, TRACK_Y + TRACK_H - 12, 536, 2, done ? SUCCESS_DIM : PANEL_EDGE);
        for (int i = 0; i < TapeSplice.PIECES; i++) {
            float x = cellX(i);
            boolean filled = i < splice.slots().size();
            boolean next = i == splice.slots().size() && !done;
            fill(batch, x, TRACK_Y, CELL_WIDTH, TRACK_H, INSET);
            Color edge = done ? SUCCESS : filled ? BRASS_DIM : next ? BRASS : PANEL_EDGE;
            if (next && MathUtils.sin(time * 4) < 0) edge = BRASS_DIM;
            outline(batch, x, TRACK_Y, CELL_WIDTH, TRACK_H, edge);
            if (next) {
                for (float dx = x + 24; dx < x + 116; dx += 8) fill(batch, dx, TRACK_Y + 22, 4, 2, BRASS_DIM);
            }
            if (filled) drawPiece(batch, splice.slots().get(i), x + 22, TRACK_Y + 14, false, false);
            slotNumbers[i].setColor(done ? SUCCESS : filled || next ? BRASS : BRASS_DIM);
            // Splicing tab joining this slot to the next.
            if (i < TapeSplice.PIECES - 1) {
                float jx = x + CELL_WIDTH;
                boolean joined = i + 1 < splice.slots().size();
                fill(batch, jx, TRACK_Y + 18, CELL_GAP, 12, joined || done ? (done ? SUCCESS_DIM : TAPE) : INSET);
                fill(batch, jx + 2, TRACK_Y + 16, CELL_GAP - 4, 16, done ? SUCCESS : joined ? STICKER_DIM : PANEL_EDGE);
            }
        }
        if (done) {
            float glow = .12f + .1f * (MathUtils.sin(time * 6) + 1) / 2;
            fade(batch, LEFT, TRACK_Y, 536, TRACK_H, SUCCESS, glow);
        }
    }

    private void drawStatus(Batch batch) {
        if (status.getText().isEmpty()) return;
        Color color = status.getColor();
        fill(batch, LEFT, 52, 536, 36, INSET);
        fill(batch, LEFT, 52, 3, 36, color);
        fade(batch, LEFT + 3, 52, 533, 36, color, .07f);
    }

    /** Vignette, scanlines and a rare dim flicker keep the bench feeling like a dark room at night. */
    private void drawAtmosphere(Batch batch, float sx, float sy, float sw, float sh) {
        for (float y = sy; y < sy + sh; y += 3) fade(batch, sx, y, sw, 1, Color.BLACK, .1f);
        for (int i = 0; i < 6; i++) {
            float inset = i * 10, a = .11f;
            fade(batch, sx, sy + inset, sw, 10, Color.BLACK, a * (6 - i) / 6f);
            fade(batch, sx, sy + sh - inset - 10, sw, 10, Color.BLACK, a * (6 - i) / 6f);
            fade(batch, sx + inset, sy, 10, sh, Color.BLACK, a * (6 - i) / 6f);
            fade(batch, sx + sw - inset - 10, sy, 10, sh, Color.BLACK, a * (6 - i) / 6f);
        }
        float flicker = MathUtils.sin(time * 1.3f) * MathUtils.sin(time * 7.9f) * MathUtils.sin(time * 0.37f);
        if (flicker > .82f) fade(batch, sx, sy, sw, sh, Color.BLACK, (flicker - .82f) * 1.6f);
    }

    private static float cellX(int index) { return LEFT + index * (CELL_WIDTH + CELL_GAP); }

    // ---------------------------------------------------------------- state → labels

    private void refresh() {
        if (splice.feedbackSerial() != seenFeedback) {
            seenFeedback = splice.feedbackSerial();
            feedbackTime = time;
        }
        Piece playing = splice.listening();
        if (playing != null) caption.setText(splice.flipped(playing) ? content.text("SPLICE-UI-NOISE") : pieceText.get(playing));
        else if (splice.complete()) caption.setText("");
        else caption.setText(content.text(splice.canSplice() ? "SPLICE-UI-READY" : "SPLICE-UI-LISTEN"));
        caption.setColor(playing != null && splice.flipped(playing) ? ERROR : CREAM);
        trayEmpty.setVisible(splice.tray().isEmpty());
        progress.setText(content.text("SPLICE-UI-PROGRESS").replace("{0}", Integer.toString(splice.slots().size()))
            .replace("{1}", Integer.toString(TapeSplice.PIECES)));
        boolean recent = feedbackTime >= 0 && time - feedbackTime <= FEEDBACK_SECONDS;
        errorRecent = false;
        switch (splice.feedback()) {
            case COMPLETE -> show(content.text("SPLICE-UI-DONE"), SUCCESS);
            case JUMBLED -> {
                errorRecent = recent;
                show(recent ? content.text("SPLICE-UI-JUMBLED") + "\n" + content.text("SPLICE-UI-HINT-TRANG") : "", ERROR);
            }
            case FLIPPED_IN_SLOT -> {
                errorRecent = recent;
                show(recent ? content.text("SPLICE-UI-NOISE") + "\n" + content.text("SPLICE-UI-FLIPPED") : "", ERROR);
            }
            default -> show("", CREAM);
        }
        boolean active = !splice.complete();
        browseKeys.setVisible(active && !splice.canSplice());
        spliceKeys.setVisible(active && splice.canSplice());
    }

    private void show(String text, Color color) {
        if (!status.textEquals(text)) status.setText(text);
        status.setColor(color);
    }

    private void fill(Batch batch, float x, float y, float width, float height, Color color) {
        batch.setColor(color);
        batch.draw(pixel, x, y, width, height);
    }

    private void fade(Batch batch, float x, float y, float width, float height, Color color, float alpha) {
        tint.set(color.r, color.g, color.b, MathUtils.clamp(alpha, 0, 1));
        fill(batch, x, y, width, height, tint);
    }

    private void outline(Batch batch, float x, float y, float width, float height, Color color) {
        fill(batch, x, y, width, 1, color);
        fill(batch, x, y + height - 1, width, 1, color);
        fill(batch, x, y, 1, height, color);
        fill(batch, x + width - 1, y, 1, height, color);
    }

    /**
     * A line of key caps built from hint text such as "A/D chọn · Space nghe": each " · " part starts with its key.
     * Labels are created once; the row shrinks its text to fit the width it is given.
     */
    private final class KeyRow {
        private final List<Label> labels = new ArrayList<>();
        private final List<float[]> caps = new ArrayList<>();
        private boolean visible = true;

        KeyRow(BitmapFont font, String hint, float x, float y, float maxWidth, float scale) {
            String[] parts = hint.split(" · ");
            float fit = scale;
            for (int attempt = 0; attempt < 6 && width(font, parts, fit) > maxWidth; attempt++) fit *= .94f;
            float cursor = x;
            GlyphLayout layout = new GlyphLayout();
            for (String part : parts) {
                int space = part.indexOf(' ');
                String key = space < 0 ? part : part.substring(0, space);
                String desc = space < 0 ? "" : part.substring(space + 1);
                float keyW = measure(font, layout, key, fit) + 10;
                caps.add(new float[] {cursor, y + 2, keyW, 17});
                labels.add(label(font, key, cursor, y + 2, keyW, 17, fit, CREAM, Align.center));
                cursor += keyW + 5;
                if (!desc.isEmpty()) {
                    float descW = measure(font, layout, desc, fit);
                    labels.add(label(font, desc, cursor, y + 2, descW + 2, 17, fit, BRASS, Align.left));
                    cursor += descW + 14;
                }
            }
        }

        private float width(BitmapFont font, String[] parts, float scale) {
            GlyphLayout layout = new GlyphLayout();
            float total = 0;
            for (String part : parts) total += measure(font, layout, part, scale) + 10 + 14;
            return total;
        }

        private float measure(BitmapFont font, GlyphLayout layout, String text, float scale) {
            float sx = font.getScaleX(), sy = font.getScaleY();
            font.getData().setScale(sx * scale, sy * scale);
            layout.setText(font, text);
            font.getData().setScale(sx, sy);
            return layout.width;
        }

        float left() { return caps.isEmpty() ? 0 : caps.getFirst()[0]; }

        void moveRight(float right) {
            float[] last = caps.getLast();
            Label tail = labels.getLast();
            float end = Math.max(last[0] + last[2], tail.getX() + tail.getWidth());
            float shift = right - end;
            for (float[] cap : caps) cap[0] += shift;
            for (Label label : labels) label.moveBy(shift, 0);
        }

        void setVisible(boolean value) {
            visible = value;
            for (Label label : labels) label.setVisible(value);
        }

        void drawCaps(Batch batch) {
            if (!visible) return;
            for (float[] cap : caps) {
                fill(batch, cap[0], cap[1] - 2, cap[2], cap[3] + 2, INSET);
                fill(batch, cap[0], cap[1], cap[2], cap[3], KEYCAP);
                outline(batch, cap[0], cap[1], cap[2], cap[3], BRASS_DIM);
                fill(batch, cap[0] + 1, cap[1] + cap[3] - 2, cap[2] - 2, 1, PANEL_EDGE);
            }
        }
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
