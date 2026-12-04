package com.room304.story;

import com.room304.world.SceneCatalog;
import java.util.*;
import static com.room304.story.GameState.*;

/**
 * Seeded random playthroughs over the real session: only targets the screen could select,
 * random menu choices, notes and save/reload at stable boundaries. Any exception, a state with
 * neither dialogue nor exploration, or an unloadable save boundary fails with a replay trail.
 */
public final class StoryFuzzChecks {
    private StoryFuzzChecks() {}

    public static void run(StoryContent content, SceneCatalog world, int runs, int steps) {
        Map<Ending,Integer> endings = new EnumMap<>(Ending.class);
        int unfinished = 0;
        for (int seed = 0; seed < runs; seed++) {
            Ending ending = play(content, world, seed, steps);
            if (ending == Ending.NONE) unfinished++;
            else endings.merge(ending, 1, Integer::sum);
        }
        assert endings.getOrDefault(Ending.A, 0) > 0 && endings.getOrDefault(Ending.B, 0) > 0
            && endings.getOrDefault(Ending.C, 0) > 0 : "Random play never reached every ending " + endings;
        assert unfinished == 0 : unfinished + " random runs never reached an ending (possible soft lock)";
        System.out.println("Story fuzz passed: " + runs + " seeded runs, endings " + endings + ", unfinished " + unfinished + ".");
    }

    private static StorySession session(StoryContent content, SceneCatalog world, GameState state, boolean cUnlocked) {
        return new StorySession(content, world, state, (room, spawn) -> world.scene(room).spawn(spawn), id -> {}, () -> cUnlocked);
    }

    private static Ending play(StoryContent content, SceneCatalog world, int seed, int steps) {
        Random random = new Random(seed);
        boolean cUnlocked = seed % 3 == 0;
        StorySession s = session(content, world, new GameState(), cUnlocked);
        Deque<String> trail = new ArrayDeque<>();
        int idle = 0;
        try {
            s.start(random.nextBoolean());
            for (int step = 0; step < steps; step++) {
                if (s.ended()) {
                    ProgressSnapshot.decode(ProgressSnapshot.encode(s.state()), "fuzz ending");
                    return s.state().ending();
                }
                if (trail.size() > 60) trail.removeFirst();
                if (s.dialogue().isActive()) {
                    long revision = s.dialogue().getRevision();
                    var line = s.dialogue().getLine();
                    if (!line.getChoices().isEmpty()) {
                        String id = pick(line.getChoices().stream().map(c -> c.getId()).toList(), random);
                        trail.addLast(s.block() + ">" + id);
                        s.choose(id);
                    } else if (s.registerTiltActive()) {
                        s.tiltRegister(1f, 1f);
                        s.photographRegister();
                    } else {
                        s.update(5f);
                        s.advance();
                    }
                    idle = revision == s.dialogue().getRevision() && s.dialogue().isActive() ? idle + 1 : 0;
                    if (idle > 20) throw new AssertionError("Dialogue does not advance at " + s.block() + "/" + line.getId());
                    continue;
                }
                if (!s.exploring()) throw new AssertionError("Neither dialogue nor exploration: " + s.state().room());
                if (s.canSave()) {
                    ProgressSnapshot.validateForResume(s.state());
                    GameState copy = ProgressSnapshot.decode(ProgressSnapshot.encode(s.state()), "fuzz seed " + seed);
                    if (random.nextInt(25) == 0) {
                        String id = s.playthroughId();
                        s = session(content, world, copy, cUnlocked);
                        s.restorePlaythroughId(id);
                        trail.addLast("reload");
                    }
                }
                if (random.nextInt(20) == 0) { trail.addLast("notes"); s.toggleNotes(); continue; }
                List<String> targets = targets(s, world);
                if (targets.isEmpty()) throw new AssertionError("No interaction in " + s.state().room());
                String target = targets.get(random.nextInt(targets.size()));
                trail.addLast(s.state().room() + ":" + target);
                s.interact(target);
            }
            return Ending.NONE;
        } catch (Throwable e) {
            throw new AssertionError("Fuzz seed " + seed + " failed; recent actions " + trail, e);
        }
    }

    /** Same filter as StoryWorldView.update: available objects and visible, unlocked NPCs except Nga. */
    private static List<String> targets(StorySession s, SceneCatalog world) {
        List<String> result = new ArrayList<>();
        for (SceneCatalog.ObjectDef o : world.scene(s.state().room()).objects) if (s.available(o)) result.add(o.id);
        for (String id : s.visibleNpcs()) {
            String required = world.npc(id).requiredEvent;
            if (!id.equals("nga") && (required == null || s.state().reached(Event.valueOf(required)))) result.add(id);
        }
        return result;
    }

    /** Leaving at the first decision is valid but ends the run; favour staying so later chapters are explored. */
    private static String pick(List<String> ids, Random random) {
        if (ids.contains("C3-04-CHOICE01") && random.nextInt(6) != 0) return "C3-04-CHOICE02";
        if (ids.contains("C3-04-CHOICE04") && random.nextInt(6) != 0) return "C3-04-CHOICE03";
        return ids.get(random.nextInt(ids.size()));
    }
}
