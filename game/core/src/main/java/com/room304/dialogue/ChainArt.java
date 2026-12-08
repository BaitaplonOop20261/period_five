package com.room304.dialogue;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;

/**
 * Iron chain links, corner bolts and a padlock for locked choices, painted once into textures owned here.
 * Textures are painted at twice the UI scale so the shallow diagonal of a wide button stays readable.
 */
final class ChainArt implements Disposable {
    static final int DENSITY = 2;
    private static final Color OUTLINE = new Color(.07f, .06f, .06f, 1);
    private static final Color IRON = new Color(.40f, .40f, .42f, 1);
    private static final Color IRON_LIGHT = new Color(.72f, .71f, .70f, 1);
    private static final Color IRON_DARK = new Color(.24f, .23f, .24f, 1);
    private static final Color RUST = new Color(.46f, .27f, .16f, 1);
    private static final Color BRASS = new Color(.62f, .48f, .27f, 1);
    private static final Color BRASS_LIGHT = new Color(.90f, .74f, .45f, 1);
    private static final Color BRASS_DARK = new Color(.36f, .26f, .14f, 1);

    final TextureRegion faceLink, edgeLink, bolt, padlock;
    private final Texture faceTexture, edgeTexture, boltTexture, padlockTexture;

    ChainArt() {
        faceTexture = texture(faceLink());
        edgeTexture = texture(edgeLink());
        boltTexture = texture(bolt());
        padlockTexture = texture(padlock());
        faceLink = new TextureRegion(faceTexture);
        edgeLink = new TextureRegion(edgeTexture);
        bolt = new TextureRegion(boltTexture);
        padlock = new TextureRegion(padlockTexture);
    }

    private static Texture texture(Pixmap pixels) {
        Texture texture = new Texture(pixels);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pixels.dispose();
        return texture;
    }

    /** A link seen from the front: an oval ring with a hole through it. */
    private static Pixmap faceLink() {
        int w = 30, h = 18;
        Pixmap p = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        float cx = (w - 1) / 2f, cy = (h - 1) / 2f;
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            float outer = sq((x - cx) / (w / 2f)) + sq((y - cy) / (h / 2f));
            float inner = sq((x - cx) / (w / 2f - 6)) + sq((y - cy) / (h / 2f - 6));
            if (outer > 1 || inner < 1) continue;
            Color c;
            if (outer > .78f || inner < 1.35f) c = OUTLINE;
            else if (y < cy - 1 && x < cx + 4) c = IRON_LIGHT;
            else if (y > cy + 1) c = IRON_DARK;
            else c = IRON;
            if ((x * 7 + y * 13) % 23 == 0 && c != OUTLINE) c = RUST;
            p.drawPixel(x, y, Color.rgba8888(c));
        }
        return p;
    }

    /** The neighbouring link turned edge-on: a short solid bar that threads through both face links. */
    private static Pixmap edgeLink() {
        int w = 26, h = 8;
        Pixmap p = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            int edge = Math.min(x, w - 1 - x);
            if (edge < 2 && (y == 0 || y == h - 1)) continue;
            Color c;
            if (y == 0 || y == h - 1 || x == 0 || x == w - 1 || (edge == 1 && (y == 1 || y == h - 2))) c = OUTLINE;
            else if (y <= 2) c = IRON_LIGHT;
            else if (y >= h - 3) c = IRON_DARK;
            else c = IRON;
            if ((x * 5 + y * 11) % 19 == 0 && c != OUTLINE) c = RUST;
            p.drawPixel(x, y, Color.rgba8888(c));
        }
        return p;
    }

    /** The rivet each chain is nailed to at a corner of the choice. */
    private static Pixmap bolt() {
        int s = 12;
        Pixmap p = new Pixmap(s, s, Pixmap.Format.RGBA8888);
        float c = (s - 1) / 2f;
        for (int y = 0; y < s; y++) for (int x = 0; x < s; x++) {
            float d = (float) Math.sqrt(sq(x - c) + sq(y - c));
            if (d > s / 2f) continue;
            Color col = d > s / 2f - 1.6f ? OUTLINE : (x + y < s - 2 ? IRON_LIGHT : IRON_DARK);
            p.drawPixel(x, y, Color.rgba8888(col));
        }
        return p;
    }

    /** Brass padlock hung where the two chains cross. */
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
        faceTexture.dispose();
        edgeTexture.dispose();
        boltTexture.dispose();
        padlockTexture.dispose();
    }
}
