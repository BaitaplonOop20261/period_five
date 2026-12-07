package com.room304.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.room304.assets.GameAssets;
import com.room304.story.GameState.Ending;
import com.room304.story.SaveStore;
import com.room304.story.StoryContent;
import com.room304.ui.PixelFrame;
import com.room304.ui.UiFont;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** A shared, read-only achievement chart for the lobby and pause menu. */
public final class AchievementView implements Disposable {
    private static final float PANEL_WIDTH = 724, PANEL_HEIGHT = 350;
    private static final float GRAPH_INSET = 18, GRAPH_WIDTH = PANEL_WIDTH - 2 * GRAPH_INSET, GRAPH_HEIGHT = 266;
    private static final float NODE_SIZE = 60;
    private static final int GRID_SPACING = 23;
    private static final float FIRST_FORK = 184, SECOND_FORK = 296;
    private static final float SUFFOCATION_FORK = 136;
    private static final float START_PAN_Y = -86, MIN_PAN_Y = -128, MAX_PAN_Y = 72;
    private static final float DETAIL_WIDTH = 226, SUMMARY_DETAIL_WIDTH = 244;
    private static final Color PAPER = Color.valueOf("221D19");
    private static final Color PANEL = Color.valueOf("211C19");
    private static final Color INSET = Color.valueOf("2B241F");
    private static final Color LINE = Color.valueOf("544439");
    private static final Color GOLD = Color.valueOf("DDB579");
    private static final Color PALE = Color.valueOf("F2E5CE");
    private static final Color MUTED = Color.valueOf("B8A795");
    private static final Color GRAPH_PAPER = Color.valueOf("29231F");
    private static final Color GRAPH_GRID = Color.valueOf("342B25");
    private static final Color GRAPH_GRID_MAJOR = Color.valueOf("3C3129");
    private static final Color CONNECTION = Color.valueOf("796454");
    private static final Color COMPLETED_CONNECTION = Color.valueOf("BC935B");
    private static final Ending[] ROUTES = {Ending.A, Ending.B, Ending.C};

    private record Node(String id, Ending ending, float x, float y) {}
    private record Tooltip(String title, String annotation, String summary) {}

    private static final Node BEGIN = new Node("begin", Ending.NONE, 54, 228);
    private static final Node INITIAL = new Node("initial", Ending.NONE, 294, 228);
    private static final Node SUFFOCATION = new Node("suffocation", Ending.NONE, 230, 310);
    private static final Node B = new Node("b", Ending.B, 294, 228);
    private static final Node A = new Node("a", Ending.A, 394, 148);
    private static final Node C = new Node("c", Ending.C, 394, 38);
    private static final List<Node> NODES = List.of(BEGIN, INITIAL, SUFFOCATION, B, A, C);

    private final Stage stage = new Stage(new ExtendViewport(960, 540));
    private final Texture pixel;
    private final TextureRegion solid;
    private final BitmapFont font;
    private final SaveStore saves;
    private final StoryContent content;
    private final EnumSet<Ending> completed = EnumSet.noneOf(Ending.class);
    private final Map<Node, TextureRegionDrawable> icons = new HashMap<>();
    private final List<NodeTile> tiles = new ArrayList<>();
    private final Vector2 pointer = new Vector2();
    private final Group panel = new Group();
    private final Image dim;
    private final Graph graph;
    private final Group detail = new Group();
    private final Image detailFrame;
    private final Label title;
    private final Label annotation;
    private final Label summary;
    private final PixelFrame tileOpen, tileEarned, tileLocked, tileLockedHovered, tileHovered;
    private Node hovered;
    private boolean suffocationEarned;

    public AchievementView(GameAssets assets, StoryContent content, SaveStore saves, Runnable back) {
        this.saves = saves;
        this.content = content;
        font = UiFont.create(Gdx.files.internal(assets.catalog().path("font.ui")), 28);
        Pixmap white = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        try {
            white.setColor(Color.WHITE);
            white.fill();
            pixel = new Texture(white);
        } finally {
            white.dispose();
        }
        solid = new TextureRegion(pixel);
        try {
            for (Node node : NODES) {
                if (node == INITIAL || node == SUFFOCATION) continue;
                Texture icon = assets.optionalTexture("ui.achievement." + node.id());
                if (icon != null) icons.put(node, new TextureRegionDrawable(new TextureRegion(icon)));
            }
            icons.put(SUFFOCATION, new TextureRegionDrawable(assets.animation("fx.fire.small").getKeyFrames()[0]));
        } catch (RuntimeException e) {
            dispose();
            throw e;
        }

        dim = rectangle(new Color(.025f, .018f, .016f, .80f));
        stage.addActor(dim);
        panel.setName("achievement-view");
        panel.setSize(PANEL_WIDTH, PANEL_HEIGHT);
        stage.addActor(panel);
        place(panel, image(frame(PANEL, Color.valueOf("917451"), true)), 0, 0, PANEL_WIDTH, PANEL_HEIGHT);

        tileOpen = frame(INSET, Color.valueOf("856D59"), false);
        tileEarned = frame(Color.valueOf("3F3021"), GOLD, true);
        tileLocked = frame(Color.valueOf("343434"), Color.valueOf("777777"), false);
        tileLockedHovered = frame(Color.valueOf("3C3C3C"), Color.valueOf("A5A5A5"), false);
        tileHovered = frame(Color.valueOf("413227"), Color.valueOf("F4CE8E"), true);

        place(panel, label(content.text("UI-ACHIEVEMENTS"), 1f, PALE), 22, 298, 500, 34);
        graph = new Graph();
        place(panel, graph, GRAPH_INSET, GRAPH_INSET, GRAPH_WIDTH, GRAPH_HEIGHT);

        detail.setName("achievement-detail");
        detail.setTouchable(Touchable.disabled);
        detail.setVisible(false);
        panel.addActor(detail);
        detailFrame = image(frame(PAPER, GOLD, false));
        detail.addActor(detailFrame);
        title = label("", .63f, PALE);
        title.setName("achievement-detail-title");
        title.setWrap(true);
        title.setAlignment(Align.topLeft);
        detail.addActor(title);
        annotation = label("", .54f, MUTED);
        annotation.setName("achievement-detail-body");
        annotation.setWrap(true);
        annotation.setAlignment(Align.topLeft);
        detail.addActor(annotation);
        summary = label("", .50f, PALE);
        summary.setName("achievement-detail-summary");
        summary.setWrap(true);
        summary.setAlignment(Align.topLeft);
        detail.addActor(summary);

        stage.addCaptureListener(new InputListener() {
            @Override public boolean keyDown(InputEvent event, int keycode) {
                if (keycode != Input.Keys.ESCAPE) return false;
                back.run();
                return true;
            }
        });
        resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    public Stage stage() { return stage; }

    public void show() {
        completed.clear();
        for (Ending ending : ROUTES) {
            if (saves.hasCompletedEnding(ending)) completed.add(ending);
        }
        suffocationEarned = saves.hasSuffocationAchievement();
        hovered = null;
        graph.reset();
        refresh();
    }

    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        stage.getViewport().update(width, height, true);
        dim.setSize(stage.getWidth(), stage.getHeight());
        panel.setPosition(Math.round((stage.getWidth() - PANEL_WIDTH) / 2), Math.round((stage.getHeight() - PANEL_HEIGHT) / 2));
    }

    public void render() {
        stage.getViewport().apply();
        // Track the cursor even while a mouse button is held or the window is resized.
        stage.screenToStageCoordinates(pointer.set(Gdx.input.getX(), Gdx.input.getY()));
        Actor actor = stage.hit(pointer.x, pointer.y, true);
        Node node = !graph.dragging && actor instanceof NodeTile tile ? tile.node : null;
        if (hovered != node) {
            hovered = node;
            refresh();
        }
        stage.draw();
    }

    private boolean visible(Node node) {
        boolean any = completed.contains(Ending.A) || completed.contains(Ending.B);
        return switch (node.id()) {
            case "begin", "suffocation" -> true;
            case "initial" -> !any;
            case "a", "b" -> any;
            case "c" -> completed.contains(Ending.A) && completed.contains(Ending.B);
            default -> throw new IllegalArgumentException("Unknown achievement node: " + node.id());
        };
    }

    private boolean earned(Node node) { return node == SUFFOCATION ? suffocationEarned : completed.contains(node.ending()); }

    private void refresh() {
        for (NodeTile tile : tiles) tile.refresh();
        Tooltip tooltip = hovered == null ? null : tooltip(hovered);
        detail.setVisible(tooltip != null);
        if (tooltip == null) return;

        float width = tooltip.summary().isEmpty() ? DETAIL_WIDTH : SUMMARY_DETAIL_WIDTH;
        float textWidth = width - 24;
        float summaryHeight = measureTooltipText(summary, tooltip.summary(), textWidth);
        float annotationHeight = measureTooltipText(annotation, tooltip.annotation(), textWidth);
        float titleHeight = measureTooltipText(title, tooltip.title(), textWidth);
        float annotationY = 10 + (summaryHeight > 0 ? summaryHeight + 8 : 0);
        float titleY = annotationY + annotationHeight + (titleHeight > 0 ? 4 : 0);
        float height = titleY + titleHeight + 10;
        summary.setBounds(12, 10, textWidth, summaryHeight);
        annotation.setBounds(12, annotationY, textWidth, annotationHeight);
        title.setBounds(12, titleY, textWidth, titleHeight);
        detailFrame.setSize(width, height);
        detail.setSize(width, height);
        graph.positionDetail(hovered);
    }

    private static float measureTooltipText(Label label, String text, float width) {
        label.setText(text);
        label.setWidth(width);
        label.setVisible(!text.isEmpty());
        return label.isVisible() ? (float)Math.ceil(label.getPrefHeight()) : 0;
    }

    private String earnedTitle(Node node) {
        String titleId = switch (node.ending()) {
            case A -> "A-02-MAIN-TXT10";
            case B -> "B-02-MAIN-TXT07";
            case C -> "C-02-MAIN-TXT17";
            case NONE -> throw new IllegalArgumentException("The beginning is not an ending");
        };
        String text = content.text(titleId).toLowerCase(Locale.forLanguageTag("vi"));
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    private Tooltip tooltip(Node node) {
        if (node == INITIAL) return new Tooltip("", "Có lẽ hôm nay là một ngày bình thường thôi", "");
        if (node == SUFFOCATION) {
            return suffocationEarned ? new Tooltip(content.text("UI-ACHIEVEMENT-SUFFOCATION"),
                content.text("UI-ACHIEVEMENT-ANNOTATION-SUFFOCATION"), content.text("UI-ACHIEVEMENT-SUMMARY-SUFFOCATION"))
                : new Tooltip("", "???", "");
        }
        if (!earned(node)) return node == C ? new Tooltip("", "???", "") : null;
        String annotation = switch (node.ending()) {
            case A -> "Sự thật động trời";
            case B -> "Mọi thứ đã trở lại bình thường, nhưng còn sự thật?";
            case C -> "Mãi mãi bị lời nguyền giam cầm";
            case NONE -> throw new IllegalArgumentException("The beginning is not an ending");
        };
        String summary = content.text("UI-ACHIEVEMENT-SUMMARY-" + node.ending().name());
        return new Tooltip(earnedTitle(node), annotation, summary);
    }

    private PixelFrame frame(Color fill, Color border, boolean decorated) {
        return new PixelFrame(solid, fill, border, decorated);
    }

    private Image image(PixelFrame drawable) {
        Image image = new Image(drawable);
        image.setTouchable(Touchable.disabled);
        return image;
    }

    private Image rectangle(Color color) {
        Image image = new Image(new TextureRegionDrawable(solid));
        image.setColor(color);
        image.setTouchable(Touchable.disabled);
        return image;
    }

    private Label label(String text, float scale, Color color) {
        Label label = new Label(text, new Label.LabelStyle(font, color));
        UiFont.scale(label, scale);
        label.setTouchable(Touchable.disabled);
        return label;
    }

    private static void place(Group group, Actor actor, float x, float y, float width, float height) {
        actor.setBounds(x, y, width, height);
        group.addActor(actor);
    }

    @Override public void dispose() {
        stage.dispose();
        font.dispose();
        pixel.dispose();
    }

    private final class NodeTile extends Group {
        private final Node node;
        private final Image border = new Image();
        private final Image icon = new Image();
        private final Label glyph;
        private final Image pin = rectangle(GOLD);

        private NodeTile(Node node) {
            this.node = node;
            setName("achievement-node-" + node.id());
            setTransform(false);
            setBounds(node.x() - NODE_SIZE / 2, node.y() - NODE_SIZE / 2, NODE_SIZE, NODE_SIZE);
            border.setTouchable(Touchable.disabled);
            icon.setName(getName() + "-art");
            icon.setTouchable(Touchable.disabled);
            icon.setScaling(Scaling.fit);
            glyph = label("", .88f, Color.WHITE);
            glyph.setName(getName() + "-glyph");
            glyph.setAlignment(Align.center);
            place(this, border, 0, 0, NODE_SIZE, NODE_SIZE);
            if (node == BEGIN) {
                place(this, icon, 10, 16, 40, 40);
                UiFont.scale(glyph, .46f);
                place(this, glyph, 4, 2, 52, 17);
            } else {
                place(this, icon, 5, 5, 50, 50);
                place(this, glyph, 0, 0, NODE_SIZE, NODE_SIZE);
            }
            icon.setDrawable(icons.get(node));
            place(this, pin, NODE_SIZE - 9, NODE_SIZE - 9, 7, 7);
        }

        private void refresh() {
            setVisible(AchievementView.this.visible(node));
            boolean highlighted = node == hovered;
            boolean isEarned = earned(node);
            boolean concealed = node != BEGIN && !isEarned;
            border.setDrawable(concealed ? (highlighted ? tileLockedHovered : tileLocked)
                : highlighted ? tileHovered : isEarned ? tileEarned : tileOpen);
            boolean showArt = !concealed && icon.getDrawable() != null;
            icon.setVisible(showArt);
            glyph.setText(node == BEGIN ? "Begin" : concealed ? "?" : node.ending().name());
            glyph.setColor(concealed ? Color.LIGHT_GRAY : PALE);
            glyph.setVisible(node == BEGIN || !showArt);
            pin.setVisible(isEarned);
        }
    }

    private final class Graph extends Group {
        private final Group tree = new Group() {
            @Override protected void drawChildren(Batch batch, float parentAlpha) {
                if (visible(INITIAL)) {
                    drawBranch(batch, BEGIN.x() + NODE_SIZE / 2, BEGIN.y(), INITIAL, CONNECTION);
                } else {
                    drawBranch(batch, BEGIN.x() + NODE_SIZE / 2, BEGIN.y(), B, edgeColor(B));
                    drawBranch(batch, FIRST_FORK, B.y(), A, edgeColor(A));
                    if (visible(C)) drawBranch(batch, SECOND_FORK, A.y(), C, edgeColor(C));
                }
                drawBranch(batch, SUFFOCATION_FORK, BEGIN.y(), SUFFOCATION, edgeColor(SUFFOCATION));
                super.drawChildren(batch, parentAlpha);
            }
        };
        private float startX, startY, startPanX, startPanY;
        private int dragPointer = -1;
        private boolean dragging;

        private Graph() {
            setName("achievement-graph");
            tree.setName("achievement-tree");
            tree.setSize(GRAPH_WIDTH, GRAPH_HEIGHT);
            addActor(tree);
            for (Node node : NODES) {
                NodeTile tile = new NodeTile(node);
                tiles.add(tile);
                tree.addActor(tile);
            }
            addListener(new InputListener() {
                @Override public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                    if (dragPointer != -1 || (button != Input.Buttons.LEFT && button != Input.Buttons.MIDDLE)) return false;
                    dragPointer = pointer;
                    startX = x;
                    startY = y;
                    startPanX = tree.getX();
                    startPanY = tree.getY();
                    return true;
                }
                @Override public void touchDragged(InputEvent event, float x, float y, int pointer) {
                    if (pointer != dragPointer) return;
                    float dx = x - startX, dy = y - startY;
                    if (!dragging && dx * dx + dy * dy < 16) return;
                    dragging = true;
                    tree.setPosition(MathUtils.clamp(startPanX + dx, -94, 94),
                        MathUtils.clamp(startPanY + dy, MIN_PAN_Y, MAX_PAN_Y));
                }
                @Override public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                    if (pointer != dragPointer) return;
                    dragPointer = -1;
                    dragging = false;
                }
            });
        }

        private void reset() {
            stage.cancelTouchFocus();
            dragPointer = -1;
            dragging = false;
            tree.setPosition(0, START_PAN_Y);
        }

        @Override public Actor hit(float x, float y, boolean touchable) {
            return x >= 0 && y >= 0 && x < getWidth() && y < getHeight() ? super.hit(x, y, touchable) : null;
        }

        @Override public void draw(Batch batch, float parentAlpha) {
            applyTransform(batch, computeTransform());
            float previous = batch.getPackedColor();
            batch.setColor(GRAPH_PAPER);
            batch.draw(solid, 0, 0, getWidth(), getHeight());
            drawGrid(batch, getWidth(), getHeight(), false);
            drawGrid(batch, getHeight(), getWidth(), true);
            batch.flush();
            if (clipBegin(0, 0, getWidth(), getHeight())) {
                drawChildren(batch, parentAlpha);
                batch.flush();
                clipEnd();
            }
            batch.setColor(LINE);
            batch.draw(solid, 0, 0, getWidth(), 1);
            batch.draw(solid, 0, getHeight() - 1, getWidth(), 1);
            batch.draw(solid, 0, 0, 1, getHeight());
            batch.draw(solid, getWidth() - 1, 0, 1, getHeight());
            batch.setPackedColor(previous);
            resetTransform(batch);
        }

        private void drawGrid(Batch batch, float length, float across, boolean horizontal) {
            for (int line = 0; line < length; line += GRID_SPACING) {
                batch.setColor(line % (4 * GRID_SPACING) == 0 ? GRAPH_GRID_MAJOR : GRAPH_GRID);
                if (horizontal) batch.draw(solid, 0, line, across, 1);
                else batch.draw(solid, line, 0, 1, across);
            }
        }

        private Color edgeColor(Node node) { return earned(node) ? COMPLETED_CONNECTION : CONNECTION; }

        private void drawBranch(Batch batch, float start, float sourceY, Node to, Color color) {
            float previous = batch.getPackedColor();
            float end = to.x() - NODE_SIZE / 2;
            float targetY = to.y();
            batch.setColor(color);
            if (sourceY != targetY) {
                batch.draw(solid, start - 1, Math.min(sourceY, targetY), 2, Math.abs(sourceY - targetY));
            }
            batch.draw(solid, start - 1, targetY - 1, end - start - 5, 2);
            for (int i = 0; i < 6; i++) {
                batch.draw(solid, end - 6 + i, targetY - 6 + i, 1, 12 - 2 * i);
            }
            batch.setPackedColor(previous);
        }

        private void positionDetail(Node node) {
            float margin = NODE_SIZE / 2 + 14;
            // Keep tall tooltips on the upper branches clear of the ending tiles below.
            float x = tree.getX() + (node == B || node == SUFFOCATION ? A.x() : node.x()) + margin;
            x = MathUtils.clamp(x, 6, getWidth() - detail.getWidth() - 6);
            float y = MathUtils.clamp(tree.getY() + node.y() - detail.getHeight() / 2, 6, getHeight() - detail.getHeight() - 6);
            detail.setPosition(getX() + Math.round(x), getY() + Math.round(y));
        }
    }
}
