package com.revers.security.commands;

import com.revers.security.ReversSecurity;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.Map;

public class ReversCommand implements CommandExecutor {

    private final ReversSecurity plugin;

    public ReversCommand(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("revers.admin")) {
            sender.sendMessage(plugin.getConfigManager().message("general.no-permission"));
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            plugin.reloadPluginConfiguration();
            sender.sendMessage(plugin.getConfigManager().message("general.reload-success", Map.of("player", sender.getName())));
            return true;
        }

        sender.sendMessage(plugin.getConfigManager().message("general.usage-revers"));
        return true;
    }
}
