package com.room304.dialogue;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.room304.ui.UiFont;

/** HUD emits commands; it never advances dialogue or changes gameplay state. */
public final class DialogueHud extends Group {
    static final float MENU_WIDTH = 72;
    private final TextButton next;
    private final TextButton skip;
    private final Image arrow;
    private boolean continueRequested;
    private boolean skipRequested;
    private boolean menuRequested;

    DialogueHud(DialogueLayout layout, DialogueAssets assets,com.badlogic.gdx.scenes.scene2d.ui.Skin skin) {
        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = assets.font;
        buttonStyle.fontColor = new Color(.96f, .79f, .50f, 1);
        buttonStyle.disabledFontColor = new Color(.40f, .37f, .31f, 1);
        buttonStyle.up = assets.button;
        buttonStyle.over = assets.buttonFocus;
        buttonStyle.down = assets.buttonPressed;
        buttonStyle.disabled = assets.buttonDisabled;
        if(skin!=null&&skin.has("hud",TextButton.TextButtonStyle.class))buttonStyle=skin.get("hud",TextButton.TextButtonStyle.class);
        next = button("Tiếp tục", buttonStyle, layout.controlFontScale, () -> continueRequested = true);
        next.setName("dialogue-next");
        arrow = new Image(assets.arrow);
        arrow.setColor(.96f, .79f, .50f, 1);
        arrow.setTouchable(Touchable.disabled);
        next.add(arrow).size(5, 7).padLeft(5);
        skip = button("Bỏ qua", buttonStyle, layout.controlFontScale, () -> skipRequested = true);
        skip.setName("dialogue-skip");
        TextButton.TextButtonStyle menuStyle = new TextButton.TextButtonStyle(buttonStyle);
        menuStyle.fontColor = new Color(.76f, .72f, .65f, 1);
        menuStyle.up = assets.pixel.tint(Color.CLEAR);
        TextButton menu = button("Esc · Menu", menuStyle, layout.controlFontScale, () -> menuRequested = true);
        menu.setName("dialogue-menu");
        Table controls = new Table();
        controls.setName("dialogue-controls");
        controls.add(skip).size(76, layout.buttonHeight).padRight(layout.hudButtonGap);
        controls.add(next).size(layout.controlsWidth, layout.buttonHeight).padRight(layout.hudButtonGap);
        controls.add(menu).size(MENU_WIDTH, layout.buttonHeight);
        controls.pack();
        controls.setPosition(layout.width - layout.controlsRight - controls.getWidth(), layout.controlsBottom);
        addActor(controls);
    }

    private TextButton button(String text, TextButton.TextButtonStyle style, float scale, Runnable request) {
        TextButton button = new TextButton(text, style);
        UiFont.scale(button.getLabel(), scale);
        button.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) { request.run(); }
        });
        return button;
    }

    void showProgress(boolean complete, boolean choices, boolean skippable) {
        next.setText(choices ? "Chọn câu" : complete ? "Tiếp tục" : "Skip");
        arrow.setVisible(complete && !choices);
        next.setDisabled(choices);
        skip.setDisabled(!skippable);
    }
    public boolean consumeContinueRequest() {
        boolean request = continueRequested; continueRequested = false; return request;
    }
    public boolean consumeSkipRequest() { boolean request=skipRequested;skipRequested=false;return request; }
    public boolean consumeMenuRequest() {
        boolean request = menuRequested; menuRequested = false; return request;
    }
    void clearRequests() { continueRequested = false; menuRequested = false;skipRequested=false; }
}
