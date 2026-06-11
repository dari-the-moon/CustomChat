package com.github.moormxi.customChat.managers;

import com.github.moormxi.customChat.CustomChatPlugin;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class ColorStorage {
    private final CustomChatPlugin plugin;
    private File file;
    private FileConfiguration config;
    private final Map<UUID, String> playerColors = new HashMap<>();

    public ColorStorage(CustomChatPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        file = new File(plugin.getDataFolder(), "colors.yml");
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        config = YamlConfiguration.loadConfiguration(file);

        playerColors.clear();
        if (config.getConfigurationSection("colors") != null) {
            for (String key : Objects.requireNonNull(config.getConfigurationSection("colors")).getKeys(false)) {
                playerColors.put(UUID.fromString(key), config.getString("colors." + key));
            }
        }
    }

    public void savePlayerColor(UUID uuid, String miniMessageTag) {
        playerColors.put(uuid, miniMessageTag);
        config.set("colors." + uuid.toString(), miniMessageTag);
        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public String getPlayerColor(UUID uuid) {
        return playerColors.get(uuid);
    }
}
