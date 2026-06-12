package com.revers.security.manager;

import com.revers.security.ReversSecurity;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class OreAlertManager {

    private final ReversSecurity plugin;
    private final Set<String> placedOreBlocks = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Map<String, LinkedList<Long>>> minedOreTimeline = new ConcurrentHashMap<>();

    public OreAlertManager(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    public void loadPlacedBlocks() {
        placedOreBlocks.clear();
        FileConfiguration oreData = plugin.getConfigManager().getConfig("oredata.yml");
        List<String> serialized = oreData.getStringList("placed-ores");
        placedOreBlocks.addAll(serialized);
    }

    public void savePlacedBlocks() {
        FileConfiguration oreData = plugin.getConfigManager().getConfig("oredata.yml");
        oreData.set("placed-ores", new LinkedList<>(placedOreBlocks));
        plugin.getConfigManager().save("oredata.yml");
    }

    public void trackPlacedOre(Location location) {
        placedOreBlocks.add(serialize(location));
    }

    public boolean consumeIfPlaced(Location location) {
        return placedOreBlocks.remove(serialize(location));
    }

    public OreResult recordNaturalMine(UUID uuid, String oreType, int threshold, long windowMillis) {
        Map<String, LinkedList<Long>> playerData = minedOreTimeline.computeIfAbsent(uuid, key -> new HashMap<>());
        LinkedList<Long> timestamps = playerData.computeIfAbsent(oreType, key -> new LinkedList<>());
        long now = System.currentTimeMillis();
        timestamps.add(now);

        while (!timestamps.isEmpty() && (now - timestamps.getFirst()) > windowMillis) {
            timestamps.removeFirst();
        }

        int currentAmount = timestamps.size();
        return new OreResult(currentAmount >= threshold, currentAmount);
    }

    private String serialize(Location location) {
        return location.getWorld().getName() + ":" + location.getBlockX() + ":" + location.getBlockY() + ":" + location.getBlockZ();
    }

    public record OreResult(boolean thresholdReached, int amount) {
    }
}
