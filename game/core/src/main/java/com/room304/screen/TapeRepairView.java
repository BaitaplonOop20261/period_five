package com.room304.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.room304.assets.GameAssets;
import com.room304.story.TapeRepair;
import com.room304.story.TapeRepair.End;
import com.room304.story.TapeRepair.Step;
import com.room304.ui.PixelFrame;
import com.room304.ui.UiFont;

/** The repair board uses the same stage and capture lifecycle as the register close-up. */
final class TapeRepairView implements Disposable {
    private static final Color DARK = Color.valueOf("201b18");
    private static final Color TRACK = Color.valueOf("24201c");
    private static final Color RULE = Color.valueOf("5e4c3a");
    private static final Color CREAM = Color.valueOf("f1e8d5");
    private static final Color BRASS = Color.valueOf("c8a673");
    private static final Color CUT_INK = Color.valueOf("100d0b");
    private static final Color ERROR = Color.valueOf("ec8979");
    private static final Color SUCCESS = Color.valueOf("c2d19e");
    private static final float TAPE_Y = 47;
    private static final float TAPE_HEIGHT = 58;
    private static final float GUIDE_HALF_HEIGHT = 34;
    private static final float SCISSORS_SIZE = 28;
    // Bounds in the supplied damaged sprite and the generated spliced sprite.
    private static final int DAMAGED_X = 23, DAMAGED_Y = 232, DAMAGED_WIDTH = 2126, DAMAGED_HEIGHT = 259;
    private static final int SPLICED_X = 136, SPLICED_Y = 322, SPLICED_WIDTH = 1900, SPLICED_HEIGHT = 88;

    private final TapeRepair repair;
    private final Stage stage = new Stage(new ExtendViewport(640, 480));
    private final Vector2 pointer = new Vector2();
    private final Texture pixel, damaged, spliced, scissors;
    private final float[] tapeBottom = new float[DAMAGED_WIDTH];
    private final float[] tapeTop = new float[DAMAGED_WIDTH];
    private final Actor track;
    private final Label hint;
    private final TextButton action;
    private End dragged;
    private float dragOffset, leftGuideY, rightGuideY;
    private boolean scissorsVisible, guideMissedTape, finishRequested;

    TapeRepairView(GameAssets assets, BitmapFont font, TapeRepair repair) {
        this.repair = repair;
        damaged = assets.texture("repair.tape.damaged");
        spliced = assets.texture("repair.tape.spliced");
        scissors = assets.texture("repair.scissors");
        measureTape(assets);
        Pixmap white = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        white.setColor(Color.WHITE);
        white.fill();
        pixel = new Texture(white);
        white.dispose();

        Actor backdrop = new Actor() {
            @Override public void draw(Batch batch, float parentAlpha) {
                fill(batch, -stage.getRoot().getX(), -stage.getRoot().getY(), stage.getWidth(), stage.getHeight(), DARK);
                batch.setColor(Color.WHITE);
            }
        };
        backdrop.setTouchable(Touchable.disabled);
        stage.addActor(backdrop);
        art(new TextureRegion(assets.texture("repair.bench")), 16, 42, 608, 380);
        // Reuse the cassette shell in the in-game reveal, below its unwound tape.
        art(new TextureRegion(assets.texture("inspection.cassette_burnt"), 484, 669, 568, 325), 207, 269, 226, 129);
        label(font, "Sửa băng cassette", 28, 425, 584, 44, 1.2f, CREAM, Align.left);
        label(font, "Esc · Tạm dừng", 450, 427, 160, 40, .8f, BRASS, Align.right);

        track = new Actor() {
            @Override public void draw(Batch batch, float parentAlpha) { drawTrack(batch); }
        };
        track.setName("tape-repair-track");
        track.setBounds(80, 137, 480, 94);
        track.addListener(trackInput());
        stage.addActor(track);

        hint = label(font, "", 34, 91, 572, 32, .85f, CREAM, Align.center);
        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = font;
        buttonStyle.fontColor = CREAM;
        buttonStyle.disabledFontColor = BRASS;
        TextureRegion swatch = new TextureRegion(pixel);
        buttonStyle.up = new PixelFrame(swatch, Color.valueOf("443427"), BRASS, false);
        buttonStyle.over = new PixelFrame(swatch, Color.valueOf("5b452e"), CREAM, false);
        buttonStyle.down = new PixelFrame(swatch, Color.valueOf("3a2c22"), CREAM, false);
        buttonStyle.disabled = new PixelFrame(swatch, TRACK, RULE, false);
        action = new TextButton("", buttonStyle);
        action.setName("tape-repair-action");
        action.setBounds(226, 54, 188, 36);
        UiFont.scale(action.getLabel(), .9f);
        action.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                if (action.isDisabled()) return;
                switch (repair.step()) {
                    case CUT -> repair.cut();
                    case REMOVE -> repair.removeDamagedTape();
                    case ALIGN -> repair.splice();
                    case COMPLETE -> finishRequested = true;
                }
                refreshControls();
            }
        });
        stage.addActor(action);
        refreshControls();
    }

    private void art(TextureRegion region, float x, float y, float width, float height) {
        Image image = new Image(region);
        image.setBounds(x, y, width, height);
        image.setTouchable(Touchable.disabled);
        stage.addActor(image);
    }

    private Label label(BitmapFont font, String text, float x, float y, float width, float height, float scale, Color color, int align) {
        Label label = new Label(text, new Label.LabelStyle(font, color));
        UiFont.scale(label, scale);
        label.setAlignment(align);
        label.setBounds(x, y, width, height);
        label.setTouchable(Touchable.disabled);
        stage.addActor(label);
        return label;
    }

    private InputListener trackInput() {
        return new InputListener() {
            @Override public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (pointer != 0 || button != Input.Buttons.LEFT) return false;
                float position = x / track.getWidth();
                if (repair.step() == Step.CUT) {
                    guideMissedTape = !guideContainsTape(position, y);
                    if (!guideMissedTape) {
                        repair.placeCut(position);
                        if (position < TapeRepair.CENTER) leftGuideY = y;
                        else rightGuideY = y;
                    }
                    refreshControls();
                    return true;
                }
                if (repair.step() != Step.ALIGN || !onTape(x, y)) return false;
                float left = repair.edge(End.LEFT), right = repair.edge(End.RIGHT);
                if (position <= left) {
                    dragged = End.LEFT;
                } else if (position >= right) {
                    dragged = End.RIGHT;
                } else return false;
                dragOffset = repair.edge(dragged) - position;
                return true;
            }

            @Override public void touchDragged(InputEvent event, float x, float y, int pointer) {
                if (dragged == null) return;
                repair.moveEnd(dragged, x / track.getWidth() + dragOffset);
                refreshControls();
            }

            @Override public void touchUp(InputEvent event, float x, float y, int pointer, int button) { dragged = null; }
        };
    }

    private void measureTape(GameAssets assets) {
        Pixmap source = new Pixmap(Gdx.files.internal(assets.catalog().path("repair.tape.damaged")));
        try {
            float top = TAPE_Y + TAPE_HEIGHT / 2;
            float scale = TAPE_HEIGHT / DAMAGED_HEIGHT;
            for (int x = 0; x < DAMAGED_WIDTH; x++) {
                tapeBottom[x] = Float.POSITIVE_INFINITY;
                tapeTop[x] = Float.NEGATIVE_INFINITY;
                for (int y = 0; y < DAMAGED_HEIGHT; y++) {
                    if ((source.getPixel(DAMAGED_X + x, DAMAGED_Y + y) & 0xff) < 128) continue;
                    tapeTop[x] = Math.max(tapeTop[x], top - y * scale);
                    tapeBottom[x] = top - (y + 1) * scale;
                }
            }
        } finally {
            source.dispose();
        }
    }

    private boolean guideContainsTape(float position, float guideY) {
        // Use the same pixel boundary as slice(), including both edges of the new cut.
        int boundary = sourceColumn(position);
        int left = Math.max(0, boundary - 1), right = Math.min(DAMAGED_WIDTH - 1, boundary);
        float bottom = Math.min(tapeBottom[left], tapeBottom[right]);
        float top = Math.max(tapeTop[left], tapeTop[right]);
        return bottom <= top && guideY - GUIDE_HALF_HEIGHT <= bottom && guideY + GUIDE_HALF_HEIGHT >= top;
    }

    private boolean onTape(float x, float y) {
        return x >= 0 && x <= track.getWidth() && Math.abs(y - TAPE_Y) < TAPE_HEIGHT / 2 + 5;
    }

    private void refreshControls() {
        hint.setColor(CREAM);
        action.setDisabled(false);
        switch (repair.step()) {
            case CUT -> {
                boolean error = repair.cutError(End.LEFT) || repair.cutError(End.RIGHT);
                if (guideMissedTape) hint.setText("Đưa đường cắt phủ hết bề rộng băng.");
                else if (error) hint.setText("Dời vạch đỏ sát mép đoạn cháy.");
                else hint.setText("Đặt một vạch phủ hết dây ở mỗi bên đoạn cháy.");
                if (error || guideMissedTape) hint.setColor(ERROR);
                action.setText("Cắt");
                action.setDisabled(!repair.canCut() || guideMissedTape);
            }
            case REMOVE -> {
                hint.setText("Hai vết cắt đã tách đoạn cháy.");
                action.setText("Bỏ đoạn cháy");
            }
            case ALIGN -> {
                hint.setText(repair.canSplice() ? "Hai đầu đã khớp." : "Kéo hai đầu băng sạch vào giữa.");
                action.setText("Dán mối nối");
                action.setDisabled(!repair.canSplice());
            }
            case COMPLETE -> {
                hint.setText("Băng đã nối xong.");
                hint.setColor(SUCCESS);
                action.setText("Lắp lại băng");
            }
        }
    }

    private void drawTrack(Batch batch) {
        float x = track.getX(), y = track.getY(), width = track.getWidth();
        fill(batch, x - 12, y, width + 24, track.getHeight(), RULE);
        fill(batch, x - 11, y + 1, width + 22, track.getHeight() - 2, TRACK);
        float middle = x + width * TapeRepair.CENTER;
        if (repair.step() == Step.ALIGN) {
            fill(batch, middle - 1, y + TAPE_Y - 24, 2, 11, BRASS);
            fill(batch, middle - 1, y + TAPE_Y + 13, 2, 11, BRASS);
        }
        batch.setColor(Color.WHITE);
        float leftCut = repair.cut(End.LEFT), rightCut = repair.cut(End.RIGHT);
        switch (repair.step()) {
            case CUT -> {
                slice(batch, 0, 1, 0, 1, 0);
                cutMarker(batch, End.LEFT);
                cutMarker(batch, End.RIGHT);
                if (scissorsVisible) {
                    float centerX = x + pointer.x, centerY = y + pointer.y;
                    drawCutGuide(batch, centerX, centerY, BRASS);
                    batch.setColor(Color.WHITE);
                    batch.draw(scissors, centerX - 2, centerY - GUIDE_HALF_HEIGHT - SCISSORS_SIZE + 3,
                        SCISSORS_SIZE, SCISSORS_SIZE);
                }
            }
            case REMOVE -> {
                slice(batch, 0, leftCut, 0, leftCut, -5);
                slice(batch, leftCut, rightCut, leftCut, rightCut, 7);
                slice(batch, rightCut, 1, rightCut, 1, -5);
            }
            case ALIGN -> {
                float left = repair.edge(End.LEFT), right = repair.edge(End.RIGHT);
                // More clean tape feeds in from the sides as the cut ends move inward.
                slice(batch, 0, leftCut, 0, left, 0);
                slice(batch, rightCut, 1, right, 1, 0);
            }
            case COMPLETE -> {
                batch.draw(spliced, x, y + TAPE_Y - 10, width, 20,
                    SPLICED_X, SPLICED_Y, SPLICED_WIDTH, SPLICED_HEIGHT, false, false);
            }
        }
        batch.setColor(Color.WHITE);
    }

    private void slice(Batch batch, float sourceLeft, float sourceRight, float left, float right, float offsetY) {
        int start = sourceColumn(sourceLeft), end = sourceColumn(sourceRight);
        batch.draw(damaged, track.getX() + left * track.getWidth(), track.getY() + TAPE_Y - TAPE_HEIGHT / 2 + offsetY,
            (right - left) * track.getWidth(), TAPE_HEIGHT,
            DAMAGED_X + start, DAMAGED_Y, end - start, DAMAGED_HEIGHT, false, false);
    }

    private static int sourceColumn(float position) { return Math.round(DAMAGED_WIDTH * position); }

    private void cutMarker(Batch batch, End end) {
        float position = repair.cut(end);
        if (position < 0) return;
        float x = track.getX() + track.getWidth() * position;
        float y = track.getY() + (end == End.LEFT ? leftGuideY : rightGuideY);
        drawCutGuide(batch, x, y, repair.cutError(end) ? ERROR : BRASS);
    }

    private void drawCutGuide(Batch batch, float x, float y, Color outline) {
        stroke(batch, x - 6, y - GUIDE_HALF_HEIGHT + 1, 12, 2, outline);
        for (int dash = -26; dash <= 22; dash += 12) stroke(batch, x - 1.5f, y + dash, 3, 6, outline);
        stroke(batch, x - 6, y + GUIDE_HALF_HEIGHT - 3, 12, 2, outline);
    }

    private void stroke(Batch batch, float x, float y, float width, float height, Color outline) {
        fill(batch, x - 1, y - 1, width + 2, height + 2, outline);
        fill(batch, x, y, width, height, CUT_INK);
    }

    private void fill(Batch batch, float x, float y, float width, float height, Color color) {
        batch.setColor(color);
        batch.draw(pixel, x, y, width, height);
    }

    Stage stage() { return stage; }

    void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        stage.getViewport().update(width, height, true);
        stage.getRoot().setPosition((stage.getWidth() - 640) / 2, (stage.getHeight() - 480) / 2);
    }

    void draw(float delta, boolean active) {
        track.stageToLocalCoordinates(stage.screenToStageCoordinates(pointer.set(Gdx.input.getX(), Gdx.input.getY())));
        showScissors(active && repair.step() == Step.CUT && pointer.x >= 0 && pointer.x < track.getWidth()
            && pointer.y >= 0 && pointer.y < track.getHeight());
        stage.getViewport().apply();
        stage.act(delta);
        stage.draw();
    }

    boolean consumeFinish() {
        boolean requested = finishRequested;
        finishRequested = false;
        return requested;
    }

    void clearCommands() {
        stage.cancelTouchFocus();
        dragged = null;
        finishRequested = false;
        showScissors(false);
    }

    private void showScissors(boolean show) {
        if (scissorsVisible == show) return;
        scissorsVisible = show;
        Gdx.graphics.setSystemCursor(show ? Cursor.SystemCursor.None : Cursor.SystemCursor.Arrow);
    }

    @Override public void dispose() {
        clearCommands();
        stage.dispose();
        pixel.dispose();
    }
}
