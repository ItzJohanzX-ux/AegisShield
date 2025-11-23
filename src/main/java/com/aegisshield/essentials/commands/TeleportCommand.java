package com.aegisshield.essentials.commands;

import com.aegisshield.utils.Config;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class TeleportCommand extends BaseCommand {

    @Override
    public void execute(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!isPlayer(sender)) {
            return;
        }

        if (!hasPermission(sender, "aegisshield.tp")) {
            return;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            player.sendMessage(Config.getMessage("invalid-usage").replace("%usage%", "/tp <player> [player]"));
            return;
        }

        if (args.length == 1) {
            // Teleport to player
            Player target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                player.sendMessage(Config.getMessage("player-not-found"));
                return;
            }

            if (!hasPermission(sender, "aegisshield.tp.others")) {
                sender.sendMessage(Config.getMessage("no-permission"));
                return;
            }

            player.teleport(target.getLocation());
            return;
        }

        if (args.length == 2) {
            // Teleport player to player
            if (!hasPermission(sender, "aegisshield.tp.others")) {
                sender.sendMessage(Config.getMessage("no-permission"));
                return;
            }

            Player from = Bukkit.getPlayer(args[0]);
            Player to = Bukkit.getPlayer(args[1]);

            if (from == null || to == null) {
                player.sendMessage(Config.getMessage("player-not-found"));
                return;
            }

            from.teleport(to.getLocation());
            return;
        }
    }
}
