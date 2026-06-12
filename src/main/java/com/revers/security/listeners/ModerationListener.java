package com.revers.security.listeners;

import com.revers.security.ReversSecurity;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.net.InetSocketAddress;

import java.util.UUID;

public class ModerationListener implements Listener {

    private final ReversSecurity plugin;
    private long lastFrozenMessage = 0;
    private long lastMuteMessage = 0;

    public ModerationListener(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getConfigManager().saveUsername(player.getUniqueId(), player.getName());

        InetSocketAddress address = player.getAddress();
        if (address != null) {
            String ip = address.getAddress().getHostAddress();
            plugin.getDatabaseManager().savePlayerIp(player.getUniqueId(), ip);
        }

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;

            // Verificar si está muteado al conectarse
            if (plugin.getModerationManager().isMuted(player.getUniqueId())) {
                player.sendMessage(plugin.getConfigManager().message("moderation.you-muted"));
            }

            // Verificar advertencias activas → auto-mute al join
            int activeWarnings = plugin.getWarningManager().getActiveWarningCount(player.getUniqueId());
            int threshold = plugin.getSettings().getWarningThreshold();
            if (activeWarnings >= threshold && !plugin.getModerationManager().isMuted(player.getUniqueId())) {
                long muteDuration = plugin.getSettings().getWarningMuteDuration() * 60L * 1000L;
                plugin.getModerationManager().mutePlayer(player, "Sistema",
                    "Advertencias activas al conectarse (" + activeWarnings + "/" + threshold + ")", muteDuration);
                player.sendMessage(plugin.getConfigManager().message("moderation.auto-muted-join")
                    .replace("{count}", String.valueOf(activeWarnings))
                    .replace("{threshold}", String.valueOf(threshold)));
                Bukkit.broadcast(plugin.getConfigManager().message("warnings.auto-mute")
                    .replace("{player}", player.getName())
                    .replace("{warnings}", String.valueOf(activeWarnings)), "revers.staff");
            }

            // Alerta al staff si el jugador tiene sanciones activas
            UUID uuid = player.getUniqueId();
            boolean hasActiveSanctions = plugin.getModerationManager().isMuted(uuid)
                || plugin.getModerationManager().isFrozen(uuid)
                || activeWarnings > 0;
            if (hasActiveSanctions) {
                String alert = plugin.getConfigManager().message("moderation.staff-alert-join")
                    .replace("{player}", player.getName())
                    .replace("{muted}", plugin.getModerationManager().isMuted(uuid) ? "§cSí" : "§aNo")
                    .replace("{frozen}", plugin.getModerationManager().isFrozen(uuid) ? "§cSí" : "§aNo")
                    .replace("{warnings}", "§e" + activeWarnings);
                for (Player staff : plugin.getServer().getOnlinePlayers()) {
                    if (staff.hasPermission("revers.staff") && !staff.equals(player)) {
                        staff.sendMessage(alert);
                    }
                }
            }
        }, 20L);

        // Ocultar jugadores vanished del nuevo jugador
        for (Player onlinePlayer : plugin.getServer().getOnlinePlayers()) {
            if (plugin.getStaffModeManager().isVanished(onlinePlayer.getUniqueId()) && 
                !player.hasPermission("revers.staff")) {
                player.hidePlayer(plugin, onlinePlayer);
            }
        }
        
        // Si el jugador que entra está vanished, re-aplicar vanish completo
        if (plugin.getStaffModeManager().isVanished(player.getUniqueId())) {
            plugin.getStaffModeManager().setVanished(player, true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        if (plugin.getModerationManager().isMuted(player.getUniqueId())) {
            event.setCancelled(true);
            
            // Enviar mensaje de mute con cooldown para evitar spam
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastMuteMessage > 1000) {
                player.sendMessage(plugin.getConfigManager().message("moderation.you-muted"));
                lastMuteMessage = currentTime;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!plugin.getModerationManager().isFrozen(player.getUniqueId())) {
            return;
        }
        
        // Solo cancelar si hay movimiento real (no solo rotación de cabeza)
        if (event.getTo() != null && 
            (event.getFrom().getBlockX() != event.getTo().getBlockX() ||
             event.getFrom().getBlockY() != event.getTo().getBlockY() ||
             event.getFrom().getBlockZ() != event.getTo().getBlockZ())) {
            
            event.setTo(event.getFrom());
            
            // Enviar mensaje de congelación con cooldown
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastFrozenMessage > 2000) { // 2 segundos de cooldown
                player.sendMessage(plugin.getConfigManager().message("moderation.you-frozen"));
                lastFrozenMessage = currentTime;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onFrozenInteract(PlayerInteractEvent event) {
        if (plugin.getModerationManager().isFrozen(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onFrozenBlockBreak(BlockBreakEvent event) {
        if (plugin.getModerationManager().isFrozen(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onFrozenBlockPlace(BlockPlaceEvent event) {
        if (plugin.getModerationManager().isFrozen(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onFrozenDamageEntity(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player player) {
            if (plugin.getModerationManager().isFrozen(player.getUniqueId())) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onEntityTarget(EntityTargetLivingEntityEvent event) {
        if (event.getTarget() instanceof Player target) {
            if (plugin.getStaffModeManager().isVanished(target.getUniqueId())) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        // Guardar estado de vanish antes de disableStaffMode
        boolean wasVanished = plugin.getStaffModeManager().isVanished(uuid);

        // Desactivar staff mode si estaba activo
        if (plugin.getStaffModeManager().isInStaffMode(uuid)) {
            plugin.getStaffModeManager().disableStaffMode(player);
        }

        // Restaurar vanish persistente después de la limpieza
        if (wasVanished) {
            plugin.getStaffModeManager().markVanishedOffline(uuid);
        }

        // Limpiar sanciones activas
        if (plugin.getModerationManager().isFrozen(uuid)) {
            plugin.getModerationManager().unfreezePlayer(player);
        }
    }
}
