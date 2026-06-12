package com.revers.security.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class FreezeGui {

    private static final int GUI_SIZE = 27;

    public static void open(Player player, String staff, String reason) {
        Inventory inv = Bukkit.createInventory(null, GUI_SIZE, "§c§l❄ CONGELADO");

        ItemStack pane = new ItemStack(Material.RED_STAINED_GLASS_PANE);
        ItemMeta paneMeta = pane.getItemMeta();
        if (paneMeta != null) {
            paneMeta.setDisplayName(" ");
            pane.setItemMeta(paneMeta);
        }
        for (int i = 0; i < GUI_SIZE; i++) {
            inv.setItem(i, pane);
        }

        ItemStack info = new ItemStack(Material.PACKED_ICE);
        ItemMeta infoMeta = info.getItemMeta();
        if (infoMeta != null) {
            infoMeta.setDisplayName("§c§l❄ ESTÁS CONGELADO");
            infoMeta.setLore(List.of(
                "§7",
                "§fRazón: §c" + reason,
                "§fStaff: §c" + staff,
                "§7",
                "§8§m✦-------------------✦",
                "§7",
                "§7No puedes moverte ni",
                "§7interactuar mientras",
                "§7estés congelado.",
                "§7",
                "§cEspera a que un staff",
                "§cte descongele."
            ));
            info.setItemMeta(infoMeta);
        }
        inv.setItem(13, info);

        player.openInventory(inv);
    }

    public static boolean isFreezeGui(Inventory inv) {
        return inv != null && inv.getSize() == GUI_SIZE &&
               inv.getHolder() == null &&
               inv.getLocation() == null;
    }
}
