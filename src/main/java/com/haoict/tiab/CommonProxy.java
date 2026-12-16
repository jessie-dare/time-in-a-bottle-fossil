package com.haoict.tiab;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.ShapedRecipes;

import com.haoict.tiab.commands.CommandTiab;
import com.haoict.tiab.events.TimeTickHandler;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.registry.GameRegistry;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        // 1.7.10 posts TickEvent.PlayerTickEvent on the FML bus, not on
        // MinecraftForge.EVENT_BUS.
        FMLCommonHandler.instance()
            .bus()
            .register(new TimeTickHandler());
    }

    public void init(FMLInitializationEvent event) {
        // GGG / DCD / LBL: gold ingots, diamond-clock-diamond, lapis-glass bottle-lapis
        GameRegistry.addRecipe(
            new ShapedRecipes(
                3,
                3,
                new ItemStack[] { new ItemStack(Items.gold_ingot), new ItemStack(Items.gold_ingot),
                    new ItemStack(Items.gold_ingot), new ItemStack(Items.diamond), new ItemStack(Items.clock),
                    new ItemStack(Items.diamond), new ItemStack(Items.dye, 1, 4), new ItemStack(Items.glass_bottle),
                    new ItemStack(Items.dye, 1, 4) },
                new ItemStack(Tiab.timeInABottle)));
    }

    public void postInit(FMLPostInitializationEvent event) {}

    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandTiab());
    }
}
