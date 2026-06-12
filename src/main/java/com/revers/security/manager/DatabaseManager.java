package com.revers.security.manager;

import com.revers.security.ReversSecurity;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class DatabaseManager {

    private final ReversSecurity plugin;
    private Connection connection;

    public DatabaseManager(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    public void init() {
        try {
            if (plugin.getSettings().isMysql()) {
                connection = createMysqlConnection();
                plugin.getLogger().info("Conectado a MySQL correctamente.");
            } else {
                connection = createSqliteConnection();
                plugin.getLogger().info("Conectado a SQLite correctamente.");
            }
            createTables();
        } catch (SQLException exception) {
            plugin.getLogger().severe("Error inicializando base de datos: " + exception.getMessage());
        }
    }

    private void createTables() throws SQLException {
        String sanctionsSql = plugin.getSettings().isMysql()
                ? """
                CREATE TABLE IF NOT EXISTS sanctions (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    target_uuid VARCHAR(36) NOT NULL,
                    target_name VARCHAR(32) NOT NULL,
                    staff_name VARCHAR(32) NOT NULL,
                    type VARCHAR(24) NOT NULL,
                    reason TEXT NOT NULL,
                    created_at BIGINT NOT NULL,
                    expires_at BIGINT,
                    active TINYINT(1) NOT NULL
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                """
                : """
                CREATE TABLE IF NOT EXISTS sanctions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    target_uuid TEXT NOT NULL,
                    target_name TEXT NOT NULL,
                    staff_name TEXT NOT NULL,
                    type TEXT NOT NULL,
                    reason TEXT NOT NULL,
                    created_at INTEGER NOT NULL,
                    expires_at INTEGER,
                    active INTEGER NOT NULL
                )
                """;

        String warningsSql = plugin.getSettings().isMysql()
                ? """
                CREATE TABLE IF NOT EXISTS warnings (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    target_uuid VARCHAR(36) NOT NULL,
                    target_name VARCHAR(32) NOT NULL,
                    staff_name VARCHAR(32) NOT NULL,
                    reason TEXT NOT NULL,
                    created_at BIGINT NOT NULL,
                    expires_at BIGINT NOT NULL,
                    active TINYINT(1) NOT NULL DEFAULT 1
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                """
                : """
                CREATE TABLE IF NOT EXISTS warnings (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    target_uuid TEXT NOT NULL,
                    target_name TEXT NOT NULL,
                    staff_name TEXT NOT NULL,
                    reason TEXT NOT NULL,
                    created_at INTEGER NOT NULL,
                    expires_at INTEGER NOT NULL,
                    active INTEGER NOT NULL DEFAULT 1
                )
                """;

        String playerIpsSql = plugin.getSettings().isMysql()
                ? """
                CREATE TABLE IF NOT EXISTS player_ips (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    uuid VARCHAR(36) NOT NULL,
                    ip VARCHAR(45) NOT NULL,
                    last_seen BIGINT NOT NULL,
                    UNIQUE KEY unique_uuid (uuid)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                """
                : """
                CREATE TABLE IF NOT EXISTS player_ips (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    uuid TEXT NOT NULL UNIQUE,
                    ip TEXT NOT NULL,
                    last_seen INTEGER NOT NULL
                )
                """;

        String playerNotesSql = plugin.getSettings().isMysql()
                ? """
                CREATE TABLE IF NOT EXISTS player_notes (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    target_uuid VARCHAR(36) NOT NULL,
                    staff_name VARCHAR(32) NOT NULL,
                    note TEXT NOT NULL,
                    created_at BIGINT NOT NULL
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                """
                : """
                CREATE TABLE IF NOT EXISTS player_notes (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    target_uuid TEXT NOT NULL,
                    staff_name TEXT NOT NULL,
                    note TEXT NOT NULL,
                    created_at INTEGER NOT NULL
                )
                """;

        try (Statement statement = connection.createStatement()) {
            statement.execute(sanctionsSql);
            statement.execute(warningsSql);
            statement.execute(playerIpsSql);
            statement.execute(playerNotesSql);
        }
    }

    private Connection createSqliteConnection() throws SQLException {
        String dbName = plugin.getSettings().getDatabaseFile();
        File databaseFile = new File(plugin.getDataFolder(), dbName);
        if (!databaseFile.getParentFile().exists()) {
            databaseFile.getParentFile().mkdirs();
        }
        return DriverManager.getConnection("jdbc:sqlite:" + databaseFile.getAbsolutePath());
    }

    private Connection createMysqlConnection() throws SQLException {
        ConfigSettings settings = plugin.getSettings();
        String url = "jdbc:mysql://" + settings.getMysqlHost() + ":" + settings.getMysqlPort() + "/"
                + settings.getMysqlDatabase()
                + "?useSSL=" + settings.isMysqlUseSsl()
                + "&allowPublicKeyRetrieval=true&serverTimezone=UTC";
        return DriverManager.getConnection(url, settings.getMysqlUsername(), settings.getMysqlPassword());
    }

    public void savePlayerIp(UUID uuid, String ip) {
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            String sql = "INSERT OR REPLACE INTO player_ips (uuid, ip, last_seen) VALUES (?, ?, ?)";
            if (plugin.getSettings().isMysql()) {
                sql = "INSERT INTO player_ips (uuid, ip, last_seen) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE ip = VALUES(ip), last_seen = VALUES(last_seen)";
            }
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, uuid.toString());
                statement.setString(2, ip);
                statement.setLong(3, System.currentTimeMillis());
                statement.executeUpdate();
            } catch (SQLException exception) {
                plugin.getLogger().warning("No se pudo guardar IP: " + exception.getMessage());
            }
        });
    }

    public List<String> getAlts(UUID uuid) {
        String ip = null;
        String findIp = "SELECT ip FROM player_ips WHERE uuid = ?";
        try (PreparedStatement statement = connection.prepareStatement(findIp)) {
            statement.setString(1, uuid.toString());
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    ip = rs.getString("ip");
                }
            }
        } catch (SQLException exception) {
            plugin.getLogger().warning("No se pudo buscar IP: " + exception.getMessage());
            return List.of();
        }

        if (ip == null) {
            return List.of();
        }

        List<String> alts = new ArrayList<>();
        String findAlts = "SELECT uuid FROM player_ips WHERE ip = ? AND uuid != ?";
        try (PreparedStatement statement = connection.prepareStatement(findAlts)) {
            statement.setString(1, ip);
            statement.setString(2, uuid.toString());
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    alts.add(rs.getString("uuid"));
                }
            }
        } catch (SQLException exception) {
            plugin.getLogger().warning("No se pudieron buscar alts: " + exception.getMessage());
        }
        return alts;
    }

    public List<Map<String, String>> getPlayerSanctions(UUID uuid, String type) {
        List<Map<String, String>> sanctions = new ArrayList<>();
        String sql = "SELECT id, staff_name, reason, created_at, active FROM sanctions WHERE target_uuid = ? AND type = ? ORDER BY created_at DESC";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, uuid.toString());
            statement.setString(2, type.toUpperCase());
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    Map<String, String> s = new java.util.HashMap<>();
                    s.put("id", String.valueOf(rs.getInt("id")));
                    s.put("staff", rs.getString("staff_name"));
                    s.put("reason", rs.getString("reason"));
                    s.put("created_at", String.valueOf(rs.getLong("created_at")));
                    s.put("active", String.valueOf(rs.getInt("active")));
                    sanctions.add(s);
                }
            }
        } catch (SQLException exception) {
            plugin.getLogger().warning("No se pudieron cargar sanciones: " + exception.getMessage());
        }
        return sanctions;
    }

    public List<Map<String, String>> getPlayerWarnings(UUID uuid) {
        List<Map<String, String>> warnings = new ArrayList<>();
        String sql = "SELECT id, staff_name, reason, created_at, active FROM warnings WHERE target_uuid = ? ORDER BY created_at DESC";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, uuid.toString());
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    Map<String, String> w = new java.util.HashMap<>();
                    w.put("id", String.valueOf(rs.getInt("id")));
                    w.put("staff", rs.getString("staff_name"));
                    w.put("reason", rs.getString("reason"));
                    w.put("created_at", String.valueOf(rs.getLong("created_at")));
                    w.put("active", String.valueOf(rs.getInt("active")));
                    warnings.add(w);
                }
            }
        } catch (SQLException exception) {
            plugin.getLogger().warning("No se pudieron cargar advertencias: " + exception.getMessage());
        }
        return warnings;
    }

    public List<Map<String, String>> getPlayerNotes(UUID uuid) {
        List<Map<String, String>> notes = new ArrayList<>();
        String sql = "SELECT id, staff_name, note, created_at FROM player_notes WHERE target_uuid = ? ORDER BY created_at DESC";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, uuid.toString());
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    Map<String, String> note = new java.util.HashMap<>();
                    note.put("id", String.valueOf(rs.getInt("id")));
                    note.put("staff", rs.getString("staff_name"));
                    note.put("note", rs.getString("note"));
                    note.put("created_at", String.valueOf(rs.getLong("created_at")));
                    notes.add(note);
                }
            }
        } catch (SQLException exception) {
            plugin.getLogger().warning("No se pudieron cargar notas: " + exception.getMessage());
        }
        return notes;
    }

    public void addPlayerNote(UUID uuid, String staffName, String note) {
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            String sql = "INSERT INTO player_notes (target_uuid, staff_name, note, created_at) VALUES (?, ?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, uuid.toString());
                statement.setString(2, staffName);
                statement.setString(3, note);
                statement.setLong(4, System.currentTimeMillis());
                statement.executeUpdate();
            } catch (SQLException exception) {
                plugin.getLogger().warning("No se pudo agregar nota: " + exception.getMessage());
            }
        });
    }

    public void deletePlayerNote(int noteId) {
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            String sql = "DELETE FROM player_notes WHERE id = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, noteId);
                statement.executeUpdate();
            } catch (SQLException exception) {
                plugin.getLogger().warning("No se pudo eliminar nota: " + exception.getMessage());
            }
        });
    }

    public Connection getConnection() {
        return connection;
    }

    public void close() {
        if (connection == null) {
            return;
        }
        try {
            connection.close();
        } catch (SQLException exception) {
            plugin.getLogger().warning("No se pudo cerrar la conexión de base de datos: " + exception.getMessage());
        }
    }
}
