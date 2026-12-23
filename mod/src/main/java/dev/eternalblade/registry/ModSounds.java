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

    /** The sting when a Meridian journal (or the Forge's plans) is first found (sounds/music/journal.ogg). See story.Stings. */
    public static final DeferredHolder<SoundEvent, SoundEvent> JOURNAL_FOUND = SOUNDS.register("music.journal_found",
            () -> SoundEvent.createVariableRangeEvent(EternalBlade.id("music.journal_found")));
    /** The overworld's own tracks, mixed in with vanilla's game music (sounds/music/day, night and underground.ogg). */
    public static final DeferredHolder<SoundEvent, SoundEvent> DAY = SOUNDS.register("music.day",
            () -> SoundEvent.createVariableRangeEvent(EternalBlade.id("music.day")));
    public static final DeferredHolder<SoundEvent, SoundEvent> NIGHT = SOUNDS.register("music.night",
            () -> SoundEvent.createVariableRangeEvent(EternalBlade.id("music.night")));
    public static final DeferredHolder<SoundEvent, SoundEvent> UNDERGROUND = SOUNDS.register("music.underground",
            () -> SoundEvent.createVariableRangeEvent(EternalBlade.id("music.underground")));
    /** The mining dimension's track (sounds/music/mining.ogg). See client.ThemeMusic. */
    public static final DeferredHolder<SoundEvent, SoundEvent> MINING = SOUNDS.register("music.mining",
            () -> SoundEvent.createVariableRangeEvent(EternalBlade.id("music.mining")));

    /** The stings when a Relic is made and when the Eternal Forge finishes the Eternal Blade. See story.Stings. */
    public static final DeferredHolder<SoundEvent, SoundEvent> RELIC_MADE = SOUNDS.register("music.relic_made",
            () -> SoundEvent.createVariableRangeEvent(EternalBlade.id("music.relic_made")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BLADE_FORGED = SOUNDS.register("music.blade_forged",
            () -> SoundEvent.createVariableRangeEvent(EternalBlade.id("music.blade_forged")));
    /** The fight's second half, "Cracked Violet Stone, Part 2"; the Fold outside the fight; Ada's theme. See client.ThemeMusic. */
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTROPY2 = SOUNDS.register("music.entropy2",
            () -> SoundEvent.createVariableRangeEvent(EternalBlade.id("music.entropy2")));
    public static final DeferredHolder<SoundEvent, SoundEvent> FOLD = SOUNDS.register("music.fold",
            () -> SoundEvent.createVariableRangeEvent(EternalBlade.id("music.fold")));
    public static final DeferredHolder<SoundEvent, SoundEvent> ADA = SOUNDS.register("music.ada",
            () -> SoundEvent.createVariableRangeEvent(EternalBlade.id("music.ada")));

    /** The Breach while its crack is held open, the Maelstrom while its heart beats, Dov Arkell's Archive. See story.MusicPlaces. */
    public static final DeferredHolder<SoundEvent, SoundEvent> BREACH = SOUNDS.register("music.breach",
            () -> SoundEvent.createVariableRangeEvent(EternalBlade.id("music.breach")));
    public static final DeferredHolder<SoundEvent, SoundEvent> MAELSTROM = SOUNDS.register("music.maelstrom",
            () -> SoundEvent.createVariableRangeEvent(EternalBlade.id("music.maelstrom")));
    public static final DeferredHolder<SoundEvent, SoundEvent> ARCHIVE = SOUNDS.register("music.archive",
            () -> SoundEvent.createVariableRangeEvent(EternalBlade.id("music.archive")));

    /** A hit on the Eternal Armor's shield (sounds/shield_hit1 to 4.ogg, from tools/gen/sounds.py). See armor.EternalShield. */
    public static final DeferredHolder<SoundEvent, SoundEvent> SHIELD_HIT = SOUNDS.register("shield.hit",
            () -> SoundEvent.createVariableRangeEvent(EternalBlade.id("shield.hit")));

    private ModSounds() {}
}
