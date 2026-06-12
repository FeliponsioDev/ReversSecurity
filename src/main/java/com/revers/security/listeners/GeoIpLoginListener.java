package com.revers.security.listeners;

import com.revers.security.ReversSecurity;
import com.revers.security.manager.GeoIpManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

public class GeoIpLoginListener implements Listener {

    private final ReversSecurity plugin;

    public GeoIpLoginListener(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onAsyncPreLogin(AsyncPlayerPreLoginEvent event) {
        if (!plugin.getSettings().isSecurityModuleEnabled() || !plugin.getSettings().isGeoIpEnabled()) {
            return;
        }
        String ip = event.getAddress().getHostAddress();
        GeoIpManager.GeoIpResult result = plugin.getGeoIpManager().lookup(ip);

        if (!result.success()) {
            if (plugin.getSettings().isGeoIpBlockOnFailure()) {
                event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, plugin.getConfigManager().message("security.geoip-unavailable"));
            }
            return;
        }

        if (!plugin.getGeoIpManager().isCountryAllowed(result.countryCode())) {
            event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, plugin.getConfigManager().message("security.country-blocked"));
            return;
        }

        if (result.vpnOrProxy() && plugin.getSettings().isGeoIpBlockVpn()) {
            event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, plugin.getConfigManager().message("security.vpn-blocked"));
        }
    }
}
