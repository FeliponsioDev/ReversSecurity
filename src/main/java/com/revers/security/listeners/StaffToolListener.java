package com.revers.security.listeners;

import com.revers.security.ReversSecurity;
import com.revers.security.utils.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class StaffToolListener implements Listener {

    private final ReversSecurity plugin;

    public StaffToolListener(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onItemDrop(PlayerDropItemEvent event) {
        if (plugin.getStaffModeManager().isInStaffMode(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onEntityInteract(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof Player target)) {
            return;
        }

        Player staff = event.getPlayer();
        if (!plugin.getStaffModeManager().isInStaffMode(staff.getUniqueId())) {
            return;
        }

        ItemStack hand = staff.getInventory().getItemInMainHand();
        
        // BARRA DE FREEZE
        if (hand.getType() == Material.STICK) {
            event.setCancelled(true);
            if (plugin.getModerationManager().isFrozen(target.getUniqueId())) {
                plugin.getModerationManager().unfreezePlayer(target);
                staff.sendMessage(plugin.getConfigManager().message("moderation.freeze-disabled").replace("{player}", target.getName()));
                target.sendMessage(plugin.getConfigManager().message("moderation.you-unfrozen"));
                plugin.getSoundManager().playUnfreeze(target);
            } else {
                plugin.getModerationManager().freezePlayer(target, staff.getName(), 
                    plugin.getConfigManager().getConfig("messages.yml").getString("staff.freeze-tool-reason", "Freeze por vara de staff"));
                staff.sendMessage(plugin.getConfigManager().message("moderation.freeze-enabled").replace("{player}", target.getName()));
                target.sendMessage(plugin.getConfigManager().message("moderation.you-frozen"));
                plugin.getSoundManager().playFreeze(target);
                
                // Enviar title de congelación
                target.sendTitle(
                    ColorUtil.colorize(plugin.getConfigManager().message("moderation.freeze-title")),
                    ColorUtil.colorize(plugin.getConfigManager().message("moderation.freeze-subtitle")),
                    10, 70, 20
                );
            }
        }
        
        // LIBRO DE INSPECCIÓN
        else if (hand.getType() == Material.BOOK) {
            event.setCancelled(true);
            staff.openInventory(target.getInventory());
            staff.sendMessage(plugin.getConfigManager().message("staff-tools.inspect-inventory")
                .replace("{player}", target.getName()));
        }
        
        // VARA DE INSPECCIÓN (BLAZE_ROD)
        else if (hand.getType() == Material.BLAZE_ROD) {
            event.setCancelled(true);
            String info = plugin.getConfigManager().message("staff-tools.inspect-info")
                .replace("{player}", target.getName())
                .replace("{health}", String.format("%.1f", target.getHealth()))
                .replace("{maxHealth}", String.valueOf(target.getMaxHealth()))
                .replace("{food}", String.valueOf(target.getFoodLevel()))
                .replace("{ping}", String.valueOf(target.getPing()))
                .replace("{gamemode}", target.getGameMode().name())
                .replace("{world}", target.getWorld().getName())
                .replace("{coords}", String.format("%.0f, %.0f, %.0f",
                    target.getLocation().getX(), target.getLocation().getY(), target.getLocation().getZ()));
            staff.sendMessage(info);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player staff = event.getPlayer();
        if (!plugin.getStaffModeManager().isInStaffMode(staff.getUniqueId())) {
            return;
        }
        
        ItemStack hand = staff.getInventory().getItemInMainHand();
        
        // VARA DE FREEZE — fallback cuando PlayerInteractEntityEvent no dispara
        if (hand.getType() == Material.STICK && event.getAction() == Action.RIGHT_CLICK_AIR) {
            Player target = Bukkit.getOnlinePlayers().stream()
                    .filter(p -> !p.getUniqueId().equals(staff.getUniqueId()))
                    .min(Comparator.comparingDouble(p -> p.getLocation().distanceSquared(staff.getLocation())))
                    .orElse(null);
            if (target != null && target.getLocation().distanceSquared(staff.getLocation()) < 36) {
                event.setCancelled(true);
                if (plugin.getModerationManager().isFrozen(target.getUniqueId())) {
                    plugin.getModerationManager().unfreezePlayer(target);
                    staff.sendMessage(plugin.getConfigManager().message("moderation.freeze-disabled").replace("{player}", target.getName()));
                    target.sendMessage(plugin.getConfigManager().message("moderation.you-unfrozen"));
                    plugin.getSoundManager().playUnfreeze(target);
                } else {
                    plugin.getModerationManager().freezePlayer(target, staff.getName(),
                        plugin.getConfigManager().getConfig("messages.yml").getString("staff.freeze-tool-reason", "Freeze por vara de staff"));
                    staff.sendMessage(plugin.getConfigManager().message("moderation.freeze-enabled").replace("{player}", target.getName()));
                    target.sendMessage(plugin.getConfigManager().message("moderation.you-frozen"));
                    plugin.getSoundManager().playFreeze(target);
                    target.sendTitle(
                        ColorUtil.colorize(plugin.getConfigManager().message("moderation.freeze-title")),
                        ColorUtil.colorize(plugin.getConfigManager().message("moderation.freeze-subtitle")),
                        10, 70, 20
                    );
                }
            }
            return;
        }

        // LISTA DE STAFF (CLOCK)
        if (hand.getType() == Material.CLOCK) {
            event.setCancelled(true);
            List<String> staffNames = new ArrayList<>();
            for (Player online : Bukkit.getOnlinePlayers()) {
                if (online.hasPermission("revers.staff")) {
                    staffNames.add("§d" + online.getName());
                }
            }
            staff.sendMessage(plugin.getConfigManager().message("staff-tools.staff-list")
                .replace("{count}", String.valueOf(staffNames.size()))
                .replace("{list}", staffNames.isEmpty() ? "§7Ninguno" : String.join("§8, ", staffNames)));
            return;
        }

        // TP ALEATORIO (NETHER_STAR)
        if (hand.getType() == Material.NETHER_STAR) {
            event.setCancelled(true);
            List<Player> targets = Bukkit.getOnlinePlayers().stream()
                    .filter(p -> !p.getUniqueId().equals(staff.getUniqueId()))
                    .collect(java.util.stream.Collectors.toList());
            if (!targets.isEmpty()) {
                Player target = targets.get(ThreadLocalRandom.current().nextInt(targets.size()));
                staff.teleport(target.getLocation());
                staff.sendMessage(plugin.getConfigManager().message("staff-tools.random-tp")
                    .replace("{player}", target.getName()));
            } else {
                staff.sendMessage(plugin.getConfigManager().message("staff-tools.no-players"));
            }
            return;
        }

        // FLY SPEED (FEATHER)
        if (hand.getType() == Material.FEATHER) {
            event.setCancelled(true);
            if (Math.abs(staff.getFlySpeed() - 0.2f) < 0.01f) {
                staff.setFlySpeed(0.4f);
                staff.sendMessage(plugin.getConfigManager().message("staff-tools.fly-speed-fast"));
            } else {
                staff.setFlySpeed(0.2f);
                staff.sendMessage(plugin.getConfigManager().message("staff-tools.fly-speed-normal"));
            }
            return;
        }

        // VANISH TOGGLE (REDSTONE_TORCH)
        if (hand.getType() == Material.REDSTONE_TORCH) {
            event.setCancelled(true);
            if (plugin.getStaffModeManager().isVanished(staff.getUniqueId())) {
                plugin.getStaffModeManager().setVanished(staff, false);
                staff.sendMessage(plugin.getConfigManager().message("staff-tools.vanish-toggled-off"));
            } else {
                plugin.getStaffModeManager().setVanished(staff, true);
                staff.sendMessage(plugin.getConfigManager().message("staff-tools.vanish-toggled-on"));
            }
            return;
        }

        // BRÚJULA DE TELETRANSPORTE — siempre a donde miras (raycast, traspasa paredes)
        if (hand.getType() == Material.COMPASS) {
            event.setCancelled(true);
            var block = staff.getTargetBlock(null, 100);
            if (block != null && block.getType() != Material.AIR) {
                staff.teleport(block.getLocation().add(0, 1, 0));
                staff.sendMessage(plugin.getConfigManager().message("staff-tools.teleport-location"));
            }
        }
    }
}
