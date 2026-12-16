package com.haoict.tiab.entities;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.haoict.tiab.Tiab;
import com.haoict.tiab.config.NBTKeys;
import com.haoict.tiab.config.TiabConfig;
import com.haoict.tiab.utils.RandomTickBlocks;

/**
 * Invisible helper entity anchored to a block. While it lives it fast-forwards
 * the attached block's logic: tile entity ticking or random ticking growth.
 * The effective speed multiplier ({@code timeRate}) is synced to clients for
 * display purposes only.
 */
public class TimeAcceleratorEntity extends Entity {

    /** DataWatcher id carrying the time rate to clients (used by the renderer). */
    private static final int WATCHER_TIME_RATE = 16;

    private int timeRate = 1;
    private int remainingTime;
    private int blockX;
    private int blockY;
    private int blockZ;

    public TimeAcceleratorEntity(World world) {
        super(world);
        this.noClip = true;
        this.ignoreFrustumCheck = true;
        this.isImmuneToFire = true;
    }

    public TimeAcceleratorEntity(World world, int blockX, int blockY, int blockZ) {
        this(world);
        this.blockX = blockX;
        this.blockY = blockY;
        this.blockZ = blockZ;
        this.setPosition(blockX + 0.5D, blockY + 0.5D, blockZ + 0.5D);
    }

    @Override
    protected void entityInit() {
        this.getDataWatcher()
            .addObject(WATCHER_TIME_RATE, Integer.valueOf(1));
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        if (worldObj.isRemote) {
            return;
        }

        for (int i = 0; i < this.timeRate; i++) {
            Block targetBlock = worldObj.getBlock(blockX, blockY, blockZ);
            TileEntity targetTileEntity = worldObj.getTileEntity(blockX, blockY, blockZ);

            if (targetTileEntity != null && !targetTileEntity.isInvalid() && targetTileEntity.hasWorldObj()) {
                // Tile entity: furnace, brewing stand, ...
                try {
                    targetTileEntity.updateEntity();
                } catch (Exception exception) {
                    Tiab.LOG.warn(
                        "Time accelerator target at (" + blockX
                            + ", "
                            + blockY
                            + ", "
                            + blockZ
                            + ") threw while ticking; stopping acceleration",
                        exception);
                    this.setDead();
                    return;
                }
            } else if (RandomTickBlocks.canRandomTick(targetBlock)) {
                // Randomly ticking block: sugar cane, wheat, saplings, ...
                if (worldObj.rand.nextInt(TiabConfig.averageUpdateRandomTick) == 0) {
                    RandomTickBlocks.randomTick(worldObj, targetBlock, blockX, blockY, blockZ);
                }
            } else {
                // The block is gone or no longer acceleratable
                this.setDead();
                return;
            }
        }

        this.remainingTime -= 1;
        if (this.remainingTime <= 0) {
            this.setDead();
        }
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound nbt) {
        nbt.setInteger(NBTKeys.ENTITY_TIME_RATE, this.timeRate);
        nbt.setInteger(NBTKeys.ENTITY_REMAINING_TIME, this.remainingTime);
        nbt.setInteger(NBTKeys.ENTITY_POS_X, this.blockX);
        nbt.setInteger(NBTKeys.ENTITY_POS_Y, this.blockY);
        nbt.setInteger(NBTKeys.ENTITY_POS_Z, this.blockZ);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound nbt) {
        this.setTimeRate(nbt.getInteger(NBTKeys.ENTITY_TIME_RATE));
        this.remainingTime = nbt.getInteger(NBTKeys.ENTITY_REMAINING_TIME);
        this.blockX = nbt.getInteger(NBTKeys.ENTITY_POS_X);
        this.blockY = nbt.getInteger(NBTKeys.ENTITY_POS_Y);
        this.blockZ = nbt.getInteger(NBTKeys.ENTITY_POS_Z);
    }

    public int getTimeRate() {
        return this.timeRate;
    }

    public void setTimeRate(int timeRate) {
        this.timeRate = timeRate;
        this.getDataWatcher()
            .updateObject(WATCHER_TIME_RATE, Integer.valueOf(timeRate));
    }

    /** Time rate as seen by the client, for rendering. */
    public int getClientTimeRate() {
        return this.getDataWatcher()
            .getWatchableObjectInt(WATCHER_TIME_RATE);
    }

    public int getRemainingTime() {
        return this.remainingTime;
    }

    public void setRemainingTime(int remainingTime) {
        this.remainingTime = remainingTime;
    }
}
