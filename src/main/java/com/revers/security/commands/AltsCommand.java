package com.revers.security.commands;

import com.revers.security.ReversSecurity;
import com.revers.security.gui.AltsGui;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

public class AltsCommand implements CommandExecutor {

    private final ReversSecurity plugin;

    public AltsCommand(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Este comando solo puede usarlo un jugador.");
            return true;
        }

        if (!player.hasPermission("revers.staff")) {
            player.sendMessage(plugin.getConfigManager().message("general.no-permission"));
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(plugin.getConfigManager().message("alts.usage"));
            return true;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
        if (!target.hasPlayedBefore()) {
            player.sendMessage(plugin.getConfigManager().message("alts.no-player"));
            return true;
        }

        UUID targetUuid = target.getUniqueId();
        var altsUuids = plugin.getDatabaseManager().getAlts(targetUuid);

        if (altsUuids.isEmpty()) {
            player.sendMessage(plugin.getConfigManager().message("alts.no-alts")
                    .replace("{player}", target.getName()));
            return true;
        }

        AltsGui.open(player, target.getName(), altsUuids, 0);
        return true;
    }
}
