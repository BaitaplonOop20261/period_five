package com.room304.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.room304.assets.GameAssets;
import com.room304.ui.PixelFrame;

/**
 * Close-up of the original register on the night bench: the open book under a desk lamp, a camera viewfinder that
 * wakes once the ink can be read, and a spirit level showing the tilt. Only the caller decides when a photo counts.
 * The flat desk colour outside the bench is kept so the close-up still covers the whole window.
 */
public final class RegisterTiltView implements Disposable {
    private static final Color DESK = Color.valueOf("242522");
    private static final Color CREAM = MiniGameBench.CREAM, BRASS = MiniGameBench.BRASS, BRASS_DIM = MiniGameBench.BRASS_DIM;
    private static final Color INSET = MiniGameBench.INSET, PANEL_EDGE = MiniGameBench.PANEL_EDGE, PANEL_HI = MiniGameBench.PANEL_HI;
    private static final Color SUCCESS = MiniGameBench.SUCCESS, KEYCAP = MiniGameBench.KEYCAP;
    private static final Color FELT = Color.valueOf("1d241f"), FELT_LINE = Color.valueOf("232c26");
    private static final Color LEVEL_GLASS = Color.valueOf("2d3424"), LEVEL_LIQUID = Color.valueOf("56602f");
    private static final String SEARCH_HINT = "Giữ phím trái/phải hoặc A/D để nghiêng sổ.";
    private static final String INK_HINT = "Đã thấy vết mực. Nghiêng thêm để đọc rõ.";
    private static final String PHOTO_HINT = "Nét mực đã rõ. Chụp lại cả trang sổ.";
    /** The book keeps the art's 600 × 294 proportions inside the bench. */
    private static final float BOOK_X = 70, BOOK_Y = 120, BOOK_W = 500, BOOK_H = 245, ART_SCALE = BOOK_W / 600f;
    private static final float SCENE_Y = 100, SCENE_H = 290;

    private final Stage stage;
    private final MiniGameBench bench;
    private final Matrix4 perspective = new Matrix4();
    private final Group book = new Group() {
        @Override protected Matrix4 computeTransform() {
            // Project the sheet and its lettering together about the spine.
            float angle = tilt * 0.38f;
            perspective.idt();
            perspective.val[Matrix4.M00] = MathUtils.cos(angle);
            perspective.val[Matrix4.M30] = -MathUtils.sin(angle) / (1420f * ART_SCALE);
            return super.computeTransform().translate(BOOK_W / 2, BOOK_H / 2, 0)
                .mul(perspective).translate(-BOOK_W / 2, -BOOK_H / 2, 0);
        }
    };
    private final Texture register, revealedRegister;
    private final float[] vertices = new float[20];
    private final Label hint;
    private final TextButton left, right, photo;
    private float tilt, visibility, time;
    private boolean canPhoto, photoRequested;

    public RegisterTiltView(GameAssets assets, BitmapFont font) {
        register = assets.texture("document.register_open");
        revealedRegister = assets.texture("document.register_revealed");
        stage = new Stage(new ExtendViewport(640, 480));
        bench = new MiniGameBench(stage);

        Actor desk = new Actor() {
            @Override public void draw(Batch batch, float parentAlpha) { drawDesk(batch); }
        };
        desk.setTouchable(Touchable.disabled);
        stage.addActor(desk);
        bench.label(font, "Phòng 304", 70, 440, 250, 22, .72f, BRASS, Align.left);
        bench.label(font, "Sổ điểm danh", MiniGameBench.LEFT, 403, 330, 40, 1.22f, CREAM, Align.left);

        book.setBounds(BOOK_X, BOOK_Y, BOOK_W, BOOK_H);
        book.setOrigin(Align.center);
        book.setTouchable(Touchable.disabled);
        stage.addActor(book);
        Actor paper = new Actor() {
            @Override public void draw(Batch batch, float parentAlpha) { drawPages(batch); }
        };
        book.addActor(paper);
        Actor overlay = new Actor() {
            @Override public void draw(Batch batch, float parentAlpha) { drawOverlay(batch); }
        };
        overlay.setTouchable(Touchable.disabled);
        stage.addActor(overlay);

        hint = bench.label(font, SEARCH_HINT, MiniGameBench.LEFT + 14, 52, 522, 36, .86f, CREAM, Align.center);

        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = font;
        style.fontColor = CREAM;
        style.disabledFontColor = BRASS_DIM;
        style.up = new PixelFrame(bench.pixelRegion(), KEYCAP, BRASS_DIM, false);
        style.over = new PixelFrame(bench.pixelRegion(), PANEL_HI, BRASS, false);
        style.down = new PixelFrame(bench.pixelRegion(), INSET, CREAM, false);
        style.disabled = new PixelFrame(bench.pixelRegion(), INSET, PANEL_EDGE, false);
        left = button("tiltLeft", "A   Nghiêng trái", 52, 156, style);
        right = button("tiltRight", "D   Nghiêng phải", 216, 156, style);
        TextButton.TextButtonStyle shutter = new TextButton.TextButtonStyle(style);
        shutter.fontColor = INSET;
        shutter.up = new PixelFrame(bench.pixelRegion(), BRASS, CREAM, false);
        shutter.over = shutter.down = new PixelFrame(bench.pixelRegion(), CREAM, BRASS, false);
        photo = button("photograph", "Enter   Chụp trang sổ", 380, 208, shutter);
        photo.setDisabled(true);
        photo.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                if (!photo.isDisabled()) photoRequested = true;
            }
        });
    }

    private TextButton button(String name, String text, float x, float width, TextButton.TextButtonStyle style) {
        TextButton button = new TextButton(text, style);
        button.setName(name);
        button.setBounds(x, 15, width, 28);
        com.room304.ui.UiFont.scale(button.getLabel(), .72f);
        stage.addActor(button);
        return button;
    }

    // ---------------------------------------------------------------- drawing

    private void drawDesk(Batch batch) {
        float previous = batch.getPackedColor();
        bench.fill(batch, -stage.getRoot().getX(), -stage.getRoot().getY(), stage.getWidth(), stage.getHeight(), DESK);
        bench.panel(batch, 0);
        bench.led(batch, time, canPhoto ? SUCCESS : BRASS, canPhoto);
        drawLevel(batch);
        // Green desk felt with faint ruling under the book.
        bench.fill(batch, MiniGameBench.LEFT, SCENE_Y, MiniGameBench.WIDTH, SCENE_H, FELT);
        for (float y = SCENE_Y + 9; y < SCENE_Y + SCENE_H; y += 18) bench.fill(batch, MiniGameBench.LEFT, y, MiniGameBench.WIDTH, 1, FELT_LINE);
        // Lamp light crosses the desk in two panes. It stays still as the book moves.
        light(batch, 140, 330, 210, SCENE_Y, SCENE_Y + SCENE_H, .09f);
        light(batch, 236, 426, 180, SCENE_Y, SCENE_Y + SCENE_H, .06f);
        if (register != null) {
            batch.setColor(0, 0, 0, .45f);
            batch.draw(register, BOOK_X + 6 - 8 * tilt, BOOK_Y - 6 - Math.abs(tilt) * 5, BOOK_W, BOOK_H);
        }
        batch.setPackedColor(previous);
    }

    /** Brass spirit level: the bubble follows the tilt and warms as the ink shows, green once it can be read. */
    private void drawLevel(Batch batch) {
        float x = 438, y = 412, w = 150, h = 16;
        bench.fill(batch, x - 4, y - 4, w + 8, h + 8, INSET);
        bench.outline(batch, x - 4, y - 4, w + 8, h + 8, BRASS_DIM);
        bench.fill(batch, x, y, w, h, LEVEL_GLASS);
        bench.fill(batch, x, y + 3, w, h - 6, LEVEL_LIQUID);
        bench.fill(batch, x, y + h - 3, w, 1, BRASS_DIM);
        for (int tick = 0; tick < 5; tick++) bench.fill(batch, x + 15 + tick * 30, y, 1, h, BRASS_DIM);
        float bx = x + w / 2 + tilt * (w / 2 - 14);
        Color bubble = canPhoto ? SUCCESS : visibility > .17f ? BRASS : CREAM;
        float glow = canPhoto ? .35f + .2f * MathUtils.sin(time * 6) : .15f + visibility * .25f;
        bench.fade(batch, bx - 14, y - 1, 28, h + 2, bubble, glow);
        bench.fill(batch, bx - 9, y + 4, 18, h - 8, bubble);
        bench.fill(batch, bx - 7, y + 3, 14, h - 6, bubble);
        bench.fill(batch, bx - 5, y + h - 6, 6, 1, CREAM);
    }

    private void drawPages(Batch batch) {
        float previous = batch.getPackedColor();
        batch.setColor(Color.WHITE);
        batch.draw(register, 0, 0, BOOK_W, BOOK_H);
        if (visibility > 0) {
            batch.setColor(1, 1, 1, visibility);
            batch.draw(revealedRegister, 0, 0, BOOK_W, BOOK_H);
        }
        // Grazing light moves across the attendance column as the right edge is lifted.
        float beamX = (450 - 72 * tilt) * ART_SCALE;
        light(batch, beamX - 39 * ART_SCALE, beamX, 47 * ART_SCALE, 32 * ART_SCALE, 258 * ART_SCALE, .05f + visibility * .25f);
        batch.setPackedColor(previous);
    }

    /** Viewfinder brackets and dust in the lamp light, drawn above the book. */
    private void drawOverlay(Batch batch) {
        float previous = batch.getPackedColor();
        for (int i = 0; i < 14; i++) {
            float speed = 4 + (i * 7) % 9;
            float dx = 150 + (i * 53) % 260 + MathUtils.sin(time * .6f + i) * 10;
            float dy = SCENE_Y + ((i * 41 + time * speed) % SCENE_H);
            bench.fade(batch, dx + (dy - SCENE_Y) * .55f, dy, 1, 1, CREAM, .18f + .1f * MathUtils.sin(time * 2 + i));
        }
        Color frame = canPhoto ? (MathUtils.sin(time * 6) > -.3f ? CREAM : BRASS) : BRASS_DIM;
        float x = BOOK_X - 2, y = BOOK_Y - 4, w = BOOK_W + 4, h = BOOK_H + 10, l = 16;
        bench.fill(batch, x, y, l, 2, frame);
        bench.fill(batch, x, y, 2, l, frame);
        bench.fill(batch, x + w - l, y, l, 2, frame);
        bench.fill(batch, x + w - 2, y, 2, l, frame);
        bench.fill(batch, x, y + h - 2, l, 2, frame);
        bench.fill(batch, x, y + h - l, 2, l, frame);
        bench.fill(batch, x + w - l, y + h - 2, l, 2, frame);
        bench.fill(batch, x + w - 2, y + h - l, 2, l, frame);
        if (canPhoto) {
            float cx = BOOK_X + BOOK_W / 2, cy = BOOK_Y + BOOK_H / 2;
            bench.fill(batch, cx - 10, cy, 6, 1, frame);
            bench.fill(batch, cx + 5, cy, 6, 1, frame);
            bench.fill(batch, cx, cy - 10, 1, 6, frame);
            bench.fill(batch, cx, cy + 5, 1, 6, frame);
        }
        bench.outline(batch, MiniGameBench.LEFT, SCENE_Y, MiniGameBench.WIDTH, SCENE_H, PANEL_EDGE);
        bench.statusStrip(batch, hint);
        // Overlay only inside the bench, so the desk colour around it stays flat.
        bench.atmosphere(batch, time, 32, 8, 576, 464);
        batch.setPackedColor(previous);
    }

    /** A quadrilateral with a bright edge and a feathered edge, using the bench's white pixel. */
    private void light(Batch batch, float bottomLeft, float topLeft, float width, float bottom, float top, float alpha) {
        float clear = Color.toFloatBits(1, .92f, .71f, 0);
        float bright = Color.toFloatBits(1, .92f, .71f, alpha);
        vertex(0, bottomLeft, bottom, clear);
        vertex(5, topLeft, top, clear);
        vertex(10, topLeft + width, top, bright);
        vertex(15, bottomLeft + width, bottom, bright);
        batch.draw(bench.pixelRegion().getTexture(), vertices, 0, vertices.length);
    }

    private void vertex(int i, float x, float y, float color) {
        vertices[i] = x;
        vertices[i + 1] = y;
        vertices[i + 2] = color;
        // All four vertices sample the single white texel.
    }

    public Stage stage() { return stage; }

    public void resize(int w, int h) {
        if (w > 0 && h > 0) {
            stage.getViewport().update(w, h, true);
            stage.getRoot().setPosition((stage.getWidth()-640)/2, (stage.getHeight()-480)/2);
        }
    }

    public void draw(float delta, float tilt, float visibility, boolean canPhoto) {
        this.time += delta;
        this.tilt = MathUtils.clamp(tilt, -1, 1);
        this.visibility = MathUtils.clamp(visibility, 0, 1);
        this.canPhoto = canPhoto;
        photo.setDisabled(!canPhoto);
        String text = canPhoto ? PHOTO_HINT : this.visibility > .17f ? INK_HINT : SEARCH_HINT;
        if (!hint.textEquals(text)) hint.setText(text);
        hint.setColor(canPhoto ? SUCCESS : CREAM);
        stage.getViewport().apply();
        stage.act(delta);
        stage.draw();
    }

    public float pointerDirection() {
        return (right.getClickListener().isPressed() ? 1 : 0) - (left.getClickListener().isPressed() ? 1 : 0);
    }

    public boolean consumePhoto() {
        boolean result = photoRequested;
        photoRequested = false;
        return result;
    }

    public void clearCommands() {
        stage.cancelTouchFocus();
        photoRequested = false;
    }

    @Override public void dispose() {
        stage.dispose();
        bench.dispose();
    }
}
