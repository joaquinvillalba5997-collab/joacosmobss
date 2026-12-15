package com.joaco.joacosmobs.entity;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Vector3f;

import java.util.UUID;

/**
 * Camello Freezer: jefe con 5 formas y los poderes de Freezer.
 * Poderes: Death Beam, Death Ball, Kiai (onda de choque), Supernova (forma 3+).
 */
public class FreezerCamelEntity extends PathfinderMob {

    public static final DustParticleOptions PURPLE_DUST = new DustParticleOptions(new Vector3f(0.65f, 0.2f, 0.9f), 1.5f);

    private static final EntityDataAccessor<Integer> FORM =
            SynchedEntityData.defineId(FreezerCamelEntity.class, EntityDataSerializers.INT);

    private static final UUID FORM_SPEED_UUID = UUID.fromString("5a1c0b52-1a2b-4c3d-8e4f-0a1b2c3d4e5f");
    private static final UUID FORM_DAMAGE_UUID = UUID.fromString("7b2d1c63-2b3c-4d4e-9f50-1b2c3d4e5f60");

    /** Multiplicador de daño y bonus de velocidad por forma (1..5). */
    private static final double[] DMG_MULT = {1.0, 1.3, 1.7, 2.2, 3.0};
    private static final double[] SPEED_BONUS = {0.0, 0.05, 0.10, 0.15, 0.30};

    private static final int CHARGE_TOTAL = 60;

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("entity.joacosmobs.freezer_camel"),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);

    public int beamCd = 40, ballCd = 80, novaCd = 200, kiaiCd = 60;
    public int transformTicks = 0;
    public int chargeTicks = 0;

    public FreezerCamelEntity(EntityType<? extends FreezerCamelEntity> type, Level level) {
        super(type, level);
        this.xpReward = 500;
        this.setMaxUpStep(1.1F);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 500.0)
                .add(Attributes.ATTACK_DAMAGE, 12.0)
                .add(Attributes.ATTACK_KNOCKBACK, 1.5)
                .add(Attributes.MOVEMENT_SPEED, 0.30)
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9);
    }

    public static boolean isModdedSniffer(LivingEntity e) {
        ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(e.getType());
        return key != null && !key.getNamespace().equals("minecraft") && key.getPath().contains("sniffer");
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new FreezerPowersGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, true));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        // Prioridad: Ultra Sniffer / cualquier sniffer de otro mod
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Mob.class, 5, true, false,
                e -> isModdedSniffer(e)));
        // Después: cualquier mob hostil
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false,
                e -> e instanceof Enemy && !(e instanceof FreezerCamelEntity)));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(FORM, 1);
    }

    public int getForm() {
        return this.entityData.get(FORM);
    }

    private void setForm(int form) {
        this.entityData.set(FORM, Mth.clamp(form, 1, 5));
    }

    public double damageMult() {
        return DMG_MULT[getForm() - 1];
    }

    public boolean isBusy() {
        return transformTicks > 0 || chargeTicks > 0;
    }

    // ---------------------------------------------------------------- formas

    private int computeForm() {
        float r = getHealth() / getMaxHealth();
        if (r > 0.75f) return 1;
        if (r > 0.50f) return 2;
        if (r > 0.25f) return 3;
        if (r > 0.10f) return 4;
        return 5;
    }

    private void applyFormModifiers(int form) {
        AttributeInstance spd = getAttribute(Attributes.MOVEMENT_SPEED);
        AttributeInstance dmg = getAttribute(Attributes.ATTACK_DAMAGE);
        if (spd == null || dmg == null) return;
        spd.removeModifier(FORM_SPEED_UUID);
        dmg.removeModifier(FORM_DAMAGE_UUID);
        spd.addTransientModifier(new AttributeModifier(FORM_SPEED_UUID, "Freezer form speed",
                SPEED_BONUS[form - 1], AttributeModifier.Operation.MULTIPLY_TOTAL));
        dmg.addTransientModifier(new AttributeModifier(FORM_DAMAGE_UUID, "Freezer form damage",
                DMG_MULT[form - 1] - 1.0, AttributeModifier.Operation.MULTIPLY_TOTAL));
    }

    private void transform(int form) {
        setForm(form);
        applyFormModifiers(form);
        transformTicks = 50;
        chargeTicks = 0;
        heal(getMaxHealth() * 0.06f);
        playSound(SoundEvents.ENDER_DRAGON_GROWL, 4.0F, 0.7F);
        if (level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.5, getZ(), 120, 1.5, 1.8, 1.5, 0.2);
            sl.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 1.5, getZ(), 6, 1.5, 1.5, 1.5, 0.0);
        }
        switch (form) {
            case 2 -> say("Nada mal... pero esto recién empieza.");
            case 3 -> say("¡Me estás obligando a usar mi tercera forma!");
            case 4 -> say("¡Esta es mi forma final!");
            case 5 -> say("¡¡GOLDEN FREEZER!! ¡Nadie me había llevado tan lejos!");
            default -> { }
        }
    }

    private void say(String text) {
        for (Player p : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(64))) {
            p.sendSystemMessage(Component.literal("§5Camello Freezer: §f" + text));
        }
    }

    // ---------------------------------------------------------------- tick

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (beamCd > 0) beamCd--;
        if (ballCd > 0) ballCd--;
        if (novaCd > 0) novaCd--;
        if (kiaiCd > 0) kiaiCd--;

        bossEvent.setProgress(getHealth() / getMaxHealth());

        int f = computeForm();
        if (f > getForm()) transform(f);

        ServerLevel sl = (ServerLevel) level();

        if (transformTicks > 0) {
            transformTicks--;
            freeze();
            sl.sendParticles(PURPLE_DUST, getX(), getY() + 1.5, getZ(), 12, 1.0, 1.6, 1.0, 0.0);
        }
        if (chargeTicks > 0) {
            tickCharge(sl);
            freeze();
        }
        if (getForm() >= 4 && tickCount % 3 == 0) {
            sl.sendParticles(getForm() == 5 ? ParticleTypes.GLOW : ParticleTypes.WITCH,
                    getX(), getY() + 1.7, getZ(), 4, 0.9, 1.6, 0.9, 0.02);
        }
    }

    private void freeze() {
        getNavigation().stop();
        getMoveControl().setWantedPosition(getX(), getY(), getZ(), 0.0D);
    }

    // ---------------------------------------------------------------- poderes

    /** Death Beam: rayo instantáneo que atraviesa todo lo que esté en la línea. */
    public void fireDeathBeam(LivingEntity target) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 start = getEyePosition().add(getLookAngle().scale(1.6));
        Vec3 end = target.getBoundingBox().getCenter();
        Vec3 dir = end.subtract(start);
        double len = dir.length();
        if (len < 0.5) return;
        dir = dir.normalize();

        for (double d = 0; d < len; d += 0.35) {
            Vec3 p = start.add(dir.scale(d));
            sl.sendParticles(PURPLE_DUST, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0.0);
            if (((int) (d / 0.35)) % 4 == 0) sl.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0, 0, 0, 0.0);
        }
        playSound(SoundEvents.WARDEN_SONIC_BOOM, 3.0F, 1.3F);

        float dmg = (float) (10.0 * damageMult());
        AABB box = new AABB(start, end).inflate(1.5);
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, box,
                x -> x != this && !(x instanceof FreezerCamelEntity))) {
            if (distToSegment(e.getBoundingBox().getCenter(), start, dir, len) < 1.3) {
                e.hurt(damageSources().mobAttack(this), dmg);
            }
        }
        beamCd = Math.max(15, 55 - getForm() * 8);
    }

    private static double distToSegment(Vec3 p, Vec3 a, Vec3 dirNorm, double len) {
        double t = Mth.clamp(p.subtract(a).dot(dirNorm), 0.0, len);
        return p.distanceTo(a.add(dirNorm.scale(t)));
    }

    /** Death Ball: esfera lenta que explota al impactar. */
    public void shootDeathBall(LivingEntity target) {
        Vec3 start = getEyePosition().add(getLookAngle().scale(1.8));
        Vec3 dir = target.getBoundingBox().getCenter().subtract(start).normalize();
        float power = (float) (2.5 + getForm() * 0.6);
        float dmg = (float) (8.0 * damageMult());
        DeathBallEntity ball = new DeathBallEntity(level(), this, start, dir.scale(0.9), 1.6f, power, dmg);
        level().addFreshEntity(ball);
        playSound(SoundEvents.WITHER_SHOOT, 3.0F, 0.6F);
        ballCd = Math.max(60, 150 - getForm() * 15);
    }

    /** Kiai: onda de choque cuerpo a cuerpo que empuja y daña. */
    public void kiai() {
        if (!(level() instanceof ServerLevel sl)) return;
        playSound(SoundEvents.GENERIC_EXPLODE, 3.0F, 0.8F);
        sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 1.0, getZ(), 1, 0, 0, 0, 0.0);
        sl.sendParticles(PURPLE_DUST, getX(), getY() + 1.0, getZ(), 80, 2.5, 0.8, 2.5, 0.0);
        float dmg = (float) (6.0 * damageMult());
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(6.0),
                x -> x != this && !(x instanceof FreezerCamelEntity))) {
            e.hurt(damageSources().mobAttack(this), dmg);
            Vec3 push = e.position().subtract(position()).multiply(1, 0, 1);
            push = push.lengthSqr() < 1.0E-4 ? new Vec3(0, 0, 1) : push.normalize();
            e.setDeltaMovement(push.scale(1.8).add(0, 0.6, 0));
            e.hurtMarked = true;
        }
        kiaiCd = 100;
    }

    /** Supernova: carga unos segundos y lanza una esfera gigante desde arriba. */
    public void startSupernova() {
        chargeTicks = CHARGE_TOTAL;
        novaCd = getForm() == 5 ? 450 : 700;
        say("¡Observen... el poder de una Supernova!");
    }

    private void tickCharge(ServerLevel sl) {
        chargeTicks--;
        float prog = 1.0f - chargeTicks / (float) CHARGE_TOTAL;
        double r = 0.5 + 3.5 * prog;
        Vec3 c = new Vec3(getX(), getY() + getBbHeight() + 3.5, getZ());
        for (int i = 0; i < 25; i++) {
            double a = random.nextDouble() * Math.PI * 2;
            double b = Math.acos(2 * random.nextDouble() - 1);
            sl.sendParticles(PURPLE_DUST, c.x + r * Math.sin(b) * Math.cos(a), c.y + r * Math.cos(b),
                    c.z + r * Math.sin(b) * Math.sin(a), 1, 0, 0, 0, 0.0);
        }
        if (tickCount % 10 == 0) playSound(SoundEvents.BEACON_AMBIENT, 4.0F, 0.5F + prog);
        if (chargeTicks <= 0) {
            LivingEntity t = getTarget();
            if (t != null && t.isAlive()) {
                Vec3 dir = t.getBoundingBox().getCenter().subtract(c).normalize();
                float power = (float) (7.0 + getForm());
                float dmg = (float) (14.0 * damageMult());
                level().addFreshEntity(new DeathBallEntity(level(), this, c, dir.scale(0.7), 4.0f, power, dmg));
                playSound(SoundEvents.ENDER_DRAGON_GROWL, 4.0F, 1.2F);
            }
        }
    }

    // ---------------------------------------------------------------- daño / ciclo de vida

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_EXPLOSION)) return false; // inmune a explosiones (incluye las suyas)
        if (transformTicks > 0 && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        return super.hurt(source, amount);
    }

    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide) say("¡Imposible... no puede ser...!");
        super.die(source);
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        bossEvent.removeAllPlayers();
        super.remove(reason);
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossEvent.removePlayer(player);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Form", getForm());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Form")) {
            int f = Mth.clamp(tag.getInt("Form"), 1, 5);
            setForm(f);
            applyFormModifiers(f);
        }
    }

    // ---------------------------------------------------------------- sonidos

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.CAMEL_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.CAMEL_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.CAMEL_DEATH;
    }

    @Override
    protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        playSound(SoundEvents.CAMEL_STEP, 0.8F, 0.8F);
    }
}
