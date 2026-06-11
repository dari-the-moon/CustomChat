package com.github.moormxi.customChat.managers;

import com.github.moormxi.customChat.CustomChatPlugin;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

public class ConfigManager {

    private final CustomChatPlugin plugin;
    private File messagesFile;
    private FileConfiguration messagesConfig;

    public ConfigManager(CustomChatPlugin plugin) {
        this.plugin = plugin;
    }

    public void loadConfigs() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();

        messagesFile = new File(plugin.getDataFolder(), "messages.yml");
        if (!messagesFile.exists()) {
            plugin.saveResource("messages.yml", false);
        }
        messagesConfig = YamlConfiguration.loadConfiguration(messagesFile);
    }

    public FileConfiguration getMessages() {
        return messagesConfig;
    }

    public void reloadConfigs() {
        loadConfigs();
        plugin.getChatManager().loadChannels();
        plugin.getGuiManager().loadGuiOptions();
    }
}
