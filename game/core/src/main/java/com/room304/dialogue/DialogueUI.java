package com.room304.dialogue;

import com.room304.assets.GameAssets;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.room304.ui.UiFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.FitViewport;
import java.text.BreakIterator;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** One reusable Visual Novel presentation. All business commands return to GameScreen. */
public final class DialogueUI implements Disposable {
    private final DialogueLayout layout;
    private final DialogueAssets assets;
    private final com.badlogic.gdx.scenes.scene2d.ui.Skin skin;
    private final Stage stage;
    private final Table root = new Table();
    private final Image background = new Image();
    private final Image dim;
    private final Image inspection = new Image();
    private final Label inspectionTitle;
    private final Image avatarFrame;
    private final Image portrait = new Image();
    private final Image divider;
    private final Table phone = new Table();
    private final Label phoneSender;
    private final Label phoneStatus;
    private final Image[] messageBubbles = new Image[2];
    private final Label[] messageLabels = new Label[2];
    private boolean phoneMode;
    private final com.badlogic.gdx.math.Matrix4 screenProjection = new com.badlogic.gdx.math.Matrix4();
    private final Table nameplate = new Table();
    private final Label name;
    private final Label text;
    private final Label enter;
    private final Label hint;
    private final Label placeholder;
    private final Table choices = new Table();
    private final ScrollPane choicePane = new ScrollPane(choices);
    private final DialogueHud hud;
    private final GlyphLayout measure = new GlyphLayout();
    private final List<String> pages = new ArrayList<>();
    private Dialogue conversation;
    private DialogueLine line;
    private int pageIndex;
    private int[] characterEnds = new int[0];
    private float revealedCharacters;
    private int renderedCharacters = -1;
    private String choiceRequest;
    private final List<TextButton> choiceButtons = new ArrayList<>();
    private int selectedChoice;
    private long revision = -1;
    private String inspectionReference;

    public DialogueUI(DialogueLayout layout) {
        this(null, layout);
    }

    public DialogueUI(GameAssets sharedAssets, DialogueLayout layout) {
        this.layout = layout;
        assets = new DialogueAssets(sharedAssets, layout);try{skin=assets.skin();}catch(RuntimeException e){assets.dispose();throw e;}
        stage = new Stage(new FitViewport(layout.width, layout.height));
        root.setFillParent(true);
        root.setVisible(false);
        stage.addActor(root);

        background.setScaling(Scaling.fill);
        Container<Image> backgroundClip = new Container<>(background).fill();
        backgroundClip.setClip(true);
        backgroundClip.setName("dialogue-background");
        backgroundClip.setBounds(0, 0, layout.width, layout.height);
        backgroundClip.setTouchable(Touchable.disabled);
        root.addActor(backgroundClip);
        dim = new Image(assets.pixel);
        dim.setColor(0.02f, 0.025f, 0.04f, layout.dimAlpha);
        dim.setBounds(0, 0, layout.width, layout.height);
        dim.setTouchable(Touchable.disabled);
        root.addActor(dim);
        inspection.setScaling(Scaling.fit);
        inspection.setName("inspection-art");
        inspection.setTouchable(Touchable.disabled);
        inspection.setVisible(false);
        root.addActor(inspection);
        inspectionTitle = new Label("", new Label.LabelStyle(assets.font, new Color(.86f,.83f,.72f,1)));
        UiFont.scale(inspectionTitle, .74f);
        inspectionTitle.setAlignment(Align.center);
        inspectionTitle.setEllipsis(true);
        inspectionTitle.setBounds(24, layout.height-64, layout.width-48, 24);
        inspectionTitle.setTouchable(Touchable.disabled);
        inspectionTitle.setVisible(false);
        root.addActor(inspectionTitle);

        phone.setName("message-phone");
        phone.setBackground(assets.texture("ui.phone.shell"));
        phone.setTouchable(Touchable.disabled);
        phone.setVisible(false);
        root.addActor(phone);
        for (int i=0;i<2;i++) {
            messageBubbles[i]=phoneShape(new Color(.19f,.23f,.25f,1));
            messageLabels[i]=new Label("",new Label.LabelStyle(assets.font,new Color(.94f,.92f,.87f,1)));
            messageLabels[i].setName("phone-message-"+i);
            UiFont.scale(messageLabels[i],.8f);
            messageLabels[i].setWrap(true);
            messageLabels[i].setAlignment(Align.topLeft);
            messageLabels[i].setTouchable(Touchable.disabled);
            phone.addActor(messageLabels[i]);
        }
        phoneSender = new Label("Thầy Hùng",new Label.LabelStyle(assets.font,new Color(.96f,.94f,.90f,1)));
        phoneSender.setName("message-sender");
        phoneSender.setTouchable(Touchable.disabled);
        phone.addActor(phoneSender);
        phoneStatus = new Label("Tin nhắn",new Label.LabelStyle(assets.font,new Color(.64f,.69f,.74f,1)));
        UiFont.scale(phoneStatus,.65f);
        phoneStatus.setTouchable(Touchable.disabled);
        phone.addActor(phoneStatus);

        Image frame = new Image(com.room304.assets.GameAssets.skinDrawable(skin,"dialogue-frame",assets.frame));
        frame.setName("dialogue-frame");
        frame.setBounds(layout.frameMargin, layout.frameBottom, layout.width - layout.frameMargin * 2,
            frameTop() - layout.frameBottom);
        frame.setTouchable(Touchable.disabled);
        root.addActor(frame);

        divider = new Image(assets.pixel);
        divider.setColor(.60f, .46f, .27f, .42f);
        divider.setBounds(layout.textLeft, layout.controlsBottom + layout.buttonHeight + 7, layout.textWidth, 1);
        divider.setTouchable(Touchable.disabled);
        root.addActor(divider);

        avatarFrame = new Image(assets.avatarFrameDrawable);
        avatarFrame.setBounds(28, 24, 94, 122);
        avatarFrame.setTouchable(Touchable.disabled);
        avatarFrame.setVisible(false);
        root.addActor(avatarFrame);

        portrait.setScaling(Scaling.fit);
        portrait.setAlign(Align.bottom | Align.center);
        portrait.setTouchable(Touchable.disabled);
        portrait.setVisible(false);
        root.addActor(portrait);

        Label.LabelStyle bodyStyle = skin!=null&&skin.has("dialogue",Label.LabelStyle.class)?skin.get("dialogue",Label.LabelStyle.class):new Label.LabelStyle(assets.font, new Color(.96f, .94f, .90f, 1));
        text = new Label("", bodyStyle);
        text.setName("dialogue-text");
        text.setWrap(true);
        text.setAlignment(Align.topLeft);
        text.setBounds(layout.textLeft, layout.textBottom, layout.textWidth, textHeight());
        text.setTouchable(Touchable.disabled);
        root.addActor(text);
        name = new Label("", skin!=null&&skin.has("speaker",Label.LabelStyle.class)?skin.get("speaker",Label.LabelStyle.class):new Label.LabelStyle(assets.font, new Color(.94f, .76f, .47f, 1)));
        UiFont.scale(name, layout.nameFontScale);
        name.setEllipsis(true);
        name.setAlignment(Align.center);
        name.setTouchable(Touchable.disabled);
        nameplate.setName("dialogue-speaker");
        nameplate.setBackground(com.room304.assets.GameAssets.skinDrawable(skin,"speaker-frame",assets.nameplate));
        nameplate.pad(0);
        nameplate.add(name).grow().padLeft(14).padRight(14);
        nameplate.setTouchable(Touchable.disabled);
        root.addActor(nameplate);
        Label.LabelStyle hintStyle = new Label.LabelStyle(assets.font, new Color(.76f, .72f, .65f, 1));
        enter = new Label("Enter", new Label.LabelStyle(hintStyle));
        enter.getStyle().background = assets.nameplate;
        UiFont.scale(enter, layout.hintFontScale);
        enter.setAlignment(Align.center);
        enter.setBounds(layout.textLeft, layout.controlsBottom + 3, 36, layout.smallLabelHeight);
        enter.setTouchable(Touchable.disabled);
        root.addActor(enter);
        hint = new Label("", hintStyle);
        hint.setName("dialogue-hint");
        UiFont.scale(hint, layout.hintFontScale);
        hint.setEllipsis(true);
        hint.setBounds(layout.textLeft + 46, layout.controlsBottom + 3,
            layout.width - layout.controlsRight - layout.controlsWidth - DialogueHud.MENU_WIDTH
                - layout.hudButtonGap - layout.textLeft - 58, layout.smallLabelHeight);
        hint.setTouchable(Touchable.disabled);
        root.addActor(hint);
        placeholder = new Label("PORTRAIT TẠM", bodyStyle);
        UiFont.scale(placeholder, layout.placeholderFontScale);
        placeholder.setBounds((layout.width - layout.placeholderWidth) / 2,
            layout.height - layout.placeholderTop, layout.placeholderWidth, layout.smallLabelHeight);
        placeholder.setVisible(false);
        root.addActor(placeholder);
        choicePane.setScrollingDisabled(true, false);
        choicePane.setFadeScrollBars(false);
        root.addActor(choicePane);
        hud = new DialogueHud(layout, assets,skin);
        root.addActor(hud);
    }

    private Image phoneShape(Color color) {
        Image image=new Image(assets.rounded(color));
        image.setTouchable(Touchable.disabled);
        phone.addActor(image);
        return image;
    }

    private float textHeight() { return assets.font.getLineHeight() * layout.textRows; }
    private float frameTop() { return layout.textBottom + textHeight() + layout.nameGap; }
    public float worldClearance() { return (frameTop() + layout.nameplateHeight / 2) / layout.height; }

    /** Synchronize only in update; textures and labels are untouched in draw(). */
    public void present(DialogueController controller) {
        present(controller, null, null, null);
    }
    public void present(DialogueController controller, String documentBackground, String inspectionAsset, String objectName) {
        if (!controller.isActive()) { hide(); return; }
        if (controller.getLine().getText().isBlank()) { hide(); return; }
        root.setVisible(true);
        if (conversation != controller.getDialogue()) {
            detachSceneTextures();
            conversation = controller.getDialogue();
            line = null;
        }
        if(!Objects.equals(inspectionReference,inspectionAsset)) {
            inspectionReference=inspectionAsset;
            inspection.setDrawable(assets.texture(inspectionAsset));
        }
        phoneMode = "document.msg".equals(documentBackground) || "document.msg".equals(inspectionAsset);
        phone.setVisible(phoneMode);
        dim.setVisible(false);
        root.findActor("dialogue-frame").setVisible(!phoneMode);
        boolean inspecting=!phoneMode && inspection.getDrawable()!=null;
        dim.setColor(.02f,.025f,.04f,phoneMode?.86f:inspecting?.78f:layout.dimAlpha);
        inspectionTitle.setText(inspecting?escape(objectName==null?"Đồ vật":objectName):"");
        inspectionTitle.setVisible(inspecting);
        layoutInspection();
        if (line == controller.getLine() && revision == controller.getRevision()) return;
        revision = controller.getRevision();
        stage.cancelTouchFocus();
        hud.clearRequests();
        choiceRequest = null;
        line = controller.getLine();
        String path = line.getBackground() == null ? conversation.getBackground() : line.getBackground();
        TextureRegionDrawable backgroundTexture = assets.texture(path==null?documentBackground:path);
        background.setScaling(documentBackground!=null?Scaling.fit:Scaling.fill);
        background.setDrawable(backgroundTexture);
        background.setVisible(!phoneMode && !inspecting && backgroundTexture != null);
        DialogueSpeaker speaker = conversation.getSpeaker(line.getSpeakerId());
        String portraitPath = controller.getSpeakerPortraitTexturePath();
        TextureRegionDrawable portraitTexture = assets.texture(portraitPath);
        boolean usePlaceholder = portraitTexture == null && (speaker != null || portraitPath != null);
        if (usePlaceholder) portraitTexture = assets.texture(layout.fallbackPortrait);
        portrait.setDrawable(portraitTexture);
        boolean isCompact = layout.width <= 640;
        boolean showPortrait = !phoneMode && !inspecting && portraitTexture != null;
        portrait.setVisible(showPortrait);
        avatarFrame.setVisible(isCompact && showPortrait);
        placeholder.setVisible(!isCompact && !inspecting && !layout.fallbackPortrait.isBlank() && (usePlaceholder || assets.sameTextureReference(layout.fallbackPortrait, portraitPath)));
        float textX, textW;
        if (isCompact) {
            textX = showPortrait ? 136 : layout.textLeft;
            textW = (layout.textLeft + layout.textWidth) - textX;
            if (showPortrait) {
                avatarFrame.setBounds(28, 24, 94, 122);
                portrait.setBounds(31, 26, 88, 118);
            }
            divider.setBounds(textX, layout.controlsBottom + layout.buttonHeight + 7, textW, 1);
            enter.setBounds(textX, layout.controlsBottom + 3, 36, layout.smallLabelHeight);
            hint.setBounds(textX + 46, layout.controlsBottom + 3,
                layout.width - layout.controlsRight - layout.controlsWidth - DialogueHud.MENU_WIDTH
                    - layout.hudButtonGap - textX - 58, layout.smallLabelHeight);
            text.setBounds(textX, layout.textBottom, textW, textHeight());
        } else {
            float height = speaker == null ? layout.portraitHeight : speaker.getHeight(layout);
            float maxWidth = speaker == null ? layout.portraitMaxWidth : speaker.getMaxWidth(layout);
            float center = speaker == null ? layout.portraitCenterX : speaker.getCenterX(layout);
            float bottom = speaker == null ? layout.portraitBottom : speaker.getBottom(layout);
            portrait.setBounds(center - maxWidth / 2, bottom, maxWidth, height);
            textX = layout.textLeft;
            textW = layout.textWidth;
            divider.setBounds(textX, layout.controlsBottom + layout.buttonHeight + 7, textW, 1);
            enter.setBounds(textX, layout.controlsBottom + 3, 36, layout.smallLabelHeight);
            hint.setBounds(textX + 46, layout.controlsBottom + 3,
                layout.width - layout.controlsRight - layout.controlsWidth - DialogueHud.MENU_WIDTH
                    - layout.hudButtonGap - textX - 58, layout.smallLabelHeight);
            text.setBounds(textX, layout.textBottom, textW, textHeight());
        }
        name.setText(escape(controller.getSpeakerName() == null ? "" : controller.getSpeakerName()));
        float nameW = Math.min(textW, Math.max(84, name.getPrefWidth() + 32));
        float nameX = (isCompact && showPortrait)
            ? Math.max(layout.frameMargin + 4, 28 + (94 - nameW) / 2f)
            : layout.textLeft - 8;
        nameplate.setBounds(nameX, frameTop() - layout.nameplateHeight / 2, nameW, layout.nameplateHeight);
        nameplate.setVisible(!name.getText().toString().isBlank());
        hud.setPosition(0,0);
        enter.setVisible(!phoneMode);
        hint.setVisible(!phoneMode);
        text.setVisible(!phoneMode);
        if (phoneMode) {
            float phoneWidth = Math.min(332, layout.width-32);
            float left = (layout.width-phoneWidth)/2;
            float phoneHeight = layout.height-24;
            phone.setBounds(left,12,phoneWidth,phoneHeight);
            phoneStatus.setBounds(40,phoneHeight-105,phoneWidth-80,18);
            phoneSender.setBounds(40,phoneHeight-80,phoneWidth-80,26);
            textX=left+50;
            textW=phoneWidth-100;
            text.setBounds(textX,95,textW,phoneHeight-194);
            divider.setBounds(left+34,12+phoneHeight-87,phoneWidth-68,1);
            nameplate.setVisible(false);
            placeholder.setVisible(false);
            String[] messages=line.getText().split("\n\n",2);
            float top=phoneHeight-118;
            for (int i=0;i<messageLabels.length;i++) {
                Label message=messageLabels[i];
                message.setText(i<messages.length ? escape(messages[i]) : "");
                message.setWidth(textW);
                float height=message.getPrefHeight();
                message.setBounds(50,top-height-10,textW,height);
                messageBubbles[i].setBounds(40,top-height-20,phoneWidth-80,height+20);
                message.setVisible(i<messages.length);
                messageBubbles[i].setVisible(i<messages.length);
                top-=height+32;
            }
            var controls=hud.findActor("dialogue-controls");
            hud.setPosition(left+(phoneWidth-controls.getWidth())/2-controls.getX(),70-controls.getY());
        }
        // NotoSans-Regular has no arrow or U+2212 minus glyphs; keep authored text, show readable equivalents.
        paginate(Normalizer.normalize(line.getText(), Normalizer.Form.NFC).replace("↑ / ↓","Lên / xuống").replace('−','-'), textW);
        if (phoneMode) {pages.clear();pages.add(line.getText());}
        buildChoices();
        pageIndex = 0;
        startPage();
        if (phoneMode) {revealedCharacters=characterEnds.length;refreshText();}
    }

    // Split long text at word boundaries, with character-safe fallback for a very long word.
    private void paginate(String fullText, float wrapWidth) {
        pages.clear();
        String remaining = fullText.strip();
        while (!remaining.isEmpty()) {
            int count = remaining.codePointCount(0, remaining.length());
            int low = 1, high = count, fits = 1;
            while (low <= high) {
                int middle = (low + high) / 2;
                int end = remaining.offsetByCodePoints(0, middle);
                measure.setText(assets.font, escape(remaining.substring(0, end)), Color.WHITE,
                    wrapWidth, Align.left, true);
                if (measure.height <= text.getHeight()) { fits = middle; low = middle + 1; }
                else high = middle - 1;
            }
            int end = remaining.offsetByCodePoints(0, fits);
            if (end < remaining.length()) {
                int wordEnd = end;
                while (wordEnd > 0 && !Character.isWhitespace(remaining.charAt(wordEnd - 1))) wordEnd--;
                if (wordEnd > 0) end = wordEnd;
            }
            pages.add(remaining.substring(0, end).strip());
            remaining = remaining.substring(end).strip();
        }
    }

    private void startPage() {
        BreakIterator characters = BreakIterator.getCharacterInstance(Locale.forLanguageTag("vi"));
        characters.setText(pages.get(pageIndex));
        List<Integer> ends = new ArrayList<>();
        for (int end = characters.next(); end != BreakIterator.DONE; end = characters.next()) ends.add(end);
        characterEnds = ends.stream().mapToInt(Integer::intValue).toArray();
        revealedCharacters = 0;
        renderedCharacters = -1;
        refreshText();
    }

    public void update(float delta) {
        if (line == null) return;
        revealedCharacters = Math.min(characterEnds.length, revealedCharacters + Math.max(0, delta) * layout.charactersPerSecond);
        refreshText();
        stage.act(Math.max(0, delta));
    }

    private void refreshText() {
        int count = (int) revealedCharacters;
        boolean complete = count == characterEnds.length;
        if (count != renderedCharacters) {
            renderedCharacters = count;
            String page = pages.get(pageIndex);
            int end = count == 0 ? 0 : characterEnds[count - 1];
            // Transparent unrevealed glyphs preserve wrapping; words do not jump as they appear.
            text.setText(escape(page.substring(0, end)) + "[#FFFFFF00]" + escape(page.substring(end)) + "[]");
        }
        boolean selecting = complete && pageIndex == pages.size() - 1 && !line.getChoices().isEmpty();
        choices.setVisible(selecting);
        choicePane.setVisible(selecting);
        layoutInspection();
        hud.showProgress(complete, selecting);
        hint.setText(selecting ? "Xác nhận · Lên / xuống để chọn" : complete
            ? "Tiếp tục" + (pages.size() > 1 ? "   " + (pageIndex + 1) + "/" + pages.size() : "")
            : "Skipping");
    }

    private void layoutInspection() {
        if (phoneMode) {inspection.setVisible(false);inspectionTitle.setVisible(false);return;}
        float bottom=frameTop()+layout.nameplateHeight/2+12;
        if(choicePane.isVisible()) bottom=Math.max(bottom,choicePane.getTop()+12);
        float height=layout.height-72-bottom;
        inspection.setBounds(24,bottom,layout.width-48,Math.max(0,height));
        inspection.setVisible(inspection.getDrawable()!=null && height>=40);
        inspectionTitle.setVisible(inspection.isVisible());
    }

    /** True only when presentation is finished and the controller may advance. */
    public boolean continueText() {
        if (line == null) return false;
        if (!isTextComplete()) {
            revealedCharacters = characterEnds.length;
            refreshText();
            return false;
        }
        if (pageIndex + 1 < pages.size()) { pageIndex++; startPage(); return false; }
        return line.getChoices().isEmpty();
    }

    private void buildChoices() {
        choices.clearChildren();
        choiceButtons.clear();
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = assets.font;
        style.fontColor = new Color(.92f, .88f, .80f, 1);
        style.checkedFontColor = new Color(1, .85f, .57f, 1);
        style.up = assets.button;
        style.over = assets.buttonFocus;
        style.down = assets.buttonPressed;
        style.checked = style.over;
        if(skin!=null && skin.has("choice",TextButton.TextButtonStyle.class))style=skin.get("choice",TextButton.TextButtonStyle.class);
        TextButton.TextButtonStyle lockedStyle = new TextButton.TextButtonStyle(style);
        lockedStyle.up = lockedStyle.over = lockedStyle.down = lockedStyle.checked = lockedStyle.disabled = assets.buttonDisabled;
        lockedStyle.fontColor = lockedStyle.disabledFontColor = new Color(.64f, .60f, .53f, 1);
        selectedChoice = firstOpenChoice(line.getChoices());
        for (DialogueChoice choice : line.getChoices()) {
            boolean locked = choice.isLocked();
            TextButton button = new TextButton(escape(choice.getText()), locked ? lockedStyle : style);
            button.setName(choice.getId());
            button.setProgrammaticChangeEvents(false);
            button.setChecked(choiceButtons.size() == selectedChoice);
            choiceButtons.add(button);
            UiFont.scale(button.getLabel(), layout.choiceFontScale);
            button.getLabel().setWrap(true);
            Actor row = button;
            if (locked) {
                // Locked options take no clicks; keyboard selection skips them in moveChoice.
                button.setDisabled(true);
                button.setTouchable(Touchable.disabled);
                // Chains and padlock sit over the text: the option is still recognisable but plainly shut.
                ChainLockOverlay chains = new ChainLockOverlay(assets.chain, true);
                chains.setName("choice-chains-" + choice.getId());
                row = new Stack(button, chains);
            } else button.addListener(new ChangeListener() {
                @Override public void changed(ChangeEvent event, Actor actor) {
                    if (choicePane.isVisible() && choiceRequest == null) choiceRequest = choice.getId();
                }
            });
            choices.add(row).width(layout.choiceWidth).minHeight(layout.choiceHeight).padBottom(layout.choiceGap).row();
        }
        choices.pack();
        choicePane.setName("dialogue-choices");
        float bottom = layout.textBottom + textHeight() + layout.choiceTextGap;
        choicePane.setBounds((layout.width - layout.choiceWidth) / 2, bottom, layout.choiceWidth,
            Math.min(choices.getPrefHeight(), Math.max(layout.choiceHeight, layout.height - bottom - layout.choiceTopMargin)));
        choicePane.setScrollY(0);
        choicePane.setVisible(false);
        choices.setVisible(false);
    }

    private static int firstOpenChoice(List<DialogueChoice> options) {
        for (int i = 0; i < options.size(); i++) if (!options.get(i).isLocked()) return i;
        return -1;
    }
    public boolean isChoosing() { return choicePane.isVisible() && selectedChoice >= 0 && !choiceButtons.isEmpty(); }
    public void moveChoice(int direction) {
        if (!isChoosing() || direction == 0) return;
        List<DialogueChoice> options = line.getChoices();
        int next = selectedChoice;
        for (int step = 0; step < options.size(); step++) {
            next = Math.floorMod(next + Integer.signum(direction), options.size());
            if (!options.get(next).isLocked()) break;
        }
        selectedChoice = next;
        for (int i = 0; i < choiceButtons.size(); i++) choiceButtons.get(i).setChecked(i == selectedChoice);
        TextButton selected = choiceButtons.get(selectedChoice);
        choicePane.scrollTo(selected.getX(), selected.getY(), selected.getWidth(), selected.getHeight());
    }
    public String selectedChoiceId() {
        return isChoosing() ? line.getChoices().get(selectedChoice).getId() : null;
    }

    private static String escape(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFC).replace("[", "[[");
    }
    public boolean isTextComplete() { return renderedCharacters == characterEnds.length; }
    public void showFullText() {
        if (line != null && !isTextComplete()) {
            revealedCharacters = characterEnds.length;
            refreshText();
        }
    }
    public Stage getStage() { return stage; }
    public DialogueHud getHud() { return hud; }
    /** Positions the click target relative to the fitted texture, including at other window sizes. */
    public void setInspectionControls(boolean hideNext, String caption, float imageX, float imageY) {
        enter.setVisible(!hideNext);
        hint.setVisible(!hideNext);
        if (!inspection.isVisible()) caption = null;
        inspection.validate();
        hud.setInspectionControls(hideNext, caption,
            inspection.getX() + inspection.getImageX() + inspection.getImageWidth() * imageX,
            inspection.getY() + inspection.getImageY() + inspection.getImageHeight() * imageY);
    }
    public String consumeChoiceRequest() { String request = choiceRequest; choiceRequest = null; return request; }
    public void clearCommands() { hud.clearRequests(); choiceRequest = null; stage.cancelTouchFocus(); }

    public String inspectionAsset() { return inspectionReference; }
    private void detachSceneTextures() {
        background.setDrawable(null);portrait.setDrawable(null);inspection.setDrawable(null);
        avatarFrame.setVisible(false);portrait.setVisible(false);
        inspection.setVisible(false);inspectionTitle.setVisible(false);inspectionReference=null;
        phone.setVisible(false);phoneMode=false;
    }
    private void hide() {
        if (conversation == null) return;
        root.setVisible(false);
        clearCommands();
        detachSceneTextures();
        conversation = null;
        line = null;
        choices.clearChildren();
        choiceButtons.clear();
        pages.clear();
    }
    public void draw() {
        if (conversation == null) return;
        {
            int width=com.badlogic.gdx.Gdx.graphics.getBackBufferWidth();
            int height=com.badlogic.gdx.Gdx.graphics.getBackBufferHeight();
            com.badlogic.gdx.Gdx.gl.glViewport(0,0,width,height);
            var batch=stage.getBatch();
            batch.setProjectionMatrix(screenProjection.setToOrtho2D(0,0,width,height));
            batch.begin();
            batch.setColor(dim.getColor());
            assets.pixel.draw(batch,0,0,width,height);
            batch.setColor(Color.WHITE);
            batch.end();
        }
        stage.getViewport().apply();
        stage.draw();
    }
    public void resize(int width, int height) {
        if (width > 0 && height > 0) stage.getViewport().update(width, height, true);
    }
    @Override public void dispose() { stage.dispose();if(skin!=null){skin.remove("default-font",com.badlogic.gdx.graphics.g2d.BitmapFont.class);skin.dispose();}assets.dispose(); }
}
