package com.aegisshield.anticheat;

import com.aegisshield.anticheat.checks.Check;
import com.aegisshield.anticheat.checks.CombatCheck;
import com.aegisshield.anticheat.checks.MovementCheck;
import com.aegisshield.anticheat.data.UserData;
import com.aegisshield.utils.Config;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AnticheatManager {

    @Getter
    private final Map<UUID, UserData> userDataMap = new ConcurrentHashMap<>();

    @Getter
    private final List<Check> checks = new ArrayList<>();

    @Getter
    private final Map<UUID, Long> lastAlertTime = new HashMap<>();

    public AnticheatManager() {
        // Initialize checks from config
        checks.add(new MovementCheck());
        checks.add(new CombatCheck());

        // Schedule data cleanup task
        Bukkit.getScheduler().runTaskTimerAsynchronously(com.aegisshield.AegisShield.getInstance(), () -> {
            long currentTime = System.currentTimeMillis();
            userDataMap.entrySet().removeIf(entry -> currentTime - entry.getValue().getLastUpdate() > 60000); // Remove data for players not updated in 1 minute
        }, 1200L, 1200L); // Run every minute
    }

    public UserData getUserData(Player player) {
        return userDataMap.computeIfAbsent(player.getUniqueId(), k -> new UserData(player));
    }

    public void handleViolation(Player player, Check check, String information) {
        if (player.hasPermission("aegisshield.bypass")) {
            return;
        }

        UserData data = getUserData(player);
        data.addViolation(check);

        // Alert staff
        long currentTime = System.currentTimeMillis();
        Long lastAlert = lastAlertTime.get(player.getUniqueId());

        if (lastAlert == null || currentTime - lastAlert > Config.getAlertCooldown()) {
            lastAlertTime.put(player.getUniqueId(), currentTime);

            String alertMessage = Config.getAlertMessage()
                    .replace("%player%", player.getName())
                    .replace("%check%", check.getName())
                    .replace("%information%", information)
                    .replace("%vl%", String.valueOf(data.getViolations(check)));

            Bukkit.getOnlinePlayers().stream()
                    .filter(staff -> staff.hasPermission("aegisshield.admin"))
                    .forEach(staff -> staff.sendMessage(alertMessage));

            // Log to console
            Bukkit.getConsoleSender().sendMessage(alertMessage);
        }

        // Handle punishments
        if (data.getViolations(check) >= check.getMaxViolations()) {
            String punishmentCommand = Config.getPunishmentCommands().get(check.getName());
            if (punishmentCommand != null) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), punishmentCommand.replace("%player%", player.getName()));
            }
        }
    }
}
