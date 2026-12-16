package com.haoict.tiab.items;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import com.haoict.tiab.config.Constants;
import com.haoict.tiab.config.TiabConfig;
import com.haoict.tiab.entities.TimeAcceleratorEntity;
import com.haoict.tiab.utils.PlaySound;
import com.haoict.tiab.utils.RandomTickBlocks;

/**
 * Shared behavior of Time In A Bottle items: right-clicking a block spawns or
 * upgrades a {@link TimeAcceleratorEntity}, which fast-forwards that block's
 * tick logic while consuming stored time as fuel.
 */
public abstract class AbstractTiabItem extends Item {

    private static final String[] NOTES = { "C", "D", "E", "F", "G2", "A2", "B2", "C2", "D2", "E2", "F2" };

    protected AbstractTiabItem() {
        maxStackSize = 1;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return false;
        }

        Block targetBlock = world.getBlock(x, y, z);
        TileEntity targetTileEntity = world.getTileEntity(x, y, z);
        if (targetTileEntity == null && !RandomTickBlocks.canRandomTick(targetBlock)) {
            return false;
        }

        int nextRate = 1;
        int energyRequired = getEnergyCost(nextRate);
        boolean isCreativeMode = player.capabilities.isCreativeMode;

        TimeAcceleratorEntity accelerator = findAcceleratorAt(world, x, y, z);
        if (accelerator != null) {
            int currentRate = accelerator.getTimeRate();
            if (currentRate >= 1 << (TiabConfig.maxTimeRatePower - 1)) {
                return true;
            }

            nextRate = currentRate * 2;
            int usedUpTime = getEachUseDuration() - accelerator.getRemainingTime();
            int timeAdded = usedUpTime / 2;
            energyRequired = getEnergyCost(nextRate);

            if (!canUse(stack, isCreativeMode, energyRequired)) {
                return true;
            }

            accelerator.setTimeRate(nextRate);
            accelerator.setRemainingTime(accelerator.getRemainingTime() + timeAdded);
        } else {
            if (!canUse(stack, isCreativeMode, energyRequired)) {
                return true;
            }

            TimeAcceleratorEntity entity = new TimeAcceleratorEntity(world, x, y, z);
            entity.setRemainingTime(getEachUseDuration());
            world.spawnEntityInWorld(entity);
        }

        if (!isCreativeMode) {
            applyDamage(stack, energyRequired);
        }
        playSound(world, x, y, z, nextRate);

        return true;
    }

    private static TimeAcceleratorEntity findAcceleratorAt(World world, int x, int y, int z) {
        List<?> entities = world.getEntitiesWithinAABB(
            TimeAcceleratorEntity.class,
            AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1));
        return entities.isEmpty() ? null : (TimeAcceleratorEntity) entities.get(0);
    }

    protected int getEachUseDuration() {
        return Constants.TICKS_PER_SECOND * TiabConfig.eachUseDuration;
    }

    public int getEnergyCost(int timeRate) {
        if (timeRate <= 1) {
            return getEachUseDuration();
        }
        return timeRate / 2 * getEachUseDuration();
    }

    public boolean canUse(ItemStack stack, boolean isCreativeMode, int energyRequired) {
        return getStoredEnergy(stack) >= energyRequired || isCreativeMode;
    }

    protected abstract int getStoredEnergy(ItemStack stack);

    protected abstract void setStoredEnergy(ItemStack stack, int energy);

    protected abstract void applyDamage(ItemStack stack, int damage);

    public void playSound(World world, int x, int y, int z, int nextRate) {
        String note;
        switch (nextRate) {
            case 1:
                note = NOTES[0];
                break;
            case 2:
                note = NOTES[1];
                break;
            case 4:
                note = NOTES[2];
                break;
            case 8:
                note = NOTES[3];
                break;
            case 16:
                note = NOTES[4];
                break;
            case 32:
                note = NOTES[5];
                break;
            case 64:
                note = NOTES[6];
                break;
            case 128:
                note = NOTES[7];
                break;
            case 256:
                note = NOTES[8];
                break;
            case 512:
                note = NOTES[9];
                break;
            default:
                note = NOTES[10];
                break;
        }
        PlaySound.playNoteBlockHarpSound(world, x + 0.5D, y + 0.5D, z + 0.5D, note);
    }
}
