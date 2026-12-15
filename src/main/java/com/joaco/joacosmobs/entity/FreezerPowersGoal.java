package com.joaco.joacosmobs.entity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

/** Elige qué poder usar según distancia, forma y cooldowns. No bloquea el movimiento (convive con el melee). */
public class FreezerPowersGoal extends Goal {
    private final FreezerCamelEntity mob;

    public FreezerPowersGoal(FreezerCamelEntity mob) {
        this.mob = mob;
    }

    @Override
    public boolean canUse() {
        LivingEntity t = mob.getTarget();
        return t != null && t.isAlive();
    }

    @Override
    public void tick() {
        LivingEntity t = mob.getTarget();
        if (t == null || mob.isBusy()) return;

        mob.getLookControl().setLookAt(t, 30.0F, 30.0F);
        double d = mob.distanceTo(t);

        if (d < 6.0 && mob.kiaiCd <= 0) {
            mob.kiai();
            return;
        }
        if (!mob.hasLineOfSight(t)) return;

        if (mob.getForm() >= 3 && mob.novaCd <= 0 && d > 8.0) {
            mob.startSupernova();
            return;
        }
        if (d > 7.0 && mob.ballCd <= 0) {
            mob.shootDeathBall(t);
            return;
        }
        if (d > 4.0 && mob.beamCd <= 0) {
            mob.fireDeathBeam(t);
        }
    }
}
