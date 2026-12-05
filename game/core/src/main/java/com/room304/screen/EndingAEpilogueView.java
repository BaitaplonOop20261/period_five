package com.room304.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.room304.assets.GameAssets;
import com.room304.story.StoryContent;
import com.room304.story.StorySession;
import com.room304.ui.UiFont;
import java.util.Objects;
import java.util.Set;

/**
 * A-02 after the bell: the original class photo, untouched, with Linh's caption for Nga written on a paper
 * strip below the frame (never on the photo). The strip stays while the closing cards are read in the dialogue
 * box. Presentation only; borrows the photo, font, batch and shapes, so it owns nothing to dispose.
 */
public final class EndingAEpilogueView {
    private static final String PHOTO = "document.photo";
    private static final String CAPTION_LINE = "A-02-MAIN-T09";
    private static final Set<String> PHOTO_LINES = Set.of(CAPTION_LINE, "A-02-MAIN-TXT10", "A-02-MAIN-TXT11");
    // Source pixels of documents/photo.png (top-left origin) holding the wooden frame; the rest is transparent.
    private static final int FRAME_X = 218, FRAME_Y = 188, FRAME_W = 1146, FRAME_H = 624;
    private static final float MAX_PHOTO_H = 250, TOP_MARGIN = 16, DIALOGUE_GAP = 10, STRIP_GAP = 10;
    private static final float STRIP_WIDTH_SHARE = .86f, STRIP_PAD_X = 16, STRIP_PAD_Y = 9, CAPTION_SCALE = .8f;
    private static final float FADE_SECONDS = .5f, CAPTION_DELAY = .35f, CAPTION_SECONDS = .6f, HINT_DELAY = 1f;
    // Same paper and ink as Linh's notebook page in Ending B.
    private static final Color PAPER_TOP = new Color(.96f, .93f, .85f, 1), PAPER_BOTTOM = new Color(.90f, .85f, .74f, 1);
    private static final Color RULE = new Color(.55f, .66f, .78f, .55f), SHADOW = new Color(0, 0, 0, .45f);
    private static final Color INK = new Color(.14f, .18f, .32f, 1), BACKDROP = new Color(.05f, .045f, .04f, .88f);

    private final Texture photo;
    private final String caption, closeHint;
    private final float dialogueClearance;
    private final GlyphLayout layout = new GlyphLayout();
    private final Rectangle photoBounds = new Rectangle(), stripBounds = new Rectangle();
    private final Color ink = new Color(), paperTop = new Color(), paperBottom = new Color();
    private String line;
    private float lineTime, activeTime;

    public EndingAEpilogueView(GameAssets assets, StoryContent content, float dialogueClearance) {
        photo = Objects.requireNonNull(assets.texture(PHOTO), PHOTO);
        if (photo.getWidth() < FRAME_X + FRAME_W || photo.getHeight() < FRAME_Y + FRAME_H)
            throw new IllegalArgumentException("Photo frame outside image: " + PHOTO);
        caption = content.text("DOC-PHOTO-FINAL");
        closeHint = content.text("UI-DOC-CLOSE");
        this.dialogueClearance = dialogueClearance;
    }

    /** Tracks the current beat; the photo fades in once and stays through the closing cards. */
    public void update(StorySession session, float delta) {
        String current = session.dialogue().isActive() ? session.dialogue().getLine().getId() : null;
        boolean wasActive = active();
        if (Objects.equals(current, line)) lineTime += delta;
        else { line = current; lineTime = 0; }
        if (!active()) activeTime = 0;
        else if (wasActive) activeTime += delta;
    }

    public boolean active() { return line != null && PHOTO_LINES.contains(line); }
    public boolean showingCaption() { return CAPTION_LINE.equals(line); }
    /** Last drawn photo frame, in 640 x 480 overlay coordinates. */
    public Rectangle photoBounds(Rectangle out) { return out.set(photoBounds); }
    /** Last drawn caption strip, in 640 x 480 overlay coordinates. */
    public Rectangle captionBounds(Rectangle out) { return out.set(stripBounds); }

    public void draw(Viewport viewport, ShapeRenderer shapes, Batch batch, BitmapFont font) {
        if (!active()) return;
        viewport.apply();
        float width = viewport.getWorldWidth(), height = viewport.getWorldHeight();
        float left = (640 - width) / 2, bottom = (480 - height) / 2;
        float fade = MathUtils.clamp(activeTime / FADE_SECONDS, 0, 1);
        float captionAlpha = showingCaption() ? MathUtils.clamp((activeTime - CAPTION_DELAY) / CAPTION_SECONDS, 0, 1) : 1;
        place(font, left, bottom, width, height);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(BACKDROP.r, BACKDROP.g, BACKDROP.b, BACKDROP.a * fade);
        shapes.rect(left, bottom, width, height);
        Rectangle s = stripBounds;
        shapes.setColor(SHADOW.r, SHADOW.g, SHADOW.b, SHADOW.a * fade);
        shapes.rect(s.x + 5, s.y - 5, s.width, s.height);
        paperTop.set(PAPER_TOP).a = fade;
        paperBottom.set(PAPER_BOTTOM).a = fade;
        shapes.rect(s.x, s.y, s.width, s.height, paperBottom, paperBottom, paperTop, paperTop);
        shapes.setColor(RULE.r, RULE.g, RULE.b, RULE.a * fade);
        shapes.rect(s.x + 6, s.y + STRIP_PAD_Y - 3, s.width - 12, 1);
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        batch.setColor(1, 1, 1, fade);
        Rectangle p = photoBounds;
        batch.draw(photo, p.x, p.y, p.width, p.height, FRAME_X, FRAME_Y, FRAME_W, FRAME_H, false, false);
        batch.setColor(Color.WHITE);
        UiFont.scale(font, CAPTION_SCALE);
        ink.set(INK).a = captionAlpha * fade;
        layout.setText(font, caption, ink, s.width - 2 * STRIP_PAD_X, Align.center, true);
        font.draw(batch, layout, s.x + STRIP_PAD_X, s.y + s.height - STRIP_PAD_Y);
        if (showingCaption() && lineTime >= HINT_DELAY) {
            UiFont.scale(font, .72f);
            layout.setText(font, closeHint, Color.LIGHT_GRAY, s.width, Align.right, false);
            font.draw(batch, layout, s.x, s.y - 8);
        }
        batch.end();
        UiFont.scale(font, 1);
    }

    /**
     * Fits photo and strip between the top margin and the dialogue box, keeping the frame's aspect ratio.
     * The strip is sized from the wrapped caption, so long text grows the paper instead of overflowing it.
     */
    private void place(BitmapFont font, float left, float bottom, float width, float height) {
        float top = bottom + height - TOP_MARGIN, floor = bottom + height * dialogueClearance + DIALOGUE_GAP;
        float aspect = (float) FRAME_W / FRAME_H;
        float photoH = Math.min(MAX_PHOTO_H, (width - 40) / aspect);
        float stripW = photoH * aspect * STRIP_WIDTH_SHARE;
        UiFont.scale(font, CAPTION_SCALE);
        layout.setText(font, caption, INK, stripW - 2 * STRIP_PAD_X, Align.center, true);
        float stripH = layout.height + 2 * STRIP_PAD_Y;
        UiFont.scale(font, 1);
        photoH = Math.max(1, Math.min(photoH, top - floor - STRIP_GAP - stripH));
        float photoW = photoH * aspect;
        float used = photoH + STRIP_GAP + stripH, base = floor + Math.max(0, (top - floor - used) / 2);
        photoBounds.set(left + (width - photoW) / 2, base + stripH + STRIP_GAP, photoW, photoH);
        stripBounds.set(left + (width - stripW) / 2, base, stripW, stripH);
    }
}
