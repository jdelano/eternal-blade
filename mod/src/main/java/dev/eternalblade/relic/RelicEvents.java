package dev.eternalblade.relic;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import top.theillusivec4.curios.api.CuriosApi;

/** The Relic perks that work through game events rather than a worn item's tick. */
public final class RelicEvents {
    /** The Last Breath Locket saves its wearer at most once in this many ticks (10 minutes). */
    public static final int LOCKET_COOLDOWN = 10 * 60 * 20;
    private static final String LOCKET_READY = "eternalblade:locket_ready";

    private RelicEvents() {}

    public static void register(IEventBus bus) {
        bus.addListener(RelicEvents::onIncomingDamage);
        bus.addListener(RelicEvents::onEffectApplicable);
        bus.addListener(RelicEvents::onBreathe);
        bus.addListener(RelicEvents::onDeath);
        bus.addListener(RelicEvents::onGameEvent);
    }

    /** Damage types in a worn Relic's {@code relic_immune} tag do nothing. */
    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        var curios = CuriosApi.getCuriosInventoryOrNull(event.getEntity());
        if (curios == null) return;
        for (Relic relic : Relic.values()) {
            if (event.getSource().is(relic.immuneTo()) && curios.isEquipped(relic.item())) {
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

    /** The Astrolabe breathes water; the Starbreath Regulator breathes without air at all. */
    private static void onBreathe(LivingBreatheEvent event) {
        if (event.canBreathe()) return;
        LivingEntity entity = event.getEntity();
        if (Relics.isWearing(entity, Relic.STARBREATH_REGULATOR)
                || (entity.isEyeInFluid(FluidTags.WATER) && Relics.isWearing(entity, Relic.TIDEWALKERS_ASTROLABE))) {
            event.setCanBreathe(true);
        }
    }

    /** The Last Breath Locket: once every 10 minutes, a killing blow leaves its wearer on one heart instead. */
    private static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        // Like a Totem of Undying, it can't save anyone from /kill or the void.
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        if (!Relics.isWearing(player, Relic.LAST_BREATH_LOCKET)) return;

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

    /** The Lumen Lens: sculk can't hear its wearer, because the vibrations they make never happen. */
    private static void onGameEvent(VanillaGameEvent event) {
        if (event.getCause() instanceof LivingEntity entity && Relics.isWearing(entity, Relic.LUMEN_LENS)) {
            event.setCanceled(true);
        }
    }
}
