package com.aegisshield.essentials.listeners;

import com.aegisshield.essentials.EssentialsManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerListener implements Listener {

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // Initialize player data
        EssentialsManager essentialsManager = com.aegisshield.AegisShield.getInstance().getEssentialsManager();
        essentialsManager.getFlyMap().putIfAbsent(player.getUniqueId(), false);
        essentialsManager.getGodMap().putIfAbsent(player.getUniqueId(), false);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        // Clean up player data
        EssentialsManager essentialsManager = com.aegisshield.AegisShield.getInstance().getEssentialsManager();
        essentialsManager.getFlyMap().remove(player.getUniqueId());
        essentialsManager.getGodMap().remove(player.getUniqueId());
        essentialsManager.getTeleportRequests().remove(player.getUniqueId());
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();

            // Cancel damage if player is in god mode
            if (com.aegisshield.AegisShield.getInstance().getEssentialsManager().isGod(player)) {
                event.setCancelled(true);
            }
        }
    }
}
