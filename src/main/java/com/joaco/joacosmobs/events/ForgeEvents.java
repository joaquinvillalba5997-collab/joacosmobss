package com.joaco.joacosmobs.events;

import com.joaco.joacosmobs.JoacosMobs;
import com.joaco.joacosmobs.entity.FreezerCamelEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = JoacosMobs.MODID)
public class ForgeEvents {

    /** Hace que el Ultra Sniffer (o cualquier "sniffer" de otro mod) también ataque al Camello Freezer. */
    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (event.getEntity() instanceof Mob mob && FreezerCamelEntity.isModdedSniffer(mob)) {
            mob.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(mob, FreezerCamelEntity.class, true));
        }
    }
}
