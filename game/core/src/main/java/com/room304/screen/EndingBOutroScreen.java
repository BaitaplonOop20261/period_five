package com.room304.screen;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.room304.assets.GameAssets;
import com.room304.story.StoryContent;
import com.room304.world.*;
import java.util.List;
import java.util.Set;
import com.room304.story.GameState.Clue;

/** A short, non-saveable epilogue after B has been recorded. Owns only presentation resources. */
public final class EndingBOutroScreen extends ScreenAdapter {
    private final FitViewport viewport = new FitViewport(960,540);
    private final SpriteBatch batch = new SpriteBatch();
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final UiPanel panel;
    private final UiPanel storyPanel;
    private final StoryContent content;
    private final List<String> conversation;
    private final String notes;
    private int conversationIndex;
    private boolean talking=true, readingNotes, notesClosed;
    private final StoryInput input = new StoryInput();
    private final Player player;
    private final Texture hall;
    private final TextureRegion school;
    private final String title;
    private final Runnable complete;
    private boolean paused, departed, completed;
    private float elapsed;

    public EndingBOutroScreen(GameAssets assets, StoryContent content, SceneCatalog catalog, Set<Clue> clues, Runnable complete) {
        this.complete=complete;
        this.content=content;
        panel=new UiPanel(assets,true);
        storyPanel=new UiPanel(assets,true);
        conversation=clues.contains(Clue.SIGNED_ADDENDUM)
            ? List.of("B-OUTRO-FULL-DUC","B-OUTRO-FULL-LINH")
            : List.of("B-01-EARLY-D02","B-01-EARLY-D03");
        notes=notes(content,clues);
        hall=assets.texture("map.story.ground_floor");
        Texture menu=assets.texture("background.menu");
        // The right-hand part of the existing school illustration excludes the lobby logo.
        school=new TextureRegion(menu,menu.getWidth()*2/5,0,menu.getWidth()*3/5,menu.getHeight());
        player=new Player(assets,535,155,catalog.player());
        player.restoreFacing("up");
        player.setMovementSpeedMultiplier(.55f);
        title=content.text("B-02-MAIN-TXT06");
    }

    @Override public void show(){showConversation();input.capture(Gdx.input);input.modeChanged();}
    public boolean talking(){return talking;}
    public boolean readingNotes(){return readingNotes;}
    public String noteText(){return notes;}
    public String conversationId(){return conversation.get(conversationIndex);}
    public static String notes(StoryContent content,Set<Clue> clues) {
        StringBuilder text=new StringBuilder();
        for(Clue clue:Clue.values())if(clues.contains(clue))text.append(content.text("B-NOTE-"+clue.name())).append("\n");
        return text.append("\n").append(content.text("B-NOTE-UNANSWERED")).toString();
    }
    private void showConversation() {
        String line=content.text(conversation.get(conversationIndex));
        int split=line.indexOf(':');
        storyPanel.show(line.substring(0,split),line.substring(split+1).trim(),List.of(new UiPanel.Option("Tiếp tục",()->{
            if(conversationIndex+1<conversation.size()){conversationIndex++;showConversation();}
            else {talking=false;Gdx.input.setInputProcessor(null);}
            input.modeChanged();
        })));
        Gdx.input.setInputProcessor(storyPanel.stage());
    }
    private void openNotes() {
        readingNotes=true;input.modeChanged();
        storyPanel.show(content.text("B-NOTE-TITLE"),notes,List.of(new UiPanel.Option(content.text("B-NOTE-CLOSE"),()->{
            readingNotes=false;notesClosed=true;input.modeChanged();Gdx.input.setInputProcessor(null);
        })));
        Gdx.input.setInputProcessor(storyPanel.stage());
    }
    public boolean departed(){return departed;}
    public boolean isPaused(){return paused;}
    public float elapsed(){return elapsed;}
    public float playerY(){return player.getY();}

    @Override public void render(float delta) {
        delta=MathUtils.clamp(delta,0,.1f);
        input.capture(Gdx.input);
        if(input.pressed(Input.Keys.ESCAPE)) setPaused(!paused);
        if(!paused && !completed && !talking && !readingNotes) {
            if(!departed) {
                player.update(delta,input.horizontal(),input.vertical(),false,List.of(),null,List.of(),960,540);
                player.setPosition(MathUtils.clamp(player.getX(),510,565),MathUtils.clamp(player.getY(),140,285));
                if(player.getY()>=280){departed=true;elapsed=0;input.modeChanged();}
            } else {
                elapsed+=delta;
                if(!notesClosed && elapsed>=3.5f){elapsed=3.5f;openNotes();}
                if(elapsed>=9){completed=true;complete.run();}
            }
        }
        ScreenUtils.clear(.015f,.018f,.025f,1);
        viewport.apply();batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        if(!departed || elapsed<1.5f) {
            batch.draw(hall,0,110,960,320);
            player.render(batch,.8f);
        } else {
            float width=960, height=width*school.getRegionHeight()/school.getRegionWidth();
            batch.draw(school,0,(540-height)/2,width,height);
        }
        batch.end();
        float darkness=!departed?.12f:elapsed<1.5f?elapsed/1.5f:1-.62f*MathUtils.clamp((elapsed-1.5f)/2,0,1);
        shade(darkness);
        batch.begin();
        if(!departed && !talking) {
            text("RỜI TRƯỜNG",485,1,1);
            text("WASD / phím mũi tên — đi về phía cổng",72,.85f,1);
            text("Esc — tạm dừng",42,.7f,.7f);
        } else if(notesClosed && elapsed>3.5f) {
            float alpha=MathUtils.clamp((elapsed-3.5f)/1.5f,0,1);
            text(title,285,1.6f,alpha);
            text("Mọi người đã ra ngoài.",230,.9f,alpha);
        }
        batch.end();
        if(!paused && (talking || readingNotes)) {
            storyPanel.key(input.choiceDirection(),input.pressed(Input.Keys.ENTER));
            storyPanel.draw(delta);storyPanel.executeCommand();
        }
        if(paused){panel.key(input.choiceDirection(),input.pressed(Input.Keys.ENTER));panel.draw(delta);panel.executeCommand();}
    }

    private void text(String text,float y,float scale,float alpha) {
        BitmapFont font=panel.font();font.getData().setScale(scale);font.setColor(.94f,.90f,.81f,alpha);
        font.draw(batch,text,70,y,820,Align.center,true);
        font.getData().setScale(1);font.setColor(Color.WHITE);
    }
    private void shade(float alpha) {
        Gdx.gl.glEnable(GL20.GL_BLEND);Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA,GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.setProjectionMatrix(viewport.getCamera().combined);shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0,0,0,alpha);shapes.rect(0,0,960,540);shapes.end();Gdx.gl.glDisable(GL20.GL_BLEND);
    }
    private void setPaused(boolean value) {
        paused=value;input.modeChanged();panel.clearCommands();
        if(value)panel.show("Tạm dừng","",List.of(new UiPanel.Option("Tiếp tục",()->setPaused(false))));
        Gdx.input.setInputProcessor(value?panel.stage():(talking||readingNotes)?storyPanel.stage():null);
    }
    @Override public void pause(){setPaused(true);}
    @Override public void resize(int w,int h){if(w>0&&h>0){viewport.update(w,h,true);panel.resize(w,h);storyPanel.resize(w,h);}}
    @Override public void hide(){if(Gdx.input.getInputProcessor()==panel.stage()||Gdx.input.getInputProcessor()==storyPanel.stage())Gdx.input.setInputProcessor(null);panel.clearCommands();storyPanel.clearCommands();}
    @Override public void dispose(){hide();player.dispose();panel.dispose();storyPanel.dispose();batch.dispose();shapes.dispose();}
}
