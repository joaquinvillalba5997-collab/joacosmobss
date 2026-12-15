package com.joaco.joacosmobs.init;

import com.joaco.joacosmobs.JoacosMobs;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, JoacosMobs.MODID);

    public static final RegistryObject<Item> FREEZER_CAMEL_SPAWN_EGG = ITEMS.register("freezer_camel_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.FREEZER_CAMEL, 0xEEEAF5, 0x7D46AF, new Item.Properties()));
}
