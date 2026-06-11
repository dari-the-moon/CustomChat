package com.github.moormxi.customChat.gui;

import com.github.moormxi.customChat.CustomChatPlugin;
import com.github.moormxi.customChat.models.ColorOption;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ColorGui {

    private final CustomChatPlugin plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();

    public ColorGui(CustomChatPlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        String title = plugin.getGuiManager().getTitle();
        int size = plugin.getGuiManager().getSize();
        Material fillerMat = plugin.getGuiManager().getFiller();

        ColorGuiHolder holder = new ColorGuiHolder();

        Inventory inv = Bukkit.createInventory(holder, size, mm.deserialize(title));
        holder.setInventory(inv);

        if (fillerMat != Material.AIR) {
            ItemStack filler = new ItemStack(fillerMat);
            ItemMeta fillerMeta = filler.getItemMeta();
            if (fillerMeta != null) {
                fillerMeta.displayName(mm.deserialize(" "));
                filler.setItemMeta(fillerMeta);
            }
            for (int i = 0; i < inv.getSize(); i++) {
                inv.setItem(i, filler);
            }
        }

        for (ColorOption option : plugin.getGuiManager().getOptionsBySlot().values()) {
            if (option.getSlot() >= 0 && option.getSlot() < size) {
                ItemStack item = new ItemStack(option.getMaterial());
                ItemMeta meta = item.getItemMeta();
                if (meta != null) {
                    meta.displayName(mm.deserialize(option.getDisplayName()));
                    item.setItemMeta(meta);
                }
                inv.setItem(option.getSlot(), item);
            }
        }

        player.openInventory(inv);
    }
}
