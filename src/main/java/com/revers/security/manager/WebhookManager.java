package com.revers.security.manager;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.revers.security.ReversSecurity;
import com.revers.security.manager.ConfigSettings.DiscordChannelSettings;
import org.bukkit.configuration.file.FileConfiguration;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;

public class WebhookManager {

    private final ReversSecurity plugin;
    private final HttpClient client;

    public WebhookManager(ReversSecurity plugin) {
        this.plugin = plugin;
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    public void sendConfiguredEmbed(String channelKey, Map<String, String> placeholders) {
        DiscordChannelSettings channel = plugin.getSettings().getDiscordChannel(channelKey);
        if (channel == null || !channel.enabled() || channel.webhookUrl().isBlank()) {
            return;
        }

        FileConfiguration messages = plugin.getConfigManager().getConfig("messages.yml");
        String templatePath = "discord.embeds." + channelKey;
        String titleTemplate = messages.getString(templatePath + ".title", channel.embedTitle());
        String descriptionTemplate = messages.getString(templatePath + ".description", "");
        String footerTemplate = messages.getString(templatePath + ".footer", "");

        String title = cleanDiscord(plugin.getConfigManager().applyPlaceholders(titleTemplate, placeholders));
        String description = cleanDiscord(plugin.getConfigManager().applyPlaceholders(descriptionTemplate, placeholders));
        String footer = cleanDiscord(plugin.getConfigManager().applyPlaceholders(footerTemplate, placeholders));

        JsonObject payload = new JsonObject();
        payload.addProperty("username", channel.username());
        if (!channel.avatarUrl().isBlank()) {
            payload.addProperty("avatar_url", channel.avatarUrl());
        }

        JsonObject embed = new JsonObject();
        embed.addProperty("title", title.isBlank() ? channel.embedTitle() : title);
        embed.addProperty("description", description);
        embed.addProperty("color", parseColor(channel.embedColor()));
        embed.addProperty("timestamp", Instant.now().toString());
        if (!footer.isBlank()) {
            JsonObject footerObj = new JsonObject();
            footerObj.addProperty("text", footer);
            embed.add("footer", footerObj);
        }

        JsonArray embeds = new JsonArray();
        embeds.add(embed);
        payload.add("embeds", embeds);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(channel.webhookUrl()))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(5))
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                .build();

        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                int code = response.statusCode();
                if (code < 200 || code >= 300) {
                    plugin.getLogger().warning("Discord webhook '" + channelKey + "' respondió " + code + ": " + response.body());
                }
            } catch (IOException | InterruptedException exception) {
                plugin.getLogger().warning("No se pudo enviar alerta a Discord: " + exception.getMessage());
                Thread.currentThread().interrupt();
            }
        });
    }

    private int parseColor(String value) {
        String normalized = value == null ? "" : value.trim();
        if (normalized.isBlank()) {
            return 9109759;
        }
        try {
            if (normalized.startsWith("#")) {
                return Integer.parseInt(normalized.substring(1), 16);
            }
            if (normalized.startsWith("0x") || normalized.startsWith("0X")) {
                return Integer.parseInt(normalized.substring(2), 16);
            }
            return Integer.parseInt(normalized);
        } catch (NumberFormatException exception) {
            return 9109759;
        }
    }

    private String cleanDiscord(String input) {
        return input.replaceAll("&[0-9a-fk-or]", "");
    }
}
