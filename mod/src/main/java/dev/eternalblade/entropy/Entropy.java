package dev.eternalblade.entropy;

import dev.eternalblade.item.EternalBladeItem;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Entropy, in the body it built for itself: a hunched stone giant split with violet light, one arm massive and
 * hanging to the ground, the other broken into pieces held together by beams, stones orbiting it.
 *
 * <p>Only the Eternal Blade hurts it ({@link EternalBladeItem#DAMAGE_TYPE}, the swing and the Arc Blade alike);
 * anything else rings off it. Its body holds {@link #BODY} points of damage, more than vanilla health allows (1024
 * at most), so it keeps the count itself: its health and its purple boss bar show the share that's left.
 *
 * <p>Its attacks are still being decided. For now it has one, a stand-in: it raises the great arm and brings it down
 * on the ground in front of it, hurting and throwing everything near.
 */
public class Entropy extends EntropyMonster {
    public static final float BODY = 1_000_000.0F;
    /** Ticks from raising the arm to the blow, then the whole slam. */
    public static final int SLAM_WINDUP = 20, SLAM_TIME = 34;
    public static final int SLAM_COOLDOWN = 60;
    /** How far ahead the fist lands, and how far from there the blow reaches. */
    private static final double SLAM_AHEAD = 3.0, SLAM_RADIUS = 4.5;
    private static final EntityDataAccessor<Integer> DATA_SLAM = SynchedEntityData.defineId(Entropy.class, EntityDataSerializers.INT);
    private static final DustParticleOptions RIFT = new DustParticleOptions(0xA664EC, 2.0F);

    private final ServerBossEvent bossEvent = new ServerBossEvent(Mth.createInsecureUUID(this.random), getDisplayName(),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
    private float body = BODY;
    /** Ticks until a blow that can't hurt it rings again, so a flurry doesn't drown everything out. */
    private int ringCooldown;

    public Entropy(EntityType<? extends Entropy> type, Level level) {
        super(type, level);
        this.xpReward = 500;
        bossEvent.setDarkenScreen(true);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 1024.0)
            .add(Attributes.ATTACK_DAMAGE, 30.0)
            .add(Attributes.MOVEMENT_SPEED, 0.22)
            .add(Attributes.FOLLOW_RANGE, 64.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
            .add(Attributes.STEP_HEIGHT, 2.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_SLAM, 0);
    }

    /** Ticks into a slam, or 0 when it isn't slamming. */
    public int getSlam() {
        return entityData.get(DATA_SLAM);
    }

    private void setSlam(int ticks) {
        entityData.set(DATA_SLAM, ticks);
    }

    /** How much of its body is left, 0 to {@link #BODY}. */
    public float getBody() {
        return body;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new SlamGoal());
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 24.0F));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    // --- Its body

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        if (!source.is(EternalBladeItem.DAMAGE_TYPE) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (ringCooldown <= 0 && source.getEntity() != null) {
                ringCooldown = 10;
                level.playSound(null, getX(), getY() + 4.0, getZ(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.6F, 0.5F);
            }
            return false;
        }
        return super.hurtServer(level, source, damage);
    }

    /** Takes the damage from its body, and shows what's left as health: a share of 1024. */
    @Override
    protected void actuallyHurt(ServerLevel level, DamageSource source, float damage) {
        body = Math.max(0.0F, body - damage);
        setHealth(body <= 0.0F ? 0.0F : Math.max(0.01F, getMaxHealth() * body / BODY));
        bossEvent.setProgress(body / BODY);
    }

    @Override
    public void heal(float amount) {
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canUsePortal(boolean ignorePassenger) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceSqr) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putFloat("body", body);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        body = Mth.clamp(input.getFloatOr("body", BODY), 0.0F, BODY);
        bossEvent.setProgress(body / BODY);
        if (hasCustomName()) bossEvent.setName(getDisplayName());
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        bossEvent.setName(getDisplayName());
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
    protected void customServerAiStep(ServerLevel level) {
        if (ringCooldown > 0) ringCooldown--;
        super.customServerAiStep(level);
    }

    /** Three seconds coming apart, light pouring out of the cracks, before it's gone. */
    @Override
    protected void tickDeath() {
        deathTime++;
        if (level() instanceof ServerLevel level) {
            AABB box = getBoundingBox();
            level.sendParticles(RIFT, getX(), getY() + box.getYsize() / 2, getZ(), 12, box.getXsize() / 2, box.getYsize() / 2, box.getZsize() / 2, 0.0);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + box.getYsize() / 2, getZ(), 8, 1.0, 2.0, 1.0, 0.3);
            if (deathTime % 10 == 0) {
                level.sendParticles(ParticleTypes.EXPLOSION, getRandomX(1.0), getRandomY(), getRandomZ(1.0), 1, 0.0, 0.0, 0.0, 0.0);
                level.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2.0F, 0.6F);
            }
            if (deathTime >= 60 && !isRemoved()) {
                level.broadcastEntityEvent(this, (byte) 60);
                remove(Entity.RemovalReason.KILLED);
            }
        }
    }

    // --- Sounds

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WARDEN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_DAMAGE;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.RAVAGER_STEP, 1.5F, 0.5F);
    }

    @Override
    protected float getSoundVolume() {
        return 3.0F;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.6F;
    }

    // --- The slam

    /** Where the fist comes down: ahead of it, on the ground it stands on. */
    private Vec3 slamPoint() {
        float yaw = yBodyRot * Mth.DEG_TO_RAD;
        return new Vec3(getX() - Mth.sin(yaw) * SLAM_AHEAD, getY(), getZ() + Mth.cos(yaw) * SLAM_AHEAD);
    }

    private void strike(ServerLevel level) {
        Vec3 at = slamPoint();
        float damage = (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
        AABB area = new AABB(at.x - SLAM_RADIUS, at.y - 1.0, at.z - SLAM_RADIUS, at.x + SLAM_RADIUS, at.y + 4.0, at.z + SLAM_RADIUS);
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && !(e instanceof EntropyMonster))) {
            double dx = victim.getX() - at.x, dz = victim.getZ() - at.z;
            if (dx * dx + dz * dz > SLAM_RADIUS * SLAM_RADIUS) continue;
            if (victim.hurtServer(level, damageSources().mobAttack(this), damage)) {
                victim.knockback(1.6, -dx, -dz);
                victim.setDeltaMovement(victim.getDeltaMovement().add(0.0, 0.7, 0.0));
                victim.hurtMarked = true;
            }
        }
        BlockState ground = level.getBlockState(BlockPos.containing(at.x, at.y - 0.5, at.z));
        if (!ground.isAir()) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), at.x, at.y + 0.2, at.z, 120, SLAM_RADIUS / 2, 0.2, SLAM_RADIUS / 2, 0.3);
        }
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y + 0.5, at.z, 1, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(RIFT, at.x, at.y + 0.3, at.z, 60, SLAM_RADIUS / 2, 0.3, SLAM_RADIUS / 2, 0.0);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 3.0F, 0.5F);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 2.0F, 0.4F);
    }

    /** Walks to its target; close enough, raises the great arm and slams it down. */
    private class SlamGoal extends Goal {
        private int cooldown;
        private int repath;

        SlamGoal() {
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = getTarget();
            return target != null && target.isAlive() && canAttack(target);
        }

        @Override
        public boolean canContinueToUse() {
            return getSlam() > 0 || canUse();
        }

        @Override
        public void start() {
            cooldown = 20;
            repath = 0;
        }

        @Override
        public void stop() {
            setSlam(0);
            getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            int slam = getSlam();
            LivingEntity target = getTarget();
            if (slam > 0) {
                getNavigation().stop();
                if (slam < SLAM_WINDUP && target != null) getLookControl().setLookAt(target, 10.0F, 10.0F);
                if (slam == SLAM_WINDUP) strike(getServerLevel(Entropy.this));
                setSlam(slam + 1 >= SLAM_TIME ? 0 : slam + 1);
                return;
            }
            if (target == null) return;
            getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (cooldown > 0) cooldown--;
            double dx = target.getX() - getX(), dz = target.getZ() - getZ(), dy = target.getY() - getY();
            double reach = SLAM_AHEAD + SLAM_RADIUS - 0.5;
            if (dx * dx + dz * dz < reach * reach && dy > -3.0 && dy < 6.0) {
                getNavigation().stop();
                if (cooldown <= 0) {
                    cooldown = SLAM_COOLDOWN;
                    setSlam(1);
                    playSound(SoundEvents.RAVAGER_ROAR, 3.0F, 0.5F);
                }
            } else if (--repath <= 0) {
                repath = 10;
                getNavigation().moveTo(target, 1.0);
            }
        }
    }
}
