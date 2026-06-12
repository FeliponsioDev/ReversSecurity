package com.revers.security.commands;

import com.revers.security.ReversSecurity;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class StaffSosCommand implements CommandExecutor {

    private final ReversSecurity plugin;
    private final Map<UUID, Long> cooldowns = new ConcurrentHashMap<>();

    public StaffSosCommand(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.getConfigManager().message("commands.staff"));
            return true;
        }

        if (!player.hasPermission("revers.staff")) {
            player.sendMessage(plugin.getConfigManager().message("general.no-permission"));
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(plugin.getConfigManager().message("staff-sos.usage"));
            return true;
        }

        long cooldownSeconds = plugin.getSettings().getStaffSosCooldownSeconds();
        if (cooldownSeconds > 0) {
            long remaining = cooldowns.getOrDefault(player.getUniqueId(), 0L) - System.currentTimeMillis();
            if (remaining > 0) {
                player.sendMessage(plugin.getConfigManager().message("staff-sos.cooldown")
                        .replace("{seconds}", String.valueOf(remaining / 1000)));
                return true;
            }
        }

        String reason = String.join(" ", args);
        Map<String, String> placeholders = Map.of(
            "player", player.getName(),
            "reason", reason,
            "time", java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"))
        );

        String alert = plugin.getConfigManager().message("staff-sos.alert-chat", placeholders);
        plugin.getServer().getOnlinePlayers().stream()
                .filter(p -> p.hasPermission("revers.staff"))
                .forEach(p -> p.sendMessage(alert));

        plugin.getWebhookManager().sendConfiguredEmbed("staff-sos", placeholders);

        if (cooldownSeconds > 0) {
            cooldowns.put(player.getUniqueId(), System.currentTimeMillis() + cooldownSeconds * 1000);
        }
        player.sendMessage(plugin.getConfigManager().message("staff-sos.sent"));
        plugin.getSoundManager().playSos(player);
        return true;
    }
}
