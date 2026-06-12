package com.revers.security;

import com.revers.security.commands.BanCommand;
import com.revers.security.commands.FreezeCommand;
import com.revers.security.commands.KickCommand;
import com.revers.security.commands.MuteCommand;
import com.revers.security.commands.AltsCommand;
import com.revers.security.commands.HistoryCommand;
import com.revers.security.commands.ReportCommand;
import com.revers.security.commands.ReversCommand;
import com.revers.security.commands.StaffChatCommand;
import com.revers.security.commands.StaffCommand;
import com.revers.security.commands.StaffSosCommand;
import com.revers.security.commands.UnmuteCommand;
import com.revers.security.commands.UnwarnCommand;
import com.revers.security.commands.VanishCommand;
import com.revers.security.commands.WarnCommand;
import com.revers.security.commands.WarningsCommand;
import com.revers.security.commands.TempBanCommand;
import com.revers.security.commands.UnbanCommand;
import com.revers.security.commands.ClearChatCommand;
import com.revers.security.commands.NoteCommand;
import com.revers.security.commands.WhoisCommand;
import com.revers.security.listeners.AdvancedAntiCheatListener;
import com.revers.security.listeners.GeoIpLoginListener;
import com.revers.security.listeners.ModerationListener;
import com.revers.security.listeners.OreAlertListener;
import com.revers.security.listeners.SocialSpyListener;
import com.revers.security.listeners.StaffChatListener;
import com.revers.security.listeners.StaffToolListener;
import com.revers.security.listeners.VanishListener;
import com.revers.security.listeners.FreezeGuiListener;
import com.revers.security.listeners.AltsGuiListener;
import com.revers.security.listeners.HistoryGuiListener;
import com.revers.security.listeners.ScaffoldTowerListener;
import com.revers.security.manager.ConfigManager;
import com.revers.security.manager.ConfigSettings;
import com.revers.security.manager.ConfigValidator;
import com.revers.security.manager.DatabaseManager;
import com.revers.security.manager.GeoIpManager;
import com.revers.security.manager.ModerationManager;
import com.revers.security.manager.OreAlertManager;
import com.revers.security.manager.StaffModeManager;
import com.revers.security.manager.WarningManager;
import com.revers.security.manager.WebhookManager;
import com.revers.security.manager.SoundManager;

import org.bstats.bukkit.Metrics;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class ReversSecurity extends JavaPlugin {

    private ConfigManager configManager;
    private ConfigSettings settings;
    private DatabaseManager databaseManager;
    private ConfigValidator configValidator;
    private ModerationManager moderationManager;
    private StaffModeManager staffModeManager;
    private WarningManager warningManager;
    private GeoIpManager geoIpManager;
    private WebhookManager webhookManager;
    private OreAlertManager oreAlertManager;
    private SoundManager soundManager;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        configManager.load();
        this.settings = ConfigSettings.from(getConfig());
        this.configValidator = new ConfigValidator(this);
        List<String> startupWarnings = configValidator.validate(settings);

        this.databaseManager = new DatabaseManager(this);
        databaseManager.init();

        this.webhookManager = new WebhookManager(this);
        this.moderationManager = new ModerationManager(this, databaseManager);
        moderationManager.loadActiveSanctions();

        this.staffModeManager = new StaffModeManager(this);
        staffModeManager.loadVanishedPlayers();
        this.warningManager = new WarningManager(this, databaseManager);
        this.geoIpManager = new GeoIpManager(this);
        this.oreAlertManager = new OreAlertManager(this);
        oreAlertManager.loadPlacedBlocks();
        this.soundManager = new SoundManager(this);

        registerCommands();
        registerListeners();

        displayStartupMessage(startupWarnings);

        // Inicializar bStats
        new Metrics(this, 31955);
        getLogger().info("✓ bStats metrics inicializado");


    }

    @Override
    public void onDisable() {
        if (warningManager != null) {
            warningManager.shutdown();
        }
        if (databaseManager != null) {
            databaseManager.close();
        }
        if (oreAlertManager != null) {
            oreAlertManager.savePlacedBlocks();
        }
        if (staffModeManager != null) {
            staffModeManager.saveVanishedPlayers();
        }
        getLogger().info("ReversSecurity deshabilitado.");
    }

    private void registerCommands() {
        getCommand("staff").setExecutor(new StaffCommand(this));
        getCommand("vanish").setExecutor(new VanishCommand(this));
        getCommand("ban").setExecutor(new BanCommand(this));
        getCommand("mute").setExecutor(new MuteCommand(this));
        getCommand("kick").setExecutor(new KickCommand(this));
        getCommand("freeze").setExecutor(new FreezeCommand(this));
        getCommand("warn").setExecutor(new WarnCommand(this));
        getCommand("warnings").setExecutor(new WarningsCommand(this));
        getCommand("unwarn").setExecutor(new UnwarnCommand(this));
        getCommand("unmute").setExecutor(new UnmuteCommand(this));
        getCommand("revers").setExecutor(new ReversCommand(this));
        getCommand("staffchat").setExecutor(new StaffChatCommand(this));
        getCommand("report").setExecutor(new ReportCommand(this));
        getCommand("ss").setExecutor(new StaffSosCommand(this));
        getCommand("alts").setExecutor(new AltsCommand(this));
        getCommand("history").setExecutor(new HistoryCommand(this));
        getCommand("tempban").setExecutor(new TempBanCommand(this));
        getCommand("unban").setExecutor(new UnbanCommand(this));
        getCommand("clearchat").setExecutor(new ClearChatCommand(this));
        getCommand("note").setExecutor(new NoteCommand(this));
        getCommand("whois").setExecutor(new WhoisCommand(this));
    }

    private void registerListeners() {
        Bukkit.getPluginManager().registerEvents(new GeoIpLoginListener(this), this);
        Bukkit.getPluginManager().registerEvents(new AdvancedAntiCheatListener(this), this);
        Bukkit.getPluginManager().registerEvents(new ModerationListener(this), this);
        Bukkit.getPluginManager().registerEvents(new SocialSpyListener(this), this);
        Bukkit.getPluginManager().registerEvents(new StaffToolListener(this), this);
        Bukkit.getPluginManager().registerEvents(new OreAlertListener(this), this);
        Bukkit.getPluginManager().registerEvents(new StaffChatListener(this), this);
        Bukkit.getPluginManager().registerEvents(new VanishListener(this), this);
        Bukkit.getPluginManager().registerEvents(new ScaffoldTowerListener(this), this);
        Bukkit.getPluginManager().registerEvents(new FreezeGuiListener(this), this);
        Bukkit.getPluginManager().registerEvents(new AltsGuiListener(this), this);
        Bukkit.getPluginManager().registerEvents(new HistoryGuiListener(this), this);
    }

    public void reloadPluginConfiguration() {
        configManager.reloadAll();
        settings = ConfigSettings.from(getConfig());
        List<String> reloadWarnings = configValidator.validate(settings);
        configValidator.logWarnings(reloadWarnings);
        if (databaseManager != null) {
            databaseManager.close();
            databaseManager.init();
        }
        oreAlertManager.savePlacedBlocks();
        oreAlertManager.loadPlacedBlocks();
        if (warningManager != null) {
            warningManager.reloadCache();
        }
    }

    private void displayStartupMessage(List<String> warnings) {
        String p = "§5";
        String a = "§d";
        String g = "§8";
        String line = g + "✦------------------------------------------✦";
    
        getServer().getConsoleSender().sendMessage(line);
        getServer().getConsoleSender().sendMessage(p + " ✦ REVERS SECURITY " + g + "✦ " + a + "Plugin Habilitado");
        getServer().getConsoleSender().sendMessage(g + " ◆ Versión: " + "§7" + getPluginMeta().getVersion());
        getServer().getConsoleSender().sendMessage(g + " ◆ Autor: " + "§7Revers Studio");
        
        String dbType = getConfig().getString("database.type", "SQLITE").toUpperCase();
        getServer().getConsoleSender().sendMessage(g + " ◆ Base de Datos: " + a + dbType);
    
        if (warnings.isEmpty()) {
            getServer().getConsoleSender().sendMessage(g + " ✓ Validación: " + "§aSin errores.");
        } else {
            getServer().getConsoleSender().sendMessage(g + " ⚠ Validación: " + "§e" + warnings.size() + " aviso(s):");
            for (String warn : warnings) {
                getServer().getConsoleSender().sendMessage("  §e• " + warn);
            }
        }
    
        getServer().getConsoleSender().sendMessage(line);
    }
    
    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public ModerationManager getModerationManager() {
        return moderationManager;
    }

    public ConfigSettings getSettings() {
        return settings;
    }

    public StaffModeManager getStaffModeManager() {
        return staffModeManager;
    }

    public GeoIpManager getGeoIpManager() {
        return geoIpManager;
    }

    public WebhookManager getWebhookManager() {
        return webhookManager;
    }

    public OreAlertManager getOreAlertManager() {
        return oreAlertManager;
    }

    public WarningManager getWarningManager() {
        return warningManager;
    }

    public SoundManager getSoundManager() {
        return soundManager;
    }
}
