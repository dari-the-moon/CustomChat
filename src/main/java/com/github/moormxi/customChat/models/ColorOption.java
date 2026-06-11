package com.github.moormxi.customChat.models;

import org.bukkit.Material;

public class ColorOption {
    private final String id;
    private final int slot;
    private final Material material;
    private final String displayName;
    private final String tag;
    private final String permission;

    public ColorOption(String id, int slot, Material material, String displayName, String tag, String permission) {
        this.id = id;
        this.slot = slot;
        this.material = material;
        this.displayName = displayName;
        this.tag = tag;
        this.permission = permission;
    }

    public String getId() {
        return id;
    }

    public int getSlot() {
        return slot;
    }

    public Material getMaterial() {
        return material;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getTag() {
        return tag;
    }

    public String getPermission() {
        return permission;
    }
}
