package com.room304.screen;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.room304.assets.GameAssets;
import com.room304.audio.StoryAudio;
import com.room304.dialogue.*;
import com.room304.story.*;
import com.room304.world.*;
import java.util.*;
import java.util.function.Consumer;
import static com.room304.story.GameState.*;

/** Playable story runtime. Presentation borrows assets; all progress belongs to StorySession. */
public final class GameScreen extends ScreenAdapter {
    private enum Mode { EXPLORE, DIALOGUE, REGISTER_TILT, TAPE_REPAIR, FIRE_EXTINGUISH, LOCK_PICK, TAPE_SPLICE, KEY_RING, FADE, PAUSE, GAME_OVER }

    private final GameAssets assets;
    private final StoryContent content;
    private final SceneCatalog catalog;
    private final SaveStore saves;
    private final AudioSettings audio;
    private final Runnable menu;
    private final Consumer<Ending> finish;
    private UiPanel panel;
    private DialogueUI dialogueUI;
    private RegisterTiltView registerView;
    private TapeRepairView repairView;
    private FireExtinguishView fireView;
    private LockPickView lockView;
    private TapeSpliceView spliceView;
    private KeyRingView keyView;
    private EndingBEpilogueView epilogue;
    private EndingAEpilogueView photoEpilogue;
    private EndingCEpilogueView outsideEpilogue;
    private RegisterNameView registerName;
    private AchievementView achievements;
    private StoryWorldView world;
    private Player player;
    private StoryAudio sound;
    private StorySession session;
    private final StoryInput input=new StoryInput();
    private final ShapeRenderer fade=new ShapeRenderer();
    private final ExtendViewport fadeViewport=new ExtendViewport(640,480);
    private boolean paused,finished,endingRecorded,skipFrame,showingAchievements,gameOverShown;
    private float gameOverTime;
    private final OxygenHud oxygenHud=new OxygenHud();
    private float fadeRemaining,walkDistance;
    private Mode mode;
    private SceneCatalog.ObjectDef inspectedObject;
    private String inspectedBlock, inspectedRoom;
    public GameScreen(GameAssets assets,StoryContent content,SceneCatalog catalog,SaveStore saves,AudioSettings audio,boolean skipOpening,SaveStore.Loaded saved,Runnable menu,Consumer<Ending> finish) {
        this.assets=assets;this.content=content;this.catalog=catalog;this.saves=saves;this.audio=audio;this.menu=menu;this.finish=finish;
        try {panel=new UiPanel(assets,true);dialogueUI=new DialogueUI(assets,DialogueLayout.load(assets.catalog().path("story.ui.layout")));
        registerView=new RegisterTiltView(assets,panel.font());
        world=new StoryWorldView(assets,catalog,content,panel.font(),dialogueUI.worldClearance());
        epilogue=new EndingBEpilogueView(assets,content);
        photoEpilogue=new EndingAEpilogueView(assets,content,dialogueUI.worldClearance());
        outsideEpilogue=new EndingCEpilogueView(assets);
        registerName=new RegisterNameView(assets,dialogueUI.worldClearance());
        GameState state=saved==null?new GameState():saved.state();world.enter(state.room());
        SceneCatalog.Point initial=world.scene().spawn("entry");player=new Player(assets,initial.x,initial.y,catalog.player());
        session=new StorySession(content,catalog,state,this::movePlayer,id -> {},saves::hasCompletedRequiredEndings);
        if(saved!=null){ProgressSnapshot.validateForResume(state);session.restorePlaythroughId(saved.playthroughId());}
        if(saved==null) session.start(skipOpening);
        else {
            SaveStore.Loaded position = SaveStore.resolvePosition(saved, catalog);
            player.setPosition(position.x(), position.y());
            player.restoreFacing(position.facing());
            session.resume();
        }
        sound=new StoryAudio(assets,audio,content);world.update(0,session,player);sync();input.capture(Gdx.input);input.modeChanged();
        }catch(RuntimeException e){dispose();throw e;}
    }
    private void movePlayer(RoomId room,String spawn) {
        if(world.scene()==null || !world.scene().id.equals(room.name())) world.enter(room);
        SceneCatalog.Point point=world.scene().spawn(spawn);if(!world.canStand(point.x,point.y)) throw new IllegalArgumentException("Spawn bị chặn: "+room+"/"+spawn);
        player.setPosition(point.x,point.y);player.restoreFacing("up");fadeRemaining=.35f;skipFrame=true;input.modeChanged();
    }
    public StorySession session(){return session;}
    public Player player(){return player;}
    public StoryWorldView world(){return world;}
    public DialogueUI dialogueUI(){return dialogueUI;}
    public EndingBEpilogueView epilogue(){return epilogue;}
    public EndingAEpilogueView epilogueA(){return photoEpilogue;}
    public EndingCEpilogueView epilogueC(){return outsideEpilogue;}
    public RegisterNameView registerName(){return registerName;}
    public boolean isPaused(){return paused;}
    private Mode currentMode() {
        if (session.suffocated()) return Mode.GAME_OVER;
        if (paused) return Mode.PAUSE;
        if (fadeRemaining > 0) return Mode.FADE;
        if (session.registerTiltActive()) return Mode.REGISTER_TILT;
        if (session.tapeRepair() != null) return Mode.TAPE_REPAIR;
        if (session.fireExtinguish() != null) return Mode.FIRE_EXTINGUISH;
        if (session.lockPick() != null) return Mode.LOCK_PICK;
        if (session.tapeSplice() != null) return Mode.TAPE_SPLICE;
        if (session.keyRing() != null) return Mode.KEY_RING;
        return session.dialogue().isActive() ? Mode.DIALOGUE : Mode.EXPLORE;
    }
    private void sync() {
        Mode next = currentMode();
        if (repairView != null && session.tapeRepair() == null) {
            repairView.dispose();
            repairView = null;
        }
        if (next == Mode.TAPE_REPAIR && repairView == null) {
            repairView = new TapeRepairView(assets, panel.font(), session.tapeRepair());
            repairView.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        }
        if (fireView != null && session.fireExtinguish() == null) {
            fireView.dispose();
            fireView = null;
        }
        if (next == Mode.FIRE_EXTINGUISH && fireView == null) {
            fireView = new FireExtinguishView(assets, panel.font(), content, session.fireExtinguish());
            fireView.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        }
        if (lockView != null && session.lockPick() == null) {
            lockView.dispose();
            lockView = null;
        }
        if (next == Mode.LOCK_PICK && lockView == null) {
            lockView = new LockPickView(assets, panel.font(), content, session.lockPick());
            lockView.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        }
        if (spliceView != null && session.tapeSplice() == null) {
            spliceView.dispose();
            spliceView = null;
        }
        if (next == Mode.TAPE_SPLICE && spliceView == null) {
            spliceView = new TapeSpliceView(assets, panel.font(), content, session.tapeSplice());
            spliceView.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        }
        if (keyView != null && session.keyRing() == null) {
            keyView.dispose();
            keyView = null;
        }
        if (next == Mode.KEY_RING && keyView == null) {
            keyView = new KeyRingView(assets, panel.font(), content, session.keyRing());
            keyView.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        }
        if (next != mode) {
            mode = next;
            input.modeChanged();
            dialogueUI.clearCommands();
            panel.clearCommands();
            registerView.clearCommands();
            if (repairView != null) repairView.clearCommands();
        }
        InputProcessor processor = switch (mode) {
            case PAUSE -> showingAchievements ? achievements.stage() : panel.stage();
            case GAME_OVER -> panel.stage();
            case REGISTER_TILT -> registerView.stage();
            case TAPE_REPAIR -> repairView.stage();
            case DIALOGUE -> dialogueUI.getStage();
            default -> null;
        };
        if(Gdx.input.getInputProcessor()!=processor) Gdx.input.setInputProcessor(processor);
        // A close-up belongs to the initiating scene, not every conversation it chains into.
        if(session.exploring()||session.isNotes()||session.ngaRevealActive()
            || !Objects.equals(inspectedBlock,session.block())
            || !Objects.equals(inspectedRoom,world.scene().id)) inspectedObject=null;
        String line=session.dialogue().isActive()?session.dialogue().getLine().getId():null;
        String document=line==null?null:world.visuals().document(line,session.block());
        String inspection=inspectedObject==null?null:StoryWorldView.inspectionAsset(inspectedObject,session.state(),line);
        String title=inspectedObject==null?null:inspectedObject.name;
        boolean recording = session.cassetteRecordingActive();
        if (recording || "C4-05-REACTIONS".equals(session.block()) || sideBAtPlayer()) {
            SceneCatalog.ObjectDef cassette = world.scene().object("player");
            inspection = StoryWorldView.inspectionAsset(cassette, session.state(), line);
            title = recording ? session.cassetteRecordingTitle() : cassette.name;
        }
        if(StoryWorldView.OPEN_REGISTER_ART.equals(document)) {
            inspection=document;
            title="Sổ đầu bài";
        } else if("inspection.evidence_signed".equals(document)) {
            inspection=document;
            title="Bản bổ sung đã ký";
        }
        boolean registerNotes = "REGISTER".equals(session.block()) || "DOC-REGISTER".equals(session.block());
        if (registerNotes || (StoryWorldView.OPEN_REGISTER_ART.equals(inspection)
            && (session.state().knows(Clue.ALTERED_REGISTER) || "C1-04-READ-D07".equals(line)
                || "C1-04-READ-T02__4".equals(line)))) {
            inspection = "document.register_revealed";
            title = "Sổ đầu bài";
        }
        if (StorySession.CASSETTE_REVEAL.equals(line)) title = "Cuộn cassette";
        if (StorySession.CASSETTE_PULL.equals(line)) inspection = null;
        dialogueUI.present(session.dialogue(), document, inspection, title);
        if (recording) dialogueUI.showFullText();
        boolean trial = StorySession.CASSETTE_TRIAL.equals(session.block());
        switch (line) {
            case StorySession.CASSETTE_PLAY -> dialogueUI.setInspectionControls(true, "Phát thử", .55f, .76f);
            case StorySession.CASSETTE_PLAY_RECORDING -> dialogueUI.setInspectionControls(true, "Phát băng", .55f, .76f);
            case StorySession.CASSETTE_EJECT -> dialogueUI.setInspectionControls(true, "Lấy băng", .63f, .49f);
            case "C4-05-MAIN-E01", "C4-05-MAIN-D02" -> dialogueUI.setInspectionControls(true, null, 0, 0);
            case null, default -> dialogueUI.setInspectionControls(recording || trial && !StorySession.CASSETTE_REVEAL.equals(line), null, 0, 0);
        }
    }
    /** Side B plays on the cassette player in 304: its close-up stays up while the spliced tape runs. */
    private boolean sideBAtPlayer() {
        return StorySession.SIDE_B_RECORDING.equals(session.block()) && session.state().room() == RoomId.ROOM_304;
    }
    @Override public void show(){sync();}
    @Override public void render(float delta) {
        float frameDelta = Math.max(0, delta);
        ScreenUtils.clear(.025f,.03f,.04f,1);delta=Math.min(Math.max(0,delta),.25f);input.capture(Gdx.input);
        walkDistance=0;boolean skipped=skipFrame;skipFrame=false;
        boolean escape=input.pressed(Input.Keys.ESCAPE);
        // Esc closes a conversation that carries no progress; story scenes keep Esc as the pause menu.
        if(escape && !paused && !showingAchievements && !session.suffocated() && fadeRemaining==0 && mode==Mode.DIALOGUE && session.leaveConversation()){
            inspectedObject=null;dialogueUI.clearCommands();input.modeChanged();sync();skipped=true;
        }
        else if(!showingAchievements && !session.suffocated() && (escape||dialogueUI.getHud().consumeMenuRequest())){if(paused) resumePlay();else pausePlay();skipped=true;}
        if(!paused && !session.suffocated() && fadeRemaining==0 && !skipped) update(delta, frameDelta);
        sound.update(session,paused,delta,walkDistance);
        world.render(session,player,!paused && fadeRemaining==0 && !world.focusCameraActive());
        epilogue.update(session,paused?0:delta);
        epilogue.draw(fadeViewport,fade,panel.stage().getBatch(),panel.font());
        photoEpilogue.update(session,paused?0:delta);
        photoEpilogue.draw(fadeViewport,fade,panel.stage().getBatch(),panel.font());
        outsideEpilogue.update(session,paused?0:delta);
        outsideEpilogue.draw(fadeViewport,fade,panel.stage().getBatch());
        registerName.update(session,paused?0:delta);
        registerName.draw(fadeViewport,fade,panel.stage().getBatch());
        if (session.registerTiltActive()) {
            registerView.draw(paused ? 0 : delta, session.registerTilt(), session.registerInkVisibility(),
                session.canPhotographRegister());
        } else if (repairView != null) {
            repairView.draw(paused ? 0 : delta, mode == Mode.TAPE_REPAIR);
        } else if (fireView != null) {
            fireView.draw(paused ? 0 : delta);
        } else if (lockView != null) {
            lockView.draw(paused ? 0 : delta);
        } else if (spliceView != null) {
            spliceView.draw(paused ? 0 : delta);
        } else if (keyView != null) {
            keyView.draw(paused ? 0 : delta);
        } else if (!world.staging(session,player)) {
            dialogueUI.draw();
        }
        if (session.oxygenShown())
            oxygenHud.draw(fadeViewport, fade, panel.stage().getBatch(), panel.font(), content.text("UI-OXYGEN"), session.oxygen(), session.oxygenCapacity());
        if (session.suffocated()) {
            gameOverTime += delta;
            oxygenHud.drawGameOver(fadeViewport, fade, gameOverTime);
            if (!gameOverShown) showGameOver();
            panel.key(input.choiceDirection(), input.pressed(Input.Keys.ENTER));
            panel.draw(delta);
            panel.executeCommand();
        }
        else if(paused) {
            if (!showingAchievements) {
                panel.key(input.choiceDirection(),input.pressed(Input.Keys.ENTER));
                panel.adjustAudio((input.pressed(Input.Keys.RIGHT)?1:0)-(input.pressed(Input.Keys.LEFT)?1:0));
                panel.draw(delta);
                panel.executeCommand();
            }
            if (showingAchievements) achievements.render();
        }
        else if(fadeRemaining>0) {
            fadeViewport.apply();Gdx.gl.glEnable(com.badlogic.gdx.graphics.GL20.GL_BLEND);Gdx.gl.glBlendFunc(com.badlogic.gdx.graphics.GL20.GL_SRC_ALPHA,com.badlogic.gdx.graphics.GL20.GL_ONE_MINUS_SRC_ALPHA);
            fade.setProjectionMatrix(fadeViewport.getCamera().combined);fade.begin(ShapeRenderer.ShapeType.Filled);fade.setColor(0,0,0,fadeRemaining/.35f);fade.rect((640-fadeViewport.getWorldWidth())/2,(480-fadeViewport.getWorldHeight())/2,fadeViewport.getWorldWidth(),fadeViewport.getWorldHeight());fade.end();Gdx.gl.glDisable(com.badlogic.gdx.graphics.GL20.GL_BLEND);
            fadeRemaining=Math.max(0,fadeRemaining-delta);
        }
        sync();
        // Record as soon as the story sets the ending (A-02-E08, B-02-E05, C-05-TXT12), so leaving through the
        // pause menu during the closing images still counts. Only the history file is written here.
        Ending reached = session.state().ending();
        if (reached != Ending.NONE && !endingRecorded) {
            endingRecorded = true;
            try {
                saves.recordCompletedEnding(reached);
            } catch (IllegalStateException e) {
                Gdx.app.error("Room304", "Không thể ghi lại kết thúc đã hoàn thành.", e);
            }
        }
        if (session.ended() && !finished) {
            finished = true;
            finish.accept(session.state().ending());
        }
    }
    private void update(float delta, float frameDelta) {
        if (mode == Mode.REGISTER_TILT) {
            float direction = com.badlogic.gdx.math.MathUtils.clamp(input.horizontal() + registerView.pointerDirection(), -1f, 1f);
            session.tiltRegister(direction, delta);
            boolean photograph = registerView.consumePhoto();
            if (photograph || input.pressed(Input.Keys.ENTER)) session.photographRegister();
            sync();
            return;
        }
        if (mode == Mode.TAPE_REPAIR) {
            if (repairView.consumeFinish() && session.finishTapeRepair()) {
                inspectedObject = world.scene().object("player");
                inspectedBlock = session.block();
                inspectedRoom = world.scene().id;
                world.update(0, session, player);
                sync();
            }
            return;
        }
        if (mode == Mode.FIRE_EXTINGUISH) {
            session.breathe(delta);
            if (session.suffocated()) { sync(); return; }
            FireExtinguish drill = session.fireExtinguish();
            if (input.pressed(Input.Keys.E) || input.pressed(Input.Keys.ENTER)) drill.pullPin();
            drill.aim(input.horizontal(), input.vertical(), delta);
            drill.spray(input.held(Input.Keys.SPACE), delta);
            if (fireView.consumeFinish() && session.finishFireExtinguish()) {
                world.update(0, session, player);
                sync();
            }
            return;
        }
        if (mode == Mode.TAPE_SPLICE) {
            TapeSplice splice = session.tapeSplice();
            if (input.pressed(Input.Keys.A) || input.pressed(Input.Keys.LEFT)) splice.select(-1);
            if (input.pressed(Input.Keys.D) || input.pressed(Input.Keys.RIGHT)) splice.select(1);
            if (input.pressed(Input.Keys.F)) splice.flip();
            if (input.pressed(Input.Keys.SPACE)) splice.listen();
            if (input.pressed(Input.Keys.BACKSPACE)) splice.takeBack();
            if (input.pressed(Input.Keys.ENTER)) { if (splice.canSplice()) splice.splice(); else splice.place(); }
            splice.update(delta);
            if (spliceView.consumeFinish() && session.finishTapeSplice()) {
                world.update(0, session, player);
                sync();
            }
            return;
        }
        if (mode == Mode.KEY_RING) {
            session.breathe(delta);
            if (session.suffocated()) { sync(); return; }
            KeyRing ring = session.keyRing();
            if (input.pressed(Input.Keys.A) || input.pressed(Input.Keys.LEFT)) ring.select(-1);
            if (input.pressed(Input.Keys.D) || input.pressed(Input.Keys.RIGHT)) ring.select(1);
            if (input.pressed(Input.Keys.ENTER) || input.pressed(Input.Keys.E)) ring.tryKey();
            ring.update(delta);
            if (keyView.consumeFinish() && session.finishKeyRing()) {
                world.update(0, session, player);
                sync();
            }
            return;
        }
        if (mode == Mode.LOCK_PICK) {
            LockPick lock = session.lockPick();
            if (input.pressed(Input.Keys.A) || input.pressed(Input.Keys.LEFT)) lock.select(-1);
            if (input.pressed(Input.Keys.D) || input.pressed(Input.Keys.RIGHT)) lock.select(1);
            lock.lift(input.held(Input.Keys.W) || input.held(Input.Keys.UP) || input.held(Input.Keys.SPACE), delta);
            if (lockView.consumeFinish() && session.finishLockPick()) {
                world.update(0, session, player);
                sync();
            }
            return;
        }
        boolean exploration=session.exploring() && !world.focusCameraActive();long revision=session.dialogue().getRevision();
        if (session.cassetteRecordingActive()) {
            float position = sound.cassettePosition();
            if (Float.isNaN(position)) session.update(frameDelta);
            else session.updateCassettePosition(position);
        } else if (!world.staging(session, player)) {
            session.update(delta);
        }
        sync();
        // Staged actors walk to their marks first; the line is shown and accepts Enter only after they arrive.
        boolean staging=world.staging(session,player);
        if(staging)dialogueUI.getHud().consumeContinueRequest();else dialogueUI.update(delta);
        boolean automaticChanged=revision!=session.dialogue().getRevision();
        if(!automaticChanged && !session.cassetteRecordingActive()) {
            if(input.pressed(Input.Keys.N) && !world.focusCameraActive()){session.toggleNotes();input.modeChanged();}
            else if(session.cassetteControlActive() && !staging) {
                if(dialogueUI.getHud().consumeContinueRequest()) session.clickCassetteControl();
            }
            else if(session.dialogue().isActive() && !staging) {
                dialogueUI.moveChoice(input.choiceDirection());String choice=dialogueUI.consumeChoiceRequest();
                boolean confirm=input.pressed(Input.Keys.ENTER)||dialogueUI.getHud().consumeContinueRequest();
                if(choice==null && confirm && dialogueUI.isChoosing()) choice=dialogueUI.selectedChoiceId();
                if(choice!=null) session.choose(choice);
                else if(confirm && (session.dialogue().getLine().getText().isBlank() || dialogueUI.continueText())) session.advance();
            } else if(exploration && (input.pressed(Input.Keys.E)||input.pressed(Input.Keys.ENTER))) {
                world.update(0,session,player);
                String target=world.target();
                if(target!=null){
                    inspectedObject=world.scene().objects.stream().filter(o->o.id.equals(target)).findFirst().orElse(null);
                    inspectedRoom=world.scene().id;
                    session.interact(target);
                    inspectedBlock=session.block();
                }
            }
        }
        boolean move=exploration && session.exploring() && fadeRemaining==0 && revision==session.dialogue().getRevision() && !input.pressed(Input.Keys.N);
        float beforeX=player.getX(),beforeY=player.getY();
        player.setMovementSpeedMultiplier(session.state().room() == RoomId.HALLWAY ? 1.15f : 1f);
        player.update(delta,move?input.horizontal():0,move?input.vertical():0,move&&input.sprinting(),world.walls(session),null,List.of(),world.scene().width,world.scene().height);
        if(move)walkDistance=com.badlogic.gdx.math.Vector2.dst(beforeX,beforeY,player.getX(),player.getY());
        session.breathe(delta); // full rate while walking, a third while talking or reading
        world.update(delta,session,player);sync();
    }
    /** Show the game-over menu above the hallway. */
    private void showGameOver() {
        gameOverShown = true;
        try {
            saves.recordSuffocation();
        } catch (IllegalStateException e) {
            Gdx.app.error("Room304", "Không thể ghi thành tựu Ngạt khí.", e);
        }
        gameOverTime = 0;
        input.modeChanged();
        dialogueUI.clearCommands();
        panel.showWithoutEscape(content.text("UI-SUFFOCATE-TITLE"), content.text("UI-SUFFOCATE-BODY"), List.of(
            new UiPanel.Option(content.text("UI-RETRY"), this::retryAfterSuffocation),
            new UiPanel.Option(content.text("UI-MENU"), menu)));
        sync();
    }
    private void retryAfterSuffocation() {
        session.retryAfterSuffocation();
        gameOverShown = false;
        world.update(0, session, player);
        sync();
    }
    private void pausePlay(){paused=true;input.modeChanged();dialogueUI.clearCommands();pauseMenu("");sync();}
    private void resumePlay(){paused=false;skipFrame=true;input.modeChanged();panel.clearCommands();sync();}
    private void openAchievements() {
        if (achievements == null) achievements = new AchievementView(assets, content, saves, this::closeAchievements);
        achievements.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        achievements.show();
        showingAchievements = true;
        input.modeChanged();
        sync();
    }

    private void closeAchievements() {
        showingAchievements = false;
        input.capture(Gdx.input);
        input.modeChanged();
        sync();
    }

    private void pauseMenu(String message) {
        List<UiPanel.Option> options=new ArrayList<>();options.add(new UiPanel.Option(content.text("UI-RESUME"),this::resumePlay));
        options.add(new UiPanel.Option("Lưu game",this::saveRequested,session.canSave()));
        options.add(new UiPanel.Option(content.text("UI-HELP"),()->panel.help(content,()->pauseMenu(""))));options.add(new UiPanel.Option(content.text("UI-AUDIO"),()->panel.audio(content,audio,()->pauseMenu(""))));
        options.add(new UiPanel.Option(content.text("UI-ACHIEVEMENTS"),this::openAchievements));
        options.add(new UiPanel.Option(content.text("UI-MENU"),()->panel.show(content.text("UI-LEAVE-TITLE"),"Tiến độ chưa lưu sẽ mất; bản lưu hiện có được giữ lại.",List.of(new UiPanel.Option("Ở lại",()->pauseMenu("")),new UiPanel.Option("Về menu",menu)))));
        panel.show(content.text("UI-PAUSE-TITLE"),message.isBlank()?session.saveUnavailableReason():message,options);
    }
    private void saveRequested(){
        if(saves.overwritesAnotherRun(session))panel.show("Ghi đè bản lưu?","Bản lưu của lượt chơi trước sẽ được thay thế; bản chính hợp lệ trước đó được giữ làm bản sao.",List.of(new UiPanel.Option("Ở lại",()->pauseMenu("")),new UiPanel.Option("Lưu đè",this::saveNow)));
        else saveNow();
    }
    private void saveNow(){try{saves.save(session,player.getX(),player.getY(),player.facing(),catalog);pauseMenu("Đã lưu tiến độ.\n"+SaveMenu.summary(saves.load(),content));}catch(RuntimeException e){pauseMenu(e.getMessage());}}
    public void error(String message){paused=true;pauseMenu(message);sync();}
    @Override public void resize(int w,int h){world.resize(w,h);dialogueUI.resize(w,h);registerView.resize(w,h);if(repairView!=null)repairView.resize(w,h);if(fireView!=null)fireView.resize(w,h);if(lockView!=null)lockView.resize(w,h);if(spliceView!=null)spliceView.resize(w,h);if(keyView!=null)keyView.resize(w,h);panel.resize(w,h);if(achievements!=null)achievements.resize(w,h);if(w>0&&h>0){fadeViewport.update(w,h,false);fadeViewport.getCamera().position.set(320,240,0);fadeViewport.getCamera().update();}}
    @Override public void pause(){if(!paused)pausePlay();}
    @Override public void hide(){
        InputProcessor processor = Gdx.input.getInputProcessor();
        if ((dialogueUI != null && processor == dialogueUI.getStage())
            || (panel != null && processor == panel.stage())
            || (registerView != null && processor == registerView.stage())
            || (repairView != null && processor == repairView.stage())
            || (fireView != null && processor == fireView.stage())
            || (lockView != null && processor == lockView.stage())
            || (spliceView != null && processor == spliceView.stage())
            || (keyView != null && processor == keyView.stage())
            || (achievements != null && processor == achievements.stage())) Gdx.input.setInputProcessor(null);
        if (dialogueUI != null) dialogueUI.clearCommands();
        if (registerView != null) registerView.clearCommands();
        if (repairView != null) repairView.clearCommands();
        if (panel != null) panel.clearCommands();
    }
    @Override public void dispose(){hide();if(session!=null)session.close();if(sound!=null)sound.dispose();if(world!=null)world.dispose();if(dialogueUI!=null)dialogueUI.dispose();if(registerView!=null)registerView.dispose();if(repairView!=null)repairView.dispose();if(fireView!=null)fireView.dispose();if(lockView!=null)lockView.dispose();if(spliceView!=null)spliceView.dispose();if(keyView!=null)keyView.dispose();if(achievements!=null)achievements.dispose();if(panel!=null)panel.dispose();fade.dispose();}
}
