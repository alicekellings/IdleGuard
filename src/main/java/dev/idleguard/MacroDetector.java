package dev.idleguard;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Sliding-window macro behaviour detection (Pro). Pure logic - no Bukkit
 * dependencies, fully testable with injected timestamps.
 *
 * Heuristic: identical chat messages or commands repeated at least
 * {@code minRepeat} times inside {@code windowMs} flag the player as
 * macro-suspected. Identical repetition is the defining behaviour of
 * automation scripts; real humans very rarely type the same exact line
 * several times inside a short window.
 */
public final class MacroDetector {

    /** Immutable detection settings. */
    public static final class Settings {
        public final int minRepeat;
        public final long windowMs;

        public Settings(int minRepeat, long windowMs) {
            this.minRepeat = minRepeat;
            this.windowMs = windowMs;
        }
    }

    private final Settings settings;
    private final Map<UUID, Deque<Action>> history = new HashMap<>();

    private record Action(long timeMs, String key) {}

    public MacroDetector(Settings settings) {
        this.settings = settings;
    }

    /**
     * Records one action and returns true if this action completes a macro
     * pattern. Identical actions are keyed by their exact text.
     */
    public boolean record(UUID id, String key, long nowMs) {
        Deque<Action> queue = history.computeIfAbsent(id, k -> new ArrayDeque<>());
        queue.addLast(new Action(nowMs, key));

        long cutoff = nowMs - settings.windowMs;
        Iterator<Action> it = queue.iterator();
        while (it.hasNext()) {
            if (it.next().timeMs() < cutoff) {
                it.remove();
            } else {
                break;
            }
        }

        int same = 0;
        for (Action a : queue) {
            if (a.key().equals(key)) {
                same++;
            }
        }
        return same >= settings.minRepeat;
    }

    public void remove(UUID id) {
        history.remove(id);
    }

    public int trackedPlayers() {
        return history.size();
    }
}