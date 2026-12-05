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
import com.room304.story.StorySession;
import com.room304.ui.UiFont;
import java.util.Objects;
import java.util.Set;

/**
 * The phenomenon's layer over the class register: in C5-06 Linh's name shows faintly under line 33 and fades,
 * in C-02 it covers Nga's name on line 33. The page art is never changed; the name is drawn over it.
 * Presentation only; borrows the page, font, batch and shapes, so it owns nothing to dispose.
 */
public final class RegisterNameView {
    private static final String PAGE = "document.register_open";
    private static final Set<String> FAINT_LINES = Set.of("C5-06-MAIN-E02", "C5-06-MAIN-TXT03", "C5-06-MAIN-D04",
        "C5-06-MAIN-D05", "C5-06-MAIN-D06", "C5-06-MAIN-E07");
    private static final String FAINT_FADE_LINE = "C5-06-MAIN-E07";
    private static final Set<String> CLEAR_LINES = Set.of("C-02-MAIN-E02", "C-02-MAIN-TXT03", "C-02-MAIN-D04", "C-02-MAIN-D05");
    // Source pixels of documents/register_open.png (top-left origin): name column and rows 33/34 between ruled lines.
    // Handwriting sits on the lower ruled line of its row and its tails reach DESCENT pixels below it.
    private static final int NAME_LEFT = 133, NAME_RIGHT = 334, ROW33_TOP = 185, ROW34_TOP = 208, ROW_HEIGHT = 23;
    private static final int DESCENT = 9, RULE_THICKNESS = 2, CAP_HEIGHT = 15;
    private static final float MAX_PAGE_WIDTH = 580, TOP_MARGIN = 14, DIALOGUE_GAP = 10, TEXT_INSET = 7;
    private static final float FADE_SECONDS = .35f, FAINT_SECONDS = .5f, FAINT_OUT_SECONDS = 1.5f, INK_SECONDS = .6f;
    private static final float FAINT_ALPHA = .8f, WASH_ALPHA = .9f, STROKE_OFFSET = .6f;
    private static final Color BACKDROP = new Color(.04f, .04f, .05f, .82f);
    private static final Color PAPER = new Color(.90f, .82f, .72f, 1), RULE = new Color(.69f, .63f, .57f, 1);
    private static final Color FAINT_INK = new Color(.32f, .42f, .58f, 1), CLEAR_INK = new Color(.09f, .10f, .20f, 1);

    private final Texture page;
    private final String name = "Linh";
    private final float dialogueClearance;
    private final GlyphLayout layout = new GlyphLayout();
    private final Rectangle pageBounds = new Rectangle(), nameBounds = new Rectangle();
    private final Color ink = new Color();
    private String line;
    private float lineTime, activeTime;
    private boolean faint;

    public RegisterNameView(GameAssets assets, float dialogueClearance) {
        page = Objects.requireNonNull(assets.texture(PAGE), PAGE);
        if (page.getWidth() < NAME_RIGHT || page.getHeight() < ROW34_TOP + ROW_HEIGHT)
            throw new IllegalArgumentException("Register rows outside image: " + PAGE);
        this.dialogueClearance = dialogueClearance;
    }

    public void update(StorySession session, float delta) {
        String current = session.dialogue().isActive() ? session.dialogue().getLine().getId() : null;
        boolean wasActive = active();
        if (Objects.equals(current, line)) lineTime += delta;
        else { line = current; lineTime = 0; }
        if (line != null && FAINT_LINES.contains(line)) faint = true;
        else if (line != null && CLEAR_LINES.contains(line)) faint = false;
        if (!active()) activeTime = 0;
        else if (wasActive) activeTime += delta;
    }

    public boolean active() { return line != null && (FAINT_LINES.contains(line) || CLEAR_LINES.contains(line)); }
    public boolean faint() { return faint; }
    /** Last drawn page, in 640 x 480 overlay coordinates. */
    public Rectangle pageBounds(Rectangle out) { return out.set(pageBounds); }
    /** Last drawn name cell (row 34 when faint, row 33 when clear), in 640 x 480 overlay coordinates. */
    public Rectangle nameBounds(Rectangle out) { return out.set(nameBounds); }

    public void draw(Viewport viewport, ShapeRenderer shapes, Batch batch, BitmapFont font) {
        if (!active()) return;
        viewport.apply();
        float width = viewport.getWorldWidth(), height = viewport.getWorldHeight();
        float left = (640 - width) / 2, bottom = (480 - height) / 2;
        place(left, bottom, width, height);
        float fade = MathUtils.clamp(activeTime / FADE_SECONDS, 0, 1);
        float nameAlpha = faint ? faintAlpha() : MathUtils.clamp(activeTime / INK_SECONDS, 0, 1);
        float scale = pageBounds.width / page.getWidth();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(BACKDROP.r, BACKDROP.g, BACKDROP.b, BACKDROP.a * fade);
        shapes.rect(left, bottom, width, height);
        shapes.end();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        batch.setColor(1, 1, 1, fade);
        batch.draw(page, pageBounds.x, pageBounds.y, pageBounds.width, pageBounds.height);
        batch.setColor(Color.WHITE);
        batch.end();
        if (!faint) {
            // The phenomenon sinks Nga's name under the paper, tails included, and keeps the ruled line; the page art is untouched.
            float wash = WASH_ALPHA * nameAlpha * fade, ruleY = nameBounds.y - RULE_THICKNESS * scale / 2;
            shapes.begin(ShapeRenderer.ShapeType.Filled);
            shapes.setColor(PAPER.r, PAPER.g, PAPER.b, wash);
            shapes.rect(nameBounds.x + 2 * scale, nameBounds.y - DESCENT * scale, nameBounds.width - 4 * scale, nameBounds.height - scale + DESCENT * scale);
            shapes.setColor(RULE.r, RULE.g, RULE.b, wash);
            shapes.rect(nameBounds.x + 2 * scale, ruleY, nameBounds.width - 4 * scale, RULE_THICKNESS * scale);
            shapes.end();
        }
        Gdx.gl.glDisable(GL20.GL_BLEND);
        batch.begin();
        UiFont.scale(font, 1);
        layout.setText(font, name);
        UiFont.scale(font, CAP_HEIGHT * scale / layout.height);
        ink.set(faint ? FAINT_INK : CLEAR_INK).a = nameAlpha * fade;
        layout.setText(font, name, ink, nameBounds.width, Align.left, false);
        // Written on the row's lower ruled line like the hand-written names; a second pass gives it a pen's weight.
        float textX = nameBounds.x + TEXT_INSET * scale, textTop = nameBounds.y + 2 * scale + layout.height;
        font.draw(batch, layout, textX, textTop);
        font.draw(batch, layout, textX + STROKE_OFFSET, textTop);
        batch.end();
        UiFont.scale(font, 1);
    }

    /** Faint name: appears over half a second, holds, and fades away during C5-06-E07. */
    private float faintAlpha() {
        float alpha = FAINT_ALPHA * MathUtils.clamp(activeTime / FAINT_SECONDS, 0, 1);
        return FAINT_FADE_LINE.equals(line) ? alpha * (1 - MathUtils.clamp(lineTime / FAINT_OUT_SECONDS, 0, 1)) : alpha;
    }

    /** Fits the page above the dialogue box and maps the name cell from source pixels. */
    private void place(float left, float bottom, float width, float height) {
        float top = bottom + height - TOP_MARGIN, floor = bottom + height * dialogueClearance + DIALOGUE_GAP;
        float aspect = (float) page.getWidth() / page.getHeight();
        float pageW = Math.min(Math.min(MAX_PAGE_WIDTH, width - 24), (top - floor) * aspect), pageH = pageW / aspect;
        float x = left + (width - pageW) / 2, y = floor + Math.max(0, (top - floor - pageH) / 2);
        pageBounds.set(x, y, pageW, pageH);
        float s = pageW / page.getWidth();
        int rowTop = faint ? ROW34_TOP : ROW33_TOP;
        nameBounds.set(x + NAME_LEFT * s, y + pageH - (rowTop + ROW_HEIGHT) * s, (NAME_RIGHT - NAME_LEFT) * s, ROW_HEIGHT * s);
    }
}
