package com.alexander.misterioycordura.client;

import com.alexander.misterioycordura.MisterioCordura;
import com.alexander.misterioycordura.registry.ModEntities;
import net.minecraft.client.renderer.entity.HuskRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = MisterioCordura.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() { }

    @Mod.EventBusSubscriber
    public static void unusedMarker() { }

    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> RenderingRegistry.registerEntityRenderingHandler(
                ModEntities.STALKER.get(), HuskRenderer::new));
    }
}
