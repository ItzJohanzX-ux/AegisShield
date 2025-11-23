package com.aegisshield.anticheat.data;

import com.aegisshield.anticheat.checks.Check;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
public class UserData {

    private final UUID uuid;
    private final String username;
    private final Map<Check, Integer> violations;
    private long lastUpdate;
    private double lastY;
    private long lastGroundTime;
    private long lastAttackTime;

    public UserData(Player player) {
        this.uuid = player.getUniqueId();
        this.username = player.getName();
        this.violations = new HashMap<>();
        this.lastUpdate = System.currentTimeMillis();
        this.lastY = player.getLocation().getY();
        this.lastGroundTime = System.currentTimeMillis();
        this.lastAttackTime = 0;
    }

    public int getViolations(Check check) {
        return violations.getOrDefault(check, 0);
    }

    public void addViolation(Check check) {
        violations.put(check, getViolations(check) + 1);
    }

    public void clearViolations(Check check) {
        violations.remove(check);
    }

    public void clearAllViolations() {
        violations.clear();
    }
}
