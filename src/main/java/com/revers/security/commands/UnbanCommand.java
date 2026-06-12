package com.revers.security.commands;

import com.revers.security.ReversSecurity;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class UnbanCommand implements CommandExecutor {

    private final ReversSecurity plugin;

    public UnbanCommand(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("revers.admin")) {
            sender.sendMessage(plugin.getConfigManager().message("general.no-permission"));
            return true;
        }
        if (args.length < 1) {
            sender.sendMessage(plugin.getConfigManager().message("commands.unban"));
            return true;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
        if (!target.hasPlayedBefore() && !target.isOnline()) {
            sender.sendMessage(plugin.getConfigManager().message("general.player-not-found"));
            return true;
        }

        boolean unbanned = plugin.getModerationManager().unbanPlayer(target);
        if (unbanned) {
            sender.sendMessage(plugin.getConfigManager().message("moderation.unban-success").replace("{player}", target.getName()));
        } else {
            sender.sendMessage(plugin.getConfigManager().message("moderation.unban-error").replace("{player}", target.getName()));
        }
        return true;
    }
}