package com.revers.security.commands;

import com.revers.security.ReversSecurity;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;

public class FreezeCommand implements CommandExecutor {

    private final ReversSecurity plugin;

    public FreezeCommand(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("revers.staff")) {
            sender.sendMessage(plugin.getConfigManager().message("general.no-permission"));
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(plugin.getConfigManager().message("commands.freeze"));
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            sender.sendMessage(plugin.getConfigManager().message("general.player-not-found"));
            return true;
        }

        if (plugin.getModerationManager().isFrozen(target.getUniqueId())) {
            plugin.getModerationManager().unfreezePlayer(target);
            sender.sendMessage(plugin.getConfigManager().message("moderation.freeze-disabled").replace("{player}", target.getName()));
            target.sendMessage(plugin.getConfigManager().message("moderation.you-unfrozen"));
            plugin.getSoundManager().playUnfreeze(target);
            return true;
        }

        String reason = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
        plugin.getModerationManager().freezePlayer(target, sender.getName(), reason);
        sender.sendMessage(plugin.getConfigManager().message("moderation.freeze-enabled").replace("{player}", target.getName()));
        target.sendMessage(plugin.getConfigManager().message("moderation.you-frozen"));
        plugin.getSoundManager().playFreeze(target);
        return true;
    }
}
