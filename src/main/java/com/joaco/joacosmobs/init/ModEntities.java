package com.joaco.joacosmobs.init;

import com.joaco.joacosmobs.JoacosMobs;
import com.joaco.joacosmobs.entity.DeathBallEntity;
import com.joaco.joacosmobs.entity.FreezerCamelEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, JoacosMobs.MODID);

    public static final RegistryObject<EntityType<FreezerCamelEntity>> FREEZER_CAMEL = ENTITY_TYPES.register("freezer_camel",
            () -> EntityType.Builder.of(FreezerCamelEntity::new, MobCategory.CREATURE)
                    .sized(1.5f, 3.4f)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build("freezer_camel"));

    public static final RegistryObject<EntityType<DeathBallEntity>> DEATH_BALL = ENTITY_TYPES.register("death_ball",
            () -> EntityType.Builder.<DeathBallEntity>of(DeathBallEntity::new, MobCategory.MISC)
                    .sized(1.5f, 1.5f)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build("death_ball"));
}
