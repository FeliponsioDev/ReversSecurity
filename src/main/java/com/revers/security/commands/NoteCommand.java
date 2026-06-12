package com.revers.security.commands;

import com.revers.security.ReversSecurity;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.Arrays;

public class NoteCommand implements CommandExecutor {

    private final ReversSecurity plugin;

    public NoteCommand(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("revers.staff")) {
            sender.sendMessage(plugin.getConfigManager().message("general.no-permission"));
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(plugin.getConfigManager().message("commands.note"));
            return true;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
        if (!target.hasPlayedBefore() && !target.isOnline()) {
            sender.sendMessage(plugin.getConfigManager().message("general.player-not-found"));
            return true;
        }

        String note = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
        plugin.getDatabaseManager().addPlayerNote(target.getUniqueId(), sender.getName(), note);
        sender.sendMessage(plugin.getConfigManager().message("moderation.note-success")
            .replace("{player}", target.getName())
            .replace("{note}", note));
        return true;
    }
}