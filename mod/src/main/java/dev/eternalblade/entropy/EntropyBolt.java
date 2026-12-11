package dev.eternalblade.entropy;

import dev.eternalblade.registry.ModEntities;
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
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The Entropy Blaze's bolt: a violet orb that flies like a small fireball but doesn't burn anything. */
public class EntropyBolt extends AbstractHurtingProjectile {
    public static final float DAMAGE = 100.0F;
    private static final DustParticleOptions TRAIL = new DustParticleOptions(0xA664EC, 0.9F);

    public EntropyBolt(EntityType<? extends EntropyBolt> type, Level level) {
        super(type, level);
    }

    public EntropyBolt(Level level, LivingEntity shooter, Vec3 direction) {
        super(ModEntities.ENTROPY_BOLT.get(), shooter, direction, level);
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return super.canHitEntity(entity) && !(entity instanceof EntropyMonster && getOwner() instanceof EntropyMonster);
    }

    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        if (level() instanceof ServerLevel level) {
            Entity target = hitResult.getEntity();
            DamageSource source = damageSources().mobProjectile(this, getOwner() instanceof LivingEntity owner ? owner : null);
            if (target.hurtServer(level, source, DAMAGE)) {
                EnchantmentHelper.doPostAttackEffects(level, target, source);
            }
        }
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (level() instanceof ServerLevel level) {
            Vec3 at = hitResult.getLocation();
            level.sendParticles(TRAIL, at.x, at.y, at.z, 10, 0.2, 0.2, 0.2, 0.0);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, at.x, at.y, at.z, 6, 0.1, 0.1, 0.1, 0.1);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.HOSTILE, 1.0F, 0.6F);
            discard();
        }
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
