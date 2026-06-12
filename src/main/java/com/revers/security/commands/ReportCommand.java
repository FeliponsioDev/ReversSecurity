package com.revers.security.commands;

import com.revers.security.ReversSecurity;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ReportCommand implements CommandExecutor {

    private final ReversSecurity plugin;
    private final Map<UUID, Long> cooldowns = new ConcurrentHashMap<>();

    public ReportCommand(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.getConfigManager().message("commands.staff"));
            return true;
        }

        if (!player.hasPermission("revers.report")) {
            player.sendMessage(plugin.getConfigManager().message("general.no-permission"));
            return true;
        }

        if (args.length < 2) {
            player.sendMessage(plugin.getConfigManager().message("report.usage"));
            return true;
        }

        Player target = resolvePlayer(args[0]);
        if (target == null) {
            player.sendMessage(plugin.getConfigManager().message("general.player-not-found"));
            return true;
        }
        if (target.equals(player)) {
            player.sendMessage(plugin.getConfigManager().message("report.self"));
            return true;
        }

        long cooldownSeconds = plugin.getConfig().getLong("modules.report.cooldown-seconds", 60);
        long remaining = cooldowns.getOrDefault(player.getUniqueId(), 0L) - System.currentTimeMillis();
        if (remaining > 0) {
            player.sendMessage(plugin.getConfigManager().message("report.cooldown")
                    .replace("{seconds}", String.valueOf(remaining / 1000)));
            return true;
        }

        String reason = String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length));
        int maxLength = plugin.getSettings().getReportMaxReasonLength();
        if (reason.length() > maxLength) {
            reason = reason.substring(0, maxLength);
        }
        Map<String, String> placeholders = Map.of(
            "reporter", player.getName(),
            "target", target.getName(),
            "reason", reason,
            "time", java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"))
        );

        String alert = plugin.getConfigManager().message("report.alert-chat", placeholders);
        plugin.getServer().getOnlinePlayers().stream()
                .filter(p -> p.hasPermission("revers.staff"))
                .forEach(p -> p.sendMessage(alert));

        plugin.getWebhookManager().sendConfiguredEmbed("report", placeholders);

        cooldowns.put(player.getUniqueId(), System.currentTimeMillis() + cooldownSeconds * 1000);
        player.sendMessage(plugin.getConfigManager().message("report.success"));
        plugin.getSoundManager().playReport(player);
        return true;
    }

    private Player resolvePlayer(String name) {
        Player exact = Bukkit.getPlayerExact(name);
        if (exact != null) return exact;
        Player partial = Bukkit.getPlayer(name);
        if (partial != null) return partial;
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.getName().equalsIgnoreCase(name)) return online;
        }
        return null;
    }
}
