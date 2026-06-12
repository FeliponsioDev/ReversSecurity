package com.revers.security.listeners;

import com.revers.security.ReversSecurity;
import com.revers.security.manager.OreAlertManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

import java.util.HashMap;
import java.util.Map;

public class OreAlertListener implements Listener {

    private final ReversSecurity plugin;

    public OreAlertListener(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onOrePlace(BlockPlaceEvent event) {
        if (!isTrackedOre(event.getBlockPlaced().getType())) {
            return;
        }
        plugin.getOreAlertManager().trackPlacedOre(event.getBlockPlaced().getLocation());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onOreBreak(BlockBreakEvent event) {
        if (!plugin.getSettings().isOreAlertEnabled()) {
            return;
        }

        Material type = event.getBlock().getType();
        if (!isTrackedOre(type)) {
            return;
        }

        OreAlertManager manager = plugin.getOreAlertManager();
        if (manager.consumeIfPlaced(event.getBlock().getLocation())) {
            return;
        }

        int threshold = resolveThreshold(type);
        if (threshold <= 0) {
            return;
        }
        int windowMinutes = plugin.getSettings().getOreWindowMinutes();
        long windowMillis = windowMinutes * 60_000L;

        Player player = event.getPlayer();
        OreAlertManager.OreResult result = manager.recordNaturalMine(player.getUniqueId(), type.name(), threshold, windowMillis);
        if (!result.thresholdReached()) {
            return;
        }

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("player", player.getName());
        placeholders.put("amount", String.valueOf(result.amount()));
        placeholders.put("ore", prettyName(type));
        placeholders.put("time", windowMinutes + "m");
        placeholders.put("check", "OreAlert");
        placeholders.put("details", player.getName() + " minó " + result.amount() + " de " + prettyName(type));

        String alert = plugin.getConfigManager().message("anti-cheat.ore-alert-chat", placeholders);
        plugin.getServer().getOnlinePlayers().stream()
                .filter(online -> online.hasPermission("revers.staff"))
                .forEach(online -> online.sendMessage(alert));

        plugin.getWebhookManager().sendConfiguredEmbed("ore-alerts", placeholders);
    }

    private boolean isTrackedOre(Material material) {
        return resolveThreshold(material) > 0;
    }

    private int resolveThreshold(Material material) {
        if (plugin.getSettings().getOreThresholds().containsKey(material)) {
            return plugin.getSettings().getOreThresholds().get(material);
        }
        return switch (material) {
            case DEEPSLATE_DIAMOND_ORE -> plugin.getSettings().getOreThresholds().getOrDefault(Material.DIAMOND_ORE, -1);
            case DEEPSLATE_GOLD_ORE -> plugin.getSettings().getOreThresholds().getOrDefault(Material.GOLD_ORE, -1);
            case DEEPSLATE_EMERALD_ORE -> plugin.getSettings().getOreThresholds().getOrDefault(Material.EMERALD_ORE, -1);
            default -> -1;
        };
    }

    private String prettyName(Material material) {
        return switch (material) {
            case DIAMOND_ORE, DEEPSLATE_DIAMOND_ORE -> "Diamante";
            case GOLD_ORE, DEEPSLATE_GOLD_ORE -> "Oro";
            case EMERALD_ORE, DEEPSLATE_EMERALD_ORE -> "Esmeralda";
            case ANCIENT_DEBRIS -> "Netherite";
            default -> material.name();
        };
    }
}
