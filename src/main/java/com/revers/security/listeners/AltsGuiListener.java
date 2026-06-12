package com.revers.security.listeners;

import com.revers.security.ReversSecurity;
import com.revers.security.gui.AltsGui;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AltsGuiListener implements Listener {

    private final ReversSecurity plugin;

    public AltsGuiListener(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (event.getView().getTitle().startsWith("§8Alts: ")) {
            event.setCancelled(true);

            if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta()) {
                return;
            }

            String displayName = event.getCurrentItem().getItemMeta().getDisplayName();
            Player viewer = (Player) event.getView().getPlayer();
            String title = event.getView().getTitle();

            String targetName = title.substring("§8Alts: ".length(), title.indexOf(" §7("));
            int pageStart = title.lastIndexOf("(") + 1;
            int pageEnd = title.indexOf("/", pageStart);
            int currentPage = 0;
            try {
                currentPage = Integer.parseInt(title.substring(pageStart, pageEnd).trim()) - 1;
            } catch (NumberFormatException ignored) {}

            if (displayName.equals("§a← Anterior")) {
                if (currentPage > 0) {
                    List<String> altUuids = getAltUuids(targetName);
                    AltsGui.open(viewer, targetName, altUuids, currentPage - 1);
                }
            } else if (displayName.equals("§aSiguiente →")) {
                List<String> altUuids = getAltUuids(targetName);
                int totalPages = Math.max(1, (int) Math.ceil((double) altUuids.size() / 45));
                if (currentPage + 1 < totalPages) {
                    AltsGui.open(viewer, targetName, altUuids, currentPage + 1);
                }
            }
        }
    }

    private List<String> getAltUuids(String targetName) {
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
        return new ArrayList<>(plugin.getDatabaseManager().getAlts(targetUuid));
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTitle().startsWith("§8Alts: ")) {
            event.setCancelled(true);
        }
    }
}
