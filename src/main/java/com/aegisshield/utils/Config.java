package com.aegisshield.utils;

import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class Config {

    @Getter
    private static FileConfiguration config;

    @Getter
    private static String startupMessage;

    @Getter
    private static long alertCooldown;

    @Getter
    private static String alertMessage;

    @Getter
    private static Map<String, String> punishmentCommands;

    @Getter
    private static boolean movementCheckEnabled;

    @Getter
    private static int movementMaxViolations;

    @Getter
    private static String movementCheckName;

    @Getter
    private static String movementCheckDescription;

    @Getter
    private static boolean combatCheckEnabled;

    @Getter
    private static int combatMaxViolations;

    @Getter
    private static String combatCheckName;

    @Getter
    private static String combatCheckDescription;

    @Getter
    private static long tpTimeout;

    @Getter
    private static Map<String, String> messages;

    public static void init() {
        com.aegisshield.AegisShield.getInstance().saveDefaultConfig();
        config = com.aegisshield.AegisShield.getInstance().getConfig();

        // Load general settings
        startupMessage = config.getString("startup-message", "AegisShield Is now online and ready to");

        // Load anticheat settings
        ConfigurationSection anticheatSection = config.getConfigurationSection("anticheat");
        if (anticheatSection != null) {
            alertCooldown = anticheatSection.getLong("alert-cooldown", 5000);
            alertMessage = anticheatSection.getString("alert-message", "&c[AC] &f%player% &7failed &f%check% &7(%information%) &7[VL: %vl%]");

            punishmentCommands = new HashMap<>();
            ConfigurationSection punishmentSection = anticheatSection.getConfigurationSection("punishment-commands");
            if (punishmentSection != null) {
                for (String key : punishmentSection.getKeys(false)) {
                    punishmentCommands.put(key, punishmentSection.getString(key));
                }
            }

            ConfigurationSection checksSection = anticheatSection.getConfigurationSection("checks");
            if (checksSection != null) {
                ConfigurationSection movementSection = checksSection.getConfigurationSection("movement");
                if (movementSection != null) {
                    movementCheckEnabled = movementSection.getBoolean("enabled", true);
                    movementMaxViolations = movementSection.getInt("max-violations", 5);
                    movementCheckName = movementSection.getString("name", "Movement");
                    movementCheckDescription = movementSection.getString("description", "Checks for abnormal movement patterns");
                }

                ConfigurationSection combatSection = checksSection.getConfigurationSection("combat");
                if (combatSection != null) {
                    combatCheckEnabled = combatSection.getBoolean("enabled", true);
                    combatMaxViolations = combatSection.getInt("max-violations", 5);
                    combatCheckName = combatSection.getString("name", "Combat");
                    combatCheckDescription = combatSection.getString("description", "Checks for abnormal combat patterns");
                }
            }
        }

        // Load essentials settings
        ConfigurationSection essentialsSection = config.getConfigurationSection("essentials");
        if (essentialsSection != null) {
            tpTimeout = essentialsSection.getLong("tp-timeout", 60);

            messages = new HashMap<>();
            ConfigurationSection messagesSection = essentialsSection.getConfigurationSection("messages");
            if (messagesSection != null) {
                for (String key : messagesSection.getKeys(false)) {
                    messages.put(key, messagesSection.getString(key));
                }
            }
        }
    }

    public static String getMessage(String key) {
        return messages.getOrDefault(key, "&cMessage not found: " + key);
    }

    public static void reload() {
        com.aegisshield.AegisShield.getInstance().reloadConfig();
        init();
        com.aegisshield.AegisShield.getInstance().getLogger().info("Configuration reloaded.");
    }
}
