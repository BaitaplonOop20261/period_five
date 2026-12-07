package com.room304;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.files.FileHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import com.room304.dialogue.Dialogue;
import com.room304.dialogue.DialogueController;
import com.room304.dialogue.DialogueLine;
import com.room304.dialogue.DialogueLoader;
import com.room304.screen.GameplayInput;
import com.room304.world.wardrobe.WardrobeController;
import com.room304.world.wardrobe.WardrobeItem;

/** Dependency-free logic checks; run with Gradle core:regressionTest (assertions enabled). */
public final class RegressionChecks {

    private RegressionChecks() {
    }

    public static void main(String[] args) throws Exception {
        if (!RegressionChecks.class.desiredAssertionStatus()) {
            throw new IllegalStateException("Run with assertions enabled (-ea).");
        }
        Input previousInput = Gdx.input;
        com.badlogic.gdx.Files previousFiles = Gdx.files;
        try {
            checkTransfers();
            checkInvalidSlots();
            checkFullInventories();
            checkHotbarTransfer();
            checkWardrobeState();
            checkGameplayInput();
            checkKeypadEnter();
            checkDialogueProgression();
            checkDialogueLoading(Path.of(args[0]));
            checkDialogueReferences(Path.of(args[0]));
            com.room304.story.FoundationChecks.run(Path.of(args[0]), Path.of(args[1]));
            com.room304.story.StoryRuntimeChecks.run(Path.of(args[0]), Path.of(args[1]));
            com.room304.world.FollowerTrailChecks.run();
            System.out.println("Regression checks passed: 9 scenarios (inventory, input, dialogue, speaker/choice references, JSON validation).");
        } finally {
            Gdx.input = previousInput;
            Gdx.files = previousFiles;
        }
    }

    private static void checkTransfers() {
        WardrobeController controller = new WardrobeController();
        WardrobeItem item = controller.getWardrobeItem(0);
        WardrobeItem startingItem = controller.getPlayerItem(0);
        controller.transferWardrobeToPlayer(0);
        assert controller.getWardrobeItem(0) == null : "Source slot must be emptied";
        assert controller.getPlayerItem(0) == startingItem : "Occupied slots must be preserved";
        assert controller.getPlayerItem(2) == item : "Transfer must use the first free slot";
        controller.transferPlayerToWardrobe(2);
        assert controller.getPlayerItem(2) == null;
        assert controller.getWardrobeItem(0) == item : "Round trip must preserve item and count";
    }

    private static void checkInvalidSlots() {
        WardrobeController controller = new WardrobeController();
        WardrobeItem item = controller.getWardrobeItem(0);
        WardrobeItem playerItem = controller.getPlayerItem(0);
        controller.transferWardrobeToPlayer(-1);
        controller.transferWardrobeToPlayer(WardrobeController.WARDROBE_SLOTS);
        controller.transferPlayerToWardrobe(-1);
        controller.transferPlayerToWardrobe(WardrobeController.INVENTORY_SLOTS + WardrobeController.HOTBAR_SLOTS);
        controller.transferWardrobeToPlayer(2); // Empty slot.
        controller.transferPlayerToWardrobe(2);
        assert controller.getWardrobeItem(0) == item;
        assert controller.getPlayerItem(0) == playerItem;
        assert controller.getWardrobeItem(-1) == null;
        assert controller.getPlayerItem(36) == null;
    }

    private static void checkFullInventories() throws ReflectiveOperationException {
        WardrobeController controller = new WardrobeController();
        WardrobeItem source = controller.getWardrobeItem(0);
        WardrobeItem occupied = new WardrobeItem("Occupied", 1, "Test fixture");
        Arrays.fill(slots(controller, "playerItems"), occupied);
        controller.transferWardrobeToPlayer(0);
        assert controller.getWardrobeItem(0) == source : "Full inventory must not destroy source";
        for (int i = 0; i < WardrobeController.INVENTORY_SLOTS + WardrobeController.HOTBAR_SLOTS; i++) {
            assert controller.getPlayerItem(i) == occupied : "Full inventory must not overwrite items";
        }
        Arrays.fill(slots(controller, "wardrobeItems"), occupied);
        controller.transferPlayerToWardrobe(0);
        assert controller.getPlayerItem(0) == occupied;
        for (int i = 0; i < WardrobeController.WARDROBE_SLOTS; i++) {
            assert controller.getWardrobeItem(i) == occupied;
        }
    }

    private static void checkHotbarTransfer() throws ReflectiveOperationException {
        WardrobeController controller = new WardrobeController();
        WardrobeItem item = controller.getWardrobeItem(0);
        WardrobeItem occupied = new WardrobeItem("Occupied", 1, "Test fixture");
        Arrays.fill(slots(controller, "playerItems"), 0, WardrobeController.INVENTORY_SLOTS, occupied);
        controller.transferWardrobeToPlayer(0);
        assert controller.getPlayerItem(WardrobeController.INVENTORY_SLOTS) == item;
        controller.transferPlayerToWardrobe(WardrobeController.INVENTORY_SLOTS);
        assert controller.getPlayerItem(WardrobeController.INVENTORY_SLOTS) == null;
        assert controller.getWardrobeItem(0) == item;
    }

    // Capacity fixtures require private storage access; production API stays unchanged.
    private static WardrobeItem[] slots(WardrobeController controller, String name)
        throws ReflectiveOperationException {
        Field field = WardrobeController.class.getDeclaredField(name);
        field.setAccessible(true);
        return (WardrobeItem[]) field.get(controller);
    }

    private static void checkWardrobeState() {
        WardrobeController controller = new WardrobeController();
        assert !controller.isOpen();
        controller.open();
        assert controller.isOpen();
        controller.close();
        assert !controller.isOpen();
        controller.toggle();
        assert controller.isOpen();
        controller.toggle();
        assert !controller.isOpen();
    }

    private static void checkGameplayInput() {
        GameplayInput input = new GameplayInput();
        press(Input.Keys.F, Input.Keys.W, Input.Keys.D, Input.Keys.CONTROL_LEFT);
        input.capture(Gdx.input);
        assert input.getHorizontal() == 1f && input.getVertical() == 1f;
        assert input.isSprinting();
        assert input.isInteractionRequested() && input.isDialogueAdvanceRequested() && input.isWardrobeCloseRequested();
        press(-1, Input.Keys.W, Input.Keys.S, Input.Keys.A, Input.Keys.D, Input.Keys.F);
        input.capture(Gdx.input);
        assert input.getHorizontal() == 0f && input.getVertical() == 0f : "Opposite keys must cancel";
        assert !input.isSprinting() && !input.isInteractionRequested() : "Held F must not repeat interactions";
        assert !input.isDialogueAdvanceRequested() && !input.isWardrobeCloseRequested();
        for (int key : new int[] {Input.Keys.ENTER, Input.Keys.E, Input.Keys.ESCAPE}) {
            press(key);
            input.capture(Gdx.input);
            assert !input.isInteractionRequested();
            assert input.isDialogueAdvanceRequested() == (key == Input.Keys.ENTER);
            assert input.isWardrobeCloseRequested() == (key == Input.Keys.E);
            assert input.isPauseRequested() == (key == Input.Keys.ESCAPE) : "Esc belongs to pause, not wardrobe close";
        }
        press(-1);
        input.capture(Gdx.input);
        assert !input.isPauseRequested() && !input.isDialogueAdvanceRequested() && !input.isWardrobeCloseRequested();
        press(Input.Keys.W);
        input.capture(Gdx.input);
        assert input.isDialogueChoiceUpRequested() && !input.isDialogueChoiceDownRequested() && !input.isDialogueChoiceConfirmRequested();
        press(Input.Keys.S);
        input.capture(Gdx.input);
        assert input.isDialogueChoiceDownRequested() && !input.isDialogueChoiceUpRequested() && !input.isDialogueChoiceConfirmRequested();
        press(Input.Keys.ENTER);
        input.capture(Gdx.input);
        assert input.isDialogueChoiceConfirmRequested();
        press(Input.Keys.F);
        input.capture(Gdx.input);
        assert input.isDialogueChoiceConfirmRequested();
    }

    private static void checkDialogueProgression() {
        DialogueController controller = new DialogueController();
        Dialogue dialogue = new Dialogue("test", List.of(
            new DialogueLine("Trang", "First", "portrait.png"),
            new DialogueLine("Trang", "Second", null)));
        controller.start(dialogue);
        assert controller.isActive();
        assert controller.getSpeakerName().equals("Trang");
        assert controller.getSpeakerPortraitTexturePath().equals("portrait.png");
        assert controller.getCurrentLine().equals("First");
        controller.advance();
        assert controller.getCurrentLine().equals("Second");
        assert controller.getSpeakerPortraitTexturePath() == null;
        controller.advance();
        assert !controller.isActive() : "Last line must close instead of reading past the list";
        controller.advance(); // Advancing an inactive dialogue is safe.
        controller.start(dialogue);
        assert controller.getCurrentLine().equals("First") : "Restart must reset line index";
        controller.start(new Dialogue("empty", List.of()));
        assert !controller.isActive();
        controller.start(dialogue);
        controller.start(null);
        assert !controller.isActive();
    }

    private static void checkDialogueLoading(Path directory) throws Exception {
        Files.createDirectories(directory);
        Gdx.files = (com.badlogic.gdx.Files) Proxy.newProxyInstance(
            com.badlogic.gdx.Files.class.getClassLoader(), new Class<?>[] {com.badlogic.gdx.Files.class},
            (proxy, method, args) -> {
                if (method.getName().equals("internal")) {
                    return new FileHandle(directory.resolve((String) args[0]).toFile());
                }
                throw new UnsupportedOperationException(method.getName());
            });
        Files.writeString(directory.resolve("valid.json"),
            "{\"id\":\"intro\",\"lines\":[{\"speaker\":\"Trang\",\"text\":\"Hello\"}]}");
        Dialogue loaded = DialogueLoader.load("valid.json");
        assert loaded.getId().equals("intro");
        assert loaded.getLineCount() == 1;
        assert loaded.getLine(0).getText().equals("Hello");
        assert loaded.getLine(0).getPortrait() == null : "Portrait must remain optional";
        String[] invalid = {
            "{}",
            "{\"id\":\"test\",\"lines\":[]}",
            "{\"id\":\"test\",\"lines\":[null]}",
            "{\"id\":\"test\",\"lines\":[{\"speaker\":\"Trang\",\"text\":\" \"}]}",
            "{\"id\":\"test\",\"lines\":[{\"text\":\"Hello\"}]}",
            "{"
        };
        for (int i = 0; i < invalid.length; i++) {
            String path = "invalid-" + i + ".json";
            Files.writeString(directory.resolve(path), invalid[i]);
            expectInvalidDialogue(path);
        }
        expectInvalidDialogue("missing.json");
    }

    private static void expectInvalidDialogue(String path) {
        try {
            DialogueLoader.load(path);
            throw new AssertionError("Invalid dialogue accepted: " + path);
        } catch (IllegalArgumentException expected) {
            assert expected.getMessage().contains(path) : "Diagnostic must identify the asset";
        }
    }

    private static void checkDialogueReferences(Path directory) throws Exception {
        String content = """
            {"id":"branches", "speakers":{"trang":{"name":"Trang", "portraits":{"normal":"normal.png", "happy":"happy.png"}}},
             "lines":[
              {"id":"start", "speakerId":"trang", "expression":"happy", "text":"Chào cậu!", "next":"question"},
              {"id":"question", "speakerId":"trang", "expression":"unknown", "text":"Cậu muốn hỏi gì?",
               "choices":[{"id":"ask", "text":"Hỏi", "next":"answer"}, {"id":"leave", "text":"Tạm biệt", "next":"END"}]},
              {"id":"unused", "speaker":"", "text":"This line must be skipped."},
              {"id":"answer", "speakerId":"trang", "text":"Một câu trả lời.", "next":"END"}
             ]}
            """;
        Files.writeString(directory.resolve("branches.json"), content);
        Dialogue data = DialogueLoader.load("branches.json");
        DialogueController controller = new DialogueController();
        controller.start(data);
        assert controller.getSpeakerName().equals("Trang");
        assert controller.getSpeakerPortraitTexturePath().equals("happy.png");
        controller.advance();
        assert controller.getLine().getId().equals("question");
        assert controller.getSpeakerPortraitTexturePath().equals("normal.png") : "Unknown expression must fall back to normal";
        controller.advance();
        assert controller.getLine().getId().equals("question") : "Next cannot silently select a choice";
        controller.choose("ask");
        assert controller.getLine().getId().equals("answer") : "References must skip unrelated lines";
        assert controller.getLastChoiceId().equals("ask");
        controller.advance();
        assert !controller.isActive();
        controller.choose("ask"); // A duplicate callback after close has no effect.
        controller.start(data);
        assert controller.getLastChoiceId() == null;
        controller.advance();
        controller.choose("leave");
        assert !controller.isActive();
        String[] invalid = {
            content.replace("\"next\":\"answer\"", "\"next\":\"missing\""),
            content.replace("\"id\":\"unused\"", "\"id\":\"start\""),
            content.replace("\"speakerId\":\"trang\"", "\"speakerId\":\"ghost\""),
            content.replace("\"id\":\"leave\"", "\"id\":\"ask\""),
            content.replace("\"name\":\"Trang\"", "\"name\":\"Trang\", \"portraitHeight\":-1")
        };
        for (int i = 0; i < invalid.length; i++) {
            String path = "bad-reference-" + i + ".json";
            Files.writeString(directory.resolve(path), invalid[i]);
            expectInvalidDialogue(path);
        }
    }

    private static void checkKeypadEnter() {
        var input = new com.room304.screen.StoryInput();
        press(-1, Input.Keys.NUMPAD_ENTER);
        input.capture(Gdx.input);
        assert input.pressed(Input.Keys.ENTER) : "Keypad Enter confirms like Enter";
        input.capture(Gdx.input);
        assert !input.pressed(Input.Keys.ENTER) : "Held keypad Enter is a single press";
        input.modeChanged();
        press(-1);
        input.capture(Gdx.input);
        press(-1, Input.Keys.NUMPAD_ENTER);
        input.capture(Gdx.input);
        assert input.pressed(Input.Keys.ENTER) : "Released keypad Enter works after a mode change";
    }

    private static void press(int key, int... held) {
        Gdx.input = (Input) Proxy.newProxyInstance(Input.class.getClassLoader(), new Class<?>[] {Input.class},
            (proxy, method, args) -> {
                if (method.getName().equals("isKeyJustPressed")) {
                    return (int) args[0] == key;
                }
                if (method.getName().equals("isKeyPressed")) {
                    for (int heldKey : held) {
                        if (heldKey == (int) args[0]) return true;
                    }
                    return false;
                }
                throw new UnsupportedOperationException(method.getName());
            });
    }
}
