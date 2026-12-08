package com.room304.world;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lets the group walk behind Linh while she leads them to 304. Once on Linh's trail a follower stands a fixed
 * distance behind her measured along the path her feet took, so they go around desks exactly as she did. A
 * follower that starts off the trail (where they stood for a talk or a cutscene) first walks to it: straight, or
 * along a route the caller planned around furniture to where Linh stood, joining her path there.
 * No pathfinding and no collision by design; this is presentation only and never changes story state.
 */
public final class FollowerTrail {
    static final float STEP = 4f, SPACING = 56f, SPEED = 160f;
    private static final int CAPACITY = 512;
    private final float[] xs = new float[CAPACITY], ys = new float[CAPACITY];
    private int head, count;
    private float lastX, lastY;
    private boolean tracking;
    /** Length of the whole recorded path, so a follower can find on it the spot where Linh stood earlier. */
    private float travelled;
    private final float[] point = new float[2];

    private static final class Follower {
        float x, y, lag, joinMark, stillFor;
        boolean onTrail, waiting, walking;
        final ArrayDeque<float[]> route = new ArrayDeque<>();
        String facing = "down";
    }
    private final Map<String, Follower> followers = new HashMap<>();

    /** Forgets the path and every follower, e.g. when Linh enters another room. */
    public void reset() { head = count = 0; tracking = false; travelled = 0; followers.clear(); }

    /** Starts the path at the doorway Linh came through: the route from the threshold to her first step. */
    public void seed(List<float[]> route) { if (count == 0) for (float[] p : route) record(p[0], p[1]); }

    public boolean seeded() { return count > 0; }

    public boolean has(String id) { return followers.containsKey(id); }

    /** Off the trail: the follower walks straight from here to their place behind Linh, then follows her path. */
    public void place(String id, float x, float y) {
        Follower f = followers.computeIfAbsent(id, k -> new Follower());
        f.x = x; f.y = y; f.onTrail = false; f.waiting = false; f.route.clear();
    }

    /**
     * Off the trail with a planned route whose last point is where Linh stands now: the follower walks the route,
     * then joins her path at that spot, however far she has walked on since.
     */
    public void place(String id, float x, float y, List<float[]> route) {
        place(id, x, y);
        Follower f = followers.get(id);
        for (float[] p : route) f.route.add(new float[]{p[0], p[1]});
        float[] goal = f.route.peekLast();
        if (goal != null) f.joinMark = travelled + (count == 0 ? 0 : dist(xs[newest()], ys[newest()], goal[0], goal[1]));
    }

    /** Still behind the door at the start of the path; steps through once Linh is far enough into the room. */
    public void enterBehind(String id) {
        Follower f = followers.computeIfAbsent(id, k -> new Follower());
        f.onTrail = true; f.waiting = true; f.lag = Float.MAX_VALUE;
    }

    public boolean waiting(String id) { Follower f = followers.get(id); return f != null && f.waiting; }

    public float x(String id) { return followers.get(id).x; }

    public float y(String id) { return followers.get(id).y; }

    /** True if the follower's feet moved in the last update, so the renderer shows a walk instead of a stand. */
    public boolean walking(String id) { Follower f = followers.get(id); return f != null && f.walking; }

    /** Direction of the follower's last step: up, down, left or right (y grows upwards). */
    public String facing(String id) { Follower f = followers.get(id); return f == null ? "down" : f.facing; }

    /** Records Linh's feet, then keeps follower k (k+1) spacings behind her along the path. */
    public void update(float px, float py, List<String> ids, float delta) {
        float moved = tracking ? dist(lastX, lastY, px, py) : 0;
        lastX = px; lastY = py; tracking = true;
        if (count == 0 || dist(xs[newest()], ys[newest()], px, py) >= STEP) record(px, py);
        float length = length(px, py);
        for (int k = 0; k < ids.size(); k++) {
            Follower f = followers.get(ids.get(k));
            if (f == null) continue;
            float fromX = f.x, fromY = f.y;
            move(f, (k + 1) * SPACING, px, py, moved, length, delta);
            step(f, fromX, fromY, delta);
        }
    }

    private void move(Follower f, float gap, float px, float py, float moved, float length, float delta) {
        if (!f.onTrail) { walkToTrail(f, px, py, gap, delta); return; }
        // Linh's step keeps the follower on the same spot of the path; then they close in at walking speed.
        f.lag = Math.min(f.lag + moved, length);
        if (f.waiting) { if (length < gap) { at(f, px, py); return; } f.waiting = false; }
        // Close in to the spacing at walking speed; one who joined nearer than that waits for Linh to walk on.
        float target = Math.min(gap, length);
        if (f.lag > target) f.lag = Math.max(target, f.lag - SPEED * delta);
        at(f, px, py);
    }

    /** Seconds a follower keeps the walk pose after the last step, so a pause of one frame does not flash a stand. */
    private static final float WALK_HOLD = .12f;
    /** The other axis must lead by this factor before the facing turns, so a diagonal step does not flip it each frame. */
    private static final float TURN_BIAS = 1.5f;

    /** A follower still behind the door, or one who has stopped, stands; otherwise they face their step. */
    private static void step(Follower f, float fromX, float fromY, float delta) {
        float dx = f.x - fromX, dy = f.y - fromY;
        boolean moved = dx * dx + dy * dy > 1e-4f;
        f.stillFor = moved ? 0 : f.stillFor + delta;
        f.walking = !f.waiting && f.stillFor < WALK_HOLD;
        if (!f.walking || !moved) return;
        float ax = Math.abs(dx), ay = Math.abs(dy);
        boolean horizontal = f.facing.equals("left") || f.facing.equals("right");
        boolean turn = horizontal ? ay > ax * TURN_BIAS : ax > ay * TURN_BIAS;
        if (turn) horizontal = !horizontal;
        f.facing = horizontal ? (dx > 0 ? "right" : "left") : (dy > 0 ? "up" : "down");
    }

    private void walkToTrail(Follower f, float px, float py, float gap, float delta) {
        // Close enough already: stand still rather than crowd Linh.
        if (dist(f.x, f.y, px, py) <= gap * .9f) return;
        if (!f.route.isEmpty()) { walkRoute(f, px, py, delta); return; }
        float[] target = behind(px, py, gap);
        float tx = target[0], ty = target[1], d = dist(f.x, f.y, tx, ty), step = SPEED * delta;
        if (d <= step) { f.x = tx; f.y = ty; f.onTrail = true; f.lag = gap; return; }
        f.x += (tx - f.x) / d * step; f.y += (ty - f.y) / d * step;
    }

    private void walkRoute(Follower f, float px, float py, float delta) {
        float left = SPEED * delta;
        while (left > 0 && !f.route.isEmpty()) {
            float[] w = f.route.peekFirst();
            float d = dist(f.x, f.y, w[0], w[1]);
            if (d <= left) { f.x = w[0]; f.y = w[1]; left -= d; f.route.pollFirst(); }
            else { f.x += (w[0] - f.x) / d * left; f.y += (w[1] - f.y) / d * left; left = 0; }
        }
        if (!f.route.isEmpty()) return;
        // At the spot where Linh stood: from here on, the follower is that far behind her along her path.
        float walked = travelled + (count == 0 ? 0 : dist(xs[newest()], ys[newest()], px, py)) - f.joinMark;
        f.onTrail = true;
        f.lag = Math.max(0, Math.min(walked, length(px, py)));
        at(f, px, py);
    }

    private void at(Follower f, float px, float py) {
        float[] p = behind(px, py, f.lag);
        f.x = p[0]; f.y = p[1];
    }

    /** Path length from Linh's feet back to the oldest recorded point. */
    private float length(float px, float py) {
        float x = px, y = py, total = 0;
        for (int i = 0; i < count; i++) {
            int at = (head - 1 - i + CAPACITY) % CAPACITY;
            total += dist(x, y, xs[at], ys[at]); x = xs[at]; y = ys[at];
        }
        return total;
    }

    private float[] behind(float px, float py, float distance) {
        float x = px, y = py, left = distance;
        for (int i = 0; i < count; i++) {
            int at = (head - 1 - i + CAPACITY) % CAPACITY;
            float len = dist(x, y, xs[at], ys[at]);
            if (len >= left && len > 0) {
                float t = left / len;
                point[0] = x + (xs[at] - x) * t; point[1] = y + (ys[at] - y) * t;
                return point;
            }
            left -= len; x = xs[at]; y = ys[at];
        }
        point[0] = x; point[1] = y;
        return point;
    }

    private void record(float x, float y) {
        if (count > 0) travelled += dist(xs[newest()], ys[newest()], x, y);
        xs[head] = x; ys[head] = y;
        head = (head + 1) % CAPACITY;
        count = Math.min(count + 1, CAPACITY);
    }

    private int newest() { return (head - 1 + CAPACITY) % CAPACITY; }

    private static float dist(float ax, float ay, float bx, float by) {
        float dx = bx - ax, dy = by - ay;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }
}
