package com.room304.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.room304.ui.UiFont;
import java.util.ArrayList;
import java.util.List;

/**
 * Shared look of the mini-game close-ups: a bevelled night bench panel with brass rivets, key caps for the control
 * hint, a status strip, and the scanline/vignette/flicker overlay. Owns only its 1×1 pixel texture; the stage and
 * font are borrowed from the view. Everything is created in the constructor or by {@link #keyRow}; frames only draw.
 */
final class MiniGameBench implements Disposable {
    static final Color VOID = Color.valueOf("0b0908"), PANEL = Color.valueOf("1c1613"), PANEL_HI = Color.valueOf("2a211c");
    static final Color PANEL_EDGE = Color.valueOf("3d2f25"), INSET = Color.valueOf("110d0b");
    static final Color CREAM = Color.valueOf("e9dfca"), BRASS = Color.valueOf("c8a673"), BRASS_DIM = Color.valueOf("6b5a40");
    static final Color LED_RED = Color.valueOf("e0483a"), ERROR = Color.valueOf("d77b68"), SUCCESS = Color.valueOf("b7c58f");
    static final Color KEYCAP = Color.valueOf("2e251f");
    static final float LEFT = 52, WIDTH = 536;

    private final Stage stage;
    private final Texture pixel;
    private final TextureRegion pixelRegion;
    private final Color tint = new Color();

    MiniGameBench(Stage stage) {
        this.stage = stage;
        Pixmap white = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        white.setColor(Color.WHITE);
        white.fill();
        pixel = new Texture(white);
        white.dispose();
        pixelRegion = new TextureRegion(pixel);
    }

    /** The white pixel as a region, for drawables such as button frames; owned by this bench. */
    TextureRegion pixelRegion() { return pixelRegion; }

    Label label(BitmapFont font, String text, float x, float y, float width, float height, float scale, Color color, int align) {
        // Other HUDs borrow the same font and change its scale while drawing; size labels from its resting scale.
        UiFont.scale(font, 1);
        Label label = new Label(text, new Label.LabelStyle(font, color));
        UiFont.scale(label, scale);
        label.setAlignment(align);
        label.setBounds(x, y, width, height);
        label.setTouchable(Touchable.disabled);
        stage.addActor(label);
        return label;
    }

    /** Fills the whole visible viewport, beyond the 640 × 480 design area. */
    void backdrop(Batch batch) {
        fill(batch, -stage.getRoot().getX(), -stage.getRoot().getY(), stage.getWidth(), stage.getHeight(), VOID);
    }

    /** Bevelled bench panel with brass rivets; {@code alarm} (0..1) flashes its rim red after a mistake. */
    void panel(Batch batch, float alarm) {
        fill(batch, 36, 4, 576, 464, INSET);
        fill(batch, 32, 8, 576, 464, PANEL);
        fill(batch, 33, 9, 574, 3, INSET);
        fill(batch, 33, 468, 574, 2, PANEL_HI);
        outline(batch, 32, 8, 576, 464, BRASS_DIM);
        outline(batch, 36, 12, 568, 456, PANEL_EDGE);
        rivet(batch, 40, 16);
        rivet(batch, 596, 16);
        rivet(batch, 40, 456);
        rivet(batch, 596, 456);
        if (alarm > 0) {
            fade(batch, 32, 8, 576, 2, LED_RED, alarm);
            fade(batch, 32, 470, 576, 2, LED_RED, alarm);
            fade(batch, 32, 8, 2, 464, LED_RED, alarm);
            fade(batch, 606, 8, 2, 464, LED_RED, alarm);
        }
        fill(batch, LEFT, 397, WIDTH, 1, BRASS_DIM);
        fill(batch, LEFT, 396, 160, 1, BRASS);
        fill(batch, LEFT, 48, WIDTH, 1, PANEL_EDGE);
    }

    private void rivet(Batch batch, float x, float y) {
        fill(batch, x, y, 4, 4, BRASS_DIM);
        fill(batch, x, y + 3, 3, 1, BRASS);
    }

    /** Small status light left of the title: steady when {@code on}, a slow pulse otherwise. */
    void led(Batch batch, float time, Color color, boolean on) {
        float pulse = on ? 1 : .35f + .3f * (MathUtils.sin(time * 2.4f) + 1) / 2;
        fill(batch, LEFT, 446, 10, 10, INSET);
        fade(batch, LEFT + 2, 448, 6, 6, color, pulse);
        fade(batch, LEFT - 1, 445, 12, 12, color, pulse * .18f);
    }

    /** Status strip behind a message label; nothing is drawn while the message is empty. */
    void statusStrip(Batch batch, Label status) {
        if (status.getText().isEmpty()) return;
        Color color = status.getColor();
        fill(batch, LEFT, 52, WIDTH, 36, INSET);
        fill(batch, LEFT, 52, 3, 36, color);
        fade(batch, LEFT + 3, 52, WIDTH - 3, 36, color, .07f);
    }

    /** Vignette, scanlines and a rare dim flicker keep the close-up feeling like a dark room at night. */
    void atmosphere(Batch batch, float time) {
        atmosphere(batch, time, -stage.getRoot().getX(), -stage.getRoot().getY(), stage.getWidth(), stage.getHeight());
    }

    /** The same overlay limited to one rectangle, for screens whose outer backdrop must stay a flat colour. */
    void atmosphere(Batch batch, float time, float sx, float sy, float sw, float sh) {
        for (float y = sy; y < sy + sh; y += 3) fade(batch, sx, y, sw, 1, Color.BLACK, .1f);
        for (int i = 0; i < 6; i++) {
            float inset = i * 10, a = .11f * (6 - i) / 6f;
            fade(batch, sx, sy + inset, sw, 10, Color.BLACK, a);
            fade(batch, sx, sy + sh - inset - 10, sw, 10, Color.BLACK, a);
            fade(batch, sx + inset, sy, 10, sh, Color.BLACK, a);
            fade(batch, sx + sw - inset - 10, sy, 10, sh, Color.BLACK, a);
        }
        float flicker = MathUtils.sin(time * 1.3f) * MathUtils.sin(time * 7.9f) * MathUtils.sin(time * 0.37f);
        if (flicker > .82f) fade(batch, sx, sy, sw, sh, Color.BLACK, (flicker - .82f) * 1.6f);
        batch.setColor(Color.WHITE);
    }

    void fill(Batch batch, float x, float y, float width, float height, Color color) {
        batch.setColor(color);
        batch.draw(pixel, x, y, width, height);
    }

    void fade(Batch batch, float x, float y, float width, float height, Color color, float alpha) {
        tint.set(color.r, color.g, color.b, MathUtils.clamp(alpha, 0, 1));
        fill(batch, x, y, width, height, tint);
    }

    void outline(Batch batch, float x, float y, float width, float height, Color color) {
        fill(batch, x, y, width, 1, color);
        fill(batch, x, y + height - 1, width, 1, color);
        fill(batch, x, y, 1, height, color);
        fill(batch, x + width - 1, y, 1, height, color);
    }

    /** A bar of {@code length} × {@code width} rotated about its start, centred on the line. */
    void stroke(Batch batch, float x, float y, float degrees, float length, float width, Color color) {
        batch.setColor(color);
        batch.draw(pixel, x, y - width / 2, 0, width / 2, length, width, 1, 1, degrees, 0, 0, 1, 1, false, false);
    }

    void strokeFaded(Batch batch, float x, float y, float degrees, float length, float width, Color color, float alpha) {
        tint.set(color.r, color.g, color.b, MathUtils.clamp(alpha, 0, 1));
        stroke(batch, x, y, degrees, length, width, tint);
    }

    KeyRow keyRow(BitmapFont font, String hint, float x, float y, float maxWidth, float scale) {
        return new KeyRow(font, hint, x, y, maxWidth, scale);
    }

    /**
     * A line of key caps built from hint text such as "A/D chọn · Space nghe": each part between dots starts with
     * its key. Labels are created once; the row shrinks its text to fit the width it is given.
     */
    final class KeyRow {
        private final List<Label> labels = new ArrayList<>();
        private final List<float[]> caps = new ArrayList<>();
        private boolean visible = true;

        private KeyRow(BitmapFont font, String hint, float x, float y, float maxWidth, float scale) {
            UiFont.scale(font, 1);
            String[] parts = hint.trim().split("\\s+·\\s+");
            float fit = scale;
            for (int attempt = 0; attempt < 6 && width(font, parts, fit) > maxWidth; attempt++) fit *= .94f;
            float cursor = x;
            GlyphLayout layout = new GlyphLayout();
            for (String part : parts) {
                // "A/D  Chọn chốt" and "E: rút chốt" separate key and words by two spaces or a colon, so a key may
                // hold a space ("Giữ W/Space").
                String trimmed = part.trim();
                String[] split = trimmed.contains(": ") ? trimmed.split(":\\s+", 2)
                    : trimmed.contains("  ") ? trimmed.split("\\s{2,}", 2) : trimmed.split("\\s+", 2);
                String key = split[0], desc = split.length > 1 ? split[1] : "";
                float keyW = measure(font, layout, key, fit) + 10;
                caps.add(new float[] {cursor, y + 2, keyW, 17});
                labels.add(label(font, key, cursor, y + 2, keyW, 17, fit, CREAM, Align.center));
                cursor += keyW + 5;
                if (!desc.isEmpty()) {
                    float descW = measure(font, layout, desc, fit);
                    labels.add(label(font, desc, cursor, y + 2, descW + 2, 17, fit, BRASS, Align.left));
                    cursor += descW + 14;
                }
            }
        }

        private float width(BitmapFont font, String[] parts, float scale) {
            GlyphLayout layout = new GlyphLayout();
            float total = 0;
            for (String part : parts) total += measure(font, layout, part.trim(), scale) + 10 + 14;
            return total;
        }

        private float measure(BitmapFont font, GlyphLayout layout, String text, float scale) {
            float sx = font.getScaleX(), sy = font.getScaleY();
            font.getData().setScale(sx * scale, sy * scale);
            layout.setText(font, text);
            font.getData().setScale(sx, sy);
            return layout.width;
        }

        float left() { return caps.isEmpty() ? 0 : caps.getFirst()[0]; }

        /** Shifts the whole row so it ends at {@code right}. */
        KeyRow alignRight(float right) {
            float[] last = caps.getLast();
            Label tail = labels.getLast();
            float shift = right - Math.max(last[0] + last[2], tail.getX() + tail.getWidth());
            for (float[] cap : caps) cap[0] += shift;
            for (Label label : labels) label.moveBy(shift, 0);
            return this;
        }

        void setVisible(boolean value) {
            visible = value;
            for (Label label : labels) label.setVisible(value);
        }

        void drawCaps(Batch batch) {
            if (!visible) return;
            for (float[] cap : caps) {
                fill(batch, cap[0], cap[1] - 2, cap[2], cap[3] + 2, INSET);
                fill(batch, cap[0], cap[1], cap[2], cap[3], KEYCAP);
                outline(batch, cap[0], cap[1], cap[2], cap[3], BRASS_DIM);
                fill(batch, cap[0] + 1, cap[1] + cap[3] - 2, cap[2] - 2, 1, PANEL_EDGE);
            }
        }
    }

    @Override public void dispose() { pixel.dispose(); }
}
