package com.revers.security.commands;

import com.revers.security.ReversSecurity;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class StaffChatCommand implements CommandExecutor {

    private final ReversSecurity plugin;

    public StaffChatCommand(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("revers.staff")) {
            sender.sendMessage(plugin.getConfigManager().message("general.no-permission"));
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(plugin.getConfigManager().message("staff-chat.usage"));
            return true;
        }

        if (args[0].equalsIgnoreCase("toggle")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Este comando solo puede usarlo un jugador.");
                return true;
            }
            boolean toggled = plugin.getStaffModeManager().toggleStaffChat(player.getUniqueId());
            if (toggled) {
                player.sendMessage(plugin.getConfigManager().message("staff-chat.toggle-enabled"));
            } else {
                player.sendMessage(plugin.getConfigManager().message("staff-chat.toggle-disabled"));
            }
            return true;
        }

        String message = String.join(" ", args);
        Map<String, String> placeholders = Map.of("player", sender.getName(), "message", message);
        String formatted = plugin.getConfigManager().message("staff-chat.format", placeholders);

        plugin.getServer().getOnlinePlayers().stream()
                .filter(p -> p.hasPermission("revers.staff"))
                .forEach(p -> p.sendMessage(formatted));

        plugin.getLogger().info("[StaffChat] " + sender.getName() + ": " + message);
        return true;
    }
}
