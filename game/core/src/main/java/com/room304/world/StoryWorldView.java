package com.room304.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.*;
import com.badlogic.gdx.maps.tiled.*;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.room304.assets.GameAssets;
import com.room304.story.*;
import com.room304.ui.ObjectiveHud;
import com.badlogic.gdx.utils.Align;
import com.room304.ui.UiFont;
import java.util.*;
import static com.room304.story.GameState.*;

/** Asset-independent geometry and fallback presentation. TMX replaces geometry without replacing routing. */
public final class StoryWorldView implements Disposable {
    public static final String OPEN_REGISTER_ART = "document.register_open";
    /** Top-left pixel in room_304.png covered by sprites/props/chair.png (last desk, chair pulled out). */
    private static final float CHAIR_PATCH_SOURCE_X = 173.26f, CHAIR_PATCH_SOURCE_Y = 381f;
    /** chair.png was cut from the 1448x1086 room art; room_304.png is now 640x480. */
    private static final float CHAIR_PATCH_TEXELS_PER_MAP_PIXEL = 1448f/640f;
    /** possessed_seated_desk.png (57x57 frames: last desk, its chair and thầy Hùng seated, drawn over the room art)
     *  covers this square of room_304.png, top-left origin; like the chair patch it is placed with the background mapping. */
    private static final float SEATED_DESK_SOURCE_X = 158.5f, SEATED_DESK_SOURCE_Y = 352.5f, SEATED_DESK_SOURCE_SIZE = 56.4f;
    private static final float INTERACTION_MARK_HEIGHT = 18f;
    private static final float FOCUS_CAMERA_SECONDS = .45f;
    private static final float SHOT_MARGIN = 12f;
    private static final float SILENT_SHOT_CLEARANCE = .1f;
    // A-02 hand-off: key and papers travel between hands, then settle and fade (seconds / world pixels).
    private static final float HANDOFF_MOVE_SECONDS = .6f, HANDOFF_PAPER_DELAY = .35f, HANDOFF_HOLD_SECONDS = .6f, HANDOFF_FADE_SECONDS = .4f;
    private static final float HANDOFF_HAND_HEIGHT = 9f, HANDOFF_PAPER_WIDTH = 24f;
    private static final Color KEY_BRASS = new Color(.80f, .64f, .30f, 1), KEY_HOLE = new Color(.20f, .14f, .08f, 1);
    private static final Color KEY_TAG = new Color(.93f, .89f, .78f, 1);
    // Ending C: the closing frame on the last desk (Linh seated, Nga's shadow beside it) after a dip to black.
    private static final Set<String> ENDING_C_BLOCKS = Set.of("CONFIRM-C", "C-01-MAIN", "C-02-MAIN", "C-03-MAIN");
    /** C-04: Nga's roll call keeps sounding under the escape; the caption shows for VOICE_ON of every VOICE_PERIOD seconds. */
    private static final float ESCAPE_VOICE_PERIOD = 9f, ESCAPE_VOICE_ON = 3.2f;
    private static final int VIGNETTE_STEPS = 8;
    private static final float FAINT_SECONDS = 1f, WAKE_SECONDS = 1.6f;
    /**
     * C2-02 fire-out: only the stairs flames go out; each sinks and fades over FLAME_OUT_SECONDS, one after
     * another FLAME_OUT_STAGGER apart, and their smoke clears over SMOKE_OUT_SECONDS. The rest keeps burning.
     */
    private static final float FLAME_OUT_SECONDS = .9f, FLAME_OUT_STAGGER = .15f, SMOKE_OUT_SECONDS = 2.6f;
    /** The black smoke layer under the ceiling: its lower edge, full-density height and the rolling puffs along it. */
    private static final float CEILING_SMOKE_BOTTOM = 320, CEILING_SMOKE_DENSE = 410;
    private static final int CEILING_PUFFS = 60;
    /** Smoke puffs and embers per flame; a flame drawn at least BIG_FIRE_WIDTH wide (the stairs fire) gets more. */
    private static final int SMOKE_PUFFS = 3, EMBERS = 4;
    private static final float BIG_FIRE_WIDTH = 150;
    /**
     * Ending C: the classroom catches from the door, where the extension cord was. A flame catches once the fire
     * has crept to it (SPREAD_SPEED world units a second, a little jitter so neighbours never catch together),
     * then grows from a small tongue to full size over FLAME_GROW_SECONDS. The glow and the ceiling smoke thicken
     * over FIRE_BUILD_SECONDS.
     */
    private static final float SPREAD_SPEED = 42, SPREAD_JITTER = .7f, FLAME_GROW_SECONDS = 2.6f, FIRE_BUILD_SECONDS = 10;
    private static final float VIGNETTE_STEP = 11f, VIGNETTE_ALPHA = .07f;
    private final GameAssets assets;
    private final SceneCatalog catalog;
    private final StoryContent content;
    private final BitmapFont font; // borrowed from the screen's UI panel
    private final SpriteBatch batch=new SpriteBatch();
    private final ShapeRenderer shapes=new ShapeRenderer();
    private final FollowCamera camera=new FollowCamera();
    private final com.badlogic.gdx.utils.viewport.ExtendViewport hudViewport=new com.badlogic.gdx.utils.viewport.ExtendViewport(640,480);
    private final ObjectiveHud objectiveHud;
    private final FitViewport viewport=new FitViewport(640,480,camera);
    private final RoomInteractionSystem selector=new RoomInteractionSystem(List.of());
    private final Rectangle visibleBounds=new Rectangle();
    private final Rectangle ngaBounds = new Rectangle();
    private final Rectangle shotBounds = new Rectangle();
    private final Rectangle actorBounds = new Rectangle();
    private final float dialogueClearance;
    private float focus, shotX, shotY, shotZoom, shotClearance;
    private Animation<TextureRegion> interactionMarkAnimation;
    private final Map<String,Animation<TextureRegion>> animations=new HashMap<>();
    /** Flame sheets per asset id, borrowed once from GameAssets so nothing is created while drawing. */
    private final Map<String,Animation<TextureRegion>> fireAnimations=new HashMap<>();
    /** Puff shapes for the hallucinated fire's smoke (fx.smoke), borrowed from GameAssets. */
    private TextureRegion[] smokePuffs;
    /** Read once per frame from the session: the stairs flames are out. */
    private boolean stairsFireOut;
    private final Color smokeClear=new Color(),smokeMid=new Color(),smokeTop=new Color();
    private final Map<String,Texture> textures=new HashMap<>();
    private SceneCatalog.Scene scene;
    private TiledMap map;
    private final java.util.Map<RoomId,TiledMap> mapCache=new EnumMap<>(RoomId.class);
    private OrthogonalTiledMapRenderer renderer;
    private List<Wall> walls=List.of();
    private Wall stairsFireWall;
    private float time,effectTime;
    /** When the classroom fire started spreading; NaN while no fire is shown. Presentation only. */
    private float fireStart=Float.NaN;
    /** Seconds after fireStart each flame of the scene catches; null when everything burns at once. */
    private float[] fireDelays;
    private final StoryVisuals visuals;
    private final Map<String,StoryVisuals.Actor> poses=new HashMap<>();
    private final Map<String,Float> poseTimes=new HashMap<>();
    private final Map<String,SceneCatalog.Point> poseStarts=new HashMap<>();
    private final FollowerTrail trail=new FollowerTrail();
    /** True from entering a room with the group until they stop following: only then do they come in through the door behind Linh. */
    private boolean followersEnter;
    private final Map<String,Float> poseDurations=new HashMap<>();
    private final Map<String,String> poseFacings=new HashMap<>();
    private final Map<String,List<Vector2>> posePaths=new HashMap<>();
    private String visualBlock,lastVisualLine,effect,effectAsset,recordAsset,chairAsset;
    private boolean recording,chairShift;
    public StoryWorldView(GameAssets assets,SceneCatalog catalog,StoryContent content,BitmapFont font,float dialogueClearance) {
        this.assets=assets;this.catalog=catalog;this.content=content;this.font=font;
        this.dialogueClearance=dialogueClearance;
        try{objectiveHud=new ObjectiveHud();
        visuals=StoryVisuals.load(Gdx.files.internal(assets.catalog().path("story.visuals")),assets.catalog(),content,catalog);
        interactionMarkAnimation=assets.animation("ui.interaction");
        for(var a:catalog.player().animations.entrySet()){Animation<TextureRegion> animation=assets.animation(a.getValue(),catalog.player().mirrorWalkLeft && a.getKey().equals("walk.left"));if(animation!=null)animations.put("linh/"+a.getKey(),animation);}
        for(RoomId room:RoomId.values()) for(SceneCatalog.Fire f:catalog.scene(room).fires)
            if(!fireAnimations.containsKey(f.asset)) {
                Animation<TextureRegion> flame=assets.animation(f.asset);
                if(flame==null) throw new IllegalArgumentException("Thiếu animation lửa "+f.asset+" (scene "+room+")");
                fireAnimations.put(f.asset,flame);
                if(smokePuffs==null) {
                    Animation<TextureRegion> smoke=assets.animation("fx.smoke");
                    if(smoke==null) throw new IllegalArgumentException("Thiếu animation khói fx.smoke (scene "+room+")");
                    smokePuffs=smoke.getKeyFrames();
                }
            }
        for(String npc:catalog.npcIds()) for(var a:catalog.npc(npc).animations.entrySet()) {
            Animation<TextureRegion> animation=assets.animation(a.getValue());if(animation!=null) animations.put(npc+"/"+a.getKey(),animation);
        }}catch(RuntimeException e){dispose();throw e;}
    }
    public SceneCatalog.Scene scene() { return scene; }
    public StoryVisuals visuals(){return visuals;}
    /** The beat where bà Năm swings the gate open; the open-gate art shows from this caption on. */
    private static final String GATE_OPENS_LINE="C3-02-MAIN-E08";
    /** Background asset for the current scene: the open-gate art while the gate is open, else the phenomenon variant. */
    public String backgroundAsset(GameState state,String line){
        if(scene.gateOpenBackground!=null&&(state.gateOpen()||GATE_OPENS_LINE.equals(line)))return scene.gateOpenBackground;
        return scene.backgrounds.getOrDefault(state.phenomenon().name(),scene.background);
    }
    private Texture texture(String id){if(id==null)return null;if(!textures.containsKey(id))textures.put(id,assets.texture(id));return textures.get(id);}
    public boolean recording(){return recording;}
    /** Current cue effect (camera, memory, handoff, ...) or null; presentation state for checks. */
    public String effect(){return effect;}
    public String pose(String id){StoryVisuals.Actor a=poses.get(id);return a==null?"idle.down":a.attach()!=null?attachedState(a):currentPose(id,a);}
    /** True while the actor clings to another one (a ghost carried along, not walking on the floor). */
    public boolean attached(String id){StoryVisuals.Actor a=poses.get(id);return a!=null&&a.attach()!=null;}
    private String currentPose(String id,StoryVisuals.Actor a){
        if(a.endPose()!=null&&walkProgress(id,a)>=1)return a.endPose();
        if(!a.pose().equals("walk.auto"))return a.pose();
        List<Vector2> path=posePaths.get(id);
        if(path==null)return poseFacings.getOrDefault(id,"walk.down");
        Vector2 dir=new Vector2();StagePath.at(path,walkProgress(id,a)*StagePath.length(path),dir);return facing(dir);
    }
    /** An attached actor faces where the one it clings to walks, and stands behind that actor's back. */
    private String attachedState(StoryVisuals.Actor a){String s=pose(a.attach());return s.startsWith("walk.")?s:s.equals(SceneCatalog.SEATED)?"idle.right":a.pose();}
    /** Where the ghost stands relative to a seated carrier: one desk-width to his left, a little higher on screen. */
    private static final float GHOST_ALPHA=.7f;
    public static final Vector2 SEATED_GHOST_OFFSET=new Vector2(-54,6);
    /** dy is the distance behind when the carrier faces down; sideways the ghost sits just behind his shoulder. */
    private Vector2 attachOffset(StoryVisuals.Actor a){
        String s=pose(a.attach());String f=s.startsWith("walk.")?s.substring(5):"down";
        // Once he is seated at the desk she stands beside it on his left, facing him (SEATED_GHOST_OFFSET).
        if(s.equals(SceneCatalog.SEATED))return new Vector2(SEATED_GHOST_OFFSET);
        return switch(f){case "left"->new Vector2(a.dx()+a.dy()*.6f,8);case "right"->new Vector2(a.dx()-a.dy()*.6f,8);case "up"->new Vector2(a.dx(),-a.dy()*.5f);default->new Vector2(a.dx(),a.dy());};
    }
    private float walkProgress(String id,StoryVisuals.Actor a){
        if(!a.walks())return 1;float duration=poseDurations.getOrDefault(id,a.seconds());
        return duration<=0?1:Math.min(1,(time-poseTimes.get(id))/duration);
    }
    /** True while a staged actor of the current line is still walking; the line waits until everyone arrives. */
    public boolean staging(StorySession session,Player player){
        updateVisuals(session,player);
        for(var e:poses.entrySet())if(e.getValue().waitArrival()&&walkProgress(e.getKey(),e.getValue())<1)return true;
        return false;
    }
    public boolean focusCameraActive() { return focus > 0; }
    public void cameraBounds(Rectangle result) { camera.visibleBounds(result); }
    public void enter(RoomId id) {
        SceneCatalog.Scene candidate=catalog.scene(id);TiledMap nextMap=null;OrthogonalTiledMapRenderer nextRenderer=null;
        String path=assets.catalog().path(candidate.tmx);
        try {
            if(Gdx.files.internal(path).exists()) {
                nextMap=mapCache.get(id);if(nextMap==null) nextMap=new TmxMapLoader().load(path);
                candidate=importGeometry(candidate,nextMap);
                nextRenderer=new OrthogonalTiledMapRenderer(nextMap,1f);
            }
            Texture background=assets.texture(candidate.background);
            textures.put(candidate.background,background);
            for(String assetId:candidate.backgrounds.values())texture(assetId);
            texture(candidate.gateOpenBackground);
            if(candidate.backgroundRegion!=null){
                var region=candidate.backgroundRegion;List<String> backgrounds=new ArrayList<>(candidate.backgrounds.values());backgrounds.add(candidate.background);if(candidate.gateOpenBackground!=null)backgrounds.add(candidate.gateOpenBackground);
                for(String assetId:backgrounds){Texture image=textures.get(assetId);if(image!=null && ((long)region.x+region.width>image.getWidth() || (long)region.y+region.height>image.getHeight()))throw new IllegalArgumentException("Background region outside image: "+assetId);}
            }
            for(var o:candidate.objects)for(String assetId:o.variants.values())texture(assetId);
            for(SceneCatalog.ObjectDef o:candidate.objects) {
                texture(o.asset);
                for(String variant:o.variants.values()) texture(variant);
            }
            if(candidate.id.equals("ROOM_304") || candidate.id.equals("CLASSROOM")) texture(OPEN_REGISTER_ART);
            if(candidate.id.equals("ROOM_304")) texture("prop.chair");
        } catch(RuntimeException e) { if(nextRenderer!=null) nextRenderer.dispose();if(nextMap!=null && !mapCache.containsValue(nextMap)) nextMap.dispose();throw new IllegalArgumentException("Invalid scene asset " + id + " / " + path + ": " + e.getMessage(),e); }
        if(renderer!=null) renderer.dispose();if(nextMap!=null)mapCache.put(id,nextMap);
        scene=candidate;catalog.useGeometry(candidate);map=nextMap;renderer=nextRenderer;
        trail.reset();followersEnter=true;
        walls=scene.collisions.stream().map(b->new Wall(b.x,b.y,b.width,b.height)).toList();
        SceneCatalog.Box fire = scene.stairsFireCollision;
        stairsFireWall = fire == null ? null : new Wall(fire.x, fire.y, fire.width, fire.height);
        focus=0;camera.zoom=1;
        viewport.setWorldSize(scene.width,scene.height);camera.position.set(scene.width/2,scene.height/2,0);camera.update();
    }
    private SceneCatalog.Scene importGeometry(SceneCatalog.Scene original,TiledMap map) {
        MapProperties p=map.getProperties();
        if(!"orthogonal".equals(p.get("orientation")) || ((Number)p.get("tilewidth")).intValue()!=32 || ((Number)p.get("tileheight")).intValue()!=32)
            throw new IllegalArgumentException("Expected finite orthogonal TMX with 32x32 tiles");
        com.badlogic.gdx.utils.Json json=new com.badlogic.gdx.utils.Json();SceneCatalog.Scene result=json.fromJson(SceneCatalog.Scene.class,json.toJson(original));
        result.width=((Number)p.get("width")).intValue()*32;result.height=((Number)p.get("height")).intValue()*32;
        result.collisions.clear();for(MapObject o:layer(map,"collisions").getObjects()) {
            if(!(o instanceof RectangleMapObject r)) throw new IllegalArgumentException("Collision must be rectangle: " + o.getName());
            Rectangle b=r.getRectangle();SceneCatalog.Box box=new SceneCatalog.Box();box.x=b.x;box.y=b.y;box.width=b.width;box.height=b.height;result.collisions.add(box);
        }
        result.spawns.clear();for(MapObject o:layer(map,"spawns").getObjects()) {
            String name=o.getName();if(name==null || result.spawns.containsKey(name)) throw new IllegalArgumentException("Missing/duplicate spawn name");
            SceneCatalog.Point point=new SceneCatalog.Point();
            if(o instanceof PointMapObject po) {point.x=po.getPoint().x;point.y=po.getPoint().y;}
            else if(o instanceof RectangleMapObject ro) {point.x=ro.getRectangle().x;point.y=ro.getRectangle().y;}
            else throw new IllegalArgumentException("Spawn must be point/rectangle " + name);
            result.spawns.put(name,point);
        }
        Map<String,Rectangle> objects=new HashMap<>();for(String layerName:List.of("interactables","doors")) {
            MapLayer layer=map.getLayers().get(layerName);if(layer==null && layerName.equals("doors")) continue;if(layer==null) throw new IllegalArgumentException("Missing layer " + layerName);
            for(MapObject o:layer.getObjects()) {
                String id=o.getProperties().get("id",String.class);if(id==null) id=o.getName();
                if(!(o instanceof RectangleMapObject r) || id==null || objects.putIfAbsent(id,r.getRectangle())!=null) throw new IllegalArgumentException("Invalid/duplicate interaction " + id);
                SceneCatalog.ObjectDef def=result.object(id);Rectangle b=r.getRectangle();def.x=b.x;def.y=b.y;def.width=b.width;def.height=b.height;
                String type=o.getProperties().get("type",String.class);if(type!=null && !type.equals(def.type)) throw new IllegalArgumentException("Wrong interaction type " + id);
                String target=o.getProperties().get("targetRoom",String.class),spawn=o.getProperties().get("spawnId",String.class);
                if(target!=null) {RoomId.valueOf(target);def.target=target;def.spawn=spawn;catalog.scene(RoomId.valueOf(target)).spawn(spawn);}
            }
        }
        for(SceneCatalog.ObjectDef o:result.objects) if(!objects.containsKey(o.id)) throw new IllegalArgumentException("TMX missing interaction " + o.id);
        MapLayer npcs=map.getLayers().get("npcs");
        if(npcs!=null) for(MapObject o:npcs.getObjects()) {
            catalog.npc(o.getName());SceneCatalog.Point point=new SceneCatalog.Point();
            if(o instanceof PointMapObject po){point.x=po.getPoint().x;point.y=po.getPoint().y;}else throw new IllegalArgumentException("NPC slot must be point " + o.getName());result.npcSlots.put(o.getName(),point);
        }
        for(String spawn:original.spawns.keySet()) if(!result.spawns.containsKey(spawn)) throw new IllegalArgumentException("TMX missing spawn " + spawn);
        catalog.validateGeometry(result);
        return result;
    }
    private static MapLayer layer(TiledMap map,String name) {MapLayer layer=map.getLayers().get(name);if(layer==null) throw new IllegalArgumentException("Missing layer " + name);return layer;}
    private boolean canStand(SceneCatalog.Scene s,float x,float y) {return catalog.canStand(s,x,y);}
    public boolean canStand(float x,float y) {return canStand(scene,x,y);}
    public void update(float delta,StorySession session,Player player) {
        time+=delta;updateVisuals(session,player);updateFollowers(delta,session,player);List<RoomInteractionSystem.Target> targets=new ArrayList<>();
        boolean reveal = session.ngaRevealActive() && poses.containsKey("nga");
        boolean shot = reveal || endingCShot(session);
        if (shot) frameShot(session, player, reveal);
        focus = MathUtils.clamp(focus + (shot ? delta : -delta) / FOCUS_CAMERA_SECONDS, 0f, 1f);
        for(SceneCatalog.ObjectDef o:scene.objects) if(session.available(o)) targets.add(RoomInteractionSystem.Target.logical(o.id,o.type.equals("DOOR")?RoomInteractionSystem.Kind.DOOR:RoomInteractionSystem.Kind.PROP,o.interactionBounds(),feet->(o.usableFrom==null||o.usableFrom.bounds().contains(feet))&&inRange(feet,o.interactionBounds(),o.range,player.facing())));
        // The group walking behind Linh never takes E away from the door she is heading for.
        List<String> followers=session.followers();
        if(!session.state().escaping()) for(String id:session.visibleNpcs()) if(!id.equals("nga") && !followers.contains(id) && (catalog.npc(id).requiredEvent==null||session.state().reached(Event.valueOf(catalog.npc(id).requiredEvent)))) {
            SceneCatalog.Point p=npcPoint(id,session);Rectangle feet=new Rectangle(p.x,p.y,catalog.npc(id).footWidth,catalog.npc(id).footHeight);
            targets.add(RoomInteractionSystem.Target.logical(id,RoomInteractionSystem.Kind.NPC,feet,b->inRange(b,feet,42,player.facing())));
        }
        selector.replaceTargets(targets);selector.update(player.getBounds());
    }
    private boolean inRange(Rectangle player,Rectangle target,float range,String facing) {
        if(RoomInteractionSystem.distanceSquared(player,target)>range*range) return false;
        float dx=target.x+target.width/2-player.x-player.width/2,dy=target.y+target.height/2-player.y-player.height/2;
        return switch(facing) {case "up"->dy>=-8;case "down"->dy<=8;case "left"->dx<=8;default->dx>=-8;};
    }
    public String target() {return selector.getActiveTarget()==null?null:selector.getActiveTarget().getId();}
    public List<Wall> walls(StorySession session) {
        List<Wall> result=new ArrayList<>(walls);
        if (stairsFireWall != null && fireShown(session) && !session.stairsFireOut()) result.add(stairsFireWall);
        // People walking behind Linh never block her, so she can turn back through the group.
        List<String> followers=session.followers();
        for(String id:session.visibleNpcs()) if(!id.equals("nga")&&!followers.contains(id)) {SceneCatalog.Point p=catalog.npcPosition(session.state(),id);result.add(new Wall(p.x,p.y,catalog.npc(id).footWidth,catalog.npc(id).footHeight));}
        return result;
    }
    // Ending C, from the confirmation to the fire: everyone in 304 and Nga stay above the dialogue frame.
    private boolean endingCShot(StorySession session) {
        return session.block() != null && session.state().room() == RoomId.ROOM_304 && ENDING_C_BLOCKS.contains(session.block()) && session.dialogue().isActive();
    }

    private void frameShot(StorySession session, Player player, boolean includeNga) {
        spriteBounds("linh", session, player, shotBounds);
        // Nga is part of the ending C frame: she reads the register by the last desk.
        if (includeNga || (endingCShot(session) && (poses.containsKey("nga") || session.visibleNpcs().contains("nga")))) {
            spriteBounds("nga", session, player, ngaBounds);
            shotBounds.merge(ngaBounds);
        }
        for (String id : session.visibleNpcs()) {
            if (!id.equals("nga")) {
                spriteBounds(id, session, player, actorBounds);
                shotBounds.merge(actorBounds);
            }
        }
        for (var entry : poses.entrySet()) {
            String id = entry.getKey();
            if (!id.equals("linh") && !id.equals("nga") && !entry.getValue().hidden()) {
                spriteBounds(id, session, player, actorBounds);
                shotBounds.merge(actorBounds);
            }
        }
        // Reserve the bottom of the projection for the dialogue frame or the silent beat's prompt.
        shotClearance = session.block().equals("C1-04-HAUNT") ? SILENT_SHOT_CLEARANCE : dialogueClearance;
        float viewWidth = viewport.getWorldWidth();
        float viewHeight = viewport.getWorldHeight();
        // A shot only ever widens the room view.
        shotZoom = Math.max(1f, Math.max((shotBounds.width + 2 * SHOT_MARGIN) / viewWidth,
            (shotBounds.height + 2 * SHOT_MARGIN) / (viewHeight * (1f - shotClearance))));
        float halfWidth = viewWidth * shotZoom / 2f;
        float height = viewHeight * shotZoom;
        float groupCenter = shotBounds.x + shotBounds.width / 2;
        float preferredX = includeNga ? (ngaBounds.x + ngaBounds.width / 2 + groupCenter) / 2 : groupCenter;
        float groupX = MathUtils.clamp(preferredX,
            shotBounds.x + shotBounds.width + SHOT_MARGIN - halfWidth, shotBounds.x - SHOT_MARGIN + halfWidth);
        shotX = halfWidth * 2 >= scene.width ? scene.width / 2 : MathUtils.clamp(groupX, halfWidth, scene.width - halfWidth);
        float visibleCenterY = height * (.5f - shotClearance);
        shotY = MathUtils.clamp(height / 2, shotBounds.y + shotBounds.height + SHOT_MARGIN - height / 2,
            shotBounds.y - SHOT_MARGIN + visibleCenterY);
    }

    private void spriteBounds(String id, StorySession session, Player player, Rectangle result) {
        SceneCatalog.Point position = actorPosition(id, session, player);
        var main = catalog.player();
        var npc = id.equals("linh") ? null : catalog.npc(id);
        float width = npc == null ? main.canvasWidth * main.scale : npc.canvasWidth * npc.scale;
        float height = npc == null ? player.getSpriteHeight() : npc.canvasHeight * npc.scale;
        float feet = npc == null ? main.footWidth : npc.footWidth;
        float anchorX = npc == null ? main.anchorX : npc.anchorX;
        float anchorY = npc == null ? main.anchorY : npc.anchorY;
        result.set(position.x + feet / 2 - width * anchorX, position.y - height * anchorY, width, height + 18);
    }

    private void positionCamera(StorySession session, Player player) {
        camera.zoom = 1f;
        boolean hallway = session.state().room() == RoomId.HALLWAY;
        float viewWidth = scene.followCamera ? 480 : scene.width;
        float viewHeight = scene.followCamera ? 360 : scene.height;
        if (session.state().room() == RoomId.ROOM_304 || session.state().room() == RoomId.GUARD_ROOM
            || session.state().room() == RoomId.CLASSROOM) {
            float aspect = (float) screenWidth / screenHeight;
            viewWidth = Math.min(scene.width, viewHeight * aspect);
            viewHeight = viewWidth / aspect;
        } else if (hallway || session.state().room() == RoomId.GROUND_FLOOR) {
            viewHeight = scene.height;
            viewWidth = Math.min(scene.width, viewHeight * screenWidth / screenHeight);
        }
        viewport.setWorldSize(viewWidth, viewHeight);
        viewport.update(screenWidth, screenHeight, false);
        if (hallway || session.state().room() == RoomId.GROUND_FLOOR) {
            float playerX = player.getX() + player.getBounds().width / 2f;
            float center = MathUtils.clamp(camera.position.x, playerX - viewWidth / 4f, playerX + viewWidth / 4f);
            camera.position.set(MathUtils.clamp(center, viewWidth / 2f, scene.width - viewWidth / 2f), viewHeight / 2f, 0);
            camera.update();
        } else if (scene.followCamera) {
            camera.follow(player.getX()+player.getBounds().width/2,player.getY()+player.getSpriteHeight()/2,scene.width,scene.height);
        } else {
            camera.position.set(scene.width / 2f, scene.height - viewHeight / 2f, 0);
            camera.update();
        }
        if (focusCameraActive()) {
            float blend = Interpolation.smooth.apply(focus);
            camera.zoom = MathUtils.lerp(1f, shotZoom, blend);
            camera.position.x = MathUtils.lerp(camera.position.x, shotX, blend);
            camera.position.y = MathUtils.lerp(camera.position.y, shotY, blend);
            camera.update();
        }
    }

    private boolean ngaClearOfDialogue() {
        camera.visibleBounds(visibleBounds);
        float dialogueTop = visibleBounds.y + visibleBounds.height * shotClearance;
        return ngaBounds.y >= dialogueTop + 4 && visibleBounds.contains(ngaBounds);
    }

    public void render(StorySession session,Player player,boolean interactionsEnabled) {
        positionCamera(session, player);
        shapes.setProjectionMatrix(camera.combined);batch.setProjectionMatrix(camera.combined);
        boolean cold=session.state().phenomenon()==Phenomenon.ACTIVE || (session.block()!=null && session.block().startsWith("C1-04-HAUNT"));
        shapes.begin(ShapeRenderer.ShapeType.Filled);shapes.setColor(cold?new Color(.08f,.12f,.16f,1):new Color(.18f,.17f,.13f,1));shapes.rect(0,0,scene.width,scene.height);
        shapes.setColor(.09f,.09f,.10f,1);for(SceneCatalog.Box b:scene.collisions) shapes.rect(b.x,b.y,b.width,b.height);
        for(SceneCatalog.ObjectDef o:scene.objects) {shapes.setColor(o.type.equals("DOOR")?.28f:.30f,.28f,.22f,1);shapes.rect(o.x,o.y,o.width,o.height);}
        shapes.end();
        if(renderer!=null){renderer.setView(camera);renderer.render();}
        String line = session.dialogue().isActive() ? session.dialogue().getLine().getId() : null;
        batch.begin();Texture bg=textures.get(backgroundAsset(session.state(),line));
        if(renderer==null && bg!=null){
            var region=scene.backgroundRegion;
            if(session.state().room()==RoomId.GROUND_FLOOR && region==null) {
                // Keep actors and camera unchanged; reduce architecture and extend foreground floor.
                float floorExtension=72;
                int sourceFloorHeight=Math.round(bg.getHeight()*floorExtension/(scene.height-floorExtension));
                batch.draw(bg,0,0,scene.width,floorExtension,0,bg.getHeight()-sourceFloorHeight,bg.getWidth(),sourceFloorHeight,false,false);
                batch.draw(bg,0,floorExtension,scene.width,scene.height-floorExtension);
            }
            else if(region==null)batch.draw(bg,0,0,scene.width,scene.height);
            else batch.draw(bg,0,0,scene.width,scene.height,region.x,region.y,region.width,region.height,false,false);
        }
        // Keep placeholders for missing items, without covering furniture painted into the map.
        if(renderer==null && bg!=null){
            batch.end();shapes.begin(ShapeRenderer.ShapeType.Filled);
            for(SceneCatalog.ObjectDef o:scene.objects)if(!o.inBackground && propTexture(o,session.state(),line)==null){shapes.setColor(o.type.equals("DOOR")?.28f:.30f,.28f,.22f,1);shapes.rect(o.x,o.y,o.width,o.height);}
            shapes.end();batch.begin();
        }
        record DepthDraw(float y,Runnable draw) {}
        List<DepthDraw> depthDraws=new ArrayList<>();
        for(SceneCatalog.ObjectDef o:scene.objects) {
            String variant=propState(o.id,session.state(),line);
            // Base art already painted into the map; explicit state overlays (e.g. an open cabinet) still render.
            if(o.inBackground && (bg!=null || renderer!=null) && !o.variants.containsKey(variant)) continue;
            Texture art=propTexture(o,session.state(),line);
            if(art==null) continue;
            Runnable draw=()->{
                batch.draw(art,o.x,o.y,o.width,o.height);
                if(o.id.equals("desk") && variant.equals("open")) {
                    Texture book=textures.get(OPEN_REGISTER_ART);
                    if(book!=null) batch.draw(book,o.x+o.width*.48f,o.y+o.height*.46f,28,14);
                } else if(o.id.equals("evidence") && session.state().book()==BookLocation.DESK_HUNG) {
                    Texture book=textures.get(OPEN_REGISTER_ART);
                    if(book!=null) batch.draw(book,o.x-20,o.y+3,16,8);
                }
            };
            if(o.depthSortY==null) draw.run();
            else depthDraws.add(new DepthDraw(o.depthSortY,draw));
        }
        stairsFireOut=session.stairsFireOut();
        trackFireSpread(session,line);
        if(fireShown(session)) for(int i=0;i<scene.fires.size();i++) {
            SceneCatalog.Fire f=scene.fires.get(i);
            Animation<TextureRegion> anim=fireAnimations.get(f.asset);
            float strength=flameStrength(i),grow=flameGrowth(i);
            if(anim==null || strength<=0 || grow<=0) continue;
            // Base-centred, sorted with actors by its base line; offset phases so flames never pulse together.
            TextureRegion frame=anim.getKeyFrame(time+(f.x*.013f)%1,true);
            // Going out, a flame keeps its base and width, sinks towards the floor and fades.
            // Catching, it starts as a thin low tongue and widens as it grows.
            float width=frame.getRegionWidth()*f.scale*(.7f+.3f*strength)*(.3f+.7f*grow),height=frame.getRegionHeight()*f.scale*strength*grow;
            float alpha=Math.min(1,strength*grow*1.6f);
            depthDraws.add(new DepthDraw(f.y,()->{batch.setColor(1,1,1,alpha);batch.draw(frame,f.x-width/2,f.y,width,height);batch.setColor(Color.WHITE);}));
        }
        List<String> actors=new ArrayList<>(session.visibleNpcs());actors.add("linh");for(String id:poses.keySet())if(!actors.contains(id))actors.add(id);actors.removeIf(id->poses.containsKey(id)?poses.get(id).hidden():trail.waiting(id));actors.sort(Comparator.comparingDouble(id->-actorPosition(id,session,player).y));
        if (session.ngaRevealActive() && !ngaClearOfDialogue()) actors.remove("nga");
        // The seated-desk art already holds the last desk and its chair, so the pulled-out chair patch stays off then.
        if(scene.id.equals("ROOM_304")&&(chairShift||session.state().knows(Clue.ALTERED_REGISTER))&&seatedDeskArt(session)==null){
            var desk=scene.object("lastdesk");
            Texture chair=textures.get(chairAsset==null?"prop.chair":chairAsset);
            var region=scene.backgroundRegion;
            if(chair!=null && region!=null) {
                // The chair art is a patch of room_304.png (pulled-out chair); place it with the background's own mapping.
                float unitX=scene.width/region.width,unitY=scene.height/region.height;
                float patchWidth=chair.getWidth()/CHAIR_PATCH_TEXELS_PER_MAP_PIXEL,patchHeight=chair.getHeight()/CHAIR_PATCH_TEXELS_PER_MAP_PIXEL;
                float x=(CHAIR_PATCH_SOURCE_X-region.x)*unitX,y=scene.height-(CHAIR_PATCH_SOURCE_Y+patchHeight-region.y)*unitY;
                float width=patchWidth*unitX,height=patchHeight*unitY;
                depthDraws.add(new DepthDraw(desk.y+4,()->batch.draw(chair,x,y,width,height)));
            }
        }
        for(String actor:actors) {
            depthDraws.add(new DepthDraw(actorPosition(actor,session,player).y,()->drawActor(actor,session,player)));
        }
        depthDraws.sort(Comparator.comparingDouble(draw->-draw.y()));
        for(DepthDraw draw:depthDraws)draw.draw().run();
        if(fireShown(session)) drawFireSmoke();
        drawEffects(session,player);
        if(fireShown(session)) drawFireGlow();
        font.setColor(Color.LIGHT_GRAY);
        UiFont.scale(font, .74f);
        String selected=target();
        float hintOffsetY = 0;
        if(selected!=null && interactionsEnabled && session.exploring() && selector.getActiveTarget().getKind()!=RoomInteractionSystem.Kind.NPC) {
            SceneCatalog.ObjectDef object=scene.objects.stream().filter(o->o.id.equals(selected)).findFirst().orElse(null);
            Rectangle b=object==null?selector.getActiveTarget().getBounds():object.bounds();
            String label=object==null?catalog.npc(selected).name:(object.name==null?object.id:object.name);
            GlyphLayout measured = new GlyphLayout(font, label);
            float labelX = MathUtils.clamp(b.x + (b.width - measured.width) / 2, 8, scene.width - 8 - measured.width);
            float labelY = Math.min(scene.height - 60, b.y + b.height + 18);
            float markerCenter = b.x + b.width / 2;
            hintOffsetY = interactionHintOffset(session, Math.min(labelX, markerCenter - INTERACTION_MARK_HEIGHT / 2),
                Math.max(labelX + measured.width, markerCenter + INTERACTION_MARK_HEIGHT / 2), labelY - measured.height,
                b.y + b.height + 22 + INTERACTION_MARK_HEIGHT);
            UiFont.scale(font, .74f);
            font.setColor(Color.YELLOW);
            font.draw(batch, label, labelX, labelY + hintOffsetY);
        }
        if(interactionsEnabled && session.exploring()) drawInteractionMark(session, player, hintOffsetY);
        batch.end();hudViewport.apply();
        if("faint".equals(effect) || "wake".equals(effect)) drawFaint("wake".equals(effect));
        batch.setProjectionMatrix(hudViewport.getCamera().combined);batch.begin();
        if(session.escapeBreathing() && session.exploring() && time%ESCAPE_VOICE_PERIOD<ESCAPE_VOICE_ON) drawEscapeVoice();
        if (session.ngaRevealActive() && session.dialogue().getLine().getText().isBlank()) {
            font.setColor(Color.WHITE);
            UiFont.scale(font, .72f);
            font.draw(batch, "Enter · Tiếp tục", 478, 28);
        }
        if(session.exploring() && !focusCameraActive()) {
            if (interactionsEnabled) {
                objectiveHud.draw(batch, font, hudViewport.getWorldHeight(), scene.name, session.objective());
            }
        }
        UiFont.scale(font, 1);
        batch.end();
    }
    private float interactionHintOffset(StorySession session, float left, float right, float bottom, float top) {
        Rectangle card = objectiveHud.layout(font, hudViewport.getWorldHeight(), session.objective());
        camera.visibleBounds(visibleBounds);
        float scaleX = visibleBounds.width / hudViewport.getWorldWidth();
        float scaleY = visibleBounds.height / hudViewport.getWorldHeight();
        float cardLeft = visibleBounds.x + card.x * scaleX;
        float cardBottom = visibleBounds.y + card.y * scaleY;
        if (right <= cardLeft || left >= cardLeft + card.width * scaleX
            || top <= cardBottom || bottom >= cardBottom + card.height * scaleY) return 0;
        return cardBottom - top - 4 * scaleY;
    }

    private void drawInteractionMark(StorySession session,Player player,float hintOffsetY) {
        RoomInteractionSystem.Target target=selector.getActiveTarget();
        if(target==null || interactionMarkAnimation==null) return;
        TextureRegion frame=interactionMarkAnimation.getKeyFrame(time,true);
        float height=INTERACTION_MARK_HEIGHT,width=height*frame.getRegionWidth()/frame.getRegionHeight();
        float centerX,bottom;
        if(target.getKind()==RoomInteractionSystem.Kind.NPC) {
            var npc=catalog.npc(target.getId());var position=actorPosition(target.getId(),session,player);
            centerX=position.x+npc.footWidth/2+npc.canvasWidth*npc.scale*actorScale()*(.5f-npc.anchorX);
            bottom=position.y+npc.canvasHeight*npc.scale*actorScale()*(1-npc.anchorY)+22;
        } else {
            var object=scene.object(target.getId());
            centerX=object.x+object.width/2;bottom=object.y+object.height+22;
        }
        // Keep the original frame aspect ratio and leave room for the target's name.
        camera.visibleBounds(visibleBounds);
        float x=MathUtils.clamp(centerX-width/2,visibleBounds.x+4,visibleBounds.x+visibleBounds.width-width-4);
        float y=MathUtils.clamp(bottom + hintOffsetY,visibleBounds.y+4,visibleBounds.y+visibleBounds.height-height-4);
        batch.setColor(Color.WHITE);batch.draw(frame,x,y,width,height);
    }
    private void updateVisuals(StorySession session,Player player){
        if(!Objects.equals(visualBlock,session.block())){
            // A cutscene that hands control back mid-escort leaves the group where it was staged.
            for(String id:session.followers())if(poses.containsKey(id)){SceneCatalog.Point p=actorPosition(id,session,player);placeOffTrail(id,p.x,p.y,player);}
            poses.clear();poseTimes.clear();poseStarts.clear();poseDurations.clear();poseFacings.clear();posePaths.clear();recording=false;effect=effectAsset=recordAsset=null;lastVisualLine=null;visualBlock=session.block();}
        String line=session.dialogue().isActive()?session.dialogue().getLine().getId():null;
        if(Objects.equals(line,lastVisualLine))return;lastVisualLine=line;
        StoryVisuals.Cue cue=visuals.cue(line);if(cue==null)return;
        if(cue.clear()){poses.clear();poseTimes.clear();poseStarts.clear();poseDurations.clear();poseFacings.clear();posePaths.clear();recording=false;effect=effectAsset=null;}
        Set<String> walkers=new HashSet<>();for(StoryVisuals.Actor actor:cue.actors())if(actor.walks())walkers.add(actor.id());
        for(StoryVisuals.Actor actor:cue.actors()){
            // A walk without an anchor continues from wherever the actor is shown now, so the beat never teleports.
            String id=actor.id();SceneCatalog.Point shown=actorPosition(id,session,player);
            poseDurations.remove(id);poseFacings.remove(id);posePaths.remove(id);
            if(actor.walks()&&actor.anchor()==null)poseStarts.put(id,shown);else poseStarts.remove(id);
            poses.put(id,actor);poseTimes.put(id,time);
            if(actor.walks()){
                SceneCatalog.Point start=walkStart(id,actor,shown),end=walkEnd(id,actor);
                if(actor.speed()>0){
                    // Paced walks route around furniture and the people standing still; Nga's ghost glides straight through.
                    List<Vector2> path=id.equals("nga")?List.of(new Vector2(start.x,start.y),new Vector2(end.x,end.y))
                        :StagePath.plan(standable(id,walkers,session,player),scene.width,scene.height,new Vector2(start.x,start.y),new Vector2(end.x,end.y));
                    posePaths.put(id,path);poseDurations.put(id,StagePath.length(path)/actor.speed());
                } else poseFacings.put(id,facing(new Vector2(end.x-start.x,end.y-start.y)));
            }
        }
        if(cue.effect()!=null){effect=cue.effect();effectAsset=cue.asset();effectTime=time;if(effect.equals("record")&&!session.state().knows(Clue.CASSETTE_CONTENT)){recording=true;recordAsset=cue.asset();}if(effect.equals("chair")){chairShift=true;chairAsset=cue.asset();}}
        // Borrow optional art during update, never allocate textures in draw.
        if(cue.asset()!=null)texture(cue.asset());
        texture(scene.backgrounds.get(session.state().phenomenon().name()));
    }
    private Texture propTexture(SceneCatalog.ObjectDef object, GameState state, String line) {
        return textures.get(object.variants.getOrDefault(propState(object.id,state,line),object.asset));
    }

    public static String propState(String id,GameState state,String line){
        return switch(id){
            case "desk"->line!=null && line.startsWith("B-01-LOCK-E02")?"empty":
                state.book()==BookLocation.FINAL_TABLE||state.book()==BookLocation.LAST_DESK||beatNumber(line,"C6-01-GATHER-")>=4?"final":state.book()!=BookLocation.TABLE_304?"empty":
                line!=null && line.startsWith("C1-04-READ-")?"open":"normal";
            case "cabinet"->"C3-02-MAIN-E02".equals(line)||"C3-04-CONFIRM-E01".equals(line)||"B-01-LOCK-E02".equals(line)
                ||!state.cabinetLocked()?"open":"locked";
            case "crate"->state.has(Item.CASSETTE)||"C4-02-TAKE-E01".equals(line)?"open":"closed";
            case "player" -> {
                if (StorySession.CASSETTE_REVEAL.equals(line)) yield "burnt";
                if (state.batteryLocation() == BatteryLocation.PLAYER)
                    yield cassettePlaying(line) ? "playing" : "powered";
                yield state.tapeLocation() == TapeLocation.PLAYER || state.reached(Event.RECORDER_CHECKED) ? "open" : "empty";
            }
            case "evidence"->state.knows(Clue.SIGNED_ADDENDUM)||line!=null && line.startsWith("C5-05-FULL-T08")?"final":"normal";
            case "gate"->state.phenomenon()==Phenomenon.ACTIVE?"closed":"open";
            // Open, then empty, only inside the hallucination; after bà Năm the real cabinet was never touched and stays shut.
            case "fire.cabinet"->state.escaping()?state.reached(Event.ESCAPE_EXTINGUISHER_TAKEN)?"empty":"open"
                :state.reached(Event.EXTINGUISHER_TAKEN)&&!state.reached(Event.DUC_MET)?"empty"
                :state.fireActive()?"open":"normal";
            default->"normal";
        };
    }
    private static boolean cassettePlaying(String line) {
        if (StorySession.CASSETTE_NOISE.equals(line)) return true;
        // The full recording runs from the opening hiss to Nga's last line.
        int beat=beatNumber(line,"C4-05-MAIN-");
        return beat>=5 && beat<=12;
    }
    private static int beatNumber(String line,String prefix) {
        if(line==null || !line.startsWith(prefix)) return -1;
        int suffix=line.indexOf("__");
        int end=suffix<0?line.length():suffix;
        if(end<prefix.length()+3) return -1;
        char tens=line.charAt(end-2), ones=line.charAt(end-1);
        return tens>='0' && tens<='9' && ones>='0' && ones<='9'?(tens-'0')*10+ones-'0':-1;
    }
    public static String inspectionAsset(SceneCatalog.ObjectDef object,GameState state) {
        return inspectionAsset(object,state,null);
    }
    public static String inspectionAsset(SceneCatalog.ObjectDef object,GameState state,String line) {
        return object.inspectionVariants.getOrDefault(propState(object.id,state,line),object.inspection);
    }
    private static String facing(Vector2 d){return Math.abs(d.x)>Math.abs(d.y)?(d.x<0?"walk.left":"walk.right"):(d.y<0?"walk.down":"walk.up");}
    private StagePath.Standable standable(String id,Set<String> walkers,StorySession session,Player player){
        float fw=id.equals("linh")?catalog.player().footWidth:catalog.npc(id).footWidth,fh=id.equals("linh")?catalog.player().footHeight:catalog.npc(id).footHeight;
        List<Rectangle> people=new ArrayList<>();
        for(String other:session.visibleNpcs())if(!other.equals(id)&&!other.equals("nga")&&!walkers.contains(other)){
            SceneCatalog.Point q=actorPosition(other,session,player);people.add(new Rectangle(q.x,q.y,catalog.npc(other).footWidth,catalog.npc(other).footHeight));
        }
        SceneCatalog.Scene room=scene;Rectangle feet=new Rectangle();
        // Plan with feet 2 units wider on every side so sampled segments never clip a desk corner.
        float m=2;
        return (x,y)->{if(!catalog.canStand(room,x-m,y-m,fw+2*m,fh+2*m))return false;feet.set(x-m,y-m,fw+2*m,fh+2*m);for(Rectangle r:people)if(r.overlaps(feet))return false;return true;};
    }
    /** Where a pose begins: the captured on-screen position, else its anchor (or the base position) plus dx/dy. */
    private SceneCatalog.Point walkStart(String id,StoryVisuals.Actor a,SceneCatalog.Point base){
        SceneCatalog.Point from=poseStarts.get(id),p=new SceneCatalog.Point();
        if(from!=null){p.x=from.x;p.y=from.y;return p;}
        float fw=id.equals("linh")?catalog.player().footWidth:catalog.npc(id).footWidth;
        SceneCatalog.Point start=a.anchor()!=null?anchor(a.anchor(),fw):base;p.x=start.x+a.dx();p.y=start.y+a.dy();return p;
    }
    private SceneCatalog.Point walkEnd(String id,StoryVisuals.Actor a){
        float fw=id.equals("linh")?catalog.player().footWidth:catalog.npc(id).footWidth;
        SceneCatalog.Point end=anchor(a.to(),fw),p=new SceneCatalog.Point();p.x=end.x+a.toDx();p.y=end.y+a.toDy();return p;
    }
    private SceneCatalog.Point anchor(String id,float footWidth){
        if(id.startsWith("npc:"))return scene.npcSlots.get(id.substring(4));
        SceneCatalog.ObjectDef o=scene.object(id);SceneCatalog.Point p=new SceneCatalog.Point();p.x=o.x+(o.width-footWidth)/2;p.y=o.y-12;return p;
    }
    public SceneCatalog.Point actorPosition(String id,StorySession session,Player player){
        SceneCatalog.Point p=new SceneCatalog.Point();if(id.equals("linh")){p.x=player.getX();p.y=player.getY();}else{SceneCatalog.Point slot=npcPoint(id,session);p.x=slot.x;p.y=slot.y;}
        StoryVisuals.Actor a=poses.get(id);if(a==null)return p;
        // An attached actor (Nga's ghost holding thầy Hùng) moves with the one it clings to, step for step.
        if(a.attach()!=null){SceneCatalog.Point q=actorPosition(a.attach(),session,player);Vector2 o=attachOffset(a);p.x=q.x+o.x;p.y=q.y+o.y;return p;}
        float fw=id.equals("linh")?catalog.player().footWidth:catalog.npc(id).footWidth;
        p=walkStart(id,a,p);
        List<Vector2> path=posePaths.get(id);
        if(path!=null){Vector2 q=StagePath.at(path,walkProgress(id,a)*StagePath.length(path),new Vector2());p.x=q.x;p.y=q.y;}
        else if(a.walks()){SceneCatalog.Point end=walkEnd(id,a);float t=walkProgress(id,a);p.x=MathUtils.lerp(p.x,end.x,t);p.y=MathUtils.lerp(p.y,end.y,t);}
        return p;
    }
    private float actorScale() { return scene.id.equals("HALLWAY") || scene.id.equals("GROUND_FLOOR") ? 1.5f : 1f; }
    private void drawActor(String id,StorySession session,Player player){
        boolean bookPose=id.equals("linh")&&!poses.containsKey(id)&&!player.isMoving()&&session.state().book()==BookLocation.CARRIED&&animations.containsKey("linh/pose.book");
        if(id.equals("linh")&&!poses.containsKey(id)&&player.hasSprite()&&!bookPose){player.render(batch,actorScale());drawActorName("Linh",player.getX()+player.getBounds().width/2,player.getY()+player.getSpriteHeight()*actorScale()*(1-catalog.player().anchorY));return;}
        SceneCatalog.Point p=actorPosition(id,session,player);StoryVisuals.Actor a=poses.get(id);
        String seated=id.equals("linh")?null:catalog.npcPose(session.state(),id);
        String state=a==null?(id.equals("linh")?bookPose?"pose.book":(player.isMoving()?"walk.":"idle.")+player.facing():seated!=null?seated:followerWalking(id,session)?"walk."+trail.facing(id):"idle."+npcFacing(id,session,player)):a.attach()!=null?attachedState(a):currentPose(id,a);
        float width,height,fw,ax,ay;String name;if(id.equals("linh")){var n=catalog.player();width=n.canvasWidth*n.scale;height=n.canvasHeight*n.scale;fw=n.footWidth;ax=n.anchorX;ay=n.anchorY;name="Linh";}else{var n=catalog.npc(id);width=n.canvasWidth*n.scale;height=n.canvasHeight*n.scale;fw=n.footWidth;ax=n.anchorX;ay=n.anchorY;name=n.name;}
        width*=actorScale(); height*=actorScale();
        float alpha=a==null?(id.equals("nga")?demonPose(id,"idle.down",session)!=null?GHOST_ALPHA:.6f:1):a.alpha();Animation<TextureRegion> anim=animations.get(id+"/"+state);
        String facing=state.substring(state.lastIndexOf('.')+1);if(!Set.of("up","down","left","right").contains(facing))facing="down";
        if(anim==null)anim=animations.get(id+"/idle."+facing);if(anim==null)anim=animations.get(id+"/idle.down");
        boolean loop=!state.startsWith("pose.");
        if(id.equals("hung")&&state.equals(SceneCatalog.SEATED)&&seatedDeskArt(session)!=null){drawSeatedDesk(seatedDeskArt(session),name);return;}
        Animation<TextureRegion> possessed=possessedPose(id,state,session);
        if(possessed==null)possessed=demonPose(id,state,session);
        if(possessed!=null){anim=possessed;loop=true;}
        if(anim!=null){batch.setColor(1,1,1,alpha);batch.draw(anim.getKeyFrame(a==null?time:time-poseTimes.get(id),loop),p.x+fw/2-width*ax,p.y-height*ay,width,height);batch.setColor(Color.WHITE);drawActorName(name,p.x+fw/2+width*(.5f-ax),p.y+height*(1-ay));}
        else{Color color=id.equals("linh")?new Color(.38f,.72f,.83f,alpha):id.equals("nga")?new Color(.6f,.7f,.8f,alpha):new Color(.74f,.60f,.38f,alpha);if(state.equals("pose.seated"))height*=.65f;drawBody(p.x+fw/2-width*ax,p.y-height*ay,width,height,name,color,facing);}
    }
    /** From the moment Nga takes hold of thầy Hùng and the fire flares (C-03-MAIN-E01), he is drawn possessed in 304. */
    private Animation<TextureRegion> possessedPose(String id,String state,StorySession session){
        if(!id.equals("hung")||!scene.id.equals("ROOM_304")||!session.schoolBurning())return null;
        // Every pose turns possessed: walking (Nga drives him to the last desk) by direction, otherwise the idle art.
        // Seated at the last desk he is seen from behind, hips hidden by the pulled-out chair (C-03-MAIN-E07).
        String pose=switch(state){case "walk.down"->"pose.possessed_down";case "walk.up"->"pose.possessed_up";case "walk.left"->"pose.possessed_left";case "walk.right"->"pose.possessed_right";case SceneCatalog.SEATED->"pose.possessed_seated";default->"pose.possessed";};
        return animations.getOrDefault("hung/"+pose,animations.get("hung/pose.possessed"));
    }
    private static final String NGA_ENRAGED_LINE="C-02-MAIN-D07";
    /** Ending C: from "Thầy im đi!" (C-02-MAIN-D07) on, Nga is drawn as the demon (no walk-down art: it keeps the idle). */
    private Animation<TextureRegion> demonPose(String id,String state,StorySession session){
        if(!id.equals("nga")||session.state().requestedEnding()!=GameState.Ending.C)return null;
        String line=session.dialogue().isActive()?session.dialogue().getLine().getId():null;
        if(!session.schoolBurning()&&beatNumber(line,"C-02-MAIN-")<beatNumber(NGA_ENRAGED_LINE,"C-02-MAIN-"))return null;
        // The ghost glides, so standing turned sideways uses the same art as moving that way.
        String pose=switch(state){case "walk.up","idle.up"->"pose.demon_up";case "walk.left","idle.left"->"pose.demon_left";case "walk.right","idle.right"->"pose.demon_right";default->"pose.demon";};
        return animations.get("nga/"+pose);
    }
    public boolean ngaDemon(StorySession session){return demonPose("nga","idle.down",session)!=null;}
    /** The possessed thầy Hùng seated at the last desk, as one piece of art with the desk and chair (null when not shown). */
    private Animation<TextureRegion> seatedDeskArt(StorySession session){
        if(scene.backgroundRegion==null||possessedPose("hung",SceneCatalog.SEATED,session)==null||!hungSeated(session))return null;
        return animations.get("hung/pose.possessed_seated_desk");
    }
    /** Seated by the cue that walks him to the last desk, or by the stage placement that keeps him there (the escape). */
    private boolean hungSeated(StorySession session){
        if(poses.containsKey("hung"))return pose("hung").equals(SceneCatalog.SEATED);
        return SceneCatalog.SEATED.equals(catalog.npcPose(session.state(),"hung"))&&session.visibleNpcs().contains("hung");
    }
    private void drawSeatedDesk(Animation<TextureRegion> art,String name){
        var region=scene.backgroundRegion;float unitX=scene.width/region.width,unitY=scene.height/region.height;
        float x=(SEATED_DESK_SOURCE_X-region.x)*unitX,y=scene.height-(SEATED_DESK_SOURCE_Y+SEATED_DESK_SOURCE_SIZE-region.y)*unitY;
        float width=SEATED_DESK_SOURCE_SIZE*unitX,height=SEATED_DESK_SOURCE_SIZE*unitY;
        batch.draw(art.getKeyFrame(time,true),x,y,width,height);
        // His spiky crown starts 12 of the 57 art rows below the top.
        drawActorName(name,x+width/2,y+height*(1-12f/57f));
    }
    /** True when thầy Hùng's current pose (standing, seated or walking) is drawn with the possessed art. */
    public boolean hungPossessed(StorySession session){return possessedPose("hung",pose("hung"),session)!=null;}
    private String npcFacing(String id,StorySession session,Player player){
        if(!session.dialogue().isActive()||!id.equals(session.dialogue().getLine().getSpeakerId()))return "down";
        SceneCatalog.Point p=npcPoint(id,session);float dx=player.getX()-p.x,dy=player.getY()-p.y;return Math.abs(dx)>Math.abs(dy)?dx>0?"right":"left":dy>0?"up":"down";
    }
    /** A follower stepping along Linh's trail is drawn walking; standing still (or behind the door) stays idle. */
    private boolean followerWalking(String id,StorySession session){return session.followers().contains(id)&&trail.walking(id);}
    /** True while a follower has not yet come through the door behind Linh (not drawn). */
    public boolean followerArriving(String id){return trail.waiting(id);}
    /**
     * The group comes in through the door nearest Linh's spawn: their path starts on a free spot of its threshold
     * and goes around the furniture to where Linh appeared, so nobody crosses a desk on the way in.
     */
    private void seedDoorway(Player player){
        float fw=catalog.player().footWidth,fh=catalog.player().footHeight,px=player.getX(),py=player.getY(),best=Float.MAX_VALUE;
        SceneCatalog.ObjectDef door=null;
        for(SceneCatalog.ObjectDef o:scene.objects){
            if(!o.type.equals("DOOR"))continue;
            float d=Vector2.dst(o.x+o.width/2,o.y+o.height/2,px,py);
            if(d<best){best=d;door=o;}
        }
        List<float[]> route=new ArrayList<>();
        // A door far from the spawn is not the one Linh used; then the group simply starts where she did.
        Vector2 start=door==null||best>200?null:threshold(door,px,py,fw,fh);
        if(start!=null){
            StagePath.Standable free=(x,y)->catalog.canStand(scene,x,y,fw,fh);
            for(Vector2 v:StagePath.plan(free,scene.width,scene.height,start,new Vector2(px,py)))route.add(new float[]{v.x,v.y});
        }
        if(route.isEmpty())route.add(new float[]{px,py});
        trail.seed(route);
    }
    /** A follower handed back after a talk walks around the furniture to where Linh stands, then takes her path. */
    private void placeOffTrail(String id,float x,float y,Player player){
        float fw=catalog.player().footWidth,fh=catalog.player().footHeight;
        StagePath.Standable free=(px,py)->catalog.canStand(scene,px,py,fw,fh);
        List<float[]> route=new ArrayList<>();
        for(Vector2 v:StagePath.plan(free,scene.width,scene.height,new Vector2(x,y),new Vector2(player.getX(),player.getY())))route.add(new float[]{v.x,v.y});
        trail.place(id,x,y,route);
    }
    /** The free spot inside the doorway closest to its middle, stepping into the room until one is found. */
    private Vector2 threshold(SceneCatalog.ObjectDef door,float px,float py,float fw,float fh){
        boolean below=door.y<py;float centre=door.x+(door.width-fw)/2;
        for(float step=0;step<=60;step+=4){
            float y=below?door.y+door.height-fh+step:door.y-step;
            for(float dx=0;dx<=door.width/2;dx+=3)for(float x:new float[]{centre-dx,centre+dx})
                if(catalog.canStand(scene,x,y,fw,fh))return new Vector2(x,y);
        }
        return null;
    }
    /** An NPC's feet: on the escort trail while following Linh, else the placement slot. */
    private SceneCatalog.Point npcPoint(String id,StorySession session){
        if(!trail.has(id)||!session.followers().contains(id))return catalog.npcPosition(session.state(),id);
        SceneCatalog.Point p=new SceneCatalog.Point();p.x=trail.x(id);p.y=trail.y(id);return p;
    }
    private void updateFollowers(float delta,StorySession session,Player player){
        List<String> followers=session.followers();
        // Once the group is not following (a talk, a cutscene), they start from where they stand, never beside Linh.
        if(followers.isEmpty()){trail.reset();followersEnter=false;return;}
        for(String id:followers){
            if(trail.has(id))continue;
            if(followersEnter){if(!trail.seeded())seedDoorway(player);trail.enterBehind(id);}
            else{SceneCatalog.Point p=catalog.npcPosition(session.state(),id);placeOffTrail(id,p.x,p.y,player);}
        }
        trail.update(player.getX(),player.getY(),followers,delta);
    }
    private void drawEffects(StorySession session,Player player){
        float elapsed=time-effectTime;
        if("handoff".equals(effect))drawHandoff(session,player,elapsed);
        if(recording){Texture icon=textures.get(recordAsset);if(icon!=null)batch.draw(icon,420,scene.height-105,icon.getWidth(),icon.getHeight());font.setColor(Color.SALMON);UiFont.scale(font,.8f);font.draw(batch,content.text("UI-RECORD-ICON"),420,scene.height-70);UiFont.scale(font,1);}
        if("memory".equals(effect)){SceneCatalog.ObjectDef door=scene.object("door.hall"),desk=scene.object("lastdesk");Texture art=textures.get(effectAsset);for(int i=0;i<3;i++){float t=Math.min(1,Math.max(0,(elapsed-i*.2f)/2));float x=MathUtils.lerp(desk.x-i*42,door.x+i*12,t),y=MathUtils.lerp(desk.y-28,door.y+32,t);if(art!=null){batch.setColor(1,1,1,.25f*(1-t));batch.draw(art,x,y,art.getWidth(),art.getHeight());batch.setColor(Color.WHITE);}else drawBody(x,y,24,40,"",new Color(.6f,.7f,.8f,.25f*(1-t)),"down");}}
        if("camera".equals(effect)&&elapsed<.45f){Texture art=textures.get(effectAsset);if(art!=null)batch.draw(art,470,scene.height-120,art.getWidth(),art.getHeight());font.setColor(Color.WHITE);UiFont.scale(font,.8f);font.draw(batch,"Đã chụp",470,scene.height-95);UiFont.scale(font,1);}
    }
    private static String line(StorySession session) {
        return session.dialogue().isActive() ? session.dialogue().getLine().getId() : null;
    }
    /** C-04's background roll call, faded in and out as a caption under the objective card; text, no voice file yet. */
    private void drawEscapeVoice(){
        float t=time%ESCAPE_VOICE_PERIOD;
        float alpha=Math.min(1,Math.min(t,ESCAPE_VOICE_ON-t)/.5f);
        UiFont.scale(font,.78f);font.setColor(.95f,.82f,.78f,alpha);
        font.draw(batch,content.text("C-04-VOICE"),0,hudViewport.getWorldHeight()-118,hudViewport.getWorldWidth(),Align.center,false);
        UiFont.scale(font,1);font.setColor(Color.WHITE);
    }
    private boolean fireShown(StorySession session) {
        return !scene.fires.isEmpty() && session.fireVisible(RoomId.valueOf(scene.id));
    }
    private boolean fireGoingOut() { return "fireout".equals(effect); }
    /**
     * Starts the clock of the classroom fire. On the C-03 flare line it spreads from the door; a fire that is
     * already burning when Linh arrives (another room, a retry, a loaded save, the C2 hallway) is shown whole.
     */
    private void trackFireSpread(StorySession session,String line){
        if(!fireShown(session)){fireStart=Float.NaN;fireDelays=null;return;}
        if(!Float.isNaN(fireStart))return;
        fireStart=time;fireDelays=null;
        SceneCatalog.ObjectDef door=scene.objects.stream().filter(o->o.id.equals("door.hall")).findFirst().orElse(null);
        if(!StorySession.FIRE_FLARE.equals(line) || door==null)return;
        float ox=door.x+door.width/2,oy=door.y+door.height;
        fireDelays=new float[scene.fires.size()];
        for(int i=0;i<fireDelays.length;i++){
            SceneCatalog.Fire f=scene.fires.get(i);
            float jitter=SPREAD_JITTER*(.5f+.5f*MathUtils.sin(f.x*12.9898f+f.y*78.233f));
            fireDelays[i]=Vector2.dst(ox,oy,f.x,f.y)/SPREAD_SPEED+jitter;
        }
    }
    /** How far a flame has grown since it caught: 0 before, rising to 1. Always 1 when the fire is not spreading. */
    private float flameGrowth(int index){
        if(fireDelays==null||index>=fireDelays.length)return 1;
        float t=time-fireStart-fireDelays[index];
        return t<=0?0:Interpolation.pow2Out.apply(Math.min(1,t/FLAME_GROW_SECONDS));
    }
    /** How thick the room's glow and ceiling smoke are: rising from 0 while the fire spreads, else 1. */
    public float fireSpread(){
        if(fireDelays==null)return Float.isNaN(fireStart)?0:1;
        return Interpolation.pow2Out.apply(MathUtils.clamp((time-fireStart)/FIRE_BUILD_SECONDS,0,1));
    }
    /** The flame's remaining height and opacity: 1 while burning, falling during the fire-out cue, 0 once out. */
    private float flameStrength(int index) {
        SceneCatalog.Fire f=scene.fires.get(index);
        if(!f.stairs) return 1;
        if(!fireGoingOut()) return stairsFireOut?0:1;
        float elapsed=time-effectTime-index*FLAME_OUT_STAGGER;
        return 1-Interpolation.pow2In.apply(MathUtils.clamp(elapsed/FLAME_OUT_SECONDS,0,1));
    }
    /** How much of a flame's own smoke is left; a put-out stairs flame's smoke outlasts it, then clears. */
    private float smokeLeft(SceneCatalog.Fire f) {
        if(!f.stairs) return 1;
        if(!fireGoingOut()) return stairsFireOut?0:1;
        return 1-MathUtils.clamp((time-effectTime)/SMOKE_OUT_SECONDS,0,1);
    }
    private boolean bigFire(SceneCatalog.Fire f) { return fireAnimations.get(f.asset).getKeyFrames()[0].getRegionWidth()*f.scale>=BIG_FIRE_WIDTH; }
    /**
     * Dark puffs rise and drift from every flame, over actors like real smoke. Each puff's place comes from
     * time alone (a looping phase), so nothing is allocated or stored per frame.
     */
    private void drawFireSmoke() {
        for(int i=0;i<scene.fires.size();i++) {
            SceneCatalog.Fire f=scene.fires.get(i);
            float grow=flameGrowth(i),left=smokeLeft(f)*grow;
            if(left<=0) continue;
            boolean big=bigFire(f);
            int puffs=big?SMOKE_PUFFS*3:SMOKE_PUFFS;
            float flameHeight=fireAnimations.get(f.asset).getKeyFrames()[0].getRegionHeight()*f.scale;
            // Puffs leave from the upper half of the flame, so they stay inside a 480-high frame.
            float flameTop=f.y+flameHeight*.45f*Math.max(.35f,flameStrength(i)*grow);
            float rise=big?180:90,seed=f.x*.37f;
            for(int k=0;k<puffs;k++) {
                float t=(time*(big?.16f:.22f)+k/(float)puffs+seed)%1f;
                float x=f.x+MathUtils.sin(seed+k*2.1f)*(big?60:10)+MathUtils.sin(time*.8f+k+seed)*10*t+26*t;
                float y=flameTop-14+rise*t;
                float size=(big?58:26)*(.7f+1.5f*t);
                float alpha=.55f*MathUtils.sin(MathUtils.PI*t)*left;
                if(alpha<=.01f) continue;
                batch.setColor(.2f,.17f,.16f,alpha);
                batch.draw(smokePuffs[(k+i)%smokePuffs.length],x-size/2,y-size/2,size,size);
            }
        }
        drawCeilingSmoke();
        batch.setColor(Color.WHITE);
    }
    /**
     * Thick black smoke rolling slowly under the ceiling: three overlapping rows of large dark puffs drift
     * sideways; the solid part of the layer is the gradient drawn in drawFireGlow.
     */
    private void drawCeilingSmoke() {
        float span=scene.width+240;
        for(int k=0;k<CEILING_PUFFS;k++) {
            int row=k%3;
            float t=(time*(.010f+.004f*row)+k/(float)CEILING_PUFFS)%1f;
            float x=t*span-120;
            float y=CEILING_SMOKE_BOTTOM+40+row*34+MathUtils.sin(time*.45f+k*1.3f)*8;
            float size=110+36*MathUtils.sin(k*2.7f);
            batch.setColor(.07f,.06f,.06f,(.62f+.12f*row)*fireSpread());
            batch.draw(smokePuffs[k%smokePuffs.length],x-size/2,y-size/2,size,size);
        }
    }
    /** A warm cast over the burning hallway; the pulse is slow (several seconds), never a flicker. */
    private void drawFireGlow() {
        batch.end();
        Gdx.gl.glEnable(GL20.GL_BLEND);Gdx.gl.glBlendFuncSeparate(GL20.GL_SRC_ALPHA,GL20.GL_ONE_MINUS_SRC_ALPHA,GL20.GL_ONE,GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        float pulse=.5f+.5f*MathUtils.sin(time*1.1f),build=fireSpread();
        shapes.setColor(.95f,.38f,.08f,(.15f+.05f*pulse)*build);shapes.rect(0,0,scene.width,scene.height);
        // Dense black smoke fills the top of the hallway and thins towards the doors.
        smokeClear.set(.05f,.04f,.04f,0);smokeMid.set(.05f,.04f,.04f,.7f*build);smokeTop.set(.04f,.03f,.03f,.93f*build);
        shapes.rect(0,CEILING_SMOKE_BOTTOM,scene.width,CEILING_SMOKE_DENSE-CEILING_SMOKE_BOTTOM,smokeClear,smokeClear,smokeMid,smokeMid);
        shapes.rect(0,CEILING_SMOKE_DENSE,scene.width,scene.height-CEILING_SMOKE_DENSE,smokeMid,smokeMid,smokeTop,smokeTop);
        // Embers float up from each flame and die out on the way; they stop with the flames.
        for(int i=0;i<scene.fires.size();i++) {
            SceneCatalog.Fire f=scene.fires.get(i);
            float strength=flameStrength(i)*flameGrowth(i);
            if(strength<=0) continue;
            boolean big=bigFire(f);
            int embers=big?EMBERS*4:EMBERS;
            float seed=f.x*.53f,spread=big?110:18,rise=big?260:110;
            for(int k=0;k<embers;k++) {
                float t=(time*(.35f+.07f*(k%3))+k/(float)embers+seed)%1f;
                float x=f.x+MathUtils.sin(seed+k*1.7f)*spread+MathUtils.sin(time*3+k)*5;
                float y=f.y+20+rise*t;
                shapes.setColor(1,.55f+.35f*(1-t),.18f,(1-t)*.85f*strength);
                shapes.rect(x,y,2,2);
            }
        }
        shapes.end();
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA,GL20.GL_ONE_MINUS_SRC_ALPHA);
        batch.begin();
    }
    /**
     * C1-04 faint: the frame darkens to black and stays black through the move to the hallway.
     * C2-01 wake: black opens slowly, leaving darkened edges for the rest of the scene.
     */
    private void drawFaint(boolean waking){
        float elapsed=time-effectTime;
        float dark=waking?1-MathUtils.clamp(elapsed/WAKE_SECONDS,0,1):MathUtils.clamp(elapsed/FAINT_SECONDS,0,1);
        float edge=waking?1-.5f*MathUtils.clamp(elapsed/WAKE_SECONDS,0,1):dark;
        float w=hudViewport.getWorldWidth(),h=hudViewport.getWorldHeight();
        Gdx.gl.glEnable(GL20.GL_BLEND);Gdx.gl.glBlendFuncSeparate(GL20.GL_SRC_ALPHA,GL20.GL_ONE_MINUS_SRC_ALPHA,GL20.GL_ONE,GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.setProjectionMatrix(hudViewport.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0,0,0,VIGNETTE_ALPHA*edge*1.6f);
        for(int i=1;i<=VIGNETTE_STEPS;i++){
            float band=VIGNETTE_STEP*i;
            shapes.rect(0,0,w,band);shapes.rect(0,h-band,w,band);
            shapes.rect(0,band,band,h-2*band);shapes.rect(w-band,band,band,h-2*band);
        }
        if(dark>0){shapes.setColor(0,0,0,dark);shapes.rect(0,0,w,h);}
        shapes.end();
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA,GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.setProjectionMatrix(camera.combined);
    }
    /**
     * A-02 hand-off at hand height: the cabinet key passes from Linh to bà Năm, then her gate record and
     * report pass to Linh. Both settle and fade, so nothing lingers over the photo that follows.
     */
    private void drawHandoff(StorySession session,Player player,float elapsed){
        if(!session.visibleNpcs().contains("nam"))return;
        SceneCatalog.Point linh=actorPosition("linh",session,player),nam=actorPosition("nam",session,player);
        float linhX=linh.x+catalog.player().footWidth/2,namX=nam.x+catalog.npc("nam").footWidth/2;
        float linhY=linh.y+HANDOFF_HAND_HEIGHT,namY=nam.y+HANDOFF_HAND_HEIGHT;
        float keyT=Interpolation.smooth.apply(MathUtils.clamp(elapsed/HANDOFF_MOVE_SECONDS,0,1));
        float keyAlpha=1-MathUtils.clamp((elapsed-HANDOFF_MOVE_SECONDS-HANDOFF_HOLD_SECONDS)/HANDOFF_FADE_SECONDS,0,1);
        float paperStart=elapsed-HANDOFF_PAPER_DELAY;
        float paperT=Interpolation.smooth.apply(MathUtils.clamp(paperStart/HANDOFF_MOVE_SECONDS,0,1));
        float paperAlpha=paperStart<0?0:1-MathUtils.clamp((paperStart-HANDOFF_MOVE_SECONDS-HANDOFF_HOLD_SECONDS)/HANDOFF_FADE_SECONDS,0,1);
        Texture papers=textures.get(effectAsset);
        if(papers!=null&&paperAlpha>0){
            float width=HANDOFF_PAPER_WIDTH,height=width*papers.getHeight()/papers.getWidth();
            float x=MathUtils.lerp(namX,linhX,paperT)-width/2,y=MathUtils.lerp(namY,linhY,paperT)+2;
            batch.setColor(1,1,1,paperAlpha);batch.draw(papers,x,y,width,height);batch.setColor(Color.WHITE);
        }
        if(keyAlpha<=0)return;
        // Bow centre; the tag hangs left and the bit points right, so the whole key is centred on the hand.
        float x=MathUtils.lerp(linhX,namX,keyT)-3,y=MathUtils.lerp(linhY,namY,keyT)+6;
        batch.end();Gdx.gl.glEnable(GL20.GL_BLEND);Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA,GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(KEY_HOLE.r,KEY_HOLE.g,KEY_HOLE.b,keyAlpha*.6f);shapes.rect(x-11,y-5,23,10);
        shapes.setColor(KEY_TAG.r,KEY_TAG.g,KEY_TAG.b,keyAlpha);shapes.rect(x-10,y-4,6,8);
        shapes.setColor(KEY_BRASS.r,KEY_BRASS.g,KEY_BRASS.b,keyAlpha);
        shapes.circle(x,y,4.4f,14);shapes.rect(x+3,y-1.1f,8,2.2f);shapes.rect(x+7,y-4,1.8f,3);shapes.rect(x+9.4f,y-4,1.8f,3);
        shapes.setColor(KEY_HOLE.r,KEY_HOLE.g,KEY_HOLE.b,keyAlpha);shapes.circle(x,y,1.7f,10);
        shapes.end();batch.begin();
    }
    private void drawBody(float x,float y,float width,float height,String name,Color color,String facing) {
        // Geometry only: no generated substitute game artwork.
        batch.end();Gdx.gl.glEnable(GL20.GL_BLEND);Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA,GL20.GL_ONE_MINUS_SRC_ALPHA);shapes.begin(ShapeRenderer.ShapeType.Filled);shapes.setColor(color);shapes.rect(x,y,width,height);
        shapes.setColor(1,1,1,color.a);float cx=x+width/2,cy=y+height/2;switch(facing){case "up"->shapes.rect(cx-2,y+height-5,4,4);case "down"->shapes.rect(cx-2,y+1,4,4);case "left"->shapes.rect(x-6,cy,4,4);default->shapes.rect(x+width-10,cy,4,4);}shapes.end();batch.begin();
        drawActorName(name,x+width/2,y+height);
    }
    private void drawActorName(String name,float centerX,float topY) {
        if(name.isEmpty())return;
        font.setColor(Color.WHITE);
        UiFont.scale(font, .76f);
        GlyphLayout measured=new GlyphLayout(font,name);
        // A dark offset copy keeps white names readable over light sprites and floors.
        font.setColor(0,0,0,.75f);
        font.draw(batch,name,centerX-measured.width/2+1,topY+13);
        font.setColor(Color.WHITE);
        font.draw(batch,name,centerX-measured.width/2,topY+14);
        UiFont.scale(font, 1);
    }
    private int screenWidth = 640, screenHeight = 480;
    public void resize(int width,int height){if(width>0&&height>0){screenWidth=width;screenHeight=height;viewport.update(width,height,true);hudViewport.update(width,height,true);}}
    @Override public void dispose(){if(renderer!=null)renderer.dispose();for(TiledMap cached:mapCache.values())cached.dispose();mapCache.clear();batch.dispose();shapes.dispose();if(objectiveHud!=null)objectiveHud.dispose();}
}
