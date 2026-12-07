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
 * The cabinet board, lock housing and pin details are layered pixel shapes; the screwdriver and hairpin remain
 * texture assets. Presentation can be refined without touching the lock model or story flow.
 */
final class LockPickView implements Disposable {
    private static final Color DARK = Color.valueOf("151311");
    private static final Color BACKDROP_A = Color.valueOf("211b17"), BACKDROP_B = Color.valueOf("251e19");
    private static final Color CREAM = Color.valueOf("e9dfca");
    private static final Color BRASS = Color.valueOf("c8a673");
    private static final Color BRASS_DIM = Color.valueOf("6b5a40");
    private static final Color ERROR = Color.valueOf("d77b68");
    private static final Color SUCCESS = Color.valueOf("b7c58f");
    private static final Color SUCCESS_DARK = Color.valueOf("526448");
    private static final Color PANEL = Color.valueOf("211a16"), PANEL_EDGE = Color.valueOf("403126");
    private static final Color WOOD = Color.valueOf("6e4a2c"), WOOD_DARK = Color.valueOf("432d1f");
    private static final Color WOOD_MID = Color.valueOf("795532"), WOOD_LIGHT = Color.valueOf("987044");
    private static final Color WOOD_GRAIN = Color.valueOf("5b3c25"), WOOD_HI = Color.valueOf("ad8050");
    private static final Color CHAMBER = Color.valueOf("17120f"), CHAMBER_EDGE = Color.valueOf("36271c");
    private static final Color SPRING = Color.valueOf("c4bcae"), SPRING_DARK = Color.valueOf("69645c");
    private static final Color DRIVER = Color.valueOf("92959a"), DRIVER_HI = Color.valueOf("c4c1b7");
    private static final Color KEY_PIN = Color.valueOf("c8ac73"), KEY_PIN_HI = Color.valueOf("ead5a5");
    private static final Color KEY_PIN_HOT = Color.valueOf("fff0c0");
    private static final Color BAND_TRACK = Color.valueOf("30271d");
    private static final Color BAND = Color.valueOf("997c4b"), BAND_HOT = Color.valueOf("d1b574");
    private static final Color HOOK = Color.valueOf("77736d"), HOOK_EDGE = Color.valueOf("211a16");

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
        label(font, content.text("LOCK-UI-TITLE"), LOCK_X, LOCK_Y + LOCK_HEIGHT + 8, 188, 30, .95f, CREAM, Align.left);
        mistakes = label(font, "", 344, LOCK_Y + LOCK_HEIGHT + 8, 154, 30, .78f, BRASS, Align.right);
        status = label(font, "", 80, LOCK_Y - 48, 480, 30, .9f, CREAM, Align.center);
        hint = label(font, content.text("LOCK-UI-HINT"), 72, 5, 406, 28, .78f, CREAM, Align.center);
        label(font, "Esc · Tạm dừng", 480, 5, 100, 28, .72f, BRASS, Align.right);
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
        drawBackdrop(batch);

        // Double pixel frame follows the charcoal-and-brass menu and dialogue panels.
        fill(batch, 46, 16, 548, 448, DARK);
        fill(batch, 50, 20, 540, 440, WOOD_DARK);
        fill(batch, 54, 24, 532, 432, PANEL);
        outline(batch, 50, 20, 540, 440, BRASS_DIM);
        outline(batch, 57, 27, 526, 426, PANEL_EDGE);

        // Header rail and the wooden mounting plate make the lock feel part of the old guard-room cabinet.
        fill(batch, 64, 420, 512, 38, WOOD_DARK);
        fill(batch, 68, 424, 504, 30, PANEL);
        fill(batch, 68, 424, 504, 1, BRASS_DIM);
        fill(batch, 68, 423, 504, 1, BRASS);

        drawMountingPlate(batch);
        drawStatusAndControls(batch);
        drawLockShapes(batch);
        drawTools(batch);
        drawMistakePips(batch);
        batch.setColor(Color.WHITE);
    }

    private void drawBackdrop(Batch batch) {
        for (int plank = 0; plank < 10; plank++) {
            float x = plank * 64;
            fill(batch, x, 0, 62, 480, (plank & 1) == 0 ? BACKDROP_A : BACKDROP_B);
            fill(batch, x + 62, 0, 2, 480, DARK);
            fill(batch, x + 63, 0, 1, 480, PANEL_EDGE);
            float markY = 24 + (plank * 47) % 390;
            fill(batch, x + 9 + (plank * 13) % 28, markY, 12 + (plank % 4) * 5, 1, PANEL_EDGE);
            fill(batch, x + 21 + (plank * 7) % 30, markY + 2, 7 + (plank % 3) * 3, 1, DARK);
        }
    }

    private void drawMountingPlate(Batch batch) {
        float x = 122, y = 72, width = 396, height = 364;
        fill(batch, x + 5, y - 5, width, height, DARK);
        fill(batch, x, y, width, height, WOOD_DARK);
        fill(batch, x + 4, y + 4, width - 8, height - 8, WOOD);
        for (int plank = 0; plank < 5; plank++) {
            float plankX = x + 7 + plank * 76;
            fill(batch, plankX, y + 7, 72, height - 14, (plank & 1) == 0 ? WOOD : WOOD_MID);
            fill(batch, plankX + 71, y + 7, 2, height - 14, WOOD_DARK);
            fill(batch, plankX + 69, y + 7, 1, height - 14, WOOD_LIGHT);
            fill(batch, plankX + 10 + (plank * 9) % 24, y + 36 + plank * 13, 15 + plank % 3 * 6, 1, WOOD_GRAIN);
            fill(batch, plankX + 18, y + height - 48 - plank * 7, 21 + plank % 2 * 8, 1, WOOD_GRAIN);
        }
        fill(batch, x + 4, y + height - 7, width - 8, 3, WOOD_LIGHT);
        fill(batch, x + 4, y + 4, width - 8, 2, WOOD_HI);
        outline(batch, x, y, width, height, WOOD_DARK);
        outline(batch, x + 2, y + 2, width - 4, height - 4, WOOD_LIGHT);
        drawRivet(batch, x + 11, y + height - 15);
        drawRivet(batch, x + width - 16, y + height - 15);
        drawRivet(batch, x + 11, y + 9);
        drawRivet(batch, x + width - 16, y + 9);

        // Five small notches echo the five chambers and make solved pins readable at a glance.
        float pipStart = 275;
        float pipY = y + height - 7;
        for (int pin = 0; pin < LockPick.PINS; pin++) {
            float pipX = pipStart + pin * 19;
            fill(batch, pipX, pipY, 12, 5, CHAMBER);
            fill(batch, pipX + 1, pipY + 1, 10, 1, CHAMBER_EDGE);
            if (lock.isSet(pin)) {
                fill(batch, pipX + 2, pipY + 1, 8, 3, SUCCESS_DARK);
                fill(batch, pipX + 2, pipY + 1, 8, 1, SUCCESS);
            }
        }
    }

    private void drawStatusAndControls(Batch batch) {
        fill(batch, 76, 47, 488, 36, DARK);
        fill(batch, 79, 50, 482, 30, PANEL);
        fill(batch, 80, 78, 480, 1, BRASS_DIM);
        outline(batch, 76, 47, 488, 36, PANEL_EDGE);

        fill(batch, 62, 3, 516, 32, DARK);
        fill(batch, 66, 7, 508, 24, PANEL);
        fill(batch, 66, 29, 508, 1, BRASS_DIM);
        outline(batch, 62, 3, 516, 32, PANEL_EDGE);
    }

    private void drawMistakePips(Batch batch) {
        float x = 506, y = 437;
        for (int i = 0; i < LockPick.MAX_MISTAKES; i++) {
            Color color = i < lock.mistakes() ? ERROR : BRASS_DIM;
            fill(batch, x + i * 11, y, 7, 5, color);
            fill(batch, x + i * 11 + 1, y + 1, 5, 1, i < lock.mistakes() ? ERROR : PANEL_EDGE);
        }
    }

    /** Pixel-drawn wooden lock body and pin chambers; keeps the existing LockPick model and controls untouched. */
    private void drawLockShapes(Batch batch) {
        // Beveled, scuffed lock face with short grain marks instead of evenly spaced flat stripes.
        fill(batch, LOCK_X + 5, LOCK_Y - 5, LOCK_WIDTH, LOCK_HEIGHT, DARK);
        fill(batch, LOCK_X, LOCK_Y, LOCK_WIDTH, LOCK_HEIGHT, WOOD_DARK);
        fill(batch, LOCK_X + 4, LOCK_Y + 4, LOCK_WIDTH - 8, LOCK_HEIGHT - 8, WOOD);
        fill(batch, LOCK_X + 8, LOCK_Y + 8, LOCK_WIDTH - 16, LOCK_HEIGHT - 16, WOOD_MID);
        int[] grainX = {18, 49, 92, 137, 181, 222, 267, 304};
        int[] grainY = {32, 270, 78, 214, 46, 238, 122, 292};
        for (int i = 0; i < grainX.length; i++) {
            float gx = LOCK_X + grainX[i], gy = LOCK_Y + grainY[i];
            fill(batch, gx, gy, 10 + (i % 4) * 5, 1, WOOD_GRAIN);
            fill(batch, gx + 3, gy + 2, 5 + (i % 3) * 3, 1, WOOD_LIGHT);
        }
        fill(batch, LOCK_X + 4, LOCK_Y + LOCK_HEIGHT - 9, LOCK_WIDTH - 8, 5, WOOD_DARK);
        fill(batch, LOCK_X + 7, LOCK_Y + LOCK_HEIGHT - 8, LOCK_WIDTH - 14, 2, WOOD_HI);

        // Recessed keyway and dark chamber wells give the moving parts a strong pixel outline.
        fill(batch, LOCK_X + 12, BASE_Y - 37, LOCK_WIDTH - 24, 34, WOOD_DARK);
        fill(batch, LOCK_X + 16, BASE_Y - 34, LOCK_WIDTH - 32, 29, CHAMBER);
        fill(batch, LOCK_X + 16, BASE_Y - 34, LOCK_WIDTH - 32, 2, CHAMBER_EDGE);
        for (int pin = 0; pin < LockPick.PINS; pin++) {
            float x = pinX(pin), height = lock.height(pin) * TRAVEL;
            boolean selected = pin == lock.selected() && lock.picking();
            boolean set = lock.isSet(pin), hot = selected && lock.inBand();
            float shake = hot ? MathUtils.sin(time * 70) * 1.2f : 0;
            float chamberX = x - PIN_WIDTH / 2 - 5, chamberY = BASE_Y - 4;
            float chamberWidth = PIN_WIDTH + 10, chamberHeight = CHAMBER_TOP - BASE_Y + 4;
            fill(batch, chamberX, chamberY, chamberWidth, chamberHeight, CHAMBER_EDGE);
            fill(batch, chamberX + 2, chamberY + 2, chamberWidth - 4, chamberHeight - 4, CHAMBER);
            fill(batch, chamberX + 3, chamberY + 2, 1, chamberHeight - 4, PANEL_EDGE);

            // Target band sits inside the chamber, with end marks; its color brightens for the active pin.
            float bandX = x + 8;
            float bandY = BASE_Y + lock.low(pin) * TRAVEL + KEY_PIN_HEIGHT - 4;
            float bandHeight = (lock.high(pin) - lock.low(pin)) * TRAVEL + 8;
            fill(batch, bandX, BASE_Y + 5, 5, CHAMBER_TOP - BASE_Y - 10, BAND_TRACK);
            fill(batch, bandX, bandY, 5, bandHeight, set ? SUCCESS_DARK : selected ? BAND_HOT : BAND);
            fill(batch, bandX - 1, bandY, 7, 2, set ? SUCCESS : BRASS);
            fill(batch, bandX - 1, bandY + bandHeight - 2, 7, 2, set ? SUCCESS : BRASS);

            float keyTop = BASE_Y + height + KEY_PIN_HEIGHT, driverTop = keyTop + DRIVER_HEIGHT;
            drawSpring(batch, x, driverTop, CHAMBER_TOP);
            drawBevel(batch, x - PIN_WIDTH / 2 + shake, keyTop, PIN_WIDTH, DRIVER_HEIGHT,
                DRIVER, DRIVER_HI, SPRING_DARK);
            fill(batch, x - PIN_WIDTH / 2 + shake, keyTop - 3, PIN_WIDTH, 3, CHAMBER_EDGE);
            fill(batch, x - PIN_WIDTH / 2 + shake + 2, keyTop - 2, PIN_WIDTH - 4, 1, DRIVER_HI);

            Color keyColor = set ? SUCCESS_DARK : hot ? KEY_PIN_HOT : KEY_PIN;
            Color keyHighlight = set ? SUCCESS : hot ? CREAM : KEY_PIN_HI;
            drawBevel(batch, x - PIN_WIDTH / 2 + shake, BASE_Y + height, PIN_WIDTH, KEY_PIN_HEIGHT - 2,
                keyColor, keyHighlight, WOOD_DARK);
            fill(batch, x - PIN_WIDTH / 2 + shake + 3, BASE_Y + height + 5, PIN_WIDTH - 6, 1, WOOD_LIGHT);
            if (selected) drawCornerBrackets(batch, chamberX - 2, chamberY - 2,
                chamberWidth + 4, chamberHeight + 4, BRASS, 7);
        }
        outline(batch, LOCK_X, LOCK_Y, LOCK_WIDTH, LOCK_HEIGHT, WOOD_DARK);
        fill(batch, LOCK_X + 3, LOCK_Y + 3, LOCK_WIDTH - 6, 1, WOOD_HI);
        drawRivet(batch, LOCK_X + 9, LOCK_Y + LOCK_HEIGHT - 15);
        drawRivet(batch, LOCK_X + LOCK_WIDTH - 14, LOCK_Y + LOCK_HEIGHT - 15);
        drawRivet(batch, LOCK_X + 9, LOCK_Y + 9);
        drawRivet(batch, LOCK_X + LOCK_WIDTH - 14, LOCK_Y + 9);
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
            fill(batch, centerX - 6 + offset, y, 12, 3, SPRING_DARK);
            fill(batch, centerX - 5 + offset, y + 1, 10, 1, SPRING);
        }
    }

    private void drawBevel(Batch batch, float x, float y, float width, float height,
                           Color base, Color highlight, Color shadow) {
        fill(batch, x, y, width, height, base);
        fill(batch, x, y + height - 2, width, 2, highlight);
        fill(batch, x, y, 2, height, highlight);
        fill(batch, x + width - 2, y, 2, height, shadow);
        fill(batch, x, y, width, 1, shadow);
    }

    private void drawCornerBrackets(Batch batch, float x, float y, float width, float height, Color color, float size) {
        fill(batch, x, y + height - 1, size, 1, color);
        fill(batch, x, y + height - size, 1, size, color);
        fill(batch, x + width - size, y + height - 1, size, 1, color);
        fill(batch, x + width - 1, y + height - size, 1, size, color);
        fill(batch, x, y, size, 1, color);
        fill(batch, x, y, 1, size, color);
        fill(batch, x + width - size, y, size, 1, color);
        fill(batch, x + width - 1, y, 1, size, color);
    }

    private void drawRivet(Batch batch, float x, float y) {
        fill(batch, x, y, 5, 5, WOOD_DARK);
        fill(batch, x + 1, y + 1, 3, 3, BRASS_DIM);
        fill(batch, x + 1, y + 3, 2, 1, BRASS);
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
