package com.joaco.joacosmobs.events;

import com.joaco.joacosmobs.JoacosMobs;
import com.joaco.joacosmobs.client.DeathBallRenderer;
import com.joaco.joacosmobs.client.FreezerCamelModel;
import com.joaco.joacosmobs.client.FreezerCamelRenderer;
import com.joaco.joacosmobs.init.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = JoacosMobs.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.FREEZER_CAMEL.get(), FreezerCamelRenderer::new);
        event.registerEntityRenderer(ModEntities.DEATH_BALL.get(), DeathBallRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(FreezerCamelModel.LAYER, FreezerCamelModel::createBodyLayer);
    }
}
