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
 * C-05 outside the gate: the school facade with window 304 burning, Nga's silhouette in it for one beat,
 * and the black ending card. The cut back into the burning 304 (E08-E10) is the world view itself.
 * Presentation only; borrows the facade texture, batch and shapes, so it owns nothing to dispose.
 */
public final class EndingCEpilogueView {
    // Temporary: the menu painting until the approved outside-the-gate image replaces it (then remeasure WINDOW).
    private static final String FACADE = "background.menu";
    private static final String SILHOUETTE_LINE = "C-05-MAIN-E07";
    private static final Set<String> FACADE_LINES = Set.of("C-05-MAIN-E01", "C-05-MAIN-D02", "C-05-MAIN-D03",
        "C-05-MAIN-D04", "C-05-MAIN-D05", "C-05-MAIN-D06", SILHOUETTE_LINE);
    private static final Set<String> CARD_LINES = Set.of("C-05-MAIN-TXT11", "C-05-MAIN-TXT12");
    // Source pixels of ui/menu.png (top-left origin), the same window 304 as ending B's facade.
    private static final float PAINTING_LEFT = 560;
    private static final float[] WINDOW = {1417, 298, 1489, 289, 1489, 362, 1419, 369};
    private static final float WINDOW_CENTER_X = 1453, WINDOW_CENTER_Y = 330;
    private static final float SILHOUETTE_IN = .8f, SILHOUETTE_HOLD = 1.4f, SILHOUETTE_OUT = .9f;

    private final Texture facade;
    private String line;
    private float lineTime, time;
    private float srcX, srcY, srcW, srcH;
    private final float[] window = new float[WINDOW.length];

    public EndingCEpilogueView(GameAssets assets) {
        facade = Objects.requireNonNull(assets.texture(FACADE), FACADE);
    }

    public void update(StorySession session, float delta) {
        String current = session.dialogue().isActive() ? session.dialogue().getLine().getId() : null;
        time += delta;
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
        // SpriteBatch.end() turns blending off: enable it only now, for the translucent night and fire glow.
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        for (int i = 0; i < WINDOW.length; i += 2) {
            window[i] = left + (WINDOW[i] - srcX) / srcW * width;
            window[i + 1] = bottom + height - (WINDOW[i + 1] - srcY) / srcH * height;
        }
        // Night over the school, then window 304 lit by the fire, flickering.
        float flicker = .72f + .16f * MathUtils.sin(time * 9.3f) + .1f * MathUtils.sin(time * 23.7f);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(.02f, .01f, .03f, .45f);
        shapes.rect(left, bottom, width, height);
        float cx = (window[0] + window[2] + window[4] + window[6]) / 4, cy = (window[1] + window[3] + window[5] + window[7]) / 4;
        float span = Math.abs(window[2] - window[0]);
        shapes.setColor(1f, .42f, .12f, .18f * flicker);
        shapes.circle(cx, cy, span * 1.6f, 32);
        shapes.setColor(1f, .55f, .18f, .85f * flicker);
        shapes.triangle(window[0], window[1], window[2], window[3], window[4], window[5]);
        shapes.triangle(window[0], window[1], window[4], window[5], window[6], window[7]);
        float shadow = silhouette();
        if (shadow > 0) {
            // A girl's dark shape against the glass: shoulders and head, looking down for one beat.
            float base = Math.min(window[5], window[7]), top = Math.max(window[1], window[3]);
            float h = (top - base) * .78f, w = span * .32f;
            shapes.setColor(.05f, .03f, .03f, .9f * shadow);
            shapes.rect(cx - w / 2, base, w, h * .55f);
            shapes.circle(cx, base + h * .55f + w * .32f, w * .34f, 20);
        }
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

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
