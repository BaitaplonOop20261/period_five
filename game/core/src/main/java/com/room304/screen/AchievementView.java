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
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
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
import java.util.EnumMap;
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
    private static final float FIRST_FORK = 184, SECOND_FORK = 296, DETAIL_WIDTH = 226;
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
    private record Tooltip(String title, String text) {}

    private static final Node BEGIN = new Node("begin", Ending.NONE, 54, 228);
    private static final Node INITIAL = new Node("initial", Ending.NONE, 294, 228);
    private static final Node B = new Node("b", Ending.B, 294, 228);
    private static final Node A = new Node("a", Ending.A, 394, 148);
    private static final Node C = new Node("c", Ending.C, 394, 38);
    private static final List<Node> NODES = List.of(BEGIN, INITIAL, B, A, C);

    private final Stage stage = new Stage(new ExtendViewport(960, 540));
    private final Texture pixel;
    private final TextureRegion solid;
    private final BitmapFont font;
    private final SaveStore saves;
    private final StoryContent content;
    private final EnumSet<Ending> completed = EnumSet.noneOf(Ending.class);
    private final EnumMap<Ending, TextureRegionDrawable> icons = new EnumMap<>(Ending.class);
    private final Map<Node, NodeTile> tiles = new HashMap<>();
    private final Group panel = new Group();
    private final Image dim;
    private final Graph graph;
    private final Group detail = new Group();
    private final Image detailFrame;
    private final Label title;
    private final Label body;
    private final PixelFrame tileOpen, tileEarned, tileLocked, tileLockedFocused, tileSelected;
    private Node selected = BEGIN;
    private Node hovered;
    private boolean keyboardDetails;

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
                if (node == INITIAL) continue;
                Texture icon = assets.optionalTexture("ui.achievement." + node.id());
                if (icon != null) icons.put(node.ending(), new TextureRegionDrawable(new TextureRegion(icon)));
            }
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
        tileLockedFocused = frame(Color.valueOf("3C3C3C"), Color.valueOf("A5A5A5"), false);
        tileSelected = frame(Color.valueOf("413227"), Color.valueOf("F4CE8E"), true);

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
        body = label("", .54f, MUTED);
        body.setName("achievement-detail-body");
        body.setWrap(true);
        body.setAlignment(Align.topLeft);
        detail.addActor(body);

        TextButton backButton = button(content.text("UI-BACK"), back);
        backButton.setName("achievement-back");
        place(panel, backButton, PANEL_WIDTH - GRAPH_INSET - 106, 302, 106, 27);
        stage.addCaptureListener(new InputListener() {
            @Override public boolean keyDown(InputEvent event, int keycode) {
                return switch (keycode) {
                    case Input.Keys.ESCAPE -> { back.run(); yield true; }
                    case Input.Keys.ENTER, Input.Keys.SPACE -> { select(hovered == null ? selected : hovered, true); yield true; }
                    case Input.Keys.LEFT, Input.Keys.A -> { moveSelection(-1, 0); yield true; }
                    case Input.Keys.RIGHT, Input.Keys.D -> { moveSelection(1, 0); yield true; }
                    case Input.Keys.UP, Input.Keys.W -> { moveSelection(0, 1); yield true; }
                    case Input.Keys.DOWN, Input.Keys.S -> { moveSelection(0, -1); yield true; }
                    case Input.Keys.TAB -> {
                        List<Node> visible = NODES.stream().filter(AchievementView.this::visible).toList();
                        int index = visible.indexOf(selected);
                        int direction = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT)
                            || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT) ? -1 : 1;
                        select(visible.get(Math.floorMod(index + direction, visible.size())), true);
                        yield true;
                    }
                    case Input.Keys.HOME -> { graph.reset(); yield true; }
                    case Input.Keys.EQUALS, Input.Keys.NUMPAD_ADD -> { graph.zoomAtCenter(1.18f); yield true; }
                    case Input.Keys.MINUS, Input.Keys.NUMPAD_SUBTRACT -> { graph.zoomAtCenter(.85f); yield true; }
                    default -> false;
                };
            }
        });
        resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    public Stage stage() { return stage; }

    public void show() {
        stage.cancelTouchFocus();
        completed.clear();
        for (Ending ending : ROUTES) {
            if (saves.hasCompletedEnding(ending)) completed.add(ending);
        }
        graph.reset();
        select(BEGIN, false);
        stage.setKeyboardFocus(graph);
        stage.setScrollFocus(graph);
    }

    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        stage.getViewport().update(width, height, true);
        dim.setSize(stage.getWidth(), stage.getHeight());
        panel.setPosition(Math.round((stage.getWidth() - PANEL_WIDTH) / 2), Math.round((stage.getHeight() - PANEL_HEIGHT) / 2));
    }

    public void render(float delta) {
        stage.getViewport().apply();
        stage.act(Math.max(0, delta));
        stage.draw();
    }

    private boolean visible(Node node) {
        boolean any = completed.contains(Ending.A) || completed.contains(Ending.B);
        return switch (node.id()) {
            case "begin" -> true;
            case "initial" -> !any;
            case "a", "b" -> any;
            case "c" -> completed.contains(Ending.A) && completed.contains(Ending.B);
            default -> throw new IllegalArgumentException("Unknown achievement node: " + node.id());
        };
    }

    private boolean earned(Node node) { return completed.contains(node.ending()); }

    private void select(Node node, boolean reveal) {
        selected = node;
        hovered = null;
        keyboardDetails = reveal;
        if (reveal) graph.keepVisible(node);
        refresh();
    }

    private void hover(Node node) {
        if (hovered == node && !keyboardDetails) return;
        hovered = node;
        keyboardDetails = false;
        refresh();
    }

    private void refresh() {
        for (NodeTile tile : tiles.values()) tile.refresh();
        Node active = keyboardDetails ? selected : hovered;
        Tooltip tooltip = active == null ? null : tooltip(active);
        detail.setVisible(tooltip != null);
        if (tooltip == null) return;

        float textWidth = DETAIL_WIDTH - 24;
        boolean showTitle = !tooltip.title().isEmpty();
        title.setText(tooltip.title());
        title.setWidth(textWidth);
        title.setVisible(showTitle);
        body.setText(tooltip.text());
        body.setWidth(textWidth);
        float bodyHeight = (float)Math.ceil(body.getPrefHeight());
        float titleHeight = showTitle ? (float)Math.ceil(title.getPrefHeight()) + 4 : 0;
        float height = 20 + bodyHeight + titleHeight;
        body.setBounds(12, 10, textWidth, bodyHeight);
        title.setBounds(12, 10 + bodyHeight + 4, textWidth, titleHeight);
        detailFrame.setSize(DETAIL_WIDTH, height);
        detail.setSize(DETAIL_WIDTH, height);
        graph.positionDetail(active);
    }

    private String earnedTitle(Node node) {
        String titleId = switch (node.ending()) {
            case A -> "A-02-MAIN-TXT10";
            case B -> "B-02-MAIN-TXT06";
            case C -> "C-02-MAIN-TXT15";
            case NONE -> throw new IllegalArgumentException("The beginning is not an ending");
        };
        String text = content.text(titleId).toLowerCase(Locale.forLanguageTag("vi"));
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    private Tooltip tooltip(Node node) {
        if (node == INITIAL) return new Tooltip("", "Có lẽ hôm nay là một ngày bình thường thôi");
        if (!earned(node)) return node == C ? new Tooltip("", "???") : null;
        String annotation = switch (node.ending()) {
            case A -> "Sự thật động trời";
            case B -> "Mọi thứ đã trở lại bình thường, nhưng còn sự thật?";
            case C -> "Mãi mãi bị lời nguyền giam cầm";
            case NONE -> throw new IllegalArgumentException("The beginning is not an ending");
        };
        return new Tooltip(earnedTitle(node), annotation);
    }

    private void moveSelection(float dx, float dy) {
        Node next = selected;
        float best = Float.POSITIVE_INFINITY;
        for (Node candidate : NODES) {
            if (candidate == selected || !visible(candidate)) continue;
            float x = candidate.x() - selected.x(), y = candidate.y() - selected.y();
            float forward = x * dx + y * dy;
            float across = x * dy - y * dx;
            if (forward <= 0) continue;
            float score = forward + Math.abs(across) * 1.75f;
            if (score < best) {
                next = candidate;
                best = score;
            }
        }
        select(next, true);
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

    private TextButton button(String text, Runnable action) {
        var style = new TextButton.TextButtonStyle(frame(INSET, LINE, false), frame(PAPER, GOLD, false),
            null, font);
        style.over = frame(INSET, GOLD, false);
        style.fontColor = PALE;
        style.overFontColor = GOLD;
        TextButton button = new TextButton(text, style);
        button.pad(0);
        UiFont.scale(button.getLabel(), .50f);
        button.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) { action.run(); }
        });
        return button;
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
            if (node != INITIAL) icon.setDrawable(icons.get(node.ending()));
            place(this, pin, NODE_SIZE - 9, NODE_SIZE - 9, 7, 7);
        }

        private void refresh() {
            setVisible(AchievementView.this.visible(node));
            boolean highlighted = node == selected || node == hovered;
            boolean isEarned = earned(node);
            boolean concealed = node != BEGIN && !isEarned;
            border.setDrawable(concealed ? (highlighted ? tileLockedFocused : tileLocked)
                : highlighted ? tileSelected : isEarned ? tileEarned : tileOpen);
            boolean showArt = !concealed && icon.getDrawable() != null;
            icon.setVisible(showArt);
            glyph.setText(node == BEGIN ? "Begin" : concealed ? "?" : node.ending().name());
            glyph.setColor(concealed ? Color.LIGHT_GRAY : PALE);
            glyph.setVisible(node == BEGIN || !showArt);
            pin.setVisible(isEarned);
        }
    }

    /** Owns the chart camera and bounds pointer events to the visible canvas. */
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
                super.drawChildren(batch, parentAlpha);
            }
        };
        private final Vector2 probe = new Vector2();
        private float zoom = 1;
        private float startX, startY, startPanX, startPanY;
        private boolean dragging;
        private int dragPointer = -1;

        private Graph() {
            setName("achievement-graph");
            tree.setName("achievement-tree");
            tree.setSize(GRAPH_WIDTH, GRAPH_HEIGHT);
            addActor(tree);
            for (Node node : NODES) {
                NodeTile tile = new NodeTile(node);
                tiles.put(node, tile);
                tree.addActor(tile);
            }
            addListener(new InputListener() {
                @Override public boolean mouseMoved(InputEvent event, float x, float y) {
                    if (dragPointer == -1) hover(nodeAt(x, y));
                    return true;
                }
                @Override public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                    if (pointer == -1 && (toActor == null || !toActor.isDescendantOf(Graph.this))) hover(null);
                }
                @Override public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                    if (dragPointer != -1 || (button != Input.Buttons.LEFT && button != Input.Buttons.MIDDLE)) return false;
                    dragPointer = pointer;
                    dragging = button == Input.Buttons.MIDDLE;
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
                    hover(null);
                    panTo(startPanX + dx, startPanY + dy);
                }
                @Override public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                    if (pointer != dragPointer) return;
                    dragPointer = -1;
                    if (dragging || event.isTouchFocusCancel() || !contains(x, y)) return;
                    Node node = nodeAt(x, y);
                    if (node != null) {
                        select(node, false);
                        hover(node);
                    }
                }
                @Override public boolean scrolled(InputEvent event, float x, float y, float amountX, float amountY) {
                    if (amountY == 0) return false;
                    zoomAt(x, y, (float)Math.pow(1.18f, -amountY));
                    return true;
                }
            });
        }

        @Override public Actor hit(float x, float y, boolean touchable) {
            return contains(x, y) ? super.hit(x, y, touchable) : null;
        }

        private boolean contains(float x, float y) { return x >= 0 && y >= 0 && x < getWidth() && y < getHeight(); }

        @Override public void draw(Batch batch, float parentAlpha) {
            applyTransform(batch, computeTransform());
            float previous = batch.getPackedColor();
            batch.setColor(GRAPH_PAPER);
            batch.draw(solid, 0, 0, getWidth(), getHeight());
            float spacing = 23 * zoom;
            drawGrid(batch, spacing, tree.getX(), getWidth(), getHeight(), false);
            drawGrid(batch, spacing, tree.getY(), getHeight(), getWidth(), true);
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

        private void drawGrid(Batch batch, float spacing, float pan, float length, float across, boolean horizontal) {
            int first = (int)Math.ceil(-pan / spacing);
            for (int i = first; pan + i * spacing < length; i++) {
                float line = Math.round(pan + i * spacing);
                batch.setColor(i % 4 == 0 ? GRAPH_GRID_MAJOR : GRAPH_GRID);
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

        private Node nodeAt(float x, float y) {
            probe.set(x, y);
            tree.parentToLocalCoordinates(probe);
            for (Node node : NODES) {
                NodeTile tile = tiles.get(node);
                if (!tile.isVisible()) continue;
                if (probe.x >= tile.getX() && probe.x <= tile.getRight()
                    && probe.y >= tile.getY() && probe.y <= tile.getTop()) return node;
            }
            return null;
        }

        private void positionDetail(Node node) {
            float centerX = tree.getX() + node.x() * zoom;
            float centerY = tree.getY() + node.y() * zoom;
            float margin = NODE_SIZE * zoom / 2 + 14;
            float x = centerX + margin;
            if (node == B) x = tree.getX() + A.x() * zoom + margin;
            if (x + detail.getWidth() > getWidth() - 6) x = centerX - margin - detail.getWidth();
            x = MathUtils.clamp(x, 6, getWidth() - detail.getWidth() - 6);
            float y = MathUtils.clamp(centerY - detail.getHeight() / 2, 6, getHeight() - detail.getHeight() - 6);
            detail.setPosition(getX() + Math.round(x), getY() + Math.round(y));
        }

        private void reset() {
            stage.cancelTouchFocus(this);
            dragPointer = -1;
            zoom = 1;
            tree.setScale(1);
            tree.setPosition(0, 0);
            hover(null);
        }

        private void zoomAtCenter(float multiplier) { zoomAt(getWidth() / 2, getHeight() / 2, multiplier); }

        private void zoomAt(float x, float y, float multiplier) {
            x = MathUtils.clamp(x, 0, getWidth());
            y = MathUtils.clamp(y, 0, getHeight());
            float next = MathUtils.clamp(zoom * multiplier, .80f, 1.65f);
            float ratio = next / zoom;
            zoom = next;
            tree.setScale(zoom);
            panTo(x - (x - tree.getX()) * ratio, y - (y - tree.getY()) * ratio);
            hover(null);
        }

        private void panTo(float x, float y) {
            float gapX = getWidth() - tree.getWidth() * zoom;
            float gapY = getHeight() - tree.getHeight() * zoom;
            tree.setPosition(MathUtils.clamp(x, Math.min(0, gapX) - 94, Math.max(0, gapX) + 94),
                MathUtils.clamp(y, Math.min(0, gapY) - 72, Math.max(0, gapY) + 72));
        }

        private void keepVisible(Node node) {
            float x = tree.getX() + node.x() * zoom;
            float y = tree.getY() + node.y() * zoom;
            panTo(tree.getX() + MathUtils.clamp(x, 64, getWidth() - 64) - x,
                tree.getY() + MathUtils.clamp(y, 45, getHeight() - 54) - y);
        }
    }
}
