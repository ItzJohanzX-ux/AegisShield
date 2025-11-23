package com.aegisshield.essentials.commands;

import com.aegisshield.utils.Config;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class HealCommand extends BaseCommand {

    @Override
    public void execute(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!isPlayer(sender)) {
            return;
        }

        if (!hasPermission(sender, "aegisshield.heal")) {
            return;
        }

        Player player = (Player) sender;
        Player target = player;

        if (args.length >= 1) {
            if (!hasPermission(sender, "aegisshield.heal.others")) {
                sender.sendMessage(Config.getMessage("no-permission"));
                return;
            }

            target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                sender.sendMessage(Config.getMessage("player-not-found"));
                return;
            }
        }

        target.setHealth(target.getMaxHealth());
        target.setFoodLevel(20);
        target.setFireTicks(0);

        if (target == player) {
            player.sendMessage(Config.getMessage("healed"));
        } else {
            player.sendMessage(Config.getMessage("healed-other").replace("%player%", target.getName()));
            target.sendMessage(Config.getMessage("healed"));
        }
    }
}
