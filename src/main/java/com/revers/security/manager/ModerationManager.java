package com.revers.security.manager;

import com.revers.security.ReversSecurity;
import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.revers.security.gui.FreezeGui;
import com.revers.security.utils.ColorUtil;

public class ModerationManager {

    private final ReversSecurity plugin;
    private final DatabaseManager databaseManager;
    private final Map<UUID, Long> mutedPlayers = new HashMap<>();
    private final Set<UUID> frozenPlayers = new HashSet<>();
    private final Map<UUID, FreezeInfo> freezeInfo = new HashMap<>();

    public ModerationManager(ReversSecurity plugin, DatabaseManager databaseManager) {
        this.plugin = plugin;
        this.databaseManager = databaseManager;
        startExpirationTask();
    }

    private void startExpirationTask() {
        plugin.getServer().getScheduler().runTaskTimerAsynchronously(plugin, () -> {
            long now = System.currentTimeMillis();

            // Expirar mutes
            for (java.util.Map.Entry<UUID, Long> entry : new HashMap<>(mutedPlayers).entrySet()) {
                UUID uuid = entry.getKey();
                Long expiresAt = entry.getValue();
                if (expiresAt > 0 && now > expiresAt) {
                    mutedPlayers.remove(uuid);
                    deactivateSanction(uuid, "MUTE");
                    Player player = Bukkit.getPlayer(uuid);
                    if (player != null && player.isOnline()) {
                        player.sendMessage(plugin.getConfigManager().message("moderation.unmute-expired"));
                    }
                }
            }

            // Limpiar tempbans expirados de nuestra tabla
            String cleanBans = "UPDATE sanctions SET active = 0 WHERE type = 'BAN' AND expires_at > 0 AND expires_at <= ? AND active = 1";
            try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(cleanBans)) {
                stmt.setLong(1, now);
                int cleaned = stmt.executeUpdate();
                if (cleaned > 0) {
                    plugin.getLogger().info("Se limpiaron " + cleaned + " tempbans expirados.");
                }
            } catch (SQLException e) {
                plugin.getLogger().warning("Error limpiando tempbans expirados: " + e.getMessage());
            }
        }, 600L, 600L);
    }

    public void loadActiveSanctions() {
        String query = "SELECT target_uuid, type, expires_at FROM sanctions WHERE active = 1";
        try (PreparedStatement statement = databaseManager.getConnection().prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                UUID targetUuid = UUID.fromString(resultSet.getString("target_uuid"));
                String type = resultSet.getString("type");
                long expiresAt = resultSet.getLong("expires_at");
                if ("MUTE".equalsIgnoreCase(type)) {
                    mutedPlayers.put(targetUuid, expiresAt);
                }
                if ("FREEZE".equalsIgnoreCase(type)) {
                    frozenPlayers.add(targetUuid);
                }
            }
        } catch (SQLException exception) {
            plugin.getLogger().warning("No se pudieron cargar sanciones activas: " + exception.getMessage());
        }
    }

    public void banPlayer(OfflinePlayer target, String staff, String reason) {
        Bukkit.getBanList(BanList.Type.NAME).addBan(target.getName(), reason, null, staff);
        saveSanction(target, staff, "BAN", reason, 0L, true);
        if (target.isOnline()) {
            Player online = target.getPlayer();
            plugin.getSoundManager().playBan(online);
            String banMessage = createModerationScreen("ban", target.getName(), staff, reason, null);
            online.kickPlayer(banMessage);
        }
        sendStaffActionWebhook(staff, "Ban", target.getName(), reason);
    }

    public void tempbanPlayer(OfflinePlayer target, String staff, String reason, long durationMillis) {
        Date expiresDate = new Date(System.currentTimeMillis() + durationMillis);
        Bukkit.getBanList(BanList.Type.NAME).addBan(target.getName(), reason, expiresDate, staff);
        long expiresAt = System.currentTimeMillis() + durationMillis;
        saveSanction(target, staff, "BAN", reason, expiresAt, true);
        if (target.isOnline()) {
            Player online = target.getPlayer();
            plugin.getSoundManager().playBan(online);
            String banMessage = createModerationScreen("tempban", target.getName(), staff, reason, expiresAt);
            online.kickPlayer(banMessage);
        }
        sendStaffActionWebhook(staff, "TempBan", target.getName(), reason);
    }

    public boolean unbanPlayer(OfflinePlayer target) {
        if (target.getName() == null) return false;
        Bukkit.getBanList(BanList.Type.NAME).pardon(target.getName());
        deactivateSanction(target.getUniqueId(), "BAN");
        return true;
    }

    public void mutePlayer(OfflinePlayer target, String staff, String reason, long durationMillis) {
        long expiresAt = System.currentTimeMillis() + durationMillis;
        mutedPlayers.put(target.getUniqueId(), expiresAt);
        saveSanction(target, staff, "MUTE", reason, expiresAt, true);

        if (target.isOnline()) {
            Player online = target.getPlayer();
            plugin.getSoundManager().playMute(online);
            online.sendTitle(
                ColorUtil.colorize(plugin.getConfigManager().message("moderation.mute-title")),
                ColorUtil.colorize(plugin.getConfigManager().message("moderation.mute-subtitle").replace("{reason}", reason)),
                10, 70, 20
            );
        }
        sendStaffActionWebhook(staff, "Mute", target.getName(), reason);
    }

    public boolean unmutePlayer(OfflinePlayer target) {
        UUID uuid = target.getUniqueId();
        if (!mutedPlayers.containsKey(uuid)) {
            return false;
        }
        mutedPlayers.remove(uuid);
        deactivateSanction(uuid, "MUTE");

        if (target.isOnline()) {
            Player online = target.getPlayer();
            online.sendMessage(plugin.getConfigManager().message("moderation.unmute-received"));
            plugin.getSoundManager().playUnmute(online);
        }
        sendStaffActionWebhook("Sistema", "Unmute", target.getName(), "Desmuteado por comando");
        return true;
    }

    public void freezePlayer(Player target, String staff, String reason) {
        UUID uuid = target.getUniqueId();
        frozenPlayers.add(uuid);
        freezeInfo.put(uuid, new FreezeInfo(staff, reason));
        saveSanction(target, staff, "FREEZE", reason, 0L, true);

        if (plugin.getSettings().isFreezeGuiEnabled()) {
            FreezeGui.open(target, staff, reason);
        }

        if (plugin.getSettings().isModerationFreezeSlowness()) {
            target.addPotionEffect(new org.bukkit.potion.PotionEffect(org.bukkit.potion.PotionEffectType.SLOW, Integer.MAX_VALUE, 10, false, false));
        }
        if (plugin.getSettings().isModerationFreezeBlindness()) {
            target.addPotionEffect(new org.bukkit.potion.PotionEffect(org.bukkit.potion.PotionEffectType.BLINDNESS, Integer.MAX_VALUE, 1, false, false));
        }
        sendStaffActionWebhook(staff, "Freeze", target.getName(), reason);
    }

    public void unfreezePlayer(Player target) {
        UUID uuid = target.getUniqueId();
        FreezeInfo info = freezeInfo.get(uuid);
        frozenPlayers.remove(uuid);
        freezeInfo.remove(uuid);
        deactivateSanction(uuid, "FREEZE");
        target.closeInventory();

        target.removePotionEffect(org.bukkit.potion.PotionEffectType.SLOW);
        target.removePotionEffect(org.bukkit.potion.PotionEffectType.BLINDNESS);
        String staffName = info != null ? info.staff() : "Sistema";
        sendStaffActionWebhook(staffName, "Unfreeze", target.getName(), "Descongelado");
    }

    public FreezeInfo getFreezeInfo(UUID uuid) {
        return freezeInfo.get(uuid);
    }

    public record FreezeInfo(String staff, String reason) {}

    public void kickPlayer(Player target, String staff, String reason) {
        saveSanction(target, staff, "KICK", reason, 0L, false);
        plugin.getSoundManager().playKick(target);
        String kickMessage = createModerationScreen("kick", target.getName(), staff, reason, null);
        target.kickPlayer(kickMessage);
        sendStaffActionWebhook(staff, "Kick", target.getName(), reason);
    }

    public boolean isMuted(UUID uuid) {
        Long expiresAt = mutedPlayers.get(uuid);
        if (expiresAt == null) {
            return false;
        }
        if (expiresAt > 0 && System.currentTimeMillis() > expiresAt) {
            mutedPlayers.remove(uuid);
            deactivateSanction(uuid, "MUTE");
            return false;
        }
        return true;
    }

    public boolean isFrozen(UUID uuid) {
        return frozenPlayers.contains(uuid);
    }

    private void saveSanction(OfflinePlayer target, String staff, String type, String reason, long expiresAt, boolean active) {
        UUID targetUuid = target.getUniqueId();
        String targetName = target.getName() == null ? "UNKNOWN" : target.getName();
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> saveSanctionRaw(targetUuid, targetName, staff, type, reason, expiresAt, active));
    }

    private void saveSanctionRaw(UUID targetUuid, String targetName, String staff, String type, String reason, long expiresAt, boolean active) {
        String insert = """
                INSERT INTO sanctions(target_uuid, target_name, staff_name, type, reason, created_at, expires_at, active)
                VALUES(?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = databaseManager.getConnection().prepareStatement(insert)) {
            statement.setString(1, targetUuid.toString());
            statement.setString(2, targetName);
            statement.setString(3, staff);
            statement.setString(4, type);
            statement.setString(5, reason);
            statement.setLong(6, System.currentTimeMillis());
            statement.setLong(7, expiresAt);
            statement.setInt(8, active ? 1 : 0);
            statement.executeUpdate();
        } catch (SQLException exception) {
            plugin.getLogger().warning("No se pudo guardar sanción: " + exception.getMessage());
        }
    }

    private void deactivateSanction(UUID uuid, String type) {
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            String update = "UPDATE sanctions SET active = 0 WHERE target_uuid = ? AND type = ? AND active = 1";
            try (PreparedStatement statement = databaseManager.getConnection().prepareStatement(update)) {
                statement.setString(1, uuid.toString());
                statement.setString(2, type);
                statement.executeUpdate();
            } catch (SQLException exception) {
                plugin.getLogger().warning("No se pudo actualizar sanción: " + exception.getMessage());
            }
        });
    }

    private void sendStaffActionWebhook(String staff, String action, String target, String reason) {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("staff", staff);
        placeholders.put("action", action);
        placeholders.put("target", target);
        placeholders.put("reason", reason == null || reason.isBlank() ? "No especificada" : reason);
        placeholders.put("time", LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        plugin.getWebhookManager().sendConfiguredEmbed("staff-actions", placeholders);
    }

    private String createModerationScreen(String type, String playerName, String staff, String reason, Long expiresAt) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        String date = dateFormat.format(new Date());
        String expiresStr = expiresAt != null ? dateFormat.format(new Date(expiresAt)) : "§c§lPERMANENTE";

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("player", playerName);
        placeholders.put("staff", staff);
        placeholders.put("reason", reason);
        placeholders.put("date", date);
        placeholders.put("expires", expiresStr);
        placeholders.put("server", plugin.getSettings().getServerName());

        String key = "moderation.screen-" + type;
        return ColorUtil.colorize(plugin.getConfigManager().message(key, placeholders));
    }
}
