package com.revers.security.manager;

import com.revers.security.ReversSecurity;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.configuration.file.YamlConfiguration;

public class StaffModeManager {

    private final ReversSecurity plugin;
    private final Set<UUID> staffModePlayers = new HashSet<>();
    private final Set<UUID> vanishedPlayers = new HashSet<>();
    private final Set<UUID> socialSpyPlayers = new HashSet<>();
    private final Set<UUID> staffChatToggled = ConcurrentHashMap.newKeySet();
    private final Map<UUID, ItemStack[]> inventoryBackup = new HashMap<>();
    private final Map<UUID, ItemStack[]> armorBackup = new HashMap<>();
    private final Map<UUID, GameMode> originalGameMode = new HashMap<>();

    public StaffModeManager(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    public boolean isInStaffMode(UUID uuid) {
        return staffModePlayers.contains(uuid);
    }

    public boolean toggleStaffMode(Player player) {
        if (!plugin.getSettings().isStaffModeEnabled()) {
            player.sendMessage(plugin.getConfigManager().message("staff.module-disabled"));
            return false;
        }
        if (isInStaffMode(player.getUniqueId())) {
            disableStaffMode(player);
            return false;
        }
        enableStaffMode(player);
        return true;
    }

    public void enableStaffMode(Player player) {
        UUID uuid = player.getUniqueId();
        if (staffModePlayers.contains(uuid)) {
            return;
        }

        PlayerInventory inventory = player.getInventory();
        inventoryBackup.put(uuid, inventory.getContents());
        armorBackup.put(uuid, inventory.getArmorContents());
        originalGameMode.put(uuid, player.getGameMode());
        inventory.clear();
        inventory.setArmorContents(null);

        player.setAllowFlight(true);
        player.setFlying(true);

        inventory.setItem(0, namedItem(Material.COMPASS, plugin.getConfigManager().message("staff-tools.item-names.compass")));
        inventory.setItem(1, namedItem(Material.BLAZE_ROD, plugin.getConfigManager().message("staff-tools.item-names.blazerod")));
        inventory.setItem(2, namedItem(Material.STICK, plugin.getConfigManager().message("staff-tools.item-names.stick")));
        inventory.setItem(3, namedItem(Material.BOOK, plugin.getConfigManager().message("staff-tools.item-names.book")));
        inventory.setItem(4, namedItem(Material.CLOCK, plugin.getConfigManager().message("staff-tools.item-names.clock")));
        inventory.setItem(5, namedItem(Material.NETHER_STAR, plugin.getConfigManager().message("staff-tools.item-names.netherstar")));
        inventory.setItem(6, namedItem(Material.FEATHER, plugin.getConfigManager().message("staff-tools.item-names.feather")));
        inventory.setItem(7, namedItem(Material.REDSTONE_TORCH, plugin.getConfigManager().message("staff-tools.item-names.redstonetorch")));

        setVanished(player, true);
        if (plugin.getSettings().isStaffSocialSpyDefault()) {
            socialSpyPlayers.add(uuid);
        }
        staffModePlayers.add(uuid);
        plugin.getSoundManager().playStaffModeOn(player);
    }

    public void disableStaffMode(Player player) {
        UUID uuid = player.getUniqueId();
        if (!staffModePlayers.contains(uuid)) {
            return;
        }

        ItemStack[] invBackup = inventoryBackup.getOrDefault(uuid, new ItemStack[36]);
        ItemStack[] armorBackupItems = armorBackup.getOrDefault(uuid, new ItemStack[4]);
        GameMode originalMode = originalGameMode.getOrDefault(uuid, GameMode.SURVIVAL);

        staffModePlayers.remove(uuid);
        inventoryBackup.remove(uuid);
        armorBackup.remove(uuid);
        originalGameMode.remove(uuid);

        player.getInventory().clear();

        setVanished(player, false);

        player.setFlying(false);
        player.setAllowFlight(false);
        player.setGameMode(originalMode);

        player.getInventory().setContents(invBackup);
        player.getInventory().setArmorContents(armorBackupItems);

        socialSpyPlayers.remove(uuid);
        plugin.getSoundManager().playStaffModeOff(player);
    }

    public void setVanished(Player player, boolean vanished) {
        if (vanished) {
            vanishedPlayers.add(player.getUniqueId());
            
            // Ocultar de todos los jugadores no-staff
            for (Player online : Bukkit.getOnlinePlayers()) {
                if (!online.hasPermission("revers.staff")) {
                    online.hidePlayer(plugin, player);
                }
            }
            
            // Añadir efecto de invisibilidad infinita (si config lo permite)
            if (plugin.getSettings().isVanishEffectEnabled()) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0, false, false));
            }
            
            return;
        }

        vanishedPlayers.remove(player.getUniqueId());
        
        // Mostrar a todos los jugadores
        for (Player online : Bukkit.getOnlinePlayers()) {
            online.showPlayer(plugin, player);
        }
        
        // Remover efecto de invisibilidad
        if (plugin.getSettings().isVanishEffectEnabled()) {
            player.removePotionEffect(PotionEffectType.INVISIBILITY);
        }
        
    }

    public boolean isVanished(UUID uuid) {
        return vanishedPlayers.contains(uuid);
    }

    public boolean isSocialSpyEnabled(UUID uuid) {
        return socialSpyPlayers.contains(uuid);
    }

    public boolean toggleStaffChat(UUID uuid) {
        if (staffChatToggled.contains(uuid)) {
            staffChatToggled.remove(uuid);
            return false;
        }
        staffChatToggled.add(uuid);
        return true;
    }

    public boolean isStaffChatToggled(UUID uuid) {
        return staffChatToggled.contains(uuid);
    }

    public Set<UUID> getVanishedPlayers() {
        return vanishedPlayers;
    }

    public void markVanishedOffline(UUID uuid) {
        vanishedPlayers.add(uuid);
    }

    public void saveVanishedPlayers() {
        File file = new File(plugin.getDataFolder(), "vanishdata.yml");
        YamlConfiguration config = new YamlConfiguration();
        List<String> uuids = vanishedPlayers.stream().map(UUID::toString).toList();
        config.set("vanished-players", uuids);
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("No se pudo guardar vanishdata.yml");
        }
    }

    public void loadVanishedPlayers() {
        File file = new File(plugin.getDataFolder(), "vanishdata.yml");
        if (!file.exists()) return;
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        List<String> uuids = config.getStringList("vanished-players");
        for (String uuidStr : uuids) {
            try {
                UUID uuid = UUID.fromString(uuidStr);
                vanishedPlayers.add(uuid);
            } catch (IllegalArgumentException ignored) {}
        }
    }

    private ItemStack namedItem(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            item.setItemMeta(meta);
        }
        return item;
    }
}
