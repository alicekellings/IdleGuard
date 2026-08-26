package dev.idleguard;

import org.bukkit.plugin.java.JavaPlugin;

public class IdleGuard extends JavaPlugin {

    private AfkTracker tracker;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        tracker = new AfkTracker(this);
        getServer().getPluginManager().registerEvents(new PlayerActivityListener(this, tracker), this);
        getCommand("idleguard").setExecutor(new IdleGuardCommand(this));
        tracker.startTask();
        getLogger().info("IdleGuard enabled.");
    }

    @Override
    public void onDisable() {
        if (tracker != null) {
            tracker.stopTask();
        }
        getLogger().info("IdleGuard disabled.");
    }

    public AfkTracker getTracker() {
        return tracker;
    }

    public void reload() {
        reloadConfig();
        saveDefaultConfig();
        if (tracker != null) {
            tracker.startTask();
        }
    }
}