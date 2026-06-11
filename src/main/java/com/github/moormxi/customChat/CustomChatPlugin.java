package com.github.moormxi.customChat;

import com.github.moormxi.customChat.commands.ChatCommand;
import com.github.moormxi.customChat.commands.ColorCommand;
import com.github.moormxi.customChat.commands.MessageCommand;
import com.github.moormxi.customChat.commands.ReplyCommand;
import com.github.moormxi.customChat.listeners.ChatListener;
import com.github.moormxi.customChat.listeners.GuiListener;
import com.github.moormxi.customChat.managers.*;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class CustomChatPlugin extends JavaPlugin {

    private ConfigManager configManager;
    private ChatManager chatManager;
    private ColorStorage colorStorage;
    private GuiManager guiManager;
    private PrivateMessageManager privateMessageManager;

    @Override
    public void onEnable() {
        configManager = new ConfigManager(this);
        configManager.loadConfigs();
        chatManager = new ChatManager(this);
        chatManager.loadChannels();
        guiManager = new GuiManager(this);
        guiManager.loadGuiOptions();
        colorStorage = new ColorStorage(this);
        colorStorage.load();
        privateMessageManager = new PrivateMessageManager(this);

        getServer().getPluginManager().registerEvents(new GuiListener(this), this);
        getServer().getPluginManager().registerEvents(new ChatListener(this), this);

        Objects.requireNonNull(getCommand("chat")).setExecutor(new ChatCommand(this));
        Objects.requireNonNull(getCommand("chatcolor")).setExecutor(new ColorCommand(this));
        Objects.requireNonNull(getCommand("message")).setExecutor(new MessageCommand(this));
        Objects.requireNonNull(getCommand("reply")).setExecutor(new ReplyCommand(this));
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    public PrivateMessageManager getPrivateMessageManager() {
        return privateMessageManager;
    }

    public GuiManager getGuiManager() {
        return guiManager;
    }

    public ColorStorage getColorStorage() {
        return colorStorage;
    }

    public ChatManager getChatManager() {
        return chatManager;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }
}
