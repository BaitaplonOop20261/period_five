package com.room304.world;

import java.util.List;

/** The walk/stand state the renderer reads for followers: walking only while their feet move, facing their step. */
public final class FollowerTrailChecks {
    private static final float FRAME = 1f / 60f;

    private FollowerTrailChecks() { }

    public static void run() {
        checkWalkAndStop();
        checkWaitingStands();
        System.out.println("Follower trail checks passed: off-trail approach, walking along the path, standing once caught up, waiting at the door.");
    }

    private static void checkWalkAndStop() {
        FollowerTrail t = new FollowerTrail();
        List<String> ids = List.of("duc");
        assert !t.walking("duc") && "down".equals(t.facing("duc")) : "Unknown follower stands facing down";
        t.place("duc", 0, 0);
        t.update(200, 0, ids, FRAME);
        assert t.walking("duc") && "right".equals(t.facing("duc")) : "Walks right towards Linh: " + t.facing("duc");
        for (int i = 1; i <= 180; i++) t.update(200, i * 100f / 60f, ids, FRAME);
        assert t.walking("duc") && "up".equals(t.facing("duc")) : "Follows Linh up her path: " + t.facing("duc");
        for (int i = 0; i < 120; i++) t.update(200, 300, ids, FRAME);
        assert !t.walking("duc") : "Stands once caught up with a still Linh";
        assert "up".equals(t.facing("duc")) : "Keeps facing the last step while standing";
    }

    private static void checkWaitingStands() {
        FollowerTrail t = new FollowerTrail();
        t.seed(List.of(new float[] {0, 0}, new float[] {0, 10}));
        t.enterBehind("trang");
        t.update(0, 10, List.of("trang"), FRAME);
        assert t.waiting("trang") && !t.walking("trang") : "A follower behind the door is not walking";
    }
}
