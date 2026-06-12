package com.revers.security.gui;

import com.revers.security.ReversSecurity;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class HistoryGui {

    private static final int GUI_SIZE = 27;
    private static final int CONTENT_START = 9;
    private static final int CONTENT_SIZE = 9;
    private static final int SLOT_PREV = 20;
    private static final int SLOT_INFO = 22;
    private static final int SLOT_NEXT = 24;
    private static final String[] TABS = {"Bans", "Mutes", "Kicks", "Warns", "Notas"};
    private static final Material[] TAB_MATERIALS = {
        Material.BARRIER, Material.NAME_TAG, Material.IRON_DOOR,
        Material.BOOK, Material.PAPER
    };

    public static void open(ReversSecurity plugin, Player viewer, UUID targetUuid, String targetName, String activeTab, int page) {
        List<Map<String, String>> entries = loadEntries(plugin, targetUuid, activeTab);
        int totalPages = Math.max(1, (int) Math.ceil((double) entries.size() / CONTENT_SIZE));
        page = Math.max(0, Math.min(page, totalPages - 1));

        String activeIcon = switch (activeTab) {
            case "Bans" -> "⚒";
            case "Mutes" -> "✖";
            case "Kicks" -> "◆";
            case "Warns" -> "⚠";
            case "Notas" -> "✎";
            default -> "◆";
        };
        String title = "§8✦ " + activeIcon + " " + targetName + " §7T:" + activeTab + " P:" + (page + 1) + "/" + totalPages;
        Inventory inv = Bukkit.createInventory(null, GUI_SIZE, title);

        for (int i = 0; i < TABS.length; i++) {
            boolean isActive = TABS[i].equals(activeTab);
            ItemStack tabItem = new ItemStack(isActive ? TAB_MATERIALS[i] : Material.GRAY_STAINED_GLASS_PANE);
            ItemMeta meta = tabItem.getItemMeta();
            if (meta != null) {
                String tabIcon = switch (TABS[i]) {
                    case "Bans" -> "⚒";
                    case "Mutes" -> "✖";
                    case "Kicks" -> "◆";
                    case "Warns" -> "⚠";
                    case "Notas" -> "✎";
                    default -> "◆";
                };
                meta.setDisplayName((isActive ? "§f" : "§7") + tabIcon + " " + TABS[i]);
                List<String> lore = new ArrayList<>();
                lore.add("§7" + countEntries(plugin, targetUuid, TABS[i]) + " registros");
                if (!isActive) {
                    lore.add("§eClick para ver");
                }
                meta.setLore(lore);
                tabItem.setItemMeta(meta);
            }
            inv.setItem(i, tabItem);
        }

        for (int i = 5; i < CONTENT_START; i++) {
            inv.setItem(i, createPane());
        }

        int startIdx = page * CONTENT_SIZE;
        int endIdx = Math.min(startIdx + CONTENT_SIZE, entries.size());
        int slot = CONTENT_START;

        for (int i = startIdx; i < endIdx; i++) {
            Map<String, String> entry = entries.get(i);
            inv.setItem(slot, createEntryItem(activeTab, entry));
            slot++;
        }

        for (int i = slot; i < 18; i++) {
            inv.setItem(i, createPane());
        }

        for (int i = 18; i < GUI_SIZE; i++) {
            inv.setItem(i, createPane());
        }

        ItemStack info = new ItemStack(Material.PAPER);
        ItemMeta infoMeta = info.getItemMeta();
        if (infoMeta != null) {
            infoMeta.setDisplayName("§e" + activeTab);
            List<String> lore = new ArrayList<>();
            lore.add("§7Jugador: §f" + targetName);
            lore.add("§7Registros: §f" + entries.size());
            lore.add("§7Página: §f" + (page + 1) + "/" + totalPages);
            infoMeta.setLore(lore);
            info.setItemMeta(infoMeta);
        }
        inv.setItem(SLOT_INFO, info);

        if (page > 0) {
            ItemStack prev = new ItemStack(Material.ARROW);
            ItemMeta prevMeta = prev.getItemMeta();
            if (prevMeta != null) {
                prevMeta.setDisplayName("§a◀ Anterior");
                prev.setItemMeta(prevMeta);
            }
            inv.setItem(SLOT_PREV, prev);
        }

        if (page < totalPages - 1) {
            ItemStack next = new ItemStack(Material.ARROW);
            ItemMeta nextMeta = next.getItemMeta();
            if (nextMeta != null) {
                nextMeta.setDisplayName("§aSiguiente ▶");
                next.setItemMeta(nextMeta);
            }
            inv.setItem(SLOT_NEXT, next);
        }

        viewer.openInventory(inv);
    }

    private static List<Map<String, String>> loadEntries(ReversSecurity plugin, UUID targetUuid, String tab) {
        return switch (tab) {
            case "Bans" -> plugin.getDatabaseManager().getPlayerSanctions(targetUuid, "BAN");
            case "Mutes" -> plugin.getDatabaseManager().getPlayerSanctions(targetUuid, "MUTE");
            case "Kicks" -> plugin.getDatabaseManager().getPlayerSanctions(targetUuid, "KICK");
            case "Warns" -> plugin.getDatabaseManager().getPlayerWarnings(targetUuid);
            case "Notas" -> plugin.getDatabaseManager().getPlayerNotes(targetUuid);
            default -> List.of();
        };
    }

    private static int countEntries(ReversSecurity plugin, UUID targetUuid, String tab) {
        return loadEntries(plugin, targetUuid, tab).size();
    }

    private static ItemStack createEntryItem(String tab, Map<String, String> entry) {
        Material material = switch (tab) {
            case "Bans" -> Material.BARRIER;
            case "Mutes" -> Material.NAME_TAG;
            case "Kicks" -> Material.IRON_DOOR;
            case "Warns" -> Material.BOOK;
            case "Notas" -> Material.PAPER;
            default -> Material.PAPER;
        };

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            String reason = entry.getOrDefault("reason", "Sin razón");
            String staff = entry.getOrDefault("staff", "Consola");
            long createdAt = Long.parseLong(entry.getOrDefault("created_at", "0"));
            String date = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date(createdAt));
            String status = "1".equals(entry.get("active")) ? "§a✓ Activo" : "§7✗ Inactivo";

            meta.setDisplayName("§e#" + entry.get("id") + " §7- " + reason);
            List<String> lore = new ArrayList<>();
            lore.add("§7Staff: §f" + staff);
            lore.add("§7Razón: §f" + reason);
            lore.add("§7Fecha: §f" + date);
            lore.add("§7Estado: " + status);
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    private static ItemStack createPane() {
        ItemStack pane = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = pane.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(" ");
            pane.setItemMeta(meta);
        }
        return pane;
    }
}