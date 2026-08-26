package dev.idleguard;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class IdleGuardCommand implements CommandExecutor {

    private final IdleGuard plugin;

    public IdleGuardCommand(IdleGuard plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("status")) {
            int tracked = plugin.getTracker().getState().size();
            sender.sendMessage("IdleGuard v" + plugin.getPluginMeta().getVersion() + " - tracking " + tracked + " players.");
            sender.sendMessage("  - Multi-signal activity detection: enabled");
            sender.sendMessage("  - Macro behaviour detection: PRO feature - get IdleGuard Pro at " + plugin.getConfig().getString("pro-store-link", "your store link"));
            return true;
        }
        if (args[0].equalsIgnoreCase("reload")) {
            plugin.reload();
            sender.sendMessage("IdleGuard config reloaded.");
            return true;
        }
        sender.sendMessage("Usage: /idleguard <reload|status>");
        return true;
    }
}