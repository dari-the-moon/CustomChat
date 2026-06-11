package com.github.moormxi.customChat.commands;

import com.github.moormxi.customChat.CustomChatPlugin;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class ReplyCommand implements CommandExecutor {

    private final CustomChatPlugin plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();

    public ReplyCommand(CustomChatPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Команда доступна только игрокам.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(mm.deserialize("<yellow>Использование: <gold>/r <сообщение>"));
            return true;
        }

        UUID targetUuid = plugin.getPrivateMessageManager().getReplyTarget(player.getUniqueId());
        if (targetUuid == null) {
            player.sendMessage(mm.deserialize("<red>Вам еще никто не писал личные сообщения с момента запуска сервера."));
            return true;
        }

        Player target = Bukkit.getPlayer(targetUuid);
        if (target == null || !target.isOnline()) {
            player.sendMessage(mm.deserialize("<red>Игрок, которому вы хотите ответить, покинул сервер."));
            return true;
        }

        String message = String.join(" ", args);
        plugin.getPrivateMessageManager().sendPrivateMessage(player, target, message);
        return true;
    }
}
