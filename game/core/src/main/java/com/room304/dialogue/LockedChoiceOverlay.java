package com.room304.dialogue;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

/** Darkens a locked choice and hangs a padlock just left of its text. Draws only; never changes state. */
final class LockedChoiceOverlay extends Actor {
    private static final float SHADE = .45f, GAP = 8, ICON_SCALE = .9f, EDGE = 3;
    private final LockArt art;
    private final TextureRegionDrawable pixel;
    private final Label caption;

    LockedChoiceOverlay(LockArt art, TextureRegionDrawable pixel, Label caption) {
        this.art = art;
        this.pixel = pixel;
        this.caption = caption;
        setTouchable(Touchable.disabled);
    }

    @Override public void draw(Batch batch, float parentAlpha) {
        float packed = batch.getPackedColor();
        float alpha = getColor().a * parentAlpha;
        batch.setColor(0, 0, 0, SHADE * alpha);
        // Stay inside the frame's pixel border so the panel edge still reads as a choice.
        pixel.draw(batch, getX() + EDGE, getY() + EDGE, getWidth() - 2 * EDGE, getHeight() - 2 * EDGE);
        float iconW = art.padlock.getRegionWidth() * ICON_SCALE / LockArt.DENSITY;
        float iconH = art.padlock.getRegionHeight() * ICON_SCALE / LockArt.DENSITY;
        float textWidth = caption.getGlyphLayout().width;
        float textLeft = getX() + (getWidth() - textWidth) / 2;
        batch.setColor(1, 1, 1, alpha);
        batch.draw(art.padlock, Math.max(getX() + 10, textLeft - GAP - iconW), getY() + (getHeight() - iconH) / 2, iconW, iconH);
        batch.setPackedColor(packed);
    }
}
