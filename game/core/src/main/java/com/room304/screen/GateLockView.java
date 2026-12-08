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
import com.room304.story.GateLock;
import com.room304.story.StoryContent;
import com.room304.ui.UiFont;

/** Close-up of the gate key turning against two catches during the escape. */
final class GateLockView implements Disposable {
    private static final Color DARK = Color.valueOf("100f0e"), PANEL = Color.valueOf("201c18");
    private static final Color CREAM = Color.valueOf("e9dfca"), BRASS = Color.valueOf("c8a673");
    private static final Color BRASS_DIM = Color.valueOf("70583f"), ERROR = Color.valueOf("df9580");
    private static final Color IRON = Color.valueOf("363635"), IRON_LIGHT = Color.valueOf("66645c");
    private static final Color[] LAMPS = {Color.valueOf("f1aa46"), Color.valueOf("48c6c4"), Color.valueOf("b79af7")};
    private static final Color SUCCESS = Color.valueOf("b7c58f");
    private static final Color CASE = Color.valueOf("927043"), CASE_SHADE = Color.valueOf("61492e");
    private static final Color STRIPE = Color.valueOf("ad8950"), EDGE = Color.valueOf("453628");
    private static final Color STEEL = Color.valueOf("96938a"), WOOD = Color.valueOf("834c32");
    private static final Color WOOD_LIGHT = Color.valueOf("ae724b"), HOLE = Color.valueOf("100e0c");
    private static final float CX = 320, FINISH_HOLD_SECONDS = .8f;

    private final GateLock gate;
    private final StoryContent content;
    private final Stage stage = new Stage(new ExtendViewport(640, 480));
    private final Texture pixel;
    private final Label status, progress;
    private float time, doneTime = -1;
    private boolean finishRequested;

    GateLockView(BitmapFont font, StoryContent content, GateLock gate) {
        this.gate = gate;
        this.content = content;
        Pixmap white = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        white.setColor(Color.WHITE);
        white.fill();
        pixel = new Texture(white);
        white.dispose();
        Actor board = new Actor() {
            @Override public void draw(Batch batch, float parentAlpha) { drawBoard(batch); }
        };
        board.setName("gate-lock-board");
        board.setTouchable(Touchable.disabled);
        stage.addActor(board);
        label(font, content.text("KEY-UI-TITLE"), 52, 376, 310, 45, 1.12f, CREAM, Align.left);
        progress = label(font, "", 400, 376, 188, 45, .88f, BRASS, Align.right);
        status = label(font, "", 52, 60, 536, 36, .92f, CREAM, Align.center);
        label(font, content.text("KEY-UI-HINT"), 52, 14, 430, 28, .8f, CREAM, Align.left);
        label(font, "Esc · Tạm dừng", 490, 14, 98, 28, .72f, BRASS, Align.right);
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
        fill(batch, 52, 375, 536, 1, BRASS_DIM);
        fill(batch, 52, 52, 536, 1, BRASS_DIM);
        fill(batch, 52, 60, 536, 36, PANEL);

        float lift = gate.open() ? 22 * MathUtils.clamp((time - doneTime) / .18f, 0, 1) : 0;
        drawPadlock(batch, lift);
        for (int i = 0; i < gate.catches(); i++) {
            int x = 282 + 30 * i;
            fill(batch, x, 143, 16, 10, HOLE);
            if (i < gate.cleared()) {
                fill(batch, x + 2, 145, 12, 6, LAMPS[i]);
                fill(batch, x + 3, 149, 6, 1, CREAM);
            } else if (i == gate.cleared()) {
                fill(batch, x + 2, 145, 12, 2, LAMPS[i]);
            }
        }
        drawKey(batch, CX, 210, upperAngle(gate.upper()), 151);
        drawKey(batch, CX + 2, 186, lowerAngle(gate.lower()), 167);
        if (!gate.open()) {
            drawMark(batch, CX, 210, upperAngle(gate.upperMark()), 158, gate.upperAligned());
            drawMark(batch, CX + 2, 186, lowerAngle(gate.lowerMark()), 174, gate.lowerAligned());
        }
        batch.setColor(Color.WHITE);
    }

    private static float upperAngle(float position) { return 118 - 35 * position; }
    private static float lowerAngle(float position) { return -12 + 16 * position; }

    private void drawMark(Batch batch, float x, float y, float angle, float radius, boolean aligned) {
        float dx = MathUtils.cosDeg(angle), dy = MathUtils.sinDeg(angle);
        float endX = x + radius * dx, endY = y + radius * dy;
        Color color = aligned ? CREAM : LAMPS[gate.cleared()];
        stroke(batch, endX + 6 * dy, endY - 6 * dx, angle + 90, 12, aligned ? 4 : 2, color);
        stroke(batch, endX, endY, angle, 5, 2, color);
    }

    private void drawPadlock(Batch batch, float lift) {
        // Stepped arch. Its right leg remains captive as the left one clears the case.
        fill(batch, 259, 249 + lift, 15, 46, IRON);
        fill(batch, 366, 249, 15, 46 + lift, IRON);
        for (int side = 0; side < 2; side++) {
            int x = side == 0 ? 259 : 366;
            int step = side == 0 ? 1 : -1;
            fill(batch, x + step * 4, 294 + lift, 15, 11, IRON);
            fill(batch, x + step * 11, 304 + lift, 17, 9, IRON);
            fill(batch, x + step * 21, 312 + lift, 19, 8, IRON);
        }
        fill(batch, 292, 319 + lift, 56, 10, IRON);
        fill(batch, 298, 326 + lift, 44, 3, IRON_LIGHT);
        fill(batch, 261, 251 + lift, 3, 40, IRON_LIGHT);
        fill(batch, 368, 252, 3, 39 + lift, IRON_LIGHT);

        fill(batch, 235, 127, 170, 128, EDGE);
        fill(batch, 239, 133, 162, 118, CASE);
        for (int x = 249; x < 397; x += 31) {
            fill(batch, x, 141, 10, 100, CASE_SHADE);
            fill(batch, x + 10, 141, 2, 100, STRIPE);
        }
        fill(batch, 237, 240, 166, 12, CASE_SHADE);
        fill(batch, 237, 132, 166, 10, CASE_SHADE);
        fill(batch, 239, 250, 162, 2, STRIPE);
        for (int x = 242; x <= 392; x += 150) {
            fill(batch, x, 242, 6, 6, EDGE);
            fill(batch, x, 135, 6, 6, EDGE);
        }
        // A stepped round opening tapers into the lower slot shared by the tools.
        fill(batch, CX - 12, 194, 24, 32, HOLE);
        fill(batch, CX - 18, 201, 36, 18, HOLE);
        for (int row = 0; row < 6; row++)
            fill(batch, CX - 6 - row * 2, 191 - row * 4, 12 + row * 4, 5, HOLE);
    }

    private void drawKey(Batch batch, float x, float y, float angle, float length) {
        float dx = MathUtils.cosDeg(angle), dy = MathUtils.sinDeg(angle);
        float grip = length - 55;
        stroke(batch, x, y, angle, grip + 2, 5, IRON_LIGHT);
        stroke(batch, x - dy, y + dx, angle, grip, 2, STEEL);
        stroke(batch, x, y, angle, 13, 10, IRON_LIGHT);
        float hx = x + grip * dx, hy = y + grip * dy;
        stroke(batch, hx, hy, angle, 56, 12, EDGE);
        stroke(batch, hx, hy, angle, 54, 9, WOOD);
        stroke(batch, hx - 2 * dy, hy + 2 * dx, angle, 52, 2, WOOD_LIGHT);
        stroke(batch, hx, hy, angle, 5, 11, CASE_SHADE);
    }

    private void stroke(Batch batch, float x, float y, float degrees, float length, float width, Color color) {
        batch.setColor(color);
        batch.draw(pixel, x, y - width / 2, 0, width / 2, length, width, 1, 1, degrees,
            0, 0, 1, 1, false, false);
    }

    private void refresh() {
        progress.setText(content.text("KEY-UI-PROGRESS").replace("{0}", Integer.toString(gate.cleared()))
            .replace("{1}", Integer.toString(gate.catches())));
        if (gate.open()) show(content.text("KEY-UI-OPEN"), SUCCESS);
        else if (gate.upperAligned() && gate.lowerAligned()) show(content.text("KEY-UI-REST"), CREAM);
        else show(content.text("KEY-UI-AIM"), LAMPS[gate.cleared()]);
    }

    private void show(String text, Color color) {
        if (!status.textEquals(text)) status.setText(text);
        status.setColor(color);
    }

    private void fill(Batch batch, float x, float y, float width, float height, Color color) {
        batch.setColor(color);
        batch.draw(pixel, x, y, width, height);
    }

    Stage stage() { return stage; }

    void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        stage.getViewport().update(width, height, true);
        stage.getRoot().setPosition((stage.getWidth() - 640) / 2, (stage.getHeight() - 480) / 2);
    }

    void draw(float delta) {
        time += delta;
        if (gate.open()) {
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
