package com.revers.security.manager;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ConfigSettings {

    private final String prefix;
    private final String language;
    private final String databaseType;
    private final String databaseFile;
    private final String mysqlHost;
    private final int mysqlPort;
    private final String mysqlDatabase;
    private final String mysqlUsername;
    private final String mysqlPassword;
    private final boolean mysqlUseSsl;
    private final boolean securityModuleEnabled;
    private final boolean geoIpEnabled;
    private final boolean geoIpBlockVpn;
    private final boolean geoIpBlockOnFailure;
    private final boolean antiCheatEnabled;
    private final boolean antiCheatSpeedEnabled;
    private final boolean antiCheatFlyEnabled;
    private final boolean antiCheatReachEnabled;
    private final boolean antiCheatKillauraEnabled;
    private final boolean antiCheatNoFallEnabled;
    private final boolean antiCheatScaffoldEnabled;
    private final boolean antiCheatTowerEnabled;
    private final double maxReach;
    private final double maxSpeed;
    private final double maxVerticalSpeed;
    private final int maxCps;
    private final double maxAngleChange;
    private final int maxBlocksPerSecond;
    private final int maxTowerBlocks;
    private final int autoBanSpeed;
    private final int autoBanFly;
    private final int autoBanReach;
    private final int autoBanKillaura;
    private final int autoBanNoFall;
    private final int autoBanScaffold;
    private final int autoBanTower;
    private final boolean oreAlertEnabled;
    private final int oreWindowMinutes;
    private final Map<Material, Integer> oreThresholds;
    private final boolean staffModeEnabled;
    private final boolean staffSocialSpyDefault;
    private final boolean staffAutoVanish;
    private final boolean warningsEnabled;
    private final int warningThreshold;
    private final int warningExpirationDays;
    private final int warningMuteDuration;
    private final boolean freezeGuiEnabled;
    private final Map<String, DiscordChannelSettings> discordChannels;

    private final String serverName;
    private final int dbPoolMaxSize;
    private final int dbPoolConnectionTimeoutMs;
    private final boolean vanishEnabled;
    private final boolean vanishEffectEnabled;
    private final boolean vanishShowInTab;
    private final boolean moderationFreezeSlowness;
    private final boolean moderationFreezeBlindness;
    private final int moderationAutoUnfreezeSeconds;
    private final boolean staffSosEnabled;
    private final int staffSosCooldownSeconds;
    private final int reportMaxReasonLength;
    private final long alertCooldownMs;
    private final int violationDecaySeconds;
    private final List<String> checkWorldBlacklist;
    private final List<String> checkPlayerWhitelist;
    private final List<String> oreAlertExcludedWorlds;
    private final boolean altsEnabled;
    private final int altsMaxPerPage;
    private final boolean historyEnabled;
    private final List<String> historyHideTabs;
    private final boolean soundEffectsEnabled;

    private ConfigSettings(
            String prefix,
            String language,
            String databaseType,
            String databaseFile,
            String mysqlHost,
            int mysqlPort,
            String mysqlDatabase,
            String mysqlUsername,
            String mysqlPassword,
            boolean mysqlUseSsl,
            boolean securityModuleEnabled,
            boolean geoIpEnabled,
            boolean geoIpBlockVpn,
            boolean geoIpBlockOnFailure,
            boolean antiCheatEnabled,
            boolean antiCheatSpeedEnabled,
            boolean antiCheatFlyEnabled,
            boolean antiCheatReachEnabled,
            boolean antiCheatKillauraEnabled,
            boolean antiCheatNoFallEnabled,
            boolean antiCheatScaffoldEnabled,
            boolean antiCheatTowerEnabled,
            double maxReach,
            double maxSpeed,
            double maxVerticalSpeed,
            int maxCps,
            double maxAngleChange,
            int maxBlocksPerSecond,
            int maxTowerBlocks,
            int autoBanSpeed,
            int autoBanFly,
            int autoBanReach,
            int autoBanKillaura,
            int autoBanNoFall,
            int autoBanScaffold,
            int autoBanTower,
            boolean oreAlertEnabled,
            int oreWindowMinutes,
            Map<Material, Integer> oreThresholds,
            boolean staffModeEnabled,
            boolean staffSocialSpyDefault,
            boolean staffAutoVanish,
            boolean warningsEnabled,
            int warningThreshold,
            int warningExpirationDays,
            int warningMuteDuration,
            boolean freezeGuiEnabled,
            Map<String, DiscordChannelSettings> discordChannels,
            String serverName,
            int dbPoolMaxSize,
            int dbPoolConnectionTimeoutMs,
            boolean vanishEnabled,
            boolean vanishEffectEnabled,
            boolean vanishShowInTab,
            boolean moderationFreezeSlowness,
            boolean moderationFreezeBlindness,
            int moderationAutoUnfreezeSeconds,
            boolean staffSosEnabled,
            int staffSosCooldownSeconds,
            int reportMaxReasonLength,
            long alertCooldownMs,
            int violationDecaySeconds,
            List<String> checkWorldBlacklist,
            List<String> checkPlayerWhitelist,
            List<String> oreAlertExcludedWorlds,
            boolean altsEnabled,
            int altsMaxPerPage,
            boolean historyEnabled,
            List<String> historyHideTabs,
            boolean soundEffectsEnabled
    ) {
        this.prefix = prefix;
        this.language = language;
        this.databaseType = databaseType;
        this.databaseFile = databaseFile;
        this.mysqlHost = mysqlHost;
        this.mysqlPort = mysqlPort;
        this.mysqlDatabase = mysqlDatabase;
        this.mysqlUsername = mysqlUsername;
        this.mysqlPassword = mysqlPassword;
        this.mysqlUseSsl = mysqlUseSsl;
        this.securityModuleEnabled = securityModuleEnabled;
        this.geoIpEnabled = geoIpEnabled;
        this.geoIpBlockVpn = geoIpBlockVpn;
        this.geoIpBlockOnFailure = geoIpBlockOnFailure;
        this.antiCheatEnabled = antiCheatEnabled;
        this.antiCheatSpeedEnabled = antiCheatSpeedEnabled;
        this.antiCheatFlyEnabled = antiCheatFlyEnabled;
        this.antiCheatReachEnabled = antiCheatReachEnabled;
        this.antiCheatKillauraEnabled = antiCheatKillauraEnabled;
        this.antiCheatNoFallEnabled = antiCheatNoFallEnabled;
        this.antiCheatScaffoldEnabled = antiCheatScaffoldEnabled;
        this.antiCheatTowerEnabled = antiCheatTowerEnabled;
        this.maxReach = maxReach;
        this.maxSpeed = maxSpeed;
        this.maxVerticalSpeed = maxVerticalSpeed;
        this.maxCps = maxCps;
        this.maxAngleChange = maxAngleChange;
        this.maxBlocksPerSecond = maxBlocksPerSecond;
        this.maxTowerBlocks = maxTowerBlocks;
        this.autoBanSpeed = autoBanSpeed;
        this.autoBanFly = autoBanFly;
        this.autoBanReach = autoBanReach;
        this.autoBanKillaura = autoBanKillaura;
        this.autoBanNoFall = autoBanNoFall;
        this.autoBanScaffold = autoBanScaffold;
        this.autoBanTower = autoBanTower;
        this.oreAlertEnabled = oreAlertEnabled;
        this.oreWindowMinutes = oreWindowMinutes;
        this.oreThresholds = oreThresholds;
        this.staffModeEnabled = staffModeEnabled;
        this.staffSocialSpyDefault = staffSocialSpyDefault;
        this.staffAutoVanish = staffAutoVanish;
        this.warningsEnabled = warningsEnabled;
        this.warningThreshold = warningThreshold;
        this.warningExpirationDays = warningExpirationDays;
        this.warningMuteDuration = warningMuteDuration;
        this.freezeGuiEnabled = freezeGuiEnabled;
        this.discordChannels = discordChannels;
        this.serverName = serverName;
        this.dbPoolMaxSize = dbPoolMaxSize;
        this.dbPoolConnectionTimeoutMs = dbPoolConnectionTimeoutMs;
        this.vanishEnabled = vanishEnabled;
        this.vanishEffectEnabled = vanishEffectEnabled;
        this.vanishShowInTab = vanishShowInTab;
        this.moderationFreezeSlowness = moderationFreezeSlowness;
        this.moderationFreezeBlindness = moderationFreezeBlindness;
        this.moderationAutoUnfreezeSeconds = moderationAutoUnfreezeSeconds;
        this.staffSosEnabled = staffSosEnabled;
        this.staffSosCooldownSeconds = staffSosCooldownSeconds;
        this.reportMaxReasonLength = reportMaxReasonLength;
        this.alertCooldownMs = alertCooldownMs;
        this.violationDecaySeconds = violationDecaySeconds;
        this.checkWorldBlacklist = checkWorldBlacklist;
        this.checkPlayerWhitelist = checkPlayerWhitelist;
        this.oreAlertExcludedWorlds = oreAlertExcludedWorlds;
        this.altsEnabled = altsEnabled;
        this.altsMaxPerPage = altsMaxPerPage;
        this.historyEnabled = historyEnabled;
        this.historyHideTabs = historyHideTabs;
        this.soundEffectsEnabled = soundEffectsEnabled;
    }

    public static ConfigSettings from(FileConfiguration config) {
        String prefix = config.getString("settings.prefix", "&8[&5Revers&dSecurity&8] ");
        String language = config.getString("settings.language", "es_ES");
        String databaseType = config.getString("database.type", "sqlite");
        String databaseFile = config.getString("database.sqlite.file", "reverssecurity.db");
        String mysqlHost = config.getString("database.mysql.host", "localhost");
        int mysqlPort = config.getInt("database.mysql.port", 3306);
        String mysqlDatabase = config.getString("database.mysql.database", "reverssecurity");
        String mysqlUsername = config.getString("database.mysql.username", "root");
        String mysqlPassword = config.getString("database.mysql.password", "");
        boolean mysqlUseSsl = config.getBoolean("database.mysql.use-ssl", false);

        boolean securityModuleEnabled = config.getBoolean("modules.security.enabled", true);
        boolean geoIpEnabled = config.getBoolean("modules.security.geoip.enabled", true);
        boolean geoIpBlockVpn = config.getBoolean("modules.security.geoip.block-vpn", true);
        boolean geoIpBlockOnFailure = config.getBoolean("modules.security.geoip.block-on-failure", false);

        boolean antiCheatEnabled = config.getBoolean("modules.anti-cheat.enabled", true);
        boolean antiCheatSpeedEnabled = config.getBoolean("modules.anti-cheat.checks.speed", true);
        boolean antiCheatFlyEnabled = config.getBoolean("modules.anti-cheat.checks.fly", true);
        boolean antiCheatReachEnabled = config.getBoolean("modules.anti-cheat.checks.reach", true);
        boolean antiCheatKillauraEnabled = config.getBoolean("modules.anti-cheat.checks.killaura", true);
        boolean antiCheatNoFallEnabled = config.getBoolean("modules.anti-cheat.checks.nofall", true);
        boolean antiCheatScaffoldEnabled = config.getBoolean("modules.anti-cheat.checks.scaffold", true);
        boolean antiCheatTowerEnabled = config.getBoolean("modules.anti-cheat.checks.tower", true);

        double maxReach = config.getDouble("modules.anti-cheat.thresholds.max-reach", 3.5);
        double maxSpeed = config.getDouble("modules.anti-cheat.thresholds.max-speed", 0.45);
        double maxVerticalSpeed = config.getDouble("modules.anti-cheat.thresholds.max-vertical-speed", 0.5);
        int maxCps = config.getInt("modules.anti-cheat.thresholds.max-cps", 20);
        double maxAngleChange = config.getDouble("modules.anti-cheat.thresholds.max-angle-change", 90.0);
        int maxBlocksPerSecond = config.getInt("modules.anti-cheat.thresholds.max-blocks-per-second", 15);
        int maxTowerBlocks = config.getInt("modules.anti-cheat.thresholds.max-tower-blocks", 5);
        int autoBanSpeed = config.getInt("modules.anti-cheat.auto-ban.speed", 0);
        int autoBanFly = config.getInt("modules.anti-cheat.auto-ban.fly", 5);
        int autoBanReach = config.getInt("modules.anti-cheat.auto-ban.reach", 0);
        int autoBanKillaura = config.getInt("modules.anti-cheat.auto-ban.killaura", 3);
        int autoBanNoFall = config.getInt("modules.anti-cheat.auto-ban.nofall", 0);
        int autoBanScaffold = config.getInt("modules.anti-cheat.auto-ban.scaffold", 0);
        int autoBanTower = config.getInt("modules.anti-cheat.auto-ban.tower", 0);

        boolean oreAlertEnabled = config.getBoolean("modules.ore-alert.enabled", true);
        int oreWindowMinutes = config.getInt("modules.ore-alert.window-minutes", 5);
        Map<Material, Integer> oreThresholds = parseOreThresholds(config.getConfigurationSection("modules.ore-alert.tracked-ores"));

        boolean staffModeEnabled = config.getBoolean("modules.staff-mode.enabled", true);
        boolean staffSocialSpyDefault = config.getBoolean("modules.staff-mode.enable-social-spy-by-default", true);
        boolean staffAutoVanish = config.getBoolean("modules.staff-mode.enable-auto-vanish", true);

        boolean warningsEnabled = config.getBoolean("modules.warnings.enabled", true);
        int warningThreshold = config.getInt("modules.warnings.threshold", 3);
        int warningExpirationDays = config.getInt("modules.warnings.expiration-days", 7);
        int warningMuteDuration = config.getInt("modules.warnings.mute-duration-minutes", 30);
        boolean freezeGuiEnabled = config.getBoolean("modules.freeze-gui.enabled", true);

        String serverName = config.getString("server.name", "ReversSecurity");
        int dbPoolMaxSize = config.getInt("database.pool.max-pool-size", 10);
        int dbPoolConnectionTimeoutMs = config.getInt("database.pool.connection-timeout-ms", 5000);
        boolean vanishEnabled = config.getBoolean("modules.vanish.enabled", true);
        boolean vanishEffectEnabled = config.getBoolean("modules.vanish.effect-enabled", true);
        boolean vanishShowInTab = config.getBoolean("modules.vanish.show-in-tab", true);
        boolean moderationFreezeSlowness = config.getBoolean("modules.moderation.freeze-effects.slowness", true);
        boolean moderationFreezeBlindness = config.getBoolean("modules.moderation.freeze-effects.blindness", true);
        int moderationAutoUnfreezeSeconds = config.getInt("modules.moderation.auto-unfreeze-seconds", 0);
        boolean staffSosEnabled = config.getBoolean("modules.staff-sos.enabled", true);
        int staffSosCooldownSeconds = config.getInt("modules.staff-sos.cooldown-seconds", 0);
        int reportMaxReasonLength = config.getInt("modules.report.max-reason-length", 100);
        long alertCooldownMs = config.getLong("modules.anti-cheat.alerts.cooldown-ms", 5000);
        int violationDecaySeconds = config.getInt("modules.anti-cheat.alerts.violation-decay-seconds", 30);
        List<String> checkWorldBlacklist = config.getStringList("modules.anti-cheat.check-world-blacklist");
        List<String> checkPlayerWhitelist = config.getStringList("modules.anti-cheat.check-player-whitelist");
        List<String> oreAlertExcludedWorlds = config.getStringList("modules.ore-alert.excluded-worlds");
        boolean altsEnabled = config.getBoolean("modules.alts.enabled", true);
        int altsMaxPerPage = config.getInt("modules.alts.max-alts-per-page", 45);
        boolean historyEnabled = config.getBoolean("modules.history.enabled", true);
        List<String> historyHideTabs = config.getStringList("modules.history.hide-tabs");
        boolean soundEffectsEnabled = config.getBoolean("modules.sound-effects.enabled", true);

        Map<String, DiscordChannelSettings> channels = parseDiscordChannels(config);

        return new ConfigSettings(
                prefix,
                language,
                databaseType,
                databaseFile,
                mysqlHost,
                mysqlPort,
                mysqlDatabase,
                mysqlUsername,
                mysqlPassword,
                mysqlUseSsl,
                securityModuleEnabled,
                geoIpEnabled,
                geoIpBlockVpn,
                geoIpBlockOnFailure,
                antiCheatEnabled,
                antiCheatSpeedEnabled,
                antiCheatFlyEnabled,
                antiCheatReachEnabled,
                antiCheatKillauraEnabled,
                antiCheatNoFallEnabled,
                antiCheatScaffoldEnabled,
                antiCheatTowerEnabled,
                maxReach,
                maxSpeed,
                maxVerticalSpeed,
                maxCps,
                maxAngleChange,
                maxBlocksPerSecond,
                maxTowerBlocks,
                autoBanSpeed,
                autoBanFly,
                autoBanReach,
                autoBanKillaura,
                autoBanNoFall,
                autoBanScaffold,
                autoBanTower,
                oreAlertEnabled,
                oreWindowMinutes,
                oreThresholds,
                staffModeEnabled,
                staffSocialSpyDefault,
                staffAutoVanish,
                warningsEnabled,
                warningThreshold,
                warningExpirationDays,
                warningMuteDuration,
                freezeGuiEnabled,
                channels,
                serverName,
                dbPoolMaxSize,
                dbPoolConnectionTimeoutMs,
                vanishEnabled,
                vanishEffectEnabled,
                vanishShowInTab,
                moderationFreezeSlowness,
                moderationFreezeBlindness,
                moderationAutoUnfreezeSeconds,
                staffSosEnabled,
                staffSosCooldownSeconds,
                reportMaxReasonLength,
                alertCooldownMs,
                violationDecaySeconds,
                checkWorldBlacklist,
                checkPlayerWhitelist,
                oreAlertExcludedWorlds,
                altsEnabled,
                altsMaxPerPage,
                historyEnabled,
                historyHideTabs,
                soundEffectsEnabled
        );
    }

    private static Map<Material, Integer> parseOreThresholds(ConfigurationSection section) {
        Map<Material, Integer> result = new HashMap<>();
        if (section == null) {
            result.put(Material.DIAMOND_ORE, 5);
            result.put(Material.ANCIENT_DEBRIS, 2);
            return result;
        }
        for (String key : section.getKeys(false)) {
            Material material = Material.matchMaterial(key.toUpperCase(Locale.ROOT));
            if (material == null) {
                continue;
            }
            int threshold = section.getInt(key, 5);
            if (threshold > 0) {
                result.put(material, threshold);
            }
        }
        return result;
    }

    private static Map<String, DiscordChannelSettings> parseDiscordChannels(FileConfiguration config) {
        Map<String, DiscordChannelSettings> channels = new HashMap<>();
        channels.put("anticheat", DiscordChannelSettings.from(config, "discord.anticheat"));
        channels.put("ore-alerts", DiscordChannelSettings.from(config, "discord.ore-alerts"));
        channels.put("staff-actions", DiscordChannelSettings.from(config, "discord.staff-actions"));
        channels.put("report", DiscordChannelSettings.from(config, "discord.report"));
        channels.put("staff-sos", DiscordChannelSettings.from(config, "discord.staff-sos"));
        return channels;
    }

    public String getPrefix() {
        return prefix;
    }

    public String getLanguage() {
        return language;
    }

    public String getDatabaseFile() {
        return databaseFile;
    }

    public String getDatabaseType() {
        return databaseType;
    }

    public boolean isMysql() {
        return "mysql".equalsIgnoreCase(databaseType);
    }

    public String getMysqlHost() {
        return mysqlHost;
    }

    public int getMysqlPort() {
        return mysqlPort;
    }

    public String getMysqlDatabase() {
        return mysqlDatabase;
    }

    public String getMysqlUsername() {
        return mysqlUsername;
    }

    public String getMysqlPassword() {
        return mysqlPassword;
    }

    public boolean isMysqlUseSsl() {
        return mysqlUseSsl;
    }

    public boolean isSecurityModuleEnabled() {
        return securityModuleEnabled;
    }

    public boolean isGeoIpEnabled() {
        return geoIpEnabled;
    }

    public boolean isGeoIpBlockVpn() {
        return geoIpBlockVpn;
    }

    public boolean isGeoIpBlockOnFailure() {
        return geoIpBlockOnFailure;
    }

    public boolean isAntiCheatEnabled() {
        return antiCheatEnabled;
    }

    public boolean isAntiCheatSpeedEnabled() {
        return antiCheatSpeedEnabled;
    }

    public boolean isAntiCheatFlyEnabled() {
        return antiCheatFlyEnabled;
    }

    public boolean isAntiCheatReachEnabled() {
        return antiCheatReachEnabled;
    }

    public boolean isAntiCheatKillauraEnabled() {
        return antiCheatKillauraEnabled;
    }

    public boolean isAntiCheatNoFallEnabled() {
        return antiCheatNoFallEnabled;
    }

    public boolean isAntiCheatScaffoldEnabled() {
        return antiCheatScaffoldEnabled;
    }

    public boolean isAntiCheatTowerEnabled() {
        return antiCheatTowerEnabled;
    }

    public double getMaxReach() {
        return maxReach;
    }

    public double getMaxSpeed() {
        return maxSpeed;
    }

    public double getMaxVerticalSpeed() {
        return maxVerticalSpeed;
    }

    public int getMaxCps() {
        return maxCps;
    }

    public double getMaxAngleChange() {
        return maxAngleChange;
    }

    public int getMaxBlocksPerSecond() {
        return maxBlocksPerSecond;
    }

    public int getMaxTowerBlocks() {
        return maxTowerBlocks;
    }

    public int getAutoBanThreshold(String check) {
        return switch (check.toLowerCase()) {
            case "speed" -> autoBanSpeed;
            case "fly" -> autoBanFly;
            case "reach" -> autoBanReach;
            case "killaura" -> autoBanKillaura;
            case "nofall" -> autoBanNoFall;
            case "scaffold" -> autoBanScaffold;
            case "tower" -> autoBanTower;
            default -> 0;
        };
    }

    public boolean isOreAlertEnabled() {
        return oreAlertEnabled;
    }

    public int getOreWindowMinutes() {
        return oreWindowMinutes;
    }

    public Map<Material, Integer> getOreThresholds() {
        return Collections.unmodifiableMap(oreThresholds);
    }

    public boolean isStaffModeEnabled() {
        return staffModeEnabled;
    }

    public boolean isStaffSocialSpyDefault() {
        return staffSocialSpyDefault;
    }

    public boolean isStaffAutoVanish() {
        return staffAutoVanish;
    }

    public boolean isWarningsEnabled() {
        return warningsEnabled;
    }

    public boolean isFreezeGuiEnabled() {
        return freezeGuiEnabled;
    }

    public int getWarningThreshold() {
        return warningThreshold;
    }

    public int getWarningExpirationDays() {
        return warningExpirationDays;
    }

    public int getWarningMuteDuration() {
        return warningMuteDuration;
    }

    public DiscordChannelSettings getDiscordChannel(String channel) {
        return discordChannels.get(channel);
    }

    public String getServerName() {
        return serverName;
    }

    public int getDbPoolMaxSize() {
        return dbPoolMaxSize;
    }

    public int getDbPoolConnectionTimeoutMs() {
        return dbPoolConnectionTimeoutMs;
    }

    public boolean isVanishEnabled() {
        return vanishEnabled;
    }

    public boolean isVanishEffectEnabled() {
        return vanishEffectEnabled;
    }

    public boolean isVanishShowInTab() {
        return vanishShowInTab;
    }

    public boolean isModerationFreezeSlowness() {
        return moderationFreezeSlowness;
    }

    public boolean isModerationFreezeBlindness() {
        return moderationFreezeBlindness;
    }

    public int getModerationAutoUnfreezeSeconds() {
        return moderationAutoUnfreezeSeconds;
    }

    public boolean isStaffSosEnabled() {
        return staffSosEnabled;
    }

    public int getStaffSosCooldownSeconds() {
        return staffSosCooldownSeconds;
    }

    public int getReportMaxReasonLength() {
        return reportMaxReasonLength;
    }

    public long getAlertCooldownMs() {
        return alertCooldownMs;
    }

    public int getViolationDecaySeconds() {
        return violationDecaySeconds;
    }

    public List<String> getCheckWorldBlacklist() {
        return checkWorldBlacklist;
    }

    public List<String> getCheckPlayerWhitelist() {
        return checkPlayerWhitelist;
    }

    public List<String> getOreAlertExcludedWorlds() {
        return oreAlertExcludedWorlds;
    }

    public boolean isAltsEnabled() {
        return altsEnabled;
    }

    public int getAltsMaxPerPage() {
        return altsMaxPerPage;
    }

    public boolean isHistoryEnabled() {
        return historyEnabled;
    }

    public List<String> getHistoryHideTabs() {
        return historyHideTabs;
    }

    public boolean isSoundEffectsEnabled() {
        return soundEffectsEnabled;
    }

    public record DiscordChannelSettings(
            boolean enabled,
            String webhookUrl,
            String username,
            String avatarUrl,
            String embedTitle,
            String embedColor
    ) {
        public static DiscordChannelSettings from(FileConfiguration config, String path) {
            return new DiscordChannelSettings(
                    config.getBoolean(path + ".enabled", false),
                    config.getString(path + ".webhook-url", ""),
                    config.getString(path + ".username", "ReversSecurity"),
                    config.getString(path + ".avatar-url", ""),
                    config.getString(path + ".embed-title", "ReversSecurity Alert"),
                    config.getString(path + ".embed-color", "#8A2BE2")
            );
        }
    }
}
