package dev.eternalblade.registry;

import dev.eternalblade.EternalBlade;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The companion mod's sounds; assets/eternalblade/sounds.json says which files each plays. */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, EternalBlade.MODID);

    /** The main theme, "Blocks at Dusk" (sounds/music/theme.ogg, from tools/gen/music.py). See client.ThemeMusic. */
    public static final DeferredHolder<SoundEvent, SoundEvent> THEME = SOUNDS.register("music.theme",
            () -> SoundEvent.createVariableRangeEvent(EternalBlade.id("music.theme")));
    /** Halcyon's tune, "Islands at Dusk" (sounds/music/halcyon.ogg). See client.ThemeMusic. */
    public static final DeferredHolder<SoundEvent, SoundEvent> HALCYON = SOUNDS.register("music.halcyon",
            () -> SoundEvent.createVariableRangeEvent(EternalBlade.id("music.halcyon")));
    /** The fight with Entropy, "Cracked Violet Stone" (sounds/music/entropy.ogg). See client.ThemeMusic. */
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTROPY = SOUNDS.register("music.entropy",
            () -> SoundEvent.createVariableRangeEvent(EternalBlade.id("music.entropy")));
    /** The ending, "The Final Homecoming" (sounds/music/ending.ogg). See client.ThemeMusic. */
    public static final DeferredHolder<SoundEvent, SoundEvent> ENDING = SOUNDS.register("music.ending",
            () -> SoundEvent.createVariableRangeEvent(EternalBlade.id("music.ending")));
    /** The sting when a vault is first unsealed (sounds/music/vault.ogg). See block.VaultDoorBlock. */
    public static final DeferredHolder<SoundEvent, SoundEvent> VAULT_UNSEALED = SOUNDS.register("music.vault_unsealed",
            () -> SoundEvent.createVariableRangeEvent(EternalBlade.id("music.vault_unsealed")));

    private ModSounds() {}
}
