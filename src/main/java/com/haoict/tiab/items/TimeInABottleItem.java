package com.haoict.tiab.items;

import java.util.List;
import java.util.Locale;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import com.haoict.tiab.config.Constants;
import com.haoict.tiab.config.NBTKeys;
import com.haoict.tiab.config.TiabConfig;

/**
 * The Time In A Bottle item. It passively accumulates time while it sits in
 * the player's inventory (see {@code TimeTickHandler}) and stores the
 * collected time in its NBT tag.
 */
public class TimeInABottleItem extends AbstractTiabItem {

    public TimeInABottleItem() {
        setUnlocalizedName("time_in_a_bottle");
        setTextureName(Constants.MOD_ID + ":time_in_a_bottle");
        setCreativeTab(CreativeTabs.tabTools);
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean flag) {
        int storedSeconds = getStoredEnergy(stack) / Constants.TICKS_PER_SECOND;
        int totalAccumulatedSeconds = getTotalAccumulatedTime(stack) / Constants.TICKS_PER_SECOND;

        tooltip.add(EnumChatFormatting.GREEN + formatTime("tiabf.tooltip.stored_time", storedSeconds));
        tooltip
            .add(EnumChatFormatting.GRAY + formatTime("tiabf.tooltip.total_accumulated_time", totalAccumulatedSeconds));
    }

    private static String formatTime(String translationKey, int totalSeconds) {
        String hours = String.format(Locale.ROOT, "%02d", totalSeconds / 3600);
        String minutes = String.format(Locale.ROOT, "%02d", totalSeconds % 3600 / 60);
        String seconds = String.format(Locale.ROOT, "%02d", totalSeconds % 60);
        return StatCollector.translateToLocalFormatted(translationKey, hours, minutes, seconds);
    }

    @Override
    public int getStoredEnergy(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        return tag == null ? 0 : tag.getInteger(NBTKeys.STORED_TIME);
    }

    @Override
    public void setStoredEnergy(ItemStack stack, int energy) {
        int newStoredTime = Math.min(energy, TiabConfig.maxStoredTime);
        getOrCreateTag(stack).setInteger(NBTKeys.STORED_TIME, newStoredTime);
    }

    public int getTotalAccumulatedTime(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        return tag == null ? 0 : tag.getInteger(NBTKeys.TOTAL_ACCUMULATED_TIME);
    }

    public void setTotalAccumulatedTime(ItemStack stack, int value) {
        int newValue = Math.min(value, TiabConfig.maxStoredTime);
        getOrCreateTag(stack).setInteger(NBTKeys.TOTAL_ACCUMULATED_TIME, newValue);
    }

    @Override
    public void applyDamage(ItemStack stack, int damage) {
        setStoredEnergy(stack, getStoredEnergy(stack) - damage);
    }

    private static NBTTagCompound getOrCreateTag(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        return tag;
    }
}
