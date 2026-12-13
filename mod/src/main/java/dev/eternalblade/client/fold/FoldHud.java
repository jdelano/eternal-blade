package dev.eternalblade.client.fold;

import dev.eternalblade.fold.Fold;
import dev.eternalblade.fold.FoldNet;
import java.util.Locale;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

/**
 * The window's bar in the Fold: once the first crystal goes out, a bar as wide as the hotbar, just over the health,
 * armor and food (or over the hotbar, in creative), runs down the time left to put out the rest, violet turning red,
 * with the crystals still lit and the seconds left over it. Anything vanilla draws above those rows (the held item's
 * name, the action bar) moves up over it.
 */
public final class FoldHud {
    private static final int WIDTH = 182, BAR = 5, TEXT = 9, GAP = 2, HEIGHT = TEXT + GAP + BAR + 2;
    private static final int VIOLET = 0xFFB070FF, RED = 0xFFFF4848;
    private static int lit, remaining, length;
    private static boolean stands, secondHalf;
    /** Client ticks since the last state came; the server sends one every half second. */
    private static int age = 1000;

    private FoldHud() {}

    static void update(FoldNet.State state) {
        lit = state.lit();
        remaining = state.remaining();
        length = state.length();
        stands = state.stands();
        secondHalf = state.secondHalf();
        age = 0;
    }

    /** Whether Entropy still stands to be fought, by the server's latest word (for the fight's music, client.ThemeMusic). */
    public static boolean entropyStands() {
        return stands && age <= 30;
    }

    /** Whether the fight is in its second half, by the server's latest word (for its music, client.ThemeMusic). */
    public static boolean secondHalf() {
        return secondHalf && age <= 30;
    }

    static void tick() {
        if (age < 1000) age++;
    }

    static void render(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || !Fold.is(mc.player.level())) return;
        // Nothing to show with no window running, or once the state has gone stale (a second without word).
        if (length <= 0 || remaining <= 0 || lit == 0 || age > 30) return;
        float ticksLeft = Math.max(0.0F, remaining - age - delta.getGameTimeDeltaPartialTick(false));
        float share = Mth.clamp(ticksLeft / length, 0.0F, 1.0F);
        Gui gui = mc.gui;
        int x = graphics.guiWidth() / 2 - WIDTH / 2;
        int bottom = graphics.guiHeight() - Math.max(gui.leftHeight, gui.rightHeight) - 1;
        int barTop = bottom - BAR;
        // The bar: a dark track, what's left of it filled, a pulse once five seconds are left.
        graphics.fill(x - 1, barTop - 1, x + WIDTH + 1, bottom + 1, 0xC0100818);
        int color = ARGB.srgbLerp(1.0F - share, VIOLET, RED);
        if (ticksLeft < 100 && (int) (ticksLeft / 4) % 2 == 0) color = ARGB.srgbLerp(0.5F, color, 0xFFFFFFFF);
        graphics.fill(x, barTop, x + Math.round(WIDTH * share), bottom, color);
        // The crystals still lit and the seconds left.
        Component label = Component.translatable("hud.eternalblade.fold_window", Integer.bitCount(lit),
                String.format(Locale.ROOT, "%.1f", ticksLeft / 20.0F));
        graphics.centeredText(mc.font, label, graphics.guiWidth() / 2, barTop - GAP - TEXT, 0xFFE8D8FF);
        gui.leftHeight += HEIGHT;
        gui.rightHeight += HEIGHT;
    }
}
