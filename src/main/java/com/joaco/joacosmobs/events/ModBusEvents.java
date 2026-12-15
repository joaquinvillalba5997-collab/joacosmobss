package com.joaco.joacosmobs.events;

import com.joaco.joacosmobs.JoacosMobs;
import com.joaco.joacosmobs.entity.FreezerCamelEntity;
import com.joaco.joacosmobs.init.ModEntities;
import com.joaco.joacosmobs.init.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = JoacosMobs.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModBusEvents {

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.FREEZER_CAMEL.get(), FreezerCamelEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void onCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ModItems.FREEZER_CAMEL_SPAWN_EGG);
        }
    }
}
