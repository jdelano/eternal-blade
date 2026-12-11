package dev.eternalblade.entropy;

import dev.eternalblade.registry.ModEntities;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * One of the stones circling Entropy, thrown in its barrage. It turns after its target for {@link #HOMING} ticks,
 * then flies straight. The Arc Blade cuts it out of the air (ArcBlade), and a struck stone can be knocked back like a
 * ghast's fireball.
 */
public class EntropyStone extends AbstractHurtingProjectile {
    public static final float DAMAGE = 120.0F;
    /** Blocks a tick: fast, but a flier who keeps moving can outturn it. */
    public static final double SPEED = 0.9;
    public static final int HOMING = 50;
    public static final int LIFETIME = 120;
    /** How much of the way toward its target it turns each tick. */
    private static final double TURN = 0.12;
    private static final DustParticleOptions TRAIL = new DustParticleOptions(0x8A4FD0, 1.4F);
    private @Nullable LivingEntity target;

    public EntropyStone(EntityType<? extends EntropyStone> type, Level level) {
        super(type, level);
        this.accelerationPower = 0.0;
    }

    public EntropyStone(Level level, LivingEntity thrower, Vec3 from, @Nullable LivingEntity target) {
        this(ModEntities.ENTROPY_STONE.get(), level);
        setOwner(thrower);
        this.target = target;
        setPos(from.x, from.y - getBbHeight() / 2, from.z);
        Vec3 aim = target != null ? target.getBoundingBox().getCenter().subtract(from) : thrower.getLookAngle();
        // Thrown outward and up first, so the volley fans out before it closes in.
        Vec3 out = from.subtract(thrower.position()).multiply(1.0, 0.0, 1.0).normalize().add(0.0, 0.6, 0.0);
        setDeltaMovement(aim.normalize().add(out).normalize().scale(SPEED));
    }

    @Override
    public void tick() {
        if (!level().isClientSide()) {
            if (target != null && target.isAlive() && tickCount < HOMING) {
                Vec3 want = target.getBoundingBox().getCenter().subtract(getBoundingBox().getCenter()).normalize().scale(SPEED);
                setDeltaMovement(getDeltaMovement().lerp(want, TURN).normalize().scale(SPEED));
                this.needsSync = true;
            }
            if (tickCount > LIFETIME) {
                discard();
                return;
            }
        }
        super.tick();
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return super.canHitEntity(entity) && !(entity instanceof EntropyMonster && getOwner() instanceof EntropyMonster);
    }

    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        if (level() instanceof ServerLevel level) {
            Entity victim = hitResult.getEntity();
            DamageSource source = damageSources().mobProjectile(this, getOwner() instanceof LivingEntity owner ? owner : null);
            if (victim.hurtServer(level, source, DAMAGE) && victim instanceof LivingEntity living) {
                Vec3 push = getDeltaMovement().normalize();
                living.knockback(0.8, -push.x, -push.z);
            }
        }
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (level() instanceof ServerLevel level) shatter(level);
    }

    /** Breaks apart in a spray of stone and violet light. */
    public void shatter(ServerLevel level) {
        Vec3 at = getBoundingBox().getCenter();
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DEEPSLATE.defaultBlockState()), at.x, at.y, at.z, 30, 0.3, 0.3, 0.3, 0.2);
        level.sendParticles(TRAIL, at.x, at.y, at.z, 12, 0.3, 0.3, 0.3, 0.0);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 1.5F, 0.6F);
        discard();
    }

    @Override
    protected float getInertia() {
        return 1.0F;
    }

    @Override
    protected boolean shouldBurn() {
        return false;
    }

    @Override
    protected ParticleOptions getTrailParticle() {
        return TRAIL;
    }

    @Override
    public boolean isOnFire() {
        return false;
    }
}
