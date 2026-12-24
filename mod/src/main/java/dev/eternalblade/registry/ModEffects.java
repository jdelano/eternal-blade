package dev.eternalblade.registry;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.entropy.Grounding;
import dev.eternalblade.entropy.Paralysis;
import dev.eternalblade.entropy.WeaponEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, EternalBlade.MODID);

    public static final DeferredHolder<MobEffect, Paralysis> PARALYSIS = EFFECTS.register("paralysis", Paralysis::new);
    // Entropy's weapons (entropy/EntropyWeapon): what each leaves behind, which only its Relic keeps off.
    public static final DeferredHolder<MobEffect, MobEffect> FLOOD = EFFECTS.register("flood", WeaponEffect::flood);
    public static final DeferredHolder<MobEffect, MobEffect> BLIGHT = EFFECTS.register("blight", WeaponEffect::blight);
    public static final DeferredHolder<MobEffect, MobEffect> INFERNO = EFFECTS.register("inferno", WeaponEffect::inferno);
    public static final DeferredHolder<MobEffect, MobEffect> FALLOUT = EFFECTS.register("fallout", WeaponEffect::fallout);
    public static final DeferredHolder<MobEffect, MobEffect> TEMPEST = EFFECTS.register("tempest", WeaponEffect::tempest);
    public static final DeferredHolder<MobEffect, MobEffect> SIPHON = EFFECTS.register("siphon", WeaponEffect::siphon);
    public static final DeferredHolder<MobEffect, MobEffect> BLACKOUT = EFFECTS.register("blackout", WeaponEffect::blackout);

    // What its great attacks do to everyone, Relics or not (entropy/GreatAttack): no flying, and, in the Siphon, a shield that
    // doesn't refill (power/DynamoHeart).
    public static final DeferredHolder<MobEffect, Grounding> GROUNDED = EFFECTS.register("grounded", Grounding::new);
    public static final DeferredHolder<MobEffect, MobEffect> DRAINED = EFFECTS.register("drained",
            () -> new MobEffect(MobEffectCategory.HARMFUL, 0xE8C040) {});

    private ModEffects() {}
}
