package com.github.moormxi.customChat.listeners;

import com.github.moormxi.customChat.CustomChatPlugin;
import com.github.moormxi.customChat.models.ChatChannel;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.title.Title;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.cacheddata.CachedMetaData;
import net.luckperms.api.model.user.User;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ChatListener implements Listener {

    private final CustomChatPlugin plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();
    private LuckPerms luckPerms;
    private final ConcurrentHashMap<UUID, Long> cooldowns = new ConcurrentHashMap<>();

    public ChatListener(CustomChatPlugin plugin) {
        this.plugin = plugin;
        if (plugin.getServer().getPluginManager().getPlugin("LuckPerms") != null) {
            this.luckPerms = LuckPermsProvider.get();
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        String pluginPrefix = plugin.getConfig().getString("prefix", "");

//        if (plugin.getConfig().getBoolean("newbie-restriction.enabled", true)) {
//            String bypassNewbiePerm = plugin.getConfig().getString("newbie-restriction.bypass-permission", "onyxchat.bypass.newbie");
//
//            if (!player.hasPermission(bypassNewbiePerm)) {
//                int requiredMinutes = plugin.getConfig().getInt("newbie-restriction.required-time", 15);
//
//                // Получаем время в тиках (20 тиков = 1 секунда)
//                int ticksPlayed = player.getStatistic(Statistic.TOTAL_PLAY_TIME);
//                int minutesPlayed = ticksPlayed / (20 * 60);
//
//                if (minutesPlayed < requiredMinutes) {
//                    event.setCancelled(true); // Блокируем чат
//
//                    int minutesLeft = requiredMinutes - minutesPlayed;
//                    // Если осталось меньше 1 минуты, пишем "1 мин.", чтобы не пугать нулем
//                    if (minutesLeft <= 0) minutesLeft = 1;
//
//                    String newbieMsg = plugin.getConfig().getString("newbie-restriction.message", "<red>Нужно наиграть еще <time> мин.");
//                    // ИСПРАВЛЕНО: Добавлен плагин-префикс к сообщению новичков
//                    player.sendMessage(mm.deserialize(pluginPrefix + newbieMsg,
//                            Placeholder.component("time", Component.text(minutesLeft))
//                    ));
//                    return;
//                }
//            }
//        }

        if (plugin.getConfig().getBoolean("anti-spam.enabled", true)) {
            String bypassSpamPerm = plugin.getConfig().getString("anti-spam.bypass-permission", "chat.bypass.cooldown");

            if (!player.hasPermission(bypassSpamPerm)) {
                long currentTime = System.currentTimeMillis();
                long nextAllowedTime = cooldowns.getOrDefault(uuid, 0L);

                if (currentTime < nextAllowedTime) {
                    event.setCancelled(true);

                    double timeLeft = (nextAllowedTime - currentTime) / 1000.0;
                    String formattedTime = String.format("%.1f", timeLeft);

                    var timePlaceholder = Placeholder.component("time", Component.text(formattedTime));

                    String cooldownMsg = plugin.getConfig().getString("anti-spam.message", "<red>Подождите еще <time> сек.");
                    player.sendMessage(mm.deserialize(pluginPrefix + cooldownMsg, timePlaceholder));

                    String titleText = plugin.getConfig().getString("anti-spam.title", "");
                    String subtitleText = plugin.getConfig().getString("anti-spam.subtitle", "");

                    if (!titleText.isEmpty() || !subtitleText.isEmpty()) {
                        Component titleComponent = mm.deserialize(titleText, timePlaceholder);
                        Component subtitleComponent = mm.deserialize(subtitleText, timePlaceholder);

                        int fadeInTicks = plugin.getConfig().getInt("anti-spam.time-fade-in", 5);
                        int stayTicks = plugin.getConfig().getInt("anti-spam.time-stay", 40);
                        int fadeOutTicks = plugin.getConfig().getInt("anti-spam.time-fade-out", 5);

                        Title.Times times = Title.Times.times(
                                Duration.ofMillis(fadeInTicks * 50L),
                                Duration.ofMillis(stayTicks * 50L),
                                Duration.ofMillis(fadeOutTicks * 50L)
                        );

                        Title title = Title.title(titleComponent, subtitleComponent, times);
                        player.showTitle(title);
                    }
                    return;
                }

                double cooldownConfig = plugin.getConfig().getDouble("anti-spam.cooldown", 3.0);
                long cooldownMillis = (long) (cooldownConfig * 1000);
                cooldowns.put(uuid, currentTime + cooldownMillis);
            }
        }

        if (plugin.getConfig().getBoolean("profanity-filter.enabled", true)) {
            String bypassProfanityPerm = plugin.getConfig().getString("profanity-filter.bypass-permission", "chat.bypass.profanity");

            if (!player.hasPermission(bypassProfanityPerm)) {
                String plainMessage = PlainTextComponentSerializer.plainText().serialize(event.message());
                List<String> badWords = plugin.getConfig().getStringList("profanity-filter.bad-words");
                String action = plugin.getConfig().getString("profanity-filter.action", "CENSOR").toUpperCase();

                boolean containsBadWord = false;
                String lowerMessage = plainMessage.toLowerCase();

                for (String word : badWords) {
                    if (lowerMessage.contains(word.toLowerCase())) {
                        containsBadWord = true;
                        if (action.equals("CENSOR")) {
                            String censorChar = plugin.getConfig().getString("profanity-filter.censor-char", "*");
                            String replacement = censorChar.repeat(word.length());
                            plainMessage = plainMessage.replaceAll("(?i)" + Pattern.quote(word), replacement);
                        } else {
                            break;
                        }
                    }
                }

                if (containsBadWord) {
                    if (action.equals("BLOCK")) {
                        event.setCancelled(true);

                        String blockedMsg = plugin.getConfig().getString("profanity-filter.blocked-message", "<red>Ваше сообщение содержит запрещенные слова и было заблокировано!");
                        player.sendMessage(mm.deserialize(pluginPrefix + blockedMsg));

                        String titleText = plugin.getConfig().getString("profanity-filter.title", "");
                        String subtitleText = plugin.getConfig().getString("profanity-filter.subtitle", "");

                        if (!titleText.isEmpty() || !subtitleText.isEmpty()) {
                            Component titleComponent = mm.deserialize(titleText);
                            Component subtitleComponent = mm.deserialize(subtitleText);

                            int fadeInTicks = plugin.getConfig().getInt("profanity-filter.time-fade-in", 10);
                            int stayTicks = plugin.getConfig().getInt("profanity-filter.time-stay", 60);
                            int fadeOutTicks = plugin.getConfig().getInt("profanity-filter.time-fade-out", 10);

                            Title.Times times = Title.Times.times(
                                    Duration.ofMillis(fadeInTicks * 50L),
                                    Duration.ofMillis(stayTicks * 50L),
                                    Duration.ofMillis(fadeOutTicks * 50L)
                            );

                            Title title = Title.title(titleComponent, subtitleComponent, times);
                            player.showTitle(title);
                        }
                        return;
                    } else if (action.equals("CENSOR")) {
                        event.message(Component.text(plainMessage));
                    }
                }
            }
        }

        String rawMessage = PlainTextComponentSerializer.plainText().serialize(event.message());

        ChatChannel targetChannel = null;
        String cleanMessage = rawMessage;

        for (ChatChannel channel : plugin.getChatManager().getChannels()) {
            String prefix = channel.getPrefix();
            if (!prefix.isEmpty() && rawMessage.startsWith(prefix)) {
                targetChannel = channel;
                cleanMessage = rawMessage.substring(prefix.length()).trim();
                break;
            }
        }

        if (targetChannel == null) {
            targetChannel = plugin.getChatManager().getDefaultChannel();
        }

        if (targetChannel == null) return;

        if (!targetChannel.getPermission().isEmpty() && !player.hasPermission(targetChannel.getPermission())) {
            event.setCancelled(true);
            String noPermFormat = plugin.getConfigManager().getMessages().getString("messages.no-chat-permission", "<red>Нет прав.");
            player.sendMessage(mm.deserialize(pluginPrefix + noPermFormat.replace("%chat%", targetChannel.getId())));
            return;
        }

        event.viewers().clear();

        Component prefixComponent = Component.empty();
        Component suffixComponent = Component.empty();
        String primaryGroup = "default";

        if (luckPerms != null) {
            User user = luckPerms.getPlayerAdapter(Player.class).getUser(player);
            primaryGroup = user.getPrimaryGroup();

            CachedMetaData metaData = user.getCachedData().getMetaData();
            String prefixStr = metaData.getPrefix() != null ? metaData.getPrefix() : "";
            String suffixStr = metaData.getSuffix() != null ? metaData.getSuffix() : "";

            prefixComponent = mm.deserialize(prefixStr);
            suffixComponent = mm.deserialize(suffixStr);
        }

        String activeColorTag = plugin.getColorStorage().getPlayerColor(player.getUniqueId());

        if (activeColorTag != null) {
            activeColorTag = activeColorTag.trim(); // Отрезаем случайные пробелы
        }

        if (activeColorTag == null || activeColorTag.isEmpty() ||
                activeColorTag.equalsIgnoreCase("null") || activeColorTag.equalsIgnoreCase("reset") ||
                activeColorTag.equalsIgnoreCase("none") || activeColorTag.equalsIgnoreCase("default") ||
                activeColorTag.equals("&r") || activeColorTag.equals("§r") || activeColorTag.equalsIgnoreCase("<reset>")) {

            activeColorTag = plugin.getConfig().getString("group-colors." + primaryGroup.toLowerCase());

            if (activeColorTag == null) {
                activeColorTag = plugin.getConfig().getString("group-colors." + primaryGroup);
            }

            if (activeColorTag == null) {
                activeColorTag = plugin.getConfig().getString("group-colors.default", "<white>");
            }
        }

        String formattedColorTag = activeColorTag;
        if (!formattedColorTag.startsWith("<") && !formattedColorTag.endsWith(">")) {
            if (formattedColorTag.startsWith("#")) {
                formattedColorTag = "<color:" + formattedColorTag + ">";
            } else {
                formattedColorTag = "<" + formattedColorTag + ">";
            }
        }

        String playerStepMessage = parsePlayerMessageToMiniMessage(player, cleanMessage);

        Pattern mentionPattern = Pattern.compile("@(\\w{3,16})");
        Matcher matcher = mentionPattern.matcher(cleanMessage);
        Set<Player> mentionedPlayers = new HashSet<>();

        while (matcher.find()) {
            String targetName = matcher.group(1);
            Player target = plugin.getServer().getPlayerExact(targetName);
            if (target != null && target.isOnline()) {
                mentionedPlayers.add(target);
            }
        }

        for (Player target : mentionedPlayers) {
            String regex = "(?i)@" + target.getName();
            playerStepMessage = playerStepMessage.replaceAll(regex, "<gold><bold>@" + target.getName() + "</bold></gold>");

            if (!target.equals(player)) {
                target.playSound(target.getLocation(), org.bukkit.Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.3f);

                Component titleComponent = mm.deserialize("<yellow><bold>УПОМИНАНИЕ!</bold></yellow>");
                Component subtitleComponent = mm.deserialize("<gray>Игрок <white>" + player.getName() + "</white> тегнул вас в чате</gray>");

                Title.Times times = Title.Times.times(
                        Duration.ofMillis(250),
                        Duration.ofMillis(1500),
                        Duration.ofMillis(250)
                );

                Title title = Title.title(titleComponent, subtitleComponent, times);
                target.showTitle(title);
            }
        }

        Component finalMessageComponent = mm.deserialize(formattedColorTag + playerStepMessage);

        Component playerComponent = Component.text(player.getName())
                .clickEvent(ClickEvent.suggestCommand("/msg " + player.getName() + " "))
                .hoverEvent(HoverEvent.showText(
                        mm.deserialize("<gray>Нажмите, чтобы отправить личное сообщение <gold>" + player.getName() + "</gold></gray>")
                ));

        Component finalFormatted = mm.deserialize(targetChannel.getFormat(),
                Placeholder.component("prefix", prefixComponent),
                Placeholder.component("player", playerComponent),
                Placeholder.component("suffix", suffixComponent),
                Placeholder.component("text", finalMessageComponent)
        );

        final ChatChannel finalChannel = targetChannel;
        event.renderer((source, sourceDisplayName, msg, viewer) -> {
            if (finalChannel.isLocal()) {
                if (viewer instanceof Player viewerPlayer) {
                    if (plugin.getChatManager().isLocalSpy(viewerPlayer.getUniqueId())) {
                        return mm.deserialize("<dark_gray>[LOCAL-SPY] </dark_gray>").append(finalFormatted);
                    }
                }
            }
            return finalFormatted;
        });

        if (targetChannel.isLocal()) {
            double radiusSquared = targetChannel.getRadius() * targetChannel.getRadius();

            for (Player recipient : player.getWorld().getPlayers()) {
                if (recipient.getLocation().distanceSquared(player.getLocation()) <= radiusSquared) {
                    event.viewers().add(recipient);
                }
            }

            for (Player onlinePlayer : plugin.getServer().getOnlinePlayers()) {
                if (plugin.getChatManager().isLocalSpy(onlinePlayer.getUniqueId())) {
                    event.viewers().add(onlinePlayer);
                }
            }

            event.viewers().add(plugin.getServer().getConsoleSender());

        } else {
            event.viewers().addAll(plugin.getServer().getOnlinePlayers());
            event.viewers().add(plugin.getServer().getConsoleSender());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPrivateMessageSpy(PlayerCommandPreprocessEvent event) {
        String fullCommand = event.getMessage();
        String[] args = fullCommand.split(" ");

        if (args.length < 3) return;

        String cmd = args[0].toLowerCase();

        if (cmd.equals("/msg") || cmd.equals("/tell") || cmd.equals("/w") || cmd.equals("/m") || cmd.equals("/pm")) {
            Player sender = event.getPlayer();
            String targetName = args[1];

            StringBuilder msgBuilder = new StringBuilder();
            for (int i = 2; i < args.length; i++) {
                msgBuilder.append(args[i]).append(" ");
            }
            String privateMessage = msgBuilder.toString().trim();

            Component spyComponent = mm.deserialize("<dark_gray>[PM-SPY]</dark_gray> <gray>" + sender.getName() + " -> " + targetName + ": " + privateMessage);

            for (Player onlinePlayer : plugin.getServer().getOnlinePlayers()) {
                if (plugin.getChatManager().isLocalSpy(onlinePlayer.getUniqueId())) {
                    if (!onlinePlayer.getName().equalsIgnoreCase(targetName) && !onlinePlayer.equals(sender)) {
                        onlinePlayer.sendMessage(spyComponent);
                    }
                }
            }

            plugin.getServer().getConsoleSender().sendMessage(spyComponent);
        }
    }

    private String parsePlayerMessageToMiniMessage(Player player, String message) {
        boolean hasLegacy = player.hasPermission("chat.color.legacy");
        boolean hasHex = player.hasPermission("chat.color.hex");

        if (hasLegacy && hasHex) {
            String processed = message.replaceAll("(?!&)#([A-Fa-f0-9]{6})", "&#$1");
            Component component = LegacyComponentSerializer.builder().character('&').hexColors().build().deserialize(processed);
            return mm.serialize(component);
        } else if (hasLegacy) {
            Component component = LegacyComponentSerializer.builder().character('&').build().deserialize(message);
            return mm.serialize(component);
        } else if (hasHex) {
            String escaped = mm.escapeTags(message);
            return escaped.replaceAll("(?i)(?:&)?#([A-Fa-f0-9]{6})", "<color:#$1>");
        } else {
            return mm.escapeTags(message);
        }
    }
}