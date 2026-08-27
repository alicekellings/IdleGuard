package dev.idleguard;

import org.bukkit.plugin.java.JavaPlugin;

public class IdleGuard extends JavaPlugin {

    private AfkTracker tracker;
    private MacroHandler macroHandler;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        tracker = new AfkTracker(this);
        macroHandler = new MacroHandler(this);
        getServer().getPluginManager().registerEvents(new PlayerActivityListener(this, tracker, macroHandler), this);
        getCommand("idleguard").setExecutor(new IdleGuardCommand(this));
        tracker.startTask();
        macroHandler.startTask();
        getLogger().info("IdleGuard enabled.");
    }

    @Override
    public void onDisable() {
        if (tracker != null) {
            tracker.stopTask();
        }
        if (macroHandler != null) {
            macroHandler.stopTask();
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
        if (macroHandler != null) {
            macroHandler.stopTask();
            macroHandler.reload();
            macroHandler.startTask();
        }
    }
}