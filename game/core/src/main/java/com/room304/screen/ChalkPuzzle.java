package com.room304.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.room304.story.StorySession;

/** The chalk tip is moved in page coordinates by mouse or keyboard. */
final class ChalkPuzzle {
    private static final int[][][] PATH = {
        {{240,300},{280,300},{280,260},{320,260}},
        {{320,260},{350,260},{350,220},{380,220}},
        {{380,220},{410,220},{410,180},{440,180}}
    };
    private static final String[] DONE = {"TRACE-UP","TRACE-ACROSS","TRACE-DOWN"};
    private final Vector3 pointer = new Vector3();
    private int segment, edge;
    private float x, y, progress;
    private boolean marking, dragging, wasDown, slipped;

    static boolean active(String block) {
        return "MARK".equals(block) || "TRACE-0".equals(block) || "TRACE-1".equals(block) || "TRACE-2".equals(block);
    }

    void start(String block) {
        marking = "MARK".equals(block);
        segment = marking ? 0 : block.charAt(block.length()-1)-'0';
        edge = 0;
        resetEdge();
        if (marking) { x=320; y=225; }
        wasDown=Gdx.input.isTouched();
        dragging=false;
        slipped=false;
    }

    private void resetEdge() {
        x=PATH[segment][edge][0]; y=PATH[segment][edge][1]; progress=0;
    }

    void update(StorySession session, Viewport view, float dx, float dy, boolean confirm, float dt) {
        boolean down=Gdx.input.isTouched();
        view.unproject(pointer.set(Gdx.input.getX(),Gdx.input.getY(),0));
        if (down && !wasDown) dragging=marking || Vector2.dst(x,y,pointer.x,pointer.y)<22;
        boolean tapped=down && !wasDown;
        wasDown=down;
        if (!down) dragging=false;
        float nx=x+dx*155*dt, ny=y+dy*155*dt;
        if (dragging) { nx=pointer.x; ny=pointer.y; }
        if (marking) {
            x=MathUtils.clamp(nx,150,490); y=MathUtils.clamp(ny,150,310);
            if ((confirm || tapped) && Math.min(Math.abs(x-202),Math.abs(x-442))<65 && Math.abs(y-225)<48)
                session.choose(x<320?"MARK-LEFT":"MARK-RIGHT");
            return;
        }
        int[] a=PATH[segment][edge], b=PATH[segment][edge+1];
        boolean horizontal=a[1]==b[1];
        float length=Math.abs(b[0]-a[0])+Math.abs(b[1]-a[1]);
        float along=horizontal?(nx-a[0])*Math.signum(b[0]-a[0]):(ny-a[1])*Math.signum(b[1]-a[1]);
        float across=horizontal?Math.abs(ny-a[1]):Math.abs(nx-a[0]);
        if (across>13 || along < -13 || (dragging && along-progress>28)) {
            resetEdge(); dragging=false; slipped=true; return;
        }
        x=nx; y=ny; progress=MathUtils.clamp(along,0,length);
        if (progress>5) slipped=false;
        if (progress>=length-2) {
            if (edge+2==PATH[segment].length) {
                session.choose(DONE[segment]);
                if (active(session.block())) { segment++; edge=0; resetEdge(); }
            } else { edge++; resetEdge(); }
        }
    }

    void draw(com.badlogic.gdx.graphics.Texture hallway, Viewport view, ShapeRenderer shapes, Batch batch, BitmapFont font) {
        view.apply(); shapes.setProjectionMatrix(view.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(.19f,.15f,.12f,1);shapes.rect(100,78,440,314);
        shapes.setColor(.62f,.49f,.33f,1);shapes.rect(100,390,440,2);
        if (marking) {
            shapes.end();
            batch.setProjectionMatrix(view.getCamera().combined);
            batch.begin();
            batch.setColor(Color.WHITE);
            batch.draw(hallway,134,151,372,171,874,160,430,198,false,false);
            batch.end();
            shapes.begin(ShapeRenderer.ShapeType.Filled);
            for (int side : new int[]{202,442}) {
                boolean selected = Math.abs(x-side)<65 && Math.abs(y-225)<48;
                shapes.setColor(.12f,.1f,.08f,1);
                shapes.circle(side,225,13);
                shapes.setColor(selected ? Color.GOLD : Color.LIGHT_GRAY);
                shapes.rectLine(side-6,224,side+5,231,2);
                shapes.rectLine(side-6,219,side-2,222,2);
                shapes.rectLine(side,223,side+5,226,2);
            }
        } else {
            shapes.end();
            batch.setProjectionMatrix(view.getCamera().combined);
            batch.begin();
            batch.setColor(.45f,.45f,.45f,1);
            batch.draw(hallway,134,151,372,171,936,85,305,250,false,false);
            batch.setColor(Color.WHITE);
            batch.end();
            shapes.begin(ShapeRenderer.ShapeType.Filled);
            for(int s=0;s<PATH.length;s++) for(int e=0;e<PATH[s].length-1;e++){
                int[] a=PATH[s][e],b=PATH[s][e+1];
                shapes.setColor(s<segment || s==segment && e<edge?Color.WHITE:Color.DARK_GRAY);
                shapes.rectLine(a[0],a[1],b[0],b[1],3);
            }
            int[] a=PATH[segment][edge],b=PATH[segment][edge+1];
            shapes.setColor(Color.WHITE);
            if(progress>0) shapes.rectLine(a[0],a[1],a[0]+Math.signum(b[0]-a[0])*progress,a[1]+Math.signum(b[1]-a[1])*progress,3);
            shapes.setColor(Color.GOLD); shapes.circle(b[0],b[1],4);
        }
        shapes.setColor(Color.WHITE); shapes.rectLine(x,y,x+6,y+10,4); shapes.end();
        batch.setProjectionMatrix(view.getCamera().combined);batch.begin();font.setColor(Color.WHITE);
        font.draw(batch,marking?"Đánh dấu ở chiếu nghỉ":"Nối nét phấn trên tay vịn",122,370);
        com.room304.ui.UiFont.scale(font,.76f);
        font.draw(batch,marking?"Chọn vệt bằng phím trái / phải rồi nhấn E, hoặc nhấp vào vệt.":slipped?"Lệch khỏi nét phấn. Thử lại từ đầu nét này.":"Giữ kéo đầu phấn hoặc dùng phím hướng tới chấm vàng.",122,109);
        com.room304.ui.UiFont.scale(font,1);batch.end();
    }
}
