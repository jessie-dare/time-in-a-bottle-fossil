package com.haoict.tiab;

import net.minecraft.item.Item;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.haoict.tiab.config.Constants;
import com.haoict.tiab.config.TiabConfig;
import com.haoict.tiab.entities.TimeAcceleratorEntity;
import com.haoict.tiab.items.TimeInABottleItem;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;

@Mod(modid = Tiab.MODID, name = "Time In A Bottle", version = Tags.VERSION, acceptedMinecraftVersions = "[1.7.10]")
public class Tiab {

    public static final String MODID = Constants.MOD_ID;
    public static final Logger LOG = LogManager.getLogger(MODID);

    /**
     * Network id of the time accelerator entity. If the log warns about an
     * entity id conflict (likely in big modpacks), change this number.
     */
    public static final int TIME_ACCELERATOR_ENTITY_ID = 21723;

    @SidedProxy(clientSide = "com.haoict.tiab.ClientProxy", serverSide = "com.haoict.tiab.CommonProxy")
    public static CommonProxy proxy;

    public static Item timeInABottle;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        TiabConfig.synchronize(event.getSuggestedConfigurationFile());

        timeInABottle = new TimeInABottleItem();
        GameRegistry.registerItem(timeInABottle, "time_in_a_bottle");

        EntityRegistry.registerModEntity(
            TimeAcceleratorEntity.class,
            "TimeAccelerator",
            TIME_ACCELERATOR_ENTITY_ID,
            this,
            64,
            10,
            true);

        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        proxy.serverStarting(event);
    }
}
