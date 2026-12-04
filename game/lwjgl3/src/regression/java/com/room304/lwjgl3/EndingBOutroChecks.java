package com.room304.lwjgl3;

import com.badlogic.gdx.*;
import com.badlogic.gdx.backends.lwjgl3.*;
import com.badlogic.gdx.graphics.*;
import com.room304.assets.GameAssets;
import com.room304.screen.EndingBOutroScreen;
import com.room304.story.StoryContent;
import com.room304.world.SceneCatalog;
import java.lang.reflect.Proxy;
import java.util.Set;
import com.room304.story.GameState.Clue;

/** Focused OpenGL check; never opens the player's save directory. */
public final class EndingBOutroChecks {
    private static Throwable failure;
    private static Set<Integer> keys=Set.of();
    public static void main(String[] args) {
        var config=new Lwjgl3ApplicationConfiguration();
        config.setWindowedMode(960,540);config.setInitialVisible(false);
        new Lwjgl3Application(new ApplicationAdapter(){
            @Override public void create(){Gdx.app.postRunnable(()->{try{check();}catch(Throwable e){failure=e;}finally{Gdx.app.exit();}});}
        },config);
        if(failure!=null)throw new AssertionError("B outro failed",failure);
        System.out.println("B outro passed: movement, pause, title delay, resize and one-shot completion.");
    }
    private static void require(boolean value,String message){if(!value)throw new AssertionError(message);}
    private static void press(EndingBOutroScreen outro,int key){keys=Set.of(key);outro.render(.1f);keys=Set.of();outro.render(.1f);}
    private static void shot(String name){Pixmap p=Pixmap.createFromFrameBuffer(0,0,Gdx.graphics.getWidth(),Gdx.graphics.getHeight());try{PixmapIO.writePNG(Gdx.files.local("../lwjgl3/build/"+name+".png"),p,-1,true);}finally{p.dispose();}}
    private static void check() {
        Input original=Gdx.input;
        GameAssets assets=new GameAssets();
        EndingBOutroScreen outro=null;
        try {
            assets.validateRequired();
            var content=StoryContent.load(Gdx.files.internal(assets.catalog().path("story.content")));
            var world=SceneCatalog.load(Gdx.files.internal(assets.catalog().path("story.world")),assets.catalog());
            int[] finishes={0};
            outro=new EndingBOutroScreen(assets,content,world,Set.of(Clue.ALTERED_REGISTER),()->finishes[0]++);
            Gdx.input=(Input)Proxy.newProxyInstance(Input.class.getClassLoader(),new Class<?>[]{Input.class},(p,m,a)->m.getName().equals("isKeyPressed")?keys.contains((Integer)a[0]):m.invoke(original,a));
            outro.resize(960,540);outro.show();
            require(outro.conversationId().equals("B-01-EARLY-D02"),"Early B conversation");
            float initialY=outro.playerY();keys=Set.of(Input.Keys.W);outro.render(.1f);keys=Set.of();
            require(outro.playerY()==initialY,"Conversation locks walking");shot("ending-b-conversation");
            press(outro,Input.Keys.ESCAPE);require(outro.isPaused(),"Pause in conversation");
            press(outro,Input.Keys.ESCAPE);require(outro.talking(),"Resume preserves conversation");
            press(outro,Input.Keys.ENTER);require(outro.talking(),"First line does not skip conversation");
            press(outro,Input.Keys.ENTER);require(!outro.talking(),"Conversation leads to walk");
            for(int i=0;i<20;i++)outro.render(.1f);
            require(!outro.departed(),"No automatic walk");shot("ending-b-walk");
            float y=outro.playerY();
            keys=Set.of(Input.Keys.ESCAPE);outro.render(.1f);
            keys=Set.of(Input.Keys.W);for(int i=0;i<20;i++)outro.render(.1f);
            require(outro.isPaused()&&outro.playerY()==y,"Pause blocks movement");
            keys=Set.of(Input.Keys.ESCAPE);outro.render(.1f);keys=Set.of();outro.render(.1f);
            keys=Set.of(Input.Keys.W);for(int i=0;i<40&&!outro.departed();i++)outro.render(.1f);
            require(outro.departed(),"Walking reaches exit");keys=Set.of();
            for(int i=0;i<55;i++)outro.render(.1f);
            require(outro.readingNotes(),"Notebook waits for player");
            require(outro.noteText().contains(content.text("B-NOTE-ALTERED_REGISTER")),"Known clue appears");
            require(!outro.noteText().contains(content.text("B-NOTE-SIGNED_ADDENDUM")),"Unknown clue hidden");
            shot("ending-b-notebook");
            press(outro,Input.Keys.ESCAPE);press(outro,Input.Keys.ESCAPE);
            require(outro.readingNotes(),"Pause does not close notebook");
            for(int i=0;i<100;i++)outro.render(.1f);
            require(finishes[0]==0&&outro.elapsed()==3.5f,"Reading never auto-finishes");
            press(outro,Input.Keys.ENTER);require(!outro.readingNotes(),"Close notebook explicitly");
            for(int i=0;i<20;i++)outro.render(.1f);
            require(finishes[0]==0,"Title precedes menu");shot("ending-b-title");
            float time=outro.elapsed();keys=Set.of(Input.Keys.ESCAPE);outro.render(.1f);keys=Set.of();
            for(int i=0;i<30;i++)outro.render(.1f);
            require(outro.elapsed()==time,"Pause freezes title timer");
            keys=Set.of(Input.Keys.ESCAPE);outro.render(.1f);keys=Set.of();
            outro.resize(800,600);for(int i=0;i<80;i++)outro.render(.1f);
            require(finishes[0]==1,"Completes once");
            outro.dispose();outro=null;
            outro=new EndingBOutroScreen(assets,content,world,java.util.EnumSet.allOf(Clue.class),()->{});
            outro.resize(960,540);outro.show();
            require(outro.conversationId().equals("B-OUTRO-FULL-DUC"),"Full B conversation");
            for(Clue clue:Clue.values())require(outro.noteText().contains(content.text("B-NOTE-"+clue.name())),"Full B clue "+clue);
            press(outro,Input.Keys.ENTER);press(outro,Input.Keys.ENTER);
            keys=Set.of(Input.Keys.W);for(int i=0;i<40&&!outro.departed();i++)outro.render(.1f);keys=Set.of();
            for(int i=0;i<40;i++)outro.render(.1f);
            require(outro.readingNotes(),"Full B notebook reachable");shot("ending-b-notebook-full");
        } finally {if(outro!=null)outro.dispose();assets.dispose();Gdx.input=original;}
    }
}
