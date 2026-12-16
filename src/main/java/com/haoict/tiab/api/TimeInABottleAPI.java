package com.haoict.tiab.api;

import net.minecraft.item.Item;

import com.haoict.tiab.Tiab;
import com.haoict.tiab.config.Constants;

/**
 * Used to get the registered Time In A Bottle item without needing to look it
 * up by name. Intended for other mods that want a stable reference.
 */
public final class TimeInABottleAPI {

    public static Item getRegistryItem() {
        return Tiab.timeInABottle;
    }

    public static String getModID() {
        return Constants.MOD_ID;
    }

    private TimeInABottleAPI() {}
}
