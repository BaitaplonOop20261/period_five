package com.room304.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.room304.assets.GameAssets;
import com.room304.story.StorySession;
import java.util.Objects;
import java.util.Set;

/**
 * C-05 outside the gate: the burning school, Nga's silhouette in window 304 for one beat, and the black ending
 * card. The cut back into the burning 304 (E08-E10) is the world view itself.
 * The fire itself is painted into the facade; this view only animates it: the windows' light flickers, embers
 * rise from the roof and a thin smoke drifts left. Presentation only; borrows the facade texture, batch and
 * shapes, so it owns nothing to dispose.
 */
public final class EndingCEpilogueView {
    // ui/school-burning.png: ui/menu.png repainted on fire (game/tools/draw-school-burning.py), same size and window.
    private static final String FACADE = "background.school.burning";
    private static final String SILHOUETTE_LINE = "C-05-MAIN-E07";
    private static final Set<String> FACADE_LINES = Set.of("C-05-MAIN-E01", "C-05-MAIN-D02", "C-05-MAIN-D03",
        "C-05-MAIN-D04", "C-05-MAIN-D05", "C-05-MAIN-D06", SILHOUETTE_LINE);
    private static final Set<String> CARD_LINES = Set.of("C-05-MAIN-TXT11", "C-05-MAIN-TXT12");
    // Source pixels of the painting (top-left origin), the same window 304 as ending B's facade.
    private static final float PAINTING_LEFT = 560;
    private static final float[] WINDOW = {1417, 298, 1489, 289, 1489, 362, 1419, 369};
    private static final float WINDOW_CENTER_X = 1453, WINDOW_CENTER_Y = 330;
    private static final float SILHOUETTE_IN = .8f, SILHOUETTE_HOLD = 1.4f, SILHOUETTE_OUT = .9f;
    /** Burning windows in the painting: centre x, centre y, radius of their light (source pixels). 304 first. */
    private static final float[] FIRES = {
        1453, 330, 70,  1251, 359, 58,  1645, 295, 44,  1067, 385, 36,  867, 415, 38,  711, 430, 30,
        1470, 514, 56,  1252, 530, 52,  1042, 541, 50,  867, 553, 38,  1470, 686, 52,  1252, 681, 48,
        1042, 686, 46,  867, 691, 36,
    };
    /** Where embers leave the roof: x range and the roof line's y at both ends (it rises to the right). */
    private static final float ROOF_LEFT = 640, ROOF_RIGHT = 1672, ROOF_Y_LEFT = 360, ROOF_Y_RIGHT = 150;
    private static final int EMBERS = 48, SMOKE = 7;

    private final Texture facade;
    private String line;
    private float lineTime, time;
    private float srcX, srcY, srcW, srcH;
    private final float[] window = new float[WINDOW.length];
    // Embers and smoke puffs live in source pixels, so they stay on the painting whatever the crop.
    private final float[] emberX = new float[EMBERS], emberY = new float[EMBERS], emberLife = new float[EMBERS],
        emberAge = new float[EMBERS], emberSeed = new float[EMBERS];
    private final float[] smokeX = new float[SMOKE], smokeY = new float[SMOKE], smokeR = new float[SMOKE];

    public EndingCEpilogueView(GameAssets assets) {
        facade = Objects.requireNonNull(assets.texture(FACADE), FACADE);
        for (int i = 0; i < EMBERS; i++) {
            spawnEmber(i);
            emberAge[i] = MathUtils.random(emberLife[i]); // start mid-flight, not all at the roof
        }
        for (int i = 0; i < SMOKE; i++) {
            smokeX[i] = MathUtils.random(PAINTING_LEFT, facade.getWidth() + 200f);
            smokeY[i] = MathUtils.random(40f, 330f);
            smokeR[i] = MathUtils.random(90f, 170f);
        }
    }

    public void update(StorySession session, float delta) {
        String current = session.dialogue().isActive() ? session.dialogue().getLine().getId() : null;
        time += delta;
        if (showingFacade()) animate(delta);
        if (Objects.equals(current, line)) { lineTime += delta; return; }
        line = current;
        lineTime = 0;
    }

    public boolean active() { return showingFacade() || showingCard(); }
    public boolean showingFacade() { return line != null && FACADE_LINES.contains(line); }
    public boolean showingCard() { return line != null && CARD_LINES.contains(line); }
    /** Nga at the burning window during E07: fades in, holds a beat, then turns away. */
    public float silhouette() {
        if (!SILHOUETTE_LINE.equals(line)) return 0;
        if (lineTime < SILHOUETTE_IN) return lineTime / SILHOUETTE_IN;
        return 1 - MathUtils.clamp((lineTime - SILHOUETTE_IN - SILHOUETTE_HOLD) / SILHOUETTE_OUT, 0, 1);
    }

    public void draw(Viewport viewport, ShapeRenderer shapes, Batch batch) {
        if (!active()) return;
        viewport.apply();
        float width = viewport.getWorldWidth(), height = viewport.getWorldHeight();
        float left = (640 - width) / 2, bottom = (480 - height) / 2;
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        if (showingCard()) {
            shapes.begin(ShapeRenderer.ShapeType.Filled);
            shapes.setColor(0, 0, 0, 1);
            shapes.rect(left, bottom, width, height);
            shapes.end();
            Gdx.gl.glDisable(GL20.GL_BLEND);
            return;
        }
        cover(width / height);
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        batch.draw(facade, left, bottom, width, height, (int) srcX, (int) srcY, (int) srcW, (int) srcH, false, false);
        batch.end();
        float scale = width / srcW;
        for (int i = 0; i < WINDOW.length; i += 2) {
            window[i] = toWorldX(WINDOW[i], left, width);
            window[i + 1] = toWorldY(WINDOW[i + 1], bottom, height);
        }
        // SpriteBatch.end() turns blending off: enable it only now, for the translucent smoke and firelight.
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        // Thin smoke drifting over the painted plumes.
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        for (int i = 0; i < SMOKE; i++) {
            shapes.setColor(.06f, .04f, .04f, .16f);
            shapes.circle(toWorldX(smokeX[i], left, width), toWorldY(smokeY[i], bottom, height), smokeR[i] * scale, 24);
        }
        shapes.flush();
        // Firelight: each window breathes on its own rhythm, added on top so the paint glows.
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        for (int i = 0; i < FIRES.length; i += 3) {
            float phase = i * 1.7f;
            float flicker = .55f + .25f * MathUtils.sin(time * 8.1f + phase) + .2f * MathUtils.sin(time * 19.3f + phase * 2.3f);
            float cx = toWorldX(FIRES[i], left, width), cy = toWorldY(FIRES[i + 1], bottom, height), r = FIRES[i + 2] * scale;
            shapes.setColor(1f, .45f, .12f, .10f * flicker);
            shapes.circle(cx, cy, r, 24);
            shapes.setColor(1f, .62f, .2f, .12f * flicker);
            shapes.circle(cx, cy, r * .5f, 20);
        }
        // Embers: bright pixels that rise, sway and fade.
        float px = Math.max(1.5f, 3 * scale);
        for (int i = 0; i < EMBERS; i++) {
            float t = emberAge[i] / emberLife[i];
            float glow = (1 - t) * (.6f + .4f * MathUtils.sin(time * 14 + emberSeed[i] * 6));
            shapes.setColor(1f, .55f + .35f * emberSeed[i], .15f, glow);
            shapes.rect(toWorldX(emberX[i], left, width), toWorldY(emberY[i], bottom, height), px, px);
        }
        shapes.flush();
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        float shadow = silhouette();
        if (shadow > 0) {
            // A girl's dark shape against the burning glass: shoulders and head, looking down for one beat.
            float cx = (window[0] + window[2] + window[4] + window[6]) / 4;
            float span = Math.abs(window[2] - window[0]);
            float base = Math.min(window[5], window[7]), top = Math.max(window[1], window[3]);
            float h = (top - base) * .78f, w = span * .32f;
            shapes.setColor(.05f, .03f, .03f, .9f * shadow);
            shapes.rect(cx - w / 2, base, w, h * .55f);
            shapes.circle(cx, base + h * .55f + w * .32f, w * .34f, 20);
        }
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void animate(float delta) {
        for (int i = 0; i < EMBERS; i++) {
            emberAge[i] += delta;
            if (emberAge[i] >= emberLife[i]) { spawnEmber(i); continue; }
            // Rise and drift left with the smoke, swaying a little.
            emberY[i] -= (38 + 30 * emberSeed[i]) * delta;
            emberX[i] += (-26 + 14 * MathUtils.sin(time * 2.2f + emberSeed[i] * 9)) * delta;
        }
        for (int i = 0; i < SMOKE; i++) {
            smokeX[i] -= 14 * delta;
            smokeY[i] -= 4 * delta;
            if (smokeX[i] + smokeR[i] < PAINTING_LEFT || smokeY[i] + smokeR[i] < 0) {
                smokeX[i] = facade.getWidth() + smokeR[i];
                smokeY[i] = MathUtils.random(120f, 330f);
            }
        }
    }

    private void spawnEmber(int i) {
        float x = MathUtils.random(ROOF_LEFT, ROOF_RIGHT);
        float roof = MathUtils.lerp(ROOF_Y_LEFT, ROOF_Y_RIGHT, (x - ROOF_LEFT) / (ROOF_RIGHT - ROOF_LEFT));
        emberX[i] = x;
        emberY[i] = roof + MathUtils.random(-10f, 30f);
        emberLife[i] = MathUtils.random(1.8f, 3.6f);
        emberAge[i] = 0;
        emberSeed[i] = MathUtils.random();
    }

    private float toWorldX(float sx, float left, float width) { return left + (sx - srcX) / srcW * width; }
    private float toWorldY(float sy, float bottom, float height) { return bottom + height - (sy - srcY) / srcH * height; }

    /** Crops the painting to fill the screen while keeping window 304 in frame. */
    private void cover(float aspect) {
        float availableW = facade.getWidth() - PAINTING_LEFT, availableH = facade.getHeight();
        if (aspect >= availableW / availableH) {
            srcW = availableW; srcH = srcW / aspect; srcX = PAINTING_LEFT;
            srcY = MathUtils.clamp(WINDOW_CENTER_Y - srcH * .4f, 0, availableH - srcH);
        } else {
            srcH = availableH; srcW = srcH * aspect; srcY = 0;
            srcX = MathUtils.clamp(WINDOW_CENTER_X - srcW * .6f, PAINTING_LEFT, facade.getWidth() - srcW);
        }
    }
}
