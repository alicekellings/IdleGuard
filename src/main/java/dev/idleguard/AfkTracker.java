package dev.idleguard;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Scheduler that periodically checks every online player and warns / kicks
 * players whose last activity is older than the configured thresholds.
 */
public class AfkTracker {

    private final IdleGuard plugin;
    private final AfkState state;
    private final Set<UUID> warned = ConcurrentHashMap.newKeySet();
    private BukkitTask task;

    public AfkTracker(IdleGuard plugin) {
        this.plugin = plugin;
        this.state = new AfkState();
    }

    public AfkState getState() {
        return state;
    }

    public void mark(UUID id) {
        state.mark(id);
        warned.remove(id);
    }

    public void remove(UUID id) {
        state.remove(id);
        warned.remove(id);
    }

    public void startTask() {
        stopTask();
        long interval = Math.max(1, plugin.getConfig().getLong("check-interval", 5));
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, interval * 20L, interval * 20L);
    }

    public void stopTask() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    private void tick() {
        long kickAfter = plugin.getConfig().getLong("kick-after", 300) * 1000L;
        long warnAfter = plugin.getConfig().getLong("warn-after", 180) * 1000L;
        String kickMessage = color(plugin.getConfig().getString("kick-message", "You were kicked for being AFK."));
        String warnMessage = color(plugin.getConfig().getString("warn-message", "You have been inactive. Move or chat to stay."));

        for (Player player : plugin.getServer().getOnlinePlayers()) {
            UUID id = player.getUniqueId();
            if (isExempt(player) || !isWorldEnabled(player)) {
                continue;
            }
            if (state.afkMillis(id) == -1) {
                state.mark(id);
                continue;
            }
            long afk = state.afkMillis(id);
            if (afk >= kickAfter) {
                player.kickPlayer(kickMessage);
                remove(id);
            } else if (afk >= warnAfter && !warned.contains(id)) {
                player.sendActionBar(warnMessage);
                warned.add(id);
            }
        }
    }

    private boolean isExempt(Player player) {
        List<String> exemptions = plugin.getConfig().getStringList("exempt-permissions");
        for (String perm : exemptions) {
            if (player.hasPermission(perm)) {
                return true;
            }
        }
        return false;
    }

    private boolean isWorldEnabled(Player player) {
        List<String> worlds = plugin.getConfig().getStringList("enabled-worlds");
        if (worlds.contains("*")) {
            return true;
        }
        return worlds.contains(player.getWorld().getName());
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}