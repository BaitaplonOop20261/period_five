package com.room304.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.room304.assets.GameAssets;
import com.room304.story.GameState.Ending;
import com.room304.story.SaveStore;
import com.room304.story.StoryContent;
import com.room304.ui.PixelFrame;
import com.room304.ui.UiFont;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import static com.badlogic.gdx.scenes.scene2d.actions.Actions.*;

/**
 * Title card after an ending's closing images: the school facade dressed for that ending, the ending name, its
 * short epilogue, what this run found and which endings are open. Borrows the facade and achievement art; owns
 * its batch, shapes, pixel and panel.
 */
public final class EndingScreen extends ScreenAdapter {
    /** What the finished run leaves behind; built by the caller from the run's state. */
    public record Summary(Ending ending, int clues, int totalClues) {}

    private static final float WIDTH = 960, HEIGHT = 540, COLUMN_X = 56, COLUMN_WIDTH = 392;
    private static final Color GOLD = Color.valueOf("DDB579"), PALE = Color.valueOf("F2E5CE"), MUTED = Color.valueOf("B8A795");
    private static final Color DIM = Color.valueOf("7F6F60"), RULE = Color.valueOf("806444");
    private static final Color SHADE = new Color(.016f, .014f, .02f, 1), SHADE_CLEAR = new Color(.016f, .014f, .02f, 0);
    private static final Color SHADE_BOTTOM = new Color(.016f, .014f, .02f, .94f), SHADE_STRIP = new Color(.016f, .014f, .02f, .9f);
    private static final Color SHADE_TOP = new Color(.016f, .014f, .02f, .55f);

    /** How the closing facade reads for each ending: window 304 still lit (A), dark (B) or the school on fire (C). */
    private enum Look {
        A("background.menu", new Color(.05f, .03f, .07f, .32f), Color.valueOf("F0C987"), "A-02-MAIN-TXT11"),
        B("background.menu", new Color(.02f, .04f, .10f, .6f), Color.valueOf("C2564A"), "B-02-MAIN-TXT08"),
        C("background.school.burning", new Color(.10f, .02f, .0f, .28f), Color.valueOf("EE7A3C"), "C-05-MAIN-TXT12");
        final String facade, caption;
        final Color tint, accent;
        Look(String facade, Color tint, Color accent, String caption) {
            this.facade = facade; this.tint = tint; this.accent = accent; this.caption = caption;
        }
    }
    private static final float CROP_LEFT = 380;
    /** Black lifts off the facade, then the card lines appear one by one; input waits for the actions. */
    private static final float FADE_FROM_BLACK = .8f, LINE_DELAY = .12f, LINE_FADE = .5f, READY_AT = 1.6f;
    private static final Ending[] ROUTES = {Ending.A, Ending.B, Ending.C};

    private final UiPanel panel;
    private final StoryInput input = new StoryInput();
    private final ExtendViewport view = new ExtendViewport(WIDTH, HEIGHT);
    private final SpriteBatch batch = new SpriteBatch();
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final Texture pixel;
    private final GameAssets assets;
    private final StoryContent content;
    private final Consumer<Boolean> start;
    private final Runnable menu;
    private final Group card = new Group();
    private final Texture facade;
    private final Look look;
    private float time;
    private final float[] window = new float[EndingBEpilogueView.WINDOW.length];
    private float srcX, srcY, srcW, srcH;

    /** {@code start} receives whether the replay skips the opening, as on the lobby's replay choice. */
    public EndingScreen(GameAssets assets, StoryContent content, SaveStore saves, Summary summary,
                        Consumer<Boolean> start, Runnable menu) {
        this.assets = assets;
        this.content = content;
        this.start = start;
        this.menu = menu;
        if (summary.ending() == Ending.NONE) throw new IllegalArgumentException("EndingScreen needs a reached ending");
        look = Look.valueOf(summary.ending().name());
        facade = Objects.requireNonNull(assets.texture(look.facade), look.facade);
        Pixmap white = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        white.setColor(Color.WHITE);
        white.fill();
        pixel = new Texture(white);
        white.dispose();
        panel = new UiPanel(assets, new ExtendViewport(WIDTH, HEIGHT));
        panel.transparentBackground();
        card.setTouchable(Touchable.disabled);
        build(card, saves, summary);
        panel.stage().addActor(card);
        home();
        reveal();
    }

    /** Actions beside the card; rebuilt after the replay choice is closed. */
    private void home() {
        panel.lobby("", List.of(new UiPanel.Option(content.text("UI-REPLAY"), this::replay),
            new UiPanel.Option(content.text("UI-MENU"), menu),
            new UiPanel.Option(content.text("UI-EXIT"), () -> Gdx.app.exit())));
        card.setVisible(true);
        input.modeChanged();
    }

    private void replay() {
        card.setVisible(false);
        panel.show(content.text("UI-REPLAY-TITLE"), content.text("UI-REPLAY-BODY"), List.of(
            new UiPanel.Option(content.text("UI-REPLAY-WATCH"), () -> start.accept(false)),
            new UiPanel.Option(content.text("UI-REPLAY-SKIP"), () -> start.accept(true)),
            new UiPanel.Option(content.text("UI-REPLAY-BACK"), this::home)));
        input.modeChanged();
    }

    /** A failed replay (for example a broken save directory) is shown here instead of closing the card. */
    public void error(String message) {
        card.setVisible(false);
        panel.show(content.text("UI-TITLE"), message, List.of(new UiPanel.Option(content.text("UI-BACK"), this::home)));
        input.modeChanged();
        Gdx.input.setInputProcessor(panel.stage());
    }

    private boolean choosing() { return !card.isVisible(); }

    private void reveal() {
        float delay = FADE_FROM_BLACK * .6f;
        for (Actor actor : card.getChildren()) {
            actor.getColor().a = 0;
            actor.addAction(delay(delay, fadeIn(LINE_FADE)));
            // Pips and icons of one row arrive together; text lines step.
            if (actor instanceof Label) delay += LINE_DELAY;
        }
        Actor actions = panel.content();
        actions.getColor().a = 0;
        actions.addAction(delay(Math.min(delay, READY_AT - LINE_FADE), fadeIn(LINE_FADE)));
    }

    private void build(Group stage, SaveStore saves, Summary summary) {
        String id = summary.ending().name();
        label(stage, spaced(content.text("UI-ENDING-LABEL") + " " + id), GOLD, .78f, COLUMN_X, 474, Align.left);
        Label title = label(stage, content.text("UI-ACHIEVEMENT-TITLE-" + id), PALE, 1.95f, COLUMN_X, 420, Align.left);
        title.setWidth(COLUMN_WIDTH + 80);
        rule(stage, COLUMN_X, 404, 260);
        Label body = label(stage, content.text("UI-ACHIEVEMENT-SUMMARY-" + id), MUTED, .84f, COLUMN_X, 0, Align.topLeft);
        body.setWrap(true);
        body.setWidth(COLUMN_WIDTH);
        body.setHeight(body.getPrefHeight());
        body.setY(388 - body.getHeight());
        label(stage, content.text("UI-ACHIEVEMENT-ANNOTATION-" + id), look.accent, .92f, COLUMN_X, body.getY() - 34, Align.left);

        // Results sit beside the actions (the lobby stack at x 40-280, y 114-226).
        float x = 336, labelX = x + 16;
        stage.addActor(bar(new Color(RULE.r, RULE.g, RULE.b, .6f), x, 112, 1, 116));
        label(stage, content.text("UI-ENDING-CLUES"), GOLD, .62f, labelX, 208, Align.left);
        for (int i = 0; i < summary.totalClues(); i++) {
            Image pip = bar(i < summary.clues() ? GOLD : new Color(.26f, .21f, .18f, 1), labelX + i * 18, 184, 12, 12);
            stage.addActor(pip);
        }
        label(stage, summary.clues() + " / " + summary.totalClues(), PALE, .8f, labelX + summary.totalClues() * 18 + 8, 180, Align.left);
        label(stage, content.text("UI-ENDING-ROUTES"), GOLD, .62f, labelX, 150, Align.left);
        int opened = 0;
        for (int i = 0; i < ROUTES.length; i++) {
            Ending route = ROUTES[i];
            boolean done = route == summary.ending() || saves.hasCompletedEnding(route);
            if (done) opened++;
            route(stage, route, done, route == summary.ending(), labelX + 4 + i * 44, 112);
        }
        label(stage, opened + " / " + ROUTES.length, PALE, .8f, labelX + ROUTES.length * 44 + 8, 120, Align.left);

        Label caption = label(stage, content.text(look.caption), MUTED, .7f, 0, 30, Align.right);
        caption.setWidth(WIDTH - 32);
    }

    private void route(Group stage, Ending route, boolean done, boolean current, float x, float y) {
        if (current) {
            Image frame = new Image(new PixelFrame(new TextureRegion(pixel), new Color(.20f, .15f, .09f, .75f), GOLD, false));
            frame.setBounds(x - 4, y - 4, 40, 40);
            frame.setTouchable(Touchable.disabled);
            stage.addActor(frame);
        }
        Texture art = assets.optionalTexture("ui.achievement." + route.name().toLowerCase());
        Image icon = new Image(art == null ? new TextureRegionDrawable(new TextureRegion(pixel)) : new TextureRegionDrawable(new TextureRegion(art)));
        icon.setScaling(Scaling.fit);
        icon.setBounds(x, y, 32, 32);
        icon.setColor(done ? (current ? Color.WHITE : new Color(.78f, .74f, .70f, 1)) : new Color(.09f, .075f, .07f, 1));
        icon.setTouchable(Touchable.disabled);
        stage.addActor(icon);
        if (!done) {
            Label unknown = label(stage, "?", DIM, .8f, x, y, Align.center);
            unknown.setSize(32, 32);
        }
    }

    private Label label(Group stage, String text, Color color, float scale, float x, float y, int align) {
        Label label = new Label(text, new Label.LabelStyle(panel.font(), color));
        UiFont.scale(label, scale);
        label.setAlignment(align);
        label.setPosition(x, y);
        label.setSize(label.getPrefWidth(), label.getPrefHeight());
        label.setTouchable(Touchable.disabled);
        stage.addActor(label);
        return label;
    }

    private void rule(Group stage, float x, float y, float width) {
        Actor line = bar(RULE, x, y + 2, width, 1);
        stage.addActor(line);
        stage.addActor(bar(GOLD, x + width + 8, y, 5, 5));
        stage.addActor(bar(RULE, x + width + 21, y + 2, 40, 1));
    }

    /** Letter-spaced small caps: one space between letters, three between words. */
    private static String spaced(String text) {
        StringBuilder out = new StringBuilder();
        for (String word : text.trim().split("\\s+")) {
            if (out.length() > 0) out.append("   ");
            for (int i = 0; i < word.length(); i++) out.append(i == 0 ? "" : " ").append(word.charAt(i));
        }
        return out.toString();
    }

    private Image bar(Color color, float x, float y, float w, float h) {
        Image image = new Image(new TextureRegionDrawable(new TextureRegion(pixel)));
        image.setColor(color);
        image.setBounds(x, y, w, h);
        image.setTouchable(Touchable.disabled);
        return image;
    }

    @Override public void show() {
        input.capture(Gdx.input);
        input.modeChanged();
        Gdx.input.setInputProcessor(panel.stage());
    }

    @Override public void render(float delta) {
        ScreenUtils.clear(SHADE);
        input.capture(Gdx.input);
        time += Math.max(0, delta);
        drawBackground();
        boolean ready = time >= READY_AT;
        // Enter held from the last closing line must not pick "Chơi lại" before the card has appeared.
        panel.content().setTouchable(ready ? Touchable.childrenOnly : Touchable.disabled);
        if (ready) {
            if (choosing() && input.pressed(Input.Keys.ESCAPE)) home();
            panel.key(input.choiceDirection(), input.pressed(Input.Keys.ENTER));
        }
        panel.draw(delta);
        drawFade();
        if (ready) panel.executeCommand();
    }

    private void drawFade() {
        float alpha = 1 - Math.min(1, time / FADE_FROM_BLACK);
        if (alpha <= 0) return;
        view.apply();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.setProjectionMatrix(view.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0, 0, 0, alpha);
        shapes.rect(0, 0, view.getWorldWidth(), view.getWorldHeight());
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    /** The epilogue's last frame, pushed into night: room 304's window stays dark, the left side falls to black. */
    private void drawBackground() {
        view.apply();
        float width = view.getWorldWidth(), height = view.getWorldHeight();
        cover(width / height);
        batch.setProjectionMatrix(view.getCamera().combined);
        batch.begin();
        batch.draw(facade, 0, 0, width, height, (int) srcX, (int) srcY, (int) srcW, (int) srcH, false, false);
        batch.end();
        float[] source = EndingBEpilogueView.WINDOW;
        for (int i = 0; i < source.length; i += 2) {
            window[i] = (source[i] - srcX) / srcW * width;
            window[i + 1] = height - (source[i + 1] - srcY) / srcH * height;
        }
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapes.setProjectionMatrix(view.getCamera().combined);
        if (look != Look.B) glow(width, height);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        if (look == Look.B) {
            shapes.setColor(.07f, .06f, .06f, .94f);
            shapes.triangle(window[0], window[1], window[2], window[3], window[4], window[5]);
            shapes.triangle(window[0], window[1], window[4], window[5], window[6], window[7]);
        }
        shapes.setColor(look.tint);
        shapes.rect(0, 0, width, height);
        Color clear = SHADE_CLEAR, solid = SHADE;
        float fade = width * .58f;
        shapes.rect(0, 0, fade * .55f, height, solid, solid, solid, solid);
        shapes.rect(fade * .55f, 0, fade * .45f, height, solid, clear, clear, solid);
        // Deep enough that the caption stays readable over C's brightest windows.
        Color bottom = SHADE_BOTTOM;
        shapes.rect(0, 0, width, 150, bottom, bottom, clear, clear);
        // A dark strip under the bottom-right caption; it fades in from the left so it reads as shadow, not a box.
        Color strip = SHADE_STRIP;
        shapes.rect(width * .5f, 0, width * .15f, 40, clear, strip, strip, clear);
        shapes.rect(width * .65f, 0, width * .35f, 40, strip, strip, strip, strip);
        shapes.rect(width * .65f, 40, width * .35f, 24, strip, strip, clear, clear);
        Color top = SHADE_TOP;
        shapes.rect(0, height - 70, width, 70, clear, clear, top, top);
        if (choosing()) {
            shapes.setColor(0, 0, 0, .62f);
            shapes.rect(0, 0, width, height);
        }
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    /** Wider than the epilogue's crop so the whole wing shows; the painted title falls under the shade. */
    /** Added light: A's window 304 breathes softly, C's burning windows flicker on their own rhythm. */
    private void glow(float width, float height) {
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        float scale = width / srcW;
        if (look == Look.A) {
            float breath = .8f + .2f * MathUtils.sin(time * 1.6f);
            float cx = (EndingBEpilogueView.WINDOW_CENTER_X - srcX) * scale, cy = height - (EndingBEpilogueView.WINDOW_CENTER_Y - srcY) * scale;
            // Many faint rings add up to a soft falloff with no visible edge.
            for (int ring = 12; ring >= 1; ring--) {
                shapes.setColor(1f, .72f, .34f, .028f * breath);
                shapes.circle(cx, cy, 11 * ring * scale, 48);
            }
        } else {
            float[] fires = EndingCEpilogueView.FIRES;
            for (int i = 0; i < fires.length; i += 3) {
                float phase = i * 1.7f;
                float flicker = .55f + .25f * MathUtils.sin(time * 8.1f + phase) + .2f * MathUtils.sin(time * 19.3f + phase * 2.3f);
                float cx = (fires[i] - srcX) * scale, cy = height - (fires[i + 1] - srcY) * scale, r = fires[i + 2] * scale;
                for (int ring = 5; ring >= 1; ring--) {
                    shapes.setColor(1f, .5f + ring * .03f, .15f, .035f * flicker);
                    shapes.circle(cx, cy, r * .32f * ring, 32);
                }
            }
        }
        shapes.end();
    }

    private void cover(float aspect) {
        srcX = CROP_LEFT; srcW = facade.getWidth() - CROP_LEFT; srcH = Math.min(facade.getHeight(), srcW / aspect);
        if (srcH == facade.getHeight()) { srcW = srcH * aspect; srcX = facade.getWidth() - srcW; }
        srcY = MathUtils.clamp(EndingBEpilogueView.WINDOW_CENTER_Y - srcH * .42f, 0, facade.getHeight() - srcH);
    }

    @Override public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        view.update(width, height, true);
        panel.resize(width, height);
    }

    @Override public void hide() {
        if (Gdx.input.getInputProcessor() == panel.stage()) Gdx.input.setInputProcessor(null);
        panel.clearCommands();
    }

    @Override public void dispose() {
        hide();
        panel.dispose();
        batch.dispose();
        shapes.dispose();
        pixel.dispose();
    }
}
