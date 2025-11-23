package com.aegisshield.utils;

import net.md_5.bungee.api.ChatColor;

public class Utils {

    public static String colorize(String message) {
        return ChatColor.translateAlternateColorCodes('&', message);
    }
}
