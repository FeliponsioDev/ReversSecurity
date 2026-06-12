package com.revers.security.commands;

import com.revers.security.ReversSecurity;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;

public class BanCommand implements CommandExecutor {

    private final ReversSecurity plugin;

    public BanCommand(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("revers.admin")) {
            sender.sendMessage(plugin.getConfigManager().message("general.no-permission"));
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(plugin.getConfigManager().message("commands.ban"));
            return true;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
        if (!target.hasPlayedBefore() && !target.isOnline()) {
            sender.sendMessage(plugin.getConfigManager().message("general.player-not-found"));
            return true;
        }

        String reason = String.join(" ", Arrays.copyOfRange(args, 1, args.length));

        plugin.getModerationManager().banPlayer(target, sender.getName(), reason);
        sender.sendMessage(plugin.getConfigManager().message("moderation.ban-success").replace("{player}", target.getName()));
        if (sender instanceof Player staff) {
            plugin.getSoundManager().playReport(staff);
        }
        return true;
    }
}
