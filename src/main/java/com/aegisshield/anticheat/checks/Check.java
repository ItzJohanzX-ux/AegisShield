package com.aegisshield.anticheat.checks;

public abstract class Check {

    private final String name;
    private final String description;
    private final boolean enabled;
    private final int maxViolations;

    public Check(String name, String description, boolean enabled, int maxViolations) {
        this.name = name;
        this.description = description;
        this.enabled = enabled;
        this.maxViolations = maxViolations;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public int getMaxViolations() {
        return maxViolations;
    }
}
