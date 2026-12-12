package dev.eternalblade.registry;

import dev.eternalblade.EternalBlade;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The companion mod's sounds; assets/eternalblade/sounds.json says which files each plays. */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, EternalBlade.MODID);

    /** The main theme, "The Eternal Blade" (sounds/music/theme.ogg, from tools/gen/music.py). See client.ThemeMusic. */
    public static final DeferredHolder<SoundEvent, SoundEvent> THEME = SOUNDS.register("music.theme",
            () -> SoundEvent.createVariableRangeEvent(EternalBlade.id("music.theme")));

    private ModSounds() {}
}
