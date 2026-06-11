package com.github.moormxi.customChat.commands;

import com.github.moormxi.customChat.CustomChatPlugin;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class MessageCommand implements TabExecutor {

    private final CustomChatPlugin plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();

    public MessageCommand(CustomChatPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Команда доступна только игрокам.");
            return true;
        }

        if (args.length < 2) {
            player.sendMessage(mm.deserialize("<yellow>Использование: <gold>/" + label + " <игрок> <сообщение>"));
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            player.sendMessage(mm.deserialize("<red>Игрок не найден или оффлайн."));
            return true;
        }

        if (target.equals(player)) {
            player.sendMessage(mm.deserialize("<red>Вы не можете писать личные сообщения самому себе."));
            return true;
        }

        String message = String.join(" ", Arrays.copyOfRange(args, 1, args.length));

        plugin.getPrivateMessageManager().sendPrivateMessage(player, target, message);
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return List.of();
    }
}
