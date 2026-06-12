package com.revers.security.commands;

import com.revers.security.ReversSecurity;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;

public class WarnCommand implements CommandExecutor {

    private final ReversSecurity plugin;

    public WarnCommand(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("revers.staff")) {
            sender.sendMessage(plugin.getConfigManager().message("general.no-permission"));
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(plugin.getConfigManager().message("warnings.warn-usage"));
            return true;
        }

        String targetName = args[0];
        String reason = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
        String staffName = sender instanceof Player ? ((Player) sender).getName() : "Console";

        // Buscar jugador
        OfflinePlayer target = Bukkit.getOfflinePlayer(targetName);
        if (!target.hasPlayedBefore() && !target.isOnline()) {
            sender.sendMessage(plugin.getConfigManager().message("general.player-not-found"));
            return true;
        }

        // Agregar advertencia de forma asíncrona
        plugin.getWarningManager().addWarning(target, staffName, reason)
            .thenAccept(success -> {
                if (success) {
                    sender.sendMessage(plugin.getConfigManager().message("warnings.warn-success")
                        .replace("{player}", target.getName())
                        .replace("{reason}", reason));
                    
                    // Notificar al jugador si está online
                    if (target.isOnline()) {
                        Player online = target.getPlayer();
                        online.sendMessage(plugin.getConfigManager().message("warnings.warn-received")
                            .replace("{staff}", staffName)
                            .replace("{reason}", reason));
                        plugin.getSoundManager().playWarn(online);
                    }
                    
                    // Verificar conteo de advertencias
                    int warningCount = plugin.getWarningManager().getActiveWarningCount(target.getUniqueId());
                    if (warningCount >= plugin.getSettings().getWarningThreshold()) {
                        sender.sendMessage(plugin.getConfigManager().message("warnings.threshold-reached")
                            .replace("{player}", target.getName())
                            .replace("{count}", String.valueOf(warningCount)));
                    }
                } else {
                    sender.sendMessage(plugin.getConfigManager().message("warnings.warn-error"));
                }
            });

        return true;
    }
}
