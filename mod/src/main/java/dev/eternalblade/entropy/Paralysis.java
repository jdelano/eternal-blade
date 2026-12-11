package dev.eternalblade.entropy;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.registry.ModEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Paralysis, from the Resonator's arc: while it lasts nothing moves, jumps, flies, attacks, mines or uses an item.
 *
 * <p>Its modifiers take away walking, jumping and flying speed. A player's own movement is worked out by their game,
 * so {@code client.entropy.ParalysisClient} also drops their movement keys and their attack and use clicks; this
 * class refuses on the server what a player's attacks, clicks and mining would do anyway.
 */
public class Paralysis extends MobEffect {
    public Paralysis() {
        super(MobEffectCategory.HARMFUL, 0x7E6BFF, ParticleTypes.ELECTRIC_SPARK);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, EternalBlade.id("paralysis"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(Attributes.FLYING_SPEED, EternalBlade.id("paralysis"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(Attributes.JUMP_STRENGTH, EternalBlade.id("paralysis"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    public static boolean isParalyzed(Entity entity) {
        return entity instanceof LivingEntity living && living.hasEffect(ModEffects.PARALYSIS);
    }

    @EventBusSubscriber(modid = EternalBlade.MODID)
    public static final class Events {
        private Events() {}

        /** A paralyzed creature's blows land on nothing; its arrows and bolts already in flight still fly. */
        @SubscribeEvent
        public static void onIncomingDamage(LivingIncomingDamageEvent event) {
            Entity attacker = event.getSource().getDirectEntity();
            if (attacker == event.getSource().getEntity() && isParalyzed(attacker)) event.setCanceled(true);
        }

        @SubscribeEvent
        public static void onAttack(AttackEntityEvent event) {
            if (isParalyzed(event.getEntity())) event.setCanceled(true);
        }

        @SubscribeEvent
        public static void onUseItem(PlayerInteractEvent.RightClickItem event) {
            if (isParalyzed(event.getEntity())) event.setCanceled(true);
        }

        @SubscribeEvent
        public static void onUseBlock(PlayerInteractEvent.RightClickBlock event) {
            if (isParalyzed(event.getEntity())) event.setCanceled(true);
        }

        @SubscribeEvent
        public static void onHitBlock(PlayerInteractEvent.LeftClickBlock event) {
            if (isParalyzed(event.getEntity())) event.setCanceled(true);
        }

        @SubscribeEvent
        public static void onUseEntity(PlayerInteractEvent.EntityInteract event) {
            if (isParalyzed(event.getEntity())) event.setCanceled(true);
        }

        @SubscribeEvent
        public static void onUseEntityAt(PlayerInteractEvent.EntityInteractSpecific event) {
            if (isParalyzed(event.getEntity())) event.setCanceled(true);
        }

        @SubscribeEvent
        public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
            if (isParalyzed(event.getEntity())) event.setCanceled(true);
        }
    }
}
