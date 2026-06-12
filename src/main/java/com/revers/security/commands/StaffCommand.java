package com.revers.security.commands;

import com.revers.security.ReversSecurity;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class StaffCommand implements CommandExecutor {

    private final ReversSecurity plugin;

    public StaffCommand(ReversSecurity plugin) {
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

        if (args.length > 0 && args[0].equalsIgnoreCase("help")) {
            sendStaffHelp(player);
            return true;
        }

        boolean enabled = plugin.getStaffModeManager().toggleStaffMode(player);
        if (enabled) {
            // Enviar mensaje falso de desconexión al activar staff mode
            String leaveMessage = plugin.getConfigManager().message("staff.staff-fake-leave")
                    .replace("{player}", player.getName());
            plugin.getServer().getOnlinePlayers().stream()
                    .filter(p -> !p.hasPermission("revers.staff"))
                    .forEach(p -> p.sendMessage(leaveMessage));
            
            player.sendMessage(plugin.getConfigManager().message("staff.staff-mode-enabled"));
        } else {
            // Enviar mensaje falso de conexión al desactivar staff mode
            String joinMessage = plugin.getConfigManager().message("staff.staff-fake-join")
                    .replace("{player}", player.getName());
            plugin.getServer().getOnlinePlayers().stream()
                    .filter(p -> !p.hasPermission("revers.staff"))
                    .forEach(p -> p.sendMessage(joinMessage));
            
            player.sendMessage(plugin.getConfigManager().message("staff.staff-mode-disabled"));
        }
        return true;
    }

    private void sendStaffHelp(Player player) {
        player.sendMessage(plugin.getConfigManager().message("staff.help-header"));
        player.sendMessage(plugin.getConfigManager().message("staff.help-title"));
        player.sendMessage(plugin.getConfigManager().message("staff.help-footer"));
        player.sendMessage("");
        player.sendMessage(plugin.getConfigManager().message("staff.help-staff"));
        player.sendMessage(plugin.getConfigManager().message("staff.help-vanish"));
        player.sendMessage(plugin.getConfigManager().message("staff.help-staff-help"));
        player.sendMessage(plugin.getConfigManager().message("staff.staff-help-line"));
        player.sendMessage(plugin.getConfigManager().message("staff.staff-help-line2"));
        player.sendMessage("");
        player.sendMessage(plugin.getConfigManager().message("staff.help-tools-title"));
        player.sendMessage(plugin.getConfigManager().message("staff.help-compass"));
        player.sendMessage(plugin.getConfigManager().message("staff.help-stick"));
        player.sendMessage(plugin.getConfigManager().message("staff.help-blazerod"));
        player.sendMessage(plugin.getConfigManager().message("staff.help-book"));
        player.sendMessage(plugin.getConfigManager().message("staff.help-clock"));
        player.sendMessage(plugin.getConfigManager().message("staff.help-netherstar"));
        player.sendMessage(plugin.getConfigManager().message("staff.help-feather"));
        player.sendMessage(plugin.getConfigManager().message("staff.help-redstonetorch"));
        player.sendMessage("");
        player.sendMessage(plugin.getConfigManager().message("staff.help-footer"));
    }
}
