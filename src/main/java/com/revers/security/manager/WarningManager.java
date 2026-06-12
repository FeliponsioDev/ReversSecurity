package com.revers.security.manager;

import com.revers.security.ReversSecurity;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.HashMap;
import java.util.Map;

public class WarningManager {

    private final ReversSecurity plugin;
    private final DatabaseManager databaseManager;
    private final ScheduledExecutorService scheduler;
    private final Map<UUID, Integer> warningCache = new HashMap<>();

    public WarningManager(ReversSecurity plugin, DatabaseManager databaseManager) {
        this.plugin = plugin;
        this.databaseManager = databaseManager;
        this.scheduler = Executors.newScheduledThreadPool(2);
        
        // Iniciar tarea de expiración automática
        startExpirationTask();
        
        // Cargar advertencias activas en caché
        loadActiveWarnings();
    }

    public CompletableFuture<Boolean> addWarning(OfflinePlayer target, String staff, String reason) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // Insertar nueva advertencia
                String insert = """
                    INSERT INTO warnings(target_uuid, target_name, staff_name, reason, created_at, expires_at)
                    VALUES(?, ?, ?, ?, ?, ?)
                    """;
                
                long expirationTime = System.currentTimeMillis() + (plugin.getSettings().getWarningExpirationDays() * 24L * 60L * 60L * 1000L);
                
                try (PreparedStatement statement = databaseManager.getConnection().prepareStatement(insert)) {
                    statement.setString(1, target.getUniqueId().toString());
                    statement.setString(2, target.getName() == null ? "UNKNOWN" : target.getName());
                    statement.setString(3, staff);
                    statement.setString(4, reason);
                    statement.setLong(5, System.currentTimeMillis());
                    statement.setLong(6, expirationTime);
                    statement.executeUpdate();
                }

                // Actualizar caché
                int currentWarnings = warningCache.getOrDefault(target.getUniqueId(), 0) + 1;
                warningCache.put(target.getUniqueId(), currentWarnings);

                // Verificar si alcanza el límite para mute automático
                if (currentWarnings >= plugin.getSettings().getWarningThreshold()) {
                    if (target.isOnline()) {
                        Player onlineTarget = target.getPlayer();
                        long muteDuration = plugin.getSettings().getWarningMuteDuration() * 60L * 1000L; // minutos a milisegundos
                        plugin.getModerationManager().mutePlayer(onlineTarget, "Sistema", 
                            "Alcanzado límite de advertencias (" + currentWarnings + "/3)", muteDuration);
                        
                        // Notificar al staff
                        Bukkit.broadcast(plugin.getConfigManager().message("warnings.auto-mute")
                            .replace("{player}", target.getName())
                            .replace("{warnings}", String.valueOf(currentWarnings)), "revers.staff");

                        // Webhook
                        Map<String, String> wh = new HashMap<>();
                        wh.put("staff", "Sistema");
                        wh.put("action", "Auto-Mute");
                        wh.put("target", target.getName());
                        wh.put("reason", currentWarnings + "/" + plugin.getSettings().getWarningThreshold() + " warnings. Razón: " + reason);
                        wh.put("time", java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
                        plugin.getWebhookManager().sendConfiguredEmbed("staff-actions", wh);
                    }
                }

                // Notificar al staff que aplicó la advertencia
                return true;
            } catch (SQLException e) {
                plugin.getLogger().warning("Error al agregar advertencia: " + e.getMessage());
                return false;
            }
        });
    }

    public CompletableFuture<List<Warning>> getWarnings(UUID playerUuid) {
        return CompletableFuture.supplyAsync(() -> {
            List<Warning> warnings = new ArrayList<>();
            String query = """
                SELECT id, staff_name, reason, created_at, expires_at, active 
                FROM warnings 
                WHERE target_uuid = ? 
                ORDER BY created_at DESC
                """;
            
            try (PreparedStatement statement = databaseManager.getConnection().prepareStatement(query)) {
                statement.setString(1, playerUuid.toString());
                ResultSet resultSet = statement.executeQuery();
                
                while (resultSet.next()) {
                    warnings.add(new Warning(
                        resultSet.getInt("id"),
                        resultSet.getString("staff_name"),
                        resultSet.getString("reason"),
                        resultSet.getLong("created_at"),
                        resultSet.getLong("expires_at"),
                        resultSet.getBoolean("active")
                    ));
                }
            } catch (SQLException e) {
                plugin.getLogger().warning("Error al obtener advertencias: " + e.getMessage());
            }
            
            return warnings;
        });
    }

    public CompletableFuture<Boolean> removeWarning(UUID playerUuid, int warningId) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String update = "UPDATE warnings SET active = 0 WHERE id = ? AND target_uuid = ?";
                try (PreparedStatement statement = databaseManager.getConnection().prepareStatement(update)) {
                    statement.setInt(1, warningId);
                    statement.setString(2, playerUuid.toString());
                    int rowsAffected = statement.executeUpdate();
                    
                    if (rowsAffected > 0) {
                        // Actualizar caché
                        int currentWarnings = Math.max(0, warningCache.getOrDefault(playerUuid, 0) - 1);
                        warningCache.put(playerUuid, currentWarnings);
                        return true;
                    }
                }
            } catch (SQLException e) {
                plugin.getLogger().warning("Error al remover advertencia: " + e.getMessage());
            }
            return false;
        });
    }

    public CompletableFuture<Boolean> removeLastWarning(UUID playerUuid) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String query = """
                    UPDATE warnings 
                    SET active = 0 
                    WHERE target_uuid = ? AND active = 1 
                    ORDER BY created_at DESC 
                    LIMIT 1
                    """;
                try (PreparedStatement statement = databaseManager.getConnection().prepareStatement(query)) {
                    statement.setString(1, playerUuid.toString());
                    int rowsAffected = statement.executeUpdate();
                    
                    if (rowsAffected > 0) {
                        // Actualizar caché
                        int currentWarnings = Math.max(0, warningCache.getOrDefault(playerUuid, 0) - 1);
                        warningCache.put(playerUuid, currentWarnings);
                        return true;
                    }
                }
            } catch (SQLException e) {
                plugin.getLogger().warning("Error al remover última advertencia: " + e.getMessage());
            }
            return false;
        });
    }

    public int getActiveWarningCount(UUID playerUuid) {
        return warningCache.getOrDefault(playerUuid, 0);
    }

    public void reloadCache() {
        warningCache.clear();
        loadActiveWarnings();
    }

    private void loadActiveWarnings() {
        CompletableFuture.runAsync(() -> {
            String query = """
                SELECT target_uuid, COUNT(*) as count 
                FROM warnings 
                WHERE active = 1 AND expires_at > ?
                GROUP BY target_uuid
                """;
            
            try (PreparedStatement statement = databaseManager.getConnection().prepareStatement(query)) {
                statement.setLong(1, System.currentTimeMillis());
                ResultSet resultSet = statement.executeQuery();
                
                while (resultSet.next()) {
                    UUID uuid = UUID.fromString(resultSet.getString("target_uuid"));
                    int count = resultSet.getInt("count");
                    warningCache.put(uuid, count);
                }
            } catch (SQLException e) {
                plugin.getLogger().warning("Error al cargar advertencias activas: " + e.getMessage());
            }
        });
    }

    private void startExpirationTask() {
        scheduler.scheduleAtFixedRate(() -> {
            String query = "UPDATE warnings SET active = 0 WHERE expires_at <= ?";
            try (PreparedStatement statement = databaseManager.getConnection().prepareStatement(query)) {
                statement.setLong(1, System.currentTimeMillis());
                int expiredCount = statement.executeUpdate();
                
                if (expiredCount > 0) {
                    plugin.getLogger().info(expiredCount + " advertencias expiradas automáticamente");
                    // Recargar caché
                    warningCache.clear();
                    loadActiveWarnings();
                }
            } catch (SQLException e) {
                plugin.getLogger().warning("Error en tarea de expiración de advertencias: " + e.getMessage());
            }
        }, 1, 1, TimeUnit.HOURS); // Verificar cada hora
    }

    public void shutdown() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public static class Warning {
        private final int id;
        private final String staffName;
        private final String reason;
        private final long createdAt;
        private final long expiresAt;
        private final boolean active;

        public Warning(int id, String staffName, String reason, long createdAt, long expiresAt, boolean active) {
            this.id = id;
            this.staffName = staffName;
            this.reason = reason;
            this.createdAt = createdAt;
            this.expiresAt = expiresAt;
            this.active = active;
        }

        // Getters
        public int getId() { return id; }
        public String getStaffName() { return staffName; }
        public String getReason() { return reason; }
        public long getCreatedAt() { return createdAt; }
        public long getExpiresAt() { return expiresAt; }
        public boolean isActive() { return active; }
    }
}
