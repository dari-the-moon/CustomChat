package com.github.moormxi.customChat.managers;

import com.github.moormxi.customChat.CustomChatPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.luckperms.api.model.user.User;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;

public class PrivateMessageManager {

    private final CustomChatPlugin plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();
    private final Map<UUID, UUID> replyTargets = new HashMap<>();
    private final Set<UUID> socialSpyUsers = new HashSet<>();

    public PrivateMessageManager(CustomChatPlugin plugin) {
        this.plugin = plugin;
    }

    public void sendPrivateMessage(Player sender, Player target, String rawMessage) {
        String activeColorTag = plugin.getColorStorage().getPlayerColor(sender.getUniqueId());
        if (activeColorTag == null) {
            String primaryGroup = "default";
            if (plugin.getServer().getPluginManager().getPlugin("LuckPerms") != null) {
                User user = net.luckperms.api.LuckPermsProvider.get().getPlayerAdapter(Player.class).getUser(sender);
                primaryGroup = user.getPrimaryGroup();
            }
            activeColorTag = plugin.getConfig().getString("group-colors." + primaryGroup, "<white>");
        }

        Component parsedText = parsePlayerMessage(sender, rawMessage);
        Component finalMessageComponent = mm.deserialize(activeColorTag).append(parsedText);

        String sendFormat = plugin.getConfig().getString("private-messages.send", "[Вы -> <target>]: <text>");
        String receiveFormat = plugin.getConfig().getString("private-messages.receive", "[<sender> -> Вы]: <text>");

        Component sendComponent = mm.deserialize(sendFormat,
                Placeholder.component("target", Component.text(target.getName())),
                Placeholder.component("text", finalMessageComponent)
        );

        Component receiveComponent = mm.deserialize(receiveFormat,
                Placeholder.component("sender", Component.text(sender.getName())),
                Placeholder.component("text", finalMessageComponent)
        );

        sender.sendMessage(sendComponent);
        target.sendMessage(receiveComponent);

        replyTargets.put(target.getUniqueId(), sender.getUniqueId());

        String spyFormat = plugin.getConfig().getString("private-messages.spy", "[SPY] [<sender> -> <target>]: <text>");
        Component spyComponent = mm.deserialize(spyFormat,
                Placeholder.component("sender", Component.text(sender.getName())),
                Placeholder.component("target", Component.text(target.getName())),
                Placeholder.component("text", finalMessageComponent)
        );

        for (UUID adminUuid : socialSpyUsers) {
            Player admin = Bukkit.getPlayer(adminUuid);
            if (admin != null && admin.isOnline() && !adminUuid.equals(sender.getUniqueId()) && !adminUuid.equals(target.getUniqueId())) {
                admin.sendMessage(spyComponent);
            }
        }
    }

    public UUID getReplyTarget(UUID playerUuid) {
        return replyTargets.get(playerUuid);
    }

    public boolean toggleSpy(UUID adminUuid) {
        if (socialSpyUsers.contains(adminUuid)) {
            socialSpyUsers.remove(adminUuid);
            return false;
        } else {
            socialSpyUsers.add(adminUuid);
            return true;
        }
    }

    private Component parsePlayerMessage(Player player, String message) {
        boolean hasLegacy = player.hasPermission("chat.color.legacy");
        boolean hasHex = player.hasPermission("chat.color.hex");

        if (hasLegacy && hasHex) {
            String processed = message.replaceAll("(?<!&)#([A-Fa-f0-9]{6})", "&#$1");
            return LegacyComponentSerializer.builder().character('&').hexColors().build().deserialize(processed);
        } else if (hasLegacy) {
            return LegacyComponentSerializer.builder().character('&').build().deserialize(message);
        } else if (hasHex) {
            String escaped = mm.escapeTags(message);
            String processed = escaped.replaceAll("(?:&)?#([A-Fa-f0-9]{6})", "<color:#$1>");
            return mm.deserialize(processed);
        } else {
            return Component.text(message);
        }
    }
}
