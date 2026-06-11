package com.github.moormxi.customChat.commands;

import com.github.moormxi.customChat.CustomChatPlugin;
import com.github.moormxi.customChat.gui.ColorGui;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class ColorCommand implements CommandExecutor {
    private final CustomChatPlugin plugin;

    public ColorCommand(CustomChatPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Только для игроков!");
            return true;
        }

        new ColorGui(plugin).open(player);
        return true;
    }
}
