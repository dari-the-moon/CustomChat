package com.github.moormxi.customChat.managers;

import com.github.moormxi.customChat.CustomChatPlugin;
import com.github.moormxi.customChat.models.ColorOption;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

import java.util.HashMap;
import java.util.Map;

public class GuiManager {

    private final CustomChatPlugin plugin;
    private final Map<Integer, ColorOption> optionsBySlot = new HashMap<>();
    private final Map<String, ColorOption> optionsById = new HashMap<>();

    private String title = "<dark_gray>Выбор цвета";
    private int size = 27;
    private Material filler = Material.GRAY_STAINED_GLASS_PANE;

    public GuiManager(CustomChatPlugin plugin) {
        this.plugin = plugin;
    }

    public void loadGuiOptions() {
        optionsBySlot.clear();
        optionsById.clear();

        ConfigurationSection section = plugin.getConfig().getConfigurationSection("gui");
        if (section == null) return;

        this.title = section.getString("title", "<dark_gray>Выбор цвета");
        this.size = section.getInt("size", 27);

        String fillerMatStr = section.getString("filler", "GRAY_STAINED_GLASS_PANE");
        try {
            this.filler = Material.valueOf(fillerMatStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            this.filler = Material.AIR;
        }

        ConfigurationSection colorsSection = section.getConfigurationSection("colors");
        if (colorsSection == null) return;

        for (String id : colorsSection.getKeys(false)) {
            int slot = colorsSection.getInt(id + ".slot");
            String matStr = colorsSection.getString(id + ".material", "PAPER");
            String name = colorsSection.getString(id + ".name", id);
            String tag = colorsSection.getString(id + ".tag", "<white>");
            String permission = colorsSection.getString(id + ".permission", "chat.gui.use");

            Material material;
            try {
                material = Material.valueOf(matStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                material = Material.PAPER;
            }

            ColorOption option = new ColorOption(id, slot, material, name, tag, permission);
            optionsBySlot.put(slot, option);
            optionsById.put(id.toLowerCase(), option);
        }
    }

    public Map<Integer, ColorOption> getOptionsBySlot() {
        return optionsBySlot;
    }

    public Map<String, ColorOption> getOptionsById() {
        return optionsById;
    }

    public String getTitle() {
        return title;
    }

    public int getSize() {
        return size;
    }

    public Material getFiller() {
        return filler;
    }
}
