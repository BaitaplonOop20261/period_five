package com.room304.world;

import com.badlogic.gdx.math.Vector2;
import java.util.*;

/**
 * Walkable route for a staged (cutscene) actor: a grid A* over the scene's standing test, then shortened to the
 * fewest straight segments that stay on standable ground (sampled every world unit, so callers should pass a
 * slightly inflated test). Presentation only; it never moves the Player.
 */
public final class StagePath {
    public interface Standable { boolean at(float x, float y); }

    private static final float STEP = 6f;
    private static final int SNAP_RADIUS = 12;

    private StagePath() {}

    /** Route from start to goal. A blocked goal (a seat) is approached from the nearest standable cell and entered
     *  with one short final step; a blocked start (staged beside a desk) first steps out to its nearest standable
     *  cell. No route at all falls back to a straight line. */
    public static List<Vector2> plan(Standable standable, float width, float height, Vector2 start, Vector2 goal) {
        int cols = (int) (width / STEP) + 1, rows = (int) (height / STEP) + 1;
        int startCell = cell(start, cols, rows), to = nearestStandable(standable, cell(goal, cols, rows), cols, rows);
        boolean startFree = standable.at(start.x, start.y);
        int free = startFree ? -1 : nearestStandable(standable, startCell, cols, rows);
        int from = free < 0 ? startCell : free;
        boolean goalFree = standable.at(goal.x, goal.y);
        Vector2 end = to < 0 || goalFree ? goal.cpy() : center(to, cols);
        if (to < 0 || from == to) return withSeat(List.of(start.cpy(), end), goal, goalFree);
        int[] parent = search(standable, from, to, cols, rows);
        if (parent == null) return List.of(start.cpy(), goal.cpy());
        List<Vector2> raw = new ArrayList<>();
        raw.add(end);
        for (int c = parent[to]; c != from && c >= 0; c = parent[c]) raw.add(center(c, cols));
        if (free >= 0) raw.add(center(free, cols));
        raw.add(start.cpy());
        Collections.reverse(raw);
        return withSeat(shorten(standable, raw), goal, goalFree);
    }

    private static List<Vector2> withSeat(List<Vector2> path, Vector2 goal, boolean goalFree) {
        if (goalFree || path.get(path.size() - 1).epsilonEquals(goal, .01f)) return path;
        List<Vector2> seated = new ArrayList<>(path);
        seated.add(goal.cpy());
        return seated;
    }

    public static float length(List<Vector2> path) {
        float total = 0;
        for (int i = 1; i < path.size(); i++) total += path.get(i - 1).dst(path.get(i));
        return total;
    }

    /** Point after walking {@code distance} along the path, plus the direction of the segment walked. */
    public static Vector2 at(List<Vector2> path, float distance, Vector2 direction) {
        for (int i = 1; i < path.size(); i++) {
            Vector2 a = path.get(i - 1), b = path.get(i);
            float segment = a.dst(b);
            if (segment > 0) direction.set(b).sub(a);
            if (distance <= segment || i == path.size() - 1) {
                float t = segment <= 0 ? 1 : Math.min(1, Math.max(0, distance / segment));
                return new Vector2(a).lerp(b, t);
            }
            distance -= segment;
        }
        return path.get(path.size() - 1).cpy();
    }

    private static int[] search(Standable standable, int from, int to, int cols, int rows) {
        int size = cols * rows;
        int[] parent = new int[size];
        float[] cost = new float[size];
        Arrays.fill(parent, -2);
        Arrays.fill(cost, Float.MAX_VALUE);
        PriorityQueue<float[]> open = new PriorityQueue<>(Comparator.comparingDouble(n -> n[0]));
        cost[from] = 0;
        parent[from] = -1;
        open.add(new float[]{heuristic(from, to, cols), from});
        while (!open.isEmpty()) {
            int current = (int) open.poll()[1];
            if (current == to) return parent;
            int cx = current % cols, cy = current / cols;
            for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
                if (dx == 0 && dy == 0) continue;
                int nx = cx + dx, ny = cy + dy;
                if (nx < 0 || ny < 0 || nx >= cols || ny >= rows) continue;
                int next = ny * cols + nx;
                // Diagonals must not cut a blocked corner.
                if (!free(standable, next, cols) || (dx != 0 && dy != 0
                    && (!free(standable, cy * cols + nx, cols) || !free(standable, ny * cols + cx, cols)))) continue;
                float g = cost[current] + (dx != 0 && dy != 0 ? 1.4142f : 1f);
                if (g >= cost[next]) continue;
                cost[next] = g;
                parent[next] = current;
                open.add(new float[]{g + heuristic(next, to, cols), next});
            }
        }
        return null;
    }

    private static List<Vector2> shorten(Standable standable, List<Vector2> raw) {
        List<Vector2> result = new ArrayList<>();
        int anchor = 0;
        result.add(raw.get(0));
        while (anchor < raw.size() - 1) {
            int far = raw.size() - 1;
            while (far > anchor + 1 && !clear(standable, raw.get(anchor), raw.get(far))) far--;
            result.add(raw.get(far));
            anchor = far;
        }
        return result;
    }

    private static boolean clear(Standable standable, Vector2 a, Vector2 b) {
        int samples = Math.max(1, (int) Math.ceil(a.dst(b)));
        for (int i = 1; i < samples; i++) {
            float t = (float) i / samples;
            if (!standable.at(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)) return false;
        }
        return true;
    }

    private static int nearestStandable(Standable standable, int cell, int cols, int rows) {
        if (free(standable, cell, cols)) return cell;
        int cx = cell % cols, cy = cell / cols, best = -1;
        float bestDistance = Float.MAX_VALUE;
        for (int dy = -SNAP_RADIUS; dy <= SNAP_RADIUS; dy++) for (int dx = -SNAP_RADIUS; dx <= SNAP_RADIUS; dx++) {
            int nx = cx + dx, ny = cy + dy;
            if (nx < 0 || ny < 0 || nx >= cols || ny >= rows) continue;
            float d = dx * dx + dy * dy;
            if (d < bestDistance && free(standable, ny * cols + nx, cols)) { bestDistance = d; best = ny * cols + nx; }
        }
        return best;
    }

    private static boolean free(Standable standable, int cell, int cols) {
        Vector2 c = center(cell, cols);
        return standable.at(c.x, c.y);
    }

    private static int cell(Vector2 p, int cols, int rows) {
        int x = Math.min(cols - 1, Math.max(0, Math.round(p.x / STEP))), y = Math.min(rows - 1, Math.max(0, Math.round(p.y / STEP)));
        return y * cols + x;
    }

    private static Vector2 center(int cell, int cols) { return new Vector2(cell % cols * STEP, cell / cols * STEP); }

    private static float heuristic(int a, int b, int cols) {
        return Vector2.dst(a % cols, a / cols, b % cols, b / cols);
    }
}
