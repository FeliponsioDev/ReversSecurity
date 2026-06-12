package com.revers.security.listeners;

import com.revers.security.ReversSecurity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;

public class VanishListener implements Listener {

    private final ReversSecurity plugin;

    public VanishListener(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPickup(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player player &&
            plugin.getStaffModeManager().isVanished(player.getUniqueId()) &&
            !plugin.getStaffModeManager().isInStaffMode(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player victim &&
            plugin.getStaffModeManager().isVanished(victim.getUniqueId())) {
            event.setCancelled(true);
        }
    }
}
