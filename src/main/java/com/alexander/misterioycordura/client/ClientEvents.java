package com.alexander.misterioycordura.client;

import com.alexander.misterioycordura.MisterioCordura;
import com.alexander.misterioycordura.registry.ModEntities;
import net.minecraft.client.renderer.entity.HuskRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = MisterioCordura.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() { }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() ->
                net.minecraftforge.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(
                        ModEntities.STALKER.get(), HuskRenderer::new));
    }
}
