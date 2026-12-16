package com.haoict.tiab.events;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.haoict.tiab.config.Constants;
import com.haoict.tiab.config.TiabConfig;
import com.haoict.tiab.items.TimeInABottleItem;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Server-side tick handler replacing the per-item inventoryTick of later
 * Minecraft versions: Time In A Bottles passively accumulate time while they
 * sit in a player's inventory. Only bottles that hold the most stored time
 * keep accruing; a bottle that falls behind is reset (checked every 10
 * seconds), mirroring the original mod's behavior.
 */
public class TimeTickHandler {

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!(event.player instanceof EntityPlayerMP)) {
            return; // server side only
        }

        EntityPlayer player = event.player;
        World world = player.worldObj;
        if (world.isRemote || world.getTotalWorldTime() % Constants.TICKS_PER_SECOND != 0) {
            return;
        }

        for (ItemStack stack : player.inventory.mainInventory) {
            accumulateIfBottle(stack);
        }
        for (ItemStack stack : player.inventory.armorInventory) {
            accumulateIfBottle(stack);
        }

        if (world.getTotalWorldTime() % (Constants.TICKS_PER_SECOND * 10) == 0) {
            deduplicate(player);
        }
    }

    private static void accumulateIfBottle(ItemStack stack) {
        if (stack == null || !(stack.getItem() instanceof TimeInABottleItem)) {
            return;
        }
        TimeInABottleItem item = (TimeInABottleItem) stack.getItem();

        int storedTime = item.getStoredEnergy(stack);
        if (storedTime < TiabConfig.maxStoredTime) {
            item.setStoredEnergy(stack, storedTime + Constants.TICKS_PER_SECOND);
        }

        int totalAccumulatedTime = item.getTotalAccumulatedTime(stack);
        if (totalAccumulatedTime < TiabConfig.maxStoredTime) {
            item.setTotalAccumulatedTime(stack, totalAccumulatedTime + Constants.TICKS_PER_SECOND);
        }
    }

    private static void deduplicate(EntityPlayer player) {
        for (int i = 0; i < player.inventory.mainInventory.length; i++) {
            resetIfBehind(player, player.inventory.mainInventory, i);
        }
        for (int i = 0; i < player.inventory.armorInventory.length; i++) {
            resetIfBehind(player, player.inventory.armorInventory, i);
        }
    }

    private static void resetIfBehind(EntityPlayer player, ItemStack[] inventory, int index) {
        ItemStack stack = inventory[index];
        if (stack == null || !(stack.getItem() instanceof TimeInABottleItem)) {
            return;
        }
        TimeInABottleItem item = (TimeInABottleItem) stack.getItem();
        for (ItemStack other : player.inventory.mainInventory) {
            if (isRicherBottle(item, stack, other)) {
                item.setStoredEnergy(stack, 0);
                return;
            }
        }
        for (ItemStack other : player.inventory.armorInventory) {
            if (isRicherBottle(item, stack, other)) {
                item.setStoredEnergy(stack, 0);
                return;
            }
        }
    }

    private static boolean isRicherBottle(TimeInABottleItem item, ItemStack own, ItemStack other) {
        if (other == own || other == null || !(other.getItem() instanceof TimeInABottleItem)) {
            return false;
        }
        return item.getStoredEnergy(own) < item.getStoredEnergy(other);
    }
}
