package dev.eternalblade.entropy;

import java.util.EnumSet;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A blaze whose rods are stone, glowing violet at the ends. It hovers and fights as a blaze does, but its volleys are
 * {@link EntropyBolt}s, which don't burn: fire resistance and the Ember Core don't stop them. Water doesn't hurt it.
 */
public class EntropyBlaze extends EntropyMonster {
    /** The damage its body takes before it falls (see EntropyMonster); an Eternal Blade hit is 10,000. */
    public static final float BODY = 30_000.0F;
    private static final DustParticleOptions MOTE = new DustParticleOptions(0x8A4FD0, 1.0F);
    private float allowedHeightOffset = 0.5F;
    private int nextHeightOffsetChangeTick;

    public EntropyBlaze(EntityType<? extends EntropyBlaze> type, Level level) {
        super(type, level, BODY);
        this.xpReward = 15;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, MAX_HEALTH)
            .add(Attributes.ATTACK_DAMAGE, 100.0)
            .add(Attributes.ARMOR, 4.0)
            .add(Attributes.MOVEMENT_SPEED, 0.23)
            .add(Attributes.FOLLOW_RANGE, 48.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(4, new VolleyGoal(this));
        this.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 1.0));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0, 0.0F));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BLAZE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BLAZE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BLAZE_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.7F;
    }

    @Override
    public void aiStep() {
        // Falls slowly, as a blaze does.
        if (!onGround() && getDeltaMovement().y < 0.0) {
            setDeltaMovement(getDeltaMovement().multiply(1.0, 0.6, 1.0));
        }
        if (level().isClientSide()) {
            level().addParticle(MOTE, getRandomX(0.6), getRandomY(), getRandomZ(0.6), 0.0, 0.0, 0.0);
            if (random.nextInt(3) == 0) {
                level().addParticle(ParticleTypes.SMOKE, getRandomX(0.5), getRandomY(), getRandomZ(0.5), 0.0, 0.0, 0.0);
            }
        }
        super.aiStep();
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        if (--nextHeightOffsetChangeTick <= 0) {
            nextHeightOffsetChangeTick = 100;
            allowedHeightOffset = (float) random.triangle(0.5, 6.891);
        }
        // Rises to stay above its target, as a blaze does.
        LivingEntity target = getTarget();
        if (target != null && target.getEyeY() > getEyeY() + allowedHeightOffset && canAttack(target)) {
            Vec3 movement = getDeltaMovement();
            setDeltaMovement(movement.add(0.0, (0.3 - movement.y) * 0.3, 0.0));
            this.needsSync = true;
        }
        super.customServerAiStep(level);
    }

    /** Vanilla's blaze attack: up close it strikes; further off, a wind-up and then a volley of three bolts. */
    private static class VolleyGoal extends Goal {
        private final EntropyBlaze blaze;
        private int attackStep;
        private int attackTime;
        private int lastSeen;

        VolleyGoal(EntropyBlaze blaze) {
            this.blaze = blaze;
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = blaze.getTarget();
            return target != null && target.isAlive() && blaze.canAttack(target);
        }

        @Override
        public void start() {
            attackStep = 0;
        }

        @Override
        public void stop() {
            lastSeen = 0;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            attackTime--;
            LivingEntity target = blaze.getTarget();
            if (target == null) return;
            boolean seen = blaze.getSensing().hasLineOfSight(target);
            lastSeen = seen ? 0 : lastSeen + 1;
            double distance = blaze.distanceToSqr(target);
            double follow = blaze.getAttributeValue(Attributes.FOLLOW_RANGE);
            if (distance < 4.0) {
                if (!seen) return;
                if (attackTime <= 0) {
                    attackTime = 20;
                    blaze.doHurtTarget(getServerLevel(blaze), target);
                }
                blaze.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1.0);
            } else if (distance < follow * follow && seen) {
                if (attackTime <= 0) {
                    attackStep++;
                    if (attackStep == 1) {
                        attackTime = 60;
                    } else if (attackStep <= 4) {
                        attackTime = 6;
                    } else {
                        attackTime = 100;
                        attackStep = 0;
                    }
                    if (attackStep > 1) shoot(target, distance);
                }
                blaze.getLookControl().setLookAt(target, 10.0F, 10.0F);
            } else if (lastSeen < 5) {
                blaze.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1.0);
            }
            super.tick();
        }

        private void shoot(LivingEntity target, double distance) {
            double spread = Math.sqrt(Math.sqrt(distance)) * 0.5;
            double dx = target.getX() - blaze.getX();
            double dy = target.getY(0.5) - blaze.getY(0.5);
            double dz = target.getZ() - blaze.getZ();
            Vec3 direction = new Vec3(blaze.getRandom().triangle(dx, 2.297 * spread), dy, blaze.getRandom().triangle(dz, 2.297 * spread));
            EntropyBolt bolt = new EntropyBolt(blaze.level(), blaze, direction.normalize());
            bolt.setPos(bolt.getX(), blaze.getY(0.5) + 0.5, bolt.getZ());
            blaze.level().addFreshEntity(bolt);
            blaze.playSound(SoundEvents.BREEZE_SHOOT, 1.0F, 0.6F + blaze.getRandom().nextFloat() * 0.2F);
        }
    }
}
