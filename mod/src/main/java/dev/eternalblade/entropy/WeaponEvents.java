package dev.eternalblade.entropy;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.registry.ModEffects;
import dev.eternalblade.relic.Relic;
import dev.eternalblade.relic.Relics;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingUseTotemEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

/** What Entropy's weapons do beyond their effects' ticks (see {@link EntropyWeapon} and {@link WeaponEffect}). */
@EventBusSubscriber(modid = EternalBlade.MODID)
public final class WeaponEvents {
    private WeaponEvents() {}

    /** The Flood leaves no air to breathe, water breathing or not. */
    @SubscribeEvent
    public static void onBreathe(LivingBreatheEvent event) {
        if (event.getEntity().hasEffect(ModEffects.FLOOD)) event.setCanBreathe(false);
    }

    /**
     * Nothing takes a weapon's effect off (milk, a totem, a command) but the Relic that counters it: put it on, and it
     * clears the effect (RelicItem#keepPerk). Otherwise it runs its course.
     */
    @SubscribeEvent
    public static void onRemove(MobEffectEvent.Remove event) {
        var effect = event.getEffectInstance();
        if (effect == null || !(effect.getEffect().value() instanceof WeaponEffect)) return;
        for (Relic relic : Relic.values()) {
            if (effect.getEffect().is(relic.blocks()) && Relics.isWearing(event.getEntity(), relic)) return;
        }
        event.setCanceled(true);
    }

    /**
     * A Totem of Undying can't stand in for the Last Breath Locket against the Verdict: its holder dies as anyone would, which
     * takes {@code mixin.entity.LivingEntityTotemMixin} too.
     */
    @SubscribeEvent
    public static void onTotem(LivingUseTotemEvent event) {
        if (event.getSource().is(EntropyWeapon.VERDICT_DAMAGE)) event.setCanceled(true);
    }
}
