package com.aegisshield.anticheat.checks;

import com.aegisshield.anticheat.data.UserData;
import com.aegisshield.utils.Config;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class CombatCheck extends Check implements Listener {

    public CombatCheck() {
        super(Config.getCombatCheckName(), Config.getCombatCheckDescription(), Config.isCombatCheckEnabled(), Config.getCombatMaxViolations());
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getDamager();
        Entity entity = event.getEntity();

        // Simple reach check
        double distance = player.getLocation().distance(entity.getLocation());
        double maxReach = 3.5; // Default max reach

        if (distance > maxReach) {
            com.aegisshield.AegisShield.getInstance().getAnticheatManager().handleViolation(player, this, "Reach: " + distance);
        }

        // Simple CPS (Clicks Per Second) check
        UserData data = com.aegisshield.AegisShield.getInstance().getAnticheatManager().getUserData(player);
        long currentTime = System.currentTimeMillis();

        if (data.getLastAttackTime() > 0) {
            long timeDiff = currentTime - data.getLastAttackTime();
            if (timeDiff < 100) { // Less than 100ms between attacks
                com.aegisshield.AegisShield.getInstance().getAnticheatManager().handleViolation(player, this, "CPS too high: " + (1000 / timeDiff));
            }
        }

        data.setLastAttackTime(currentTime);
    }
}
