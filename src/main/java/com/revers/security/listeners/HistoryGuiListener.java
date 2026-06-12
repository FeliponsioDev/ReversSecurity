package com.revers.security.listeners;

import com.revers.security.ReversSecurity;
import com.revers.security.gui.HistoryGui;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class HistoryGuiListener implements Listener {

    private final ReversSecurity plugin;

    public HistoryGuiListener(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().contains("§7T:")) {
            return;
        }

        event.setCancelled(true);

        if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta()) {
            return;
        }

        Player viewer = (Player) event.getView().getPlayer();
        String title = event.getView().getTitle();
        String targetName = extractTargetName(title);
        String activeTab = getActiveTab(title);
        int currentPage = extractPage(title);

        UUID targetUuid = null;
        for (var world : Bukkit.getWorlds()) {
            for (var player : world.getPlayers()) {
                if (player.getName().equals(targetName)) {
                    targetUuid = player.getUniqueId();
                    break;
                }
            }
            if (targetUuid != null) break;
        }
        if (targetUuid == null) {
            targetUuid = Bukkit.getOfflinePlayer(targetName).getUniqueId();
        }

        ItemStack clicked = event.getCurrentItem();
        String displayName = clicked.getItemMeta().getDisplayName();

        String[] tabs = {"Bans", "Mutes", "Kicks", "Warns", "Notas"};
        for (int i = 0; i < tabs.length; i++) {
            if (displayName.endsWith(tabs[i])) {
                HistoryGui.open(plugin, viewer, targetUuid, targetName, tabs[i], 0);
                return;
            }
        }

        if (displayName.contains("◀")) {
            HistoryGui.open(plugin, viewer, targetUuid, targetName, activeTab, currentPage - 1);
        } else if (displayName.contains("▶")) {
            HistoryGui.open(plugin, viewer, targetUuid, targetName, activeTab, currentPage + 1);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTitle().contains("§7T:")) {
            event.setCancelled(true);
        }
    }

    private String extractTargetName(String title) {
        int starIdx = title.indexOf("✦");
        if (starIdx == -1) {
            starIdx = title.indexOf(" ");
        }
        int tabStart = title.indexOf("§7T:");
        if (tabStart == -1) return "Desconocido";
        String middle = title.substring(starIdx + 2, tabStart).trim();
        if (middle.contains(" ")) {
            return middle.split(" ")[1];
        }
        return middle;
    }

    private int extractPage(String title) {
        int pageStart = title.lastIndexOf("P:");
        if (pageStart == -1) return 0;
        String pageStr = title.substring(pageStart + 2, title.lastIndexOf("/"));
        try {
            return Integer.parseInt(pageStr.trim()) - 1;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String getActiveTab(String title) {
        int tabStart = title.indexOf("T:");
        if (tabStart == -1) return "Bans";
        int tabEnd = title.indexOf(" ", tabStart);
        if (tabEnd == -1) tabEnd = title.length();
        return title.substring(tabStart + 2, tabEnd).trim();
    }
}