package dev.eternalblade.entropy;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.registry.ModEffects;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import org.jspecify.annotations.Nullable;

/**
 * Grounded: Entropy holds everyone fighting it to the ground while one of its great attacks lasts ({@link GreatAttack}),
 * so what sweeps the ground can't just be flown over (John's call). It takes away creative flight, whatever gives it;
 * the jetpacks and elytra give out too ({@code mixin.compat.ironjetpacks.JetpackUtilsMixin}, {@code
 * mixin.compat.mekanism.CommonJetpackMixin} and {@code ClientJetpackMixin}, {@code mixin.entity.PlayerGlideMixin}).
 * Players in creative mode fly as ever.
 *
 * <p>No one is hurt by the fall it causes ({@link #cushion}).
 */
public class Grounding extends MobEffect {
    /** Players who come down unhurt, each until a game time. Not saved. */
    private static final Map<UUID, Long> CUSHIONED = new HashMap<>();
    private static final int LONGEST = 1200;

    public Grounding() {
        super(MobEffectCategory.HARMFUL, 0x9C8BB8);
        // Taking away all of a yes-or-no attribute forces it off, however many things turn it on.
        addAttributeModifier(NeoForgeMod.CREATIVE_FLIGHT, EternalBlade.id("grounded"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    public static boolean holds(@Nullable Entity entity) {
        return entity instanceof LivingEntity living && living.hasEffect(ModEffects.GROUNDED);
    }

    /** No fall hurts {@code player} for {@code ticks}, or longer if they already have longer. */
    static void cushion(Player player, int ticks) {
        long now = player.level().getGameTime();
        // One further off than any cushion lasts is left from another world, whose clock was ahead of this one's.
        CUSHIONED.merge(player.getUUID(), now + ticks, (had, until) -> had > now + LONGEST ? until : Math.max(had, until));
    }

    /** The fall that's coming is meant to hurt: the Shockwave has thrown them, without the Relic that stops it. */
    static void uncushion(Entity victim) {
        CUSHIONED.remove(victim.getUUID());
    }

    /**
     * How far {@code entity}'s feet are over the ground, looking {@code reach} blocks down; {@code reach} if there's none.
     * The level's height map won't do: in the Fold its top is the arena's ceiling of barriers, over everyone's head.
     */
    public static double heightOver(Level level, Entity entity, double reach) {
        if (entity.onGround()) return 0.0;
        Vec3 feet = entity.position();
        BlockHitResult hit = level.clip(new ClipContext(feet, feet.subtract(0.0, reach, 0.0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
        return hit.getType() == HitResult.Type.MISS ? reach : feet.y - hit.getLocation().y;
    }

    @EventBusSubscriber(modid = EternalBlade.MODID)
    public static final class Events {
        private Events() {}

        @SubscribeEvent
        public static void onFall(LivingFallEvent event) {
            if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) return;
            Long until = CUSHIONED.get(player.getUUID());
            if (until == null) return;
            if (player.level().getGameTime() <= until) event.setCanceled(true);
            else CUSHIONED.remove(player.getUUID());
        }
    }
}
