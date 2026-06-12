package com.revers.security.commands;

import com.revers.security.ReversSecurity;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class UnmuteCommand implements CommandExecutor {

    private final ReversSecurity plugin;

    public UnmuteCommand(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("revers.staff")) {
            sender.sendMessage(plugin.getConfigManager().message("general.no-permission"));
            return true;
        }
        if (args.length < 1) {
            sender.sendMessage(plugin.getConfigManager().message("commands.unmute"));
            return true;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
        if (!target.hasPlayedBefore() && !target.isOnline()) {
            sender.sendMessage(plugin.getConfigManager().message("general.player-not-found"));
            return true;
        }

        if (!plugin.getModerationManager().isMuted(target.getUniqueId())) {
            sender.sendMessage(plugin.getConfigManager().message("moderation.unmute-not-muted"));
            return true;
        }

        plugin.getModerationManager().unmutePlayer(target);
        sender.sendMessage(plugin.getConfigManager().message("moderation.unmute-success").replace("{player}", target.getName()));
        return true;
    }
}