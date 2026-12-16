package com.haoict.tiab.utils;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.block.Block;
import net.minecraft.world.World;

/**
 * 1.7.10 has no public "isRandomlyTicking" block flag like later versions, so
 * random-tickable blocks (wheat, sugar cane, saplings, mushrooms, ...) are
 * detected by checking whether their block class overrides
 * {@code Block#updateTick}.
 */
public final class RandomTickBlocks {

    private static final Map<Class<? extends Block>, Boolean> CACHE = new ConcurrentHashMap<Class<? extends Block>, Boolean>();

    public static boolean canRandomTick(Block block) {
        if (block == null) {
            return false;
        }
        Boolean cached = CACHE.get(block.getClass());
        if (cached == null) {
            cached = Boolean.valueOf(overridesUpdateTick(block.getClass()));
            CACHE.put(block.getClass(), cached);
        }
        return cached.booleanValue();
    }

    public static void randomTick(World world, Block block, int x, int y, int z) {
        block.updateTick(world, x, y, z, world.rand);
    }

    private static boolean overridesUpdateTick(Class<? extends Block> blockClass) {
        try {
            return blockClass
                .getDeclaredMethod("updateTick", World.class, Integer.TYPE, Integer.TYPE, Integer.TYPE, Random.class)
                != null;
        } catch (NoSuchMethodException exception) {
            return false;
        }
    }

    private RandomTickBlocks() {}
}
