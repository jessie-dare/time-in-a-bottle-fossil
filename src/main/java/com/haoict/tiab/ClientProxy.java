package com.haoict.tiab;

import com.haoict.tiab.client.renderer.RenderTimeAccelerator;
import com.haoict.tiab.entities.TimeAcceleratorEntity;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        RenderingRegistry.registerEntityRenderingHandler(TimeAcceleratorEntity.class, new RenderTimeAccelerator());
    }
}
