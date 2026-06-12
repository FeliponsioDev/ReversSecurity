package com.revers.security.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AltsGui {

    private static final int GUI_SIZE = 54;
    private static final int ITEMS_PER_PAGE = 45;

    public static void open(Player viewer, String targetName, List<String> altUuids, int page) {
        int totalPages = Math.max(1, (int) Math.ceil((double) altUuids.size() / ITEMS_PER_PAGE));
        page = Math.max(0, Math.min(page, totalPages - 1));

        Inventory inv = Bukkit.createInventory(null, GUI_SIZE, "§8✦ Alts: " + targetName + " §7(" + (page + 1) + "/" + totalPages + ")");

        int startIdx = page * ITEMS_PER_PAGE;
        int endIdx = Math.min(startIdx + ITEMS_PER_PAGE, altUuids.size());

        for (int i = startIdx; i < endIdx; i++) {
            int slot = i - startIdx;
            String uuidStr = altUuids.get(i);
            UUID uuid = UUID.fromString(uuidStr);
            String playerName = getPlayerName(uuid);
            inv.setItem(slot, createHead(uuid, playerName));
        }

        ItemStack pane = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta paneMeta = pane.getItemMeta();
        if (paneMeta != null) {
            paneMeta.setDisplayName(" ");
            pane.setItemMeta(paneMeta);
        }
        for (int i = ITEMS_PER_PAGE; i < GUI_SIZE; i++) {
            inv.setItem(i, pane);
        }

        if (page > 0) {
            int prevPage = page - 1;
            ItemStack prev = new ItemStack(Material.ARROW);
            ItemMeta prevMeta = prev.getItemMeta();
            if (prevMeta != null) {
                prevMeta.setDisplayName("§a◀ Anterior");
                List<String> lore = new ArrayList<>();
                lore.add("§7Página " + (prevPage + 1));
                prevMeta.setLore(lore);
                prev.setItemMeta(prevMeta);
            }
            inv.setItem(48, prev);
        }

        ItemStack info = new ItemStack(Material.PAPER);
        ItemMeta infoMeta = info.getItemMeta();
        if (infoMeta != null) {
            infoMeta.setDisplayName("§eInformación");
            List<String> lore = new ArrayList<>();
            lore.add("§7Jugador: §f" + targetName);
            lore.add("§7Cuentas: §f" + altUuids.size());
            lore.add("§7Página: §f" + (page + 1) + "/" + totalPages);
            infoMeta.setLore(lore);
            info.setItemMeta(infoMeta);
        }
        inv.setItem(49, info);

        if (page < totalPages - 1) {
            int nextPage = page + 1;
            ItemStack next = new ItemStack(Material.ARROW);
            ItemMeta nextMeta = next.getItemMeta();
            if (nextMeta != null) {
                nextMeta.setDisplayName("§aSiguiente ▶");
                List<String> lore = new ArrayList<>();
                lore.add("§7Página " + (nextPage + 1));
                nextMeta.setLore(lore);
                next.setItemMeta(nextMeta);
            }
            inv.setItem(50, next);
        }

        viewer.openInventory(inv);
    }

    private static ItemStack createHead(UUID uuid, String playerName) {
        ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) skull.getItemMeta();
        if (meta != null) {
            meta.setOwningPlayer(Bukkit.getOfflinePlayer(uuid));
            meta.setDisplayName("§e" + (playerName != null ? playerName : uuid.toString().substring(0, 8)));
            List<String> lore = new ArrayList<>();
            lore.add("§7UUID: §f" + uuid);
            lore.add("§7");
            lore.add("§eClick para más información");
            meta.setLore(lore);
            skull.setItemMeta(meta);
        }
        return skull;
    }

    private static String getPlayerName(UUID uuid) {
        Player player = Bukkit.getPlayer(uuid);
        if (player != null) {
            return player.getName();
        }
        String name = Bukkit.getOfflinePlayer(uuid).getName();
        return name != null ? name : uuid.toString().substring(0, 8);
    }
}
