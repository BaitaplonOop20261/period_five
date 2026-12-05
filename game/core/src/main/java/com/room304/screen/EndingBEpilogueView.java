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
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.room304.assets.GameAssets;
import com.room304.story.StoryContent;
import com.room304.story.StorySession;
import com.room304.ui.UiFont;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * B-02 after the cut outside: the school facade, the lit third-floor window going dark during the
 * unanswered call, then Linh's last notebook page. Presentation only; borrows the facade texture,
 * font, batch and shapes, so it owns nothing to dispose.
 */
public final class EndingBEpilogueView {
    private static final String FACADE = "background.menu";
    private static final String NOTE_LINE = "B-02-MAIN-E06";
    private static final String LIGHT_OUT_LINE = "B-02-MAIN-E05";
    private static final Set<String> FACADE_LINES = Set.of("B-02-MAIN-E03", "B-02-MAIN-D04", LIGHT_OUT_LINE,
        NOTE_LINE, "B-02-MAIN-TXT07", "B-02-MAIN-TXT08");
    // Source pixels of ui/menu.png (top-left origin). The painted game title sits left of PAINTING_LEFT.
    private static final float PAINTING_LEFT = 560;
    // The window is painted in perspective: glass corners top-left, top-right, bottom-right, bottom-left (x, y pairs).
    private static final float[] WINDOW = {1417, 298, 1489, 289, 1489, 362, 1419, 369};
    private static final float WINDOW_CENTER_X = 1453, WINDOW_CENTER_Y = 330;
    private static final float LIGHT_OUT_SECONDS = 1.5f;
    // A ruled school notebook page: punched holes, red margin, blue-black pen and a red closing line.
    private static final float PAPER_WIDTH = 430, MARGIN = 58, RIGHT_PADDING = 22, HEADER = 50, FOOTER = 16, BODY_SCALE = .76f;
    private static final Color PAPER_TOP = new Color(.96f, .93f, .85f, 1), PAPER_BOTTOM = new Color(.90f, .85f, .74f, 1);
    private static final Color RULE = new Color(.55f, .66f, .78f, .55f), MARGIN_RULE = new Color(.80f, .33f, .30f, .8f);
    private static final Color HOLE = new Color(.13f, .09f, .07f, 1), HOLE_RIM = new Color(.80f, .74f, .62f, 1);
    private static final Color SHADOW = new Color(0, 0, 0, .45f);
    private static final Color INK = new Color(.14f, .18f, .32f, 1), LAST_INK = new Color(.56f, .15f, .11f, 1);

    private final Texture facade;
    private final String closeHint;
    private final GlyphLayout layout = new GlyphLayout();
    private final List<String> page = new ArrayList<>();
    private String line;
    private float lineTime;
    private float srcX, srcY, srcW, srcH;
    private final float[] window = new float[WINDOW.length];

    public EndingBEpilogueView(GameAssets assets, StoryContent content) {
        facade = Objects.requireNonNull(assets.texture(FACADE), FACADE);
        closeHint = content.text("UI-DOC-CLOSE");
    }

    /** Tracks the current beat; the page text is composed once when the notebook beat starts. */
    public void update(StorySession session, float delta) {
        String current = session.dialogue().isActive() ? session.dialogue().getLine().getId() : null;
        if (Objects.equals(current, line)) { lineTime += delta; return; }
        line = current;
        lineTime = 0;
        if (NOTE_LINE.equals(current)) {
            StorySession.Note note = session.leavingNote();
            page.clear();
            page.add(note.title());
            List<String> text = note.text();
            for (int i = 0; i < text.size(); i++) page.add(i < text.size() - 1 ? "– " + text.get(i) : text.get(i));
        }
    }

    public boolean active() { return line != null && FACADE_LINES.contains(line); }
    public boolean showingNote() { return NOTE_LINE.equals(line); }
    /** 0 while the window is lit, 1 once it has gone dark. */
    public float lightOut() {
        if (!active()) return 0;
        if (LIGHT_OUT_LINE.equals(line)) return MathUtils.clamp(lineTime / LIGHT_OUT_SECONDS, 0, 1);
        return line.equals("B-02-MAIN-E03") || line.equals("B-02-MAIN-D04") ? 0 : 1;
    }

    public void draw(Viewport viewport, ShapeRenderer shapes, Batch batch, BitmapFont font) {
        if (!active()) return;
        viewport.apply();
        float width = viewport.getWorldWidth(), height = viewport.getWorldHeight();
        float left = (640 - width) / 2, bottom = (480 - height) / 2;
        cover(width / height);
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        batch.draw(facade, left, bottom, width, height, (int) srcX, (int) srcY, (int) srcW, (int) srcH, false, false);
        batch.end();

        float dark = lightOut();
        for (int i = 0; i < WINDOW.length; i += 2) {
            window[i] = left + (WINDOW[i] - srcX) / srcW * width;
            window[i + 1] = bottom + height - (WINDOW[i + 1] - srcY) / srcH * height;
        }
        float dim = showingNote() ? .6f : .15f + .3f * dark;
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(.09f, .07f, .06f, .9f * dark);
        shapes.triangle(window[0], window[1], window[2], window[3], window[4], window[5]);
        shapes.triangle(window[0], window[1], window[4], window[5], window[6], window[7]);
        shapes.setColor(0, 0, 0, dim);
        shapes.rect(left, bottom, width, height);
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
        if (showingNote()) drawPage(shapes, batch, font);
    }

    /** Crops the painting to fill the screen while keeping the lit window in frame. */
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

    /** Body text sits on the ruled lines: every wrapped row takes exactly one rule spacing. */
    private void drawPage(ShapeRenderer shapes, Batch batch, BitmapFont font) {
        float textWidth = PAPER_WIDTH - MARGIN - RIGHT_PADDING;
        UiFont.scale(font, BODY_SCALE);
        float rule = font.getLineHeight();
        int rows = 0;
        for (int i = 1; i < page.size(); i++) rows += rows(font, i, textWidth) + (i == page.size() - 1 ? 1 : 0);
        UiFont.scale(font, 1);
        float paperH = HEADER + (rows + 1) * rule + FOOTER, paperX = 320 - PAPER_WIDTH / 2, paperY = 248 - paperH / 2;
        float paperTop = paperY + paperH, firstRow = paperTop - HEADER;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(SHADOW);
        shapes.rect(paperX + 7, paperY - 7, PAPER_WIDTH, paperH);
        shapes.rect(paperX, paperY, PAPER_WIDTH, paperH, PAPER_BOTTOM, PAPER_BOTTOM, PAPER_TOP, PAPER_TOP);
        shapes.setColor(RULE);
        for (int r = 0; r <= rows + 1; r++) shapes.rect(paperX + 6, firstRow - r * rule, PAPER_WIDTH - 12, 1);
        shapes.rect(paperX + 6, firstRow + 3, PAPER_WIDTH - 12, 1);
        shapes.setColor(MARGIN_RULE);
        shapes.rect(paperX + MARGIN - 10, paperY + 4, 1.5f, paperH - 8);
        // Punched holes: a pressed paper rim around a hole that shows the dark scene behind.
        for (float holeY = paperTop - 26; holeY > paperY + 14; holeY -= 44) {
            shapes.setColor(HOLE_RIM);
            shapes.circle(paperX + 21, holeY, 6.5f, 20);
            shapes.setColor(HOLE);
            shapes.circle(paperX + 21.5f, holeY - .5f, 4.5f, 20);
        }
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();
        UiFont.scale(font, .9f);
        layout.setText(font, page.get(0), INK, textWidth, Align.left, false);
        font.draw(batch, layout, paperX + MARGIN, firstRow + 10 + layout.height);
        int row = 0;
        for (int i = 1; i < page.size(); i++) {
            boolean last = i == page.size() - 1;
            if (last) row++;
            UiFont.scale(font, BODY_SCALE);
            layout.setText(font, page.get(i), last ? LAST_INK : INK, textWidth, Align.left, true);
            // BitmapFont draws from the cap top; drop the baseline just above the rule of this row.
            font.draw(batch, layout, paperX + MARGIN, firstRow - row * rule - (rule - font.getCapHeight()) + 3);
            row += rows(font, i, textWidth);
        }
        UiFont.scale(font, .72f);
        layout.setText(font, closeHint, Color.LIGHT_GRAY, PAPER_WIDTH, Align.right, false);
        font.draw(batch, layout, paperX, paperY - 14);
        batch.end();
        UiFont.scale(font, 1);
    }

    /** Wrapped row count of a body entry at the current (body) scale; reuses the shared layout. */
    private int rows(BitmapFont font, int index, float width) {
        layout.setText(font, page.get(index), INK, width, Align.left, true);
        return Math.max(1, Math.round((layout.height - font.getCapHeight()) / font.getLineHeight()) + 1);
    }
}
