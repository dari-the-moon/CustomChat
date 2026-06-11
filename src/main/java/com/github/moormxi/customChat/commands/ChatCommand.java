package com.github.moormxi.customChat.commands;

import com.github.moormxi.customChat.CustomChatPlugin;
import com.github.moormxi.customChat.models.ColorOption;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ChatCommand implements TabExecutor {

    private final CustomChatPlugin plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();

    public ChatCommand(CustomChatPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("chat.admin")) {
            sender.sendMessage(mm.deserialize(plugin.getConfigManager().getMessages().getString("messages.no-permission", "<red>Нет прав.")));
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "reload":
                plugin.getConfigManager().reloadConfigs();
                sender.sendMessage(mm.deserialize(plugin.getConfigManager().getMessages().getString("messages.reload", "<green>Конфигурация успешно перезагружена!")));
                break;

            case "color":
                handleColor(sender, args);
                break;

            case "info":
                handleInfo(sender, args);
                break;

            case "spy":
                handleSpy(sender, args);
                break;

            default:
                sendHelp(sender);
                break;
        }

        return true;
    }

    private void handleSpy(CommandSender sender, String[] args) {
        if (!(sender instanceof Player admin)) {
            sender.sendMessage("Эту подкоманду может выполнять только игрок.");
            return;
        }

        if (args.length < 2) {
            admin.sendMessage(mm.deserialize("<yellow>Использование: <gold>/chat spy <pm/local>"));
            return;
        }

        String spyType = args[1].toLowerCase();

        if (spyType.equals("pm")) {
            boolean state = plugin.getPrivateMessageManager().toggleSpy(admin.getUniqueId());
            if (state) {
                admin.sendMessage(mm.deserialize("<green>Слежка за ЛС <bold>ВКЛЮЧЕНА</bold>."));
            } else {
                admin.sendMessage(mm.deserialize("<red>Слежка за ЛС <bold>ВЫКЛЮЧЕНА</bold>."));
            }
        } else if (spyType.equals("local")) {
            boolean state = plugin.getChatManager().toggleLocalSpy(admin.getUniqueId());
            if (state) {
                admin.sendMessage(mm.deserialize("<green>Слежка за локальным чатом <bold>ВКЛЮЧЕНА</bold>."));
            } else {
                admin.sendMessage(mm.deserialize("<red>Слежка за локальным чатом <bold>ВЫКЛЮЧЕНА</bold>."));
            }
        } else {
            admin.sendMessage(mm.deserialize("<yellow>Использование: <gold>/chat spy <pm/local>"));
        }
    }

    private void handleColor(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(mm.deserialize("<yellow>Использование: <gold>/chat color <игрок> <цвет/reset>"));
            return;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(mm.deserialize("<red>Игрок не найден или оффлайн."));
            return;
        }

        String colorInput = args[2].toLowerCase();

        if (colorInput.equals("reset")) {
            plugin.getColorStorage().savePlayerColor(target.getUniqueId(), null);
            sender.sendMessage(mm.deserialize("<green>Цвет чата для игрока <gold>" + target.getName() + "</gold> сброшен."));
            return;
        }

        ColorOption option = plugin.getGuiManager().getOptionsById().get(colorInput);
        if (option != null) {
            plugin.getColorStorage().savePlayerColor(target.getUniqueId(), option.getTag());
            sender.sendMessage(mm.deserialize("<green>Игроку установлен цвет: " + option.getDisplayName()));
        } else {
            String customTag = args[2];
            plugin.getColorStorage().savePlayerColor(target.getUniqueId(), customTag);
            sender.sendMessage(mm.deserialize("<green>Игроку установлен кастомный тег: " + mm.escapeTags(customTag)));
        }
    }

    private void handleInfo(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(mm.deserialize("<yellow>Использование: <gold>/chat info <игрок>"));
            return;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(mm.deserialize("<red>Игрок не найден или оффлайн."));
            return;
        }

        UUID uuid = target.getUniqueId();
        String savedColor = plugin.getColorStorage().getPlayerColor(uuid);

        sender.sendMessage(mm.deserialize("<gray>--- [Информация о: <gold>" + target.getName() + "<gray>] ---"));
        sender.sendMessage(mm.deserialize("<gray>UUID: <white>" + uuid));
        sender.sendMessage(mm.deserialize("<gray>Выбранный цвет: " + (savedColor != null ? mm.escapeTags(savedColor) : "<red>Не выбран (работает цвет группы)")));
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(mm.deserialize("<dark_aqua>=== <bold>Админ-панель</bold> ==="));
        sender.sendMessage(mm.deserialize("<gold>/chat reload <gray>— Перезагрузить файлы конфигурации"));
        sender.sendMessage(mm.deserialize("<gold>/chat info <игрок> <gray>— Посмотреть статус и выбранный цвет игрока"));
        sender.sendMessage(mm.deserialize("<gold>/chat color <игрок> <цвет/reset> <gray>— Принудительно изменить цвет игроку"));
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("chat.admin")) return new ArrayList<>();

        if (args.length == 1) {
            return Arrays.asList("reload", "color", "info", "spy").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length == 2 && args[0].equals("spy")) {
            return Stream.of("pm", "local")
                    .filter(s -> s.startsWith(args[1].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length == 2 && (args[0].equals("color") || args[0].equals("info"))) {
            return Bukkit.getOnlinePlayers().stream().map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(args[1].toLowerCase())).collect(Collectors.toList());
        }

        if (args.length == 3 && args[0].equals("color")) {
            List<String> options = new ArrayList<>();
            options.add("reset");
            options.addAll(plugin.getGuiManager().getOptionsById().keySet());
            return options.stream().filter(color -> color.startsWith(args[2].toLowerCase())).collect(Collectors.toList());
        }

        return new ArrayList<>();
    }
}
