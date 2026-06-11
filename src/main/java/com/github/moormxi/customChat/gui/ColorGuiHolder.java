package com.github.moormxi.customChat.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jspecify.annotations.NonNull;

public class ColorGuiHolder implements InventoryHolder {
    private Inventory inventory;

    @Override
    public @NonNull Inventory getInventory() {
        return inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }
}
