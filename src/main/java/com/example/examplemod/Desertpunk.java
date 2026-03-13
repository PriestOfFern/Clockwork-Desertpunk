package com.example.examplemod;


import net.minecraftforge.eventbus.api.IEventBus;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Desertpunk.MODID)
public class Desertpunk {
    public static final String MODID = "desertpunk";

    public Desertpunk() {
        // Register our configuration file
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, StormConfig.SPEC);

        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(this::setup);

        // Register ourselves for server and other events
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void setup(final FMLCommonSetupEvent event) {
        // Register network packets during the setup phase
        event.enqueueWork(StormNetwork::register);
    }
}



