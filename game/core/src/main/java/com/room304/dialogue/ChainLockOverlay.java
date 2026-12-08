package com.room304.dialogue;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;

/** Two chains nailed corner to corner across a locked choice, crossing under a padlock. Draws only; never changes state. */
final class ChainLockOverlay extends Actor {
    private static final float INSET = 4, PITCH = 7.5f, LINK_SCALE = .7f;
    private final ChainArt art;
    private final boolean padlock;

    ChainLockOverlay(ChainArt art, boolean padlock) {
        this.art = art;
        this.padlock = padlock;
        setTouchable(Touchable.disabled);
    }

    @Override public void draw(Batch batch, float parentAlpha) {
        float x0 = getX() + INSET, y0 = getY() + INSET, x1 = getX() + getWidth() - INSET, y1 = getY() + getHeight() - INSET;
        float packed = batch.getPackedColor();
        float alpha = getColor().a * parentAlpha;
        // Shadows first so neither chain's shadow falls across the other chain.
        batch.setColor(0, 0, 0, .5f * alpha);
        chain(batch, x0 + 1, y0 - 1, x1 + 1, y1 - 1);
        chain(batch, x0 + 1, y1 - 1, x1 + 1, y0 - 1);
        batch.setColor(1, 1, 1, alpha);
        chain(batch, x0, y0, x1, y1);
        chain(batch, x0, y1, x1, y0);
        for (float bx : new float[]{x0, x1}) for (float by : new float[]{y0, y1}) centred(batch, art.bolt, bx, by, 0, 1);
        if (padlock) {
            float cx = (x0 + x1) / 2, cy = (y0 + y1) / 2;
            batch.setColor(0, 0, 0, .55f * alpha);
            centred(batch, art.padlock, cx + 1.5f, cy - 4.5f, 0, .8f);
            batch.setColor(1, 1, 1, alpha);
            centred(batch, art.padlock, cx, cy - 3, 0, .8f);
        }
        batch.setPackedColor(packed);
    }

    /** Alternates face-on and edge-on links evenly from one corner to the other. */
    private void chain(Batch batch, float ax, float ay, float bx, float by) {
        float length = (float) Math.hypot(bx - ax, by - ay);
        float angle = MathUtils.atan2(by - ay, bx - ax) * MathUtils.radiansToDegrees;
        int steps = Math.max(1, Math.round(length / PITCH));
        // Edge links underneath, face links on top, as if each ring hangs through the next.
        for (int pass = 0; pass < 2; pass++) for (int i = 0; i <= steps; i++) {
            if (i % 2 != pass) continue;
            float t = i / (float) steps;
            centred(batch, i % 2 == 0 ? art.edgeLink : art.faceLink, ax + (bx - ax) * t, ay + (by - ay) * t, angle, LINK_SCALE);
        }
    }

    private static void centred(Batch batch, TextureRegion region, float cx, float cy, float angle, float scale) {
        float w = region.getRegionWidth() * scale / ChainArt.DENSITY, h = region.getRegionHeight() * scale / ChainArt.DENSITY;
        batch.draw(region, cx - w / 2, cy - h / 2, w / 2, h / 2, w, h, 1, 1, angle);
    }
}
