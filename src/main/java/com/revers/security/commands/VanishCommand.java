package com.revers.security.commands;

import com.revers.security.ReversSecurity;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class VanishCommand implements CommandExecutor {

    private final ReversSecurity plugin;

    public VanishCommand(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.getConfigManager().message("commands.staff"));
            return true;
        }

        if (!player.hasPermission("revers.vanish")) {
            player.sendMessage(plugin.getConfigManager().message("general.no-permission"));
            return true;
        }

        boolean isVanished = plugin.getStaffModeManager().isVanished(player.getUniqueId());
        plugin.getStaffModeManager().setVanished(player, !isVanished);

        if (!isVanished) {
            // Enviar mensaje falso de desconexión
            String leaveMessage = plugin.getConfigManager().message("staff.vanish-fake-leave")
                    .replace("{player}", player.getName());
            plugin.getServer().getOnlinePlayers().stream()
                    .filter(p -> !p.hasPermission("revers.staff"))
                    .forEach(p -> p.sendMessage(leaveMessage));
            
            player.sendMessage(plugin.getConfigManager().message("staff.vanish-enabled"));
            plugin.getSoundManager().playVanishOn(player);
        } else {
            // Enviar mensaje falso de conexión
            String joinMessage = plugin.getConfigManager().message("staff.vanish-fake-join")
                    .replace("{player}", player.getName());
            plugin.getServer().getOnlinePlayers().stream()
                    .filter(p -> !p.hasPermission("revers.staff"))
                    .forEach(p -> p.sendMessage(joinMessage));
            
            player.sendMessage(plugin.getConfigManager().message("staff.vanish-disabled"));
            plugin.getSoundManager().playVanishOff(player);
        }

        return true;
    }
}
