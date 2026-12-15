package com.joaco.joacosmobs.entity;

import com.joaco.joacosmobs.init.ModEntities;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Esfera de energía de Freezer. Sirve tanto para la Death Ball como para la Supernova (size grande). */
public class DeathBallEntity extends AbstractHurtingProjectile {

    private static final EntityDataAccessor<Float> SIZE =
            SynchedEntityData.defineId(DeathBallEntity.class, EntityDataSerializers.FLOAT);

    private float power = 3.0f;
    private float damage = 10.0f;

    public DeathBallEntity(EntityType<? extends DeathBallEntity> type, Level level) {
        super(type, level);
    }

    public DeathBallEntity(Level level, LivingEntity owner, Vec3 pos, Vec3 motion, float size, float power, float damage) {
        this(ModEntities.DEATH_BALL.get(), level);
        this.setOwner(owner);
        this.setPos(pos.x, pos.y, pos.z);
        this.setDeltaMovement(motion);
        this.entityData.set(SIZE, size);
        this.power = power;
        this.damage = damage;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SIZE, 1.0f);
    }

    public float getBallSize() {
        return this.entityData.get(SIZE);
    }

    @Override
    protected float getInertia() {
        return 1.0F; // velocidad constante
    }

    @Override
    protected boolean shouldBurn() {
        return false;
    }

    @Override
    protected ParticleOptions getTrailParticle() {
        return FreezerCamelEntity.PURPLE_DUST;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            float s = getBallSize();
            int n = (int) (10 * s);
            for (int i = 0; i < n; i++) {
                level().addParticle(FreezerCamelEntity.PURPLE_DUST,
                        getX() + random.nextGaussian() * 0.35 * s,
                        getY() + getBbHeight() / 2 + random.nextGaussian() * 0.35 * s,
                        getZ() + random.nextGaussian() * 0.35 * s, 0, 0, 0);
            }
        } else if (tickCount > 400) {
            discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (level().isClientSide) return;
        Entity target = result.getEntity();
        if (getOwner() instanceof LivingEntity owner) {
            target.hurt(damageSources().mobProjectile(this, owner), damage);
        } else {
            target.hurt(damageSources().magic(), damage);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (level().isClientSide) return;
        level().explode(this, getX(), getY(), getZ(), power, Level.ExplosionInteraction.MOB);
        if (level() instanceof ServerLevel sl) {
            sl.sendParticles(FreezerCamelEntity.PURPLE_DUST, getX(), getY(), getZ(),
                    (int) (60 * getBallSize()), getBallSize(), getBallSize(), getBallSize(), 0.1);
        }
        discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Power", power);
        tag.putFloat("Damage", damage);
        tag.putFloat("Size", getBallSize());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        power = tag.getFloat("Power");
        damage = tag.getFloat("Damage");
        entityData.set(SIZE, tag.getFloat("Size"));
    }
}
