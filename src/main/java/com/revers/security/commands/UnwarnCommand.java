package com.revers.security.commands;

import com.revers.security.ReversSecurity;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class UnwarnCommand implements CommandExecutor {

    private final ReversSecurity plugin;

    public UnwarnCommand(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("revers.admin")) {
            sender.sendMessage(plugin.getConfigManager().message("general.no-permission"));
            return true;
        }

        if (args.length < 1) {
            sender.sendMessage(plugin.getConfigManager().message("warnings.unwarn-usage"));
            return true;
        }

        String targetName = args[0];
        OfflinePlayer target = Bukkit.getOfflinePlayer(targetName);
        
        if (!target.hasPlayedBefore() && !target.isOnline()) {
            sender.sendMessage(plugin.getConfigManager().message("general.player-not-found"));
            return true;
        }

        String staffName = sender instanceof Player ? ((Player) sender).getName() : "Console";

        // Determinar si es por ID o "última"
        if (args.length >= 2) {
            try {
                int warningId = Integer.parseInt(args[1]);
                removeWarningById(sender, target, warningId, staffName);
            } catch (NumberFormatException e) {
                if (args[1].equalsIgnoreCase("última") || args[1].equalsIgnoreCase("last")) {
                    removeLastWarning(sender, target, staffName);
                } else {
                    sender.sendMessage(plugin.getConfigManager().message("warnings.invalid-id"));
                }
            }
        } else {
            // Por defecto remover la última
            removeLastWarning(sender, target, staffName);
        }

        return true;
    }

    private void removeWarningById(CommandSender sender, OfflinePlayer target, int warningId, String staffName) {
        plugin.getWarningManager().removeWarning(target.getUniqueId(), warningId)
            .thenAccept(success -> {
                if (success) {
                    sender.sendMessage(plugin.getConfigManager().message("warnings.unwarn-success-id")
                        .replace("{player}", target.getName())
                        .replace("{id}", String.valueOf(warningId)));
                    
                    // Notificar al jugador si está online
                    if (target.isOnline()) {
                        target.getPlayer().sendMessage(plugin.getConfigManager().message("warnings.unwarn-received")
                            .replace("{staff}", staffName)
                            .replace("{id}", String.valueOf(warningId)));
                    }
                } else {
                    sender.sendMessage(plugin.getConfigManager().message("warnings.unwarn-not-found")
                        .replace("{id}", String.valueOf(warningId)));
                }
            });
    }

    private void removeLastWarning(CommandSender sender, OfflinePlayer target, String staffName) {
        plugin.getWarningManager().removeLastWarning(target.getUniqueId())
            .thenAccept(success -> {
                if (success) {
                    sender.sendMessage(plugin.getConfigManager().message("warnings.unwarn-success-last")
                        .replace("{player}", target.getName()));
                    
                    // Notificar al jugador si está online
                    if (target.isOnline()) {
                        target.getPlayer().sendMessage(plugin.getConfigManager().message("warnings.unwarn-received-last")
                            .replace("{staff}", staffName));
                    }
                } else {
                    sender.sendMessage(plugin.getConfigManager().message("warnings.no-warnings-to-remove")
                        .replace("{player}", target.getName()));
                }
            });
    }
}
