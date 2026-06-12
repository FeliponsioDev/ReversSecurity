package com.revers.security.manager;

import com.revers.security.ReversSecurity;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ConfigValidator {

    private final ReversSecurity plugin;

    public ConfigValidator(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    public List<String> validate(ConfigSettings settings) {
        List<String> warnings = new ArrayList<>();

        if (!"sqlite".equalsIgnoreCase(settings.getDatabaseType()) && !settings.isMysql()) {
            warnings.add("database.type inválido. Valores permitidos: sqlite o mysql.");
        }

        if (settings.isMysql()) {
            if (settings.getMysqlHost().isBlank()) {
                warnings.add("database.mysql.host está vacío.");
            }
            if (settings.getMysqlPort() <= 0 || settings.getMysqlPort() > 65535) {
                warnings.add("database.mysql.port fuera de rango (1-65535).");
            }
            if (settings.getMysqlDatabase().isBlank()) {
                warnings.add("database.mysql.database está vacío.");
            }
            if (settings.getMysqlUsername().isBlank()) {
                warnings.add("database.mysql.username está vacío.");
            }
        }

        if (settings.getOreWindowMinutes() <= 0) {
            warnings.add("modules.ore-alert.window-minutes debe ser mayor que 0.");
        }

        if (settings.getOreThresholds().isEmpty()) {
            warnings.add("modules.ore-alert.tracked-ores está vacío.");
        } else {
            for (Map.Entry<Material, Integer> entry : settings.getOreThresholds().entrySet()) {
                if (entry.getValue() <= 0) {
                    warnings.add("El umbral de " + entry.getKey().name() + " debe ser mayor a 0.");
                }
            }
        }

        validateDiscordChannelColor("anticheat", warnings);
        validateDiscordChannelColor("ore-alerts", warnings);
        validateDiscordChannelColor("staff-actions", warnings);

        return warnings;
    }

    public void logWarnings(List<String> warnings) {
        if (warnings.isEmpty()) {
            plugin.getLogger().info("Validación de configuración completada sin advertencias.");
            return;
        }
        plugin.getLogger().warning("Se detectaron " + warnings.size() + " advertencias en config.yml:");
        for (String warning : warnings) {
            plugin.getLogger().warning("- " + warning);
        }
    }

    private void validateDiscordChannelColor(String channelName, List<String> warnings) {
        ConfigSettings.DiscordChannelSettings channel = plugin.getSettings().getDiscordChannel(channelName);
        if (channel == null || !channel.enabled()) {
            return;
        }
        if (!isValidColor(channel.embedColor())) {
            warnings.add("discord." + channelName + ".embed-color inválido: " + channel.embedColor());
        }
        if (channel.webhookUrl().isBlank()) {
            warnings.add("discord." + channelName + ".webhook-url está vacío y el canal está habilitado.");
        }
    }

    private boolean isValidColor(String value) {
        String normalized = value == null ? "" : value.trim();
        if (normalized.isBlank()) {
            return false;
        }
        try {
            if (normalized.startsWith("#")) {
                Integer.parseInt(normalized.substring(1), 16);
                return true;
            }
            if (normalized.startsWith("0x") || normalized.startsWith("0X")) {
                Integer.parseInt(normalized.substring(2), 16);
                return true;
            }
            Integer.parseInt(normalized);
            return true;
        } catch (NumberFormatException exception) {
            return false;
        }
    }
}
