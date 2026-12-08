package com.room304.screen;

import com.badlogic.gdx.graphics.Color;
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

/**
 * Close-up of bà Năm's cabinet lock for C4-04: a brass cylinder cut away in the dark cabinet door, the shear line
 * across the pin stacks, a target band beside each pin, and the screwdriver and hairpin assets working the keyway.
 * Reads the LockPick model, never changes story state itself.
 */
final class LockPickView implements Disposable {
    private static final Color CREAM = MiniGameBench.CREAM, BRASS = MiniGameBench.BRASS, BRASS_DIM = MiniGameBench.BRASS_DIM;
    private static final Color INSET = MiniGameBench.INSET, PANEL_EDGE = MiniGameBench.PANEL_EDGE;
    private static final Color ERROR = MiniGameBench.ERROR, SUCCESS = MiniGameBench.SUCCESS, LED_RED = MiniGameBench.LED_RED;
    private static final Color SUCCESS_DARK = Color.valueOf("526448");
    private static final Color DOOR = Color.valueOf("2b1d15"), DOOR_HI = Color.valueOf("3a281c"), DOOR_GRAIN = Color.valueOf("23170f");
    private static final Color HOUSING = Color.valueOf("8a6a3c"), HOUSING_HI = Color.valueOf("c49a5a"), HOUSING_DARK = Color.valueOf("4e3a20");
    private static final Color FACE = Color.valueOf("2a2118"), CHAMBER = Color.valueOf("120d0a"), CHAMBER_EDGE = Color.valueOf("3a2a1c");
    private static final Color PLUG = Color.valueOf("6d5431"), PLUG_HI = Color.valueOf("9c7b48");
    private static final Color SPRING = Color.valueOf("c4bcae"), SPRING_DARK = Color.valueOf("69645c");
    private static final Color DRIVER = Color.valueOf("92959a"), DRIVER_HI = Color.valueOf("c9c6bc"), DRIVER_DARK = Color.valueOf("55575b");
    private static final Color KEY_PIN = Color.valueOf("c8ac73"), KEY_PIN_HI = Color.valueOf("ead5a5"), KEY_PIN_HOT = Color.valueOf("fff0c0");
    private static final Color BAND_TRACK = Color.valueOf("1c1510"), BAND = Color.valueOf("997c4b"), BAND_HOT = Color.valueOf("d1b574");
    private static final Color HOOK = Color.valueOf("77736d"), HOOK_EDGE = Color.valueOf("211a16"), PIN_METAL = Color.valueOf("8b8780");

    /** Lock close-up in the 640x480 stage. Pin travel runs from BASE_Y upwards over TRAVEL pixels. */
    private static final float LOCK_X = 112, LOCK_Y = 112, LOCK_WIDTH = 416, LOCK_HEIGHT = 274;
    private static final float PIN_SPACING = 68, PIN_WIDTH = 22, FIRST_PIN_X = 320 - 2 * PIN_SPACING;
    private static final float BASE_Y = 171, TRAVEL = 128, KEY_PIN_HEIGHT = 46, DRIVER_HEIGHT = 34;
    private static final float CHAMBER_TOP = LOCK_Y + LOCK_HEIGHT - 16;
    /** Tool art is drawn at twice its pixel size; the hairpin hook (x 89..94) tip sits at (93, 1) from its top-left. */
    private static final float TOOL_SCALE = 2, HOOK_X = 93, HOOK_LEFT = 89, HOOK_WIDTH = 6, HOOK_FROM_TOP = 1;
    private static final float FEEDBACK_SECONDS = 1.2f, FINISH_HOLD_SECONDS = 1f;
    private static final float SCENE_Y = 100, SCENE_H = 290;

    private final LockPick lock;
    private final StoryContent content;
    private final Stage stage = new Stage(new ExtendViewport(640, 480));
    private final MiniGameBench bench = new MiniGameBench(stage);
    private final Texture screwdriver, hairpin;
    private final Label status, mistakes, progress;
    private final MiniGameBench.KeyRow keys, pauseKeys;
    private float time, doneTime = -1, feedbackTime = -1;
    private int seenFeedback;
    private boolean finishRequested;

    LockPickView(GameAssets assets, BitmapFont font, StoryContent content, LockPick lock) {
        this.lock = lock;
        this.content = content;
        screwdriver = assets.texture("ui.lockpick.screwdriver");
        hairpin = assets.texture("ui.lockpick.hairpin");
        if (screwdriver == null || hairpin == null) {
            bench.dispose();
            stage.dispose();
            throw new IllegalArgumentException("Thiếu asset minigame phá khóa: ui.lockpick.screwdriver / ui.lockpick.hairpin");
        }
        seenFeedback = lock.feedbackSerial();

        Actor board = new Actor() {
            @Override public void draw(Batch batch, float parentAlpha) { drawBoard(batch); }
        };
        board.setName("lock-pick-board");
        board.setTouchable(Touchable.disabled);
        stage.addActor(board);
        bench.label(font, content.text("LOCK-UI-ROOM"), 70, 440, 250, 22, .72f, BRASS, Align.left);
        bench.label(font, content.text("LOCK-UI-TITLE"), MiniGameBench.LEFT, 403, 330, 40, 1.22f, CREAM, Align.left);
        progress = bench.label(font, "", 330, 440, 130, 22, .72f, BRASS, Align.left);
        mistakes = bench.label(font, "", 470, 440, 118, 22, .72f, BRASS, Align.right);
        status = bench.label(font, "", MiniGameBench.LEFT + 14, 52, 522, 36, .86f, CREAM, Align.center);
        pauseKeys = bench.keyRow(font, "Esc Tạm dừng", 0, 22, 140, .66f).alignRight(588);
        keys = bench.keyRow(font, content.text("LOCK-UI-HINT"), MiniGameBench.LEFT, 22, pauseKeys.left() - MiniGameBench.LEFT - 16, .66f);
    }

    // ---------------------------------------------------------------- board

    private void drawBoard(Batch batch) {
        bench.backdrop(batch);
        boolean recentMistake = feedbackTime >= 0 && lock.feedback() == LockPick.Feedback.OVERSET && time - feedbackTime < FEEDBACK_SECONDS;
        float alarm = lock.state() == LockPick.State.BROKEN ? 1 : recentMistake ? 1 - (time - feedbackTime) / FEEDBACK_SECONDS : 0;
        bench.panel(batch, alarm);
        Color led = switch (lock.state()) {
            case OPEN -> SUCCESS;
            case BROKEN -> LED_RED;
            case PICKING -> lock.inBand() ? SUCCESS : BRASS;
        };
        bench.led(batch, time, led, lock.inBand() || !lock.picking());
        drawPinPips(batch);
        drawHairpinPips(batch);
        drawDoor(batch);
        // A wrong lift shakes the whole cylinder for a moment.
        float shake = recentMistake ? MathUtils.sin(time * 90) * 2.5f * (1 - (time - feedbackTime) / FEEDBACK_SECONDS) : 0;
        drawLock(batch, shake);
        drawTools(batch, shake);
        bench.outline(batch, MiniGameBench.LEFT, SCENE_Y, MiniGameBench.WIDTH, SCENE_H, PANEL_EDGE);
        bench.statusStrip(batch, status);
        keys.drawCaps(batch);
        pauseKeys.drawCaps(batch);
        bench.atmosphere(batch, time);
    }

    /** One little pin per chamber, lit green once set. */
    private void drawPinPips(Batch batch) {
        for (int pin = 0; pin < LockPick.PINS; pin++) {
            float x = 330 + pin * 18;
            boolean set = lock.isSet(pin), selected = lock.picking() && pin == lock.selected();
            Color color = set ? SUCCESS : selected ? BRASS : PANEL_EDGE;
            fill(batch, x, 412, 12, 18, INSET);
            fill(batch, x + 3, 414, 6, 8, color);
            fill(batch, x + 3, 423, 6, 5, set ? SUCCESS_DARK : selected ? BRASS_DIM : INSET);
            if (set) fill(batch, x + 4, 420, 2, 1, CREAM);
        }
    }

    /** Four hairpins: straight while unused, bent and red once spent. */
    private void drawHairpinPips(Batch batch) {
        for (int i = 0; i < LockPick.MAX_MISTAKES; i++) {
            float x = 588 - (LockPick.MAX_MISTAKES - i) * 22 + 4;
            boolean bent = i < lock.mistakes();
            Color color = bent ? ERROR : BRASS_DIM;
            fill(batch, x, 412, 16, 18, INSET);
            if (bent) {
                fill(batch, x + 4, 414, 2, 7, color);
                fill(batch, x + 6, 420, 2, 2, color);
                fill(batch, x + 8, 421, 4, 2, color);
                fill(batch, x + 9, 415, 2, 6, color);
            } else {
                fill(batch, x + 5, 414, 2, 14, color);
                fill(batch, x + 9, 416, 2, 12, color);
                fill(batch, x + 6, 427, 4, 1, color);
            }
        }
    }

    /** The cabinet door: dark planks with grain, a lifted paint edge, and the lock set into it. */
    private void drawDoor(Batch batch) {
        float x = MiniGameBench.LEFT, w = MiniGameBench.WIDTH;
        for (int plank = 0; plank < 6; plank++) {
            float py = SCENE_Y + plank * SCENE_H / 6;
            fill(batch, x, py, w, SCENE_H / 6 + 1, (plank & 1) == 0 ? DOOR : DOOR_HI);
            fill(batch, x, py, w, 1, INSET);
            for (int g = 0; g < 3; g++) {
                float gx = x + 20 + ((plank * 97 + g * 173) % (int) (w - 80));
                fill(batch, gx, py + 10 + g * 12, 40 + (g * 17) % 50, 1, DOOR_GRAIN);
            }
        }
        // Torchlight pooled on the lock.
        for (int ring = 4; ring >= 0; ring--) {
            float r = 120 + ring * 30;
            float bottom = Math.max(SCENE_Y, 248 - r * .75f), top = Math.min(SCENE_Y + SCENE_H, 248 + r * .75f);
            fade(batch, 320 - r, bottom, 2 * r, top - bottom, BRASS, .022f);
        }
    }

    private void drawLock(Batch batch, float shake) {
        float lx = LOCK_X + shake;
        // Brass housing with a dark cut-away face.
        fill(batch, lx + 4, LOCK_Y - 4, LOCK_WIDTH, LOCK_HEIGHT, INSET);
        fill(batch, lx, LOCK_Y, LOCK_WIDTH, LOCK_HEIGHT, HOUSING_DARK);
        fill(batch, lx + 2, LOCK_Y + 2, LOCK_WIDTH - 4, LOCK_HEIGHT - 4, HOUSING);
        fill(batch, lx + 2, LOCK_Y + LOCK_HEIGHT - 4, LOCK_WIDTH - 4, 2, HOUSING_HI);
        fill(batch, lx + 2, LOCK_Y + 2, 2, LOCK_HEIGHT - 4, HOUSING_HI);
        fill(batch, lx + 10, LOCK_Y + 10, LOCK_WIDTH - 20, LOCK_HEIGHT - 20, HOUSING_DARK);
        fill(batch, lx + 12, LOCK_Y + 12, LOCK_WIDTH - 24, LOCK_HEIGHT - 24, FACE);
        for (float[] screw : new float[][] {{lx + 3, LOCK_Y + 3}, {lx + LOCK_WIDTH - 9, LOCK_Y + 3},
                {lx + 3, LOCK_Y + LOCK_HEIGHT - 9}, {lx + LOCK_WIDTH - 9, LOCK_Y + LOCK_HEIGHT - 9}}) {
            fill(batch, screw[0], screw[1], 6, 6, HOUSING_DARK);
            fill(batch, screw[0] + 1, screw[1] + 3, 4, 1, HOUSING_HI);
        }

        // The plug and keyway; it turns a few pixels down once every pin is set.
        boolean open = lock.state() == LockPick.State.OPEN;
        float turn = open ? 3 * MathUtils.clamp((time - doneTime) / .25f, 0, 1) : 0;
        fill(batch, lx + 14, BASE_Y - 40 - turn, LOCK_WIDTH - 28, 40, PLUG);
        fill(batch, lx + 14, BASE_Y - 2 - turn, LOCK_WIDTH - 28, 2, PLUG_HI);
        fill(batch, lx + 18, BASE_Y - 34 - turn, LOCK_WIDTH - 36, 28, CHAMBER);
        fill(batch, lx + 18, BASE_Y - 34 - turn, LOCK_WIDTH - 36, 2, CHAMBER_EDGE);

        for (int pin = 0; pin < LockPick.PINS; pin++) drawPin(batch, pin, shake);

        if (open) fade(batch, lx + 12, LOCK_Y + 12, LOCK_WIDTH - 24, LOCK_HEIGHT - 24, SUCCESS, .1f * (1 - MathUtils.clamp((time - doneTime) / .7f, 0, 1)));
    }

    private void drawPin(Batch batch, int pin, float shakeAll) {
        float x = pinX(pin) + shakeAll, height = lock.height(pin) * TRAVEL;
        boolean selected = pin == lock.selected() && lock.picking();
        boolean set = lock.isSet(pin), hot = selected && lock.inBand();
        float shake = hot ? MathUtils.sin(time * 70) * 1.2f : 0;
        float chamberX = x - PIN_WIDTH / 2 - 5, chamberY = BASE_Y - 4;
        float chamberWidth = PIN_WIDTH + 10, chamberHeight = CHAMBER_TOP - BASE_Y + 4;
        fill(batch, chamberX, chamberY, chamberWidth, chamberHeight, CHAMBER_EDGE);
        fill(batch, chamberX + 2, chamberY + 2, chamberWidth - 4, chamberHeight - 4, CHAMBER);
        fill(batch, chamberX + 3, chamberY + 2, 1, chamberHeight - 4, PANEL_EDGE);
        if (selected) fade(batch, chamberX + 2, chamberY + 2, chamberWidth - 4, chamberHeight - 4, BRASS, .06f);

        // The moving index meets the target band at the same height used by the model.
        float bandX = x + 20;
        float bandY = BASE_Y + lock.low(pin) * TRAVEL + KEY_PIN_HEIGHT;
        float bandHeight = (lock.high(pin) - lock.low(pin)) * TRAVEL;
        fill(batch, bandX - 1, BASE_Y + 4, 7, CHAMBER_TOP - BASE_Y - 8, CHAMBER_EDGE);
        fill(batch, bandX, BASE_Y + 5, 5, CHAMBER_TOP - BASE_Y - 10, BAND_TRACK);
        Color band = set ? SUCCESS_DARK : hot ? SUCCESS : selected ? BAND_HOT : BAND;
        if (hot) fade(batch, bandX - 4, bandY - 3, 13, bandHeight + 6, SUCCESS, .25f + .15f * MathUtils.sin(time * 20));
        fill(batch, bandX, bandY, 5, bandHeight, band);
        fill(batch, bandX - 1, bandY, 7, 2, set ? SUCCESS : BRASS);
        fill(batch, bandX - 1, bandY + bandHeight - 2, 7, 2, set ? SUCCESS : BRASS);

        float keyTop = BASE_Y + height + KEY_PIN_HEIGHT, driverTop = keyTop + DRIVER_HEIGHT;
        if (selected) {
            // Index notch: a small pointer from the pin's top to the band.
            fill(batch, bandX - 6, keyTop - 1, 13, 3, hot ? SUCCESS : CREAM);
            fill(batch, bandX + 7, keyTop - 2, 2, 5, hot ? SUCCESS : CREAM);
        }
        drawSpring(batch, x, Math.min(driverTop, CHAMBER_TOP), CHAMBER_TOP);
        float pinLeft = x - PIN_WIDTH / 2 + shake;
        float driverHeight = Math.max(0, Math.min(DRIVER_HEIGHT, CHAMBER_TOP - keyTop));
        if (driverHeight > 0) {
            bevel(batch, pinLeft, keyTop, PIN_WIDTH, driverHeight, DRIVER, DRIVER_HI, DRIVER_DARK);
            fill(batch, pinLeft + 2, keyTop + driverHeight - 5, PIN_WIDTH - 4, 1, DRIVER_DARK);
        }
        fill(batch, pinLeft, keyTop - 3, PIN_WIDTH, 3, CHAMBER_EDGE);

        Color keyColor = set ? SUCCESS_DARK : hot ? KEY_PIN_HOT : KEY_PIN;
        Color keyHighlight = set ? SUCCESS : hot ? CREAM : KEY_PIN_HI;
        bevel(batch, pinLeft, BASE_Y + height, PIN_WIDTH, KEY_PIN_HEIGHT - 2, keyColor, keyHighlight, HOUSING_DARK);
        // Pointed tip that rides on the hairpin.
        fill(batch, pinLeft + 4, BASE_Y + height - 3, PIN_WIDTH - 8, 3, keyColor);
        fill(batch, pinLeft + 8, BASE_Y + height - 5, PIN_WIDTH - 16, 2, keyColor);
        fill(batch, pinLeft + 3, BASE_Y + height + 5, PIN_WIDTH - 6, 1, HOUSING_DARK);
        if (set) fade(batch, chamberX - 2, chamberY - 2, chamberWidth + 4, chamberHeight + 4, SUCCESS, .07f);
        if (selected) brackets(batch, chamberX - 3, chamberY - 3, chamberWidth + 6, chamberHeight + 6, BRASS, 8);
    }

    private void drawSpring(Batch batch, float centerX, float bottom, float top) {
        float springHeight = top - bottom;
        if (springHeight <= 4) return;
        fill(batch, centerX - 1, bottom, 2, springHeight, SPRING_DARK);
        int coils = 7;
        float gap = springHeight / coils;
        for (int coil = 0; coil < coils; coil++) {
            float y = bottom + coil * gap + gap / 2;
            float offset = (coil & 1) == 0 ? -3 : 3;
            fill(batch, centerX - 6 + offset, y, 12, 2, SPRING_DARK);
            fill(batch, centerX - 5 + offset, y + 1, 10, 1, SPRING);
        }
    }

    private void bevel(Batch batch, float x, float y, float width, float height, Color base, Color highlight, Color shadow) {
        fill(batch, x, y, width, height, base);
        fill(batch, x, y + height - 2, width, 2, highlight);
        fill(batch, x, y, 2, height, highlight);
        fill(batch, x + width - 2, y, 2, height, shadow);
        fill(batch, x, y, width, 1, shadow);
    }

    private void brackets(Batch batch, float x, float y, float width, float height, Color color, float size) {
        fill(batch, x, y + height - 2, size, 2, color);
        fill(batch, x, y + height - size, 2, size, color);
        fill(batch, x + width - size, y + height - 2, size, 2, color);
        fill(batch, x + width - 2, y + height - size, 2, size, color);
        fill(batch, x, y, size, 2, color);
        fill(batch, x, y, 2, size, color);
        fill(batch, x + width - size, y, size, 2, color);
        fill(batch, x + width - 2, y, 2, size, color);
    }

    private void drawTools(Batch batch, float shake) {
        batch.setColor(Color.WHITE);
        // Screwdriver as the tension wrench: blade in the bottom of the keyway, handle out to the left.
        float driverWidth = screwdriver.getWidth() * TOOL_SCALE, driverHeight = screwdriver.getHeight() * TOOL_SCALE;
        float driverX = LOCK_X + 46 - driverWidth + shake;
        batch.draw(screwdriver, driverX, BASE_Y - 38, driverWidth, driverHeight);
        if (lock.state() == LockPick.State.BROKEN) {
            // The snapped hairpin: two short pieces left lying in the keyway.
            fill(batch, pinX(lock.selected()) - 30, BASE_Y - 26, 22, 3, PIN_METAL);
            fill(batch, pinX(lock.selected()) - 6, BASE_Y - 22, 3, 8, PIN_METAL);
            fill(batch, pinX(lock.selected()) - 4, BASE_Y - 30, 14, 3, PIN_METAL);
            return;
        }
        // Hairpin: its leg stays in the keyway under the selected pin, the bent hook reaches up and lifts the pin.
        int pin = lock.selected();
        float pinWidth = hairpin.getWidth() * TOOL_SCALE, pinHeight = hairpin.getHeight() * TOOL_SCALE;
        float left = pinX(pin) + shake - HOOK_X * TOOL_SCALE, lift = lock.height(pin) * TRAVEL;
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
        bench.fill(batch, x, y, width, height, color);
    }

    private void fade(Batch batch, float x, float y, float width, float height, Color color, float alpha) {
        bench.fade(batch, x, y, width, height, color, alpha);
    }

    // ---------------------------------------------------------------- state → labels

    private void refresh() {
        if (lock.feedbackSerial() != seenFeedback) {
            seenFeedback = lock.feedbackSerial();
            feedbackTime = time;
        }
        progress.setText(content.text("LOCK-UI-PROGRESS").replace("{0}", Integer.toString(lock.setCount()))
            .replace("{1}", Integer.toString(LockPick.PINS)));
        mistakes.setText(content.text("LOCK-UI-MISTAKES").replace("{0}", Integer.toString(lock.mistakes()))
            .replace("{1}", Integer.toString(LockPick.MAX_MISTAKES)));
        mistakes.setColor(lock.mistakes() >= LockPick.MAX_MISTAKES - 1 ? ERROR : BRASS);
        keys.setVisible(lock.picking());
        switch (lock.state()) {
            case OPEN -> show(content.text("LOCK-UI-OPEN"), SUCCESS);
            case BROKEN -> show(content.text("LOCK-UI-BROKEN"), ERROR);
            case PICKING -> {
                if (lock.inBand()) show(content.text("LOCK-UI-RELEASE"), SUCCESS);
                else if (feedbackTime < 0 || time - feedbackTime > FEEDBACK_SECONDS)
                    show(content.text("LOCK-UI-AIM"), CREAM);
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
        bench.dispose();
    }
}
