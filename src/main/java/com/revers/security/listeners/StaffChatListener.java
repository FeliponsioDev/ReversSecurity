package com.revers.security.listeners;

import com.revers.security.ReversSecurity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.Map;

public class StaffChatListener implements Listener {

    private final ReversSecurity plugin;

    public StaffChatListener(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        if (!player.hasPermission("revers.staff")) {
            return;
        }
        if (!plugin.getStaffModeManager().isStaffChatToggled(player.getUniqueId())) {
            return;
        }

        event.setCancelled(true);

        Map<String, String> placeholders = Map.of("player", player.getName(), "message", event.getMessage());
        String formatted = plugin.getConfigManager().message("staff-chat.format", placeholders);

        plugin.getServer().getOnlinePlayers().stream()
                .filter(p -> p.hasPermission("revers.staff"))
                .forEach(p -> p.sendMessage(formatted));

        plugin.getLogger().info("[StaffChat] " + player.getName() + ": " + event.getMessage());
    }
}
