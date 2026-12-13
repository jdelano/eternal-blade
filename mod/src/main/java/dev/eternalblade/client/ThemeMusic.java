package dev.eternalblade.client;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.fold.Fold;
import dev.eternalblade.halcyon.Halcyon;
import dev.eternalblade.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.SelectMusicEvent;

/**
 * The pack's music. Its main theme, "Blocks at Dusk", plays in place of vanilla's menu music: on the title screen and
 * every other screen shown with no world loaded (the world list, options, the loading screens). The legend's telling
 * ({@link IntroScreen}) plays it too, and the ending ({@link dev.eternalblade.client.fold.EndingScreen}) its fullest
 * form, "The Final Homecoming": each from the top, as a {@link ScreenSong}, with no other music under it or for a
 * minute after.
 * <p>
 * In Halcyon, its own tune, "Islands at Dusk", takes the place of vanilla's game music: it takes over within half a
 * minute of arriving, as the End's music does, and comes back a minute or few after it ends (the player's Music
 * Frequency setting has its say). Underwater, vanilla's underwater music still plays.
 * <p>
 * In the Fold, while Entropy's bar is up (it asks for boss music, as the Ender Dragon's does), the fight has its own,
 * "Cracked Violet Stone", over and over with no gap; once the bar goes, or the player leaves the Fold, the fight's music
 * stops rather than playing on past the end. Everywhere else in a world, vanilla's game music plays as before.
 */
@EventBusSubscriber(modid = EternalBlade.MODID, value = Dist.CLIENT)
public final class ThemeMusic {
    /** Like vanilla's menu music: it comes back a few seconds to half a minute after it ends. */
    public static final Music THEME = new Music(ModSounds.THEME, 20, 600, true);
    /** Halcyon's: one to five minutes between plays, and it replaces whatever was playing when you arrive. */
    public static final Music HALCYON = new Music(ModSounds.HALCYON, 1200, 6000, true);
    /** The fight's: again as soon as it ends, as vanilla's dragon fight music is, for as long as the fight lasts. */
    public static final Music ENTROPY = new Music(ModSounds.ENTROPY, 0, 0, true);

    private ThemeMusic() {}

    @SubscribeEvent
    public static void onSelectMusic(SelectMusicEvent event) {
        Music music = event.getMusic();
        if (music == Musics.MENU) {
            event.setMusic(THEME);
            return;
        }
        if (ScreenSong.holdsMusic()) {
            event.setMusic(null);
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) return;
        if (minecraft.screen != null && minecraft.screen.getBackgroundMusic() != null) return;
        if (Fold.is(minecraft.level) && minecraft.gui.getBossOverlay().shouldPlayMusic()) {
            event.setMusic(ENTROPY);
            return;
        }
        if (event.getPlayingMusic() != null && event.getPlayingMusic().getIdentifier().equals(ModSounds.ENTROPY.getId())) {
            // The fight is over, or the player is out of it (dead and home, say): no music for a moment, then the usual.
            event.setMusic(null);
            return;
        }
        if (minecraft.level.dimension() == Halcyon.HALCYON && !minecraft.player.isUnderWater()) {
            event.setMusic(HALCYON);
        }
    }
}
