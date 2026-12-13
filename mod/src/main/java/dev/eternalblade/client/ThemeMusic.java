package dev.eternalblade.client;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.client.fold.FoldHud;
import dev.eternalblade.fold.Ada;
import dev.eternalblade.fold.Fold;
import dev.eternalblade.halcyon.Halcyon;
import dev.eternalblade.registry.ModSounds;
import dev.eternalblade.world.MiningDimension;
import net.minecraft.core.BlockPos;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.SelectMusicEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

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
 * "Cracked Violet Stone", over and over with no gap, and "Part 2" once the crystals have lit again at half its body;
 * once the bar goes, or the player leaves the Fold, the fight's music stops rather than playing on past the end, and
 * it's quiet for twenty seconds. Otherwise the Fold has its own, quieter music. From the moment Ada's cell opens, her
 * theme plays, through the walk home, until it ends or the ending's song takes over.
 * <p>
 * The mining dimension has a track of its own, "Mining", in place of vanilla's. In the overworld, the pack's own
 * tracks join vanilla's game music: when one song ends, the next is the pack's {@link #MIX} of the time, picked for
 * where the player is: "Underground" deep below the sky, "Night" after dark, "Day" otherwise. They come as far apart as
 * vanilla's and never cut one off. Everywhere else in a world, vanilla's game music plays as before.
 */
@EventBusSubscriber(modid = EternalBlade.MODID, value = Dist.CLIENT)
public final class ThemeMusic {
    /** Like vanilla's menu music: it comes back a few seconds to half a minute after it ends. */
    public static final Music THEME = new Music(ModSounds.THEME, 20, 600, true);
    /** Halcyon's: one to five minutes between plays, and it replaces whatever was playing when you arrive. */
    public static final Music HALCYON = new Music(ModSounds.HALCYON, 1200, 6000, true);
    /** The fight's: again as soon as it ends, as vanilla's dragon fight music is, for as long as the fight lasts. */
    public static final Music ENTROPY = new Music(ModSounds.ENTROPY, 0, 0, true);

    /** The fight's second half, once the crystals have lit again: straight in, cutting off the first. */
    public static final Music ENTROPY2 = new Music(ModSounds.ENTROPY2, 0, 0, true);
    /** The Fold outside the fight: half a minute to two between plays. */
    public static final Music FOLD = new Music(ModSounds.FOLD, 600, 2400, true);
    /** Ada's, from the moment her cell opens. */
    public static final Music ADA = new Music(ModSounds.ADA, 0, 0, true);
    /** How long it's quiet after the fight's music stops. */
    private static final long AFTER_FIGHT_MS = 20_000L;
    private static long quietUntil;
    /** The mining dimension's: a minute to three between plays. */
    public static final Music MINING = new Music(ModSounds.MINING, 1200, 3600, true);
    /** The overworld's own, as far apart as vanilla's game music (10 to 20 minutes) and never cutting a song off. */
    public static final Music DAY = new Music(ModSounds.DAY, 12000, 24000, false);
    public static final Music NIGHT = new Music(ModSounds.NIGHT, 12000, 24000, false);
    public static final Music UNDERGROUND = new Music(ModSounds.UNDERGROUND, 12000, 24000, false);
    /** How many of the overworld's songs are the pack's own. */
    private static final float MIX = 0.4F;
    /** How far below sea level "Underground" starts, where the sky can't be seen. */
    private static final int UNDERGROUND_DEPTH = 8;

    private static final RandomSource RANDOM = RandomSource.create();
    /** Whether the song after this gap has been decided, and whether it's to be one of the pack's. */
    private static boolean rolled, ours;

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
        boolean inFold = Fold.is(minecraft.level);
        if (inFold && minecraft.gui.getBossOverlay().shouldPlayMusic()) {
            event.setMusic(FoldHud.secondHalf() ? ENTROPY2 : ENTROPY);
            return;
        }
        if (playing(event, ModSounds.ENTROPY) || playing(event, ModSounds.ENTROPY2)) {
            // The fight is over, or the player is out of it (dead and home, say): quiet for a while, then the usual.
            event.setMusic(null);
            quietUntil = Util.getMillis() + AFTER_FIGHT_MS;
            return;
        }
        if (Util.getMillis() < quietUntil) {
            event.setMusic(null);
            return;
        }
        if (playing(event, ModSounds.ADA) || inFold && adaAwake(minecraft)) {
            // Hers plays on to its end, home too, unless the ending's song takes over first.
            event.setMusic(ADA);
            return;
        }
        if (inFold) {
            event.setMusic(FOLD);
            return;
        }
        if (minecraft.level.dimension() == Halcyon.HALCYON && !minecraft.player.isUnderWater()) {
            event.setMusic(HALCYON);
            return;
        }
        if (minecraft.level.dimension() == MiningDimension.MINING) {
            event.setMusic(MINING);
            return;
        }
        if (minecraft.level.dimension() == Level.OVERWORLD && !minecraft.player.isUnderWater()) {
            // Decided once a song ends, for the one after the gap; while a song plays, it plays on.
            if (event.getPlayingMusic() != null) {
                rolled = false;
                return;
            }
            if (!rolled) {
                rolled = true;
                ours = RANDOM.nextFloat() < MIX;
            }
            if (ours) event.setMusic(overworld(minecraft));
        }
    }

    private static boolean playing(SelectMusicEvent event, DeferredHolder<?, ?> sound) {
        return event.getPlayingMusic() != null && event.getPlayingMusic().getIdentifier().equals(sound.getId());
    }

    /** Whether Ada is out of stasis here: her cell has opened and she's waking, talking or on her way out. */
    private static boolean adaAwake(Minecraft minecraft) {
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof Ada ada && ada.phase() != Ada.ASLEEP) return true;
        }
        return false;
    }

    /** The pack's overworld track for where the player is now. */
    private static Music overworld(Minecraft minecraft) {
        BlockPos pos = minecraft.player.blockPosition();
        if (pos.getY() < minecraft.level.getSeaLevel() - UNDERGROUND_DEPTH && !minecraft.level.canSeeSky(pos)) return UNDERGROUND;
        return minecraft.level.isDarkOutside() ? NIGHT : DAY;
    }
}
