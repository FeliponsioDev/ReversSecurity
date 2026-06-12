package com.revers.security.manager;

import com.revers.security.ReversSecurity;
import com.revers.security.utils.ColorUtil;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ConfigManager {

    private final ReversSecurity plugin;
    private final Map<String, FileConfiguration> configs = new HashMap<>();
    private final Map<String, File> files = new HashMap<>();

    public ConfigManager(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    public void load() {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }
        plugin.saveDefaultConfig();
        loadFile("messages.yml");
        loadFile("countries.yml");
        loadFile("usernames.yml");
        loadFile("oredata.yml");
    }

    public void reloadAll() {
        plugin.reloadConfig();
        load();
    }

    public void loadFile(String fileName) {
        File file = new File(plugin.getDataFolder(), fileName);
        if (!file.exists()) {
            plugin.saveResource(fileName, false);
        }
        FileConfiguration configuration = YamlConfiguration.loadConfiguration(file);
        configs.put(fileName, configuration);
        files.put(fileName, file);
    }

    public FileConfiguration getConfig(String fileName) {
        return configs.get(fileName);
    }

    public String message(String key) {
        return message(key, Collections.emptyMap());
    }

    public String message(String key, Map<String, String> placeholders) {
        FileConfiguration messages = getConfig("messages.yml");
        String prefix = plugin.getSettings() != null ? plugin.getSettings().getPrefix() : "&8[&5Revers&dSecurity&8] ";
        String value = messages.getString(key, "{prefix}&dMensaje no configurado: &f" + key);
        return ColorUtil.colorize(applyPlaceholders(value, placeholders, prefix));
    }

    public String applyPlaceholders(String template, Map<String, String> placeholders) {
        String prefix = plugin.getSettings() != null ? plugin.getSettings().getPrefix() : "&8[&5Revers&dSecurity&8] ";
        return applyPlaceholders(template, placeholders, prefix);
    }

    private String applyPlaceholders(String template, Map<String, String> placeholders, String prefix) {
        String formatted = template.replace("{prefix}", prefix);
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            formatted = formatted.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        return formatted;
    }

    public void save(String fileName) {
        File file = files.get(fileName);
        FileConfiguration configuration = configs.get(fileName);
        if (file == null || configuration == null) {
            return;
        }
        try {
            configuration.save(file);
        } catch (IOException exception) {
            plugin.getLogger().warning("No se pudo guardar " + fileName + ": " + exception.getMessage());
        }
    }

    public void saveUsername(UUID uuid, String username) {
        FileConfiguration usernames = getConfig("usernames.yml");
        usernames.set("users." + uuid, username);
        save("usernames.yml");
    }
}
