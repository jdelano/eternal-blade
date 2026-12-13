package dev.eternalblade.client;

import dev.eternalblade.EternalBlade;
import dev.eternalblade.registry.ModSounds;
import dev.eternalblade.story.Intro;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * The telling: The Legend of the Meridian as title cards, the first time a player joins (story.Intro sends for it), and
 * again whenever they sneak and use the book. The legend's title on black, then each card's picture fading in and
 * slowly drawing closer, its line of the legend under it, and a sound to go with it.
 * <p>
 * The cards are {@code textures/gui/intro/<n>.png}, each with the lang entry {@code intro.eternalblade.<n>}, from 1 for
 * as long as there's a line; tools/gen/intro_art.py draws them, or puts paintings in their place. Each picture is fitted
 * to cover the screen, so any 16:9 one fits. Space, Enter or a click moves on a card; Escape ends it.
 * <p>
 * The pack's theme plays under it from the top ({@link ScreenSong}), and the telling keeps time to it: every card is
 * held longer in proportion, up to {@link #MAX_STRETCH} times its reading time, so the cards fill the song, and the last
 * picture (the pack's key art, title and all) stays up after its words have gone until the song ends.
 */
public class IntroScreen extends Screen {
    /** Ticks a card takes to fade in and out, and its words to follow it in. */
    private static final int FADE = 20, WORDS_AFTER = 14;
    /** How long a card stays: a base, and more for every letter of its line, so there's time to read it. */
    private static final int BASE = 50, LAST_EXTRA = 40;
    private static final float PER_LETTER = 1.1F;
    private static final int TITLE_LENGTH = 70, TEXT_WIDTH = 320, LINE = 11;
    /** How much closer a picture draws over its card. */
    private static final float DRIFT = 0.06F;
    /** How much longer a card may be held to fill the song, and how long the last picture should get to itself. */
    private static final float MAX_STRETCH = 1.6F;
    private static final int FINALE = 400;
    /** One sound as each card comes up, in order; the title's is the page turning. */
    private static final SoundEvent[] SOUNDS = {SoundEvents.AMETHYST_BLOCK_CHIME, SoundEvents.BEACON_ACTIVATE,
            SoundEvents.LIGHTNING_BOLT_THUNDER, SoundEvents.BEACON_DEACTIVATE, SoundEvents.RESPAWN_ANCHOR_SET_SPAWN,
            SoundEvents.BEACON_POWER_SELECT, SoundEvents.BELL_BLOCK};
    private static boolean pending, pendingFromServer;
    private static int readyFor;

    private record Card(Identifier picture, Component words, int length) {}

    /** The server asked for it: when it's over, the server hears so. */
    private final boolean fromServer;
    private final List<Card> cards = new ArrayList<>();
    private final ScreenSong song = new ScreenSong(ModSounds.THEME.get(), this);
    /** How much longer than its reading time each card is held, to fill the song. */
    private final float stretch;
    /** How long the last picture has stayed up past its words, waiting for the song to end. */
    private int held;
    /** -1 is the title. */
    private int card = -1;
    private int age;
    private List<FormattedCharSequence> lines = List.of();

    public IntroScreen(boolean fromServer) {
        super(Component.translatable("intro.eternalblade.title"));
        this.fromServer = fromServer;
        Language language = Language.getInstance();
        for (int n = 1; language.has("intro.eternalblade." + n); n++) {
            String words = language.getOrDefault("intro.eternalblade." + n);
            cards.add(new Card(EternalBlade.id("textures/gui/intro/" + n + ".png"), Component.literal(words),
                    BASE + Math.round(words.length() * PER_LETTER)));
        }
        int reading = TITLE_LENGTH + LAST_EXTRA + cards.stream().mapToInt(Card::length).sum();
        stretch = Mth.clamp((song.ticks() - FINALE) / (float) reading, 1.0F, MAX_STRETCH);
    }

    /** The server says it's time: it plays once the world has loaded in and nothing else is on the screen. */
    static void queue() {
        pending = true;
        pendingFromServer = true;
        readyFor = 0;
    }

    /** {@code /eternalblade legend}: the telling again, once the chat has closed. */
    static void replay() {
        pending = true;
        readyFor = 0;
    }

    static void tick(Minecraft minecraft) {
        if (!pending) return;
        boolean ready = minecraft.level != null && minecraft.player != null && minecraft.screen == null && minecraft.getOverlay() == null;
        readyFor = ready ? readyFor + 1 : 0;
        if (readyFor < (pendingFromServer ? 20 : 2)) return;
        minecraft.setScreen(new IntroScreen(pendingFromServer));
        pending = pendingFromServer = false;
    }

    @Override
    protected void init() {
        song.start();
        if (card >= 0) lines = font.split(cards.get(card).words(), Math.min(TEXT_WIDTH, width - 40));
        if (card == -1 && age == 0) sound(SoundEvents.BOOK_PAGE_TURN, 1.0F);
    }

    /** How long the current card's words stay up. */
    private int wordsLength() {
        if (card < 0) return Math.round(TITLE_LENGTH * stretch);
        return Math.round((cards.get(card).length() + (card == cards.size() - 1 ? LAST_EXTRA : 0)) * stretch);
    }

    /** How long the current card's picture stays up: the last one's, until the song has ended. */
    private int length() {
        return wordsLength() + (card == cards.size() - 1 ? held : 0);
    }

    private void next() {
        card++;
        age = 0;
        if (card >= cards.size()) {
            onClose();
            return;
        }
        lines = font.split(cards.get(card).words(), Math.min(TEXT_WIDTH, width - 40));
        if (card < SOUNDS.length) sound(SOUNDS[card], card == 2 ? 0.35F : 0.7F);
    }

    private void sound(SoundEvent sound, float volume) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.0F, volume));
    }

    @Override
    public void tick() {
        if (minecraft.isPaused()) {
            minecraft.getMusicManager().tick();
            minecraft.getSoundManager().tick(false);
        }
        if (card == cards.size() - 1 && song.isPlaying() && age >= length() - FADE - 1) held++;
        if (++age >= length()) next();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key == GLFW.GLFW_KEY_SPACE || key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER || key == GLFW.GLFW_KEY_RIGHT) {
            next();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        next();
        return true;
    }

    @Override
    public void onClose() {
        if (fromServer) ClientPacketDistributor.sendToServer(Intro.Done.INSTANCE);
        minecraft.setScreen(null);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        graphics.fill(0, 0, width, height, 0xFF000000);
    }

    /** How visible a card is, {@code t} ticks into it: fading in, then out at its end. */
    private float visibility(float t, int length) {
        return Mth.clamp(Math.min(t / FADE, (length - t) / FADE), 0.0F, 1.0F);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractRenderState(graphics, mouseX, mouseY, a);
        if (card >= cards.size()) return;
        float t = age + a;
        int length = length();
        float shown = visibility(t, length);

        if (card < 0) {
            int alpha = Math.round(shown * 255);
            if (alpha > 4) {
                graphics.pose().pushMatrix();
                graphics.pose().translate(width / 2.0F, height / 2.0F - 8);
                graphics.pose().scale(2.0F, 2.0F);
                graphics.centeredText(font, title, 0, 0, alpha << 24 | 0xE8D9FF);
                graphics.pose().popMatrix();
            }
            hint(graphics, shown);
            return;
        }

        // The picture: fitted to cover the screen, drawing slowly closer.
        Card current = cards.get(card);
        int w = width, h = Math.round(width * 9 / 16.0F);
        if (h < height) {
            h = height;
            w = Math.round(height * 16 / 9.0F);
        }
        float zoom = 1.0F + DRIFT * Mth.clamp(t / length, 0.0F, 1.0F);
        int alpha = Math.round(shown * 255);
        graphics.pose().pushMatrix();
        graphics.pose().translate(width / 2.0F, height / 2.0F);
        graphics.pose().scale(zoom, zoom);
        graphics.blit(RenderPipelines.GUI_TEXTURED, current.picture(), -w / 2, -h / 2, 0.0F, 0.0F, w, h, 256, 256, 256, 256,
                alpha << 24 | 0xFFFFFF);
        graphics.pose().popMatrix();

        // A dark band behind the words, then the words. Once the last card's words have gone, so has the band.
        int bandTop = height - 30 - lines.size() * LINE;
        float band = shown * Mth.clamp((wordsLength() - t) / FADE, 0.0F, 1.0F);
        graphics.fillGradient(0, bandTop - 24, width, height, 0x00000000, Math.round(band * 0xC0) << 24);
        float words = Mth.clamp(Math.min((t - WORDS_AFTER) / FADE, (wordsLength() - t) / FADE), 0.0F, 1.0F);
        int textAlpha = Math.round(words * 255);
        if (textAlpha > 8) {
            int y = height - 22 - lines.size() * LINE;
            for (FormattedCharSequence line : lines) {
                graphics.centeredText(font, line, width / 2, y, textAlpha << 24 | 0xFFFFFF);
                y += LINE;
            }
        }
        hint(graphics, card == 0 ? 1.0F : 0.6F);
    }

    private void hint(GuiGraphicsExtractor graphics, float strength) {
        Component hint = Component.translatable("intro.eternalblade.hint");
        int alpha = Math.round(0x90 * strength);
        if (alpha > 8) graphics.text(font, hint, width - font.width(hint) - 6, height - 12, alpha << 24 | 0xC8C8D0, false);
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    @Override
    public boolean isAllowedInPortal() {
        return true;
    }

    @Override
    public void removed() {
        song.stop();
    }
}
