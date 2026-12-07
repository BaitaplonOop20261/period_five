package com.room304.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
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
import com.room304.ui.UiFont;

/** Close-up of the burning stairs for C2-02; reads the drill model, never changes story state itself. */
final class FireExtinguishView implements Disposable {
    private static final Color DARK = Color.valueOf("1a1412");
    private static final Color CREAM = Color.valueOf("f1e8d5");
    private static final Color BRASS = Color.valueOf("c8a673");
    private static final Color ERROR = Color.valueOf("ec8979");
    private static final Color SUCCESS = Color.valueOf("c2d19e");
    private static final Color HOSE = Color.valueOf("2a2624");
    private static final Color PANEL = Color.valueOf("231b17"), BRASS_DIM = Color.valueOf("6b5a40");
    /** The stairs opening in hallway.png (source pixels, top-left origin). */
    private static final int STAIRS_X = 900, STAIRS_Y = 39, STAIRS_WIDTH = 480, STAIRS_HEIGHT = 361;
    /** The close-up keeps the source aspect and fills the space between the top bar and the hint line. */
    private static final float SCENE_HEIGHT = 384, SCENE_WIDTH = SCENE_HEIGHT * STAIRS_WIDTH / STAIRS_HEIGHT;
    private static final float SCENE_X = (640 - SCENE_WIDTH) / 2, SCENE_Y = 44, ZOOM = SCENE_HEIGHT / 330f;
    /** Top bar over the close-up: title left, breath in the middle (OxygenHud), flames left on the right. */
    static final float BAR_Y = SCENE_Y + SCENE_HEIGHT + 6, BAR_HEIGHT = 30;
    /** Flame base line and the height the aim covers, inside the close-up. */
    private static final float BASE_Y = SCENE_Y + 28 * ZOOM, AIM_HEIGHT = 220 * ZOOM;
    private static final float FINISH_HOLD_SECONDS = .9f;

    private final FireExtinguish drill;
    private final StoryContent content;
    private final Stage stage = new Stage(new ExtendViewport(640, 480));
    private final Texture pixel, hallway, extinguisher;
    private final Animation<TextureRegion> flame;
    private final TextureRegion[] smoke;
    private final Label hint, progress;
    private float time, doneTime = -1;
    private final Color ember = new Color();
    private boolean finishRequested;

    FireExtinguishView(GameAssets assets, BitmapFont font, StoryContent content, FireExtinguish drill) {
        this.drill = drill;
        this.content = content;
        hallway = assets.texture("map.story.hallway");
        extinguisher = assets.texture("prop.extinguisher");
        flame = assets.animation("fx.fire.large");
        Animation<TextureRegion> puffs = assets.animation("fx.smoke");
        if (hallway == null || extinguisher == null || flame == null || puffs == null)
            throw new IllegalArgumentException("Thiếu asset minigame dập lửa: map.story.hallway / prop.extinguisher / fx.fire.large / fx.smoke");
        smoke = puffs.getKeyFrames();
        Pixmap white = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        white.setColor(Color.WHITE);
        white.fill();
        pixel = new Texture(white);
        white.dispose();

        Actor board = new Actor() {
            @Override public void draw(Batch batch, float parentAlpha) { drawBoard(batch); }
        };
        board.setName("fire-extinguish-board");
        board.setTouchable(Touchable.disabled);
        stage.addActor(board);
        label(font, content.text("FIRE-UI-TITLE"), SCENE_X + 10, BAR_Y, 170, BAR_HEIGHT, .95f, CREAM, Align.left);
        progress = label(font, "", SCENE_X + SCENE_WIDTH - 150, BAR_Y, 140, BAR_HEIGHT, .8f, BRASS, Align.right);
        hint = label(font, "", SCENE_X, 8, SCENE_WIDTH - 110, 30, .85f, CREAM, Align.center);
        label(font, "Esc · Tạm dừng", SCENE_X + SCENE_WIDTH - 110, 8, 110, 30, .75f, BRASS, Align.right);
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
        // Frame and top bar in the dialogue box style: dark panel, brass rule.
        fill(batch, SCENE_X - 4, SCENE_Y - 4, SCENE_WIDTH + 8, BAR_Y + BAR_HEIGHT - SCENE_Y + 8, PANEL);
        fill(batch, SCENE_X - 4, SCENE_Y - 4, SCENE_WIDTH + 8, 1, BRASS);
        fill(batch, SCENE_X - 4, BAR_Y + BAR_HEIGHT + 3, SCENE_WIDTH + 8, 1, BRASS);
        fill(batch, SCENE_X - 4, SCENE_Y - 4, 1, BAR_Y + BAR_HEIGHT - SCENE_Y + 8, BRASS);
        fill(batch, SCENE_X + SCENE_WIDTH + 3, SCENE_Y - 4, 1, BAR_Y + BAR_HEIGHT - SCENE_Y + 8, BRASS);
        fill(batch, SCENE_X, BAR_Y - 3, SCENE_WIDTH, 1, BRASS_DIM);
        batch.setColor(Color.WHITE);
        batch.draw(hallway, SCENE_X, SCENE_Y, SCENE_WIDTH, SCENE_HEIGHT, STAIRS_X, STAIRS_Y, STAIRS_WIDTH, STAIRS_HEIGHT, false, false);
        // Warm cast over the stairs while anything still burns.
        float heat = drill.burning() / (float) FireExtinguish.FLAMES;
        fill(batch, SCENE_X, SCENE_Y, SCENE_WIDTH, SCENE_HEIGHT, new Color(.9f, .35f, .08f, .22f * heat));
        // The band where spraying works: the base of the flames.
        fill(batch, SCENE_X, BASE_Y, SCENE_WIDTH, AIM_HEIGHT * FireExtinguish.BASE_HEIGHT, new Color(1, 1, 1, .06f));
        for (int i = 0; i < FireExtinguish.FLAMES; i++) {
            float strength = drill.intensity(i);
            if (strength <= 0) continue;
            TextureRegion frame = flame.getKeyFrame(time + i * .23f, true);
            float width = 190 * ZOOM * (.35f + .65f * strength), height = width * frame.getRegionHeight() / frame.getRegionWidth() * 1.35f;
            batch.setColor(Color.WHITE);
            batch.draw(frame, sceneX(drill.center(i)) - width / 2, BASE_Y - 6, width, height);
        }
        drawSmokeAndEmbers(batch);
        // Extinguisher just outside the frame's lower right (clear of the hint line), hose from its valve towards the aim.
        float bodyX = SCENE_X + SCENE_WIDTH + 8, bodyY = SCENE_Y;
        batch.setColor(Color.WHITE);
        batch.draw(extinguisher, bodyX, bodyY, extinguisher.getWidth(), extinguisher.getHeight());
        // The hoseless art has its valve outlet at the upper left (prop.extinguisher, game/tools/import-fire-props.py).
        float hoseX = bodyX + 4, hoseY = bodyY + extinguisher.getHeight() - 12;
        float aimX = sceneX(drill.nozzleX()), aimY = BASE_Y + drill.nozzleY() * AIM_HEIGHT;
        float nozzleX = MathUtils.lerp(hoseX, aimX, .35f), nozzleY = MathUtils.lerp(hoseY, aimY, .35f);
        line(batch, hoseX, hoseY, nozzleX, nozzleY, 3, HOSE);
        if (drill.spraying()) {
            // A soft cone of powder from the nozzle to the aim point; slow drift, no flashing.
            for (int k = 0; k < 14; k++) {
                float t = ((time * 2.2f + k / 14f) % 1f);
                float x = MathUtils.lerp(nozzleX, aimX, t) + MathUtils.sin(time * 5 + k) * 6 * t;
                float y = MathUtils.lerp(nozzleY, aimY, t) + MathUtils.cos(time * 4 + k) * 5 * t;
                float size = 3 + 9 * t;
                fill(batch, x - size / 2, y - size / 2, size, size, new Color(1, 1, 1, .55f * (1 - t * .6f)));
            }
        }
        // Aim marker.
        Color mark = drill.step() == FireExtinguish.Step.PULL_PIN ? BRASS : drill.missed() ? ERROR : CREAM;
        fill(batch, aimX - 9, aimY - 1, 7, 2, mark);
        fill(batch, aimX + 2, aimY - 1, 7, 2, mark);
        fill(batch, aimX - 1, aimY - 9, 2, 7, mark);
        fill(batch, aimX - 1, aimY + 2, 2, 7, mark);
        batch.setColor(Color.WHITE);
    }

    /**
     * Smoke rolls up from every flame that still burns (and lingers a little as it dies), embers float above it.
     * Positions come from time alone, so nothing is stored or allocated per frame.
     */
    private void drawSmokeAndEmbers(Batch batch) {
        for (int i = 0; i < FireExtinguish.FLAMES; i++) {
            float strength = drill.intensity(i);
            float smokeLeft = Math.max(strength, .35f * (1 - Math.min(1, time - doneTimeOr(time))));
            if (smokeLeft <= 0) continue;
            float baseX = sceneX(drill.center(i)), top = BASE_Y + 120 * ZOOM * (.4f + .6f * strength);
            for (int k = 0; k < 5; k++) {
                float t = (time * .25f + k / 5f + i * .31f) % 1f;
                float size = 46 * ZOOM * (.7f + 1.4f * t);
                float x = baseX + MathUtils.sin(i * 2.3f + k * 1.9f) * 26 * ZOOM + 18 * t, y = top + 150 * ZOOM * t;
                batch.setColor(.24f, .2f, .19f, .5f * MathUtils.sin(MathUtils.PI * t) * smokeLeft);
                batch.draw(smoke[(k + i) % smoke.length], x - size / 2, y - size / 2, size, size);
            }
            if (strength <= 0) continue;
            for (int k = 0; k < 8; k++) {
                float t = (time * (.45f + .08f * (k % 3)) + k / 8f + i * .17f) % 1f;
                float x = baseX + MathUtils.sin(i * 3.1f + k * 1.3f) * 60 * strength + MathUtils.sin(time * 3 + k) * 5;
                float y = BASE_Y + 30 + 230 * ZOOM * t;
                fill(batch, x, y, 3, 3, ember.set(1, .55f + .35f * (1 - t), .18f, (1 - t) * .9f * strength));
            }
        }
        batch.setColor(Color.WHITE);
    }

    private float doneTimeOr(float fallback) { return doneTime < 0 ? fallback : doneTime; }

    private static float sceneX(float fraction) { return SCENE_X + fraction * SCENE_WIDTH; }

    private void line(Batch batch, float x1, float y1, float x2, float y2, float width, Color color) {
        float length = (float) Math.hypot(x2 - x1, y2 - y1);
        float angle = MathUtils.atan2(y2 - y1, x2 - x1) * MathUtils.radiansToDegrees;
        batch.setColor(color);
        batch.draw(pixel, x1, y1 - width / 2, 0, width / 2, length, width, 1, 1, angle, 0, 0, 1, 1, false, false);
    }

    private void fill(Batch batch, float x, float y, float width, float height, Color color) {
        batch.setColor(color);
        batch.draw(pixel, x, y, width, height);
    }

    private void refresh() {
        hint.setColor(CREAM);
        switch (drill.step()) {
            case PULL_PIN -> hint.setText(content.text("FIRE-UI-PIN"));
            case SPRAY -> {
                if (drill.missed()) { hint.setText(content.text("FIRE-UI-MISS")); hint.setColor(ERROR); }
                else hint.setText(content.text("FIRE-UI-AIM"));
            }
            case COMPLETE -> { hint.setText(content.text("FIRE-UI-DONE")); hint.setColor(SUCCESS); }
        }
        progress.setText(drill.complete() ? "" : "Còn " + drill.burning() + "/" + FireExtinguish.FLAMES + " đám lửa");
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
        pixel.dispose();
    }
}
