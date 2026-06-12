package com.revers.security.commands;

import com.revers.security.ReversSecurity;
import com.revers.security.manager.WarningManager.Warning;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import java.util.UUID;

import java.text.SimpleDateFormat;
import java.util.Date;

public class WarningsCommand implements CommandExecutor {

    private final ReversSecurity plugin;

    public WarningsCommand(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("revers.staff")) {
            sender.sendMessage(plugin.getConfigManager().message("general.no-permission"));
            return true;
        }

        if (args.length != 1) {
            sender.sendMessage(plugin.getConfigManager().message("warnings.warnings-usage"));
            return true;
        }

        String targetName = args[0];
        OfflinePlayer target = Bukkit.getOfflinePlayer(targetName);
        
        if (!target.hasPlayedBefore() && !target.isOnline()) {
            sender.sendMessage(plugin.getConfigManager().message("general.player-not-found"));
            return true;
        }

        UUID targetUuid = target.getUniqueId();
        
        // Obtener advertencias de forma asíncrona
        plugin.getWarningManager().getWarnings(targetUuid)
            .thenAccept(warnings -> {
                if (warnings.isEmpty()) {
                    sender.sendMessage(plugin.getConfigManager().message("warnings.no-warnings")
                        .replace("{player}", target.getName()));
                    return;
                }

                // Mostrar encabezado
                sender.sendMessage(plugin.getConfigManager().message("warnings.header")
                    .replace("{player}", target.getName())
                    .replace("{count}", String.valueOf(warnings.size())));

                // Mostrar cada advertencia
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
                for (Warning warning : warnings) {
                    String status = warning.isActive() ? "§aActiva" : "§cExpirada";
                    String createdDate = dateFormat.format(new Date(warning.getCreatedAt()));
                    
                    sender.sendMessage(plugin.getConfigManager().message("warnings.format")
                        .replace("{id}", String.valueOf(warning.getId()))
                        .replace("{staff}", warning.getStaffName())
                        .replace("{reason}", warning.getReason())
                        .replace("{date}", createdDate)
                        .replace("{status}", status));
                }

                // Mostrar pie
                int activeCount = (int) warnings.stream().filter(Warning::isActive).count();
                sender.sendMessage(plugin.getConfigManager().message("warnings.footer")
                    .replace("{active}", String.valueOf(activeCount))
                    .replace("{total}", String.valueOf(warnings.size())));
            });

        return true;
    }
}
