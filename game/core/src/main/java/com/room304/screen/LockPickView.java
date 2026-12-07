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
import com.room304.story.LockPick;
import com.room304.story.StoryContent;
import com.room304.ui.UiFont;

/**
 * Close-up of bà Năm's cabinet lock for C4-04; reads the LockPick model, never changes story state itself.
 * TẠM: the lock body, chambers, springs and pins are flat shapes ({@link #drawLockShapes}); the screwdriver and
 * hairpin are placeholder textures. Final art can replace either without touching the model or GameScreen.
 */
final class LockPickView implements Disposable {
    private static final Color DARK = Color.valueOf("1a1412");
    private static final Color CREAM = Color.valueOf("f1e8d5");
    private static final Color BRASS = Color.valueOf("c8a673");
    private static final Color BRASS_DIM = Color.valueOf("6b5a40");
    private static final Color ERROR = Color.valueOf("ec8979");
    private static final Color SUCCESS = Color.valueOf("c2d19e");
    private static final Color PANEL = Color.valueOf("231b17");
    private static final Color WOOD = Color.valueOf("6e4a2c"), WOOD_DARK = Color.valueOf("4a3020"), WOOD_LIGHT = Color.valueOf("8a6038");
    private static final Color CHAMBER = Color.valueOf("120d0b"), SPRING = Color.valueOf("b9b2a6");
    private static final Color DRIVER = Color.valueOf("9a9fa6"), KEY_PIN = Color.valueOf("d9c08a"), KEY_PIN_HOT = Color.valueOf("fff0c0");
    private static final Color BAND = new Color(1, 1, 1, .10f);
    private static final Color HOOK = Color.valueOf("46444c"), HOOK_EDGE = Color.valueOf("1a1412");

    /** Lock close-up in the 640x480 stage. Pin travel runs from BASE_Y upwards over TRAVEL pixels. */
    private static final float LOCK_X = 150, LOCK_Y = 96, LOCK_WIDTH = 340, LOCK_HEIGHT = 330;
    private static final float PIN_SPACING = 52, PIN_WIDTH = 22, FIRST_PIN_X = 320 - 2 * PIN_SPACING;
    private static final float BASE_Y = 170, TRAVEL = 150, KEY_PIN_HEIGHT = 46, DRIVER_HEIGHT = 34;
    private static final float CHAMBER_TOP = LOCK_Y + LOCK_HEIGHT - 22;
    /** Tool art is drawn at twice its pixel size; the hairpin hook (x 89..94) tip sits at (93, 1) from its top-left. */
    private static final float TOOL_SCALE = 2, HOOK_X = 93, HOOK_LEFT = 89, HOOK_WIDTH = 6, HOOK_FROM_TOP = 1;
    private static final float FEEDBACK_SECONDS = 1.2f, FINISH_HOLD_SECONDS = 1f;

    private final LockPick lock;
    private final StoryContent content;
    private final Stage stage = new Stage(new ExtendViewport(640, 480));
    private final Texture pixel, screwdriver, hairpin;
    private final Label status, mistakes, hint;
    private float time, doneTime = -1, feedbackTime = -1;
    private int seenFeedback;
    private boolean finishRequested;

    LockPickView(GameAssets assets, BitmapFont font, StoryContent content, LockPick lock) {
        this.lock = lock;
        this.content = content;
        screwdriver = assets.texture("ui.lockpick.screwdriver");
        hairpin = assets.texture("ui.lockpick.hairpin");
        if (screwdriver == null || hairpin == null)
            throw new IllegalArgumentException("Thiếu asset minigame phá khóa: ui.lockpick.screwdriver / ui.lockpick.hairpin");
        Pixmap white = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        white.setColor(Color.WHITE);
        white.fill();
        pixel = new Texture(white);
        white.dispose();
        seenFeedback = lock.feedbackSerial();

        Actor board = new Actor() {
            @Override public void draw(Batch batch, float parentAlpha) { drawBoard(batch); }
        };
        board.setName("lock-pick-board");
        board.setTouchable(Touchable.disabled);
        stage.addActor(board);
        label(font, content.text("LOCK-UI-TITLE"), LOCK_X, LOCK_Y + LOCK_HEIGHT + 8, 200, 30, .95f, CREAM, Align.left);
        mistakes = label(font, "", LOCK_X + LOCK_WIDTH - 160, LOCK_Y + LOCK_HEIGHT + 8, 160, 30, .8f, BRASS, Align.right);
        status = label(font, "", 40, LOCK_Y - 44, 560, 30, .9f, CREAM, Align.center);
        hint = label(font, content.text("LOCK-UI-HINT"), 20, 8, 490, 30, .8f, CREAM, Align.center);
        label(font, "Esc · Tạm dừng", 510, 8, 110, 30, .75f, BRASS, Align.right);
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
        // Frame in the dialogue box style: dark panel, brass rule.
        float frameTop = LOCK_Y + LOCK_HEIGHT + 40;
        fill(batch, LOCK_X - 110, LOCK_Y - 52, LOCK_WIDTH + 140, frameTop - LOCK_Y + 56, PANEL);
        outline(batch, LOCK_X - 110, LOCK_Y - 52, LOCK_WIDTH + 140, frameTop - LOCK_Y + 56, BRASS);
        fill(batch, LOCK_X - 106, LOCK_Y + LOCK_HEIGHT + 4, LOCK_WIDTH + 132, 1, BRASS_DIM);
        drawLockShapes(batch);
        drawTools(batch);
        batch.setColor(Color.WHITE);
    }

    /** TẠM: wooden lock body, five chambers with springs, driver pins and key pins; swap for textures later. */
    private void drawLockShapes(Batch batch) {
        fill(batch, LOCK_X, LOCK_Y, LOCK_WIDTH, LOCK_HEIGHT, WOOD);
        for (int stripe = 0; stripe < 7; stripe++)
            fill(batch, LOCK_X + 10 + stripe * 47, LOCK_Y + 6, 3, LOCK_HEIGHT - 12, WOOD_DARK);
        fill(batch, LOCK_X, LOCK_Y + LOCK_HEIGHT - 6, LOCK_WIDTH, 6, WOOD_LIGHT);
        // Keyway: the dark slot the hairpin and screwdriver go into.
        fill(batch, LOCK_X + 14, BASE_Y - 34, LOCK_WIDTH - 28, 30, CHAMBER);
        for (int pin = 0; pin < LockPick.PINS; pin++) {
            float x = pinX(pin), height = lock.height(pin) * TRAVEL;
            boolean selected = pin == lock.selected() && lock.picking();
            boolean set = lock.isSet(pin), hot = selected && lock.inBand();
            float shake = hot ? MathUtils.sin(time * 70) * 1.2f : 0;
            fill(batch, x - PIN_WIDTH / 2 - 4, BASE_Y - 4, PIN_WIDTH + 8, CHAMBER_TOP - BASE_Y + 4, CHAMBER);
            // A faint band beside the chamber marks roughly where this pin sets.
            fill(batch, x + PIN_WIDTH / 2 + 5, BASE_Y + lock.low(pin) * TRAVEL + KEY_PIN_HEIGHT - 4,
                3, (lock.high(pin) - lock.low(pin)) * TRAVEL + 8, BAND);
            float keyTop = BASE_Y + height + KEY_PIN_HEIGHT, driverTop = keyTop + DRIVER_HEIGHT;
            // Spring from the driver to the chamber top, its coils closer together as the pins rise.
            int coils = 7;
            float springHeight = CHAMBER_TOP - driverTop, gap = springHeight / coils;
            for (int coil = 0; coil < coils; coil++)
                fill(batch, x - PIN_WIDTH / 2 + 2, driverTop + coil * gap + gap / 2, PIN_WIDTH - 4, 2, SPRING);
            fill(batch, x - 1, driverTop, 2, springHeight, SPRING);
            fill(batch, x - PIN_WIDTH / 2 + shake, keyTop, PIN_WIDTH, DRIVER_HEIGHT, DRIVER);
            fill(batch, x - PIN_WIDTH / 2 + shake, keyTop - 2, PIN_WIDTH, 2, CHAMBER);
            Color keyColor = set ? SUCCESS : hot ? KEY_PIN_HOT : KEY_PIN;
            fill(batch, x - PIN_WIDTH / 2 + shake, BASE_Y + height, PIN_WIDTH, KEY_PIN_HEIGHT - 2, keyColor);
            if (selected) outline(batch, x - PIN_WIDTH / 2 - 3, BASE_Y - 3, PIN_WIDTH + 6, CHAMBER_TOP - BASE_Y + 3, BRASS);
        }
    }

    private void drawTools(Batch batch) {
        batch.setColor(Color.WHITE);
        // Screwdriver as the tension wrench: blade in the bottom of the keyway, handle out to the left.
        float driverWidth = screwdriver.getWidth() * TOOL_SCALE, driverHeight = screwdriver.getHeight() * TOOL_SCALE;
        batch.draw(screwdriver, LOCK_X + 40 - driverWidth, BASE_Y - 36, driverWidth, driverHeight);
        if (lock.state() == LockPick.State.BROKEN) return;
        // Hairpin: its leg stays in the keyway under the selected pin, the bent hook reaches up and lifts the pin.
        int pin = lock.selected();
        float pinWidth = hairpin.getWidth() * TOOL_SCALE, pinHeight = hairpin.getHeight() * TOOL_SCALE;
        float left = pinX(pin) - HOOK_X * TOOL_SCALE, lift = lock.height(pin) * TRAVEL;
        float hookX = left + HOOK_LEFT * TOOL_SCALE, hookWidth = HOOK_WIDTH * TOOL_SCALE;
        if (lift > 0) {
            fill(batch, hookX, BASE_Y - 4, hookWidth, lift + 4, HOOK_EDGE);
            fill(batch, hookX + 2, BASE_Y - 4, hookWidth - 4, lift + 2, HOOK);
        }
        batch.setColor(Color.WHITE);
        batch.draw(hairpin, left, BASE_Y - pinHeight + HOOK_FROM_TOP * TOOL_SCALE, pinWidth, pinHeight);
        if (lift > 0) fill(batch, hookX, BASE_Y + lift - 2, hookWidth, 2, HOOK_EDGE);
    }

    private static float pinX(int pin) { return FIRST_PIN_X + pin * PIN_SPACING; }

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

    private void refresh() {
        if (lock.feedbackSerial() != seenFeedback) {
            seenFeedback = lock.feedbackSerial();
            feedbackTime = time;
        }
        mistakes.setText(content.text("LOCK-UI-MISTAKES").replace("{0}", Integer.toString(lock.mistakes()))
            .replace("{1}", Integer.toString(LockPick.MAX_MISTAKES)));
        mistakes.setColor(lock.mistakes() >= LockPick.MAX_MISTAKES - 1 ? ERROR : BRASS);
        hint.setVisible(lock.picking());
        switch (lock.state()) {
            case OPEN -> show(content.text("LOCK-UI-OPEN"), SUCCESS);
            case BROKEN -> show(content.text("LOCK-UI-BROKEN"), ERROR);
            case PICKING -> {
                if (feedbackTime < 0 || time - feedbackTime > FEEDBACK_SECONDS) show("", CREAM);
                else switch (lock.feedback()) {
                    case SET -> show(content.text("LOCK-UI-SET"), SUCCESS);
                    case OVERSET -> show(content.text("LOCK-UI-OVERSET"), ERROR);
                    case DROPPED -> show(content.text("LOCK-UI-DROP"), CREAM);
                    case NONE -> show("", CREAM);
                }
            }
        }
    }

    private void show(String text, Color color) {
        if (!status.textEquals(text)) status.setText(text);
        status.setColor(color);
    }

    Stage stage() { return stage; }

    void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        stage.getViewport().update(width, height, true);
        stage.getRoot().setPosition((stage.getWidth() - 640) / 2, (stage.getHeight() - 480) / 2);
    }

    void draw(float delta) {
        time += delta;
        if (!lock.picking()) {
            if (doneTime < 0) doneTime = time;
            // Hold the open (or broken) lock a moment before the scene continues.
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
