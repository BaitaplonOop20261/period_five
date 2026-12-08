package com.room304.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.room304.ui.UiFont;

/**
 * Breath left in the burning hallway, drawn over the hallway and the fire drill alike (top centre, clear of the
 * objective box and the drill's title), plus the smoke closing in when it runs low and the game-over dimming.
 * Borrows the screen's shape renderer, batch and font; owns nothing that needs disposing.
 */
final class OxygenHud {
    private static final float BAR_WIDTH = 170, BAR_HEIGHT = 10, LOW = .3f, BLINK = .25f;
    /** Centred on the fire drill's top bar so the two read as one strip; the hallway uses the same height. */
    private static final float BAR_Y = FireExtinguishView.BAR_Y + (FireExtinguishView.BAR_HEIGHT - BAR_HEIGHT) / 2;
    private static final Color FULL = Color.valueOf("6cc46a"), HALF = Color.valueOf("e8c04a"), EMPTY = Color.valueOf("e0533a");
    private static final Color TEXT = Color.valueOf("f4ead2");
    private final Color bar = new Color();
    private final GlyphLayout layout = new GlyphLayout();
    private float time;
    private int shownSeconds = -1;
    private String secondsText = "";

    void draw(Viewport viewport, ShapeRenderer shapes, Batch batch, BitmapFont font, String label, float seconds, float total) {
        time += Gdx.graphics.getDeltaTime();
        float ratio = MathUtils.clamp(seconds / total, 0, 1);
        int whole = MathUtils.ceil(Math.max(0, seconds));
        if (whole != shownSeconds) { shownSeconds = whole; secondsText = whole + " giây"; }
        viewport.apply();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        if (ratio < LOW) {
            // Smoke closes in from the edges as breath runs out; it deepens steadily, it does not flash.
            float closing = (1 - ratio / LOW) * .55f, w = viewport.getWorldWidth(), h = viewport.getWorldHeight();
            float left = 320 - w / 2, bottom = 240 - h / 2;
            for (int i = 1; i <= 6; i++) {
                float band = 18 * i;
                shapes.setColor(.03f, .02f, .02f, closing / 6);
                shapes.rect(left, bottom, w, band);
                shapes.rect(left, bottom + h - band, w, band);
                shapes.rect(left, bottom + band, band, h - 2 * band);
                shapes.rect(left + w - band, bottom + band, band, h - 2 * band);
            }
        }
        float x = 320 - BAR_WIDTH / 2 + 16;
        shapes.setColor(0, 0, 0, .65f);
        shapes.rect(x - 2, BAR_Y - 2, BAR_WIDTH + 4, BAR_HEIGHT + 4);
        // Green while there is plenty, yellow from 60 %, red from 30 %; below 25 % it blinks.
        if (ratio > .6f) bar.set(FULL);
        else if (ratio > .3f) bar.set(HALF).lerp(FULL, (ratio - .3f) / .3f);
        else bar.set(EMPTY).lerp(HALF, ratio / .3f);
        bar.a = ratio < BLINK ? .3f + .7f * Math.abs(MathUtils.sin(time * 5)) : 1;
        shapes.setColor(bar);
        shapes.rect(x, BAR_Y, BAR_WIDTH * ratio, BAR_HEIGHT);
        shapes.end();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        // The font is shared with the drill's labels; put its scale back so labels built later keep their size.
        float scaleX = font.getScaleX(), scaleY = font.getScaleY();
        UiFont.scale(font, .7f);
        font.setColor(TEXT);
        layout.setText(font, label);
        font.draw(batch, layout, x - layout.width - 8, BAR_Y + BAR_HEIGHT / 2 + layout.height / 2);
        if (ratio < BLINK) font.setColor(EMPTY);
        layout.setText(font, secondsText);
        font.draw(batch, layout, x + BAR_WIDTH + 8, BAR_Y + BAR_HEIGHT / 2 + layout.height / 2);
        font.setColor(Color.WHITE);
        font.getData().setScale(scaleX, scaleY);
        batch.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    /** The frame sinks into dark smoke over about a second before the game-over panel. */
    void drawGameOver(Viewport viewport, ShapeRenderer shapes, float elapsed) {
        float w = viewport.getWorldWidth(), h = viewport.getWorldHeight();
        viewport.apply();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(.06f, .02f, .02f, .8f * MathUtils.clamp(elapsed / 1.2f, 0, 1));
        shapes.rect(320 - w / 2, 240 - h / 2, w, h);
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }
}
