package com.revers.security.listeners;

import com.revers.security.ReversSecurity;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.LinkedList;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class ScaffoldTowerListener implements Listener {

    private final ReversSecurity plugin;
    private final Map<UUID, PlayerData> playerDataMap = new ConcurrentHashMap<>();
    private final Map<String, AtomicLong> lastAlertTime = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastAutoBanTime = new ConcurrentHashMap<>();

    public ScaffoldTowerListener(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        playerDataMap.remove(uuid);
        lastAlertTime.keySet().removeIf(k -> k.startsWith(uuid.toString()));
        lastAutoBanTime.remove(uuid);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (!shouldCheck(player)) {
            return;
        }

        PlayerData data = playerDataMap.computeIfAbsent(player.getUniqueId(), k -> new PlayerData());
        Block block = event.getBlock();
        long now = System.currentTimeMillis();

        // Scaffold detection: rapid block placement
        data.placeTimes.add(now);
        while (!data.placeTimes.isEmpty() && (now - data.placeTimes.getFirst()) > 1000) {
            data.placeTimes.removeFirst();
        }

        int maxBlocksPerSecond = plugin.getSettings().getMaxBlocksPerSecond();
        if (maxBlocksPerSecond > 0 && data.placeTimes.size() >= maxBlocksPerSecond) {
            if (canSendAlert(player.getUniqueId(), "scaffold")) {
                sendAlert("Scaffold", player,
                    String.format("Colocación rápida: %d bloques/segundo", data.placeTimes.size()));
            }
        }

        // Tower detection: placing blocks below while ascending
        Block below = block.getRelative(BlockFace.DOWN);
        if (!below.getType().isSolid()) {
            data.towerBlocks++;
            if (data.towerBlocks == 1) {
                data.towerWindowStart = now;
            }

            int maxTowerBlocks = plugin.getSettings().getMaxTowerBlocks();
            if (maxTowerBlocks > 0 && data.towerBlocks >= maxTowerBlocks &&
                (now - data.towerWindowStart) < 2000) {
                if (canSendAlert(player.getUniqueId(), "tower")) {
                    sendAlert("Tower", player,
                        String.format("Construcción vertical: %d bloques en %dms",
                            data.towerBlocks, now - data.towerWindowStart));
                }
            }

            if ((now - data.towerWindowStart) > 3000) {
                data.towerBlocks = 0;
            }
        } else {
            data.towerBlocks = 0;
        }
    }

    private boolean shouldCheck(Player player) {
        if (!plugin.getSettings().isAntiCheatEnabled()) return false;
        if (player.hasPermission("revers.bypass.anticheat")) return false;
        if (!plugin.getSettings().isAntiCheatScaffoldEnabled() && !plugin.getSettings().isAntiCheatTowerEnabled()) return false;
        if (!plugin.getSettings().getCheckWorldBlacklist().isEmpty() &&
            plugin.getSettings().getCheckWorldBlacklist().contains(player.getWorld().getName())) return false;
        if (!plugin.getSettings().getCheckPlayerWhitelist().isEmpty() &&
            plugin.getSettings().getCheckPlayerWhitelist().contains(player.getName())) return false;
        return player.getGameMode() == GameMode.SURVIVAL &&
               !player.isFlying() &&
               !player.getAllowFlight();
    }

    private boolean canSendAlert(UUID playerUuid, String checkType) {
        long currentTime = System.currentTimeMillis();
        String key = playerUuid.toString() + ":" + checkType;
        AtomicLong lastAlert = lastAlertTime.computeIfAbsent(key, k -> new AtomicLong(0));

        long cooldown = plugin.getSettings().getAlertCooldownMs();
        if (cooldown <= 0) return true;

        if (currentTime - lastAlert.get() < cooldown) {
            return false;
        }

        lastAlert.set(currentTime);
        return true;
    }

    private void sendAlert(String check, Player player, String details) {
        Map<String, String> placeholders = Map.of(
            "player", player.getName(),
            "check", check,
            "details", details,
            "time", java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"))
        );

        plugin.getServer().getOnlinePlayers().stream()
                .filter(p -> p.hasPermission("revers.staff"))
                .forEach(p -> p.sendMessage(plugin.getConfigManager().message("anti-cheat.alert-chat", placeholders)));

        plugin.getWebhookManager().sendConfiguredEmbed("anticheat", placeholders);

        checkAutoBan(check, player);
    }

    private void checkAutoBan(String check, Player player) {
        int threshold = plugin.getSettings().getAutoBanThreshold(check);
        if (threshold <= 0) return;

        PlayerData data = playerDataMap.get(player.getUniqueId());
        if (data == null) return;

        int violations = data.incrementAutoBanViolations(check);
        if (violations < threshold) return;

        long now = System.currentTimeMillis();
        Long lastBan = lastAutoBanTime.get(player.getUniqueId());
        if (lastBan != null && (now - lastBan) < 30000) return;
        lastAutoBanTime.put(player.getUniqueId(), now);

        String reason = "AutoBan: " + check + " (Violaciones: " + violations + ")";
        String banCommand = "ban " + player.getName() + " " + reason;
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), banCommand);

        String broadcast = plugin.getConfigManager().message("auto-ban.broadcast")
                .replace("{player}", player.getName())
                .replace("{check}", check);
        Bukkit.broadcastMessage(broadcast);

        Map<String, String> banPlaceholders = Map.of(
            "player", player.getName(),
            "check", check,
            "details", reason,
            "time", java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"))
        );
        plugin.getWebhookManager().sendConfiguredEmbed("staff-actions", banPlaceholders);

        data.resetAutoBanViolations();
        player.kickPlayer(plugin.getConfigManager().message("auto-ban.kick-message").replace("{check}", check));
    }

    private static class PlayerData {
        private final LinkedList<Long> placeTimes = new LinkedList<>();
        private int towerBlocks = 0;
        private long towerWindowStart = 0;
        private final Map<String, Integer> autoBanViolations = new ConcurrentHashMap<>();

        public int incrementAutoBanViolations(String check) {
            return autoBanViolations.merge(check, 1, Integer::sum);
        }

        public void resetAutoBanViolations() {
            autoBanViolations.clear();
        }
    }
}
