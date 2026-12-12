package dev.eternalblade.client;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.registry.ModSounds;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.SelectMusicEvent;

/**
 * The pack's main theme, "The Eternal Blade", in place of vanilla's menu music: on the title screen and every other
 * screen shown with no world loaded (the world list, options, the loading screens). The legend's telling
 * ({@link IntroScreen}) and the ending ({@link dev.eternalblade.client.fold.EndingScreen}) play it too. In a world,
 * vanilla's game music plays as before.
 */
@EventBusSubscriber(modid = EternalBlade.MODID, value = Dist.CLIENT)
public final class ThemeMusic {
    /** Like vanilla's menu music: it comes back a few seconds to half a minute after it ends. */
    public static final Music THEME = new Music(ModSounds.THEME, 20, 600, true);

    private ThemeMusic() {}

    @SubscribeEvent
    public static void onSelectMusic(SelectMusicEvent event) {
        if (event.getMusic() == Musics.MENU) event.setMusic(THEME);
    }
}
