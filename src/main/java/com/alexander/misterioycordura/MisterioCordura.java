package com.alexander.misterioycordura;

import com.alexander.misterioycordura.registry.ModEntities;
import com.alexander.misterioycordura.registry.ModItems;
import com.alexander.misterioycordura.world.CommonEvents;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(MisterioCordura.MODID)
public class MisterioCordura {
    public static final String MODID = "misterio_y_cordura";

    public MisterioCordura() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(bus);
        ModEntities.ENTITIES.register(bus);
        bus.addListener(ModEntities::registerAttributes);
        MinecraftForge.EVENT_BUS.register(new CommonEvents());
    }
}
