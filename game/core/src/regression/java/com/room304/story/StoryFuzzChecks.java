package com.room304.story;

import com.room304.world.SceneCatalog;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import static com.room304.story.GameState.*;

/**
 * Seeded random playthroughs over the real session: only targets the screen could select,
 * random menu choices, notes and save/reload at stable boundaries. Any exception, a state with
 * neither dialogue nor exploration, or an unloadable save boundary fails with a replay trail.
 */
public final class StoryFuzzChecks {
    private StoryFuzzChecks() {}

    public static void run(Path fixtures, StoryContent content, SceneCatalog world, int runs, int steps) throws IOException {
        Map<Ending,Integer> endings = new EnumMap<>(Ending.class);
        int unfinished = 0;
        int[] diskSaves = {0};
        int earlyB = 0;
        Path folder = Files.createTempDirectory(fixtures, "fuzz-saves-");
        SaveStore store = new SaveStore(folder.resolve("slot.json"));
        try {
            for (int seed = 0; seed < runs; seed++) {
                GameState finalState = play(content, world, store, diskSaves, seed, steps);
                Ending ending = finalState.ending();
                if (ending == Ending.NONE) unfinished++;
                else endings.merge(ending, 1, Integer::sum);
                if (ending == Ending.B && !finalState.reached(Event.INVESTIGATION_STARTED)) earlyB++;
            }
        } finally {
            try (var files = Files.list(folder)) { for (Path file : files.toList()) Files.delete(file); }
            Files.delete(folder);
        }
        assert endings.getOrDefault(Ending.A, 0) > 0 && endings.getOrDefault(Ending.B, 0) > 0
            && endings.getOrDefault(Ending.C, 0) > 0 : "Random play never reached every ending " + endings;
        assert unfinished == 0 : unfinished + " random runs never reached an ending (possible soft lock)";
        assert earlyB > 0 && earlyB < endings.get(Ending.B) : "Random play must reach both early and late B: " + earlyB;
        System.out.println("Story fuzz passed: " + runs + " seeded runs, endings " + endings + ", early B " + earlyB + ", unfinished " + unfinished + ", " + diskSaves[0] + " disk save/load resumes.");
    }

    private static StorySession session(StoryContent content, SceneCatalog world, GameState state, boolean cUnlocked) {
        return new StorySession(content, world, state, (room, spawn) -> world.scene(room).spawn(spawn), id -> {}, () -> cUnlocked);
    }

    private static GameState play(StoryContent content, SceneCatalog world, SaveStore store, int[] diskSaves, int seed, int steps) {
        Random random = new Random(seed);
        boolean cUnlocked = seed % 3 == 0;
        StorySession s = session(content, world, new GameState(), cUnlocked);
        Deque<String> trail = new ArrayDeque<>();
        int idle = 0;
        try {
            s.start(random.nextBoolean());
            for (int step = 0; step < steps; step++) {
                if (s.ended()) {
                    // Decoding re-validates the complete A/B/C ending invariants.
                    ProgressSnapshot.decode(ProgressSnapshot.encode(s.state()), "fuzz ending");
                    assert s.state().ending() != Ending.C || cUnlocked : "C reached before A and B were completed";
                    return s.state();
                }
                if (trail.size() > 60) trail.removeFirst();
                if (s.tapeRepair() != null) {
                    StoryRuntimeChecks.solveCassetteRepair(s);
                    continue;
                }
                if (s.fireExtinguish() != null) {
                    StoryRuntimeChecks.solveFireExtinguish(s);
                    continue;
                }
                if (s.lockPick() != null) {
                    // Sometimes the hairpin breaks and Linh has to fetch another one before the lock opens.
                    if (random.nextInt(3) == 0) {
                        LockPick lock = s.lockPick();
                        while (lock.picking()) { lock.lift(true, 10f); lock.lift(false, 0); }
                        trail.addLast("lock-broken");
                        assert s.finishLockPick();
                    } else {
                        trail.addLast("lock-open");
                        StoryRuntimeChecks.solveLockPick(s);
                    }
                    continue;
                }
                if (s.tapeSplice() != null) {
                    trail.addLast("splice");
                    StoryRuntimeChecks.solveTapeSplice(s);
                    continue;
                }
                if (s.keyRing() != null) {
                    KeyRing ring = s.keyRing();
                    if (ring.trying() >= 0) ring.update(KeyRing.TRY_SECONDS);
                    else if (ring.open()) { trail.addLast("gate-open"); assert s.finishKeyRing(); }
                    else { ring.select(random.nextBoolean() ? 1 : -1); ring.tryKey(); }
                    continue;
                }
                if (s.suffocated()) {
                    trail.addLast("retry");
                    s.retryAfterSuffocation();
                    continue;
                }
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
                    } else if (s.cassetteControlActive()) {
                        s.clickCassetteControl();
                    } else {
                        s.update(5f);
                        if (revision == s.dialogue().getRevision()) s.advance();
                    }
                    idle = revision == s.dialogue().getRevision() && s.dialogue().isActive() ? idle + 1 : 0;
                    if (idle > 20) throw new AssertionError("Dialogue does not advance at " + s.block() + "/" + line.getId());
                    continue;
                }
                if (!s.exploring()) throw new AssertionError("Neither dialogue nor exploration: " + s.state().room());
                if (s.canSave()) {
                    ProgressSnapshot.validateForResume(s.state());
                    GameState copy = ProgressSnapshot.decode(ProgressSnapshot.encode(s.state()), "fuzz seed " + seed);
                    int reload = random.nextInt(50);
                    if (reload == 0) {
                        String id = s.playthroughId();
                        s = session(content, world, copy, cUnlocked);
                        s.restorePlaythroughId(id);
                        trail.addLast("reload");
                    } else if (reload == 1) {
                        // Same path as pause > Lưu game, then lobby > Chơi tiếp in a fresh screen.
                        SceneCatalog.Point at = world.scene(s.state().room()).spawn("entry");
                        String before = ProgressSnapshot.encode(s.state());
                        store.save(s, at.x, at.y, "down", world);
                        SaveStore.Loaded loaded = store.load(world);
                        assert ProgressSnapshot.encode(loaded.state()).equals(before) : "Disk save changed progress";
                        assert loaded.playthroughId().equals(s.playthroughId()) : "Disk save changed playthrough";
                        s = session(content, world, loaded.state(), cUnlocked);
                        s.restorePlaythroughId(loaded.playthroughId());
                        diskSaves[0]++;
                        trail.addLast("disk-reload");
                    }
                }
                if (random.nextInt(20) == 0) { trail.addLast("notes"); s.toggleNotes(); continue; }
                // Now and then the escape runs out of breath and starts over in 304.
                if (s.state().escaping() && random.nextInt(60) == 0) { trail.addLast("suffocate"); s.breathe(s.oxygen() + 1); continue; }
                List<String> targets = targets(s, world);
                if (targets.isEmpty()) throw new AssertionError("No interaction in " + s.state().room());
                String target = targets.get(random.nextInt(targets.size()));
                trail.addLast(s.state().room() + ":" + target);
                s.interact(target);
            }
            return s.state();
        } catch (Throwable e) {
            throw new AssertionError("Fuzz seed " + seed + " failed; recent actions " + trail, e);
        }
    }

    /** Same filter as StoryWorldView.update: available objects and visible, unlocked NPCs except Nga (none while escaping). */
    private static List<String> targets(StorySession s, SceneCatalog world) {
        List<String> result = new ArrayList<>();
        for (SceneCatalog.ObjectDef o : world.scene(s.state().room()).objects) if (s.available(o)) result.add(o.id);
        if (s.state().escaping()) return result; // StoryWorldView offers no one to talk to during C-04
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
