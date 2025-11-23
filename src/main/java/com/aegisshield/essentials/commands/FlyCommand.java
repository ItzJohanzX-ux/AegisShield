package com.aegisshield.essentials.commands;

import com.aegisshield.utils.Config;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class FlyCommand extends BaseCommand {

    @Override
    public void execute(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!isPlayer(sender)) {
            return;
        }

        if (!hasPermission(sender, "aegisshield.fly")) {
            return;
        }

        Player player = (Player) sender;
        Player target = player;

        if (args.length >= 1) {
            if (!hasPermission(sender, "aegisshield.fly.others")) {
                sender.sendMessage(Config.getMessage("no-permission"));
                return;
            }

            target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                sender.sendMessage(Config.getMessage("player-not-found"));
                return;
            }
        }

        com.aegisshield.AegisShield.getInstance().getEssentialsManager().toggleFly(target);
    }
}
