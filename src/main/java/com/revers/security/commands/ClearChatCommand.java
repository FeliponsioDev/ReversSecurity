package com.revers.security.commands;

import com.revers.security.ReversSecurity;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ClearChatCommand implements CommandExecutor {

    private final ReversSecurity plugin;

    public ClearChatCommand(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("revers.staff")) {
            sender.sendMessage(plugin.getConfigManager().message("general.no-permission"));
            return true;
        }
        if (args.length > 0) {
            sender.sendMessage(plugin.getConfigManager().message("commands.clearchat"));
            return true;
        }

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!player.hasPermission("revers.staff")) {
                for (int i = 0; i < 150; i++) {
                    player.sendMessage("");
                }
            }
        }

        Bukkit.broadcast(plugin.getConfigManager().message("moderation.clearchat-broadcast")
            .replace("{player}", sender.getName()), "revers.staff");
        return true;
    }
}