package dev.idleguard;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pure AFK state bookkeeping: last-activity timestamps per player.
 * Thread-safe by design (chat/command events arrive on the async thread).
 */
public class AfkState {

    private final Map<UUID, Long> lastActivity = new ConcurrentHashMap<>();

    /** Records activity now. Returns true if this player previously had no entry. */
    public void mark(UUID id) {
        lastActivity.put(id, System.currentTimeMillis());
    }

    /** Removes all state for a player (on quit/kick). */
    public void remove(UUID id) {
        lastActivity.remove(id);
    }

    /** Milliseconds since the last recorded activity, or -1 if unknown. */
    public long afkMillis(UUID id) {
        Long last = lastActivity.get(id);
        return last == null ? -1 : System.currentTimeMillis() - last;
    }

    public int size() {
        return lastActivity.size();
    }
}