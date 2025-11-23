package com.aegisshield.anticheat.listeners;

import com.aegisshield.anticheat.checks.MovementCheck;
import com.aegisshield.anticheat.data.UserData;
import com.aegisshield.utils.Config;
import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerFlying;
import org.bukkit.entity.Player;

public class PacketListener extends PacketListenerAbstract {

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacketType() == PacketType.Play.Client.PLAYER_POSITION ||
            event.getPacketType() == PacketType.Play.Client.PLAYER_POSITION_AND_ROTATION) {

            Player player = (Player) event.getPlayer();
            if (player == null) {
                return;
            }

            UserData data = com.aegisshield.AegisShield.getInstance().getAnticheatManager().getUserData(player);
            MovementCheck movementCheck = (MovementCheck) com.aegisshield.AegisShield.getInstance().getAnticheatManager().getChecks()
                    .stream().filter(check -> check instanceof MovementCheck).findFirst().orElse(null);

            if (movementCheck != null && movementCheck.isEnabled()) {
                movementCheck.handle(event, player);
            }
        }
    }
}
