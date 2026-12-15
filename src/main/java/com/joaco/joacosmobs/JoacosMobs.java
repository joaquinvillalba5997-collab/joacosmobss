package com.joaco.joacosmobs;

import com.joaco.joacosmobs.init.ModEntities;
import com.joaco.joacosmobs.init.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(JoacosMobs.MODID)
public class JoacosMobs {
    public static final String MODID = "joacosmobs";

    public JoacosMobs() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITY_TYPES.register(bus);
        ModItems.ITEMS.register(bus);
    }
}
