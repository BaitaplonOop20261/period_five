package com.room304.lwjgl3;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.backends.lwjgl3.*;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.room304.*;
import com.room304.assets.*;
import com.room304.screen.*;
import com.room304.story.*;
import com.room304.world.*;
import java.lang.reflect.Proxy;
import java.nio.file.*;
import java.util.*;
import static com.room304.story.GameState.*;

/** Real OpenGL/input/UI checks. Walking uses reachable cells and the runtime collision controller. */
public final class StoryDesktopChecks {
    private static Throwable failure;
    private static GameScreen screen;
    private static Input original,scripted;
    private static AudioSettings storyAudio;
    private static Set<Integer> keys=Set.of();
    private static Vector2 pointerOverride;
    private static int frames,interactions,registerPhotos;
    private static boolean reachedRegisterTilt;
    private static final Set<String> visualChecks=new HashSet<>();
    private static GameAssets assets;private static StoryContent content;private static SceneCatalog world;private static SaveStore save;
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration cfg=new Lwjgl3ApplicationConfiguration();cfg.setTitle("Room304 story runtime checks");cfg.setWindowedMode(960,540);cfg.setInitialVisible(false);
        new Lwjgl3Application(new ApplicationAdapter(){@Override public void create(){Gdx.app.postRunnable(()->{try{checkAll();}catch(Throwable e){failure=e;}finally{Gdx.app.exit();}});}},cfg);
        if(failure!=null)throw new AssertionError("Story desktop checks failed",failure);
        if ("overlay-width".equals(System.getenv("ROOM304_CHECK"))) {System.out.println("Full-window overlay and HUD checks passed");return;}
        if ("new-game-menu".equals(System.getenv("ROOM304_CHECK"))) {System.out.println("New game menu checks passed");return;}
        if ("phone-ui".equals(System.getenv("ROOM304_CHECK"))) {System.out.println("Phone UI checks passed");return;}
        if ("room304-frame".equals(System.getenv("ROOM304_CHECK"))) {System.out.println("Room 304 framing passed");return;}
        if ("stairs-fire".equals(System.getenv("ROOM304_CHECK"))) {System.out.println("Stairs fire collision and descent checks passed");return;}
        if ("hallway".equals(System.getenv("ROOM304_CHECK"))) {System.out.println("Hallway desktop checks passed");return;}
        if ("achievements".equals(System.getenv("ROOM304_CHECK"))) {System.out.println("Achievement desktop checks passed");return;}
        System.out.println("Story desktop checks passed: A/B/C, "+interactions+" E/Enter interactions reached by walking, "+frames+" rendered frames, menu/replay, pause, notes, disk save/load, 16:9 and 4:3.");
    }
    private static void check(boolean condition,String message){if(!condition)throw new AssertionError(message);}
    private static void frame(int...held){keys=new HashSet<>();for(int key:held)keys.add(key);screen.render(1f/60);frames++;observeVisuals();}
    private static void press(int key){frame(key);frame();}
    private static void tick(){screen.render(.25f);frames++;observeVisuals();}
    private static final Set<String> walkingLines = new HashSet<>();
    private record WalkSample(String line,String id,float x,float y,boolean standable) {}
    private static final List<WalkSample> walkSamples = new ArrayList<>();
    private static final Rectangle ducEntranceCamera = new Rectangle();
    /** Where the group stood on the last line of C3-01; the next exploring frame must start them from there. */
    private static Map<String,Vector2> talkEnd;
    private static void observeVisuals(){
        var s=screen.session();
        if(talkEnd!=null&&!s.followers().isEmpty()){
            for(String id:s.followers()){var p=screen.world().actorPosition(id,s,screen.player());var q=talkEnd.get(id);
                check(q.dst(p.x,p.y)<=42f /* one 0.25 s drain tick at 160 px/s; a teleport was 100+ px */,id+" must not teleport when the talk ends: "+p.x+","+p.y+" vs "+q);}
            talkEnd=null;
        }
        if(s.dialogue().isActive()&&"C3-01-MAIN-D14".equals(s.dialogue().getLine().getId())){
            talkEnd=new HashMap<>();for(String id:List.of("trang","duc","nam")){var p=screen.world().actorPosition(id,s,screen.player());talkEnd.put(id,new Vector2(p.x,p.y));}
        }
        if(screen.session().dialogue().isActive() && screen.world().staging(screen.session(),screen.player())) {
            var line = s.dialogue().getLine();
            String walking = line.getId();
            check(line.getText().isBlank() || !screen.dialogueUI().isTextComplete(), "A line must stay hidden while actors walk: " + walking);
            walkingLines.add(walking);
            if(Set.of("C-01-MAIN","C-03-MAIN").contains(screen.session().block()))for(String id:List.of("linh","nga","hung")){
                if(id.equals("nga"))continue; // Nga is a ghost: she glides through desks and rides on Hùng's back
                var q=screen.world().actorPosition(id,screen.session(),screen.player());
                walkSamples.add(new WalkSample(walking,id,q.x,q.y,screen.world().canStand(q.x,q.y)));
            }
        }
        if(screen.session().registerTiltActive()) reachedRegisterTilt=true;
        if(!screen.session().dialogue().isActive()) {
            if(screen.session().exploring() && "GUARD_ROOM".equals(screen.world().scene().id)
                && "OBJ-09".equals(screen.session().objectiveId()) && visualChecks.add("objective-guard")) {
                snapshot("objective-guard");
            }
            return;
        }
        String id=screen.session().dialogue().getLine().getId();
        if ("C5-04-MAIN-D01".equals(id)) {
            check(!s.present("duc"), "Đức waits outside until Linh calls him");
            screen.world().cameraBounds(ducEntranceCamera);
        }
        if ("C5-04-MAIN-E02".equals(id)) {
            var position = screen.world().actorPosition("duc", s, screen.player());
            check(screen.world().canStand(position.x, position.y), "Đức walks on free floor");
            var shot = new Rectangle();
            screen.world().cameraBounds(shot);
            check(shot.equals(ducEntranceCamera), "The camera stays on Linh's frame while Đức walks in");
            if (visualChecks.add("duc-enters")) {
                var door = screen.world().scene().object("door.hall");
                check(walkingLines.contains(id) && position.x >= door.x && position.x < door.x + door.width
                    && position.y >= door.y && position.y < door.y + door.height, "Đức starts walking at the teacher's room doorway");
                String pose = screen.world().pose("duc");
                String walkAsset = world.npc("duc").animations.get(pose);
                var walkAnimation = walkAsset == null ? null : assets.animation(walkAsset);
                check(pose.startsWith("walk.") && walkAnimation != null && walkAnimation.getKeyFrames().length > 1,
                    "Đức's staged entrance uses an animated walk sprite");
                snapshot("duc-enters");
            }
        }
        if ("C5-04-MAIN-D03".equals(id) && visualChecks.add("duc-arrives")) {
            var position = screen.world().actorPosition("duc", s, screen.player());
            var slot = screen.world().scene().npcSlots.get("duc");
            check(visualChecks.contains("duc-enters") && s.present("duc") && !screen.world().staging(s, screen.player())
                && Vector2.dst(position.x, position.y, slot.x, slot.y) < .1f, "Linh speaks again only after Đức reaches his place");
            snapshot("duc-arrives");
        }
        if ("C3-02-MAIN-D07".equals(id) && !screen.world().staging(screen.session(),screen.player()) && visualChecks.add("gate-test")) {
            var gate=screen.world().scene().object("gate");var p=screen.world().actorPosition("nam",screen.session(),screen.player());
            check(Math.abs(p.x+9-gate.x-gate.width/2)<12 && gate.y-p.y<24,"Bà Năm walks up to the gate before trying it: "+p.x+","+p.y);
            for(String who:List.of("linh","trang","duc")){var q=screen.world().actorPosition(who,screen.session(),screen.player());check(q.y<p.y-20 && screen.world().canStand(q.x,q.y),who+" stays back behind bà Năm");}
            check("map.story.ground_floor".equals(screen.world().backgroundAsset(screen.session().state(),id)),"Gate still shut before bà Năm opens it");
            snapshot("gate-test");
        }
        if ("C3-02-MAIN-D09".equals(id) && visualChecks.add("gate-open")) {
            check("map.story.ground_floor_open".equals(screen.world().backgroundAsset(screen.session().state(),id)),"Gate shows open after bà Năm opens it");
            snapshot("gate-open");
        }
        if ("C3-01-HALL-D03".equals(id) && visualChecks.add("hall-calm")) {
            check(!screen.session().fireVisible(),"No fire on the calm hallway");snapshot("hall-calm");
        }
        if ("C3-01-HALL-D07".equals(id) && visualChecks.add("hall-calm-cabinet")) {
            var cabinet=screen.world().scene().object("fire.cabinet");var p=screen.world().actorPosition("linh",screen.session(),screen.player());
            float gap=cabinet.x-(p.x+world.player().footWidth);check(gap>0&&gap<40,"Linh stops beside the cabinet, leaving it in view: "+gap);
            check("normal".equals(StoryWorldView.propState("fire.cabinet",screen.session().state(),null)),"The cabinet still holds its extinguisher");
            snapshot("hall-calm-cabinet");
        }
        if ("C2-01-MAIN-D04".equals(screen.session().dialogue().getLine().getId())
            && visualChecks.add("fire-wake")) snapshot("fire-wake");
        if(!reachedRegisterTilt && "C1-04-READ".equals(screen.session().block())) {
            String text=screen.session().dialogue().getLine().getText();
            check(!text.toLowerCase(Locale.ROOT).contains("có mặt"),"The register revealed the original marking before tilting: "+id);
        }
        if(id!=null && (id.startsWith("C4-02-DUC") || id.startsWith("C3-01-MAIN-D")
            || id.startsWith("C3-05-UNHEARD-D") || id.startsWith("C3-05-HEARD-D"))) {
            check(screen.dialogueUI().inspectionAsset()==null,"NPC conversation must not retain a previous object close-up: "+id);
        }
        if("C1-04-READ-T02".equals(id)){check(StoryWorldView.OPEN_REGISTER_ART.equals(screen.dialogueUI().inspectionAsset()),"Reading the register must show open pages");if(visualChecks.add("open-register"))snapshot("register-open");}
        if("C1-04-HAUNT-E08".equals(id)){check(screen.world().pose("nga").equals("pose.seated"),"Haunt seated ghost binding");visualChecks.add("haunt");}
        if ("C4-05-MAIN-D06".equals(id)) {
            check("inspection.player_playing".equals(screen.dialogueUI().inspectionAsset())
                && screen.world().recording() != screen.session().state().knows(Clue.CASSETTE_CONTENT),
                "The machine plays on the first listen and on replay, with a recording indicator on the first listen");
            visualChecks.add("cassette-recording");
        }
        if ("C4-05-END-E01".equals(id)) check(!screen.session().state().knows(Clue.CASSETTE_CONTENT),
            "The cassette clue is still pending until the final beat completes");
        if("A-01-MAIN-E03".equals(id)){check(screen.world().pose("nga").equals("walk.down"),"Memory departure pose");visualChecks.add("memory");}
        if("C-01-MAIN-D02".equals(id)&&!screen.world().staging(screen.session(),screen.player())){var p=screen.world().actorPosition("linh",screen.session(),screen.player());check(Math.abs(p.x-screen.player().getX())>1||Math.abs(p.y-screen.player().getY())>1,"C visual placement must not mutate Player physics");visualChecks.add("c-staged");}
        if("C5-05-DENY-D01".equals(id)&&visualChecks.add("c5-deny"))check(!s.state().reached(Event.HUNG_DENIED_SIDE_B),"Hùng's denial counts only once C5-05 has played through");
        if("C5-06-RULE-D01".equals(id))check(s.state().reached(Event.HUNG_DENIED_SIDE_B),"C5-06 plays the rule variant only after the denial");
    }
    private static void drain(){
        for(int i=0;i<5000;i++){
            var session=screen.session();
            if(session.registerTiltActive()){
                photographRegister();
                continue;
            }
            if(session.fireExtinguish()!=null){
                if (visualChecks.add("retry-during-spray")) {
                    press(Input.Keys.E);
                    frame(Input.Keys.SPACE);
                    check(session.fireExtinguish().spraying(), "Extinguisher is spraying before suffocation");
                    suffocateAndRetry(Input.Keys.SPACE);
                    check(session.state().reached(Event.EXTINGUISHER_TAKEN), "Retry keeps the extinguisher");
                    walk("stairs");
                    press(Input.Keys.E);
                } else extinguishFire();
                continue;
            }
            if(session.lockPick()!=null){
                pickLock();
                continue;
            }
            if(session.tapeSplice()!=null){
                spliceTape();
                continue;
            }
            if(session.gateLock()!=null){
                turnGateKey();
                continue;
            }
            if(!session.dialogue().isActive()){
                for(int k=0;k<25;k++)frame();
                return;
            }
            var lineId = session.dialogue().getLine().getId();
            if (session.block()!=null && session.block().startsWith("C-04-")) escapeBlocks.add(session.block());
            if ("C1-04-HAUNT-E08".equals(lineId) && visualChecks.add("haunt-camera")) {
                checkNgaCamera(lineId, "C1-04-HAUNT-E09", false);
                continue;
            }
            if ("C6-01-GATHER-E10".equals(lineId) && visualChecks.add("final-camera")) {
                checkNgaCamera(lineId, "C6-01-GATHER-D11", true);
                continue;
            }
            if ("C6-01-GATHER-D09".equals(lineId)) {
                var p=screen.world().actorPosition("duc",session,screen.player());ducGather=new Vector2(p.x,p.y);
            }
            if ("C-01-MAIN-E01".equals(lineId) && visualChecks.add("c-give-shot")) {
                var duc=screen.world().actorPosition("duc",session,screen.player());
                check(ducGather!=null && ducGather.epsilonEquals(duc.x,duc.y,.5f),"Đức stays where he stood in the gathering when the register is given: "+ducGather+" -> "+duc.x+","+duc.y);
                checkEndingCShot(lineId, List.of("linh", "nga"), "ending-c-give");
                continue;
            }
            if ("C-02-MAIN-D06".equals(lineId) && visualChecks.add("c-nga-calm")) {
                check(!screen.world().ngaDemon(screen.session()), "Nga is still the quiet ghost before \"Thầy im đi!\"");
                continue;
            }
            if ("C-03-MAIN-E07".equals(lineId) && visualChecks.add("c-linh-runs")) {
                checkEndingCShot(lineId, List.of("linh", "hung"), "ending-c-linh-pulls-hung");
                var linh=screen.world().actorPosition("linh",screen.session(),screen.player());
                var hung=screen.world().actorPosition("hung",screen.session(),screen.player());
                check(Vector2.dst(linh.x,linh.y,hung.x,hung.y)<40,"Linh runs up to Hùng before pulling him: linh "+linh.x+","+linh.y+" hung "+hung.x+","+hung.y);
                continue;
            }
            if ("C-02-MAIN-D07".equals(lineId) && visualChecks.add("c-hung-before")) {
                check(!screen.world().hungPossessed(screen.session()), "Hùng is still himself before the fire flares");
                check(screen.world().ngaDemon(screen.session()), "Nga turns demon once she holds the register (ending C)");
                continue;
            }
            if ("C-03-MAIN-E01".equals(lineId) && visualChecks.add("c-fire-start")) {
                frame();
                check(screen.world().hungPossessed(screen.session()), "Hùng turns possessed as the fire flares");
                float early=screen.world().fireSpread();
                check(early<.2f,"The classroom fire starts small at the door, not all at once: "+early);
                for(int k=0;k<90;k++)frame();
                check(screen.world().fireSpread()>early,"The fire keeps spreading while the flare line shows");
                snapshot("ending-c-fire-start");
                continue;
            }
            if ("C-03-MAIN-D05".equals(lineId) && visualChecks.add("c-fire-spread")) {
                for(int k=0;k<4;k++)tick();
                snapshot("ending-c-fire-spread");
                continue;
            }
            if ("C-03-MAIN-E10".equals(lineId) && visualChecks.add("c-hung-shot")) {
                checkNgaBehindHung("as he starts toward the last desk");
                for(int k=0;k<60;k++)frame();
                check(screen.world().pose("hung").startsWith("walk.") && screen.world().hungPossessed(session),
                    "Hùng walks with the possessed art: "+screen.world().pose("hung"));
                {var n=screen.world().actorPosition("nga",session,screen.player());var u=screen.world().actorPosition("hung",session,screen.player());
                 check(Vector2.dst(n.x,n.y,u.x,u.y)<45 && screen.world().pose("nga").equals(screen.world().pose("hung").startsWith("walk.")?screen.world().pose("hung"):"idle.down"),
                     "Nga clings behind Hùng and faces his way halfway to the last desk: "+screen.world().pose("nga")+" / "+screen.world().pose("hung"));}
                snapshot("ending-c-nga-drives-hung");
                checkEndingCShot(lineId, List.of("linh", "hung"), "ending-c-hung-seated");
                check(screen.world().pose("hung").equals("pose.seated"), "Hùng sits down at the last desk");
                {var n=screen.world().actorPosition("nga",session,screen.player());var u=screen.world().actorPosition("hung",session,screen.player());var o=StoryWorldView.SEATED_GHOST_OFFSET;
                 check(Math.abs(n.x-u.x-o.x)<1.5f&&Math.abs(n.y-u.y-o.y)<1.5f&&screen.world().pose("nga").equals("idle.right"),
                     "Nga stands at the left of the seated Hùng and faces him: nga "+n.x+","+n.y+" "+screen.world().pose("nga")+" hung "+u.x+","+u.y);}
                visualChecks.add("seated");
                continue;
            }
            if ("B-02-MAIN-D02".equals(lineId) && visualChecks.add("b-farewell")) {
                for(int k=0;k<3;k++)tick();
                check(session.state().room()==RoomId.GUARD_ROOM && session.visibleNpcs().containsAll(List.of("trang","duc","nam","hung")),"B farewell shows everyone in the guard room");
                snapshot("ending-b-farewell");continue;
            }
            if ("A-02-MAIN-D01".equals(lineId) && visualChecks.add("a-farewell")) { checkAFarewell(); continue; }
            if ("A-02-MAIN-E08".equals(lineId) && visualChecks.add("a-handoff")) { checkAHandoff(); continue; }
            if ("A-02-MAIN-T09".equals(lineId) && visualChecks.add("a-photo")) { checkAPhoto(); continue; }
            if ("A-02-MAIN-TXT11".equals(lineId) && visualChecks.add("a-final")) {
                for(int k=0;k<3;k++)tick();
                check(screen.epilogueA().active() && !screen.epilogueA().showingCaption(),"A closing card keeps the captioned photo above the dialogue box");
                snapshot("ending-a-final");continue;
            }
            if ("C5-06-MAIN-D04".equals(lineId) && visualChecks.add("c-register-faint")) {
                for(int k=0;k<4;k++)tick();
                check(screen.registerName().active(),"C5-06 shows Linh's name faintly on the register page");
                checkRegisterName("c-register-faint");continue;
            }
            if ("C5-06-MAIN-D08".equals(lineId) && visualChecks.add("c-register-gone")) {
                for(int k=0;k<4;k++)tick();
                check(!screen.registerName().active(),"The faint name is gone once C5-06 moves on");
            }
            if ("C-05-MAIN-D02".equals(lineId) && visualChecks.add("c-facade")) {
                for(int k=0;k<3;k++)tick();
                check(screen.epilogueC().showingFacade() && !screen.epilogueC().showingCard(),"C-05 opens outside the gate on the burning school");
                check(!new SaveStore(save.path()).hasCompletedEnding(Ending.C),"C is not recorded once the group is out");
                // The burning-school painting is drawn under the smoke and firelight: the frame is not one flat colour.
                int w=Gdx.graphics.getBackBufferWidth(),h=Gdx.graphics.getBackBufferHeight();Set<Integer> colours=new HashSet<>();
                for(int k=1;k<6;k++){byte[] px=com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixels(w*k/6,h*5/6,1,1,false);colours.add(((px[0]&0xff)<<16)|((px[1]&0xff)<<8)|(px[2]&0xff));}
                check(colours.size()>1,"The C-05 burning-school painting is drawn: "+colours);
                snapshot("ending-c-facade");continue;
            }
            if ("C-05-MAIN-E07".equals(lineId) && visualChecks.add("c-window")) {
                for(int k=0;k<6;k++)tick();
                check(screen.epilogueC().showingFacade() && screen.epilogueC().silhouette()>0,"Nga stands in the burning 304 window");
                snapshot("ending-c-window");continue;
            }
            if ("C-05-MAIN-TXT12".equals(lineId) && visualChecks.add("c-card")) {
                for(int k=0;k<4;k++)tick();
                check(screen.epilogueC().showingCard(),"C closes on the black end card");
                check(!new SaveStore(save.path()).hasCompletedEnding(Ending.C),"C waits for its last card to be read");
                press(Input.Keys.ESCAPE);check(screen.isPaused(),"Pause over the C card");press(Input.Keys.ESCAPE);
                for(int k=0;k<3;k++)tick();
                check("C-05-MAIN-TXT12".equals(session.dialogue().getLine().getId()),"Pause does not skip the C card");
                snapshot("ending-c-card");continue;
            }
            if ("B-02-MAIN-D04".equals(lineId) && visualChecks.add("b-facade")) { checkBFacade(); continue; }
            if ("B-02-MAIN-E06".equals(lineId) && visualChecks.add("b-notebook")) { checkBNotebook(); continue; }
            if(!session.dialogue().getLine().getChoices().isEmpty()){
                for(int k=0;k<3;k++)tick();
                screen.dialogueUI().continueText();
                frame();
                return;
            }
            tick();
            if(session.dialogue().isActive() && !session.registerTiltActive())press(Input.Keys.ENTER);
        }
        throw new AssertionError("Dialogue stalled "+screen.session().block());
    }
    /** The unanswered call plays over the school facade with the third-floor window still lit. */
    private static void checkBFacade() {
        for(int k=0;k<3;k++)tick();
        var epilogue=screen.epilogue();
        check(epilogue.active() && !epilogue.showingNote() && epilogue.lightOut()==0,"B call shows the lit facade");
        snapshot("ending-b-facade");
    }
    /** A-02 opens in the guard room with all four beside Linh, clear of the dialogue box; nothing recorded yet. */
    private static void checkAFarewell() {
        for(int k=0;k<3;k++)tick();
        var session=screen.session();
        check(session.state().room()==RoomId.GUARD_ROOM && session.visibleNpcs().containsAll(List.of("trang","duc","nam","hung")),"A farewell shows everyone in the guard room");
        check(!new SaveStore(save.path()).hasCompletedEnding(Ending.A),"A is not recorded before its ending beat");
        Rectangle bounds=new Rectangle();screen.world().cameraBounds(bounds);
        float clear=bounds.y+bounds.height*screen.dialogueUI().worldClearance();
        for(String id:List.of("linh","trang","duc","nam","hung")) {
            var p=screen.world().actorPosition(id,session,screen.player());
            check(bounds.contains(p.x,p.y) && p.y>=clear,"A farewell keeps "+id+" in frame above the dialogue box: "+p.x+","+p.y+" clear "+clear);
        }
        check(screen.world().pose("linh").equals("idle.down"),"Linh faces the group in A, not the school");
        snapshot("ending-a-farewell");
    }
    /** The key and papers change hands under the ordinary-bell subtitle; the ending is set only when it closes. */
    private static void checkAHandoff() {
        for(int k=0;k<3;k++)tick();
        check("handoff".equals(screen.world().effect()),"A hand-off effect plays");
        check(screen.session().state().ending()==Ending.NONE,"A ending waits for the hand-off beat to finish");
        snapshot("ending-a-handoff");
    }
    /** Caption sits below the untouched photo, above the dialogue box; A is already recorded; pause cannot skip it. */
    private static void checkAPhoto() {
        for(int k=0;k<6;k++)tick();
        var view=screen.epilogueA();
        check("A-02-MAIN-T09".equals(screen.session().dialogue().getLine().getId()) && view.active() && view.showingCaption(),"A photo waits for the player");
        Rectangle photo=view.photoBounds(new Rectangle()),caption=view.captionBounds(new Rectangle());
        check(photo.width>0 && caption.width>0 && caption.y+caption.height<=photo.y && !caption.overlaps(photo),"A caption stays below the photo frame: "+photo+" / "+caption);
        check(caption.y>=480*screen.dialogueUI().worldClearance()-1,"A caption clears the dialogue box: "+caption);
        check(new SaveStore(save.path()).hasCompletedEnding(Ending.A),"A is recorded when the story sets it, before the end page");
        press(Input.Keys.ESCAPE);check(screen.isPaused(),"Pause over A photo");press(Input.Keys.ESCAPE);
        for(int k=0;k<3;k++)tick();
        check("A-02-MAIN-T09".equals(screen.session().dialogue().getLine().getId()),"Pause does not skip the A photo");
        snapshot("ending-a-photo");
    }
    /** Linh's page waits for Enter, survives pause, and is drawn after the window has gone dark. */
    private static void checkBNotebook() {
        for(int k=0;k<12;k++)tick();
        var epilogue=screen.epilogue();
        check("B-02-MAIN-E06".equals(screen.session().dialogue().getLine().getId()) && epilogue.showingNote() && epilogue.lightOut()==1,"B notebook waits for the player");
        press(Input.Keys.ESCAPE);check(screen.isPaused(),"Pause over B notebook");press(Input.Keys.ESCAPE);
        for(int k=0;k<3;k++)tick();
        check("B-02-MAIN-E06".equals(screen.session().dialogue().getLine().getId()),"Pause does not skip the B notebook");
        check(new SaveStore(save.path()).hasCompletedEnding(Ending.B),"B is recorded once the window has gone dark, before the end page");
        snapshot("ending-b-notebook");
    }
    private static void hold(int frames,int...held) {
        for(int i=0;i<frames;i++) frame(held);
        frame();
    }
    /**
     * Plays the C4-04 lock with keys only: one deliberate overset (holding W past the band), then every pin is
     * lifted with W and released inside its band; D moves the hairpin. Linh must not walk meanwhile.
     */
    private static void pickLock() {
        var session=screen.session();var lock=session.lockPick();
        float x=screen.player().getX(),y=screen.player().getY();
        check(lock.picking() && lock.selected()==0 && lock.mistakes()==0,"Lock starts at the first pin");
        hold(5,Input.Keys.D);
        check(lock.selected()==1,"D moves the hairpin to the next pin");
        press(Input.Keys.A);
        check(lock.selected()==0,"A moves it back");
        for(int k=0;k<400 && lock.mistakes()==0;k++) frame(Input.Keys.W);
        check(lock.mistakes()==1 && !lock.isSet(0),"Holding W past the band oversets the pin");
        for(int k=0;k<60;k++) frame(Input.Keys.W);
        check(lock.mistakes()==1,"Holding on after an overset costs nothing more");
        frame();
        while(lock.picking()){
            for(int k=0;k<400 && !lock.inBand();k++) frame(Input.Keys.W);
            check(lock.inBand(),"W lifts pin "+lock.selected()+" into its band");
            if(lock.setCount()==2 && visualChecks.add("lock-pick")) snapshot("lock-pick");
            frame();
        }
        check(lock.state()==LockPick.State.OPEN,"All five pins set open the lock");
        check(screen.player().getX()==x && screen.player().getY()==y,"Linh does not walk while picking");
        for(int k=0;k<120 && session.lockPick()!=null;k++) frame();
        check(session.lockPick()==null && "C4-04-OPEN".equals(session.block()),"Open lock continues in C4-04-OPEN: "+session.block());
    }
    /**
     * Plays the drill with keys only: E pulls the pin, S lowers the nozzle to the flames' base, A/D move between
     * the clusters and holding Space sprays. Spraying the tips first must do nothing. C2-02 has three clusters;
     * the C-04 stairs have fewer, but the smoke there takes breath faster.
     */
    private static void extinguishFire() {
        var session=screen.session();var drill=session.fireExtinguish();boolean escape=session.state().escaping();
        float x=screen.player().getX(),y=screen.player().getY(),breath=session.oxygen();
        check(!session.exploring() && drill.step()==FireExtinguish.Step.PULL_PIN,"Drill starts at the pin");
        hold(20,Input.Keys.SPACE);
        check(drill.burning()==drill.flames() && drill.step()==FireExtinguish.Step.PULL_PIN,"No spray before the pin");
        check(drill.flames()==(escape?StorySession.ESCAPE_FLAMES:FireExtinguish.FLAMES),"Drill flame count: "+drill.flames());
        if(escape)check(breath-session.oxygen()>21f/60*1.4f,"The C-04 stairs drill takes breath faster: "+breath+" -> "+session.oxygen());
        press(Input.Keys.E);
        check(drill.step()==FireExtinguish.Step.SPRAY,"E pulls the pin");
        hold(20,Input.Keys.SPACE);
        check(drill.intensity(1)==1,"Spraying the tips does not put the fire out");
        hold(70,Input.Keys.S);
        check(drill.nozzleY()==0,"S lowers the nozzle to the base");
        for(int i=0;i<drill.flames();i++){
            int frames=Math.round(Math.abs(drill.center(i)-drill.nozzleX())/.8f*60);
            if(frames>0) hold(frames,drill.center(i)<drill.nozzleX()?Input.Keys.A:Input.Keys.D);
            check(drill.target()==i,"Aim reaches flame "+i+" at "+drill.nozzleX());
            if(i==1){for(int k=0;k<30;k++)frame(Input.Keys.SPACE);check(drill.spraying(),"Space sprays");if(visualChecks.add(escape?"escape-drill":"fire-drill"))snapshot(escape?"ending-c-drill":"fire-drill");}
            hold(85,Input.Keys.SPACE);
            check(drill.intensity(i)==0,"Holding Space puts out flame "+i);
        }
        check(drill.complete(),"All clusters are out");
        check(screen.player().getX()==x && screen.player().getY()==y,"Linh does not walk during the drill");
        if(escape){
            for(int k=0;k<90 && session.fireExtinguish()!=null;k++) frame();
            check(session.fireExtinguish()==null && session.exploring() && session.state().reached(Event.ESCAPE_STAIRS_CLEAR),"The C-04 drill hands control back with the stairs clear");
            return;
        }
        for(int k=0;k<90 && session.fireExtinguish()!=null;k++) frame();
        check(session.fireExtinguish()==null && "C2-02-MAIN".equals(session.block()),"Drill returns to C2-02-MAIN: "+session.block());
        for(int k=0;k<40;k++)frame();if(visualChecks.add("fire-going-out"))snapshot("fire-going-out");
        for(int k=0;k<120;k++)frame();if(visualChecks.add("fire-out"))snapshot("fire-out");
    }
    /** C1-04 ends in the burning hallway; Trang's cabinet gives the extinguisher, then the stairs open. */
    private static void escapeFire() {
        var session=screen.session();
        check(session.state().room()==RoomId.HALLWAY && session.fireActive() && session.exploring(),"Linh wakes in the burning hallway");
        if(visualChecks.add("hallway-fire")) snapshot("hallway-fire");
        check(session.oxygenActive(),"Breath runs in the burning hallway");
        float before=session.oxygen();for(int k=0;k<30;k++)frame();
        check(session.oxygen()<before,"Breath falls while exploring the fire: "+before+" -> "+session.oxygen());
        if(visualChecks.add("suffocate")) suffocateAndRetry();
        checkStairsFireCollision(true);
        interact("stairs");
        check(session.state().room()==RoomId.HALLWAY && session.fireActive(),"The fire blocks the stairs without the extinguisher");
        interact("fire.cabinet");
        check(session.state().reached(Event.EXTINGUISHER_TAKEN),"Cabinet gives the extinguisher");
        interact("stairs");
        check(session.state().reached(Event.FIRE_OUT) && !session.fireActive() && session.state().room()==RoomId.HALLWAY,"Fire out at the stairs");
        check(session.fireVisible() && session.stairsFireOut(),"The rest of the hallway keeps burning after the stairs are cleared");
        checkStairsFireCollision(false);
        if(visualChecks.add("hallway-after-fire")) snapshot("hallway-after-fire");
    }
    private static void checkFireDoor(String expectedBlock) {
        walk("door.304");
        press(Input.Keys.E);
        check(expectedBlock.equals(screen.session().block()), "Expected door dialogue " + expectedBlock);
        drain();
        check(screen.session().exploring() && screen.session().state().room()==RoomId.HALLWAY,
            "The locked door returns control to Linh in the hallway");
    }
    private static void checkStairsFireCollision(boolean burning) {
        Player player = screen.player();
        Rectangle fire = screen.world().scene().stairsFireCollision.bounds();
        float originalX = player.getX(), originalY = player.getY();
        Rectangle feet = player.getBounds();
        float startY = fire.y - feet.height - 24;
        player.setPosition(fire.x + (fire.width - feet.width) / 2, startY);
        hold(20, Input.Keys.W);
        if (burning) {
            check(player.getY() > startY && feet.y + feet.height <= fire.y,
                "Linh can approach the stairs but cannot step into the flames");
        } else {
            check(feet.overlaps(fire), "Linh can step into the cleared stairway");
        }
        player.setPosition(originalX, originalY);
        frame();
    }
    /** Running out of breath shows the smoke game over; Enter on "Thử lại" wakes Linh again with full breath. */
    private static void suffocateAndRetry(int... held) {
        var session=screen.session();
        session.breathe(session.oxygen() - .01f);
        frame(held);
        check(session.suffocated() && session.fireExtinguish()==null,"Breath ran out and any spray was cancelled");
        float x=screen.player().getX();
        for(int k=0;k<90;k++)frame(Input.Keys.LEFT);
        check(screen.player().getX()==x,"Linh cannot walk once out of breath");
        press(Input.Keys.ESCAPE);check(!screen.isPaused(),"Esc does not open the pause menu over the game over");
        if (held.length == 0) snapshot("suffocate");
        press(Input.Keys.ENTER);
        for(int k=0;k<40;k++)frame();
        check(!session.suffocated() && session.exploring() && session.oxygen()>StorySession.OXYGEN_SECONDS-2,"Retry gives full breath and control back");
        check(session.state().room()==RoomId.HALLWAY && session.fireActive(),"Retry wakes Linh in the burning hallway");
        var wake = screen.world().scene().spawn("fire_wake");
        check(screen.player().getX()==wake.x && screen.player().getY()==wake.y,"Retry returns to the wake-up point");
        frame(Input.Keys.D);
        check(screen.player().getX()>wake.x,"Linh can move after retry");
        frame();
    }
    /** After the gathering Nga stays the shadow seated at the last desk; Đức keeps the spot he had in the gathering. */
    private static void checkLastDeskSeat(String moment) {
        var session=screen.session();var desk=screen.world().scene().object("lastdesk");
        var nga=screen.world().actorPosition("nga",session,screen.player());var duc=screen.world().actorPosition("duc",session,screen.player());
        check(session.visibleNpcs().contains("nga") && desk.bounds().contains(nga.x+world.npc("nga").footWidth/2,nga.y),"Nga sits at the last desk: "+moment+" "+nga.x+","+nga.y);
        check(ducGather!=null && ducGather.epsilonEquals(duc.x,duc.y,.5f),"Đức does not jump after the gathering: "+moment+" "+ducGather+" -> "+duc.x+","+duc.y);
        check(screen.world().canStand(duc.x,duc.y),"Đức stands on free floor: "+moment);
    }
    /** The register layer is drawn above the dialogue box; the name row sits inside the page. */
    private static void checkRegisterName(String name) {
        var view=screen.registerName();
        Rectangle page=view.pageBounds(new Rectangle()),row=view.nameBounds(new Rectangle());
        check(page.width>0 && page.contains(row),"Register name row stays on the page: "+page+" / "+row);
        check(page.y>=480*screen.dialogueUI().worldClearance()-1,"Register page clears the dialogue box: "+page);
        press(Input.Keys.ESCAPE);check(screen.isPaused(),"Pause over the register page");press(Input.Keys.ESCAPE);
        for(int k=0;k<3;k++)tick();
        check(view.active(),"Pause keeps the register page");
        snapshot(name);
    }
    // Ending C walks Linh to the last desk (C-01) and seats Hùng there (C-03); the camera keeps both above the dialogue frame.
    private static Vector2 ducGather;
    /** C-03: Nga's ghost holds thầy Hùng from behind, one step above him on screen, wherever he stands or walks. */
    private static void checkNgaBehindHung(String when) {
        var view = screen.world();
        var nga = view.actorPosition("nga", screen.session(), screen.player());
        var hung = view.actorPosition("hung", screen.session(), screen.player());
        check(Math.abs(nga.x - hung.x) < 1.5f && Math.abs(nga.y - hung.y - 38) < 1.5f,
            "Nga stands right behind Hùng " + when + ": nga " + nga.x + "," + nga.y + " hung " + hung.x + "," + hung.y);
    }
    private static void checkEndingCShot(String line, List<String> staged, String name) {
        var view = screen.world();
        var session = screen.session();
        check(walkingLines.contains(line), "Ending C actors walk to their marks before the line shows: " + line);
        int walked = 0;
        while (view.staging(session, screen.player()) && walked++ < 900) frame();
        check(!view.staging(session, screen.player()), "Ending C walk never arrived: " + line);
        // Every walked frame stays on free floor, except the first step out of a staged spot beside a desk
        // and the last step from the aisle into a seat.
        Map<String, WalkSample> starts = new HashMap<>();
        for (WalkSample sample : walkSamples) {
            if (!sample.line().equals(line)) continue;
            var start = starts.computeIfAbsent(sample.id(), id -> sample);
            var arrived = view.actorPosition(sample.id(), session, screen.player());
            check(sample.standable() || Vector2.dst(sample.x(), sample.y(), arrived.x, arrived.y) <= 48
                    || Vector2.dst(sample.x(), sample.y(), start.x(), start.y()) <= 40,
                sample.id() + " walked through furniture at " + sample.x() + "," + sample.y() + ": " + line);
        }
        for (int i = 0; i < 40; i++) frame();
        check(session.dialogue().getLine().getId().equals(line), "Ending C shot must wait for Enter: " + line);
        check(view.focusCameraActive(), "Camera frames the ending C beat: " + line);
        var shot = new Rectangle();
        view.cameraBounds(shot);
        float dialogueTop = shot.y + shot.height * screen.dialogueUI().worldClearance();
        for (String id : staged) {
            var actor = view.actorPosition(id, session, screen.player());
            check(actor.y > dialogueTop && shot.contains(actor.x, actor.y), id + " must stand above the dialogue frame: " + line);
        }
        snapshot(name);
    }
    private static void checkNgaCamera(String reveal, String nextLine, boolean finale) {
        var view = screen.world();
        var session = screen.session();
        var player = screen.player();
        float x = player.getX(), y = player.getY();
        int width = Gdx.graphics.getWidth(), height = Gdx.graphics.getHeight();
        if (!finale) {
            Gdx.graphics.setWindowedMode(640, 480);
            Gdx.input = scripted;
            screen.resize(640, 480);
            frame();
        }
        var initial = new Rectangle();
        var focus = new Rectangle();
        view.cameraBounds(initial);
        for (int i = 0; i < 100; i++) frame(Input.Keys.D);
        view.cameraBounds(focus);
        check(session.dialogue().getLine().getId().equals(reveal), "Nga reveal must wait for Enter: " + reveal);
        check(view.focusCameraActive() && Math.abs(focus.y - initial.y) > 16, "Camera must pan toward Nga: " + reveal);
        check(player.getX() == x && player.getY() == y, "Movement locked during Nga reveal: " + reveal);
        check(screen.dialogueUI().inspectionAsset() == null, "The desk close-up must clear for Nga: " + reveal);
        var nga = view.actorPosition("nga", session, player);
        var profile = world.npc("nga");
        float lowerOverlay = finale ? screen.dialogueUI().worldClearance() : 40f / 480f;
        float dialogueTop = focus.y + focus.height * lowerOverlay;
        float ghostWidth = profile.canvasWidth * profile.scale, ghostHeight = profile.canvasHeight * profile.scale;
        float ghostLeft = nga.x + profile.footWidth / 2 - ghostWidth * profile.anchorX;
        float ghostBottom = nga.y - ghostHeight * profile.anchorY;
        check(ghostBottom > dialogueTop && focus.contains(ghostLeft, ghostBottom)
            && focus.contains(ghostLeft + ghostWidth, ghostBottom + ghostHeight + 18),
            "Nga's full sprite and label must be above the dialogue frame: " + reveal);
        for (String id : session.visibleNpcs()) {
            var actor = view.actorPosition(id, session, player);
            check(actor.y > dialogueTop && focus.contains(actor.x, actor.y), "Missing " + id + " from shot: " + reveal);
        }
        check(y > dialogueTop && focus.contains(x, y), "Linh should fit in the shot: " + reveal);
        snapshot(finale ? "nga-finale" : "nga-first-reveal");
        press(Input.Keys.ENTER);
        check(session.dialogue().getLine().getId().equals(nextLine), "Enter advances Nga reveal: " + reveal);
        if (finale) {
            for (int i = 0; i < 75; i++) frame(Input.Keys.D);
            check(view.focusCameraActive() && screen.dialogueUI().isTextComplete(), "Dialogue continues in the focused shot");
            press(Input.Keys.ENTER);
        }
        check(view.focusCameraActive(), "Camera starts a gradual return: " + reveal);
        for (int i = 0; i < 35; i++) frame(Input.Keys.D);
        view.cameraBounds(focus);
        float aspect = (float)Gdx.graphics.getWidth() / Gdx.graphics.getHeight();
        float normalWidth = Math.min(view.scene().width, 360f * aspect);
        float normalHeight = normalWidth / aspect;
        float normalX = Math.clamp(x + player.getBounds().width / 2 - normalWidth / 2, 0, view.scene().width - normalWidth);
        float normalY = Math.clamp(y + player.getSpriteHeight() / 2 - normalHeight / 2, 0, view.scene().height - normalHeight);
        check(!view.focusCameraActive() && Math.abs(focus.x-normalX)<.01f && Math.abs(focus.y-normalY)<.01f
                && Math.abs(focus.width-normalWidth)<.01f && Math.abs(focus.height-normalHeight)<.01f,
            "Camera returns to Linh: " + reveal);
        check(player.getX() == x && player.getY() == y, "Movement locked while camera returns: " + reveal);
        if (!finale) {
            Gdx.graphics.setWindowedMode(width, height);
            Gdx.input = scripted;
            screen.resize(width, height);
        }
    }
    private static void choice(String id){drain();var options=screen.session().dialogue().getLine().getChoices();int index=-1;for(int i=0;i<options.size();i++)if(options.get(i).getId().equals(id))index=i;check(index>=0,"Choice missing "+id+" / "+screen.session().block());while(!id.equals(screen.dialogueUI().selectedChoiceId()))press(Input.Keys.DOWN);press(Input.Keys.ENTER);drain();}
    private static void walk(String id) {
        Player player=screen.player();SceneCatalog.Scene scene=screen.world().scene();Rectangle target;Rectangle usable=null;
        if(screen.session().visibleNpcs().contains(id)){SceneCatalog.Point p=world.npcPosition(screen.session().state(),id);target=new Rectangle(p.x,p.y,world.player().footWidth,world.player().footHeight);}else{target=scene.object(id).interactionBounds();if(scene.object(id).usableFrom!=null)usable=scene.object(id).usableFrom.bounds();}
        // The last step towards the target moves the feet a little further, so keep a margin inside usableFrom.
        Rectangle usableInner=usable==null?null:new Rectangle(usable.x,usable.y+4,usable.width,usable.height-8);
        float sx=player.getX(),sy=player.getY();List<Wall> walls=screen.world().walls(screen.session());boolean approachFromLeft=Set.of("cabinet.upper","player","crate").contains(id),approachFromRight=Set.of("window","desk").contains(id)&&scene.id.equals("ROOM_304"),approachFromAbove=id.equals("door.hall")&&target.y<32;
        record Cell(int x,int y){}ArrayDeque<Cell> queue=new ArrayDeque<>();Map<Cell,Cell> previous=new HashMap<>();Cell start=new Cell(0,0),goal=null;queue.add(start);previous.put(start,null);
        while(!queue.isEmpty()) {
            Cell c=queue.remove();float x=sx+c.x*10,y=sy+c.y*10;Rectangle feet=new Rectangle(x,y,world.player().footWidth,world.player().footHeight);
            boolean below=feet.y+feet.height<=target.y-2 && target.y-feet.y-feet.height<=22 && Math.abs(feet.x+feet.width/2-target.x-target.width/2)<=12;
            boolean left=feet.x+feet.width<=target.x-2 && target.x-feet.x-feet.width<=22 && Math.abs(feet.y+feet.height/2-target.y-target.height/2)<=12;
            boolean above=feet.y>=target.y+target.height+2 && feet.y-target.y-target.height<=22 && feet.x+feet.width>target.x && feet.x<target.x+target.width;
            boolean right=feet.x>=target.x+target.width+2 && feet.x-target.x-target.width<=22 && Math.abs(feet.y+feet.height/2-target.y-target.height/2)<=12;
            if((approachFromLeft?left:approachFromRight?right:approachFromAbove?above:below)&&(usableInner==null||usableInner.contains(feet))){goal=c;break;}
            for(int[] offset:new int[][]{{0,1},{1,0},{0,-1},{-1,0}}){Cell n=new Cell(c.x+offset[0],c.y+offset[1]);if(previous.containsKey(n))continue;float nx=sx+n.x*10,ny=sy+n.y*10;Rectangle nf=new Rectangle(nx,ny,feet.width,feet.height);if(!screen.world().canStand(nx,ny)||walls.stream().anyMatch(w->w.getBounds().overlaps(nf)))continue;previous.put(n,c);queue.add(n);}
        }
        check(goal!=null,"No reachable interaction cell "+scene.id+"/"+id);List<Cell> path=new ArrayList<>();for(Cell c=goal;previous.get(c)!=null;c=previous.get(c))path.add(c);Collections.reverse(path);
        for(Cell cell:path){float x=sx+cell.x*10,y=sy+cell.y*10;for(int i=0;i<12;i++){float dx=x-player.getX(),dy=y-player.getY();if(Math.abs(dx)<1&&Math.abs(dy)<1)break;int key=Math.abs(dx)>1?(dx>0?Input.Keys.D:Input.Keys.A):(dy>0?Input.Keys.W:Input.Keys.S);keys=Set.of(key);float remaining=Math.abs(dx)>1?Math.abs(dx):Math.abs(dy);float speed=world.player().speed*(scene.id.equals("HALLWAY")?1.15f:1f);screen.render(Math.min(1f/60,remaining/speed));frames++;observeVisuals();}check(Math.abs(player.getX()-x)<1&&Math.abs(player.getY()-y)<1,"Walking blocked "+id+" at "+player.getX()+","+player.getY()+" towards "+x+","+y+" / "+screen.session().block()+" exploring="+screen.session().exploring()+" suffocated="+screen.session().suffocated()+" oxygen="+screen.session().oxygen());}
        frame(approachFromLeft?Input.Keys.D:approachFromRight?Input.Keys.A:approachFromAbove?Input.Keys.S:Input.Keys.W);frame();check(id.equals(screen.world().target()),"Wrong E target "+id+" / "+screen.world().target());
    }
    private static void interact(String id){check(screen.session().exploring(),"Interaction outside exploration "+id);walk(id);press(interactions%2==0?Input.Keys.ENTER:Input.Keys.E);interactions++;drain();}
    private static void begin(boolean skip,SaveStore.Loaded saved){if(screen!=null)screen.dispose();reachedRegisterTilt=false;storyAudio=new AudioSettings();screen=new GameScreen(assets,content,world,save,storyAudio,skip,saved,()->{},e->{});screen.resize(960,540);screen.show();drain();}
    private static void decision(){
        int priorPhotos=registerPhotos;
        interact("desk");
        check(registerPhotos==priorPhotos+1 && screen.session().state().knows(Clue.ALTERED_REGISTER),
            "First reading must require one successful photograph and complete the altered-register clue");
        escapeFire();
        if(priorPhotos==0){
            // Room 304 is still on fire until bà Năm: the door turns Linh back instead of replaying the register.
            interact("door.304");
            check(screen.session().state().room()==RoomId.HALLWAY && registerPhotos==1,"Burning 304 stays closed after the stairs fire");
        }
        downstairs();interact("guard.door");escort();interact("cabinet");
    }
    private static void followersStandFree(String where){
        var session=screen.session();
        for(String id:session.followers()){var p=screen.world().actorPosition(id,session,screen.player());
            check(screen.world().followerArriving(id)||screen.world().canStand(p.x,p.y),id+" stands inside furniture in "+where+": "+p.x+","+p.y);}
    }
    /** Linh leads Trang, Đức and bà Năm from the guard room up to 304; they walk her trail and never block her. */
    private static void escort(){
        var session=screen.session();
        check(session.exploring() && session.state().room()==RoomId.GUARD_ROOM && session.followers().size()==3,"The guard room talk hands control back with the group: "+session.followers());
        check(talkEnd==null,"The first frame after the guard room talk was checked for teleports");
        interact("door.hall");
        check(session.state().room()==RoomId.GROUND_FLOOR && session.followers().size()==3,"The group follows into the lobby");
        check(screen.world().followerArriving("nam"),"Bà Năm comes through the door only after Linh walks in");
        walk("stairs.up");
        for(int k=0;k<60;k++)frame();
        var linh=screen.player();var walls=screen.world().walls(session);
        for(String id:session.followers()){
            var p=screen.world().actorPosition(id,session,linh);
            float d=(float)Math.hypot(p.x-linh.getX(),p.y-linh.getY());
            check(!screen.world().followerArriving(id) && d>20 && d<240,id+" walks close behind Linh: "+d);
            check(walls.stream().noneMatch(w->w.getBounds().contains(p.x+1,p.y+1)),id+" must not block Linh while following");
        }
        followersStandFree("lobby");
        if(visualChecks.add("escort-lobby"))snapshot("escort-lobby");
        press(Input.Keys.E);interactions++;drain();
        check(session.exploring() && session.state().room()==RoomId.HALLWAY && session.state().reached(GameState.Event.FIRE_DISPROVED) && !session.fireVisible(),"The calm hallway disproves the fire");
        check(visualChecks.contains("hall-calm") && visualChecks.contains("hall-calm-cabinet"),"The calm-hallway cutscene was shown");
        var cabinet=screen.world().scene().object("fire.cabinet");
        float gap=cabinet.x-(linh.getX()+world.player().footWidth);check(gap>0&&gap<40 && linh.getY()<cabinet.y,"Linh ends beside the cabinet: "+gap);
        interact("door.304");
        check(session.state().room()==RoomId.ROOM_304 && session.followers().size()==3,"The group follows Linh into 304");
        check(screen.world().followerArriving("nam"),"Bà Năm waits at the 304 door until Linh walks in");
        // Coming in through the door, every frame: nobody crosses a desk between the doorway and Linh.
        for(int k=0;k<45;k++){frame(Input.Keys.D);followersStandFree("304 doorway");}
        for(int k=0;k<60;k++){frame();followersStandFree("304 doorway");}
        frame();
        check(!screen.world().followerArriving(session.followers().get(0)),"The first follower steps in once Linh walks ahead");
        if(visualChecks.add("escort-304"))snapshot("escort-304");
        // Between the desks the group keeps to Linh's path: nobody stands on a desk, a chair or a wall.
        walk("cabinet");for(int k=0;k<90;k++)frame();followersStandFree("304");
        // Looking at something mid-escort leaves everyone where they stood, during the close-up and after it.
        walk("crate");Map<String,Vector2> before=new HashMap<>();
        for(String id:session.followers()){var p=screen.world().actorPosition(id,session,screen.player());before.put(id,new Vector2(p.x,p.y));}
        press(Input.Keys.E);interactions++;
        check(session.dialogue().isActive(),"The crate opens a remark during the escort");
        for(int k=0;k<20;k++){frame();for(String id:session.followers()){var p=screen.world().actorPosition(id,session,screen.player());check(before.get(id).dst(p.x,p.y)<1,id+" moved while Linh looked at the crate");}}
        drain();
        for(int k=0;k<30;k++){frame();followersStandFree("304 after a close-up");for(String id:session.followers()){var p=screen.world().actorPosition(id,session,screen.player());check(before.get(id).dst(p.x,p.y)<1,id+" moved after the close-up");}}
        if(visualChecks.add("escort-304-desks"))snapshot("escort-304-desks");
    }
    // After the fire, the hallway stairs lead straight down to the lobby.
    private static void downstairs(){interact("stairs");check(screen.session().state().room()==RoomId.GROUND_FLOOR,"Stairs reach the lobby");}
    private static void investigate() throws ReflectiveOperationException {
        decision();
        byte[] lockedCabinet = cabinetPixels();
        choice("C3-04-CHOICE02");
        choice("C3-04-CHOICE03");
        var state = screen.session().state();
        check(!state.cabinetLocked() && state.book() == BookLocation.CARRIED, "Continuing the investigation reopens the cabinet");
        check(Arrays.equals(lockedCabinet, cabinetPixels()), "The reopened cabinet must use the cabinet painted into the map");
        if (visualChecks.add("cabinet-after-fire")) cabinetAfterFire();
    }
    /** Later visits: the extinguisher still hangs untouched, and Linh only remarks on it. */
    private static void cabinetAfterFire() {
        interact("door.hall");
        var session = screen.session();
        check(session.state().room() == RoomId.HALLWAY && !session.fireVisible(), "Quiet hallway after the fire");
        check("normal".equals(StoryWorldView.propState("fire.cabinet", session.state(), null)), "The cabinet shows its extinguisher again");
        walk("fire.cabinet");
        press(Input.Keys.E);
        check("RE-FIRE-CABINET".equals(session.block()), "Cabinet remark after the fire: " + session.block());
        for (int k = 0; k < 20; k++) frame();
        snapshot("cabinet-after-fire");
        drain();
        check(session.exploring(), "Reflection returns to exploring");
        interact("door.304");
    }
    private static void guard(){interact("door.hall");downstairs();interact("guard.door");}
    private static void room(){interact("door.hall");if(screen.session().state().room()==RoomId.GROUND_FLOOR)interact("stairs.up");interact("door.304");}
    private static void ready() throws ReflectiveOperationException {
        investigate();interact("photo");guard();readGuardRecords();room();interact("crate");interact("player");
        guard();interact("nam");choice("CHO-NAM-BAT");
        check(screen.session().state().pickingBatteryCabinet() && !screen.session().state().has(GameState.Item.BATTERY_PACK),"Bà Năm points at her locked cabinet");
        interact("guard.drawer");interact("guard.table");interact("guard.cabinet");
        check(screen.session().state().has(GameState.Item.BATTERY_PACK),"The picked cabinet gives the batteries");
        room();
        checkCassetteTrial(visualChecks.contains("cassette-sound") && !visualChecks.contains("cassette-muted"));
        interact("door.hall");downstairs();interact("door.hung");interact("hung");
        choice("C5-01-CHOICE03");choice("C5-01-CHOICE04");room();interact("desk");
    }

    private static void checkCassetteTrial(boolean muted) {
        storyAudio.muted = muted;
        String suffix = muted ? "muted" : "sound";
        var session = screen.session();
        walk("player");press(Input.Keys.E);interactions++;
        check("inspection.player_open".equals(screen.dialogueUI().inspectionAsset()), "Installing batteries shows the open tray");
        for (int i = 0; i < 4; i++) tick();
        press(Input.Keys.ENTER);
        check(StorySession.CASSETTE_PLAY.equals(session.dialogue().getLine().getId())
            && "inspection.player_powered".equals(screen.dialogueUI().inspectionAsset()), "Powered cassette waits for a click");
        Stage stage = screen.dialogueUI().getStage();
        if (visualChecks.add("cassette-play-" + suffix)) snapshot("cassette-play-" + suffix);
        click(stage, "inspection-action");frame();
        check(StorySession.CASSETTE_NOISE.equals(session.dialogue().getLine().getId())
            && "inspection.player_playing".equals(screen.dialogueUI().inspectionAsset())
            && session.dialogue().getLine().getText().contains("rè"), "Playback shows the running machine and the noise subtitle");
        press(Input.Keys.ESCAPE);
        for (int i = 0; i < 24; i++) tick();
        check(StorySession.CASSETTE_NOISE.equals(session.dialogue().getLine().getId()), "Pause freezes the cassette trial");
        press(Input.Keys.ESCAPE);
        for (int i = 0; i < 20; i++) tick();
        check(StorySession.CASSETTE_EJECT.equals(session.dialogue().getLine().getId())
            && session.dialogue().getLine().getText().contains("kẹt"), "Jam subtitle appears at the end of playback");
        check("inspection.player_powered".equals(screen.dialogueUI().inspectionAsset()), "Jammed machine stops playing");
        click(stage, "inspection-action");frame();
        check(StorySession.CASSETTE_PULL.equals(session.dialogue().getLine().getId()), "Eject starts the tape pull");
        for (int i = 0; i < 10; i++) tick();
        check(StorySession.CASSETTE_REVEAL.equals(session.dialogue().getLine().getId())
            && "inspection.cassette_burnt".equals(screen.dialogueUI().inspectionAsset()), "Burnt tape image stays on the reveal");
        check(session.state().tapeLocation() == TapeLocation.CARRIED && !session.state().knows(Clue.CASSETTE_CONTENT),
            "Failed trial returns the tape without granting its contents");
        for (int i = 0; i < 4; i++) tick();
        check(StorySession.CASSETTE_REVEAL.equals(session.dialogue().getLine().getId())
            && screen.dialogueUI().isTextComplete(), "The completed reveal stays on screen until dismissed");
        if (visualChecks.add("cassette-" + suffix)) snapshot("cassette-burnt-" + suffix);
        press(Input.Keys.ENTER);
        checkTapeRepair(suffix);
        checkTimedCassette(suffix);
        drain();
        check(session.state().knows(Clue.CASSETTE_CONTENT), "The full C4-05 recording awards its clue after the closing beat");
        ProgressSnapshot.validateForResume(session.state());
        checkCassetteReplay(suffix);
        storyAudio.muted = false;
    }

    private static void checkTapeRepair(String suffix) {
        var session = screen.session();
        TapeRepair repair = session.tapeRepair();
        check(repair != null && !session.exploring() && !session.canSave(), "The burnt tape opens a modal repair board");
        Stage stage = (Stage) Gdx.input.getInputProcessor();
        float x = screen.player().getX(), y = screen.player().getY();
        frame(Input.Keys.W, Input.Keys.E, Input.Keys.N);frame();
        check(screen.player().getX() == x && screen.player().getY() == y && session.tapeRepair() == repair,
            "Movement, room interactions and notes are blocked behind the repair board");

        pointOnTape(stage, .21f, .21f, .12f);
        frame();
        check(repair.cut(TapeRepair.End.LEFT) < 0, "A dashed guide that covers only part of the tape cannot mark a cut");
        pointerOverride = stage.stageToScreenCoordinates(tapePoint(stage, .21f, .5f));
        frame();
        check(tapeRedAt(stage, .21f, .5f) < 36, "The black cut guide appears at the scissors pointer before clicking");
        if (visualChecks.add("cassette-cut-guide-" + suffix)) snapshot("cassette-cut-guide-" + suffix);
        pointerOverride = null;
        pointOnTape(stage, .37f, .37f);
        pointOnTape(stage, .78f, .78f);
        click(stage, "tape-repair-action"); frame();
        check(repair.step() == TapeRepair.Step.CUT && repair.cutError(TapeRepair.End.LEFT)
            && !repair.cutError(TapeRepair.End.RIGHT), "A cut into the burn is marked at the wrong line while the valid cut stays");
        if (visualChecks.add("cassette-repair-error-" + suffix)) snapshot("cassette-repair-error-" + suffix);
        press(Input.Keys.ESCAPE);
        for (int i = 0; i < 4; i++) tick();
        check(screen.isPaused() && Gdx.input.getInputProcessor() != stage, "Pause takes input away from the repair board");
        press(Input.Keys.ESCAPE);
        check(Gdx.input.getInputProcessor() == stage && repair.cutError(TapeRepair.End.LEFT), "Resume keeps the cut and its feedback");

        pointOnTape(stage, .21f, .21f);
        check(Math.abs(repair.cut(TapeRepair.End.LEFT) - .21f) < .003f,
            "A guide spanning the tape marks its exact horizontal cut position");
        click(stage, "tape-repair-action"); frame();
        check(repair.step() == TapeRepair.Step.REMOVE, "Moving only the wrong cut allows the retry to succeed");
        click(stage, "tape-repair-action"); frame();
        check(repair.step() == TapeRepair.Step.ALIGN, "Discarding the damaged strip exposes both clean ends");
        pointOnTape(stage, .12f, .35f);
        pointOnTape(stage, .06f, .18f);
        frame();
        check(repair.edge(TapeRepair.End.LEFT) == TapeRepair.CENTER, "The visible outer tape can pull its cut end inward");
        check(tapeVisibleAt(stage, .06f) && tapeVisibleAt(stage, .94f) && !tapeVisibleAt(stage, .65f),
            "The strip reaches both sides of the tray, with a gap only between the cut ends");
        if (visualChecks.add("cassette-align-" + suffix)) snapshot("cassette-align-" + suffix);
        var splice = (com.badlogic.gdx.scenes.scene2d.ui.TextButton) stage.getRoot().findActor("tape-repair-action");
        check(splice.isDisabled() && !repair.canSplice(), "Splicing stays disabled with a visible gap");
        click(stage, "tape-repair-action"); frame();
        check(repair.step() == TapeRepair.Step.ALIGN && !session.state().knows(Clue.CASSETTE_CONTENT), "Premature splice leaves the tape unchanged");
        float left = repair.edge(TapeRepair.End.LEFT), right = repair.edge(TapeRepair.End.RIGHT);
        press(Input.Keys.ESCAPE); press(Input.Keys.ESCAPE);
        check(repair.step() == TapeRepair.Step.ALIGN && repair.edge(TapeRepair.End.LEFT) == left
            && repair.edge(TapeRepair.End.RIGHT) == right, "Pausing during alignment preserves both tape positions");
        pointOnTape(stage, .88f, .60f);
        frame();
        check(repair.canSplice() && !splice.isDisabled(), "Dragging the second end close enough snaps the tape together");
        check(tapeVisibleAt(stage, .06f) && tapeVisibleAt(stage, .65f) && tapeVisibleAt(stage, .94f),
            "Both visible lengths are continuous once the cut ends meet");
        click(stage, "tape-repair-action"); frame();
        check(repair.step() == TapeRepair.Step.COMPLETE && !session.state().knows(Clue.CASSETTE_CONTENT),
            "The splice is visible without awarding the recording clue");
        check(tapeVisibleAt(stage, .06f) && tapeVisibleAt(stage, .94f), "The repaired asset still spans the tray after splicing");
        if (visualChecks.add("cassette-spliced-" + suffix)) snapshot("cassette-spliced-" + suffix);
        click(stage, "tape-repair-action"); frame();
        check(session.tapeRepair() == null && "C4-05-MAIN-E01".equals(session.dialogue().getLine().getId())
            && !session.state().knows(Clue.CASSETTE_CONTENT), "The repaired tape returns to the recorder without granting the clue");
        for (int i = 0; i < 24; i++) tick();
        press(Input.Keys.ENTER);
        check(StorySession.CASSETTE_PLAY_RECORDING.equals(session.dialogue().getLine().getId())
            && "inspection.player_powered".equals(screen.dialogueUI().inspectionAsset()) && !screen.world().recording()
            && !session.state().knows(Clue.CASSETTE_CONTENT), "The powered recorder waits for a click after inserting the tape");
        Stage dialogueStage = screen.dialogueUI().getStage();
        var play = (com.badlogic.gdx.scenes.scene2d.ui.TextButton) dialogueStage.getRoot().findActor("inspection-action");
        check(play.isVisible() && play.getText().toString().equals("Phát băng"), "The cassette close-up offers a Play button");
        if (visualChecks.add("cassette-replay-button-" + suffix)) snapshot("cassette-replay-button-" + suffix);
        click(dialogueStage, "inspection-action"); frame();
        check(session.cassetteRecordingActive() && "C4-05-MAIN-E05".equals(session.dialogue().getLine().getId())
            && "inspection.player_playing".equals(screen.dialogueUI().inspectionAsset())
            && !session.state().knows(Clue.CASSETTE_CONTENT), "Clicking Play starts full playback without repeating the jam or granting the clue");
    }

    private static void checkTimedCassette(String suffix) {
        var session = screen.session();
        for (int i = 0; i < 8; i++) press(Input.Keys.ENTER);
        check("C4-05-MAIN-E05".equals(session.dialogue().getLine().getId())
            && !screen.dialogueUI().getStage().getRoot().findActor("dialogue-next").isVisible(), "Rapid Enter and the Next button cannot skip the recording");
        float[] starts = {5f, 7.9f, 11.9f, 14.7f, 17.1f, 20.7f, 23f, 26.7f};
        String[] captions = {"ROOM05", "D06", "D07", "D08", "E09", "E10", "D11", "D12"};
        for (int i = 0; i < starts.length; i++) {
            // Supply audio positions so the hidden-window test does not wait for real-time playback.
            session.updateCassettePosition(starts[i]);
            frame();
            check(("C4-05-MAIN-" + captions[i]).equals(session.dialogue().getLine().getId()) && screen.dialogueUI().isTextComplete(),
                "The full subtitle appears at " + starts[i] + " seconds");
            if (i == 1) {
                long revision = session.dialogue().getRevision();
                press(Input.Keys.ESCAPE);
                for (int j = 0; j < 50; j++) tick();
                check(screen.isPaused() && session.dialogue().getRevision() == revision, "Pause freezes the same recording subtitle");
                press(Input.Keys.ESCAPE);
            }
        }
        if (visualChecks.add("cassette-timed-" + suffix)) snapshot("cassette-timed-" + suffix);
        session.updateCassettePosition(30.9f);
        frame();
        check("C4-05-MAIN-D12".equals(session.dialogue().getLine().getId()) && !session.state().knows(Clue.CASSETTE_CONTENT),
            "The last words stay on screen until the end of the WAV");
        session.updateCassettePosition(Float.POSITIVE_INFINITY);
        frame();
        check("C4-05-MAIN-E14".equals(session.dialogue().getLine().getId()) && !session.state().knows(Clue.CASSETTE_CONTENT),
            "The first listen continues to the original reactions after the recording");
    }

    private static void checkCassetteReplay(String suffix) {
        var session = screen.session();
        interact("player");
        Stage stage = screen.dialogueUI().getStage();
        if (visualChecks.add("cassette-replay-menu-" + suffix)) snapshot("cassette-replay-menu-" + suffix);
        click(stage, "CHO-PLAYER-REPLAY"); frame();
        check(session.cassetteRecordingActive() && "C4-05-MAIN-E05".equals(session.dialogue().getLine().getId())
            && !screen.world().recording(), "The replay button restarts the same recording from the beginning");
        session.updateCassettePosition(7.9f); frame();
        session.updateCassettePosition(Float.POSITIVE_INFINITY); frame();
        check(session.exploring() && session.state().knows(Clue.CASSETTE_CONTENT), "Replay returns directly to exploration");
        String progress = ProgressSnapshot.encode(session.state());
        interact("player");
        click(stage, "CHO-PLAYER-REPLAY"); frame();
        session.updateCassettePosition(3f); frame();
        check(session.cassetteReplayActive(), "A second replay is playing before Esc");
        press(Input.Keys.ESCAPE);
        check(session.exploring() && !session.cassetteRecordingActive() && !screen.isPaused()
            && progress.equals(ProgressSnapshot.encode(session.state())), "Esc stops a replay and returns to exploration unchanged");
        interact("player");
        click(stage, "CHO-PLAYER-TRANSCRIPT"); frame();
        check(session.cassetteRecordingTitle().equals(session.dialogue().getCurrentLine()), "The transcript is still available on the machine");
        drain();
    }

    private static void pointOnTape(Stage stage, float from, float to) {
        pointOnTape(stage, from, to, .5f);
    }

    private static void pointOnTape(Stage stage, float from, float to, float height) {
        Vector2 start = stage.stageToScreenCoordinates(tapePoint(stage, from, height));
        Vector2 end = stage.stageToScreenCoordinates(tapePoint(stage, to, height));
        stage.touchDown(Math.round(start.x), Math.round(start.y), 0, Input.Buttons.LEFT);
        if (from != to) stage.touchDragged(Math.round(end.x), Math.round(end.y), 0);
        stage.touchUp(Math.round(end.x), Math.round(end.y), 0, Input.Buttons.LEFT);
    }

    private static Vector2 tapePoint(Stage stage, float along, float height) {
        Actor track = stage.getRoot().findActor("tape-repair-track");
        check(track != null, "The tape track is visible");
        return track.localToStageCoordinates(new Vector2(along * track.getWidth(), height * track.getHeight()));
    }

    private static boolean tapeVisibleAt(Stage stage, float along) {
        return tapeRedAt(stage, along, .5f) > tapeRedAt(stage, along, .7f) + 8;
    }

    private static int tapeRedAt(Stage stage, float along, float height) {
        Vector2 point = stage.getViewport().project(tapePoint(stage, along, height));
        int x = (int) (point.x * Gdx.graphics.getBackBufferWidth() / Gdx.graphics.getWidth());
        int y = (int) (point.y * Gdx.graphics.getBackBufferHeight() / Gdx.graphics.getHeight());
        return Byte.toUnsignedInt(com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixels(x, y, 1, 1, false)[0]);
    }
    private static void snapshot(String name){int width=Gdx.graphics.getBackBufferWidth(),height=Gdx.graphics.getBackBufferHeight();byte[] pixels=com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixels(0,0,width,height,true);Pixmap pix=new Pixmap(width,height,Pixmap.Format.RGBA8888);pix.getPixels().put(pixels);try{PixmapIO.writePNG(Gdx.files.local("../lwjgl3/build/story-"+name+".png"),pix);}finally{pix.dispose();}}
    private static void checkTmx(Path folder) throws Exception {
        SceneCatalog.Scene original=world.scene(RoomId.ROOM_304);StringBuilder xml=new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?><map version=\"1.10\" orientation=\"orthogonal\" renderorder=\"right-down\" width=\"20\" height=\"15\" tilewidth=\"32\" tileheight=\"32\" infinite=\"0\">");
        xml.append("<objectgroup name=\"collisions\">");for(var b:original.collisions)xml.append("<object x=\"").append(b.x).append("\" y=\"").append(480-b.y-b.height).append("\" width=\"").append(b.width).append("\" height=\"").append(b.height).append("\"/>");xml.append("</objectgroup><objectgroup name=\"spawns\">");
        for(var spawn:original.spawns.entrySet())xml.append("<object name=\"").append(spawn.getKey()).append("\" x=\"").append(spawn.getValue().x).append("\" y=\"").append(480-spawn.getValue().y).append("\"><point/></object>");xml.append("</objectgroup><objectgroup name=\"interactables\">");
        for(var o:original.objects)xml.append("<object name=\"").append(o.id).append("\" x=\"").append(o.x).append("\" y=\"").append(480-o.y-o.height).append("\" width=\"").append(o.width).append("\" height=\"").append(o.height).append("\"/>");xml.append("</objectgroup></map>");
        Path tmx=folder.resolve("geometry.tmx");Files.writeString(tmx,xml.toString());var map=new com.badlogic.gdx.maps.tiled.TmxMapLoader().load(tmx.toAbsolutePath().toString());
        var method=StoryWorldView.class.getDeclaredMethod("importGeometry",SceneCatalog.Scene.class,com.badlogic.gdx.maps.tiled.TiledMap.class);method.setAccessible(true);
        try {
            SceneCatalog.Scene imported=(SceneCatalog.Scene)method.invoke(screen.world(),original,map);check(imported.width==640&&imported.height==480,"TMX pixel scale");check(imported.spawn("entry").y==original.spawn("entry").y,"TMX Y coordinate conversion");check(imported.objects.size()==original.objects.size(),"TMX logical IDs");
            var renderer=new com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer(map,1);try{var camera=new com.badlogic.gdx.graphics.OrthographicCamera();camera.setToOrtho(false,640,480);renderer.setView(camera);renderer.render();}finally{renderer.dispose();}
        }finally{map.dispose();}
        Files.writeString(tmx,xml.toString().replace("name=\"spawns\"","name=\"missing\""));var invalid=new com.badlogic.gdx.maps.tiled.TmxMapLoader().load(tmx.toAbsolutePath().toString());try{try{method.invoke(screen.world(),original,invalid);throw new AssertionError("Missing TMX spawn layer accepted");}catch(java.lang.reflect.InvocationTargetException e){check(e.getCause() instanceof IllegalArgumentException,"TMX clear error");}}finally{invalid.dispose();Files.deleteIfExists(tmx);}
        System.out.println("TMX adapter checks passed: real loader/renderer, pixel scale, Y conversion, ID preservation, missing-layer rejection.");
    }
    private static void menuPress(com.badlogic.gdx.Screen menu,int key){keys=Set.of(key);menu.render(1f/60);keys=Set.of();menu.render(1f/60);}
    private static byte[] cabinetPixels() throws ReflectiveOperationException {
        var view = screen.world();
        var cabinet = view.scene().object("cabinet");
        // Sample the world pass without the dialogue panel or interaction marker.
        view.render(screen.session(), screen.player(), false);
        return worldPixels(cabinet.x + 8, cabinet.y + 4, cabinet.width - 16, cabinet.height - 8);
    }

    private static void readGuardRecords() throws ReflectiveOperationException {
        var view = screen.world();
        var records = view.scene().object("records");
        view.render(screen.session(), screen.player(), false);
        byte[] actual = worldPixels(80, 326, 87, 68);
        String asset = records.asset;
        boolean inBackground = records.inBackground;
        try {
            records.asset = null;
            records.inBackground = true;
            view.render(screen.session(), screen.player(), false);
            check(Arrays.equals(actual, worldPixels(80, 326, 87, 68)), "Guard records must use only the papers painted on the desk");
        } finally {
            records.asset = asset;
            records.inBackground = inBackground;
        }
        check(records.bounds().contains(145, 380), "The records marker belongs above the papers on the desk");
        walk("records");
        press(Input.Keys.E);
        interactions++;
        check("inspection.papers".equals(screen.dialogueUI().inspectionAsset()), "The painted records open their close-up");
        drain();
        check(screen.session().state().knows(Clue.EVACUATION_AND_REPORT), "Reading the painted records grants the clue");
    }

    private static byte[] interactionPixels(String id) throws ReflectiveOperationException {
        float x,y,width;
        if(screen.session().visibleNpcs().contains(id)) {
            var npc=world.npc(id);var p=screen.world().actorPosition(id,screen.session(),screen.player());
            width=npc.canvasWidth*npc.scale;x=p.x+npc.footWidth/2-width*npc.anchorX;
            y=p.y+npc.canvasHeight*npc.scale*(1-npc.anchorY)+20;
        } else {var object=screen.world().scene().object(id);x=object.x;y=object.y+object.height+20;width=object.width;}
        return worldPixels(x,y,width,24);
    }
    private static byte[] worldPixels(float x,float y,float width,float height) throws ReflectiveOperationException {
        var field=StoryWorldView.class.getDeclaredField("viewport");field.setAccessible(true);
        var viewport=(com.badlogic.gdx.utils.viewport.Viewport)field.get(screen.world());
        var lower=viewport.project(new com.badlogic.gdx.math.Vector3(x,y,0));
        var upper=viewport.project(new com.badlogic.gdx.math.Vector3(x+width,y+height,0));
        return com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixels((int)lower.x,(int)lower.y,(int)Math.ceil(upper.x-lower.x),(int)Math.ceil(upper.y-lower.y),false);
    }
    private static boolean hasInteractionMark(String id) throws ReflectiveOperationException {
        byte[] shown=interactionPixels(id);
        screen.world().render(screen.session(),screen.player(),false);
        byte[] hidden=interactionPixels(id);
        screen.world().render(screen.session(),screen.player(),true);
        return !Arrays.equals(shown,hidden);
    }
    private static void checkInteractionMarks() throws ReflectiveOperationException {
        walk("player");frame();
        check("player".equals(screen.world().target()),"Cassette player is reachable on its resized table");
        var cassette=screen.world().scene().object("player");String fallback=cassette.asset;
        check(cassette.inBackground&&cassette.variants.isEmpty(),"Cassette uses painted map art; close-up variants are separate");
        try {
            screen.world().render(screen.session(),screen.player(),false);
            byte[] painted=worldPixels(cassette.x,cassette.y,cassette.width,cassette.height);
            cassette.asset=null;screen.world().render(screen.session(),screen.player(),false);
            check(Arrays.equals(painted,worldPixels(cassette.x,cassette.y,cassette.width,cassette.height)),"World cassette contains only the background image");
            cassette.asset=fallback;cassette.inBackground=false;screen.world().render(screen.session(),screen.player(),false);
            check(!Arrays.equals(painted,worldPixels(cassette.x,cassette.y,cassette.width,cassette.height)),"Pixel check detects the former doubled cassette sprite");
        } finally {cassette.asset=fallback;cassette.inBackground=true;screen.world().render(screen.session(),screen.player(),true);}
        byte[] first=interactionPixels("player");check(hasInteractionMark("player"),"Selected object renders the actual marker pixels");
        check(!hasInteractionMark("crate"),"Only one of the nearby objects receives a marker");
        snapshot("interaction-player-16x9");
        boolean markerChanged=false;
        for(int i=0;i<5 && !markerChanged;i++) {
            tick();
            markerChanged=!Arrays.equals(first,interactionPixels("player"));
        }
        check(markerChanged,"Interaction marker advances through its animation frames");
        frame();check("player".equals(screen.world().target()),"Stationary selection remains stable");
        walk("crate");frame();check("crate".equals(screen.world().target()),"Crate beside the right edge of the podium is reachable");
        check(hasInteractionMark("crate")&&!hasInteractionMark("player"),"Marker follows the selected target without leaving the old marker");
        snapshot("interaction-crate-16x9");
        screen.world().render(screen.session(),screen.player(),false);
        check(!hasInteractionMark("crate"),"Paused/transition presentation suppresses the marker");frame();
        press(Input.Keys.N);screen.world().render(screen.session(),screen.player(),true);
        check(!hasInteractionMark("crate"),"Notes suppress interaction markers");press(Input.Keys.N);
        press(Input.Keys.E);check(screen.session().dialogue().isActive(),"E interacts with the marked crate");
        screen.world().render(screen.session(),screen.player(),true);
        check(!hasInteractionMark("crate"),"Dialogue suppresses interaction markers");drain();
        walk("trang");check(hasInteractionMark("trang"),"NPC receives the same interaction marker above its name");snapshot("interaction-npc-16x9");
        Gdx.graphics.setWindowedMode(800,600);Gdx.input=scripted;screen.resize(800,600);frame();
        check(hasInteractionMark("trang"),"Marker remains aligned after 4:3 resize");snapshot("interaction-npc-4x3");
        Gdx.graphics.setWindowedMode(960,540);Gdx.input=scripted;screen.resize(960,540);
        screen.player().setPosition(300,90);frame();check(screen.world().target()==null,"No interaction selected outside all ranges");
        int hudSampleY = Gdx.graphics.getBackBufferHeight() - 40;
        byte[] objectivePixels = com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixels(25, hudSampleY, 32, 16, false);
        int width = Gdx.graphics.getBackBufferWidth();
        // The objective HUD also disappears when interaction is disabled. Compare the scene below it.
        int heightBelowHud = Gdx.graphics.getBackBufferHeight() * 3 / 4;
        byte[] far = com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixels(0, 0, width, heightBelowHud, false);
        screen.world().render(screen.session(),screen.player(),false);
        check(Arrays.equals(far, com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixels(0, 0, width, heightBelowHud, false)),
            "No marker rendered when far from interactables");
        check(!Arrays.equals(objectivePixels, com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixels(25, hudSampleY, 32, 16, false)),
            "Objective HUD hides when exploration controls are disabled");
        System.out.println("Interaction markers passed: real animated pixels, nearest/tied/overlapping objects, E target, NPC, modal suppression, far range and resize.");
    }
    private static void checkInspectionUi() {
        walk("window");frame();
        int[] before=roomPixel(330,190);
        float x=screen.player().getX(),y=screen.player().getY();
        String progress=ProgressSnapshot.encode(screen.session().state());
        frame(Input.Keys.E,Input.Keys.D);interactions++;
        check("inspection.window".equals(screen.dialogueUI().inspectionAsset()),"E shows the selected close-up immediately");
        String first=screen.session().dialogue().getLine().getText();
        for(int i=0;i<8;i++)frame(Input.Keys.E,Input.Keys.D);
        check(screen.player().getX()==x&&screen.player().getY()==y,"Inspection blocks movement");
        check(first.equals(screen.session().dialogue().getLine().getText()),"Held E must not skip inspected object text");
        check(progress.equals(ProgressSnapshot.encode(screen.session().state())),"Viewing a window must not grant progress");
        int[] dark=roomPixel(330,190);
        check(dark[0]+dark[1]+dark[2]<(before[0]+before[1]+before[2])*.5f,"Inspection darkens the world behind the artwork");
        screen.dialogueUI().continueText();frame();snapshot("inspection-window-16x9");
        var art=(com.badlogic.gdx.scenes.scene2d.ui.Image)screen.dialogueUI().getStage().getRoot().findActor("inspection-art");
        check(art.isVisible()&&art.getY()>170&&art.getTop()<420,"Close-up fits above the dialogue text");
        int loaded=assets.loadedCount();
        press(Input.Keys.ESCAPE);frame(Input.Keys.D);
        check(!screen.isPaused()&&screen.session().exploring()&&screen.dialogueUI().inspectionAsset()==null,"Esc leaves an inspected object instead of pausing");
        check(progress.equals(ProgressSnapshot.encode(screen.session().state())),"Leaving an inspection with Esc grants nothing");
        walk("window");press(Input.Keys.E);interactions++;
        check("inspection.window".equals(screen.dialogueUI().inspectionAsset()),"E reopens the object after Esc");
        screen.dialogueUI().continueText();frame();
        Gdx.graphics.setWindowedMode(800,600);Gdx.input=scripted;screen.resize(800,600);frame();snapshot("inspection-window-4x3");
        check(art.isVisible(),"Resize preserves close-up");
        Gdx.graphics.setWindowedMode(960,540);Gdx.input=scripted;screen.resize(960,540);frame();
        drain();check(screen.dialogueUI().inspectionAsset()==null,"Finishing interaction removes close-up");
        press(Input.Keys.E);interactions++;
        check("inspection.window".equals(screen.dialogueUI().inspectionAsset()),"Repeated E reopens the same object");
        check(assets.loadedCount()==loaded,"Repeated inspection reuses managed textures");drain();
        press(Input.Keys.N);check(screen.dialogueUI().inspectionAsset()==null,"Notes must not retain the previous object");press(Input.Keys.N);
        walk("cabinet");press(Input.Keys.E);interactions++;
        check("inspection.cabinet_locked".equals(screen.dialogueUI().inspectionAsset()),"Locked cabinet uses its close-up variant");
        screen.dialogueUI().continueText();frame();snapshot("inspection-cabinet-16x9");drain();
        walk("player");press(Input.Keys.E);interactions++;
        check("inspection.player".equals(screen.dialogueUI().inspectionAsset()),"Cassette player uses full-size close-up");
        screen.dialogueUI().continueText();frame();snapshot("inspection-player-16x9");drain();
        walk("trang");press(Input.Keys.E);interactions++;
        check(screen.dialogueUI().inspectionAsset()==null,"NPC dialogue must not reuse object close-up");
        checkDialogueFrame();drain();
        System.out.println("Inspection UI passed: E/held keys, real dim pixels, movement lock, Esc leave/reopen, resize 16:9/4:3, repeat/cache, notes and NPC cleanup.");
    }
    private static Rectangle actorBounds(com.badlogic.gdx.scenes.scene2d.Actor actor) {
        var position=actor.localToStageCoordinates(new com.badlogic.gdx.math.Vector2());
        return new Rectangle(position.x,position.y,actor.getWidth(),actor.getHeight());
    }
    private static com.badlogic.gdx.math.Vector2 actorScreenCenter(com.badlogic.gdx.scenes.scene2d.Stage stage,String actorName) {
        var actor=stage.getRoot().findActor(actorName);
        check(actor!=null&&actor.getWidth()>0&&actor.getHeight()>0,"Click target must be laid out: "+actorName);
        var point=actor.localToStageCoordinates(new com.badlogic.gdx.math.Vector2(actor.getWidth()/2,actor.getHeight()/2));
        return stage.stageToScreenCoordinates(point);
    }
    private static void click(com.badlogic.gdx.scenes.scene2d.Stage stage,String actorName) {
        var point=actorScreenCenter(stage,actorName);
        stage.touchDown(Math.round(point.x),Math.round(point.y),0,Input.Buttons.LEFT);
        stage.touchUp(Math.round(point.x),Math.round(point.y),0,Input.Buttons.LEFT);
    }
    private static void holdTiltButton(String name) {
        var stage=appStage();
        var point=actorScreenCenter(stage,name);
        int x=Math.round(point.x),y=Math.round(point.y);
        stage.touchDown(x,y,0,Input.Buttons.LEFT);
        for(int i=0;i<8;i++)frame();
        stage.touchUp(x,y,0,Input.Buttons.LEFT);
        frame();
    }
    private static void photographRegister() {
        var session=screen.session();
        float hiddenInk=session.registerInkVisibility();
        check(!session.canPhotographRegister() && hiddenInk==0,"An untilted register must hide the underlying ink");
        check(!session.state().knows(Clue.ALTERED_REGISTER),"Opening the tilt view must not award the clue");
        if(registerPhotos==0){
            frame();
            snapshot("register-tilt-hidden");
            checkRegisterControls();
        }
        int key=registerPhotos==1?Input.Keys.D:Input.Keys.RIGHT;
        for(int i=0;i<300 && !session.canPhotographRegister();i++)frame(key);
        frame();
        check(session.registerTiltActive() && session.canPhotographRegister() && session.registerInkVisibility()>hiddenInk,
            "Holding the tilt key must bring out the original ink and enable the camera");
        if(registerPhotos==0){
            snapshot("register-tilt-readable");
            click(appStage(),"photograph");
            frame();
        } else {
            frame(Input.Keys.ENTER);
        }
        check(!session.registerTiltActive() && session.dialogue().isActive(),"Photographing must return to the story");
        check(!session.state().knows(Clue.ALTERED_REGISTER),"The clue must wait for the story beat after photographing");
        check("C1-04-READ-E09".equals(session.dialogue().getLine().getId()),"Capturing must trigger the shutter immediately");
        if(registerPhotos>0){
            for(int i=0;i<60;i++)frame(Input.Keys.ENTER);
            check("C1-04-READ-D07".equals(session.dialogue().getLine().getId()),
                "The shutter must finish automatically and holding Enter must leave Linh's discovery on screen");
        }
        frame();
        registerPhotos++;
    }
    private static void checkRegisterControls() {
        var session=screen.session();
        float x=screen.player().getX(),y=screen.player().getY(),initialAngle=session.registerTilt();
        String progress=ProgressSnapshot.encode(session.state());
        check(!session.exploring() && !session.canSave(),"The register is modal");
        press(Input.Keys.ENTER);
        press(Input.Keys.E);
        press(Input.Keys.N);
        for(int i=0;i<12;i++)frame(Input.Keys.W);
        frame();
        click(appStage(),"photograph");
        frame();
        check(session.registerTiltActive() && !session.isNotes() && session.registerTilt()==initialAngle,
            "Confirmation keys and a premature photo must leave the register open at the same angle");

        Gdx.graphics.setWindowedMode(640,480);Gdx.input=scripted;screen.resize(640,480);frame();
        holdTiltButton("tiltRight");
        float right=session.registerTilt();
        check(right>initialAngle,"Holding the right control must tilt the register at 640x480");
        holdTiltButton("tiltLeft");
        check(session.registerTilt()<right,"Holding the left control must reverse the tilt");
        Gdx.graphics.setWindowedMode(960,540);Gdx.input=scripted;screen.resize(960,540);frame();
        for(int i=0;i<12;i++)frame(Input.Keys.D);
        float partialAngle=session.registerTilt();
        frame(Input.Keys.A);
        check(session.registerTilt()<partialAngle,"A must reverse the tilt set by D");
        frame();
        partialAngle=session.registerTilt();
        float partialInk=session.registerInkVisibility();
        press(Input.Keys.ESCAPE);
        check(screen.isPaused(),"Esc opens pause during the register challenge");
        var saveButton=(com.badlogic.gdx.scenes.scene2d.ui.TextButton)appStage().getRoot().findActor("menu-option-1");
        check(saveButton.isDisabled(),"The pause menu must disable saving during the register challenge");
        for(int i=0;i<12;i++)frame(Input.Keys.D);
        press(Input.Keys.ESCAPE);
        check(!screen.isPaused() && session.registerTiltActive() && session.registerTilt()==partialAngle
            && session.registerInkVisibility()==partialInk,"Resuming must preserve the page angle and ink");
        check(screen.player().getX()==x && screen.player().getY()==y && ProgressSnapshot.encode(session.state()).equals(progress),
            "Register controls and the pause menu must leave Linh and story progress in place");
    }
    private static void checkDialogueFrame() {
        var ui=screen.dialogueUI();var stage=ui.getStage();
        var frame=(com.badlogic.gdx.scenes.scene2d.ui.Image)stage.getRoot().findActor("dialogue-frame");
        var batch=new com.badlogic.gdx.graphics.g2d.SpriteBatch();
        try {
            stage.getViewport().apply();com.badlogic.gdx.utils.ScreenUtils.clear(.8f,.5f,.2f,1);
            batch.setProjectionMatrix(stage.getCamera().combined);batch.begin();frame.draw(batch,1);batch.end();
            int[] expected={71,49,29};
            for(float sampleY:new float[]{100,frame.getY()+2}) {
                int[] actual=roomPixel(320,sampleY);
                for(int channel=0;channel<3;channel++)check(Math.abs(actual[channel]-expected[channel])<=4,"Dialogue body must blend at 75% opacity without overlapping fills or shadow");
            }
            int[] border=roomPixel(frame.getX(),100);
            check(border[0]>160&&border[1]>120,"Dialogue border remains solid gold");
        } finally {batch.dispose();}
        frame();
        var line=screen.session().dialogue().getLine();
        click(stage,"dialogue-next");frame();
        check(ui.isTextComplete()&&line==screen.session().dialogue().getLine(),"Mouse reveal must not skip the NPC line");
        for(int[] size:new int[][]{{640,480},{1280,960},{800,600},{960,540},{1280,720}}) {
            Gdx.graphics.setWindowedMode(size[0],size[1]);Gdx.input=scripted;screen.resize(size[0],size[1]);frame();
            Rectangle panel=actorBounds(stage.getRoot().findActor("dialogue-frame"));
            Rectangle body=actorBounds(stage.getRoot().findActor("dialogue-text"));
            Rectangle controls=actorBounds(stage.getRoot().findActor("dialogue-controls"));
            Rectangle hint=actorBounds(stage.getRoot().findActor("dialogue-hint"));
            var speaker=stage.getRoot().findActor("dialogue-speaker");Rectangle tab=actorBounds(speaker);
            check(panel.contains(body)&&panel.contains(controls)&&panel.contains(hint),"Text/footer must stay inside the dialogue frame after resize");
            check(body.y>controls.y+controls.height&&hint.x+hint.width<controls.x,"Body and footer controls must not overlap");
            check(speaker.isVisible()&&tab.y<panel.y+panel.height&&tab.y+tab.height>panel.y+panel.height,"Speaker tab must attach to top border");
            if(size[0]==960||size[0]==800)snapshot("dialogue-trang-"+size[0]+"x"+size[1]);
        }
        click(stage,"dialogue-menu");frame();check(screen.isPaused(),"Footer Menu must open pause by mouse after resize");
        press(Input.Keys.ESCAPE);frame();check(line==screen.session().dialogue().getLine(),"Pause/resume preserves framed dialogue");
        click(stage,"dialogue-next");frame();
        check(line!=screen.session().dialogue().getLine(),"Footer Next must advance a completed line by mouse");
        Gdx.graphics.setWindowedMode(960,540);Gdx.input=scripted;screen.resize(960,540);frame();
        System.out.println("Dialogue frame passed: body/footer containment, attached name tab, five window sizes, mouse reveal/next/menu and pause/resume.");
    }
    private static void checkPauseMenuUi() {
        float x=screen.player().getX(),y=screen.player().getY();press(Input.Keys.ESCAPE);
        var stage=(com.badlogic.gdx.scenes.scene2d.Stage)Gdx.input.getInputProcessor();
        for(int[] size:new int[][]{{640,480},{1280,960},{800,600},{960,540},{1280,720}}) {
            Gdx.graphics.setWindowedMode(size[0],size[1]);Gdx.input=scripted;screen.resize(size[0],size[1]);frame(Input.Keys.D);
            var card=(com.badlogic.gdx.scenes.scene2d.ui.Table)stage.getRoot().findActor("menu-panel");
            Rectangle bounds=actorBounds(card);
            var title=(com.badlogic.gdx.scenes.scene2d.ui.Label)stage.getRoot().findActor("menu-title");
            check(title.getText().toString().equals("Tạm dừng"),"Pause header must contain only the approved title");
            long labels=java.util.stream.StreamSupport.stream(card.getChildren().spliterator(),false).filter(a->a instanceof com.badlogic.gdx.scenes.scene2d.ui.Label).count();
            check(labels==1,"No room-name subtitle above pause heading");
            check(bounds.width<400&&bounds.height<=440
                &&Math.abs(bounds.x+bounds.width/2-stage.getWidth()/2)<1
                &&Math.abs(bounds.y+bounds.height/2-stage.getHeight()/2)<1,
                "Pause card fits and stays centered after resize");
            check(bounds.contains(actorBounds(title))&&bounds.contains(actorBounds(stage.getRoot().findActor("menu-footer"))),"Pause title and shortcuts fit inside frame");
            for(int i=0;i<6;i++)check(bounds.contains(actorBounds(stage.getRoot().findActor("menu-option-"+i))),"Pause action stays inside frame");
            check(screen.isPaused()&&screen.player().getX()==x&&screen.player().getY()==y,"Pause menu must keep movement locked");
            if(size[0]==960||size[0]==800)snapshot("pause-menu-"+size[0]+"x"+size[1]);
        }
        Gdx.graphics.setWindowedMode(960,540);Gdx.input=scripted;screen.resize(960,540);frame();
        click(stage,"menu-option-2");frame();frame();
        check(((com.badlogic.gdx.scenes.scene2d.ui.Label)stage.getRoot().findActor("menu-title")).getText().toString().equals("Hướng dẫn"),"Mouse opens framed Help");
        snapshot("pause-help-16x9");click(stage,"menu-option-0");frame();frame();
        click(stage,"menu-option-3");frame();frame();
        check(((com.badlogic.gdx.scenes.scene2d.ui.Label)stage.getRoot().findActor("menu-title")).getText().toString().equals("Âm thanh"),"Mouse opens framed Audio");
        var master=(com.badlogic.gdx.scenes.scene2d.ui.TextButton)stage.getRoot().findActor("menu-option-0");String before=master.getText().toString();
        press(Input.Keys.RIGHT);
        check(!before.equals(((com.badlogic.gdx.scenes.scene2d.ui.TextButton)stage.getRoot().findActor("menu-option-0")).getText().toString()),"Audio Right changes master volume");
        snapshot("pause-audio-16x9");
        for(int i=0;i<4;i++)press(Input.Keys.DOWN);
        String mute=((com.badlogic.gdx.scenes.scene2d.ui.TextButton)stage.getRoot().findActor("menu-option-4")).getText().toString();press(Input.Keys.ENTER);
        check(!mute.equals(((com.badlogic.gdx.scenes.scene2d.ui.TextButton)stage.getRoot().findActor("menu-option-4")).getText().toString()),"Framed Audio mute still toggles");
        press(Input.Keys.UP);press(Input.Keys.ENTER);
        click(stage,"menu-option-5");frame();frame();
        check(((com.badlogic.gdx.scenes.scene2d.ui.Label)stage.getRoot().findActor("menu-title")).getText().toString().equals("Về menu chính?"),"Mouse opens leave confirmation");
        click(stage,"menu-option-0");frame();frame();click(stage,"menu-option-0");frame();frame();
        check(!screen.isPaused()&&screen.session().exploring(),"Stay then Resume returns to exploration");
        System.out.println("Pause menu passed: title without room subtitle, centered frame at five sizes, mouse Help/Audio/leave/resume, keyboard volume/mute/back and movement lock.");
    }
    private static com.badlogic.gdx.scenes.scene2d.Stage achievementStage() {
        var stage=appStage();
        var actor=stage.getRoot().findActor("achievement-view");
        check(actor instanceof Group,"Achievement screen owns input while open");
        checkCompactAchievementPanel(stage,(Group)actor);
        check(stage.getRoot().findActor("menu-option-0")==null,"Parent menu does not receive achievement input");
        return stage;
    }

    private static void checkCompactAchievementPanel(Stage stage,Group panel) {
        var bounds=actorBounds(panel);
        check(bounds.width<=stage.getWidth()*.8f && bounds.height<=stage.getHeight()*.7f,
            "Achievement panel leaves space around the chart");
        check(Math.abs(bounds.x+bounds.width/2-stage.getWidth()/2)<1
            && Math.abs(bounds.y+bounds.height/2-stage.getHeight()/2)<1,"Achievement panel stays centered");
        for (String name:List.of("achievement-back","achievement-count","achievement-zoom-out","achievement-zoom-reset","achievement-zoom-in"))
            check(panel.findActor(name)==null,"Achievement panel has no navigation controls or counter: "+name);
        for (Actor child:panel.getChildren())
            if (child instanceof Label label && label.isVisible())
                check(label.getText().toString().equals("Thành tựu"),"The heading is the only standalone panel label");
        var graph=(Group)panel.findActor("achievement-graph");
        var graphBounds=actorBounds(graph);
        check(bounds.contains(graphBounds),"The graph fits inside the panel");
        // The pannable tree is clipped to the graph, including its branches outside the starting view.
        var tree=(Group)graph.findActor("achievement-tree");
        check(tree!=null&&tree.getParent()==graph,"The graph owns the pannable achievement tree");
        check(tree.getWidth()==graph.getWidth()&&tree.getHeight()==graph.getHeight(),"The tree uses the graph's viewport");
    }

    private static String achievementLabel(com.badlogic.gdx.scenes.scene2d.Stage stage,String name) {
        var actor=stage.getRoot().findActor(name);
        check(actor instanceof com.badlogic.gdx.scenes.scene2d.ui.Label,"Missing achievement label "+name);
        return ((com.badlogic.gdx.scenes.scene2d.ui.Label)actor).getText().toString();
    }

    private static void achievementEscape(Stage stage) {
        keys=Set.of(Input.Keys.ESCAPE);
        check(stage.keyDown(Input.Keys.ESCAPE),"Achievements handle Escape");
    }

    private static void checkFixedAchievementGraph(Stage stage) {
        pointerOverride=new Vector2();
        frame();
        var initial=achievementNode(stage,"initial");
        var initialBounds=actorBounds(initial);
        var begin=(Group)achievementNode(stage,"begin");
        var beginBounds=actorBounds(begin);
        var beginBorder=(Image)begin.getChildren().first();
        var beginNeutral=beginBorder.getDrawable();
        checkAchievementNote(stage,"begin",null,null,StoryDesktopChecks::frame);
        check(beginBorder.getDrawable()!=beginNeutral,"Begin is highlighted only when hovered");
        var border=(Image)((Group)initial).getChildren().first();
        var neutral=border.getDrawable();
        checkAchievementNote(stage,"initial","","Có lẽ hôm nay là một ngày bình thường thôi",StoryDesktopChecks::frame);
        check(border.getDrawable()!=neutral && beginBorder.getDrawable()==beginNeutral,"Only the hovered tile is highlighted");
        int x=Math.round(pointerOverride.x),y=Math.round(pointerOverride.y);
        var tree=stage.getRoot().findActor("achievement-tree");
        float startY=tree.getY();
        var detail=stage.getRoot().findActor("achievement-detail");
        stage.touchDown(x,y,0,Input.Buttons.LEFT);
        stage.touchDragged(x+1,y+1,0);
        frame();
        stage.touchUp(x+1,y+1,0,Input.Buttons.LEFT);
        check(tree.getX()==0&&tree.getY()==startY&&detail.isVisible()&&border.getDrawable()!=neutral,
            "A click with a small jitter neither pans the graph nor drops the hover");
        check(!stage.touchDown(x,y,0,Input.Buttons.RIGHT),"Right click does not grab the graph");
        stage.touchUp(x,y,0,Input.Buttons.RIGHT);
        // Dragging back by the same screen delta must land exactly on the start, so later layout checks see an unpanned tree.
        var center=actorScreenCenter(stage,"achievement-graph");
        int gx=Math.round(center.x),gy=Math.round(center.y);
        for (int button:new int[]{Input.Buttons.LEFT,Input.Buttons.MIDDLE}) {
            stage.touchDown(gx,gy,0,button);
            pointerOverride.set(gx+40,gy+30);
            stage.touchDragged(gx+40,gy+30,0);
            frame();
            check(tree.getX()>0&&tree.getY()<startY,"Dragging pans the achievement tree with the pointer");
            check(!detail.isVisible()&&border.getDrawable()==neutral,"Dragging hides the tooltip and clears the highlight");
            stage.touchUp(gx+40,gy+30,0,button);
            stage.touchDown(gx+40,gy+30,0,button);
            stage.touchDragged(gx,gy,0);
            stage.touchUp(gx,gy,0,button);
            check(tree.getX()==0&&tree.getY()==startY,"Dragging back returns the tree to its start");
        }
        pointerOverride.set(0,0);
        frame();
        check(!detail.isVisible()&&border.getDrawable()==neutral,"Leaving the tile hides the tooltip and clears its highlight");
        check(!stage.scrolled(0,-1) && !stage.scrolled(0,1),"Mouse wheel has no zoom action");
        for (int key:new int[]{Input.Keys.W,Input.Keys.A,Input.Keys.S,Input.Keys.D,
            Input.Keys.UP,Input.Keys.LEFT,Input.Keys.DOWN,Input.Keys.RIGHT,Input.Keys.TAB,
            Input.Keys.ENTER,Input.Keys.SPACE,Input.Keys.HOME,Input.Keys.EQUALS,Input.Keys.MINUS,
            Input.Keys.NUMPAD_ADD,Input.Keys.NUMPAD_SUBTRACT}) {
            check(!stage.keyDown(key),"Achievements ignore "+Input.Keys.toString(key));
            frame(key);
            stage.keyUp(key);
        }
        keys=Set.of(Input.Keys.SHIFT_LEFT,Input.Keys.TAB);
        stage.keyDown(Input.Keys.SHIFT_LEFT);
        check(!stage.keyDown(Input.Keys.TAB),"Achievements ignore Shift+Tab");
        frame(Input.Keys.SHIFT_LEFT,Input.Keys.TAB);
        stage.keyUp(Input.Keys.TAB);
        stage.keyUp(Input.Keys.SHIFT_LEFT);
        frame();
        check(appStage()==stage && !stage.getRoot().findActor("achievement-detail").isVisible(),
            "The graph stays open without a selected tile");
        check(initialBounds.equals(actorBounds(initial)) && beginBounds.equals(actorBounds(begin)),
            "Keys, wheel and a returned drag leave the tiles in place");
    }

    private static Actor achievementNode(Stage stage,String id) {
        return stage.getRoot().findActor("achievement-node-"+id);
    }

    private static boolean achievementNodeVisible(Stage stage,String id) {
        var node=achievementNode(stage,id);
        return node!=null && node.isVisible();
    }

    private static void checkAchievementLayout(Stage stage,Set<Ending> completed) {
        boolean hasA=completed.contains(Ending.A),hasB=completed.contains(Ending.B);
        boolean branched=hasA||hasB;
        check(achievementNodeVisible(stage,"begin"),"Begin always appears");
        check(achievementNodeVisible(stage,"initial")==!branched,"Only a single initial question appears before either ending");
        check(achievementNodeVisible(stage,"b")==branched && achievementNodeVisible(stage,"a")==branched,
            "Either first ending reveals both branch positions");
        check(achievementNodeVisible(stage,"c")== (hasA&&hasB),"C appears only after completing both A and B");
        var begin=achievementNode(stage,"begin");
        var first=achievementNode(stage,branched?"b":"initial");
        var tree=(Group)stage.getRoot().findActor("achievement-tree");
        var graph=actorBounds(tree.getParent());
        check(tree.getX()==0 && tree.getY()==-86,"Opening achievements resets the drag position");
        for (Actor tile:tree.getChildren()) {
            if (tile.isVisible() && tile!=achievementNode(stage,"c"))
                check(graph.contains(actorBounds(tile)),tile.getName()+" fits inside the starting view");
        }
        var suffocation=achievementNode(stage,"suffocation");
        check(suffocation.isVisible() && suffocation.getY()>begin.getY()
            && suffocation.getX()>begin.getX() && suffocation.getX()<first.getX(),"Suffocation branches above Begin and the first ending");
        check(first.getX()>begin.getX() && Math.abs(first.getY()-begin.getY())<.01f,
            "The first question or B sits to the right of Begin on its row");
        if (branched) {
            var a=achievementNode(stage,"a");
            check(a.getX()>first.getX() && a.getY()<first.getY(),"A sits one column to the right and below B");
            if (hasA&&hasB) {
                var c=achievementNode(stage,"c");
                check(Math.abs(c.getX()-a.getX())<.01f && c.getY()<a.getY(),"C appears below A in the same column");
            }
        }
        if (!branched) checkAchievementQuestion(stage,"initial");
        if (branched&&!hasA) checkAchievementQuestion(stage,"a");
        if (branched&&!hasB) checkAchievementQuestion(stage,"b");
        for (Ending ending:completed) {
            var art=stage.getRoot().findActor("achievement-node-"+ending.name().toLowerCase(Locale.ROOT)+"-art");
            check(art!=null && art.isVisible(),"Completed tile shows its illustration: "+ending);
        }
    }

    private static void checkAchievementQuestion(Stage stage,String id) {
        String name="achievement-node-"+id;
        var glyph=stage.getRoot().findActor(name+"-glyph");
        var art=stage.getRoot().findActor(name+"-art");
        check(glyph!=null && glyph.isVisible() && achievementLabel(stage,name+"-glyph").equals("?"),
            "Unfinished tile shows a single question mark: "+id);
        check(art!=null && !art.isVisible(),"Unfinished tile conceals its illustration: "+id);
        var tile=achievementNode(stage,id);
        var point=stage.getViewport().project(tile.localToStageCoordinates(new com.badlogic.gdx.math.Vector2(10,10)));
        int x=Math.round(point.x * Gdx.graphics.getBackBufferWidth()/Gdx.graphics.getWidth());
        int y=Math.round(point.y * Gdx.graphics.getBackBufferHeight()/Gdx.graphics.getHeight());
        byte[] fill=com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixels(x,y,1,1,false);
        int red=Byte.toUnsignedInt(fill[0]),green=Byte.toUnsignedInt(fill[1]),blue=Byte.toUnsignedInt(fill[2]);
        check(Math.abs(red-green)<=4 && Math.abs(green-blue)<=4,"Unfinished tile has a gray fill: "+id);
    }

    private static void hoverAchievementNode(Stage stage,String id) {
        pointerOverride=actorScreenCenter(stage,"achievement-node-"+id);
    }

    /** Ending tooltips show the authored title and annotation from content.json. */
    private static String achievementTitle(String ending){return content.text("UI-ACHIEVEMENT-TITLE-"+ending);}
    private static String achievementNoteText(String ending){return content.text("UI-ACHIEVEMENT-ANNOTATION-"+ending);}
    private static void checkAchievementNote(Stage stage,String id,String title,String body,Runnable render) {
        hoverAchievementNode(stage,id);
        render.run();
        var detail=stage.getRoot().findActor("achievement-detail");
        check(detail!=null && detail.isVisible()==(body!=null),"Hover detail visibility matches the marked reference tile: "+id);
        if (body!=null) {
            check(achievementLabel(stage,"achievement-detail-title").equals(title),"Wrong achievement title: "+id);
            check(achievementLabel(stage,"achievement-detail-body").equals(body),"Wrong achievement annotation: "+id);
            var card=actorBounds(detail);
            for (String node:List.of("begin","initial","suffocation","a","b","c")) {
                if (achievementNodeVisible(stage,node))
                    check(!card.overlaps(actorBounds(achievementNode(stage,node))),"Hover card covers achievement tile: "+node);
            }
        }
    }

    private static void checkAchievementInPause() {
        float x=screen.player().getX(),y=screen.player().getY();
        String progress=ProgressSnapshot.encode(screen.session().state());
        press(Input.Keys.ESCAPE);
        var pause=appStage();
        click(pause,"menu-option-4");frame();frame(Input.Keys.D);
        var stage=achievementStage();
        check(stage!=pause && screen.isPaused(),"Opening achievements keeps the session paused");
        checkAchievementLayout(stage,Set.of());
        checkFixedAchievementGraph(stage);
        checkAchievementQuestion(stage,"suffocation");
        checkAchievementNote(stage,"suffocation","","???",StoryDesktopChecks::frame);
        checkAchievementNote(stage,"initial","","Có lẽ hôm nay là một ngày bình thường thôi",StoryDesktopChecks::frame);
        snapshot("achievements-pause-960x540");
        Gdx.graphics.setWindowedMode(800,600);Gdx.input=scripted;screen.resize(800,600);frame();
        check(achievementStage()==stage,"Resizing keeps the achievement screen focused");
        checkAchievementNote(stage,"initial","","Có lẽ hôm nay là một ngày bình thường thôi",StoryDesktopChecks::frame);
        snapshot("achievements-pause-800x600");
        achievementEscape(stage);
        frame(Input.Keys.ESCAPE);
        frame(Input.Keys.ESCAPE);
        check(appStage()==pause && screen.isPaused(),"Holding the Escape that closes achievements keeps the pause menu open");
        pause.keyUp(Input.Keys.ESCAPE);
        frame();
        check(screen.player().getX()==x && screen.player().getY()==y
            && progress.equals(ProgressSnapshot.encode(screen.session().state())),"Inspecting achievements preserves position and story progress");
        Gdx.graphics.setWindowedMode(960,540);Gdx.input=scripted;screen.resize(960,540);frame();
        press(Input.Keys.ESCAPE);
        check(!screen.isPaused(),"Resume still works after closing achievements");
        pointerOverride=null;
    }

    private static void checkAchievementHistory(MenuScreen main,SaveStore profile,Set<Ending> completed,String snapshotName) {
        Runnable render=()->main.render(0);
        var lobby=appStage();
        var achievementButton=(com.badlogic.gdx.scenes.scene2d.ui.TextButton)lobby.getRoot()
            .findActor("menu-option-"+(profile.exists()||profile.hasBackup()?4:3));
        check(achievementButton.getText().toString().equals("Thành tựu"),"Lobby exposes achievements as a normal menu action");
        for (int i=0;i<6 && !achievementButton.isChecked();i++) menuPress(main,Input.Keys.DOWN);
        check(achievementButton.isChecked(),"Keyboard can focus the lobby achievement action");
        menuPress(main,Input.Keys.ENTER);
        var stage=achievementStage();
        check(stage!=lobby,"Keyboard opens the achievement view from the lobby");
        checkAchievementLayout(stage,completed);
        if (profile.hasSuffocationAchievement()) {
            checkAchievementNote(stage,"suffocation","Ngạt khí","Khói tràn kín hành lang. Linh không thở nổi nữa.",render);
            check(achievementLabel(stage,"achievement-detail-summary").equals(content.text("UI-ACHIEVEMENT-SUMMARY-SUFFOCATION")),
                "The suffocation tooltip shows the approved story summary");
            check(stage.getRoot().findActor("achievement-node-suffocation-art").isVisible(),"Earned suffocation shows its icon");
            if (completed.isEmpty()) snapshot("achievements-lobby-suffocation");
        } else {
            checkAchievementQuestion(stage,"suffocation");
        }
        checkAchievementNote(stage,"begin",null,null,render);
        if (completed.isEmpty()) {
            checkAchievementNote(stage,"initial","","Có lẽ hôm nay là một ngày bình thường thôi",render);
        } else {
            boolean hasA=completed.contains(Ending.A),hasB=completed.contains(Ending.B);
            checkAchievementNote(stage,"b",hasB?achievementTitle("B"):null,
                hasB?achievementNoteText("B"):null,render);
            checkAchievementNote(stage,"a",hasA?achievementTitle("A"):null,hasA?achievementNoteText("A"):null,render);
            if (hasA&&hasB) {
                boolean hasC=completed.contains(Ending.C);
                if (!hasC) snapshot("achievements-lobby-ab-a-note");
                var center=actorScreenCenter(stage,"achievement-graph");
                int gx=Math.round(center.x), gy=Math.round(center.y);
                stage.touchDown(gx,gy,0,Input.Buttons.LEFT);
                stage.touchDragged(gx,gy-90,0);
                stage.touchUp(gx,gy-90,0,Input.Buttons.LEFT);
                Actor graph=stage.getRoot().findActor("achievement-graph");
                check(actorBounds(graph).contains(actorBounds(achievementNode(stage,"c"))),"Dragging reaches the full bottom branch");
                if (!hasC) {
                    render.run();
                    checkAchievementQuestion(stage,"c");
                }
                checkAchievementNote(stage,"c",hasC?achievementTitle("C"):"",
                    hasC?achievementNoteText("C"):"???",render);
            } else if (hasB) {
                checkAchievementNote(stage,"b",achievementTitle("B"),achievementNoteText("B"),render);
            }
        }
        snapshot(snapshotName);
        if (completed.isEmpty()) {
            // Leave the tree panned to its limit; the next opening must reset it.
            var center=actorScreenCenter(stage,"achievement-graph");
            int gx=Math.round(center.x),gy=Math.round(center.y);
            stage.touchDown(gx,gy,0,Input.Buttons.LEFT);
            stage.touchDragged(gx+2000,gy-2000,0);
            stage.touchUp(gx+2000,gy-2000,0,Input.Buttons.LEFT);
            var tree=stage.getRoot().findActor("achievement-tree");
            check(tree.getX()==94&&tree.getY()==72,"Panning stops at the tree's limits");
            stage.touchDown(gx,gy,0,Input.Buttons.LEFT);
            stage.touchDragged(gx,gy+2000,0);
            stage.touchUp(gx,gy+2000,0,Input.Buttons.LEFT);
            check(tree.getY()==-128,"The upper branch has expanded drag space");
        }
        if (completed.size()==3) {
            for (int[] size:new int[][]{{1280,720},{800,600},{640,480},{1280,960},{1200,500},{960,540}}) {
                Gdx.graphics.setWindowedMode(size[0],size[1]);
                Gdx.input=scripted;
                main.resize(size[0],size[1]);
                check(achievementStage()==stage,"Resizing keeps the achievement graph open and fitted");
                checkAchievementNote(stage,"c",achievementTitle("C"),achievementNoteText("C"),render);
            }
            pointerOverride.set(0,0);
            render.run();
            check(!stage.getRoot().findActor("achievement-detail").isVisible(),"Moving away from a tile hides its tooltip");
        }
        achievementEscape(stage);
        render.run();
        render.run();
        check(appStage()==lobby && lobby.getRoot().findActor("lobby-actions")!=null,"Escape returns to the main menu");
        lobby.keyUp(Input.Keys.ESCAPE);
        keys=Set.of();
        pointerOverride=null;
        render.run();
    }

    private static void checkAchievementMilestones() {
        MenuScreen main=new MenuScreen(assets,content,new AudioSettings(),save,skip->{},()->{},()->{},Ending.NONE);
        try {
            main.show();main.resize(960,540);main.render(0);
            checkAchievementHistory(main,save,Set.of(),"achievements-lobby-start");
            save.recordCompletedEnding(Ending.B);
            checkAchievementHistory(main,save,Set.of(Ending.B),"achievements-lobby-b");
            save.recordCompletedEnding(Ending.A);
            checkAchievementHistory(main,save,Set.of(Ending.A,Ending.B),"achievements-lobby-ab");
            save.recordCompletedEnding(Ending.C);
            checkAchievementHistory(main,save,Set.of(Ending.A,Ending.B,Ending.C),"achievements-lobby-abc");
        } finally {main.dispose();}

        SaveStore aFirst=new SaveStore(save.path().resolveSibling("a-first.json"));
        aFirst.recordCompletedEnding(Ending.A);
        MenuScreen aFirstMenu=new MenuScreen(assets,content,new AudioSettings(),aFirst,skip->{},()->{},()->{},Ending.NONE);
        try {
            aFirstMenu.show();aFirstMenu.resize(960,540);aFirstMenu.render(0);
            checkAchievementHistory(aFirstMenu,aFirst,Set.of(Ending.A),"achievements-lobby-a");
        } finally {aFirstMenu.dispose();}
    }

    private static int[] roomPixel(float worldX,float worldY) {
        int width=Gdx.graphics.getBackBufferWidth(),height=Gdx.graphics.getBackBufferHeight();
        float scale=Math.min(width/640f,height/480f);
        int viewportWidth=Math.round(640*scale),viewportHeight=Math.round(480*scale);
        int x=(width-viewportWidth)/2+(int)(worldX*viewportWidth/640),y=(height-viewportHeight)/2+(int)(worldY*viewportHeight/480);
        byte[] pixel=com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixels(x,y,1,1,false);
        return new int[]{Byte.toUnsignedInt(pixel[0]),Byte.toUnsignedInt(pixel[1]),Byte.toUnsignedInt(pixel[2])};
    }
    private static void checkLobbyUi() throws Exception {
        byte[] saved=Files.readAllBytes(save.path());
        var starts=new java.util.concurrent.atomic.AtomicInteger();var loaded=new java.util.concurrent.atomic.AtomicBoolean();
        AudioSettings audio=new AudioSettings();
        MenuScreen main=new MenuScreen(assets,content,audio,save,skip->{check(!skip,"Play starts with opening");starts.incrementAndGet();},()->loaded.set(true),()->{},Ending.NONE);
        try {
            main.show();keys=Set.of();var stage=(com.badlogic.gdx.scenes.scene2d.Stage)Gdx.input.getInputProcessor();
            var lobbyMusic=assets.music("audio.menu");
            check(lobbyMusic!=null&&lobbyMusic.isLooping()&&lobbyMusic.isPlaying(),"Lobby loads and loops packaged music");
            main.render(1.5f);
            check(Math.abs(lobbyMusic.getVolume()-audio.level("music"))<.001f,"Lobby music follows music and master volume");
            audio.muted=true;main.render(0);
            check(lobbyMusic.getVolume()==0,"Lobby mute updates immediately");
            audio.muted=false;main.render(0);
            main.pause();check(!lobbyMusic.isPlaying(),"Lobby music pauses");
            main.resume();check(lobbyMusic.isPlaying(),"Lobby music resumes");
            main.hide();check(!lobbyMusic.isPlaying(),"Lobby music stops when leaving");
            main.show();
            String[] labels={"Chơi tiếp","Chơi mới","Cài đặt","Hướng dẫn","Thành tựu","Thoát"};
            for(int[] size:new int[][]{{960,540},{1280,720},{800,600},{640,480},{1280,960}}) {
                Gdx.graphics.setWindowedMode(size[0],size[1]);Gdx.input=scripted;main.resize(size[0],size[1]);main.render(0);
                var viewport=stage.getViewport();
                check(viewport.getWorldWidth()>=960 && viewport.getWorldHeight()>=540
                    && viewport.getScreenWidth()==size[0] && viewport.getScreenHeight()==size[1],
                    "Lobby extends its 960x540 canvas to cover the window");
                check(stage.getRoot().findActor("menu-panel")==null,"Lobby must use side navigation instead of a centered modal");
                for(int i=0;i<labels.length;i++) {
                    var button=(com.badlogic.gdx.scenes.scene2d.ui.TextButton)stage.getRoot().findActor("menu-option-"+i);Rectangle b=actorBounds(button);
                    check(button.getText().toString().equals(labels[i]),"Lobby option order: "+labels[i]);
                    check(b.x>=0&&b.x+b.width<320&&b.y>=0&&b.y+b.height<325,"Lobby buttons fit below title in left third");
                }
                check(stage.getRoot().findActor("save-summary")!=null,"Existing save summary appears in lobby");
                if(size[0]==960||size[0]==1280&&size[1]==720||size[0]==800)snapshot("lobby-"+size[0]+"x"+size[1]);
            }
            Gdx.graphics.setWindowedMode(960,540);Gdx.input=scripted;main.resize(960,540);main.render(0);
            menuPress(main,Input.Keys.UP);check(((com.badlogic.gdx.scenes.scene2d.ui.TextButton)stage.getRoot().findActor("menu-option-5")).isChecked(),"Lobby keyboard wraps to Exit");menuPress(main,Input.Keys.DOWN);
            checkAchievementHistory(main,save,Set.of(Ending.A,Ending.B,Ending.C),"achievements-lobby-abc");
            click(stage,"menu-option-2");main.render(0);main.render(0);
            check(((com.badlogic.gdx.scenes.scene2d.ui.Label)stage.getRoot().findActor("menu-title")).getText().toString().equals("Cài đặt"),"Settings appears above Help and opens by mouse");
            click(stage,"menu-option-0");main.render(0);main.render(0);menuPress(main,Input.Keys.RIGHT);
            check(Math.abs(audio.master-.8f)<.001f,"Lobby Settings contains working Audio controls");snapshot("lobby-settings-audio");
            menuPress(main,Input.Keys.ESCAPE);menuPress(main,Input.Keys.ESCAPE);
            check(stage.getRoot().findActor("lobby-actions")!=null,"Esc returns from Audio through Settings to lobby");
            click(stage,"menu-option-3");main.render(0);main.render(0);
            check(((com.badlogic.gdx.scenes.scene2d.ui.Label)stage.getRoot().findActor("menu-title")).getText().toString().equals("Hướng dẫn"),"Lobby Help opens by mouse");menuPress(main,Input.Keys.ESCAPE);
            click(stage,"menu-option-0");main.render(0);main.render(0);check(!loaded.get()&&starts.get()==0,"Continue asks before loading");
            check(stage.getRoot().findActor("menu-option-2")==null,"Continue has only Cancel and Confirm, no backup selection");
            click(stage,"menu-option-1");main.render(0);main.render(0);check(loaded.get()&&starts.get()==0,"Confirmed Continue loads instead of starting new");
            check(Arrays.equals(saved,Files.readAllBytes(save.path())),"Continue must preserve the save file");
        } finally {main.dispose();}
        System.out.println("Lobby passed: Play/Continue, Settings/Help/Exit, metadata, five sizes, direct confirmation and save preservation.");
    }
    private static void checkShiftSprint() {
        screen.world().enter(RoomId.HALLWAY);screen.session().state().enteredRoom(RoomId.HALLWAY);
        check(screen.session().exploring(),"Sprint check needs free movement");
        screen.player().setPosition(700,215);frame(Input.Keys.SHIFT_LEFT);
        check(screen.player().getX()==700&&screen.player().getY()==215,"Shift alone does not move Linh");
        float walk=distanceOver(20,Input.Keys.D),sprint=distanceOver(20,Input.Keys.D,Input.Keys.SHIFT_LEFT),right=distanceOver(20,Input.Keys.D,Input.Keys.SHIFT_RIGHT);
        check(walk>0&&Math.abs(sprint/walk-1.8f)<.05f&&Math.abs(right/walk-1.8f)<.05f,"Holding Shift sprints in the story screen: "+walk+" / "+sprint+" / "+right);
        frame();
        System.out.println("Sprint passed: Shift (left/right) moves 1.8x, Shift alone stays still.");
    }
    private static float distanceOver(int frames,int...held) {
        screen.player().setPosition(700,215);frame();
        for(int i=0;i<frames;i++)frame(held);
        return screen.player().getX()-700;
    }
    private static void checkRoomFraming(FollowCamera camera,RoomId roomId) {
        var scene=world.scene(roomId);
        for (int[] size : new int[][]{{960,540},{800,600},{1200,500}}) {
            screen.resize(size[0],size[1]);
            screen.player().setPosition(16,16);
            frame();
            check(Math.abs(camera.viewportWidth / camera.viewportHeight - (float)size[0]/size[1]) < .001f,
                roomId+" fills the window at its native aspect ratio");
            check(camera.position.x == camera.viewportWidth/2 && camera.position.y == camera.viewportHeight/2,
                roomId+" camera stops at the lower left");
            screen.player().setPosition(scene.width-30,scene.height-30);
            frame();
            check(camera.position.x + camera.viewportWidth/2 == scene.width && camera.position.y + camera.viewportHeight/2 == scene.height,
                roomId+" camera stops at the upper right");
        }
        screen.resize(960,540);
    }

    private static void checkHallwayCamera(FollowCamera camera,RoomId roomId) {
        for (int width : new int[]{960, 720}) {
            screen.resize(width, 540);
            float half = 240f * width / 540;
            for (int x : new int[]{20, 1480}) {
                screen.player().setPosition(x, 150);
                frame();
                float expected = x == 20 ? half : screen.world().scene().width - half;
                check(Math.abs(camera.position.x - expected) < .01f, "Camera clamps at the edge of "+roomId);
            }
            screen.player().setPosition(camera.position.x, 150);
            float center = camera.position.x;
            frame(Input.Keys.A);
            check(camera.position.x == center, "Camera stays still inside the central band of "+roomId);
        }
        screen.resize(960, 540);
    }

    private static void checkAll() throws Exception {
        original=Gdx.input;
        scripted=(Input)Proxy.newProxyInstance(Input.class.getClassLoader(),new Class<?>[]{Input.class},(proxy,method,args)->{
            String name=method.getName();
            if(name.equals("isKeyPressed") || name.equals("isKeyJustPressed")) return keys.contains((Integer)args[0]);
            if(pointerOverride!=null && args==null) {
                if(name.equals("getX")) return Math.round(pointerOverride.x);
                if(name.equals("getY")) return Math.round(pointerOverride.y);
            }
            return method.invoke(original,args);
        });
        Gdx.input=scripted;
        assets=new GameAssets();assets.validateRequired();AssetCatalog manifest=assets.catalog();content=StoryContent.load(Gdx.files.internal(manifest.path("story.content")));world=SceneCatalog.load(Gdx.files.internal(manifest.path("story.world")),manifest);
        Path folder=Files.createTempDirectory("room304-story-save-");save=new SaveStore(folder.resolve("slot.json"));
        try {
            if ("achievements".equals(System.getenv("ROOM304_CHECK"))) {
                begin(false,null);
                checkAchievementInPause();
                interact("desk");
                check(!save.hasSuffocationAchievement(),"Entering the smoke does not grant Ngạt khí");
                suffocateAndRetry();
                check(new SaveStore(save.path()).hasSuffocationAchievement() && !save.exists(),
                    "Suffocation unlocks the achievement across sessions without a manual save");
                checkAchievementMilestones();
                return;
            }
            if ("overlay-width".equals(System.getenv("ROOM304_CHECK"))) {
                begin(false,null);
                var field=StoryWorldView.class.getDeclaredField("hudViewport");
                field.setAccessible(true);
                for(int[] size:new int[][]{{960,540},{800,600},{1200,500}}) {
                    Gdx.graphics.setWindowedMode(size[0],size[1]);
                    Gdx.input=scripted;screen.resize(size[0],size[1]);frame();
                    var hud=(com.badlogic.gdx.utils.viewport.Viewport)field.get(screen.world());
                    check(hud.getScreenX()==0 && hud.getScreenY()==0,"Objective viewport reaches window corner");
                    check(hud.getScreenWidth()==size[0] && hud.getScreenHeight()==size[1],"HUD spans window");
                    if(size[0]==960) snapshot("objective-full-width");
                    byte[] before=com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixels(0,0,size[0],size[1],false);
                    screen.session().toggleNotes();frame();
                    var dialogueStage=screen.dialogueUI().getStage();
                    check(Math.abs(dialogueStage.getWidth()/dialogueStage.getHeight()-640f/480f)<.001f,"Dialogue keeps original proportions");
                    check(Math.abs(dialogueStage.getViewport().getScreenX()*2+dialogueStage.getViewport().getScreenWidth()-size[0])<=1,"Dialogue stays horizontally centered");
                    byte[] after=com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixels(0,0,size[0],size[1],false);
                    for(int x:new int[]{8,size[0]-9}) {
                        int index=(size[1]/2*size[0]+x)*4;
                        int beforeLight=(before[index]&255)+(before[index+1]&255)+(before[index+2]&255);
                        int afterLight=(after[index]&255)+(after[index+1]&255)+(after[index+2]&255);
                        check(afterLight<beforeLight,"Dialogue dims the outer window edge");
                    }
                    screen.session().toggleNotes();frame();
                    var registerField=GameScreen.class.getDeclaredField("registerView");
                    registerField.setAccessible(true);
                    var register=(com.room304.screen.RegisterTiltView)registerField.get(screen);
                    register.draw(0,0,0,false);
                    check(register.stage().getViewport().getScreenWidth()==size[0],"Register spans window");
                    byte[] registerPixels=com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixels(0,0,size[0],size[1],false);
                    for(int x:new int[]{8,size[0]-9}) {
                        int index=(size[1]/2*size[0]+x)*4;
                        check(Math.abs((registerPixels[index]&255)-36)<=1,"Register desk covers outer edges");
                    }
                    if(size[0]==960) snapshot("register-responsive");
                    var fadeField=GameScreen.class.getDeclaredField("fadeRemaining");
                    fadeField.setAccessible(true);fadeField.setFloat(screen,.35f);frame();
                    byte[] fadePixels=com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixels(0,0,size[0],size[1],false);
                    for(int x:new int[]{8,size[0]-9}) {
                        int index=(size[1]/2*size[0]+x)*4;
                        check((fadePixels[index]&255)<3,"Transition covers outer edges");
                    }
                    fadeField.setFloat(screen,0);frame();
                }
                Gdx.graphics.setWindowedMode(960,540);
                Gdx.input=scripted;screen.resize(960,540);
                screen.session().toggleNotes();frame();
                check(screen.session().dialogue().isActive(),"Overlay screenshot shows active dialogue");
                snapshot("dialogue-full-width");
                return;
            }
            if ("new-game-menu".equals(System.getenv("ROOM304_CHECK"))) {
                begin(false,null);
                save.save(screen.session(),screen.player().getX(),screen.player().getY(),screen.player().facing(),world);
                byte[] savedBytes=Files.readAllBytes(save.path());
                java.util.concurrent.atomic.AtomicBoolean started=new java.util.concurrent.atomic.AtomicBoolean();
                MenuScreen main=new MenuScreen(assets,content,new AudioSettings(),save,skip->{
                    check(!skip,"New game starts with opening");started.set(true);
                },()->{},()->{},Ending.NONE);
                try {
                    main.show();main.resize(960,540);main.render(0);
                    check(optionText(0).equals("Chơi tiếp"),"Continue available with save");
                    check(optionText(1).equals("Chơi mới"),"New game available with save");
                    menuPress(main,Input.Keys.DOWN);menuPress(main,Input.Keys.ENTER);
                    check(started.get(),"New game action works");
                    check(Arrays.equals(savedBytes,Files.readAllBytes(save.path())),"Starting new game preserves saved progress until player saves");
                } finally {main.dispose();}
                Room304Game app=new Room304Game(save);
                try {
                    app.create();app.requestNewGame(false);app.render();
                    check(app.getScreen() instanceof GameScreen,"New game enters gameplay");
                    GameScreen fresh=(GameScreen)app.getScreen();
                    check(!fresh.session().state().reached(Event.INITIAL_SCENE_DONE),"New game resets story");
                } finally {app.dispose();}
                return;
            }
            if ("phone-ui".equals(System.getenv("ROOM304_CHECK"))) {
                screen=new GameScreen(assets,content,world,save,new AudioSettings(),false,null,()->{},e->{});
                screen.resize(960,540);screen.show();
                for(int i=0;i<600 && !"C0-02-MAIN-T02".equals(screen.session().dialogue().getLine().getId());i++) {
                    tick();press(Input.Keys.ENTER);
                }
                frame();
                check("C0-02-MAIN-T02".equals(screen.session().dialogue().getLine().getId()),"Opening reaches message");
                var stage=screen.dialogueUI().getStage();
                var phone=stage.getRoot().findActor("message-phone");
                var text=(com.badlogic.gdx.scenes.scene2d.ui.Label)stage.getRoot().findActor("dialogue-text");
                check(phone.isVisible(),"Phone is shown");
                check(!stage.getRoot().findActor("dialogue-frame").isVisible(),"Dialogue frame hidden for phone");
                check(text.getX()>phone.getX() && text.getRight()<phone.getRight() && text.getY()>phone.getY() && text.getTop()<phone.getTop(),"Message stays inside phone");
                check(text.getText().toString().contains("Thầy đang thu xếp"),"Full message is readable on one screen");
                var first=(com.badlogic.gdx.scenes.scene2d.ui.Label)stage.getRoot().findActor("phone-message-0");
                var second=(com.badlogic.gdx.scenes.scene2d.ui.Label)stage.getRoot().findActor("phone-message-1");
                check(first.isVisible() && second.isVisible(),"Both message bubbles visible");
                check(second.getTop()<first.getY() && second.getY()>80,"Messages clear each other and footer");
                check(second.getText().toString().contains("Thầy đang thu xếp"),"Second bubble contains final sentence");
                snapshot("phone-ui");
                for(int[] size:new int[][]{{800,600},{1280,720},{640,480}}){
                    screen.resize(size[0],size[1]);frame();
                    check(phone.isVisible() && text.getRight()<phone.getRight(),"Phone remains contained after resize");
                }
                press(Input.Keys.ESCAPE);check(screen.isPaused(),"Phone allows pause");
                press(Input.Keys.ESCAPE);frame();
                click(stage,"dialogue-next");frame();
                check("C0-02-MAIN-D03".equals(screen.session().dialogue().getLine().getId()),"Mouse continues to Trang");
                check(!phone.isVisible() && stage.getRoot().findActor("dialogue-frame").isVisible(),"Dialogue layout restored");
                drain();
                screen.session().toggleNotes();frame();
                screen.session().choose("NOTE-MESSAGE");frame();
                check(phone.isVisible(),"Notes reuse message phone");
                check(text.getText().toString().contains("Thầy đang thu xếp"),"Notes show complete message");
                press(Input.Keys.ENTER);
                check("NOTES".equals(screen.session().block()),"Enter returns to notebook");
                return;
            }
            if ("room304-frame".equals(System.getenv("ROOM304_CHECK"))) {
                begin(false,null);
                var field=StoryWorldView.class.getDeclaredField("camera");
                field.setAccessible(true);
                checkRoomFraming((FollowCamera)field.get(screen.world()),RoomId.ROOM_304);
                return;
            }
            if ("stairs-fire".equals(System.getenv("ROOM304_CHECK"))) {
                begin(false, null);
                interact("desk");
                checkFireDoor("C2-01-DOOR");
                checkFireDoor("RE-FIRE-304-REPEAT");
                escapeFire();
                checkFireDoor("RE-FIRE-304-AFTER");
                downstairs();
                return;
            }
            if ("hallway".equals(System.getenv("ROOM304_CHECK"))) {
                begin(false,null);
                interact("desk");
                escapeFire();
                var field=StoryWorldView.class.getDeclaredField("camera");
                field.setAccessible(true);
                checkHallwayCamera((FollowCamera)field.get(screen.world()),RoomId.HALLWAY);
                check(screen.session().state().room()==RoomId.HALLWAY, "Drill ends at stairs");
                interact("stairs");
                check(screen.session().state().room()==RoomId.GROUND_FLOOR, "Descend into lobby");
                check(!screen.session().state().reached(Event.NAM_MET), "Meeting requires entering office");
                snapshot("ground-floor");
                save.save(screen.session(),screen.player().getX(),screen.player().getY(),screen.player().facing(),world);
                var savedLobby=save.load(world);
                check(savedLobby.state().room()==RoomId.GROUND_FLOOR,"Lobby save round trip");
                interact("gate");
                check(screen.session().state().room()==RoomId.GROUND_FLOOR,"School exit remains trapped");
                interact("stairs.up");
                interact("stairs");
                walk("guard.door");
                press(Input.Keys.E);
                check(screen.session().state().room()==RoomId.GUARD_ROOM, "Office entered from lobby");
                drain();
                check(screen.session().state().reached(Event.NAM_MET), "Meeting Nam grants key");
                check(screen.session().state().room()==RoomId.ROOM_304,"Group returns to register");
                interact("cabinet");
                check(screen.session().state().reached(Event.RETREAT_TRIAL_DONE),"Key leads into existing exit trial");
                return;
            }
            Room304Game app = new Room304Game(save);
            try {
                app.create();
                check(app.getScreen() instanceof MenuScreen, "Menu startup");
                keys = Set.of(Input.Keys.ENTER);
                app.render();
                check(app.getScreen() instanceof GameScreen, "New game routing");
                GameScreen current = (GameScreen) app.getScreen();
                String first = current.session().dialogue().getLine().getId();
                app.render();
                app.render();
                check(first.equals(current.session().dialogue().getLine().getId()), "Held menu Enter must not advance opening");
                current.dialogueUI().continueText();
                app.render();
                snapshot("opening-without-location");
                keys = Set.of();
                app.requestMenu();
                app.render();
                check(app.getScreen() instanceof MenuScreen, "Return menu routing");
            } finally {
                app.dispose();
            }
            var side=assets.animation("char.linh.walk.side");
            var mirrored=assets.animation("char.linh.walk.side",true);
            check(!side.getKeyFrame(0).isFlipX() && mirrored.getKeyFrame(0).isFlipX(),"Opposite walking directions must mirror independently");
            check(!assets.animation("char.linh.walk.side").getKeyFrame(0).isFlipX(),"Mirroring must not mutate shared sprite frames");
            begin(false,null);snapshot("explore-16x9");
            checkAchievementInPause();checkPauseMenuUi();checkInteractionMarks();begin(false,null);checkInspectionUi();begin(false,null);
            var cameraField=StoryWorldView.class.getDeclaredField("camera");cameraField.setAccessible(true);
            var follow=(FollowCamera)cameraField.get(screen.world());
            for(RoomId roomId:world.rooms()) {
                screen.world().enter(roomId);screen.session().state().enteredRoom(roomId);
                screen.player().setPosition(300,200);frame();snapshot("room-"+roomId.name().toLowerCase());float cameraStart=follow.position.x;
                // StoryWorldView frames the guard and teacher rooms like room 304 and pans the lobby like the hallway.
                if (roomId == RoomId.ROOM_304 || roomId == RoomId.GUARD_ROOM || roomId == RoomId.CLASSROOM) {checkRoomFraming(follow,roomId);continue;}
                if (roomId == RoomId.HALLWAY) {
                    checkHallwayCamera(follow,roomId);
                    continue;
                }
                if(roomId==RoomId.GROUND_FLOOR){check(follow.viewportHeight==480,"Lobby fills height");continue;}
                check(follow.viewportWidth==480&&follow.viewportHeight==360,"Follow camera uses 480x360 in "+roomId);
                screen.player().setPosition(400,200);frame();check(follow.position.x>cameraStart,"Camera follows player in "+roomId);
                screen.player().setPosition(16,16);frame();check(follow.position.x==240&&follow.position.y==180,"Camera stops at lower-left map edge in "+roomId);
                var scene=screen.world().scene();screen.player().setPosition(scene.width-32,scene.height-58);frame();
                check(follow.position.x==scene.width-240&&follow.position.y==scene.height-180,"Camera stops at upper-right map edge in "+roomId);
            }
            checkShiftSprint();
            begin(false,null);frame();
            screen.player().setPosition(112,368);frame();snapshot("desk-behind");
            screen.player().setPosition(112,318);frame();snapshot("desk-front");
            begin(false,null);
            walk("window");press(Input.Keys.E);frame();
            check("document.window".equals(screen.world().visuals().document(screen.session().dialogue().getLine().getId(),screen.session().block())),"Window interaction detail image");
            snapshot("window-detail");drain();
            walk("photo");press(Input.Keys.E);frame();
            check("document.photo".equals(screen.world().visuals().document(screen.session().dialogue().getLine().getId(),screen.session().block())),"Photo interaction detail image");
            snapshot("photo-detail");
            begin(false,null);
            screen.player().setPosition(115,310);screen.player().restoreFacing("up");frame();
            check(!"desk".equals(screen.world().target()),"Teacher desk must not be usable from below the podium");
            for(var object:screen.world().scene().objects)walk(object.id);
            walk("window");snapshot("room304-window");walk("cabinet.upper");snapshot("room304-cabinet");
            Gdx.graphics.setWindowedMode(800,600);Gdx.input=scripted;screen.resize(800,600);frame();snapshot("room304-4x3");
            Gdx.graphics.setWindowedMode(960,540);Gdx.input=scripted;begin(false,null);
            var room=screen.world().scene();var tables=room.collisions.subList(room.collisions.size()-20,room.collisions.size());
            for(var table:tables){Player probe=new Player(assets,table.x+(table.width-world.player().footWidth)/2,table.y-world.player().footHeight-2,world.player());try{for(int i=0;i<8;i++)probe.update(.25f,0,1,false,screen.world().walls(screen.session()),null,List.of(),room.width,room.height);check(probe.getBounds().y+probe.getBounds().height<=table.y,"Player crossed classroom table "+table.x+"/"+table.y);}finally{probe.dispose();}}
            // North boundaries align the bottom of the feet with the painted trim.
            Player wallProbe=new Player(assets,280,320,world.player());
            try {
                for(int i=0;i<8;i++)wallProbe.update(.25f,0,1,true,screen.world().walls(screen.session()),null,List.of(),room.width,room.height);
                check(wallProbe.getY()<=384 && wallProbe.getY()>=379,"Linh must stop at the red boundary below the board");
                wallProbe.setPosition(538,320);
                for(int i=0;i<8;i++)wallProbe.update(.25f,0,1,true,screen.world().walls(screen.session()),null,List.of(),room.width,room.height);
                check(wallProbe.getY()<=377 && wallProbe.getY()>=372,"Linh must stop at the lower red boundary beside the podium");
                wallProbe.setPosition(40,310);
                for(int i=0;i<8;i++)wallProbe.update(.25f,0,1,true,screen.world().walls(screen.session()),null,List.of(),room.width,room.height);
                check(wallProbe.getY()<=340 && wallProbe.getY()>=335,"Linh crossed the added west boundary");
                wallProbe.setPosition(580,330);
                for(int i=0;i<8;i++)wallProbe.update(.25f,0,1,true,screen.world().walls(screen.session()),null,List.of(),room.width,room.height);
                check(wallProbe.getY()<=364 && wallProbe.getY()>=359,"Linh crossed the cupboard boundary");
                wallProbe.setPosition(40,180);
                for(int i=0;i<8;i++)wallProbe.update(.25f,-1,0,true,screen.world().walls(screen.session()),null,List.of(),room.width,room.height);
                check(wallProbe.getX()>=24,"Linh crosses west wall");
                wallProbe.setPosition(590,180);
                for(int i=0;i<8;i++)wallProbe.update(.25f,1,0,true,screen.world().walls(screen.session()),null,List.of(),room.width,room.height);
                check(wallProbe.getX()+world.player().footWidth<=628,"Linh crosses east wall");
            } finally {wallProbe.dispose();}
            var crate=room.object("crate");
            Player crateProbe=new Player(assets,crate.x+18,crate.y-world.player().footHeight-2,world.player());
            try {
                for(int i=0;i<8;i++)crateProbe.update(.25f,0,1,false,screen.world().walls(screen.session()),null,List.of(),room.width,room.height);
                check(crateProbe.getY()+crateProbe.getBounds().height<=crate.y,"Moved crate blocks walking through its base");
            } finally {crateProbe.dispose();}
            System.out.println("Room304 layout checks passed: all nine props/door reached by walking, all 20 student tables and room walls block movement, 16:9 and 4:3.");
            float x=screen.player().getX();press(Input.Keys.ESCAPE);frame(Input.Keys.D);check(screen.isPaused()&&screen.player().getX()==x,"Pause movement lock");press(Input.Keys.ESCAPE);for(int i=0;i<3;i++)frame();
            walk("trang");frame(Input.Keys.ENTER);check(screen.session().dialogue().isActive(),"Enter opens NPC dialogue");var firstNpcLine=screen.session().dialogue().getLine();for(int i=0;i<3;i++)frame(Input.Keys.ENTER);check(firstNpcLine==screen.session().dialogue().getLine(),"Held interaction Enter must not skip first NPC line");frame();drain();
            press(Input.Keys.N);check(screen.session().isNotes(),"N opens notes");press(Input.Keys.N);check(screen.session().exploring(),"N closes notes");
            press(Input.Keys.ESCAPE);press(Input.Keys.DOWN);press(Input.Keys.ENTER);check(save.exists(),"Pause Save command writes file");press(Input.Keys.ENTER);check(!screen.isPaused(),"Resume after saving");
            save.save(screen.session(),screen.player().getX(),screen.player().getY(),screen.player().facing(),world);SaveStore.Loaded loaded=save.load(world);begin(false,loaded);check(screen.session().state().reached(Event.INITIAL_SCENE_DONE),"Load initial exploration");
            var blockedNpc=world.npcPosition(loaded.state(),"trang");
            try{GameScreen invalid=new GameScreen(assets,content,world,save,new AudioSettings(),false,new SaveStore.Loaded(loaded.state(),blockedNpc.x,blockedNpc.y,loaded.facing()),()->{},e->{});invalid.dispose();throw new AssertionError("NPC-blocked saved position accepted");}catch(IllegalArgumentException expected){check(expected.getMessage().contains("NPC"),"Clear NPC-blocked load error");}
            check(screen.session().exploring(),"Failed load must preserve prior live screen");
            checkTmx(folder);
            world.npc("trang").animations.put("idle.down","npc.trang.idle");world.npc("trang").canvasWidth=40;world.npc("trang").anchorX=.4f;world.player().animations.put("pose.phone","player.idle");
            begin(true,null);check(assets.loadedCount()>0,"Existing demo sheets load through story profile config");
            ready();checkEndingCLocked();press(Input.Keys.ESCAPE);check(((com.badlogic.gdx.scenes.scene2d.ui.TextButton)((com.badlogic.gdx.scenes.scene2d.Stage)Gdx.input.getInputProcessor()).getRoot().findActor("menu-option-1")).isDisabled(),"Save disabled during final choice");press(Input.Keys.DOWN);press(Input.Keys.ENTER);press(Input.Keys.ENTER);press(Input.Keys.ENTER);check(!screen.isPaused()&&screen.session().block().equals("FINAL"),"Help during final choice must preserve pending choice");checkLastDeskSeat("final choice");snapshot("final-choices-16x9");choice("C6-01-CHOICE03");check(screen.session().ended()&&screen.session().state().ending()==Ending.A,"A runtime ending");check(visualChecks.containsAll(Set.of("a-farewell","a-handoff","a-photo","a-final")),"A farewell, hand-off, photo and closing card shown: "+visualChecks);System.out.println("Desktop A complete");
            check(new SaveStore(save.path()).hasCompletedEnding(Ending.A),"Finishing A records it across store instances");
            begin(true,null);ready();checkEndingCLocked();
            begin(true,null);decision();choice("C3-04-CHOICE01");
            check(!screen.session().ended()&&screen.session().exploring()&&screen.session().state().room()==RoomId.GROUND_FLOOR,"B hands the walk to the gate to the player");snapshot("ending-b-walk");
            interact("stairs.up");check(screen.session().state().room()==RoomId.GROUND_FLOOR&&screen.session().exploring(),"B walk cannot go back upstairs");
            interact("gate");check(screen.session().ended()&&screen.session().state().ending()==Ending.B,"B runtime ending");
            check(visualChecks.contains("b-facade")&&visualChecks.contains("b-notebook"),"B epilogue facade and notebook shown");System.out.println("Desktop B complete");
            world = SceneCatalog.load(Gdx.files.internal(manifest.path("story.world")), manifest);
            begin(true,null);ready();checkEndingC();System.out.println("Desktop C complete");
            Gdx.graphics.setWindowedMode(800,600);System.out.println("Input proxy after window resize: "+(Gdx.input==scripted));Gdx.input=scripted;screen.resize(800,600);for(int i=0;i<3;i++)frame();java.util.concurrent.atomic.AtomicBoolean replaySkip=new java.util.concurrent.atomic.AtomicBoolean();EndingScreen end=new EndingScreen(assets,content,save,new EndingScreen.Summary(Ending.C,5,5),replaySkip::set,()->{});try{end.show();end.resize(800,600);keys=Set.of(Input.Keys.ENTER);end.render(1f/60);keys=Set.of();end.render(1f/60);check(!replaySkip.get(),"Enter held into the ending card does nothing");end.render(2f);snapshot("ending-4x3");menuPress(end,Input.Keys.ENTER);menuPress(end,Input.Keys.DOWN);menuPress(end,Input.Keys.ENTER);check(replaySkip.get(),"Replay skip button callback");}finally{end.dispose();}
            checkLobbyUi();
            checkSaveRouting();
            check(new SaveStore(save.path()).hasCompletedRequiredEndings() && save.hasCompletedEnding(Ending.C),
                "Ending history survives save management and records C after completion");
            check(visualChecks.containsAll(Set.of("open-register","haunt","cassette-spliced-sound","cassette-spliced-muted","cassette-recording","duc-arrives","memory","seated")),"Missing runtime visual coverage: "+visualChecks);System.out.println("Runtime visual bindings passed: open register, cassette repair with sound and muted, full recording, Đức's entrance, real animation profiles, haunt/memory/C seated, unchanged physics.");
        }finally{if(screen!=null)screen.dispose();assets.dispose();Gdx.input=original;Files.deleteIfExists(save.path());Files.deleteIfExists(save.backupPath());Files.deleteIfExists(folder.resolve("c-world.json"));Files.deleteIfExists(folder.resolve("geometry.tmx"));
            // OneDrive can mark a newly created fixture directory read-only on Windows.
            var dos=Files.getFileAttributeView(folder,java.nio.file.attribute.DosFileAttributeView.class);if(dos!=null)dos.setReadOnly(false);
            try(var files=Files.list(folder)){for(Path fixture:files.toList())Files.delete(fixture);}Files.deleteIfExists(folder);}
    }

    private static void checkEndingCLocked() {
        var state=screen.session().state();
        check(!state.reached(Event.SIDE_B_HEARD) && !state.reached(Event.HUNG_DENIED_SIDE_B),"No side B before A and B are complete");
        check(screen.session().dialogue().getLine().getChoices().stream()
            .noneMatch(option -> option.getId().equals(StorySession.GIVE_REGISTER)), "C is hidden until both A and B are complete");
    }

    /**
     * Ending C after A and B: side B was spliced and Hùng denied it in C5-05; "Đưa sổ cho Nga." asks first and
     * "Quay lại." keeps the register. C-01..C-03 play, then Linh leads the group out of the burning school (C-04)
     * with one breath bar: suffocating restarts the escape in 304, the stairs need the drill, the gate needs the
     * right key. C is recorded only after the last C-05 card.
     */
    /** On the C route A and B are darkened and padlocked: no clicks, the keyboard only lands on "Đưa sổ cho Nga". */
    private static void checkLockedFinalChoices() {
        var root=screen.dialogueUI().getStage().getRoot();
        for(String id:List.of("C6-01-CHOICE03","C6-01-CHOICE04")){
            var button=(com.badlogic.gdx.scenes.scene2d.ui.TextButton)root.findActor(id);
            check(button!=null&&button.isDisabled()&&button.getTouchable()==com.badlogic.gdx.scenes.scene2d.Touchable.disabled,"Locked choice takes no input: "+id);
            check(root.findActor("choice-lock-"+id)!=null,"Padlock drawn beside "+id);
        }
        check(StorySession.GIVE_REGISTER.equals(screen.dialogueUI().selectedChoiceId()),"Selection starts on the only open choice");
        press(Input.Keys.UP);check(StorySession.GIVE_REGISTER.equals(screen.dialogueUI().selectedChoiceId()),"Up skips the locked choices");
        press(Input.Keys.DOWN);check(StorySession.GIVE_REGISTER.equals(screen.dialogueUI().selectedChoiceId()),"Down skips the locked choices");
        snapshot("final-choices-c-locked");
    }

    private static void checkEndingC() {
        var session=screen.session();var state=session.state();
        check(state.reached(Event.SIDE_B_HEARD) && state.reached(Event.HUNG_DENIED_SIDE_B),"After A and B, side B is heard and Hùng denies it");
        check(visualChecks.containsAll(Set.of("tape-splice","c5-deny")),"Side B splice and the C5-05 denial were shown: "+visualChecks);
        checkLockedFinalChoices();
        choice(StorySession.GIVE_REGISTER);
        check("CONFIRM-C".equals(session.block()) && content.text("C6-01-GIVE-TXT01").equals(session.dialogue().getLine().getText()),"Giving the register asks first");
        snapshot("ending-c-confirm");
        BookLocation book=state.book();
        choice(StorySession.GIVE_BACK);
        check("FINAL".equals(session.block()) && state.book()==book && state.requestedEnding()==Ending.NONE,"Quay lại keeps the register and the final choice");
        choice(StorySession.GIVE_REGISTER);choice(StorySession.GIVE_CONFIRM);
        check(visualChecks.containsAll(Set.of("c-give-shot","c-staged","c-hung-shot","seated")),"C-01..C-03 staging shown: "+visualChecks);
        check(session.exploring() && state.escaping() && state.room()==RoomId.ROOM_304 && session.escapeBreathing() && session.oxygenShown(),"C-03 hands Linh the escape from 304");
        check(session.oxygen()>StorySession.ESCAPE_OXYGEN_SECONDS-1,"C-04 starts with a full breath bar, whatever the talk before it took: "+session.oxygen());
        checkEscapeGroup("C-04 304");
        check(screen.world().hungPossessed(session), "Hùng stays possessed at the last desk during the escape");
        var escNga = screen.world().actorPosition("nga", session, screen.player());
        var escHung = screen.world().actorPosition("hung", session, screen.player());
        check(Math.abs(escNga.x - escHung.x - StoryWorldView.SEATED_GHOST_OFFSET.x) < 1.5f && Math.abs(escNga.y - escHung.y - StoryWorldView.SEATED_GHOST_OFFSET.y) < 1.5f
            && screen.world().ngaDemon(session),
            "Nga keeps standing left of the seated Hùng, facing him as the demon, while the group escapes: nga " + escNga.x + "," + escNga.y + " hung " + escHung.x + "," + escHung.y);
        check(!new SaveStore(save.path()).hasCompletedEnding(Ending.C),"C is not recorded during the escape");
        snapshot("ending-c-escape-304");
        interact("door.hall");
        check(state.room()==RoomId.HALLWAY && visitedEscapeLine("C-04-HALL"),"The hallway line plays on the way out");
        interact("fire.cabinet");
        check(state.reached(Event.ESCAPE_EXTINGUISHER_TAKEN),"The hallway cabinet gives the extinguisher again");
        escapeSuffocate();
        interact("door.hall");
        check(state.room()==RoomId.HALLWAY,"The retry walks out of 304 again");
        checkEscapeGroup("C-04 hallway");
        snapshot("ending-c-escape-hallway");
        interact("stairs");
        check(state.room()==RoomId.HALLWAY && !state.reached(Event.ESCAPE_STAIRS_CLEAR),"The burning stairs stop Linh without the extinguisher");
        interact("fire.cabinet");
        // Mid-escape save and load: the escape goes on in the hallway with the group and the extinguisher.
        save.save(session,screen.player().getX(),screen.player().getY(),screen.player().facing(),world);
        begin(false,save.load(world));session=screen.session();state=session.state();
        check(session.exploring() && state.escaping() && state.room()==RoomId.HALLWAY && state.reached(Event.ESCAPE_EXTINGUISHER_TAKEN) && session.escapeBreathing(),"A save in C-04 resumes the escape");
        checkEscapeGroup("C-04 loaded hallway");
        interact("stairs");
        interact("stairs");
        check(state.room()==RoomId.GROUND_FLOOR,"The cleared stairs lead down to the lobby");
        checkEscapeGroup("C-04 lobby");
        interact("gate");
        check(visualChecks.containsAll(Set.of("gate-lock","c-facade","c-window","c-card")),"Key ring, C-05 facade, window and card shown: "+visualChecks);
        check(session.ended() && state.ending()==Ending.C,"C runtime ending");
        check(new SaveStore(save.path()).hasCompletedEnding(Ending.C),"C is recorded once the last card is read");
    }
    private static final Set<String> escapeBlocks=new HashSet<>();
    private static boolean visitedEscapeLine(String block){return escapeBlocks.contains(block);}
    /** Trang, Đức and bà Năm follow Linh through all of C-04; Hùng and Nga never come along. */
    private static void checkEscapeGroup(String where){
        var session=screen.session();
        check(new HashSet<>(session.followers()).equals(Set.of("trang","duc","nam")),"The group follows Linh in "+where+": "+session.followers());
        for(int k=0;k<60;k++)frame();
        followersStandFree(where);
    }
    /** Running out of breath in C-04 restarts the escape in 304: the extinguisher is back in its cabinet. */
    private static void escapeSuffocate(){
        var session=screen.session();var state=session.state();
        session.breathe(session.oxygen()-.01f);
        frame();
        check(session.suffocated(),"Breath ran out during the escape");
        if(visualChecks.add("escape-suffocate"))snapshot("ending-c-suffocate");
        press(Input.Keys.ENTER);
        for(int k=0;k<40;k++)frame();
        var spawn=screen.world().scene().spawn(StorySession.ESCAPE_SPAWN);
        check(!session.suffocated() && session.exploring() && state.room()==RoomId.ROOM_304 && state.escaping()
            && !state.reached(Event.ESCAPE_EXTINGUISHER_TAKEN) && session.oxygen()>StorySession.ESCAPE_OXYGEN_SECONDS-2,"Suffocating restarts C-04 in 304 with full breath");
        check(screen.player().getX()==spawn.x && screen.player().getY()==spawn.y,"The retry starts beside the last desk");
        checkEscapeGroup("C-04 retry");
    }
    /**
     * C4-05 side B with keys only: listen, lay all four pieces as they lie (two wrong side up give noise), take
     * them back and turn them, a wrong order plays jumbled, then the right order splices. Linh never moves.
     */
    private static void spliceTape(){
        var session=screen.session();var splice=session.tapeSplice();
        float x=screen.player().getX(),y=screen.player().getY();
        check(!session.exploring() && !session.canSave() && splice.tray().size()==TapeSplice.PIECES && splice.slots().isEmpty(),"Side B opens the splice board");
        frame(Input.Keys.W,Input.Keys.E,Input.Keys.N);frame();
        check(screen.player().getX()==x && screen.player().getY()==y && !session.isNotes() && session.tapeSplice()==splice,"Movement and notes are blocked behind the splice board");
        press(Input.Keys.SPACE);
        check(splice.listening()==splice.selectedPiece(),"Space lays the selected piece on the head");
        snapshot("tape-splice-listen");
        for(int i=0;i<TapeSplice.PIECES;i++)press(Input.Keys.ENTER);
        check(splice.canSplice(),"Enter places every piece");
        press(Input.Keys.ENTER);
        check(splice.feedback()==TapeSplice.Feedback.FLIPPED_IN_SLOT && splice.slots().size()==TapeSplice.PIECES,"A piece wrong side up only gives noise");
        for(int i=0;i<TapeSplice.PIECES;i++)press(Input.Keys.BACKSPACE);
        check(splice.slots().isEmpty(),"Backspace takes the pieces back");
        for(TapeSplice.Piece piece:TapeSplice.Piece.values())if(splice.flipped(piece)){selectPiece(splice,piece);press(Input.Keys.F);}
        for(TapeSplice.Piece piece:TapeSplice.Piece.values())check(!splice.flipped(piece),"F turns "+piece+" over");
        for(TapeSplice.Piece piece:List.of(TapeSplice.Piece.STEPS,TapeSplice.Piece.SIREN,TapeSplice.Piece.CALL,TapeSplice.Piece.REPLY)){selectPiece(splice,piece);press(Input.Keys.ENTER);}
        press(Input.Keys.ENTER);
        check(splice.feedback()==TapeSplice.Feedback.JUMBLED && splice.slots().isEmpty() && !splice.complete(),"A wrong order plays jumbled and returns the pieces");
        for(TapeSplice.Piece piece:TapeSplice.Piece.values()){selectPiece(splice,piece);press(Input.Keys.ENTER);}
        if(visualChecks.add("tape-splice"))snapshot("tape-splice");
        press(Input.Keys.ENTER);
        check(splice.complete() && !session.state().reached(Event.SIDE_B_HEARD),"The right order splices; side B counts only after it plays");
        // Holding Enter through the finish never splices twice nor skips the first side B line.
        for(int k=0;k<400 && session.tapeSplice()!=null;k++)frame(Input.Keys.ENTER);
        check(session.tapeSplice()==null && StorySession.SIDE_B_RECORDING.equals(session.block())
            && "C4-05-SIDEB-TAPE-E01".equals(session.dialogue().getLine().getId()),"The spliced side B plays from its first line: "+session.block());
        frame();
        check(screen.player().getX()==x && screen.player().getY()==y,"Linh does not walk while splicing");
    }
    private static void selectPiece(TapeSplice splice,TapeSplice.Piece piece){
        for(int k=0;k<TapeSplice.PIECES && splice.selectedPiece()!=piece;k++)press(Input.Keys.D);
        check(splice.selectedPiece()==piece,"D reaches piece "+piece);
    }
    /** C-04 gate lock: A/D move the upper key, W/S the lower one; three catches open the gate while breath keeps falling. */
    private static void turnGateKey(){
        var session=screen.session();var ring=session.gateLock();
        float x=screen.player().getX(),y=screen.player().getY(),breath=session.oxygen();
        check(!session.exploring() && !session.canSave() && session.oxygenShown(),"Gate puzzle keeps the escape HUD");
        for (int k = 0; k < 20; k++) frame(Input.Keys.ENTER);
        check(ring.cleared() == 0 && ring.upper() == 0 && ring.lower() == 0, "Enter cannot open a catch");
        for (int k = 0; k < 600 && !ring.open(); k++) {
            int horizontal = ring.upperMark() > ring.upper() ? Input.Keys.D : Input.Keys.A;
            int vertical = ring.lowerMark() > ring.lower() ? Input.Keys.W : Input.Keys.S;
            if (ring.upperAligned() && ring.lowerAligned()) frame();
            else if (ring.upperAligned()) frame(vertical);
            else if (ring.lowerAligned()) frame(horizontal);
            else frame(horizontal, vertical);
            if (ring.cleared() == 2 && visualChecks.add("gate-lock")) snapshot("gate-lock");
        }
        check(ring.cleared() == 3 && ring.open() && session.oxygen() < breath, "Three WASD catches open the gate while oxygen falls");
        for(int k=0;k<300 && session.gateLock()!=null;k++)frame();
        check(session.gateLock()==null && "C-05-MAIN".equals(session.block()) && session.state().reached(Event.OUTSIDE_ALL),"The gate key opens and C-05 plays outside: "+session.block());
        check(!new SaveStore(save.path()).hasCompletedEnding(Ending.C),"C is not recorded when the gate opens");
        check(screen.player().getX()==x && screen.player().getY()==y,"Linh does not walk while turning the gate key");
    }

    private static void appPress(Room304Game app,int key){keys=Set.of(key);app.render();keys=Set.of();app.render();}
    private static com.badlogic.gdx.scenes.scene2d.Stage appStage(){return (com.badlogic.gdx.scenes.scene2d.Stage)Gdx.input.getInputProcessor();}
    private static String appTitle(){return ((com.badlogic.gdx.scenes.scene2d.ui.Label)appStage().getRoot().findActor("menu-title")).getText().toString();}
    private static String optionText(int index){return ((com.badlogic.gdx.scenes.scene2d.ui.TextButton)appStage().getRoot().findActor("menu-option-"+index)).getText().toString();}
    private static void appClick(Room304Game app,int index){keys=Set.of();click(appStage(),"menu-option-"+index);app.render();app.render();}
    private static void confirmPlay(Room304Game app){
        appPress(app,Input.Keys.ENTER);
        check(appStage().getRoot().findActor("menu-option-2")==null,"Play confirmation must not offer another slot");
        snapshot(save.exists()?"continue-primary":"continue-backup");
        appPress(app,Input.Keys.DOWN);appPress(app,Input.Keys.ENTER);
    }
    private static void checkPauseSaveActions(Room304Game app){
        appPress(app,Input.Keys.ESCAPE);
        for(int i=0;i<6;i++){
            String text=optionText(i);
            check(!text.contains("Tải")&&!text.equals("Bản lưu")&&!text.contains("backup"),"Pause must not expose loading or save management");
        }
        check(optionText(4).equals("Thành tựu") && appStage().getRoot().findActor("menu-option-6")==null,
            "Pause has only Resume/Save/Help/Audio/Achievements/Menu");
    }
    private static void checkSaveRouting() throws Exception {
        byte[] primary=Files.readAllBytes(save.path()),backup=Files.readAllBytes(save.backupPath());
        var json=new com.badlogic.gdx.utils.Json();json.setUsePrototypes(false);
        var backupData=json.fromJson(SaveStore.Data.class,new String(backup,java.nio.charset.StandardCharsets.UTF_8));
        backupData.playthroughId=UUID.randomUUID().toString();backupData.facing="left";
        Files.writeString(save.backupPath(),json.toJson(backupData));byte[] recovery=Files.readAllBytes(save.backupPath());
        String primaryId=save.load().playthroughId();
        Room304Game app=new Room304Game(save);keys=Set.of();
        try {
            app.create();
            check(optionText(0).equals("Chơi tiếp")&&optionText(1).equals("Chơi mới"),"A saved game offers Continue and New game");
            check(optionText(4).equals("Thành tựu") && optionText(5).equals(content.text("UI-EXIT")),
                "Achievements and Exit follow the two play actions, settings and help");
            appPress(app,Input.Keys.ENTER);check(appTitle().equals("Chơi tiếp?"),"Primary gets direct confirmation");appPress(app,Input.Keys.ESCAPE);
            check(Arrays.equals(primary,Files.readAllBytes(save.path())),"Cancel leaves primary unchanged");
            confirmPlay(app);check(app.getScreen() instanceof GameScreen,"Continue loads through app");
            GameScreen restored=(GameScreen)app.getScreen();
            check(restored.session().exploring()&&restored.session().playthroughId().equals(primaryId),"Primary is preferred even when backup exists");
            checkPauseSaveActions(app);
            app.requestLoad();app.render();check(app.getScreen()==restored,"Public Load cannot replace an active game");
            appClick(app,3);check(appTitle().equals("Âm thanh"),"In-game audio has no save management");
            appPress(app,Input.Keys.ESCAPE); // Resume.
            app.requestMenu();app.render();

            appClick(app,2);check(appTitle().equals("Cài đặt"),"Lobby settings");
            check(optionText(1).equals("Bản lưu")&&optionText(2).equals("Khôi phục backup"),"Save options are in lobby settings");
            appClick(app,1);check(appTitle().equals("Bản lưu"),"Save list opens");
            check(optionText(0).equals("Xóa bản chính")&&optionText(1).equals("Xóa backup"),"Save list only offers scoped deletion");
            snapshot("save-management");
            appClick(app,0);check(appTitle().equals("Xóa bản chính?"),"Deleting primary asks confirmation");
            appPress(app,Input.Keys.ESCAPE);check(appTitle().equals("Bản lưu"),"Esc cancels deletion one level");
            check(Arrays.equals(primary,Files.readAllBytes(save.path()))&&Arrays.equals(recovery,Files.readAllBytes(save.backupPath())),"Canceled deletion leaves both slots intact");
            appClick(app,0);appPress(app,Input.Keys.ENTER);check(save.exists(),"Default Cancel preserves primary");
            appClick(app,0);appPress(app,Input.Keys.DOWN);appPress(app,Input.Keys.ENTER);
            check(!save.exists()&&save.hasBackup(),"Confirmed delete removes only primary");
            appPress(app,Input.Keys.ESCAPE);check(appTitle().equals("Cài đặt"),"Esc from saves returns to Settings");
            appPress(app,Input.Keys.ESCAPE);check(optionText(0).equals("Chơi tiếp"),"Backup alone still offers Continue");
            appPress(app,Input.Keys.ENTER);check(appTitle().equals("Khôi phục backup?"),"Backup-only Continue asks about backup");
            appPress(app,Input.Keys.ESCAPE);confirmPlay(app);
            check(app.getScreen() instanceof GameScreen&&((GameScreen)app.getScreen()).session().playthroughId().equals(backupData.playthroughId),"Backup-only Continue loads backup");
            check(!save.exists()&&Arrays.equals(recovery,Files.readAllBytes(save.backupPath())),"Loading backup never writes a primary");
            var backupScreen=app.getScreen();app.requestLoad();app.render();check(app.getScreen()==backupScreen,"No primary is read while playing");
            app.requestMenu();app.render();appClick(app,2);appClick(app,2);
            check(appTitle().equals("Khôi phục backup?"),"Dedicated restore asks confirmation");
            appPress(app,Input.Keys.ENTER);check(appTitle().equals("Cài đặt"),"Cancel restore returns to Settings");
            appClick(app,2);appPress(app,Input.Keys.DOWN);appPress(app,Input.Keys.ENTER);
            check(app.getScreen() instanceof GameScreen&&((GameScreen)app.getScreen()).session().playthroughId().equals(backupData.playthroughId),"Dedicated restore loads backup");

            app.requestMenu();app.render();appClick(app,2);appClick(app,1);appClick(app,0);
            check(appTitle().equals("Xóa backup?"),"Backup deletion asks confirmation");
            appPress(app,Input.Keys.DOWN);appPress(app,Input.Keys.ENTER);check(!save.exists()&&!save.hasBackup(),"Deleting backup can empty the list");
            check(appTitle().equals("Bản lưu")&&optionText(0).equals("Quay lại"),"Empty list remains usable");
            appPress(app,Input.Keys.ESCAPE);
            var disabled=(com.badlogic.gdx.scenes.scene2d.ui.TextButton)appStage().getRoot().findActor("menu-option-2");
            check(disabled.isDisabled(),"Restore is disabled without backup");appClick(app,2);check(appTitle().equals("Cài đặt"),"Mouse cannot activate disabled Restore");
            appPress(app,Input.Keys.DOWN);appPress(app,Input.Keys.DOWN);
            check(((com.badlogic.gdx.scenes.scene2d.ui.TextButton)appStage().getRoot().findActor("menu-option-3")).isChecked(),"Keyboard skips disabled Restore");
            snapshot("settings-no-backup");appPress(app,Input.Keys.ESCAPE);
            check(optionText(0).equals("Chơi mới"),"No saves offers New game");snapshot("lobby-no-save");
            appPress(app,Input.Keys.ENTER);check(app.getScreen() instanceof GameScreen,"Play starts directly when no saves exist");

            // A corrupt primary must fail explicitly, never fall back to backup without asking.
            Files.writeString(save.path(),"{broken");Files.write(save.backupPath(),recovery);app.requestMenu();app.render();
            confirmPlay(app);check(app.getScreen() instanceof MenuScreen&&appTitle().equals("Không thể tải"),"Existing corrupt primary does not silently load backup");
            appPress(app,Input.Keys.ENTER);appClick(app,2);appClick(app,2);appPress(app,Input.Keys.DOWN);appPress(app,Input.Keys.ENTER);
            check(app.getScreen() instanceof GameScreen,"Settings recovery works with corrupt primary");
            check(Files.readString(save.path()).equals("{broken")&&Arrays.equals(recovery,Files.readAllBytes(save.backupPath())),"Recovery is read only");
            var invalid=json.fromJson(SaveStore.Data.class,new String(primary,java.nio.charset.StandardCharsets.UTF_8));invalid.x=99999;
            Files.writeString(save.path(),json.toJson(invalid));app.requestMenu();app.render();var before=app.getScreen();confirmPlay(app);
            check(app.getScreen()==before&&Gdx.input.getInputProcessor()!=null,"Invalid geometry preserves menu and input");
            appPress(app,Input.Keys.ENTER);check(optionText(0).equals("Chơi tiếp"),"Error Back returns to lobby");
            System.out.println("Save UI passed: primary priority, backup-only Continue, no in-game loading, lobby-only management, confirmed deletion and disabled recovery.");
        } finally {app.dispose();Files.write(save.path(),primary);Files.write(save.backupPath(),backup);}
    }
}
