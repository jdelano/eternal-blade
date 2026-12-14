package dev.eternalblade.client;

import dev.eternalblade.EternalBlade;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * The pack's key art in place of Minecraft's spinning panorama, behind every screen shown with no world loaded: the
 * options and all their pages, the accessibility screen on the very first launch (the one that offers the Narrator),
 * the mod list and the rest. The pack's FancyMenu layouts already put the same art behind the title screen, the world
 * and server lists and the loading screens; this covers what they don't. Minecraft still blurs and darkens it after, as
 * it does the panorama. With a world loaded nothing changes: menus keep the blurred world behind them.
 * Hooked in by {@code mixin.client.ScreenPanoramaMixin}.
 */
public final class MenuArt {
    /** The art: the legend's last card (tools/gen/intro_art.py), the pack's key art scaled to 1280 x 720 and drawn smooth. */
    public static final Identifier ART = EternalBlade.id("textures/gui/intro/10.png");

    private MenuArt() {}

    /** Draws the art fitted to cover a {@code width} x {@code height} screen, cropped evenly on the long side. */
    public static void draw(GuiGraphicsExtractor graphics, int width, int height) {
        int w = width, h = Math.round(width * 9 / 16.0F);
        if (h < height) {
            h = height;
            w = Math.round(height * 16 / 9.0F);
        }
        graphics.blit(RenderPipelines.GUI_TEXTURED, ART, (width - w) / 2, (height - h) / 2, 0.0F, 0.0F, w, h, 256, 256, 256, 256,
                0xFFFFFFFF);
    }
}
