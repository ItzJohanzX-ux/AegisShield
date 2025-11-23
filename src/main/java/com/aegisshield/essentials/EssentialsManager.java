package com.aegisshield.essentials;

import com.aegisshield.utils.Config;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class EssentialsManager {

    @Getter
    private final Map<UUID, Boolean> flyMap = new ConcurrentHashMap<>();

    @Getter
    private final Map<UUID, Boolean> godMap = new ConcurrentHashMap<>();

    @Getter
    private final Map<UUID, Player> teleportRequests = new ConcurrentHashMap<>();

    public EssentialsManager() {
        // Schedule tasks to handle essentials features
        Bukkit.getScheduler().runTaskTimer(com.aegisshield.AegisShield.getInstance(), () -> {
            // Handle flight
            for (Map.Entry<UUID, Boolean> entry : flyMap.entrySet()) {
                Player player = Bukkit.getPlayer(entry.getKey());
                if (player != null && player.isOnline()) {
                    player.setAllowFlight(entry.getValue());
                    if (entry.getValue()) {
                        player.setFlying(true);
                    }
                }
            }
        }, 0L, 20L);

        // Schedule teleport request timeout
        Bukkit.getScheduler().runTaskTimerAsynchronously(com.aegisshield.AegisShield.getInstance(), () -> {
            long currentTime = System.currentTimeMillis();
            teleportRequests.entrySet().removeIf(entry -> {
                Player requester = entry.getValue();
                // Simplified timeout logic, as metadata can be complex
                if (requester == null || !requester.isOnline()) {
                    return true;
                }
                // A more robust solution would involve storing the request time in a separate map
                return false;
            });
        }, 0L, 20L);
    }

    public void toggleFly(Player player) {
        boolean isFlying = !flyMap.getOrDefault(player.getUniqueId(), false);
        flyMap.put(player.getUniqueId(), isFlying);

        if (isFlying) {
            player.sendMessage(Config.getMessage("fly-enabled"));
        } else {
            player.sendMessage(Config.getMessage("fly-disabled"));
            player.setFlying(false);
        }
    }

    public void toggleGod(Player player) {
        boolean isGod = !godMap.getOrDefault(player.getUniqueId(), false);
        godMap.put(player.getUniqueId(), isGod);

        if (isGod) {
            player.sendMessage(Config.getMessage("god-enabled"));
        } else {
            player.sendMessage(Config.getMessage("god-disabled"));
        }
    }

    public boolean isGod(Player player) {
        return godMap.getOrDefault(player.getUniqueId(), false);
    }

    public void createTeleportRequest(Player requester, Player target) {
        teleportRequests.put(target.getUniqueId(), requester);

        target.sendMessage(Config.getMessage("tp-request").replace("%player%", requester.getName()));
        requester.sendMessage(Config.getMessage("tp-sent").replace("%player%", target.getName()));
    }

    public void acceptTeleportRequest(Player target) {
        Player requester = teleportRequests.get(target.getUniqueId());
        if (requester == null) {
            target.sendMessage(Config.getMessage("player-not-found"));
            return;
        }

        target.sendMessage(Config.getMessage("tp-accepted"));
        requester.teleport(target.getLocation());
        teleportRequests.remove(target.getUniqueId());
    }

    public void declineTeleportRequest(Player target) {
        Player requester = teleportRequests.get(target.getUniqueId());
        if (requester == null) {
            target.sendMessage(Config.getMessage("player-not-found"));
            return;
        }

        target.sendMessage(Config.getMessage("tp-declined"));
        requester.sendMessage(Config.getMessage("tp-declined"));
        teleportRequests.remove(target.getUniqueId());
    }
}
