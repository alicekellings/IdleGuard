package dev.idleguard;

import org.bukkit.ChatColor;

/** Shared '&' color-code translation (Bukkit standard). */
final class ColorUtil {

    private ColorUtil() {
    }

    static String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
