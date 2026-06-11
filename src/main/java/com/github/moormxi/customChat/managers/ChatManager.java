package com.github.moormxi.customChat.managers;

import com.github.moormxi.customChat.CustomChatPlugin;
import com.github.moormxi.customChat.models.ChatChannel;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public class ChatManager {
    private final CustomChatPlugin plugin;
    private final List<ChatChannel> channels = new ArrayList<>();
    private final java.util.Set<java.util.UUID> localSpyUsers = new java.util.HashSet<>();
    private ChatChannel defaultChannel;

    public ChatManager(CustomChatPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean toggleLocalSpy(java.util.UUID uuid) {
        if (localSpyUsers.contains(uuid)) {
            localSpyUsers.remove(uuid);
            return false;
        } else {
            localSpyUsers.add(uuid);
            return true;
        }
    }

    public boolean isLocalSpy(java.util.UUID uuid) {
        return localSpyUsers.contains(uuid);
    }

    public void loadChannels() {
        channels.clear();
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("chats");
        if (section == null) return;

        String defaultId = plugin.getConfig().getString("default-chat", "");

        for (String key : section.getKeys(false)) {
            String prefix = section.getString(key + ".prefix", "");
            String permission = section.getString(key + ".permission", "");
            boolean local = section.getBoolean(key + ".local", false);
            double radius = section.getDouble(key + ".radius", 100.0);
            String format = section.getString(key + ".format", "<player>: <text>");

            ChatChannel channel = new ChatChannel(key, prefix, permission, local, radius, format);
            channels.add(channel);

            if (key.equalsIgnoreCase(defaultId)) {
                defaultChannel = channel;
            }
        }

        if (defaultChannel == null && !channels.isEmpty()) {
            defaultChannel = channels.stream()
                    .filter(c -> c.getPrefix().isEmpty())
                    .findFirst()
                    .orElse(channels.getFirst());
        }
    }

    public List<ChatChannel> getChannels() {
        return channels;
    }

    public ChatChannel getDefaultChannel() {
        return defaultChannel;
    }
}
