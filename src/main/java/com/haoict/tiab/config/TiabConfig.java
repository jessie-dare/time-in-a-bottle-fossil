package com.haoict.tiab.config;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

public final class TiabConfig {

    private static final String CATEGORY = "Time In A Bottle: Fossil";

    /** Maximum time rate power. The maximum time rate is 2^(maxTimeRatePower-1), e.g. 8 -> 128. */
    public static int maxTimeRatePower = 8;

    /** Duration of one use of the accelerator, in seconds. */
    public static int eachUseDuration = 30;

    /** Average number of ticks between random tick attempts on a block (vanilla averages ~1365). */
    public static int averageUpdateRandomTick = 1365;

    /** Maximum time the item can store, in ticks (1 second = 20 ticks). */
    public static int maxStoredTime = 622080000;

    /** Mod-local network id of the time accelerator entity. */
    public static int timeAcceleratorEntityId = 21723;

    public static void synchronize(File configFile) {
        Configuration config = new Configuration(configFile);
        config.load();

        maxTimeRatePower = config.getInt(
            "Max Time Rate Power",
            CATEGORY,
            8,
            1,
            12,
            "Define maximum time rate power the item can reach. Corresponding to the maximum time rate: e.g. 8 -> 2^7 = 128 (see TimeInject)");
        eachUseDuration = config
            .getInt("Each Use Duration", CATEGORY, 30, 1, 60, "Define duration for each use - in seconds");
        averageUpdateRandomTick = config.getInt(
            "Average Update Random Tick",
            CATEGORY,
            1365,
            600,
            2100,
            "Define average update interval for random ticking blocks (eg: sapling, wheat growth). Vanilla updates a block on average every 1365.33 game ticks");
        maxStoredTime = config.getInt(
            "Max Stored Time",
            CATEGORY,
            622080000,
            30 * 20,
            622080000,
            "Define max time the item can store - in ticks (1 second = 20 ticks)");
        timeAcceleratorEntityId = config.getInt(
            "Time Accelerator Entity ID",
            CATEGORY,
            21723,
            1,
            32767,
            "Network id of the time accelerator entity. Must match between server and clients");

        if (config.hasChanged()) {
            config.save();
        }
    }

    private TiabConfig() {}
}
