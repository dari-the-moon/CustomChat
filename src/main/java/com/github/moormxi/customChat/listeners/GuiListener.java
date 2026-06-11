package com.github.moormxi.customChat.listeners;

import com.github.moormxi.customChat.CustomChatPlugin;
import com.github.moormxi.customChat.gui.ColorGui;
import com.github.moormxi.customChat.gui.ColorGuiHolder;
import com.github.moormxi.customChat.models.ColorOption;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public class GuiListener implements Listener {

    private final CustomChatPlugin plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();

    public GuiListener(CustomChatPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getInventory().getHolder() instanceof ColorGuiHolder) {
            event.setCancelled(true);

            if (!(event.getWhoClicked() instanceof Player player)) return;

            int slot = event.getRawSlot();

            if (slot < 0 || slot >= event.getInventory().getSize()) {
                return;
            }

            ColorOption option = plugin.getGuiManager().getOptionsBySlot().get(slot);
            if (option == null) return;

            if (!player.hasPermission(option.getPermission())) {
                player.sendMessage(mm.deserialize(plugin.getConfigManager().getMessages().getString("messages.color-no-perm", "<red>Нет прав.")));
                player.closeInventory();
                return;
            }

            if (option.getTag().equalsIgnoreCase("reset")) {
                plugin.getColorStorage().savePlayerColor(player.getUniqueId(), null);
            } else {
                plugin.getColorStorage().savePlayerColor(player.getUniqueId(), option.getTag());
            }

            player.sendMessage(mm.deserialize(plugin.getConfigManager().getMessages().getString("messages.color-changed", "<green>Цвет изменен.")));
            player.closeInventory();
        }
    }
}
