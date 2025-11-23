package com.aegisshield;

import com.aegisshield.anticheat.AnticheatManager;
import com.aegisshield.anticheat.listeners.PacketListener;
import com.aegisshield.anticheat.listeners.PlayerListener as AnticheatPlayerListener;
import com.aegisshield.essentials.EssentialsManager;
import com.aegisshield.essentials.commands.FlyCommand;
import com.aegisshield.essentials.commands.GodCommand;
import com.aegisshield.essentials.commands.HealCommand;
import com.aegisshield.essentials.commands.TeleportCommand;
import com.aegisshield.essentials.listeners.PlayerListener as EssentialsPlayerListener;
import com.aegisshield.essentials.commands.ReloadCommand;
import com.aegisshield.utils.Config;
import com.github.retrooper.packetevents.PacketEvents;
import lombok.Getter;
import org.bukkit.command.Command;
import org.bukkit.plugin.java.JavaPlugin;

public final class AegisShield extends JavaPlugin {

    @Getter
    private static AegisShield instance;

    @Getter
    private AnticheatManager anticheatManager;

    @Getter
    private EssentialsManager essentialsManager;

    @Override
    public void onEnable() {
        instance = this;

        // Initialize configuration
        Config.init();

        // Initialize managers
        anticheatManager = new AnticheatManager();
        essentialsManager = new EssentialsManager();

        // Register essentials commands
        getCommand("fly").setExecutor(new FlyCommand());
        getCommand("god").setExecutor(new GodCommand());
        getCommand("heal").setExecutor(new HealCommand());
        getCommand("tp").setExecutor(new TeleportCommand());
        getCommand("aegisshield").setExecutor(new ReloadCommand());

        // Register listeners
        getServer().getPluginManager().registerEvents(new AnticheatPlayerListener(), this);
        getServer().getPluginManager().registerEvents(new EssentialsPlayerListener(), this);

        // Initialize PacketEvents for anticheat
        PacketEvents.getAPI().getSettings().debug(false);
        PacketEvents.getAPI().load();
        PacketEvents.getAPI().getEventManager().registerListener(new PacketListener());
        PacketEvents.getAPI().init();

        // --- NEW: Custom startup message from config ---
        getLogger().info(Config.getStartupMessage());
    }

    @Override
    public void onDisable() {
        if (PacketEvents.getAPI().isInitialized()) {
            PacketEvents.getAPI().terminate();
        }

        getLogger().info("AegisShield has been disabled.");
    }
}
