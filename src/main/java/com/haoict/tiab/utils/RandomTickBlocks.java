package com.haoict.tiab.utils;

import java.lang.reflect.Method;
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

    /**
     * MCP name (used in the development environment) and SRG name (used in
     * production jars). String literals are not remapped by reobfuscation, so
     * both have to be tried explicitly.
     */
    private static final String[] UPDATE_TICK_NAMES = { "updateTick", "func_149674_a" };

    private static final Class<?>[] UPDATE_TICK_PARAMETERS = { World.class, Integer.TYPE, Integer.TYPE, Integer.TYPE,
        Random.class };

    public static boolean canRandomTick(Block block) {
        if (block == null) {
            return false;
        }
        Class<? extends Block> blockClass = block.getClass();
        Boolean cached = CACHE.get(blockClass);
        if (cached == null) {
            cached = Boolean.valueOf(overridesUpdateTick(blockClass));
            CACHE.put(blockClass, cached);
        }
        return cached.booleanValue();
    }

    public static void randomTick(World world, Block block, int x, int y, int z) {
        block.updateTick(world, x, y, z, world.rand);
    }

    /**
     * Walks the class hierarchy up to (but excluding) {@link Block} itself.
     * {@code Block#updateTick} is an empty placeholder, so only an override in
     * a subclass is a meaningful signal.
     */
    private static boolean overridesUpdateTick(Class<? extends Block> blockClass) {
        for (Class<?> current = blockClass; current != null
            && current != Block.class; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (matchesUpdateTick(method)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean matchesUpdateTick(Method method) {
        for (String name : UPDATE_TICK_NAMES) {
            if (name.equals(method.getName()) && hasUpdateTickParameters(method)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasUpdateTickParameters(Method method) {
        Class<?>[] parameters = method.getParameterTypes();
        if (parameters.length != UPDATE_TICK_PARAMETERS.length) {
            return false;
        }
        for (int i = 0; i < parameters.length; i++) {
            if (parameters[i] != UPDATE_TICK_PARAMETERS[i]) {
                return false;
            }
        }
        return true;
    }

    private RandomTickBlocks() {}
}
