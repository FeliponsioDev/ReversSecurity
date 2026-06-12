package com.revers.security.manager;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.revers.security.ReversSecurity;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GeoIpManager {

    private final ReversSecurity plugin;
    private final HttpClient client;

    public GeoIpManager(ReversSecurity plugin) {
        this.plugin = plugin;
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    public GeoIpResult lookup(String ip) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://ip-api.com/json/" + ip + "?fields=status,message,countryCode,proxy,hosting"))
                    .timeout(Duration.ofSeconds(6))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
            String status = json.get("status").getAsString();
            if (!"success".equalsIgnoreCase(status)) {
                return GeoIpResult.failed("API no disponible");
            }

            String countryCode = json.has("countryCode") ? json.get("countryCode").getAsString() : "UNKNOWN";
            boolean proxy = json.has("proxy") && json.get("proxy").getAsBoolean();
            boolean hosting = json.has("hosting") && json.get("hosting").getAsBoolean();
            return GeoIpResult.success(countryCode, proxy || hosting);
        } catch (IOException | InterruptedException exception) {
            plugin.getLogger().warning("Error consultando Geo-IP: " + exception.getMessage());
            return GeoIpResult.failed("Error de conexión Geo-IP");
        }
    }

    public boolean isCountryAllowed(String countryCode) {
        List<String> whitelist = plugin.getConfigManager().getConfig("countries.yml").getStringList("whitelist");
        List<String> blacklist = plugin.getConfigManager().getConfig("countries.yml").getStringList("blacklist");
        boolean whitelistEnabled = plugin.getConfigManager().getConfig("countries.yml").getBoolean("use-whitelist", false);

        Set<String> normalizedWhitelist = normalize(whitelist);
        Set<String> normalizedBlacklist = normalize(blacklist);
        String normalizedCountry = countryCode.toUpperCase();

        if (whitelistEnabled) {
            return normalizedWhitelist.contains(normalizedCountry);
        }
        return !normalizedBlacklist.contains(normalizedCountry);
    }

    private Set<String> normalize(List<String> countries) {
        Set<String> result = new HashSet<>();
        for (String country : countries) {
            result.add(country.toUpperCase());
        }
        return result;
    }

    public record GeoIpResult(boolean success, String countryCode, boolean vpnOrProxy, String reason) {

        public static GeoIpResult success(String countryCode, boolean vpnOrProxy) {
            return new GeoIpResult(true, countryCode, vpnOrProxy, "");
        }

        public static GeoIpResult failed(String reason) {
            return new GeoIpResult(false, "UNKNOWN", false, reason);
        }
    }
}
