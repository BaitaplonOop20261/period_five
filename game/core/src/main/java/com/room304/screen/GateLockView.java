package com.room304.screen;

import com.badlogic.gdx.graphics.Color;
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

/**
 * Close-up of the school gate's padlock at night during the escape: the chain wound through the iron bars, a
 * flashlight circle, and two old keys turned against three catches. Each key sweeps a dotted arc whose coloured band
 * marks the angle for the current catch. Reads the GateLock model only.
 */
final class GateLockView implements Disposable {
    private static final Color CREAM = MiniGameBench.CREAM, BRASS = MiniGameBench.BRASS, BRASS_DIM = MiniGameBench.BRASS_DIM;
    private static final Color INSET = MiniGameBench.INSET, PANEL_EDGE = MiniGameBench.PANEL_EDGE, SUCCESS = MiniGameBench.SUCCESS;
    private static final Color LED_RED = MiniGameBench.LED_RED;
    private static final Color[] LAMPS = {Color.valueOf("f1aa46"), Color.valueOf("48c6c4"), Color.valueOf("b79af7")};
    private static final Color SKY = Color.valueOf("0d1014"), SKY_LOW = Color.valueOf("151a1f"), MOON = Color.valueOf("b9c2c4");
    private static final Color BAR = Color.valueOf("1f2223"), BAR_HI = Color.valueOf("3a3f40"), BAR_RUST = Color.valueOf("4a2c1d");
    private static final Color CHAIN = Color.valueOf("5c5e5c"), CHAIN_HI = Color.valueOf("8f918c"), CHAIN_DARK = Color.valueOf("2c2d2c");
    private static final Color IRON = Color.valueOf("3b3a37"), IRON_LIGHT = Color.valueOf("6b6a63"), IRON_DARK = Color.valueOf("24231f");
    private static final Color RUST = Color.valueOf("7a3f22"), RUST_DARK = Color.valueOf("4f2716"), STEEL = Color.valueOf("a3a199");
    private static final Color PLATE = Color.valueOf("9c7a45"), PLATE_HI = Color.valueOf("d0ac6c"), HOLE = Color.valueOf("090807");
    private static final Color KEY_BRASS = Color.valueOf("b58f52"), KEY_BRASS_HI = Color.valueOf("e0c084");
    private static final Color KEY_IRON = Color.valueOf("7b7a74"), KEY_IRON_HI = Color.valueOf("b9b7ae");
    private static final float CX = 320, UPPER_Y = 210, LOWER_Y = 186, UPPER_LENGTH = 151, LOWER_LENGTH = 167;
    private static final float SCENE_Y = 100, SCENE_H = 290, FINISH_HOLD_SECONDS = .8f, LAMP_FLASH_SECONDS = .5f;

    private final GateLock gate;
    private final StoryContent content;
    private final Stage stage = new Stage(new ExtendViewport(640, 480));
    private final MiniGameBench bench = new MiniGameBench(stage);
    private final Label status, progress;
    private final MiniGameBench.KeyRow keys, pauseKeys;
    private float time, doneTime = -1, lampTime = -1;
    private int seenCleared;
    private boolean finishRequested;

    GateLockView(BitmapFont font, StoryContent content, GateLock gate) {
        this.gate = gate;
        this.content = content;
        seenCleared = gate.cleared();
        Actor board = new Actor() {
            @Override public void draw(Batch batch, float parentAlpha) { drawBoard(batch); }
        };
        board.setName("gate-lock-board");
        board.setTouchable(Touchable.disabled);
        stage.addActor(board);
        bench.label(font, content.text("KEY-UI-TITLE"), MiniGameBench.LEFT, 403, 360, 40, 1.22f, CREAM, Align.left);
        progress = bench.label(font, "", 395, 440, 193, 22, .72f, BRASS, Align.right);
        status = bench.label(font, "", MiniGameBench.LEFT + 14, 52, 522, 36, .86f, CREAM, Align.center);
        status.setWrap(true);
        pauseKeys = bench.keyRow(font, "Esc Tạm dừng", 0, 22, 140, .66f).alignRight(588);
        keys = bench.keyRow(font, content.text("KEY-UI-HINT"), MiniGameBench.LEFT, 22, pauseKeys.left() - MiniGameBench.LEFT - 16, .66f);
    }

    // ---------------------------------------------------------------- board

    private void drawBoard(Batch batch) {
        bench.backdrop(batch);
        bench.panel(batch, 0);
        bench.led(batch, time, gate.open() ? SUCCESS : LED_RED, gate.open());
        drawLampPips(batch);
        drawScene(batch);
        bench.statusStrip(batch, status);
        keys.drawCaps(batch);
        pauseKeys.drawCaps(batch);
        drawHeartbeat(batch);
        bench.atmosphere(batch, time);
    }

    private void drawLampPips(Batch batch) {
        for (int i = 0; i < gate.catches(); i++) {
            float x = 588 - (gate.catches() - i) * 22 + 4;
            boolean lit = i < gate.cleared();
            Color color = gate.open() ? SUCCESS : lit ? LAMPS[i] : i == gate.cleared() ? BRASS_DIM : PANEL_EDGE;
            fill(batch, x, 412, 16, 16, INSET);
            outline(batch, x, 412, 16, 16, color);
            if (lit) {
                fill(batch, x + 4, 416, 8, 8, color);
                fill(batch, x + 5, 422, 3, 1, CREAM);
            } else if (i == gate.cleared()) {
                fill(batch, x + 6, 418, 4, 4, LAMPS[i]);
            }
        }
    }

    private void drawScene(Batch batch) {
        float x = MiniGameBench.LEFT, w = MiniGameBench.WIDTH;
        // Night sky in a few flat bands, a hazy moon behind the bars.
        for (int band = 0; band < 6; band++) {
            float t = band / 5f;
            fill(batch, x, SCENE_Y + band * SCENE_H / 6, w, SCENE_H / 6 + 1, band < 2 ? SKY_LOW : SKY);
            if (band == 1) fade(batch, x, SCENE_Y + band * SCENE_H / 6, w, SCENE_H / 6, SKY, t * 2);
        }
        // Stepped pixel moon with a faint halo, half hidden behind the bars.
        for (int row = -7; row <= 7; row++) {
            float half = (float) Math.floor(Math.sqrt(64 - row * row));
            fade(batch, 506 - half - 6, 346 + row, 2 * half + 12, 1, MOON, .05f);
            fade(batch, 506 - half, 346 + row, 2 * half, 1, MOON, .55f);
        }
        fade(batch, 509, 343, 4, 3, SKY_LOW, .5f);

        // Flashlight circle on the padlock, stepped like pixel light falloff.
        float wobble = MathUtils.sin(time * 1.7f) * 2 + MathUtils.sin(time * 4.3f);
        for (int ring = 5; ring >= 0; ring--) {
            float r = 52 + ring * 22;
            float bottom = Math.max(SCENE_Y, 196 - r * .8f), top = Math.min(SCENE_Y + SCENE_H, 196 + r * .8f);
            fade(batch, CX - r + wobble, bottom, 2 * r, top - bottom, CREAM, .025f);
        }

        drawGate(batch, x, w);
        float lift = gate.open() ? 22 * MathUtils.clamp((time - doneTime) / .18f, 0, 1) : 0;
        float slack = gate.open() ? 18 * MathUtils.clamp((time - doneTime - .12f) / .3f, 0, 1) : 0;
        drawChain(batch, slack);
        drawPadlock(batch, lift);
        drawLamps(batch);
        if (!gate.open()) {
            drawArc(batch, CX, UPPER_Y, 167, 118 - 35, 118 + 35, upperAngle(gate.upperMark()), 35, gate.upperAligned());
            drawArc(batch, CX + 2, LOWER_Y, 183, -12 - 16, -12 + 16, lowerAngle(gate.lowerMark()), 16, gate.lowerAligned());
        }
        drawKey(batch, CX, UPPER_Y, upperAngle(gate.upper()), UPPER_LENGTH, KEY_BRASS, KEY_BRASS_HI);
        drawKey(batch, CX + 2, LOWER_Y, lowerAngle(gate.lower()), LOWER_LENGTH, KEY_IRON, KEY_IRON_HI);

        if (gate.open()) fade(batch, x, SCENE_Y, w, SCENE_H, SUCCESS, .1f * (1 - MathUtils.clamp((time - doneTime) / .6f, 0, 1)));
        else if (lampTime >= 0 && time - lampTime < LAMP_FLASH_SECONDS)
            fade(batch, x, SCENE_Y, w, SCENE_H, LAMPS[Math.max(0, gate.cleared() - 1)], .14f * (1 - (time - lampTime) / LAMP_FLASH_SECONDS));
        bench.outline(batch, x, SCENE_Y, w, SCENE_H, PANEL_EDGE);
        fill(batch, x + 1, SCENE_Y + SCENE_H - 2, w - 2, 1, INSET);
    }

    /** Wrought-iron bars with spear tips and two rails, rust streaking down from the rivets. */
    private void drawGate(Batch batch, float x, float w) {
        fill(batch, x, 150, w, 8, BAR);
        fill(batch, x, 157, w, 1, BAR_HI);
        fill(batch, x, 330, w, 8, BAR);
        fill(batch, x, 337, w, 1, BAR_HI);
        for (float bx = x + 14; bx < x + w - 6; bx += 34) {
            fill(batch, bx, SCENE_Y, 8, 262, BAR);
            fill(batch, bx + 1, SCENE_Y, 1, 262, BAR_HI);
            // Spear tip.
            fill(batch, bx - 2, 362, 12, 3, BAR);
            fill(batch, bx, 365, 8, 4, BAR);
            fill(batch, bx + 2, 369, 4, 4, BAR);
            fill(batch, bx + 3, 373, 2, 3, BAR);
            int seed = Math.round(bx) % 7;
            fill(batch, bx + 3, 150 - seed * 3, 2, 10 + seed * 4, BAR_RUST);
            fill(batch, bx + 5, 330 - seed * 2, 2, 6 + seed * 3, BAR_RUST);
            fill(batch, bx + 2, 152, 4, 4, BAR_HI);
            fill(batch, bx + 2, 332, 4, 4, BAR_HI);
        }
    }

    /** Heavy chain wound from the left bars through the shackle and back to the right; it drops when the lock opens. */
    private void drawChain(Batch batch, float slack) {
        for (int side = 0; side < 2; side++) {
            float startX = side == 0 ? 96 : 544, endX = side == 0 ? 268 : 372;
            float startY = 268, endY = 300;
            int links = 9;
            for (int i = 0; i < links; i++) {
                float t = i / (float) (links - 1);
                float lx = MathUtils.lerp(startX, endX, t);
                float sag = MathUtils.sin(t * MathUtils.PI) * (10 + slack);
                float ly = MathUtils.lerp(startY, endY, t) - sag - slack * t * (side == 0 ? 1 : 1.2f);
                link(batch, lx, ly, i % 2 == 0);
            }
        }
    }

    private void link(Batch batch, float x, float y, boolean flat) {
        if (flat) {
            fill(batch, x - 8, y - 6, 16, 12, CHAIN_DARK);
            fill(batch, x - 11, y - 4, 22, 8, CHAIN_DARK);
            fill(batch, x - 7, y - 5, 14, 10, CHAIN);
            fill(batch, x - 10, y - 3, 20, 6, CHAIN);
            fill(batch, x - 6, y - 2, 12, 4, CHAIN_DARK);
            fill(batch, x - 6, y + 4, 11, 1, CHAIN_HI);
        } else {
            fill(batch, x - 10, y - 2, 20, 4, CHAIN_DARK);
            fill(batch, x - 9, y - 1, 18, 2, CHAIN);
            fill(batch, x - 7, y + 1, 12, 1, CHAIN_HI);
        }
    }

    private void drawPadlock(Batch batch, float lift) {
        // Stepped shackle; its right leg stays captive while the left one clears the body.
        Color shackle = IRON_LIGHT;
        fill(batch, 259, 249 + lift, 15, 46, shackle);
        fill(batch, 366, 249, 15, 46 + lift, shackle);
        for (int side = 0; side < 2; side++) {
            int sx = side == 0 ? 259 : 366;
            int step = side == 0 ? 1 : -1;
            fill(batch, sx + step * 4, 294 + lift, 15, 11, shackle);
            fill(batch, sx + step * 11, 304 + lift, 17, 9, shackle);
            fill(batch, sx + step * 21, 312 + lift, 19, 8, shackle);
        }
        fill(batch, 292, 319 + lift, 56, 10, shackle);
        fill(batch, 298, 326 + lift, 44, 2, STEEL);
        fill(batch, 261, 251 + lift, 3, 40, STEEL);
        fill(batch, 368, 252, 3, 39 + lift, STEEL);
        fill(batch, 274, 251 + lift, 2, 40, IRON);

        // Body: dark iron with bevels and rust bleeding from the seams.
        fill(batch, 238, 123, 170, 128, HOLE);
        fill(batch, 235, 127, 170, 128, IRON_DARK);
        fill(batch, 238, 130, 164, 122, IRON);
        fill(batch, 238, 248, 164, 3, IRON_LIGHT);
        fill(batch, 238, 130, 164, 3, IRON_DARK);
        fill(batch, 238, 130, 3, 120, IRON_LIGHT);
        fill(batch, 241, 236, 158, 2, IRON_DARK);
        fill(batch, 241, 142, 158, 2, IRON_DARK);
        for (float[] r : new float[][] {{246, 200, 14, 30}, {372, 150, 20, 18}, {384, 204, 10, 24}, {252, 146, 22, 10}, {330, 238, 26, 8}}) {
            fill(batch, r[0], r[1], r[2], r[3], RUST_DARK);
            fill(batch, r[0] + 2, r[1] + 2, r[2] - 4, r[3] - 4, RUST);
        }
        for (float[] rivet : new float[][] {{244, 240}, {392, 240}, {244, 134}, {392, 134}}) {
            fill(batch, rivet[0], rivet[1], 6, 6, IRON_DARK);
            fill(batch, rivet[0] + 1, rivet[1] + 3, 4, 2, IRON_LIGHT);
        }

        // Brass escutcheon plate around the keyway; it warms when both keys sit at their marks.
        boolean ready = !gate.open() && gate.upperAligned() && gate.lowerAligned();
        fill(batch, CX - 32, 166, 64, 72, PLATE);
        fill(batch, CX - 32, 236, 64, 2, PLATE_HI);
        fill(batch, CX - 32, 166, 64, 2, BRASS_DIM);
        fill(batch, CX - 28, 170, 4, 4, BRASS_DIM);
        fill(batch, CX + 24, 230, 4, 4, BRASS_DIM);
        if (ready) fade(batch, CX - 34, 164, 68, 76, CREAM, .18f + .12f * MathUtils.sin(time * 14));
        fill(batch, CX - 12, 194, 24, 32, HOLE);
        fill(batch, CX - 18, 201, 36, 18, HOLE);
        for (int row = 0; row < 6; row++)
            fill(batch, CX - 6 - row * 2, 191 - row * 4, 12 + row * 4, 5, HOLE);
    }

    /** Three catch lamps set into the body like small jewels, glowing once lit. */
    private void drawLamps(Batch batch) {
        for (int i = 0; i < gate.catches(); i++) {
            float x = 284 + 28 * i, y = 140;
            fill(batch, x - 2, y - 2, 16, 12, IRON_DARK);
            fill(batch, x, y, 12, 8, HOLE);
            if (i < gate.cleared()) {
                float pulse = .2f + .1f * MathUtils.sin(time * 3 + i);
                fade(batch, x - 6, y - 6, 24, 20, LAMPS[i], pulse);
                fill(batch, x + 1, y + 1, 10, 6, LAMPS[i]);
                fill(batch, x + 2, y + 5, 4, 1, CREAM);
            } else if (i == gate.cleared()) {
                fade(batch, x + 1, y + 1, 10, 6, LAMPS[i], .25f + .15f * MathUtils.sin(time * 5));
            }
        }
        if (lampTime >= 0 && time - lampTime < LAMP_FLASH_SECONDS && gate.cleared() > 0) {
            int lit = gate.cleared() - 1;
            float t = (time - lampTime) / LAMP_FLASH_SECONDS, r = 8 + 26 * t;
            float lx = 284 + 28 * lit + 6, ly = 144;
            fade(batch, lx - r, ly - r * .6f, 2 * r, 1.2f * r, LAMPS[lit], .35f * (1 - t));
            fade(batch, lx - r * .5f, ly - r * .3f, r, .6f * r, CREAM, .3f * (1 - t));
        }
    }

    /**
     * The sweep of one key as a dotted arc, with the target angle as a coloured band (the real tolerance, never
     * narrower than a few degrees on screen) and two brackets. The band turns cream once the key rests inside it.
     */
    private void drawArc(Batch batch, float x, float y, float radius, float from, float to, float target, float degreesPerUnit,
            boolean aligned) {
        Color lamp = LAMPS[gate.cleared()];
        for (float a = from; a <= to + .01f; a += 3.5f) {
            float px = x + MathUtils.cosDeg(a) * radius, py = y + MathUtils.sinDeg(a) * radius;
            fill(batch, px - 1, py - 1, 2, 2, BRASS_DIM);
        }
        float half = Math.max(3, degreesPerUnit * .11f);
        Color band = aligned ? CREAM : lamp;
        float glow = aligned ? .5f + .3f * MathUtils.sin(time * 12) : .3f;
        for (float a = target - half; a <= target + half + .01f; a += .8f) {
            float px = x + MathUtils.cosDeg(a) * radius, py = y + MathUtils.sinDeg(a) * radius;
            fade(batch, px - 4, py - 4, 8, 8, band, glow * .35f);
            fill(batch, px - 2, py - 2, 4, 4, band);
        }
        for (int side = -1; side <= 1; side += 2) {
            float a = target + side * (half + 2);
            float px = x + MathUtils.cosDeg(a) * (radius - 7), py = y + MathUtils.sinDeg(a) * (radius - 7);
            bench.stroke(batch, px, py, a, 14, 2, band);
        }
    }

    /** An old gate key: shaft from the keyway, a collar, and a ring bow at the end the hand turns. */
    private void drawKey(Batch batch, float x, float y, float angle, float length, Color metal, Color shine) {
        float dx = MathUtils.cosDeg(angle), dy = MathUtils.sinDeg(angle);
        float shaft = length - 26;
        bench.strokeFaded(batch, x + 3, y - 3, angle, length, 8, HOLE, .45f);
        bench.stroke(batch, x, y, angle, shaft, 6, IRON_DARK);
        bench.stroke(batch, x, y, angle, shaft, 4, metal);
        bench.stroke(batch, x - dy, y + dx, angle, shaft, 1, shine);
        bench.stroke(batch, x, y, angle, 12, 10, IRON_DARK);
        float cx = x + (shaft - 8) * dx, cy = y + (shaft - 8) * dy;
        bench.stroke(batch, cx, cy, angle, 6, 12, IRON_DARK);
        bench.stroke(batch, cx, cy, angle, 6, 10, metal);
        float bx = x + shaft * dx, by = y + shaft * dy;
        bench.stroke(batch, bx, by, angle, 26, 22, IRON_DARK);
        bench.stroke(batch, bx + dx, by + dy, angle, 24, 20, metal);
        bench.stroke(batch, bx - 7 * dy, by + 7 * dx, angle, 22, 2, shine);
        bench.stroke(batch, bx + 7 * dx, by + 7 * dy, angle, 11, 9, HOLE);
    }

    /** A faint double heartbeat in red at the edges: the escape is not over until the gate opens. */
    private void drawHeartbeat(Batch batch) {
        if (gate.open()) return;
        float beat = time % 1.1f;
        float pulse = Math.max(0, 1 - Math.abs(beat - .08f) * 12) + .7f * Math.max(0, 1 - Math.abs(beat - .3f) * 12);
        if (pulse <= 0) return;
        float sx = -stage.getRoot().getX(), sy = -stage.getRoot().getY(), sw = stage.getWidth(), sh = stage.getHeight();
        for (int i = 0; i < 4; i++) {
            float inset = i * 8, a = .07f * pulse * (4 - i) / 4f;
            fade(batch, sx, sy + inset, sw, 8, LED_RED, a);
            fade(batch, sx, sy + sh - inset - 8, sw, 8, LED_RED, a);
            fade(batch, sx + inset, sy, 8, sh, LED_RED, a);
            fade(batch, sx + sw - inset - 8, sy, 8, sh, LED_RED, a);
        }
    }

    private static float upperAngle(float position) { return 118 - 35 * position; }
    private static float lowerAngle(float position) { return -12 + 16 * position; }

    // ---------------------------------------------------------------- state → labels

    private void refresh() {
        if (gate.cleared() != seenCleared) {
            seenCleared = gate.cleared();
            lampTime = time;
        }
        progress.setText(content.text("KEY-UI-PROGRESS").replace("{0}", Integer.toString(gate.cleared()))
            .replace("{1}", Integer.toString(gate.catches())));
        if (gate.open()) show(content.text("KEY-UI-OPEN"), SUCCESS);
        else if (gate.upperAligned() && gate.lowerAligned()) show(content.text("KEY-UI-REST"), CREAM);
        else show(content.text("KEY-UI-AIM"), LAMPS[gate.cleared()]);
        keys.setVisible(!gate.open());
    }

    private void show(String text, Color color) {
        if (!status.textEquals(text)) status.setText(text);
        status.setColor(color);
    }

    private void fill(Batch batch, float x, float y, float width, float height, Color color) {
        bench.fill(batch, x, y, width, height, color);
    }

    private void fade(Batch batch, float x, float y, float width, float height, Color color, float alpha) {
        bench.fade(batch, x, y, width, height, color, alpha);
    }

    private void outline(Batch batch, float x, float y, float width, float height, Color color) {
        bench.outline(batch, x, y, width, height, color);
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
        bench.dispose();
    }
}
