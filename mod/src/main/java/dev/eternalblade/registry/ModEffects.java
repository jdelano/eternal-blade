package dev.eternalblade.registry;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.entropy.Paralysis;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, EternalBlade.MODID);

    public static final DeferredHolder<MobEffect, Paralysis> PARALYSIS = EFFECTS.register("paralysis", Paralysis::new);

    private ModEffects() {}
}
