package com.revers.security.listeners;

import com.revers.security.ReversSecurity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

public class SocialSpyListener implements Listener {

    private final ReversSecurity plugin;

    public SocialSpyListener(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPrivateMessage(PlayerCommandPreprocessEvent event) {
        String message = event.getMessage();
        String lower = message.toLowerCase();
        if (!lower.startsWith("/msg ") && !lower.startsWith("/tell ") && !lower.startsWith("/w ")) {
            return;
        }

        Player sender = event.getPlayer();
        plugin.getServer().getOnlinePlayers().stream()
                .filter(staff -> !staff.getUniqueId().equals(sender.getUniqueId()))
                .filter(staff -> staff.hasPermission("revers.staff"))
                .filter(staff -> plugin.getStaffModeManager().isSocialSpyEnabled(staff.getUniqueId()))
                .forEach(staff -> staff.sendMessage(plugin.getConfigManager().message("social-spy.format")
                    .replace("{player}", sender.getName())
                    .replace("{message}", message)));
    }
}
