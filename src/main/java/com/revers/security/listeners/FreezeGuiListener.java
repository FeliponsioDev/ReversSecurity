package com.revers.security.listeners;

import com.revers.security.ReversSecurity;
import com.revers.security.gui.FreezeGui;
import com.revers.security.manager.ModerationManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public class FreezeGuiListener implements Listener {

    private final ReversSecurity plugin;

    public FreezeGuiListener(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (FreezeGui.isFreezeGui(event.getInventory())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (FreezeGui.isFreezeGui(event.getInventory())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }
        if (!FreezeGui.isFreezeGui(event.getInventory())) {
            return;
        }
        if (!plugin.getModerationManager().isFrozen(player.getUniqueId())) {
            return;
        }

        plugin.getServer().getScheduler().runTask(plugin, () -> {
            ModerationManager.FreezeInfo info = plugin.getModerationManager().getFreezeInfo(player.getUniqueId());
            if (info != null && plugin.getModerationManager().isFrozen(player.getUniqueId())) {
                FreezeGui.open(player, info.staff(), info.reason());
            }
        });
    }
}
