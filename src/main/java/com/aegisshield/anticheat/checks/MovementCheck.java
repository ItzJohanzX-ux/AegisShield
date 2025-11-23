package com.aegisshield.anticheat.checks;

import com.aegisshield.anticheat.data.UserData;
import com.aegisshield.utils.Config;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerFlying;
import org.bukkit.entity.Player;

public class MovementCheck extends Check {

    public MovementCheck() {
        super(Config.getMovementCheckName(), Config.getMovementCheckDescription(), Config.isMovementCheckEnabled(), Config.getMovementMaxViolations());
    }

    public void handle(PacketReceiveEvent event, Player player) {
        if (event.getPacketType() != PacketType.Play.Client.PLAYER_POSITION &&
            event.getPacketType() != PacketType.Play.Client.PLAYER_POSITION_AND_ROTATION) {
            return;
        }

        UserData data = com.aegisshield.AegisShield.getInstance().getAnticheatManager().getUserData(player);
        WrapperPlayClientPlayerFlying flying = new WrapperPlayClientPlayerFlying(event);

        // Simple fly check
        if (!player.isFlying() && !player.getAllowFlight() && !player.isInsideVehicle()) {
            double deltaY = flying.getLocation().getY() - data.getLastY();

            // Check if player is moving upwards without jumping
            if (deltaY > 0.0 && !player.isOnGround() && System.currentTimeMillis() - data.getLastGroundTime() > 1000) {
                com.aegisshield.AegisShield.getInstance().getAnticheatManager().handleViolation(player, this, " deltaY: " + deltaY);
            }

            // Check for abnormal fall speed
            if (deltaY < -0.5 && player.getFallDistance() <= 0) {
                com.aegisshield.AegisShield.getInstance().getAnticheatManager().handleViolation(player, this, "Fall speed: " + deltaY);
            }
        }

        // Update last position
        data.setLastY(flying.getLocation().getY());
        data.setLastUpdate(System.currentTimeMillis());
    }
}
