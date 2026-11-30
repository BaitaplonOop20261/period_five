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
import com.room304.ui.UiFont;
import java.util.*;
import static com.room304.story.GameState.*;

/** Asset-independent geometry and fallback presentation. TMX replaces geometry without replacing routing. */
public final class StoryWorldView implements Disposable {
    public static final String OPEN_REGISTER_ART = "document.register_open";
    private static final float INTERACTION_MARK_HEIGHT = 18f;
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
    private Animation<TextureRegion> interactionMarkAnimation;
    private final Map<String,Animation<TextureRegion>> animations=new HashMap<>();
    private final Map<String,Texture> textures=new HashMap<>();
    private SceneCatalog.Scene scene;
    private TiledMap map;
    private final java.util.Map<RoomId,TiledMap> mapCache=new EnumMap<>(RoomId.class);
    private OrthogonalTiledMapRenderer renderer;
    private List<Wall> walls=List.of();
    private float time,effectTime;
    private final StoryVisuals visuals;
    private final Map<String,StoryVisuals.Actor> poses=new HashMap<>();
    private final Map<String,Float> poseTimes=new HashMap<>();
    private String visualBlock,lastVisualLine,effect,effectAsset,recordAsset,chairAsset;
    private boolean recording,chairShift;
    private float ngaFocus;
    private static final float NGA_FOCUS_ZOOM=.68f;
    public StoryWorldView(GameAssets assets,SceneCatalog catalog,StoryContent content,BitmapFont font) {
        this.assets=assets;this.catalog=catalog;this.content=content;this.font=font;
        try{objectiveHud=new ObjectiveHud();
        visuals=StoryVisuals.load(Gdx.files.internal(assets.catalog().path("story.visuals")),assets.catalog(),content,catalog);
        interactionMarkAnimation=assets.animation("ui.interaction");
        for(var a:catalog.player().animations.entrySet()){Animation<TextureRegion> animation=assets.animation(a.getValue(),catalog.player().mirrorWalkLeft && a.getKey().equals("walk.left"));if(animation!=null)animations.put("linh/"+a.getKey(),animation);}
        for(String npc:catalog.npcIds()) for(var a:catalog.npc(npc).animations.entrySet()) {
            Animation<TextureRegion> animation=assets.animation(a.getValue());if(animation!=null) animations.put(npc+"/"+a.getKey(),animation);
        }}catch(RuntimeException e){dispose();throw e;}
    }
    public SceneCatalog.Scene scene() { return scene; }
    public StoryVisuals visuals(){return visuals;}
    private Texture texture(String id){if(id==null)return null;if(!textures.containsKey(id))textures.put(id,assets.texture(id));return textures.get(id);}
    public boolean recording(){return recording;}
    public String pose(String id){StoryVisuals.Actor a=poses.get(id);return a==null?"idle.down":a.pose();}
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
            if(candidate.backgroundRegion!=null){
                var region=candidate.backgroundRegion;List<String> backgrounds=new ArrayList<>(candidate.backgrounds.values());backgrounds.add(candidate.background);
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
        walls=scene.collisions.stream().map(b->new Wall(b.x,b.y,b.width,b.height)).toList();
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
        time+=delta;updateVisuals(session);
        // Roll-call close-up: ease toward Nga while she is shown, ease back once she disappears.
        float focusTarget=ngaRollCallVisible(session)?1f:0f;
        float focusStep=Math.max(0,delta)*(focusTarget>ngaFocus?.55f:.6f);
        ngaFocus=focusTarget>ngaFocus?Math.min(focusTarget,ngaFocus+focusStep):Math.max(focusTarget,ngaFocus-focusStep);
        List<RoomInteractionSystem.Target> targets=new ArrayList<>();
        for(SceneCatalog.ObjectDef o:scene.objects) if(session.available(o)) targets.add(RoomInteractionSystem.Target.logical(o.id,o.type.equals("DOOR")?RoomInteractionSystem.Kind.DOOR:RoomInteractionSystem.Kind.PROP,o.interactionBounds(),feet->(o.usableFrom==null||o.usableFrom.bounds().contains(feet))&&inRange(feet,o.interactionBounds(),o.range,player.facing())));
        for(String id:session.visibleNpcs()) if(!id.equals("nga") && (catalog.npc(id).requiredEvent==null||session.state().reached(Event.valueOf(catalog.npc(id).requiredEvent)))) {
            SceneCatalog.Point p=catalog.npcPosition(session.state(),id);Rectangle feet=new Rectangle(p.x,p.y,catalog.npc(id).footWidth,catalog.npc(id).footHeight);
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
        for(String id:session.visibleNpcs()) if(!id.equals("nga")) {SceneCatalog.Point p=catalog.npcPosition(session.state(),id);result.add(new Wall(p.x,p.y,catalog.npc(id).footWidth,catalog.npc(id).footHeight));}
        return result;
    }
    public void render(StorySession session,Player player,boolean interactionsEnabled) {
        boolean hallway = session.state().room() == RoomId.HALLWAY;
        float viewWidth = scene.followCamera ? 480 : scene.width;
        float viewHeight = scene.followCamera ? 360 : scene.height;
        if (session.state().room() == RoomId.ROOM_304) {
            float aspect = (float) screenWidth / screenHeight;
            viewWidth = Math.min(scene.width, viewHeight * aspect);
            viewHeight = viewWidth / aspect;
        } else if (hallway || session.state().room() == RoomId.GROUND_FLOOR) {
            viewHeight = scene.height;
            viewWidth = Math.min(scene.width, viewHeight * screenWidth / screenHeight);
        }
        camera.zoom = 1f;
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
        applyNgaFocus(session, player, viewWidth, viewHeight);
        shapes.setProjectionMatrix(camera.combined);batch.setProjectionMatrix(camera.combined);
        boolean cold=session.state().phenomenon()==Phenomenon.ACTIVE || (session.block()!=null && session.block().startsWith("C1-04-HAUNT"));
        shapes.begin(ShapeRenderer.ShapeType.Filled);shapes.setColor(cold?new Color(.08f,.12f,.16f,1):new Color(.18f,.17f,.13f,1));shapes.rect(0,0,scene.width,scene.height);
        shapes.setColor(.09f,.09f,.10f,1);for(SceneCatalog.Box b:scene.collisions) shapes.rect(b.x,b.y,b.width,b.height);
        for(SceneCatalog.ObjectDef o:scene.objects) {shapes.setColor(o.type.equals("DOOR")?.28f:.30f,.28f,.22f,1);shapes.rect(o.x,o.y,o.width,o.height);}
        shapes.end();
        if(renderer!=null){renderer.setView(camera);renderer.render();}
        batch.begin();Texture bg=textures.get(scene.backgrounds.getOrDefault(session.state().phenomenon().name(),scene.background));
        String line = session.dialogue().isActive() ? session.dialogue().getLine().getId() : null;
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
        if (hallway && session.state().reached(Event.CHALK_MARK)) {
            batch.end();
            shapes.begin(ShapeRenderer.ShapeType.Filled);
            shapes.setColor(.94f, .91f, .78f, 1);
            float x = scene.object(session.state().reached(Event.MARK_RIGHT) ? "chalk.right" : "chalk.left").x + 5;
            shapes.rectLine(x, 316, x+8, 321, 2);
            shapes.rectLine(x, 311, x+3, 313, 2);
            shapes.rectLine(x+5, 314, x+8, 316, 2);
            if (session.state().reached(Event.DUC_MET)) {
                var rail = scene.object("rail.trace");
                shapes.setColor(session.state().reached(Event.GUARD_DOOR_REVEALED) ? Color.WHITE : Color.LIGHT_GRAY);
                shapes.rectLine(rail.x, rail.y+35, rail.x+12, rail.y+22, 1.5f);
                if (session.state().reached(Event.GUARD_DOOR_REVEALED))
                    shapes.rectLine(rail.x+12, rail.y+22, rail.x+28, rail.y+4, 1.5f);
            }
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
                    if(book!=null) batch.draw(book,o.x+o.width*.14f,o.y+o.height*.42f,16,8);
                }
            };
            if(o.depthSortY==null) draw.run();
            else depthDraws.add(new DepthDraw(o.depthSortY,draw));
        }
        List<String> actors=new ArrayList<>(session.visibleNpcs());actors.add("linh");for(String id:poses.keySet())if(!actors.contains(id))actors.add(id);actors.removeIf(id->poses.containsKey(id)&&poses.get(id).hidden());actors.sort(Comparator.comparingDouble(id->-actorPosition(id,session,player).y));
        if(scene.id.equals("ROOM_304")&&(chairShift||session.state().knows(Clue.ALTERED_REGISTER))){
            var desk=scene.object("lastdesk");
            Texture chair=textures.get(chairAsset==null?"prop.chair":chairAsset);
            if(chair!=null) {
                float x=desk.x+(desk.width-chair.getWidth())/2f,y=desk.y+4;
                depthDraws.add(new DepthDraw(y,()->batch.draw(chair,x,y)));
            }
        }
        for(String actor:actors) {
            depthDraws.add(new DepthDraw(actorPosition(actor,session,player).y,()->drawActor(actor,session,player)));
        }
        depthDraws.sort(Comparator.comparingDouble(draw->-draw.y()));
        for(DepthDraw draw:depthDraws)draw.draw().run();
        drawEffects(session);
        font.setColor(Color.LIGHT_GRAY);
        UiFont.scale(font, .74f);
        String selected=target();
        if(selected!=null && interactionsEnabled && session.exploring() && selector.getActiveTarget().getKind()!=RoomInteractionSystem.Kind.NPC) {
            SceneCatalog.ObjectDef object=scene.objects.stream().filter(o->o.id.equals(selected)).findFirst().orElse(null);
            Rectangle b=object==null?selector.getActiveTarget().getBounds():object.bounds();
            String label=object==null?catalog.npc(selected).name:(object.name==null?object.id:object.name);
            GlyphLayout measured=new GlyphLayout(font,label);font.setColor(Color.YELLOW);
            font.draw(batch,label,Math.max(8,Math.min(b.x+(b.width-measured.width)/2,scene.width-8-measured.width)),Math.min(scene.height-60,b.y+b.height+18));
        }
        if(interactionsEnabled && session.exploring()) drawInteractionMark(session,player);
        batch.end();hudViewport.apply();batch.setProjectionMatrix(hudViewport.getCamera().combined);batch.begin();
        if("phone".equals(effect) && ("C-02-MAIN-E11".equals(line) || "C-02-MAIN-TXT12".equals(line) || "C-02-MAIN-TXT13".equals(line))) {
            Texture phone=textures.get(effectAsset);
            if(phone!=null) {
                float scale=Math.min(180f/phone.getWidth(),245f/phone.getHeight());
                float width=phone.getWidth()*scale;
                batch.draw(phone,320-width/2,175,width,phone.getHeight()*scale);
            }
        }
        if(!session.overlay().equals("NONE")){font.setColor(session.overlay().equals("CLEAR_LINH")?Color.WHITE:Color.GRAY);font.draw(batch,session.overlay().equals("CLEAR_LINH")?"33. Linh":"Linh",260,390);}
        if(session.exploring()) {
            if (interactionsEnabled) {
                objectiveHud.draw(batch, font, hudViewport.getWorldHeight(), scene.name, session.objective());
            }
            if (!hallway && session.state().room() != RoomId.GROUND_FLOOR) {
                font.setColor(Color.WHITE);
                UiFont.scale(font, .72f);
                font.draw(batch,"WASD / phím hướng · E tương tác · N ghi chú · Esc tạm dừng",16,24);
            }
        }
        UiFont.scale(font, 1);
        batch.end();
    }
    private void drawInteractionMark(StorySession session,Player player) {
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
        float y=MathUtils.clamp(bottom,visibleBounds.y+4,visibleBounds.y+visibleBounds.height-height-4);
        batch.setColor(Color.WHITE);batch.draw(frame,x,y,width,height);
    }
    private void updateVisuals(StorySession session){
        if(!Objects.equals(visualBlock,session.block())){poses.clear();poseTimes.clear();recording=false;effect=effectAsset=recordAsset=null;lastVisualLine=null;visualBlock=session.block();}
        String line=session.dialogue().isActive()?session.dialogue().getLine().getId():null;
        if(Objects.equals(line,lastVisualLine))return;lastVisualLine=line;
        StoryVisuals.Cue cue=visuals.cue(line);if(cue==null)return;
        if(cue.clear()){poses.clear();poseTimes.clear();recording=false;effect=effectAsset=null;}
        for(StoryVisuals.Actor actor:cue.actors()){poses.put(actor.id(),actor);poseTimes.put(actor.id(),time);}
        if(cue.effect()!=null){effect=cue.effect();effectAsset=cue.asset();effectTime=time;if(effect.equals("record")){recording=true;recordAsset=cue.asset();}if(effect.equals("chair")){chairShift=true;chairAsset=cue.asset();}}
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
                state.book()==BookLocation.FINAL_TABLE||beatNumber(line,"C6-01-GATHER-")>=4?"final":state.book()!=BookLocation.TABLE_304?"empty":
                line!=null && line.startsWith("C1-04-READ-")?"open":"normal";
            case "cabinet"->"C3-02-MAIN-E02".equals(line)||"C3-04-CONFIRM-E01".equals(line)||"B-01-LOCK-E02".equals(line)
                ||!state.cabinetLocked()?"open":"locked";
            case "crate"->state.has(Item.CASSETTE)||"C4-02-TAKE-E01".equals(line)?"open":"closed";
            case "player"->state.batteryLocation()==BatteryLocation.PLAYER?
                (state.tapeLocation()==TapeLocation.PLAYER && cassettePlaying(line)?"playing":"powered"):
                state.tapeLocation()==TapeLocation.PLAYER||state.reached(Event.RECORDER_CHECKED)?"open":"empty";
            case "evidence"->state.knows(Clue.SIGNED_ADDENDUM)||line!=null && line.startsWith("C5-05-FULL-T08")?"final":"normal";
            case "gate"->state.phenomenon()==Phenomenon.ACTIVE?"closed":"open";
            default->"normal";
        };
    }
    private static boolean cassettePlaying(String line) {
        // Playback begins with the installation cue and ends at the tape-stop cue.
        int beat=beatNumber(line,"C4-05-MAIN-");
        return beat>=1 && beat<13;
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
    private SceneCatalog.Point anchor(String id,float footWidth){
        if(id.startsWith("npc:"))return scene.npcSlots.get(id.substring(4));
        SceneCatalog.ObjectDef o=scene.object(id);SceneCatalog.Point p=new SceneCatalog.Point();p.x=o.x+(o.width-footWidth)/2;p.y=o.y-12;return p;
    }
    public SceneCatalog.Point actorPosition(String id,StorySession session,Player player){
        SceneCatalog.Point p=new SceneCatalog.Point();if(id.equals("linh")){p.x=player.getX();p.y=player.getY();}else{SceneCatalog.Point slot=catalog.npcPosition(session.state(),id);p.x=slot.x;p.y=slot.y;}
        StoryVisuals.Actor a=poses.get(id);if(a==null)return p;float fw=id.equals("linh")?catalog.player().footWidth:catalog.npc(id).footWidth;
        if(a.anchor()!=null){SceneCatalog.Point start=anchor(a.anchor(),fw);p.x=start.x;p.y=start.y;}p.x+=a.dx();p.y+=a.dy();
        if(a.to()!=null){SceneCatalog.Point end=anchor(a.to(),fw);float t=Math.min(1,(time-poseTimes.get(id))/a.seconds());p.x=MathUtils.lerp(p.x,end.x,t);p.y=MathUtils.lerp(p.y,end.y,t);}
        return p;
    }
    /** True while Nga is visibly shown during a roll-call scene (call → answer → leaving). */
    private boolean ngaRollCallVisible(StorySession session){
        String block=session.block();
        if(block==null || scene==null || !scene.id.equals("ROOM_304")) return false;
        boolean rollCall=block.startsWith("C1-04-HAUNT")||block.startsWith("C6-01")||block.startsWith("A-01")
            ||block.equals("FINAL")||block.equals("CONFIRM-C");
        if(!rollCall) return false;
        StoryVisuals.Actor a=poses.get("nga");
        if(a!=null) return !a.hidden() && a.alpha()>0.01f;
        return session.visibleNpcs().contains("nga");
    }
    private void applyNgaFocus(StorySession session,Player player,float viewWidth,float viewHeight){
        camera.zoom=1f;
        if(!scene.id.equals("ROOM_304")) ngaFocus=0f;
        if(ngaFocus<=0f){camera.update();return;}
        float t=ngaFocus*ngaFocus*(3-2*ngaFocus); // smoothstep
        var npc=catalog.npc("nga");
        SceneCatalog.Point p=actorPosition("nga",session,player);
        float scale=actorScale();
        float spriteHeight=npc.canvasHeight*npc.scale*scale;
        float cx=p.x+npc.footWidth/2f;
        float cy=p.y+spriteHeight*(.5f-npc.anchorY);
        float zoom=MathUtils.lerp(1f,NGA_FOCUS_ZOOM,t);
        float halfW=viewWidth*zoom/2f,halfH=viewHeight*zoom/2f;
        // Keep Nga in the upper part of the frame so the dialogue box does not cover her.
        float targetY=cy-viewHeight*zoom*.14f;
        float tx=scene.width<=halfW*2?scene.width/2f:MathUtils.clamp(cx,halfW,scene.width-halfW);
        float ty=scene.height<=halfH*2?scene.height/2f:MathUtils.clamp(targetY,halfH,scene.height-halfH);
        camera.zoom=zoom;
        camera.position.set(MathUtils.lerp(camera.position.x,tx,t),MathUtils.lerp(camera.position.y,ty,t),0);
        camera.update();
    }
    private float actorScale() { return scene.id.equals("HALLWAY") || scene.id.equals("GROUND_FLOOR") ? 1.5f : 1f; }
    private void drawActor(String id,StorySession session,Player player){
        boolean bookPose=id.equals("linh")&&!poses.containsKey(id)&&!player.isMoving()&&session.state().book()==BookLocation.CARRIED&&animations.containsKey("linh/pose.book");
        if(id.equals("linh")&&!poses.containsKey(id)&&player.hasSprite()&&!bookPose){player.render(batch,actorScale());drawActorName("Linh",player.getX()+player.getBounds().width/2,player.getY()+player.getSpriteHeight()*actorScale()*(1-catalog.player().anchorY));return;}
        SceneCatalog.Point p=actorPosition(id,session,player);StoryVisuals.Actor a=poses.get(id);
        String state=a==null?(id.equals("linh")?bookPose?"pose.book":(player.isMoving()?"walk.":"idle.")+player.facing():"idle."+npcFacing(id,session,player)):a.pose();
        float width,height,fw,ax,ay;String name;if(id.equals("linh")){var n=catalog.player();width=n.canvasWidth*n.scale;height=n.canvasHeight*n.scale;fw=n.footWidth;ax=n.anchorX;ay=n.anchorY;name="Linh";}else{var n=catalog.npc(id);width=n.canvasWidth*n.scale;height=n.canvasHeight*n.scale;fw=n.footWidth;ax=n.anchorX;ay=n.anchorY;name=n.name;}
        width*=actorScale(); height*=actorScale();
        float alpha=a==null?(id.equals("nga")?.5f:1):a.alpha();Animation<TextureRegion> anim=animations.get(id+"/"+state);
        String facing=state.substring(state.lastIndexOf('.')+1);if(!Set.of("up","down","left","right").contains(facing))facing="down";
        if(anim==null)anim=animations.get(id+"/idle."+facing);if(anim==null)anim=animations.get(id+"/idle.down");
        if(anim!=null){batch.setColor(1,1,1,alpha);batch.draw(anim.getKeyFrame(a==null?time:time-poseTimes.get(id),!state.startsWith("pose.")),p.x+fw/2-width*ax,p.y-height*ay,width,height);batch.setColor(Color.WHITE);drawActorName(name,p.x+fw/2+width*(.5f-ax),p.y+height*(1-ay));}
        else{Color color=id.equals("linh")?new Color(.38f,.72f,.83f,alpha):id.equals("nga")?new Color(.6f,.7f,.8f,alpha):new Color(.74f,.60f,.38f,alpha);if(state.equals("pose.seated"))height*=.65f;drawBody(p.x+fw/2-width*ax,p.y-height*ay,width,height,name,color,facing);}
    }
    private String npcFacing(String id,StorySession session,Player player){
        if(!session.dialogue().isActive()||!id.equals(session.dialogue().getLine().getSpeakerId()))return "down";
        SceneCatalog.Point p=catalog.npcPosition(session.state(),id);float dx=player.getX()-p.x,dy=player.getY()-p.y;return Math.abs(dx)>Math.abs(dy)?dx>0?"right":"left":dy>0?"up":"down";
    }
    private void drawEffects(StorySession session){
        float elapsed=time-effectTime;
        if(recording){Texture icon=textures.get(recordAsset);if(icon!=null)batch.draw(icon,420,scene.height-105,icon.getWidth(),icon.getHeight());font.setColor(Color.SALMON);UiFont.scale(font,.8f);font.draw(batch,content.text("UI-RECORD-ICON"),420,scene.height-70);UiFont.scale(font,1);}
        if("memory".equals(effect)){SceneCatalog.ObjectDef door=scene.object("door.hall"),desk=scene.object("lastdesk");Texture art=textures.get(effectAsset);for(int i=0;i<3;i++){float t=Math.min(1,Math.max(0,(elapsed-i*.2f)/2));float x=MathUtils.lerp(desk.x-i*42,door.x+i*12,t),y=MathUtils.lerp(desk.y-28,door.y+32,t);if(art!=null){batch.setColor(1,1,1,.25f*(1-t));batch.draw(art,x,y,art.getWidth(),art.getHeight());batch.setColor(Color.WHITE);}else drawBody(x,y,24,40,"",new Color(.6f,.7f,.8f,.25f*(1-t)),"down");}}
        if("camera".equals(effect)&&elapsed<.45f){Texture art=textures.get(effectAsset);if(art!=null)batch.draw(art,470,scene.height-120,art.getWidth(),art.getHeight());font.setColor(Color.WHITE);UiFont.scale(font,.8f);font.draw(batch,"Đã chụp",470,scene.height-95);UiFont.scale(font,1);}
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
        font.draw(batch,name,centerX-measured.width/2,topY+14);
        UiFont.scale(font, 1);
    }
    private int screenWidth = 640, screenHeight = 480;
    public void resize(int width,int height){if(width>0&&height>0){screenWidth=width;screenHeight=height;viewport.update(width,height,true);hudViewport.update(width,height,true);}}
    @Override public void dispose(){if(renderer!=null)renderer.dispose();for(TiledMap cached:mapCache.values())cached.dispose();mapCache.clear();batch.dispose();shapes.dispose();if(objectiveHud!=null)objectiveHud.dispose();}
}
