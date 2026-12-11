package dev.eternalblade.relic;

import dev.eternalblade.entropy.EntropyWeapon;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** The Relic perks that work through game events rather than a worn item's tick. */
public final class RelicEvents {
    /** The Last Breath Locket saves its wearer at most once in this many ticks (10 minutes). */
    public static final int LOCKET_COOLDOWN = 10 * 60 * 20;
    private static final String LOCKET_READY = "eternalblade:locket_ready";
    /** The tag Storms puts on the lightning bolts its storms throw. */
    private static final String STORM_LIGHTNING = "storms.storm_lightning";
    /** How much slower Minecraft mines off the ground ({@code Player.getDestroySpeed}). */
    private static final float AIRBORNE_PENALTY = 5.0F;

    private RelicEvents() {}

    public static void register(IEventBus bus) {
        bus.addListener(RelicEvents::onIncomingDamage);
        bus.addListener(RelicEvents::onEffectApplicable);
        bus.addListener(RelicEvents::onBreathe);
        bus.addListener(RelicEvents::onDeath);
        bus.addListener(RelicEvents::onGameEvent);
        bus.addListener(RelicEvents::onStruckByLightning);
        bus.addListener(RelicEvents::onBreakSpeed);
    }

    /** Damage types in a worn Relic's {@code relic_immune} tag do nothing. */
    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        for (Relic relic : Relic.values()) {
            if (event.getSource().is(relic.immuneTo()) && Relics.isWearing(event.getEntity(), relic)) {
                event.setCanceled(true);
                return;
            }
        }
    }

    /** Effects in a worn Relic's {@code relic_blocks} tag can't be applied. */
    private static void onEffectApplicable(MobEffectEvent.Applicable event) {
        var effect = event.getEffectInstance().getEffect();
        for (Relic relic : Relic.values()) {
            if (effect.is(relic.blocks()) && Relics.isWearing(event.getEntity(), relic)) {
                event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
                return;
            }
        }
    }

    /** The Astrolabe breathes water. */
    private static void onBreathe(LivingBreatheEvent event) {
        if (event.canBreathe()) return;
        LivingEntity entity = event.getEntity();
        if (entity.isEyeInFluid(FluidTags.WATER) && Relics.isWearing(entity, Relic.TIDEWALKERS_ASTROLABE)) {
            event.setCanBreathe(true);
        }
    }

    /**
     * The Last Breath Locket: once every 10 minutes, a killing blow leaves its wearer on one heart instead. Entropy's
     * Verdict is the blow it was made for: that one it always answers, whatever its cooldown and without spending it,
     * and it brings its wearer back as a Totem of Undying does.
     */
    private static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        // Like a Totem of Undying, it can't save anyone from /kill or the void.
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        if (!Relics.isWearing(player, Relic.LAST_BREATH_LOCKET)) return;
        if (event.getSource().is(EntropyWeapon.VERDICT_DAMAGE)) {
            event.setCanceled(true);
            player.setHealth(2.0f);
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
            player.level().playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0f, 1.0f);
            player.level().sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1.0, player.getZ(), 60, 0.4, 0.8, 0.4, 0.4);
            player.sendOverlayMessage(Component.translatable("message.eternalblade.locket_verdict"));
            return;
        }

        var data = player.getPersistentData();
        long now = player.level().getGameTime();
        if (now < data.getLongOr(LOCKET_READY, 0)) return;

        event.setCanceled(true);
        player.setHealth(2.0f);
        data.putLong(LOCKET_READY, now + LOCKET_COOLDOWN);
        player.getCooldowns().addCooldown(new ItemStack(Relic.LAST_BREATH_LOCKET.item()), LOCKET_COOLDOWN);
        player.level().playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0f, 1.2f);
        player.level().sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1.0, player.getZ(), 40, 0.4, 0.8, 0.4, 0.3);
        player.sendOverlayMessage(Component.translatable("message.eternalblade.locket_saved"));
    }

    /**
     * The Skyward Gyroscope: its wearer mines as fast off the ground (flying, jumping, falling, floating) as on it.
     * Minecraft otherwise mines at a fifth of the speed, which would make building and mining in flight a chore. This
     * runs on both sides, as the speed has to agree between them.
     */
    private static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        if (!player.onGround() && Relics.isWearing(player, Relic.SKYWARD_GYROSCOPE)) {
            event.setNewSpeed(event.getNewSpeed() * AIRBORNE_PENALTY);
        }
    }

    /**
     * The Stormeye Anchor: a storm's lightning can't strike its wearer at all. Its damage is already in the Anchor's
     * {@code relic_immune} tag, but a strike also sets its target alight; cancelling it stops both. Storms marks its
     * own bolts with this tag (Storms 1.11.0); a Weather Controller's, a trident's or a summoned bolt still strikes.
     */
    private static void onStruckByLightning(EntityStruckByLightningEvent event) {
        if (event.getLightning().entityTags().contains(STORM_LIGHTNING) && event.getEntity() instanceof LivingEntity entity
                && Relics.isWearing(entity, Relic.STORMEYE_ANCHOR)) {
            event.setCanceled(true);
        }
    }

    /** The Lumen Lens: sculk can't hear its wearer, because the vibrations they make never happen. */
    private static void onGameEvent(VanillaGameEvent event) {
        if (event.getCause() instanceof LivingEntity entity && Relics.isWearing(entity, Relic.LUMEN_LENS)) {
            event.setCanceled(true);
        }
    }
}
