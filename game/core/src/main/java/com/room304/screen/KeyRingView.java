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
import com.room304.story.KeyRing;
import com.room304.story.StoryContent;
import com.room304.ui.UiFont;

/**
 * "Chùm chìa" at the locked gate in C-04: the gate lock with its keyhole cut, and bà Năm's ring of keys. The hint is
 * visual only: the keyhole shows the teeth the right key must have. Reads the KeyRing model, never story state.
 * The breath bar is drawn above this view by the screen.
 */
final class KeyRingView implements Disposable {
    private static final Color DARK = Color.valueOf("151311"), PANEL = Color.valueOf("211a16"), PANEL_EDGE = Color.valueOf("403126");
    private static final Color CREAM = Color.valueOf("e9dfca"), BRASS = Color.valueOf("c8a673"), BRASS_DIM = Color.valueOf("6b5a40");
    private static final Color ERROR = Color.valueOf("d77b68"), SUCCESS = Color.valueOf("b7c58f");
    private static final Color IRON = Color.valueOf("3b3a3c"), IRON_LIGHT = Color.valueOf("5d5b5e"), HOLE = Color.valueOf("0b0908");
    private static final Color KEY = Color.valueOf("c9a45c"), KEY_DARK = Color.valueOf("8a6c36"), KEY_TRIED = Color.valueOf("6d5a52");
    private static final Color FIRE_GLOW = new Color(.9f, .32f, .08f, .16f);
    private static final float TOOTH = 7, FEEDBACK_SECONDS = 1.1f, FINISH_HOLD_SECONDS = 1.1f;
    private static final float LOCK_X = 390, LOCK_Y = 150, LOCK_WIDTH = 170, LOCK_HEIGHT = 230;

    private final KeyRing ring;
    private final StoryContent content;
    private final Stage stage = new Stage(new ExtendViewport(640, 480));
    private final Texture pixel;
    private final Label status;
    private float time, doneTime = -1, feedbackTime = -1;
    private int seenFeedback;
    private boolean finishRequested;

    KeyRingView(GameAssets assets, BitmapFont font, StoryContent content, KeyRing ring) {
        this.ring = ring;
        this.content = content;
        Pixmap white = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        white.setColor(Color.WHITE);
        white.fill();
        pixel = new Texture(white);
        white.dispose();
        seenFeedback = ring.feedbackSerial();
        Actor board = new Actor() {
            @Override public void draw(Batch batch, float parentAlpha) { drawBoard(batch); }
        };
        board.setName("key-ring-board");
        board.setTouchable(Touchable.disabled);
        stage.addActor(board);
        label(font, content.text("KEY-UI-TITLE"), 64, 424, 170, 30, .95f, CREAM, Align.left);
        status = label(font, "", 72, 60, 496, 30, .9f, CREAM, Align.center);
        label(font, content.text("KEY-UI-HINT"), 40, 5, 450, 28, .72f, CREAM, Align.center);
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
        // The fire behind the gate keeps flickering on the panel.
        float flicker = .6f + .4f * MathUtils.sin(time * 7) * MathUtils.sin(time * 3.1f);
        batch.setColor(FIRE_GLOW.r, FIRE_GLOW.g, FIRE_GLOW.b, FIRE_GLOW.a * flicker);
        batch.draw(pixel, 54, 24, 532, 432);
        drawLock(batch);
        for (int i = 0; i < KeyRing.KEYS; i++) drawKey(batch, i);
        batch.setColor(Color.WHITE);
    }

    /** The gate's padlock: an iron body with the keyhole cut for the gate key's three teeth. */
    private void drawLock(Batch batch) {
        fill(batch, LOCK_X + 30, LOCK_Y + LOCK_HEIGHT - 20, 14, 70, IRON_LIGHT);
        fill(batch, LOCK_X + LOCK_WIDTH - 44, LOCK_Y + LOCK_HEIGHT - 20, 14, 70, IRON_LIGHT);
        fill(batch, LOCK_X + 30, LOCK_Y + LOCK_HEIGHT + 40, LOCK_WIDTH - 60, 14, IRON_LIGHT);
        fill(batch, LOCK_X, LOCK_Y, LOCK_WIDTH, LOCK_HEIGHT - 10, IRON);
        outline(batch, LOCK_X, LOCK_Y, LOCK_WIDTH, LOCK_HEIGHT - 10, IRON_LIGHT);
        float cx = LOCK_X + LOCK_WIDTH / 2, cy = LOCK_Y + LOCK_HEIGHT / 2;
        fill(batch, cx - 9, cy + 10, 18, 18, HOLE);
        fill(batch, cx - 4, cy - 50, 8, 62, HOLE);
        for (int t = 0; t < 3; t++) fill(batch, cx + 4, cy - 44 + t * 18, ring.lockTeeth(t) * TOOTH, 12, HOLE);
        if (ring.open()) fill(batch, LOCK_X + 30, LOCK_Y + LOCK_HEIGHT + 54, 14, 20, IRON_LIGHT);
    }

    /** One key of the ring: the bow, the shaft and its teeth. Tried keys darken; the one in the lock trembles. */
    private void drawKey(Batch batch, int key) {
        boolean inLock = ring.trying() == key || ring.open() && key == KeyRing.GATE_KEY;
        float scale = ring.large(key) ? 1 : .7f;
        float baseX = 96 + (key % 3) * 88, baseY = 270 - (key / 3) * 150;
        if (key == ring.selected() && !inLock) outline(batch, baseX - 10, baseY - 10, 66, 130, BRASS);
        float x = baseX, y = baseY;
        if (inLock) {
            // Shaking hands: the key travels to the lock with a jitter.
            float t = ring.open() ? 1 : ring.tryProgress();
            x = MathUtils.lerp(baseX, LOCK_X + LOCK_WIDTH / 2 - 23, Math.min(1, t * 1.6f)) + MathUtils.sin(time * 40) * 2 * (1 - t);
            y = MathUtils.lerp(baseY, LOCK_Y + 12, Math.min(1, t * 1.6f));
        }
        Color body = ring.tried(key) && key != KeyRing.GATE_KEY ? KEY_TRIED : KEY;
        float bow = 34 * scale, shaft = 70 * scale;
        fill(batch, x, y + shaft, bow, bow, body);
        fill(batch, x + bow / 2 - 5 * scale, y + shaft + bow / 2 - 5 * scale, 10 * scale, 10 * scale, PANEL);
        fill(batch, x + bow / 2 - 4 * scale, y, 8 * scale, shaft, body);
        for (int t = 0; t < 3; t++)
            fill(batch, x + bow / 2 + 4 * scale, y + 6 * scale + t * 18 * scale, ring.teeth(key, t) * TOOTH * scale, 12 * scale, KEY_DARK);
        if (ring.tried(key) && key != KeyRing.GATE_KEY) {
            for (int i = 0; i < 14; i++) {
                fill(batch, x + 4 + i * 2, y + shaft + 4 + i * 2, 3, 3, ERROR);
                fill(batch, x + 4 + i * 2, y + shaft + 30 - i * 2, 3, 3, ERROR);
            }
        }
    }

    private void refresh() {
        if (ring.feedbackSerial() != seenFeedback) {
            seenFeedback = ring.feedbackSerial();
            feedbackTime = time;
        }
        switch (ring.feedback()) {
            case OPEN -> show(content.text("KEY-UI-OPEN"), SUCCESS);
            case WRONG -> show(time - feedbackTime <= FEEDBACK_SECONDS ? content.text("KEY-UI-WRONG") : "", ERROR);
            case NONE -> show("", CREAM);
        }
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
        if (ring.open()) {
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
