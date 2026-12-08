package com.room304.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.room304.assets.GameAssets;
import com.room304.story.FireExtinguish;
import com.room304.story.StoryContent;

/**
 * Close-up of the burning stairs for C2-02 (and the C-04 escape) on the night bench: the hallway art with smoke
 * under the ceiling, a dashed line marking the base of the flames, a heat meter under each cluster, the extinguisher
 * in the corner with its safety pin, and a P·A·S·S tracker. Reads the drill model, never changes story state itself.
 */
final class FireExtinguishView implements Disposable {
    private static final Color CREAM = MiniGameBench.CREAM, BRASS = MiniGameBench.BRASS, BRASS_DIM = MiniGameBench.BRASS_DIM;
    private static final Color INSET = MiniGameBench.INSET, PANEL_EDGE = MiniGameBench.PANEL_EDGE, KEYCAP = MiniGameBench.KEYCAP;
    private static final Color ERROR = MiniGameBench.ERROR, SUCCESS = MiniGameBench.SUCCESS, LED_RED = MiniGameBench.LED_RED;
    private static final Color HOSE = Color.valueOf("2a2624"), HOSE_HI = Color.valueOf("4a4440"), PIN_RING = Color.valueOf("e8c04a");
    private static final Color HEAT = Color.valueOf("e66a1f"), HEAT_HOT = Color.valueOf("ffb347"), SMOKE = Color.valueOf("17110e");
    private static final Color POWDER = Color.valueOf("f4f1ea");
    /** The lower part of the stairs opening in hallway.png (source pixels, top-left origin), cropped to the bench. */
    private static final int STAIRS_X = 900, STAIRS_BOTTOM = 400, STAIRS_WIDTH = 480;
    private static final float SCENE_X = MiniGameBench.LEFT, SCENE_Y = 100, SCENE_WIDTH = MiniGameBench.WIDTH, SCENE_HEIGHT = 290;
    private static final int STAIRS_HEIGHT = Math.round(STAIRS_WIDTH * SCENE_HEIGHT / SCENE_WIDTH), STAIRS_Y = STAIRS_BOTTOM - STAIRS_HEIGHT;
    /** Screen pixels per unit of the original drill layout, which was tuned on a 330-unit-high close-up. */
    private static final float ZOOM = SCENE_WIDTH / STAIRS_WIDTH * 361 / 330f;
    /**
     * Header row shared with OxygenHud, which centres the breath bar on it: title, breath and flames left read as
     * one strip over the drill.
     */
    static final float BAR_Y = 434, BAR_HEIGHT = 30;
    /** Flame base line and the height the aim covers, inside the close-up. */
    private static final float BASE_Y = SCENE_Y + 28 * ZOOM, AIM_HEIGHT = SCENE_Y + SCENE_HEIGHT - 16 - BASE_Y;
    private static final float FLAME_WIDTH = 170 * ZOOM, EXTINGUISHER_SCALE = 1.25f;
    private static final float FINISH_HOLD_SECONDS = .9f;

    private final FireExtinguish drill;
    private final StoryContent content;
    private final Stage stage = new Stage(new ExtendViewport(640, 480));
    private final MiniGameBench bench = new MiniGameBench(stage);
    private final Texture hallway, extinguisher;
    private final Animation<TextureRegion> flame;
    private final TextureRegion[] smoke;
    private final Label status, progress;
    private final Label[] passLetters = new Label[4];
    private final MiniGameBench.KeyRow pinKeys, aimKeys, pauseKeys;
    private final Color ember = new Color();
    private float time, doneTime = -1;
    private boolean finishRequested;

    FireExtinguishView(GameAssets assets, BitmapFont font, StoryContent content, FireExtinguish drill) {
        this.drill = drill;
        this.content = content;
        hallway = assets.texture("map.story.hallway");
        extinguisher = assets.texture("prop.extinguisher");
        flame = assets.animation("fx.fire.large");
        Animation<TextureRegion> puffs = assets.animation("fx.smoke");
        if (hallway == null || extinguisher == null || flame == null || puffs == null) {
            bench.dispose();
            stage.dispose();
            throw new IllegalArgumentException("Thiếu asset minigame dập lửa: map.story.hallway / prop.extinguisher / fx.fire.large / fx.smoke");
        }
        smoke = puffs.getKeyFrames();

        Actor board = new Actor() {
            @Override public void draw(Batch batch, float parentAlpha) { drawBoard(batch); }
        };
        board.setName("fire-extinguish-board");
        board.setTouchable(Touchable.disabled);
        stage.addActor(board);
        bench.label(font, content.text("FIRE-UI-TITLE"), MiniGameBench.LEFT, 403, 330, 40, 1.22f, CREAM, Align.left);
        progress = bench.label(font, "", 440, 440, 148, 22, .72f, BRASS, Align.right);
        status = bench.label(font, "", MiniGameBench.LEFT + 14, 52, 522, 36, .86f, CREAM, Align.center);
        String[] letters = {"P", "A", "S", "S"};
        for (int i = 0; i < letters.length; i++)
            passLetters[i] = bench.label(font, letters[i], passX(i) + 4, 61, 18, 18, .78f, CREAM, Align.center);
        pauseKeys = bench.keyRow(font, "Esc Tạm dừng", 0, 22, 140, .66f).alignRight(588);
        float keysWidth = pauseKeys.left() - MiniGameBench.LEFT - 16;
        pinKeys = bench.keyRow(font, content.text("FIRE-UI-PIN"), MiniGameBench.LEFT, 22, keysWidth, .66f);
        aimKeys = bench.keyRow(font, content.text("FIRE-UI-AIM"), MiniGameBench.LEFT, 22, keysWidth, .66f);
    }

    // ---------------------------------------------------------------- board

    private void drawBoard(Batch batch) {
        bench.backdrop(batch);
        bench.panel(batch, drill.missed() ? .45f + .3f * MathUtils.sin(time * 12) : 0);
        bench.led(batch, time, drill.complete() ? SUCCESS : LED_RED, !drill.complete() && drill.spraying());
        drawScene(batch);
        bench.statusStrip(batch, status);
        if (status.getText().isEmpty()) drawPassTracker(batch);
        pinKeys.drawCaps(batch);
        aimKeys.drawCaps(batch);
        pauseKeys.drawCaps(batch);
        bench.atmosphere(batch, time);
    }

    private void drawScene(Batch batch) {
        batch.setColor(Color.WHITE);
        batch.draw(hallway, SCENE_X, SCENE_Y, SCENE_WIDTH, SCENE_HEIGHT, STAIRS_X, STAIRS_Y, STAIRS_WIDTH, STAIRS_HEIGHT, false, false);
        float heat = drill.burning() / (float) drill.flames();
        // Warm cast while anything still burns, strongest near the floor; smoke banks under the ceiling.
        for (int band = 0; band < 6; band++) {
            float h = SCENE_HEIGHT / 6;
            fade(batch, SCENE_X, SCENE_Y + band * h, SCENE_WIDTH, h + 1, HEAT, (.30f - band * .04f) * heat);
        }
        for (int band = 0; band < 5; band++)
            fade(batch, SCENE_X, SCENE_Y + SCENE_HEIGHT - (band + 1) * 12, SCENE_WIDTH, 12, SMOKE, (.55f - band * .1f) * Math.max(heat, .3f));

        drawBaseLine(batch);
        for (int i = 0; i < drill.flames(); i++) {
            float strength = drill.intensity(i);
            if (strength <= 0) continue;
            TextureRegion frame = flame.getKeyFrame(time + i * .23f, true);
            float width = FLAME_WIDTH * (.35f + .65f * strength), height = width * frame.getRegionHeight() / frame.getRegionWidth() * 1.35f;
            batch.setColor(Color.WHITE);
            batch.draw(frame, sceneX(drill.center(i)) - width / 2, BASE_Y - 6, width, height);
        }
        drawSmokeAndEmbers(batch);
        drawHeatMeters(batch);
        drawTargetRing(batch);
        drawExtinguisherAndSpray(batch);
        if (drill.complete()) fade(batch, SCENE_X, SCENE_Y, SCENE_WIDTH, SCENE_HEIGHT, SUCCESS, .1f * (1 - MathUtils.clamp((time - doneTime) / .8f, 0, 1)));
        bench.outline(batch, SCENE_X, SCENE_Y, SCENE_WIDTH, SCENE_HEIGHT, PANEL_EDGE);
    }

    /** Dashed line with end arrows at the top of the base band: below it the powder puts flames out. */
    private void drawBaseLine(Batch batch) {
        if (drill.complete()) return;
        float top = BASE_Y + AIM_HEIGHT * FireExtinguish.BASE_HEIGHT;
        boolean low = drill.nozzleY() <= FireExtinguish.BASE_HEIGHT && drill.step() == FireExtinguish.Step.SPRAY;
        fade(batch, SCENE_X, BASE_Y, SCENE_WIDTH, top - BASE_Y, low ? SUCCESS : CREAM, low ? .07f : .04f);
        Color dash = low ? SUCCESS : BRASS;
        float offset = (time * 18) % 16;
        for (float x = SCENE_X + 22 + offset; x < SCENE_X + SCENE_WIDTH - 22; x += 16) fade(batch, x, top, 8, 2, dash, .8f);
        for (int side = 0; side < 2; side++) {
            float ax = side == 0 ? SCENE_X + 8 : SCENE_X + SCENE_WIDTH - 16;
            fill(batch, ax, top - 6, 8, 2, dash);
            fill(batch, ax + 2, top - 8, 4, 2, dash);
            fill(batch, ax + 3, top - 10, 2, 2, dash);
            fill(batch, ax + 3, top - 4, 2, 6, dash);
        }
    }

    /**
     * Smoke rolls up from every flame that still burns (and lingers a little as it dies), embers float above it.
     * Positions come from time alone, so nothing is stored or allocated per frame.
     */
    private void drawSmokeAndEmbers(Batch batch) {
        for (int i = 0; i < drill.flames(); i++) {
            float strength = drill.intensity(i);
            float smokeLeft = Math.max(strength, .35f * (1 - Math.min(1, time - doneTimeOr(time))));
            if (smokeLeft <= 0) continue;
            float baseX = sceneX(drill.center(i)), top = BASE_Y + 110 * ZOOM * (.4f + .6f * strength);
            for (int k = 0; k < 5; k++) {
                float t = (time * .25f + k / 5f + i * .31f) % 1f;
                float size = 42 * ZOOM * (.7f + 1.4f * t);
                float x = baseX + MathUtils.sin(i * 2.3f + k * 1.9f) * 26 * ZOOM + 18 * t;
                float y = Math.min(top + 130 * ZOOM * t, SCENE_Y + SCENE_HEIGHT - size / 2);
                batch.setColor(.2f, .16f, .15f, .5f * MathUtils.sin(MathUtils.PI * t) * smokeLeft);
                batch.draw(smoke[(k + i) % smoke.length], x - size / 2, y - size / 2, size, size);
            }
            if (strength <= 0) continue;
            for (int k = 0; k < 8; k++) {
                float t = (time * (.45f + .08f * (k % 3)) + k / 8f + i * .17f) % 1f;
                float x = baseX + MathUtils.sin(i * 3.1f + k * 1.3f) * 60 * strength + MathUtils.sin(time * 3 + k) * 5;
                float y = BASE_Y + 30 + (SCENE_HEIGHT - 60) * t;
                fill(batch, x, y, 3, 3, ember.set(1, .55f + .35f * (1 - t), .18f, (1 - t) * .9f * strength));
            }
        }
        batch.setColor(Color.WHITE);
    }

    /** A small segmented heat meter under each cluster: it empties as the powder smothers that base. */
    private void drawHeatMeters(Batch batch) {
        for (int i = 0; i < drill.flames(); i++) {
            float strength = drill.intensity(i), cx = sceneX(drill.center(i));
            float x = cx - 33, y = SCENE_Y + 6;
            fill(batch, x - 2, y - 2, 70, 10, INSET);
            int lit = MathUtils.ceil(strength * 8);
            for (int s = 0; s < 8; s++) {
                Color c = strength <= 0 ? SUCCESS : s >= 6 ? HEAT_HOT : HEAT;
                fade(batch, x + s * 8.5f, y, 7, 6, c, strength <= 0 ? .8f : s < lit ? 1 : .15f);
            }
        }
    }

    /** Brackets around the cluster the nozzle reaches; green while the spray lands on its base. */
    private void drawTargetRing(Batch batch) {
        if (drill.step() != FireExtinguish.Step.SPRAY) return;
        int target = drill.target();
        if (target < 0) return;
        boolean hitting = drill.spraying() && !drill.missed();
        Color color = hitting ? SUCCESS : drill.missed() ? ERROR : BRASS;
        float cx = sceneX(drill.center(target)), w = FireExtinguish.REACH * 2 * SCENE_WIDTH + 30;
        float x = cx - w / 2, y = BASE_Y - 10, h = AIM_HEIGHT * FireExtinguish.BASE_HEIGHT + 20, l = 10;
        fill(batch, x, y, l, 2, color);
        fill(batch, x, y, 2, l, color);
        fill(batch, x + w - l, y, l, 2, color);
        fill(batch, x + w - 2, y, 2, l, color);
        fill(batch, x, y + h - 2, l, 2, color);
        fill(batch, x, y + h - l, 2, l, color);
        fill(batch, x + w - l, y + h - 2, l, 2, color);
        fill(batch, x + w - 2, y + h - l, 2, l, color);
    }

    private void drawExtinguisherAndSpray(Batch batch) {
        float bodyW = extinguisher.getWidth() * EXTINGUISHER_SCALE, bodyH = extinguisher.getHeight() * EXTINGUISHER_SCALE;
        float bodyX = SCENE_X + SCENE_WIDTH - bodyW - 8, bodyY = SCENE_Y + 4;
        // A dark pool under it so it reads as being in front of the stairs.
        fade(batch, bodyX - 6, bodyY - 2, bodyW + 12, 8, Color.BLACK, .5f);
        batch.setColor(Color.WHITE);
        batch.draw(extinguisher, bodyX, bodyY, bodyW, bodyH);
        // The hoseless art has its valve outlet at the upper left (prop.extinguisher, game/tools/import-fire-props.py).
        float hoseX = bodyX + 4 * EXTINGUISHER_SCALE, hoseY = bodyY + bodyH - 12 * EXTINGUISHER_SCALE;
        if (drill.step() == FireExtinguish.Step.PULL_PIN) {
            // Safety pin through the handle, with a ring that swings gently.
            float swing = MathUtils.sin(time * 3) * 1.5f;
            float px = bodyX + bodyW / 2 + 2, py = bodyY + bodyH - 10;
            fill(batch, px - 8, py, 16, 2, CREAM);
            fill(batch, px + 8 + swing, py - 6, 8, 2, PIN_RING);
            fill(batch, px + 8 + swing, py + 4, 8, 2, PIN_RING);
            fill(batch, px + 8 + swing, py - 6, 2, 12, PIN_RING);
            fill(batch, px + 14 + swing, py - 6, 2, 12, PIN_RING);
            float pulse = .3f + .3f * (MathUtils.sin(time * 5) + 1) / 2;
            fade(batch, px - 12, py - 10, 34, 22, PIN_RING, pulse * .35f);
        }
        float aimX = sceneX(drill.nozzleX()), aimY = BASE_Y + drill.nozzleY() * AIM_HEIGHT;
        float nozzleX = MathUtils.lerp(hoseX, aimX, .35f), nozzleY = MathUtils.lerp(hoseY, aimY, .35f);
        float midX = (hoseX + nozzleX) / 2, midY = Math.min(hoseY, nozzleY) - 18;
        line(batch, hoseX, hoseY, midX, midY, 5, INSET);
        line(batch, midX, midY, nozzleX, nozzleY, 5, INSET);
        line(batch, hoseX, hoseY, midX, midY, 3, HOSE);
        line(batch, midX, midY, nozzleX, nozzleY, 3, HOSE);
        line(batch, hoseX, hoseY + 1, midX, midY + 1, 1, HOSE_HI);
        float angle = MathUtils.atan2(aimY - nozzleY, aimX - nozzleX) * MathUtils.radiansToDegrees;
        bench.stroke(batch, nozzleX, nozzleY, angle, 12, 7, INSET);
        bench.stroke(batch, nozzleX, nozzleY, angle, 11, 5, HOSE_HI);
        if (drill.spraying()) {
            // A widening cone of powder from the nozzle to the aim point, and a cloud where it lands.
            for (int k = 0; k < 18; k++) {
                float t = ((time * 2.2f + k / 18f) % 1f);
                float x = MathUtils.lerp(nozzleX, aimX, t) + MathUtils.sin(time * 5 + k) * 8 * t;
                float y = MathUtils.lerp(nozzleY, aimY, t) + MathUtils.cos(time * 4 + k) * 6 * t;
                float size = 3 + 11 * t;
                fade(batch, x - size / 2, y - size / 2, size, size, POWDER, .6f * (1 - t * .6f));
            }
            if (!drill.missed()) for (int k = 0; k < 6; k++) {
                float t = (time * 1.6f + k / 6f) % 1f, r = 8 + 26 * t;
                fade(batch, aimX - r + MathUtils.sin(k * 2.1f) * 10, aimY - r * .4f, 2 * r, r * .8f, POWDER, .22f * (1 - t));
            }
        }
        drawReticle(batch, aimX, aimY);
    }

    private void drawReticle(Batch batch, float x, float y) {
        Color mark = drill.step() == FireExtinguish.Step.PULL_PIN ? BRASS_DIM : drill.missed() ? ERROR
            : drill.nozzleY() <= FireExtinguish.BASE_HEIGHT && drill.target() >= 0 ? SUCCESS : CREAM;
        fill(batch, x - 11, y - 1, 7, 3, INSET);
        fill(batch, x + 5, y - 1, 7, 3, INSET);
        fill(batch, x - 10, y, 6, 1, mark);
        fill(batch, x + 5, y, 6, 1, mark);
        fill(batch, x - 1, y - 11, 3, 7, INSET);
        fill(batch, x - 1, y + 5, 3, 7, INSET);
        fill(batch, x, y - 10, 1, 6, mark);
        fill(batch, x, y + 5, 1, 6, mark);
        fill(batch, x - 1, y - 1, 2, 2, mark);
    }

    /** P·A·S·S: pin pulled, aimed at the base, squeezing, sweeping until every cluster is out. */
    private void drawPassTracker(Batch batch) {
        boolean pin = drill.step() != FireExtinguish.Step.PULL_PIN;
        boolean[] done = {
            pin,
            pin && drill.nozzleY() <= FireExtinguish.BASE_HEIGHT,
            pin && drill.spraying(),
            drill.complete()
        };
        for (int i = 0; i < done.length; i++) {
            float x = passX(i);
            fill(batch, x, 58, 26, 24, INSET);
            fill(batch, x + 1, 59, 24, 22, done[i] ? KEYCAP : INSET);
            bench.outline(batch, x, 58, 26, 24, done[i] ? SUCCESS : PANEL_EDGE);
            passLetters[i].setColor(done[i] ? SUCCESS : BRASS_DIM);
            if (i < done.length - 1) for (float dx = x + 30; dx < passX(i + 1) - 4; dx += 6) fill(batch, dx, 69, 3, 2, done[i] ? SUCCESS : PANEL_EDGE);
        }
        // The last step counts clusters out as three small flames turning green.
        for (int i = 0; i < drill.flames(); i++) {
            float x = passX(3) + 36 + i * 14;
            Color c = drill.intensity(i) <= 0 ? SUCCESS : HEAT;
            fill(batch, x + 2, 62, 6, 8, c);
            fill(batch, x + 3, 70, 4, 3, c);
            fill(batch, x + 4, 73, 2, 2, c);
        }
    }

    private static float passX(int step) { return 157 + step * 74; }

    private float doneTimeOr(float fallback) { return doneTime < 0 ? fallback : doneTime; }

    private static float sceneX(float fraction) { return SCENE_X + fraction * SCENE_WIDTH; }

    private void line(Batch batch, float x1, float y1, float x2, float y2, float width, Color color) {
        float length = (float) Math.hypot(x2 - x1, y2 - y1);
        float angle = MathUtils.atan2(y2 - y1, x2 - x1) * MathUtils.radiansToDegrees;
        bench.stroke(batch, x1, y1, angle, length, width, color);
    }

    private void fill(Batch batch, float x, float y, float width, float height, Color color) {
        bench.fill(batch, x, y, width, height, color);
    }

    private void fade(Batch batch, float x, float y, float width, float height, Color color, float alpha) {
        bench.fade(batch, x, y, width, height, color, alpha);
    }

    // ---------------------------------------------------------------- state → labels

    private void refresh() {
        if (drill.complete()) show(content.text("FIRE-UI-DONE"), SUCCESS);
        else if (drill.missed()) show(content.text("FIRE-UI-MISS"), ERROR);
        else show("", CREAM);
        boolean tracker = status.getText().isEmpty();
        for (Label letter : passLetters) letter.setVisible(tracker);
        pinKeys.setVisible(drill.step() == FireExtinguish.Step.PULL_PIN);
        aimKeys.setVisible(drill.step() == FireExtinguish.Step.SPRAY);
        progress.setText(drill.complete() ? "" : "Còn " + drill.burning() + "/" + drill.flames() + " đám lửa");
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
        if (drill.complete()) {
            if (doneTime < 0) doneTime = time;
            // Hold the quiet stairs a moment before the scene continues.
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
