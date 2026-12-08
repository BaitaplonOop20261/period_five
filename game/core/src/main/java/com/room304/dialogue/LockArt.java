package com.room304.dialogue;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;

/** The padlock icon beside a locked choice, painted once at twice the UI scale into a texture owned here. */
final class LockArt implements Disposable {
    static final int DENSITY = 2;
    private static final Color OUTLINE = new Color(.07f, .06f, .06f, 1);
    private static final Color IRON = new Color(.40f, .40f, .42f, 1);
    private static final Color IRON_LIGHT = new Color(.72f, .71f, .70f, 1);
    private static final Color BRASS = new Color(.62f, .48f, .27f, 1);
    private static final Color BRASS_LIGHT = new Color(.90f, .74f, .45f, 1);
    private static final Color BRASS_DARK = new Color(.36f, .26f, .14f, 1);

    final TextureRegion padlock;
    private final Texture padlockTexture;

    LockArt() {
        padlockTexture = texture(padlock());
        padlock = new TextureRegion(padlockTexture);
    }

    private static Texture texture(Pixmap pixels) {
        Texture texture = new Texture(pixels);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pixels.dispose();
        return texture;
    }

    /** Brass padlock. */
    private static Pixmap padlock() {
        int w = 28, h = 34;
        Pixmap p = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        // Shackle: upper half of a thick ring (pixmap y grows downward).
        float cx = (w - 1) / 2f, cy = 13;
        for (int y = 0; y <= cy; y++) for (int x = 0; x < w; x++) {
            float d = (float) Math.sqrt(sq(x - cx) + sq(y - cy));
            if (d > 10.5f || d < 5) continue;
            Color c = d > 9 || d < 6.4f ? OUTLINE : (x < cx ? IRON_LIGHT : IRON);
            p.drawPixel(x, y, Color.rgba8888(c));
        }
        // Body.
        int top = 13, left = 2, right = w - 3, bottom = h - 1;
        for (int y = top; y <= bottom; y++) for (int x = left; x <= right; x++) {
            boolean corner = (y == bottom || y == top) && (x == left || x == right);
            if (corner) continue;
            Color c;
            if (y == top || y == bottom || x == left || x == right) c = OUTLINE;
            else if (y <= top + 2 || x <= left + 2) c = BRASS_LIGHT;
            else if (y >= bottom - 2 || x >= right - 2) c = BRASS_DARK;
            else c = BRASS;
            p.drawPixel(x, y, Color.rgba8888(c));
        }
        // Keyhole.
        p.setColor(OUTLINE);
        p.fillCircle((int) cx, 21, 3);
        p.fillRectangle((int) cx - 1, 21, 3, 8);
        return p;
    }

    private static float sq(float v) { return v * v; }

    @Override public void dispose() {
        padlockTexture.dispose();
    }
}
