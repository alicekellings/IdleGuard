package dev.idleguard;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.security.SecureRandom;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pro integration: feeds chat/command events into the MacroDetector and
 * enforces the configured action (kick or captcha) when a pattern is found.
 */
public class MacroHandler {

    private record Captcha(String code, long issuedAtMs) {}

    private final IdleGuard plugin;
    private MacroDetector detector;
    private final Map<UUID, Captcha> captchas = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();
    private BukkitTask captchaTask;

    public MacroHandler(IdleGuard plugin) {
        this.plugin = plugin;
        int minRepeat = plugin.getConfig().getInt("pro-macro-detection.min-repeat", 4);
        long windowMs = plugin.getConfig().getLong("pro-macro-detection.window-seconds", 60) * 1000L;
        this.detector = new MacroDetector(new MacroDetector.Settings(minRepeat, windowMs));
    }

    public boolean isEnabled() {
        return plugin.getConfig().getBoolean("pro-macro-detection.enabled", false);
    }

    /** Rebuilds the detector from the current config. */
    public void reload() {
        int minRepeat = plugin.getConfig().getInt("pro-macro-detection.min-repeat", 4);
        long windowMs = plugin.getConfig().getLong("pro-macro-detection.window-seconds", 60) * 1000L;
        this.detector = new MacroDetector(new MacroDetector.Settings(minRepeat, windowMs));
        captchas.clear();
    }

    /** Records an action and enforces the configured action when a pattern completes. */
    public boolean recordAndEnforce(Player player, String key) {
        if (!isEnabled() || captchas.containsKey(player.getUniqueId())) {
            return false;
        }
        boolean suspect = detector.record(player.getUniqueId(), key, System.currentTimeMillis());
        if (suspect) {
            enforce(player);
        }
        return suspect;
    }

    public void onChat(Player player, String message) {
        UUID id = player.getUniqueId();
        Captcha pending = captchas.get(id);
        if (pending != null) {
            if (message.trim().equals(pending.code())) {
                captchas.remove(id);
                player.sendActionBar(color("&a[IdleGuard] Captcha passed. Welcome back."));
            } else {
                player.sendActionBar(color("&c[IdleGuard] Wrong code. Type the shown code to confirm you are present."));
            }
            return;
        }
        recordAndEnforce(player, "chat:" + message);
    }

    public void onCommand(Player player, String command) {
        recordAndEnforce(player, "cmd:" + command);
    }

    private void enforce(Player player) {
        UUID id = player.getUniqueId();
        String action = plugin.getConfig().getString("pro-macro-detection.action", "kick");
        // chat events arrive on the async thread; Bukkit requires player
        // interactions (kick, action bar) on the main server thread.
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            Player p = plugin.getServer().getPlayer(id);
            if (p == null) {
                return;
            }
            if ("captcha".equalsIgnoreCase(action)) {
                startCaptcha(p);
            } else {
                String message = plugin.getConfig().getString("pro-macro-detection.kick-message",
                        "You were kicked for suspected macro automation.");
                p.kickPlayer(color(message));
            }
        });
    }

    private void startCaptcha(Player player) {
        String code = String.format("%04d", random.nextInt(10000));
        captchas.put(player.getUniqueId(), new Captcha(code, System.currentTimeMillis()));
        player.sendActionBar(color("&e[IdleGuard] &fType this code in chat to confirm you are present: &6" + code));
    }

    /** Periodically kicks players who never answered their captcha. */
    public void startTask() {
        stopTask();
        long timeoutMs = plugin.getConfig().getLong("pro-macro-detection.captcha-timeout-seconds", 30) * 1000L;
        long interval = Math.max(1, timeoutMs / 2000);
        captchaTask = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            long now = System.currentTimeMillis();
            for (Map.Entry<UUID, Captcha> e : captchas.entrySet()) {
                if (now - e.getValue().issuedAtMs() >= timeoutMs) {
                    Player p = plugin.getServer().getPlayer(e.getKey());
                    captchas.remove(e.getKey());
                    if (p != null) {
                        p.kickPlayer(color("&cYou did not pass the IdleGuard captcha."));
                    }
                }
            }
        }, interval * 20L, interval * 20L);
    }

    public void stopTask() {
        if (captchaTask != null) {
            captchaTask.cancel();
            captchaTask = null;
        }
    }

    public void remove(Player player) {
        captchas.remove(player.getUniqueId());
        detector.remove(player.getUniqueId());
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}