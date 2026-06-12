package com.revers.security.commands;

import com.revers.security.ReversSecurity;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.Arrays;

public class MuteCommand implements CommandExecutor {

    private final ReversSecurity plugin;

    public MuteCommand(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("revers.staff")) {
            sender.sendMessage(plugin.getConfigManager().message("general.no-permission"));
            return true;
        }
        if (args.length < 3) {
            sender.sendMessage(plugin.getConfigManager().message("commands.mute"));
            return true;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
        if (!target.hasPlayedBefore() && !target.isOnline()) {
            sender.sendMessage(plugin.getConfigManager().message("general.player-not-found"));
            return true;
        }

        long minutes;
        try {
            minutes = Long.parseLong(args[1]);
        } catch (NumberFormatException exception) {
            sender.sendMessage(plugin.getConfigManager().message("general.invalid-time"));
            return true;
        }
        String reason = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
        plugin.getModerationManager().mutePlayer(target, sender.getName(), reason, minutes * 60_000L);
        sender.sendMessage(plugin.getConfigManager().message("moderation.mute-success").replace("{player}", target.getName()));
        return true;
    }
}
