package dev.eternalblade.entropy;

import dev.eternalblade.EternalBlade;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

/**
 * The lasting harm of one of Entropy's weapons ({@link EntropyWeapon}). Only the Relic that counters it keeps it off
 * (its {@code relic_blocks} tag), and once it's on nothing takes it off: milk doesn't (WeaponEvents), and it runs its
 * course. The Shockwave and the Verdict strike at once and leave no effect behind.
 */
public class WeaponEffect extends MobEffect {
    /** Ticks between gusts, and between lightning strikes, in the Tempest. */
    public static final int GUST_EVERY = 40, LIGHTNING_EVERY = 60;
    private final int interval;
    private final Tick tick;

    @FunctionalInterface
    public interface Tick {
        void apply(ServerLevel level, LivingEntity entity, int amplifier);
    }

    private WeaponEffect(int color, ParticleOptions particle, int interval, Tick tick) {
        super(MobEffectCategory.HARMFUL, color, particle);
        this.interval = interval;
        this.tick = tick;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int tickCount, int amplifier) {
        return interval > 0 && tickCount % interval == 0;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        tick.apply(level, entity, amplifier);
        return true;
    }

    /** The Flood: the Fold pours in. No air (WeaponEvents), so it drowns; it mines and moves as if under water. */
    public static MobEffect flood() {
        return new WeaponEffect(EntropyWeapon.FLOOD.color(), ParticleTypes.FALLING_WATER, 0, (level, entity, amplifier) -> {})
            .addAttributeModifier(Attributes.BLOCK_BREAK_SPEED, EternalBlade.id("flood"), -0.8, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(Attributes.MOVEMENT_SPEED, EternalBlade.id("flood"), -0.25, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    /** The Blight: rot for flesh and armor. Armor and toughness halved (the heaviest armor loses most), and 2 a second. */
    public static MobEffect blight() {
        return new WeaponEffect(EntropyWeapon.BLIGHT.color(), ParticleTypes.MYCELIUM, 20, hurts(EntropyWeapon.BLIGHT_DAMAGE, 2.0F))
            .addAttributeModifier(Attributes.ARMOR, EternalBlade.id("blight"), -0.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(Attributes.ARMOR_TOUGHNESS, EternalBlade.id("blight"), -0.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    /** The Inferno: 4 a second from a fire that isn't fire, so no potion puts it out; it keeps its victim burning. */
    public static MobEffect inferno() {
        return new WeaponEffect(EntropyWeapon.INFERNO.color(), ParticleTypes.FLAME, 20, (level, entity, amplifier) -> {
            entity.hurtServer(level, level.damageSources().source(EntropyWeapon.INFERNO_DAMAGE), 4.0F);
            if (entity.getRemainingFireTicks() < 40) entity.igniteForTicks(40);
        });
    }

    /** The Fallout: poison and withering kept up the whole time, so milk can't clear them. */
    public static MobEffect fallout() {
        return new WeaponEffect(EntropyWeapon.FALLOUT.color(), ParticleTypes.WHITE_ASH, 20, (level, entity, amplifier) -> {
            entity.addEffect(new MobEffectInstance(MobEffects.POISON, 40, 2));
            entity.addEffect(new MobEffectInstance(MobEffects.WITHER, 40, 2));
        });
    }

    /** The Tempest: a gust throws its victim every two seconds, and lightning strikes it every three. */
    public static MobEffect tempest() {
        return new WeaponEffect(EntropyWeapon.TEMPEST.color(), ParticleTypes.CLOUD, 1, (level, entity, amplifier) -> {
            if (entity.tickCount % GUST_EVERY == 0) {
                float yaw = entity.getRandom().nextFloat() * 360.0F;
                Vec3 gust = Vec3.directionFromRotation(0.0F, yaw).scale(1.3).add(0.0, 0.45, 0.0);
                entity.setDeltaMovement(entity.getKnownMovement().scale(0.3).add(gust));
                entity.hurtMarked = true;
            }
            if (entity.tickCount % LIGHTNING_EVERY == 0) {
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
                if (bolt != null) {
                    // For show: it sets nothing alight. The strike is dealt here, as lightning, which the Anchor stops.
                    bolt.snapTo(entity.position());
                    bolt.setVisualOnly(true);
                    level.addFreshEntity(bolt);
                }
                entity.hurtServer(level, level.damageSources().lightningBolt(), 6.0F);
            }
        });
    }

    /**
     * The Siphon: it drinks 3 a second. It never reaches the Eternal Armor's shield: the shield guards only a player
     * in the full set, whose Crown carries the Dynamo Heart's perk, and that stops the Siphon.
     */
    public static MobEffect siphon() {
        return new WeaponEffect(EntropyWeapon.SIPHON.color(), ParticleTypes.SCRAPE, 20, hurts(EntropyWeapon.SIPHON_DAMAGE, 3.0F));
    }

    /** The Blackout: blindness and darkness kept up the whole time. */
    public static MobEffect blackout() {
        return new WeaponEffect(EntropyWeapon.BLACKOUT.color(), ParticleTypes.SQUID_INK, 20, (level, entity, amplifier) -> {
            entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0));
            entity.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
        });
    }

    private static Tick hurts(ResourceKey<DamageType> type, float damage) {
        return (level, entity, amplifier) -> entity.hurtServer(level, level.damageSources().source(type), damage);
    }
}
