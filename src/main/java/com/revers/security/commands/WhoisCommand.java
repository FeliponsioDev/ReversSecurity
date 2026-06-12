package com.revers.security.commands;

import com.revers.security.ReversSecurity;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class WhoisCommand implements CommandExecutor {

    private final ReversSecurity plugin;

    public WhoisCommand(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("revers.staff")) {
            sender.sendMessage(plugin.getConfigManager().message("general.no-permission"));
            return true;
        }

        if (args.length < 1) {
            sender.sendMessage(plugin.getConfigManager().message("commands.whois"));
            return true;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
        if (!target.hasPlayedBefore() && !target.isOnline()) {
            sender.sendMessage(plugin.getConfigManager().message("general.player-not-found"));
            return true;
        }

        UUID uuid = target.getUniqueId();
        String name = target.getName() != null ? target.getName() : args[0];

        String status;
        String gamemode = "---";
        String world = "---";
        String coords = "---";
        String ping = "---";
        String health = "---";
        String food = "---";

        Player online = target.getPlayer();
        if (target.isOnline() && online != null) {
            status = plugin.getConfigManager().message("whois.online");
            gamemode = online.getGameMode().name();
            world = online.getWorld().getName();
            coords = String.format("%.0f, %.0f, %.0f",
                online.getLocation().getX(), online.getLocation().getY(), online.getLocation().getZ());
            ping = String.valueOf(online.getPing());
            health = String.format("%.1f", online.getHealth()) + "/" + online.getMaxHealth();
            food = online.getFoodLevel() + "/20";
        } else {
            status = plugin.getConfigManager().message("whois.offline");
        }

        boolean muted = plugin.getModerationManager().isMuted(uuid);
        boolean frozen = plugin.getModerationManager().isFrozen(uuid);
        int warnings = plugin.getWarningManager().getActiveWarningCount(uuid);

        List<Map<String, String>> bans = plugin.getDatabaseManager().getPlayerSanctions(uuid, "BAN");
        List<Map<String, String>> mutes = plugin.getDatabaseManager().getPlayerSanctions(uuid, "MUTE");
        List<Map<String, String>> kicks = plugin.getDatabaseManager().getPlayerSanctions(uuid, "KICK");
        List<Map<String, String>> warns = plugin.getDatabaseManager().getPlayerWarnings(uuid);
        List<Map<String, String>> notes = plugin.getDatabaseManager().getPlayerNotes(uuid);

        String totalSanctions = String.valueOf(bans.size() + mutes.size() + kicks.size() + warns.size());

        sender.sendMessage(plugin.getConfigManager().message("whois.header")
            .replace("{player}", name)
            .replace("{uuid}", uuid.toString()));
        sender.sendMessage(plugin.getConfigManager().message("whois.status")
            .replace("{status}", status)
            .replace("{ping}", ping)
            .replace("{health}", health)
            .replace("{food}", food)
            .replace("{gamemode}", gamemode)
            .replace("{world}", world)
            .replace("{coords}", coords));
        sender.sendMessage(plugin.getConfigManager().message("whois.sanctions")
            .replace("{muted}", muted ? "§cSí" : "§aNo")
            .replace("{frozen}", frozen ? "§cSí" : "§aNo")
            .replace("{warnings}", String.valueOf(warnings))
            .replace("{total}", totalSanctions));
        sender.sendMessage(plugin.getConfigManager().message("whois.notes-count")
            .replace("{notes}", String.valueOf(notes.size())));

        Map<String, String> latestBan = bans.isEmpty() ? null : bans.get(0);
        if (latestBan != null) {
            long createdAt = Long.parseLong(latestBan.getOrDefault("created_at", "0"));
            String date = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date(createdAt));
            String isActive = "1".equals(latestBan.get("active")) ? "§aActivo" : "§7Inactivo";
            sender.sendMessage(plugin.getConfigManager().message("whois.last-ban")
                .replace("{reason}", latestBan.getOrDefault("reason", "-"))
                .replace("{staff}", latestBan.getOrDefault("staff", "-"))
                .replace("{date}", date)
                .replace("{status}", isActive));
        }

        Map<String, String> latestMute = mutes.isEmpty() ? null : mutes.get(0);
        if (latestMute != null) {
            long createdAt = Long.parseLong(latestMute.getOrDefault("created_at", "0"));
            String date = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date(createdAt));
            String isActive = "1".equals(latestMute.get("active")) ? "§aActivo" : "§7Inactivo";
            sender.sendMessage(plugin.getConfigManager().message("whois.last-mute")
                .replace("{reason}", latestMute.getOrDefault("reason", "-"))
                .replace("{staff}", latestMute.getOrDefault("staff", "-"))
                .replace("{date}", date)
                .replace("{status}", isActive));
        }

        sender.sendMessage(plugin.getConfigManager().message("whois.footer"));
        return true;
    }
}