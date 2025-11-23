package com.aegisshield.anticheat.listeners;

import com.aegisshield.anticheat.AnticheatManager;
import com.aegisshield.anticheat.data.UserData;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerListener implements Listener {

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        // Initialize user data when player joins
        AnticheatManager anticheatManager = com.aegisshield.AegisShield.getInstance().getAnticheatManager();
        UserData userData = new UserData(event.getPlayer());
        anticheatManager.getUserDataMap().put(event.getPlayer().getUniqueId(), userData);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        // Clean up user data when player quits
        AnticheatManager anticheatManager = com.aegisshield.AegisShield.getInstance().getAnticheatManager();
        anticheatManager.getUserDataMap().remove(event.getPlayer().getUniqueId());
    }
}
