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
    /** The stairs opening in hallway.png (source pixels, top-left origin). */
    private static final int STAIRS_X = 900, STAIRS_Y = 39, STAIRS_WIDTH = 480, STAIRS_HEIGHT = 361;
    private static final float SCENE_X = 80, SCENE_Y = 70, SCENE_WIDTH = 480, SCENE_HEIGHT = 330;
    /** Flame base line and the height the aim covers, inside the close-up. */
    private static final float BASE_Y = SCENE_Y + 28, AIM_HEIGHT = 220;
    private static final float FINISH_HOLD_SECONDS = .9f;

    private final FireExtinguish drill;
    private final StoryContent content;
    private final Stage stage = new Stage(new ExtendViewport(640, 480));
    private final Texture pixel, hallway, extinguisher;
    private final Animation<TextureRegion> flame;
    private final Label hint, progress;
    private float time, doneTime = -1;
    private boolean finishRequested;

    FireExtinguishView(GameAssets assets, BitmapFont font, StoryContent content, FireExtinguish drill) {
        this.drill = drill;
        this.content = content;
        hallway = assets.texture("map.story.hallway");
        extinguisher = assets.texture("prop.extinguisher");
        flame = assets.animation("fx.fire.large");
        if (hallway == null || extinguisher == null || flame == null)
            throw new IllegalArgumentException("Thiếu asset minigame dập lửa: map.story.hallway / prop.extinguisher / fx.fire.large");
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
        label(font, content.text("FIRE-UI-TITLE"), 28, 425, 400, 44, 1.2f, CREAM, Align.left);
        label(font, "Esc · Tạm dừng", 450, 427, 160, 40, .8f, BRASS, Align.right);
        hint = label(font, "", 34, 14, 572, 30, .85f, CREAM, Align.center);
        progress = label(font, "", 420, 400, 190, 28, .8f, BRASS, Align.right);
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
            float width = 150 * (.35f + .65f * strength), height = width * frame.getRegionHeight() / frame.getRegionWidth() * 1.3f;
            batch.setColor(Color.WHITE);
            batch.draw(frame, sceneX(drill.center(i)) - width / 2, BASE_Y - 6, width, height);
        }
        // Extinguisher beside the close-up (clear of the hint line), hose towards the aim.
        float bodyX = SCENE_X + SCENE_WIDTH + 12, bodyY = SCENE_Y - 50;
        batch.setColor(Color.WHITE);
        batch.draw(extinguisher, bodyX, bodyY, 30, 60);
        float hoseX = bodyX + 6, hoseY = bodyY + 54;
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
